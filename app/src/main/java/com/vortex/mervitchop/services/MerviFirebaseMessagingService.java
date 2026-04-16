package com.vortex.mervitchop.services;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.activities.admin.AdminMainActivity;
import com.vortex.mervitchop.activities.client.OrderTrackingActivity;
import com.vortex.mervitchop.utils.Constants;

import java.util.Map;

public class MerviFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "MerviFCM";
    private static final String CHANNEL_ORDERS = "mervi_orders";
    private static final String CHANNEL_STATUS = "mervi_status";
    private static final String CHANNEL_PROMO = "mervi_promo";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Log.d(TAG, "Message reçu de: " + remoteMessage.getFrom());

        Map<String, String> data = remoteMessage.getData();
        String type = data.getOrDefault("type", "general");
        String orderId = data.getOrDefault("orderId", "");

        // Traitement selon le type de notification
        switch (type) {
            case "new_order":
                // Notification Admin : nouvelle commande
                showOrderNotification(
                        "🛍️ Nouvelle commande !",
                        data.getOrDefault("body", "Vous avez une nouvelle commande"),
                        orderId,
                        true);
                break;

            case "order_status":
                // Notification Client : changement de statut
                String status = data.getOrDefault("status", "");
                String orderNb = data.getOrDefault("orderNumber", "");
                showOrderNotification(
                        getStatusTitle(status),
                        "Commande " + orderNb + " — " + getStatusBody(status),
                        orderId,
                        false);
                break;

            default:
                // Notification générale (promotions, annonces)
                if (remoteMessage.getNotification() != null) {
                    showOrderNotification(
                            remoteMessage.getNotification().getTitle(),
                            remoteMessage.getNotification().getBody(),
                            orderId,
                            false);
                }
        }
    }

    private void showOrderNotification(String title, String body,
                                       String orderId, boolean isAdmin) {
        createNotificationChannels();

        // Intent selon le rôle
        Intent intent;
        if (isAdmin) {
            intent = new Intent(this, AdminMainActivity.class);
        } else {
            intent = new Intent(this, OrderTrackingActivity.class);
            intent.putExtra(Constants.KEY_ORDER_ID, orderId);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        String channelId = isAdmin ? CHANNEL_ORDERS : CHANNEL_STATUS;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(pendingIntent)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body));

        NotificationManager nm =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.notify((int) System.currentTimeMillis(), builder.build());
    }

    private String getStatusTitle(String status) {
        switch (status) {
            case "confirmed":
                return "✅ Commande confirmée !";
            case "preparing":
                return "🍳 En cours de préparation";
            case "ready":
                return "🛎 Votre commande est prête !";
            case "delivered":
                return "😋 Commande livrée !";
            default:
                return "📋 Mise à jour de commande";
        }
    }

    private String getStatusBody(String status) {
        switch (status) {
            case "confirmed":
                return "Votre commande a été confirmée par le restaurant";
            case "preparing":
                return "Le chef prépare vos plats avec soin";
            case "ready":
                return "Votre commande est prête, le serveur arrive !";
            case "delivered":
                return "Bon appétit ! Merci d'avoir choisi MerviTchop";
            default:
                return "Le statut de votre commande a été mis à jour";
        }
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm =
                    getSystemService(NotificationManager.class);

            // Canal Admin — nouvelles commandes
            NotificationChannel ordersChannel = new NotificationChannel(
                    CHANNEL_ORDERS,
                    "Nouvelles commandes",
                    NotificationManager.IMPORTANCE_HIGH);
            ordersChannel.setDescription("Alertes de nouvelles commandes pour l'admin");
            ordersChannel.enableVibration(true);
            nm.createNotificationChannel(ordersChannel);

            // Canal Client — suivi statut
            NotificationChannel statusChannel = new NotificationChannel(
                    CHANNEL_STATUS,
                    "Suivi de commande",
                    NotificationManager.IMPORTANCE_HIGH);
            statusChannel.setDescription("Mises à jour du statut de vos commandes");
            statusChannel.enableVibration(true);
            nm.createNotificationChannel(statusChannel);

            // Canal Promotions
            NotificationChannel promoChannel = new NotificationChannel(
                    CHANNEL_PROMO,
                    "Promotions",
                    NotificationManager.IMPORTANCE_DEFAULT);
            promoChannel.setDescription("Offres spéciales et promotions");
            nm.createNotificationChannel(promoChannel);
        }
    }

    @Override
    public void onNewToken(String token) {
        Log.d(TAG, "Nouveau token FCM: " + token);
        saveFcmToken(token);
    }

    private void saveFcmToken(String token) {
        // Sauvegarde le token dans Firestore sur le profil utilisateur
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_USERS)
                .document(uid)
                .update("fcmToken", token)
                .addOnSuccessListener(v ->
                        Log.d(TAG, "Token FCM sauvegardé"))
                .addOnFailureListener(e ->
                        Log.e(TAG, "Erreur sauvegarde token: " + e.getMessage()));
    }
}