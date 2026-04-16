package com.vortex.mervitchop.fragments.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.activities.admin.AddEditDishActivity;
import com.vortex.mervitchop.adapters.DishAdapter;
import com.vortex.mervitchop.databinding.FragmentAdminMenuBinding;
import com.vortex.mervitchop.models.Category;
import com.vortex.mervitchop.models.Dish;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.viewmodels.MenuViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AdminMenuFragment extends Fragment {

    private FragmentAdminMenuBinding binding;
    private MenuViewModel viewModel;
    private DishAdapter dishAdapter;
    private List<Dish> allDishes = new ArrayList<>();
    private String selectedCategoryId = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MenuViewModel.class);

        setupRecyclerView();
        setupSearch();
        setupFab();
        observeData();
    }

    private void setupRecyclerView() {
        dishAdapter = new DishAdapter(new DishAdapter.OnDishClickListener() {
            @Override
            public void onDishClick(Dish dish) {
                showDishOptions(dish);
            }

            @Override
            public void onAddToCart(Dish dish) { /* Non utilisé en mode admin */ }
        }, true);

        binding.rvDishes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvDishes.setAdapter(dishAdapter);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDishes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupFab() {
        binding.fabAddDish.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditDishActivity.class)));
    }

    private void observeData() {
        // Chips de catégories
        viewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            binding.chipGroupCategories.removeAllViews();

            // Chip "Tous"
            Chip all = createChip("Tous", null);
            all.setChecked(true);
            binding.chipGroupCategories.addView(all);

            for (Category cat : categories) {
                binding.chipGroupCategories.addView(createChip(cat.getName(), cat.getId()));
            }
        });

        // Plats
        viewModel.getAllDishes().observe(getViewLifecycleOwner(), dishes -> {
            allDishes = dishes != null ? dishes : new ArrayList<>();
            filterDishes(binding.etSearch.getText().toString());
            binding.tvDishTotal.setText(allDishes.size() + " plat(s)");
        });
    }

    private Chip createChip(String label, String categoryId) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setChipBackgroundColorResource(R.color.chip_selector);
        chip.setOnCheckedChangeListener((btn, checked) -> {
            if (checked) {
                selectedCategoryId = categoryId;
                filterDishes(binding.etSearch.getText().toString());
            }
        });
        return chip;
    }

    private void filterDishes(String query) {
        List<Dish> filtered = allDishes.stream()
                .filter(d -> selectedCategoryId == null ||
                        d.getCategoryId().equals(selectedCategoryId))
                .filter(d -> query.isEmpty() ||
                        d.getName().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());

        dishAdapter.submitList(filtered);
        binding.layoutEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showDishOptions(Dish dish) {
        String[] options = {"Modifier", dish.isAvailable() ? "Marquer indisponible" : "Marquer disponible", "Supprimer"};
        new AlertDialog.Builder(requireContext())
                .setTitle(dish.getName())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Modifier
                            Intent intent = new Intent(requireContext(), AddEditDishActivity.class);
                            intent.putExtra(Constants.KEY_IS_EDIT, true);
                            intent.putExtra(Constants.KEY_DISH_ID, dish.getId());
                            startActivity(intent);
                            break;
                        case 1: // Toggle disponibilité
                            viewModel.toggleDishAvailability(dish.getId(), !dish.isAvailable())
                                    .observe(getViewLifecycleOwner(), ok -> {
                                        if (ok != null && ok)
                                            showSnack("Disponibilité mise à jour");
                                    });
                            break;
                        case 2: // Supprimer
                            confirmDelete(dish);
                            break;
                    }
                }).show();
    }

    private void confirmDelete(Dish dish) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Supprimer " + dish.getName() + " ?")
                .setMessage("Cette action est irréversible.")
                .setPositiveButton("Supprimer", (d, w) ->
                        viewModel.deleteDish(dish.getId())
                                .observe(getViewLifecycleOwner(), ok -> {
                                    if (ok != null && ok) showSnack("Plat supprimé");
                                }))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void showSnack(String msg) {
        com.google.android.material.snackbar.Snackbar
                .make(binding.getRoot(), msg, com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}