package com.vortex.mervitchop.fragments.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.vortex.mervitchop.adapters.OrderAdapter;
import com.vortex.mervitchop.databinding.FragmentAdminDashboardBinding;
import com.vortex.mervitchop.models.Order;
import com.vortex.mervitchop.viewmodels.MenuViewModel;
import com.vortex.mervitchop.viewmodels.OrderViewModel;

import java.util.List;

public class AdminDashboardFragment extends Fragment {

    private FragmentAdminDashboardBinding binding;
    private OrderViewModel orderViewModel;
    private MenuViewModel menuViewModel;
    private OrderAdapter pendingOrderAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);
        menuViewModel = new ViewModelProvider(requireActivity()).get(MenuViewModel.class);

        setupRecyclerView();
        observeData();
    }

    private void setupRecyclerView() {
        pendingOrderAdapter = new OrderAdapter((order, newStatus) -> {
            orderViewModel.updateOrderStatus(order.getId(), newStatus)
                    .observe(getViewLifecycleOwner(), success -> {
                        if (success != null && success) {
                            showSnack("Statut mis à jour : " + newStatus);
                        }
                    });
        }, true);

        binding.rvPendingOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPendingOrders.setAdapter(pendingOrderAdapter);
        binding.rvPendingOrders.setNestedScrollingEnabled(false);
    }

    private void observeData() {
        // Stats : toutes les commandes
        orderViewModel.getAllOrders().observe(getViewLifecycleOwner(), orders -> {
            if (orders == null) return;
            updateStats(orders);
        });

        // Commandes en attente
        orderViewModel.getPendingOrders().observe(getViewLifecycleOwner(), pending -> {
            if (pending == null) return;
            pendingOrderAdapter.submitList(pending);
            binding.tvPendingCount.setText(String.valueOf(pending.size()));
            binding.layoutNoPending.setVisibility(pending.isEmpty() ? View.VISIBLE : View.GONE);
            binding.rvPendingOrders.setVisibility(pending.isEmpty() ? View.GONE : View.VISIBLE);
        });

        // Stats : plats et catégories
        menuViewModel.getAllDishes().observe(getViewLifecycleOwner(), dishes -> {
            if (dishes == null) return;
            binding.tvDishCount.setText(String.valueOf(dishes.size()));
            long unavailable = dishes.stream().filter(d -> !d.isAvailable()).count();
            binding.tvUnavailableCount.setText(unavailable + " indisponible(s)");
        });

        menuViewModel.getCategories().observe(getViewLifecycleOwner(), cats -> {
            if (cats == null) return;
            binding.tvCategoryCount.setText(String.valueOf(cats.size()));
        });
    }

    private void updateStats(List<Order> orders) {
        binding.tvTotalOrders.setText(String.valueOf(orders.size()));

        double todayRevenue = 0;
        long todayCount = 0;
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        java.util.Date startOfDay = cal.getTime();

        for (Order order : orders) {
            if (order.getCreatedAt() != null && order.getCreatedAt().after(startOfDay)) {
                todayCount++;
                if ("delivered".equals(order.getStatus())) {
                    todayRevenue += order.getTotalAmount();
                }
            }
        }

        binding.tvTodayOrders.setText(String.valueOf(todayCount));
        binding.tvTodayRevenue.setText(String.format("%,.0f FCFA", todayRevenue));

        long delivered = orders.stream().filter(o -> "delivered".equals(o.getStatus())).count();
        long cancelled = orders.stream().filter(o -> "cancelled".equals(o.getStatus())).count();
        binding.tvDeliveredCount.setText(String.valueOf(delivered));
        binding.tvCancelledCount.setText(String.valueOf(cancelled));
    }

    private void showSnack(String msg) {
        com.google.android.material.snackbar.Snackbar
                .make(binding.getRoot(), msg, com.google.android.material.snackbar.Snackbar.LENGTH_SHORT)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
