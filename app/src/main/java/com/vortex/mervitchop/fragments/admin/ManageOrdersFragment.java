package com.vortex.mervitchop.fragments.admin;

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
import com.google.android.material.snackbar.Snackbar;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.adapters.OrderAdapter;
import com.vortex.mervitchop.databinding.ActivityManageOrdersBinding;
import com.vortex.mervitchop.models.Order;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.viewmodels.OrderViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ManageOrdersFragment extends Fragment {

    private ActivityManageOrdersBinding binding;
    private OrderViewModel viewModel;
    private OrderAdapter adapter;
    private List<Order> allOrders = new ArrayList<>();
    private String currentFilter = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = ActivityManageOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);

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
        String[][] statuts = {
                {"Toutes", null},
                {"En attente", Constants.STATUS_PENDING},
                {"Confirmées", Constants.STATUS_CONFIRMED},
                {"En cuisine", Constants.STATUS_PREPARING},
                {"Prêtes", Constants.STATUS_READY},
                {"Livrées", Constants.STATUS_DELIVERED},
                {"Annulées", Constants.STATUS_CANCELLED}
        };
        for (String[] s : statuts) {
            Chip chip = new Chip(requireContext());
            chip.setText(s[0]);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_selector);
            if (s[1] == null) chip.setChecked(true);
            chip.setOnCheckedChangeListener((v, checked) -> {
                if (checked) {
                    currentFilter = s[1];
                    applyFilter();
                }
            });
            binding.chipGroup.addView(chip);
        }
    }

    private void setupRecyclerView() {
        adapter = new OrderAdapter((order, newStatus) ->
                viewModel.updateOrderStatus(order.getId(), newStatus)
                        .observe(getViewLifecycleOwner(), ok -> {
                            if (ok != null && ok)
                                Snackbar.make(binding.getRoot(),
                                        "Commande → " + newStatus,
                                        Snackbar.LENGTH_SHORT).show();
                        }), true);

        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(
                () -> binding.swipeRefresh.setRefreshing(false));
    }

    private void observeOrders() {
        binding.progressBar.setVisibility(View.VISIBLE);
        viewModel.getAllOrders().observe(getViewLifecycleOwner(), orders -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.swipeRefresh.setRefreshing(false);
            allOrders = orders != null ? orders : new ArrayList<>();
            applyFilter();
        });
    }

    private void applyFilter() {
        List<Order> filtered = currentFilter == null
                ? new ArrayList<>(allOrders)
                : allOrders.stream()
                .filter(o -> currentFilter.equals(o.getStatus()))
                .collect(Collectors.toList());

        adapter.submitList(filtered);
        binding.tvCount.setText(filtered.size() + " commande(s)");
        binding.layoutEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvOrders.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}