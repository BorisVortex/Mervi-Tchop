package com.vortex.mervitchop.fragments.client;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.databinding.ActivityOrderTrackingBinding;
import com.vortex.mervitchop.models.Order;
import com.vortex.mervitchop.utils.Constants;

public class OrderTrackingFragment extends Fragment {

    private ActivityOrderTrackingBinding binding;
    private ListenerRegistration orderListener;
    private String orderId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = ActivityOrderTrackingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            orderId = getArguments().getString("orderId", "");
        }

        binding.btnBack.setOnClickListener(v ->
                Navigation.findNavController(requireView()).popBackStack());

        if (orderId == null || orderId.isEmpty()) {
            Navigation.findNavController(requireView()).popBackStack();
            return;
        }

        startRealtimeTracking();
    }

    private void startRealtimeTracking() {
        orderListener = FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_ORDERS)
                .document(orderId)
                .addSnapshotListener((doc, e) -> {
                    if (e != null || doc == null || !doc.exists() || binding == null) return;
                    Order order = doc.toObject(Order.class);
                    if (order != null) updateUI(order);
                });
    }

    private void updateUI(Order order) {
        if (binding == null) return;

        binding.tvOrderNumber.setText(order.getOrderNumber());
        binding.tvStatus.setText(order.getStatusLabel());
        binding.tvStatus.setBackgroundColor(order.getStatusColor());
        binding.tvTotal.setText(order.getFormattedTotal());
        binding.tvTableNumber.setText("Table " + order.getTableNumber());

        int step = stepFromStatus(order.getStatus());
        binding.progressStepper.setProgress(step);

        setStepAlpha(binding.stepPending, step >= 1);
        setStepAlpha(binding.stepConfirmed, step >= 2);
        setStepAlpha(binding.stepPreparing, step >= 3);
        setStepAlpha(binding.stepReady, step >= 4);
        setStepAlpha(binding.stepDelivered, step >= 5);

        binding.tvStatusMessage.setText(messageFromStatus(order.getStatus()));

        // Animation Lottie selon le statut
        if (Constants.STATUS_DELIVERED.equals(order.getStatus())) {
            binding.lottieSuccess.setAnimation(R.raw.anim_success);
            binding.lottieSuccess.setVisibility(View.VISIBLE);
            binding.lottieSuccess.playAnimation();
        } else if (Constants.STATUS_PREPARING.equals(order.getStatus())) {
            binding.lottieSuccess.setAnimation(R.raw.anim_cooking);
            binding.lottieSuccess.setRepeatCount(
                    com.airbnb.lottie.LottieDrawable.INFINITE);
            binding.lottieSuccess.setVisibility(View.VISIBLE);
            binding.lottieSuccess.playAnimation();
        } else {
            binding.lottieSuccess.setVisibility(View.GONE);
            binding.lottieSuccess.cancelAnimation();
        }
    }

    private int stepFromStatus(String status) {
        return switch (status) {
            case Constants.STATUS_PENDING -> 1;
            case Constants.STATUS_CONFIRMED -> 2;
            case Constants.STATUS_PREPARING -> 3;
            case Constants.STATUS_READY -> 4;
            case Constants.STATUS_DELIVERED -> 5;
            default -> 0;
        };
    }

    private String messageFromStatus(String status) {
        return switch (status) {
            case Constants.STATUS_PENDING ->
                    "Votre commande est reçue, en attente de confirmation…";
            case Constants.STATUS_CONFIRMED -> "Commande confirmée par le restaurant ! 🎉";
            case Constants.STATUS_PREPARING -> "Le chef prépare vos plats avec soin 🍳";
            case Constants.STATUS_READY -> "Prête ! Le serveur arrive avec vos plats 🛎";
            case Constants.STATUS_DELIVERED -> "Livrée ! Bon appétit ! 😋";
            case Constants.STATUS_CANCELLED -> "Votre commande a été annulée.";
            default -> "";
        };
    }

    private void setStepAlpha(View stepView, boolean active) {
        if (stepView != null) stepView.setAlpha(active ? 1.0f : 0.28f);
    }

    @Override
    public void onStop() {
        super.onStop();
        // Pause du listener quand le fragment n'est plus visible
        if (orderListener != null) orderListener.remove();
        orderListener = null;
    }

    @Override
    public void onStart() {
        super.onStart();
        // Redémarre le listener quand le fragment redevient visible
        if (orderId != null && !orderId.isEmpty() && orderListener == null) {
            startRealtimeTracking();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (orderListener != null) {
            orderListener.remove();
            orderListener = null;
        }
        binding = null;
    }
}
