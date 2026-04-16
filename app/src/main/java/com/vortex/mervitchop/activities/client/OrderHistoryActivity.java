package com.vortex.mervitchop.activities.client;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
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

public class OrderHistoryActivity extends AppCompatActivity {

    private ActivityOrderHistoryBinding binding;
    private OrderViewModel viewModel;
    private OrderAdapter adapter;
    private SessionManager sessionManager;
    private List<Order> myOrders = new ArrayList<>();
    private String filterStatus = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        sessionManager = new SessionManager(this);

        setupToolbar();
        setupFilterChips();
        setupRecyclerView();
        observeOrders();
    }

    private void setupToolbar() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.tvTitle.setText("Mes commandes");
    }

    private void setupFilterChips() {
        String[][] filters = {
                {"Toutes", null},
                {"En cours", Constants.STATUS_PENDING},
                {"Livrées", Constants.STATUS_DELIVERED},
                {"Annulées", Constants.STATUS_CANCELLED}
        };

        for (String[] f : filters) {
            Chip chip = new Chip(this);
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
        // Client : pas de boutons de changement de statut
        adapter = new OrderAdapter((order, status) -> {
        }, false);
        // Click sur commande → suivi
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvOrders.setAdapter(adapter);
    }

    private void observeOrders() {
        binding.progressBar.setVisibility(View.VISIBLE);
        String uid = sessionManager.getUserId();
        viewModel.getOrdersByUser(uid).observe(this, orders -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.swipeRefresh.setRefreshing(false);
            myOrders = orders != null ? orders : new ArrayList<>();
            applyFilter();
        });

        binding.swipeRefresh.setOnRefreshListener(() ->
                binding.swipeRefresh.setRefreshing(false));
    }

    private void applyFilter() {
        List<Order> filtered;
        if (filterStatus == null) {
            filtered = new ArrayList<>(myOrders);
        } else if ("pending".equals(filterStatus)) {
            // "En cours" regroupe plusieurs statuts actifs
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
}