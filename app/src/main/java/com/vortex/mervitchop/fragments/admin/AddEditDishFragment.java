package com.vortex.mervitchop.fragments.admin;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.vortex.mervitchop.databinding.ActivityAddEditDishBinding;
import com.vortex.mervitchop.models.Category;
import com.vortex.mervitchop.models.Dish;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.ImageUploader;
import com.vortex.mervitchop.viewmodels.MenuViewModel;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AddEditDishFragment extends Fragment {

    private ActivityAddEditDishBinding binding;
    private MenuViewModel viewModel;
    private List<Category> categories = new ArrayList<>();
    private Uri selectedImageUri;
    private String existingImageUrl;
    private Dish editDish;
    private boolean isEditMode;
    private String dishIdArg;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    binding.ivDishImage.setImageURI(uri);
                    binding.layoutAddPhoto.setVisibility(View.GONE);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = ActivityAddEditDishBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MenuViewModel.class);

        // Récupère les arguments Safe Args
        if (getArguments() != null) {
            dishIdArg = getArguments().getString("dishId", "");
            isEditMode = getArguments().getBoolean("isEdit", false);
        }

        binding.tvTitle.setText(isEditMode ? "Modifier le plat" : "Nouveau plat");

        loadCategories();
        setupClickListeners();

        if (isEditMode && dishIdArg != null && !dishIdArg.isEmpty()) {
            loadExistingDish(dishIdArg);
        }
    }

    private void loadCategories() {
        viewModel.getCategories().observe(getViewLifecycleOwner(), cats -> {
            categories = cats != null ? cats : new ArrayList<>();
            List<String> names = new ArrayList<>();
            for (Category c : categories) names.add(c.getName());
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    names);
            binding.actvCategory.setAdapter(adapter);

            // Si mode édition, pré-sélectionner la catégorie du plat
            if (isEditMode && editDish != null) {
                binding.actvCategory.setText(editDish.getCategoryName(), false);
            }
        });
    }

    private void loadExistingDish(String dishId) {
        binding.progressBar.setVisibility(View.VISIBLE);
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_DISHES)
                .document(dishId)
                .get()
                .addOnSuccessListener(doc -> {
                    binding.progressBar.setVisibility(View.GONE);
                    if (doc.exists()) {
                        editDish = doc.toObject(Dish.class);
                        populateForm();
                    }
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(requireContext(),
                            "Impossible de charger le plat", Toast.LENGTH_SHORT).show();
                });
    }

    private void populateForm() {
        if (editDish == null) return;
        binding.etDishName.setText(editDish.getName());
        binding.etDescription.setText(editDish.getDescription());
        binding.etPrice.setText(String.valueOf((int) editDish.getPrice()));
        binding.etPrepTime.setText(editDish.getPreparationTime()
                != null ? editDish.getPreparationTime().replace(" min", "") : "");
        binding.actvCategory.setText(editDish.getCategoryName(), false);
        binding.switchAvailable.setChecked(editDish.isAvailable());
        binding.switchPopular.setChecked(editDish.isPopular());

        existingImageUrl = editDish.getImageUrl();
        if (existingImageUrl != null && !existingImageUrl.isEmpty()) {
            Glide.with(this)
                    .load(existingImageUrl)
                    .centerCrop()
                    .into(binding.ivDishImage);
            binding.layoutAddPhoto.setVisibility(View.GONE);
        }
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v ->
                Navigation.findNavController(requireView()).popBackStack());

        binding.cardImage.setOnClickListener(v -> imagePicker.launch("image/*"));

        binding.btnSave.setOnClickListener(v -> validateAndSave());
    }

    private void validateAndSave() {
        String name = binding.etDishName.getText().toString().trim();
        String desc = binding.etDescription.getText().toString().trim();
        String priceStr = binding.etPrice.getText().toString().trim();
        String catName = binding.actvCategory.getText().toString().trim();
        String prepTime = binding.etPrepTime.getText().toString().trim();

        if (name.isEmpty()) {
            binding.tilDishName.setError("Nom requis");
            return;
        }
        if (priceStr.isEmpty()) {
            binding.tilPrice.setError("Prix requis");
            return;
        }
        if (catName.isEmpty()) {
            binding.tilCategory.setError("Catégorie requise");
            return;
        }
        binding.tilDishName.setError(null);
        binding.tilPrice.setError(null);
        binding.tilCategory.setError(null);

        double price = Double.parseDouble(priceStr);
        String categoryId = "";
        for (Category c : categories) {
            if (c.getName().equals(catName)) {
                categoryId = c.getId();
                break;
            }
        }

        Dish dish = isEditMode && editDish != null
                ? editDish
                : new Dish(name, desc, price, categoryId);

        dish.setName(name);
        dish.setDescription(desc);
        dish.setPrice(price);
        dish.setCategoryId(categoryId);
        dish.setCategoryName(catName);
        dish.setAvailable(binding.switchAvailable.isChecked());
        dish.setPopular(binding.switchPopular.isChecked());
        dish.setPreparationTime(prepTime.isEmpty() ? "—" : prepTime + " min");
        dish.setUpdatedAt(new Date());

        binding.btnSave.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        if (selectedImageUri != null) {
            ImageUploader.uploadImage(selectedImageUri, Constants.STORAGE_DISHES,
                    new ImageUploader.UploadCallback() {
                        @Override
                        public void onSuccess(String url) {
                            dish.setImageUrl(url);
                            persistDish(dish);
                        }

                        @Override
                        public void onFailure(Exception e) {
                            resetSaveState();
                            Toast.makeText(requireContext(),
                                    "Erreur upload image: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            if (existingImageUrl != null) dish.setImageUrl(existingImageUrl);
            persistDish(dish);
        }
    }

    private void persistDish(Dish dish) {
        androidx.lifecycle.LiveData<Boolean> liveData = isEditMode
                ? viewModel.updateDish(dish)
                : viewModel.addDish(dish);

        liveData.observe(getViewLifecycleOwner(), ok -> {
            resetSaveState();
            if (ok != null && ok) {
                Toast.makeText(requireContext(),
                        isEditMode ? "Plat modifié ✅" : "Plat ajouté ✅",
                        Toast.LENGTH_SHORT).show();
                Navigation.findNavController(requireView()).popBackStack();
            } else {
                Toast.makeText(requireContext(),
                        "Erreur d'enregistrement", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resetSaveState() {
        if (binding != null) {
            binding.btnSave.setEnabled(true);
            binding.progressBar.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}