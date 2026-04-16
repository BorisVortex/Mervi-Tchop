package com.vortex.mervitchop.fragments.client;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.vortex.mervitchop.adapters.DishAdapter;
import com.vortex.mervitchop.databinding.FragmentMenuBinding;
import com.vortex.mervitchop.models.Category;
import com.vortex.mervitchop.models.Dish;
import com.vortex.mervitchop.viewmodels.CartViewModel;
import com.vortex.mervitchop.viewmodels.MenuViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class proMenuFragment extends Fragment {

    private FragmentMenuBinding binding;
    private MenuViewModel menuViewModel;
    private CartViewModel cartViewModel;
    private DishAdapter dishAdapter;
    private List<Dish> allDishes = new ArrayList<>();
    private String selectedCategoryId = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        menuViewModel = new ViewModelProvider(requireActivity()).get(MenuViewModel.class);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);

        // Récupère éventuellement un filtre passé depuis HomeFragment
        if (getArguments() != null) {
            selectedCategoryId = getArguments().getString("category_id");
        }

        setupRecyclerView();
        setupSearch();
        observeData();
    }

    private void setupRecyclerView() {
        dishAdapter = new DishAdapter(new DishAdapter.OnDishClickListener() {
            @Override
            public void onDishClick(Dish dish) {
                showDishDetail(dish);
            }

            @Override
            public void onAddToCart(Dish dish) {
                cartViewModel.addToCart(dish);
                showSnack(dish.getName() + " ajouté au panier ✅");
            }
        }, false);

        binding.rvDishes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvDishes.setAdapter(dishAdapter);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {
            }

            @Override
            public void afterTextChanged(Editable s) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s.toString());
            }
        });

        binding.ivClearSearch.setOnClickListener(v -> {
            binding.etSearch.setText("");
            binding.ivClearSearch.setVisibility(View.GONE);
        });

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                binding.ivClearSearch.setVisibility(s.isEmpty() ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onTextChanged(CharSequence s, int st, int b, int c) {
            }
        });
    }

    private void observeData() {
        binding.shimmerDishes.startShimmer();

        viewModel_getCategories(); // catégories pour les chips
        menuViewModel.getAllDishes().observe(getViewLifecycleOwner(), dishes -> {
            binding.shimmerDishes.stopShimmer();
            binding.shimmerDishes.setVisibility(View.GONE);
            binding.rvDishes.setVisibility(View.VISIBLE);
            allDishes = dishes != null ? dishes : new ArrayList<>();
            applyFilter(binding.etSearch.getText().toString());
        });
    }

    private void viewModel_getCategories() {
        menuViewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            binding.chipGroupCategories.removeAllViews();

            Chip allChip = buildChip("Tous", null);
            allChip.setChecked(selectedCategoryId == null);
            binding.chipGroupCategories.addView(allChip);

            for (Category cat : categories) {
                Chip chip = buildChip(cat.getName(), cat.getId());
                if (cat.getId().equals(selectedCategoryId)) chip.setChecked(true);
                binding.chipGroupCategories.addView(chip);
            }
        });
    }

    private Chip buildChip(String label, String id) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setChipBackgroundColorResource(R.color.chip_selector);
        chip.setOnCheckedChangeListener((btn, checked) -> {
            if (checked) {
                selectedCategoryId = id;
                applyFilter(binding.etSearch.getText().toString());
            }
        });
        return chip;
    }

    private void applyFilter(String query) {
        List<Dish> filtered = allDishes.stream()
                .filter(d -> d.isAvailable())
                .filter(d -> selectedCategoryId == null ||
                        d.getCategoryId().equals(selectedCategoryId))
                .filter(d -> query.isEmpty() ||
                        d.getName().toLowerCase().contains(query.toLowerCase()) ||
                        d.getDescription().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());

        dishAdapter.submitList(filtered);
        binding.tvResultCount.setText(filtered.size() + " plat(s)");
        binding.layoutEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showDishDetail(Dish dish) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_dish_detail, null);
        // Remplissage des vues du dialog...
        android.widget.TextView tvName = dialogView.findViewById(R.id.tv_dish_name);
        android.widget.TextView tvPrice = dialogView.findViewById(R.id.tv_price);
        android.widget.TextView tvDesc = dialogView.findViewById(R.id.tv_description);
        android.widget.Button btnAdd = dialogView.findViewById(R.id.btn_add);
        tvName.setText(dish.getName());
        tvPrice.setText(dish.getFormattedPrice());
        tvDesc.setText(dish.getDescription());

        android.app.AlertDialog dialog = builder.setView(dialogView).create();
        btnAdd.setOnClickListener(v -> {
            cartViewModel.addToCart(dish);
            dialog.dismiss();
            showSnack(dish.getName() + " ajouté ✅");
        });
        dialog.show();
    }

    private void showSnack(String msg) {
        com.google.android.material.snackbar.Snackbar
                .make(binding.getRoot(), msg, com.google.android.material.snackbar.Snackbar.LENGTH_SHORT)
                .setAction("Panier", v -> startActivity(
                        new android.content.Intent(requireContext(),
                                com.vortex.mervitchop.activities.client.CartActivity.class)))
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}