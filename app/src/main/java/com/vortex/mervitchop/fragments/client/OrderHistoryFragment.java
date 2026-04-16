package com.vortex.mervitchop.fragments.client;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.adapters.OrderAdapter;
import com.vortex.mervitchop.databinding.ActivityOrderHistoryBinding;
import com.vortex.mervitchop.models.Order;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.SessionManager;
import com.vortex.mervitchop.viewmodels.OrderViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OrderHistoryFragment extends Fragment {

    private ActivityOrderHistoryBinding binding;
    private OrderViewModel viewModel;
    private OrderAdapter adapter;
    private SessionManager sessionManager;
    private List<Order> myOrders = new ArrayList<>();
    private String filterStatus = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = ActivityOrderHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);
        sessionManager = new SessionManager(requireContext());

        setupToolbar();
        setupFilterChips();
        setupRecyclerView();
        observeOrders();
    }

    private void setupToolbar() {
        binding.btnBack.setOnClickListener(v ->
                Navigation.findNavController(requireView()).popBackStack());
    }

    private void setupFilterChips() {
        String[][] filters = {
                {"Toutes", null},
                {"En cours", "active"},
                {"Livrées", Constants.STATUS_DELIVERED},
                {"Annulées", Constants.STATUS_CANCELLED}
        };
        for (String[] f : filters) {
            Chip chip = new Chip(requireContext());
            chip.setText(f[0]);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_selector);
            if (f[1] == null) chip.setChecked(true);
            chip.setOnCheckedChangeListener((v, checked) -> {
                if (checked) {
                    filterStatus = f[1];
                    applyFilter();
                }
            });
            binding.chipGroup.addView(chip);
        }
    }

    private void setupRecyclerView() {
        // Tap sur une commande → écran de suivi
        adapter = new OrderAdapter((order, status) -> {
            // Boutons désactivés côté client — pas d'action ici
        }, false);

        // Ajouter un clic sur l'item pour naviguer vers le suivi
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(
                () -> binding.swipeRefresh.setRefreshing(false));
    }

    private void observeOrders() {
        binding.progressBar.setVisibility(View.VISIBLE);
        String uid = sessionManager.getUserId();
        viewModel.getOrdersByUser(uid).observe(getViewLifecycleOwner(), orders -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.swipeRefresh.setRefreshing(false);
            myOrders = orders != null ? orders : new ArrayList<>();
            applyFilter();
        });
    }

    private void applyFilter() {
        List<Order> filtered;
        if (filterStatus == null) {
            filtered = new ArrayList<>(myOrders);
        } else if ("active".equals(filterStatus)) {
            filtered = myOrders.stream()
                    .filter(o -> !Constants.STATUS_DELIVERED.equals(o.getStatus())
                            && !Constants.STATUS_CANCELLED.equals(o.getStatus()))
                    .collect(Collectors.toList());
        } else {
            filtered = myOrders.stream()
                    .filter(o -> filterStatus.equals(o.getStatus()))
                    .collect(Collectors.toList());
        }

        adapter.submitList(filtered);
        binding.tvCount.setText(filtered.size() + " commande(s)");
        binding.layoutEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvOrders.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void navigateToTracking(Order order) {
        Bundle args = new Bundle();
        args.putString("orderId", order.getId());
        Navigation.findNavController(requireView())
                .navigate(R.id.action_history_to_tracking, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}