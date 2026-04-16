package com.vortex.mervitchop.fragments.client;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.vortex.mervitchop.adapters.CategoryAdapter;
import com.vortex.mervitchop.adapters.DishAdapter;
import com.vortex.mervitchop.databinding.FragmentHomeBinding;
import com.vortex.mervitchop.models.Dish;
import com.vortex.mervitchop.utils.SessionManager;
import com.vortex.mervitchop.viewmodels.CartViewModel;
import com.vortex.mervitchop.viewmodels.MenuViewModel;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private MenuViewModel menuViewModel;
    private CartViewModel cartViewModel;
    private DishAdapter popularAdapter;
    private CategoryAdapter categoryAdapter;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        menuViewModel = new ViewModelProvider(requireActivity()).get(MenuViewModel.class);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        sessionManager = new SessionManager(requireContext());

        setupHeader();
        setupCategoryRecycler();
        setupPopularRecycler();
        observeData();
    }

    private void setupHeader() {
        String name = sessionManager.getUserName();
        String table = sessionManager.getTableNumber();
        binding.tvGreeting.setText("Bonjour, " + name.split(" ")[0] + " 👋");
        binding.tvTable.setText("Table " + table);
    }

    private void setupCategoryRecycler() {
        categoryAdapter = new CategoryAdapter(category -> {
            // Navigue vers l'onglet Menu filtré par catégorie
            MenuFragment menuFragment = new MenuFragment();
            Bundle args = new Bundle();
            args.putString("category_id", category.getId());
            menuFragment.setArguments(args);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(com.vortex.mervitchop.R.id.fragment_container, menuFragment)
                    .addToBackStack(null)
                    .commit();
        });

        binding.rvCategories.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvCategories.setAdapter(categoryAdapter);
    }

    private void setupPopularRecycler() {
        popularAdapter = new DishAdapter(new DishAdapter.OnDishClickListener() {
            @Override
            public void onDishClick(Dish dish) {
                // Ouvre le détail du plat
            }

            @Override
            public void onAddToCart(Dish dish) {
                cartViewModel.addToCart(dish);
                showAddedSnack(dish.getName());
            }
        }, false);

        binding.rvPopularDishes.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvPopularDishes.setAdapter(popularAdapter);
    }

    private void observeData() {
        // Shimmer pendant le chargement
        binding.shimmerCategories.startShimmer();
        binding.shimmerPopular.startShimmer();

        menuViewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            binding.shimmerCategories.stopShimmer();
            binding.shimmerCategories.setVisibility(View.GONE);
            binding.rvCategories.setVisibility(View.VISIBLE);
            categoryAdapter.submitList(categories);
        });

        menuViewModel.getPopularDishes().observe(getViewLifecycleOwner(), dishes -> {
            binding.shimmerPopular.stopShimmer();
            binding.shimmerPopular.setVisibility(View.GONE);
            binding.rvPopularDishes.setVisibility(View.VISIBLE);
            popularAdapter.submitList(dishes);
            binding.tvPopularEmpty.setVisibility(
                    dishes == null || dishes.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void showAddedSnack(String dishName) {
        com.google.android.material.snackbar.Snackbar
                .make(binding.getRoot(), dishName + " ajouté au panier 🛒",
                        com.google.android.material.snackbar.Snackbar.LENGTH_SHORT)
                .setAction("Voir", v -> {
                    startActivity(new android.content.Intent(
                            requireContext(),
                            com.vortex.mervitchop.activities.client.CartActivity.class));
                }).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}