package com.vortex.mervitchop.activities.client;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.vortex.mervitchop.databinding.ActivityOrderTrackingBinding;
import com.vortex.mervitchop.models.Order;
import com.vortex.mervitchop.utils.Constants;

public class proOrderTrackingActivity extends AppCompatActivity {

    private ActivityOrderTrackingBinding binding;
    private ListenerRegistration orderListener;
    private String orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderTrackingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderId = getIntent().getStringExtra(Constants.KEY_ORDER_ID);
        if (orderId == null) {
            finish();
            return;
        }

        binding.btnBack.setOnClickListener(v -> finish());
        startListening();
    }

    private void startListening() {
        orderListener = FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_ORDERS)
                .document(orderId)
                .addSnapshotListener((doc, e) -> {
                    if (e != null || doc == null || !doc.exists()) return;
                    Order order = doc.toObject(Order.class);
                    if (order != null) updateTrackingUI(order);
                });
    }

    private void updateTrackingUI(Order order) {
        binding.tvOrderNumber.setText(order.getOrderNumber());
        binding.tvStatus.setText(order.getStatusLabel());
        binding.tvStatus.setBackgroundColor(order.getStatusColor());
        binding.tvTotal.setText(order.getFormattedTotal());
        binding.tvTableNumber.setText("Table " + order.getTableNumber());

        // Mise à jour de la barre de progression
        int step = getStepFromStatus(order.getStatus());
        binding.progressStepper.setProgress(step);

        // Étapes visuelles
        setStepActive(binding.stepPending, step >= 1);
        setStepActive(binding.stepConfirmed, step >= 2);
        setStepActive(binding.stepPreparing, step >= 3);
        setStepActive(binding.stepReady, step >= 4);
        setStepActive(binding.stepDelivered, step >= 5);

        // Message contextuel
        binding.tvStatusMessage.setText(getStatusMessage(order.getStatus()));

        // Animation si livré
        if (Constants.STATUS_DELIVERED.equals(order.getStatus())) {
            binding.lottieSuccess.setVisibility(View.VISIBLE);
            binding.lottieSuccess.playAnimation();
        } else if (Constants.STATUS_CANCELLED.equals(order.getStatus())) {
            binding.tvStatusMessage.setText("Votre commande a été annulée.");
        }
    }

    private int getStepFromStatus(String status) {
        switch (status) {
            case "pending":
                return 1;
            case "confirmed":
                return 2;
            case "preparing":
                return 3;
            case "ready":
                return 4;
            case "delivered":
                return 5;
            default:
                return 0;
        }
    }

    private String getStatusMessage(String status) {
        switch (status) {
            case "pending":
                return "Votre commande est reçue et en attente de confirmation...";
            case "confirmed":
                return "Votre commande a été confirmée ! 🎉";
            case "preparing":
                return "Vos plats sont en cours de préparation en cuisine 🍳";
            case "ready":
                return "Votre commande est prête ! Le serveur arrive. 🛎";
            case "delivered":
                return "Commande livrée ! Bon appétit ! 😋";
            case "cancelled":
                return "Commande annulée.";
            default:
                return "";
        }
    }

    private void setStepActive(View stepView, boolean active) {
        stepView.setAlpha(active ? 1.0f : 0.3f);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (orderListener != null) orderListener.remove();
    }
}