package com.vortex.mervitchop.fragments.client;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.vortex.mervitchop.activities.LoginActivity;
import com.vortex.mervitchop.activities.client.OrderHistoryActivity;
import com.vortex.mervitchop.adapters.OrderAdapter;
import com.vortex.mervitchop.databinding.FragmentProfileBinding;
import com.vortex.mervitchop.utils.SessionManager;
import com.vortex.mervitchop.viewmodels.AuthViewModel;
import com.vortex.mervitchop.viewmodels.OrderViewModel;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private OrderViewModel orderViewModel;
    private AuthViewModel authViewModel;
    private SessionManager sessionManager;
    private OrderAdapter orderAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        sessionManager = new SessionManager(requireContext());

        setupProfile();
        setupRecentOrders();
        setupClickListeners();
    }

    private void setupProfile() {
        binding.tvUserName.setText(sessionManager.getUserName());
        binding.tvTableNumber.setText("Table " + sessionManager.getTableNumber());
    }

    private void setupRecentOrders() {
        orderAdapter = new OrderAdapter((order, status) -> {
        }, false);
        binding.rvRecentOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentOrders.setAdapter(orderAdapter);
        binding.rvRecentOrders.setNestedScrollingEnabled(false);

        String uid = sessionManager.getUserId();
        orderViewModel.getOrdersByUser(uid).observe(getViewLifecycleOwner(), orders -> {
            if (orders == null) return;
            binding.tvOrderCount.setText(orders.size() + " commande(s)");
            // Affiche seulement les 3 dernières
            orderAdapter.submitList(orders.size() > 3 ? orders.subList(0, 3) : orders);
            binding.layoutNoOrders.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void setupClickListeners() {
        binding.btnAllOrders.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), OrderHistoryActivity.class)));

        binding.btnLogout.setOnClickListener(v -> {
            authViewModel.logout();
            sessionManager.clearSession();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}