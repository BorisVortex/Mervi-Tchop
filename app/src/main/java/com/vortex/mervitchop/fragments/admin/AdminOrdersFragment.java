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

import com.google.android.material.chip.Chip;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.adapters.OrderAdapter;
import com.vortex.mervitchop.databinding.FragmentAdminOrdersBinding;
import com.vortex.mervitchop.models.Order;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.viewmodels.OrderViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AdminOrdersFragment extends Fragment {

    private FragmentAdminOrdersBinding binding;
    private OrderViewModel viewModel;
    private OrderAdapter orderAdapter;
    private List<Order> allOrders = new ArrayList<>();
    private String filterStatus = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);

        setupRecyclerView();
        setupFilterChips();
        setupSwipeRefresh();
        observeOrders();
    }

    private void setupRecyclerView() {
        orderAdapter = new OrderAdapter((order, newStatus) ->
                viewModel.updateOrderStatus(order.getId(), newStatus)
                        .observe(getViewLifecycleOwner(), ok -> {
                            if (ok != null && ok) {
                                com.google.android.material.snackbar.Snackbar
                                        .make(binding.getRoot(),
                                                "Commande " + order.getOrderNumber() + " → " + newStatus,
                                                com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).show();
                            }
                        }), true);

        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(orderAdapter);
    }

    private void setupFilterChips() {
        String[][] filters = {
                {"Toutes", null},
                {"En attente", Constants.STATUS_PENDING},
                {"Confirmées", Constants.STATUS_CONFIRMED},
                {"En cuisine", Constants.STATUS_PREPARING},
                {"Prêtes", Constants.STATUS_READY},
                {"Livrées", Constants.STATUS_DELIVERED},
                {"Annulées", Constants.STATUS_CANCELLED}
        };

        for (String[] f : filters) {
            Chip chip = new Chip(requireContext());
            chip.setText(f[0]);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_selector);
            if (f[1] == null) chip.setChecked(true);
            chip.setOnCheckedChangeListener((btn, checked) -> {
                if (checked) {
                    filterStatus = f[1];
                    applyFilter();
                }
            });
            binding.chipGroupStatus.addView(chip);
        }
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(() -> {
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    private void observeOrders() {
        binding.progressBar.setVisibility(View.VISIBLE);
        viewModel.getAllOrders().observe(getViewLifecycleOwner(), orders -> {
            binding.progressBar.setVisibility(View.GONE);
            allOrders = orders != null ? orders : new ArrayList<>();
            applyFilter();
            updateCountBadges(allOrders);
        });
    }

    private void applyFilter() {
        List<Order> filtered = filterStatus == null
                ? new ArrayList<>(allOrders)
                : allOrders.stream()
                .filter(o -> filterStatus.equals(o.getStatus()))
                .collect(Collectors.toList());

        orderAdapter.submitList(filtered);
        binding.tvOrderCount.setText(filtered.size() + " commande(s)");
        binding.layoutEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void updateCountBadges(List<Order> orders) {
        long pending = orders.stream()
                .filter(o -> Constants.STATUS_PENDING.equals(o.getStatus())).count();
        binding.tvPendingBadge.setText(String.valueOf(pending));
        binding.tvPendingBadge.setVisibility(pending > 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}