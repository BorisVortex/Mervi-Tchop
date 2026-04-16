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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;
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

public class MenuFragment extends Fragment {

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

        // Filtre par catégorie passé depuis HomeFragment
        if (getArguments() != null) {
            String catId = getArguments().getString("categoryId", "");
            if (!catId.isEmpty()) selectedCategoryId = catId;
        }

        setupRecyclerView();
        setupSearch();
        observeData();
    }

    private void setupRecyclerView() {
        dishAdapter = new DishAdapter(new DishAdapter.OnDishClickListener() {
            @Override
            public void onDishClick(Dish dish) {
                // Navigue vers le détail du plat
                Bundle args = new Bundle();
                args.putString("dishId", dish.getId());
                Navigation.findNavController(requireView())
                        .navigate(R.id.action_menu_to_detail, args);
            }

            @Override
            public void onAddToCart(Dish dish) {
                cartViewModel.addToCart(dish);
                Snackbar.make(binding.getRoot(),
                                dish.getName() + " ajouté ✅",
                                Snackbar.LENGTH_SHORT)
                        .setAction("Panier", v ->
                                Navigation.findNavController(requireView())
                                        .navigate(R.id.cartFragment))
                        .show();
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
                //boolean hasText = !s.isEmpty();
                boolean hasText = s.length() > 0;
                binding.ivClearSearch.setVisibility(hasText ? View.VISIBLE : View.GONE);
                applyFilter(s.toString());
            }
        });

        binding.ivClearSearch.setOnClickListener(v -> binding.etSearch.setText(""));
    }

    private void observeData() {
        // Chips catégories
        menuViewModel.getCategories().observe(getViewLifecycleOwner(), cats -> {
            binding.chipGroupCategories.removeAllViews();

            Chip allChip = buildChip("Tous", null);
            allChip.setChecked(selectedCategoryId == null);
            binding.chipGroupCategories.addView(allChip);

            for (Category c : cats) {
                Chip chip = buildChip(c.getName(), c.getId());
                if (c.getId().equals(selectedCategoryId)) chip.setChecked(true);
                binding.chipGroupCategories.addView(chip);
            }
        });

        // Plats
        binding.shimmerDishes.startShimmer();
        menuViewModel.getAllDishes().observe(getViewLifecycleOwner(), dishes -> {
            binding.shimmerDishes.stopShimmer();
            binding.shimmerDishes.setVisibility(View.GONE);
            binding.rvDishes.setVisibility(View.VISIBLE);
            allDishes = dishes != null ? dishes : new ArrayList<>();
            applyFilter(binding.etSearch.getText().toString());
        });
    }

    private Chip buildChip(String label, @Nullable String categoryId) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setChipBackgroundColorResource(R.color.chip_selector);
        chip.setOnCheckedChangeListener((v, checked) -> {
            if (checked) {
                selectedCategoryId = categoryId;
                applyFilter(binding.etSearch.getText().toString());
            }
        });
        return chip;
    }

    private void applyFilter(String query) {
        List<Dish> filtered = allDishes.stream()
                .filter(Dish::isAvailable)
                .filter(d -> selectedCategoryId == null
                        || d.getCategoryId().equals(selectedCategoryId))
                .filter(d -> query.isEmpty()
                        || d.getName().toLowerCase().contains(query.toLowerCase())
                        || (d.getDescription() != null
                        && d.getDescription().toLowerCase().contains(query.toLowerCase())))
                .collect(Collectors.toList());

        dishAdapter.submitList(filtered);
        binding.tvResultCount.setText(filtered.size() + " plat" + (filtered.size() > 1 ? "s" : ""));
        binding.layoutEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvDishes.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}