package com.vortex.mervitchop.fragments.client;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vortex.mervitchop.databinding.ActivityMenuDetailBinding;
import com.vortex.mervitchop.models.Dish;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.viewmodels.CartViewModel;

public class MenuDetailFragment extends Fragment {

    private ActivityMenuDetailBinding binding;
    private CartViewModel cartViewModel;
    private Dish dish;
    private int quantity = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = ActivityMenuDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);

        String dishId = null;
        if (getArguments() != null) {
            dishId = getArguments().getString("dishId");
        }
        if (dishId == null || dishId.isEmpty()) {
            Navigation.findNavController(requireView()).popBackStack();
            return;
        }

        loadDish(dishId);
        setupClickListeners();
    }

    private void loadDish(String dishId) {
        binding.progressBar.setVisibility(View.VISIBLE);
        FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_DISHES)
                .document(dishId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (binding == null) return;
                    binding.progressBar.setVisibility(View.GONE);
                    if (doc.exists()) {
                        dish = doc.toObject(Dish.class);
                        populateUI();
                    } else {
                        Toast.makeText(requireContext(),
                                "Plat introuvable", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(requireView()).popBackStack();
                    }
                })
                .addOnFailureListener(e -> {
                    if (binding == null) return;
                    binding.progressBar.setVisibility(View.GONE);
                    Navigation.findNavController(requireView()).popBackStack();
                });
    }

    private void populateUI() {
        if (dish == null || binding == null) return;

        binding.tvDishName.setText(dish.getName());
        binding.tvDescription.setText(dish.getDescription());
        binding.tvPrice.setText(dish.getFormattedPrice());
        binding.tvCategory.setText(dish.getCategoryName());
        binding.tvPrepTime.setText("⏱ " + dish.getPreparationTime());
        binding.tvCalories.setText("🔥 " + dish.getCalories() + " kcal");
        binding.ratingBar.setRating((float) dish.getRating());
        binding.tvRatingCount.setText("(" + dish.getRatingCount() + " avis)");
        binding.tvPopularBadge.setVisibility(dish.isPopular() ? View.VISIBLE : View.GONE);

        if (!dish.isAvailable()) {
            binding.tvUnavailable.setVisibility(View.VISIBLE);
            binding.layoutQuantity.setVisibility(View.GONE);
            binding.btnAddToCart.setEnabled(false);
            binding.btnAddToCart.setText("Non disponible");
        }

        if (dish.getIngredients() != null && !dish.getIngredients().isEmpty()) {
            binding.tvIngredients.setText(String.join(" · ", dish.getIngredients()));
        } else {
            binding.layoutIngredients.setVisibility(View.GONE);
        }

        if (dish.getImageUrl() != null && !dish.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(dish.getImageUrl())
                    .centerCrop()
                    .into(binding.ivDish);
        }

        updateButtonTotal();
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v ->
                Navigation.findNavController(requireView()).popBackStack());

        binding.btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                binding.tvQuantity.setText(String.valueOf(quantity));
                updateButtonTotal();
            }
        });

        binding.btnPlus.setOnClickListener(v -> {
            quantity++;
            binding.tvQuantity.setText(String.valueOf(quantity));
            updateButtonTotal();
        });

        binding.btnAddToCart.setOnClickListener(v -> {
            if (dish == null) return;
            for (int i = 0; i < quantity; i++) cartViewModel.addToCart(dish);
            Toast.makeText(requireContext(),
                    quantity + "× " + dish.getName() + " ajouté(s) ✅",
                    Toast.LENGTH_SHORT).show();
            Navigation.findNavController(requireView()).popBackStack();
        });
    }

    private void updateButtonTotal() {
        if (dish == null || binding == null) return;
        double total = dish.getPrice() * quantity;
        binding.btnAddToCart.setText(
                String.format("Ajouter — %,.0f FCFA", total));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
