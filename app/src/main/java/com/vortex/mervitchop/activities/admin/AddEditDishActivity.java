package com.vortex.mervitchop.activities.admin;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import com.vortex.mervitchop.databinding.ActivityAddEditDishBinding;
import com.vortex.mervitchop.models.Category;
import com.vortex.mervitchop.models.Dish;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.ImageUploader;
import com.vortex.mervitchop.viewmodels.MenuViewModel;

import java.util.ArrayList;
import java.util.List;

public class AddEditDishActivity extends AppCompatActivity {
    private ActivityAddEditDishBinding binding;
    private MenuViewModel viewModel;
    private List<Category> categories = new ArrayList<>();
    private Uri selectedImageUri;
    private String existingImageUrl;
    private Dish editDish;
    private boolean isEditMode;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    binding.ivDishImage.setImageURI(uri);
                    binding.tvAddPhoto.setVisibility(View.GONE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditDishBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(MenuViewModel.class);

        isEditMode = getIntent().getBooleanExtra(Constants.KEY_IS_EDIT, false);
        if (isEditMode) {
            String dishId = getIntent().getStringExtra(Constants.KEY_DISH_ID);
            loadDishData(dishId);
            binding.tvTitle.setText("Modifier le plat");
        } else {
            binding.tvTitle.setText("Nouveau plat");
        }

        loadCategories();
        setupClickListeners();
    }

    private void loadCategories() {
        viewModel.getCategories().observe(this, cats -> {
            categories = cats;
            List<String> names = new ArrayList<>();
            for (Category c : cats) names.add(c.getName());
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_dropdown_item_1line, names);
            binding.actvCategory.setAdapter(adapter);
        });
    }

    private void loadDishData(String dishId) {
        // Récupère les données du plat et les pré-remplit
        // Simplifié ici — utiliser DishRepository directement
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.cardImage.setOnClickListener(v -> imagePicker.launch("image/*"));
        binding.btnSave.setOnClickListener(v -> saveDish());
        binding.switchAvailable.setChecked(true);
    }

    private void saveDish() {
        String name = binding.etDishName.getText().toString().trim();
        String desc = binding.etDescription.getText().toString().trim();
        String priceStr = binding.etPrice.getText().toString().trim();
        String catName = binding.actvCategory.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty() || catName.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        String categoryId = "";
        for (Category c : categories) {
            if (c.getName().equals(catName)) {
                categoryId = c.getId();
                break;
            }
        }

        String finalCategoryId = categoryId;
        Dish dish = isEditMode ? editDish : new Dish(name, desc, price, finalCategoryId);
        dish.setName(name);
        dish.setDescription(desc);
        dish.setPrice(price);
        dish.setCategoryId(finalCategoryId);
        dish.setCategoryName(catName);
        dish.setAvailable(binding.switchAvailable.isChecked());
        dish.setPopular(binding.switchPopular.isChecked());
        dish.setPreparationTime(binding.etPrepTime.getText().toString().trim());

        binding.btnSave.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        if (selectedImageUri != null) {
            ImageUploader.uploadImage(selectedImageUri, Constants.STORAGE_DISHES, new ImageUploader.UploadCallback() {
                @Override
                public void onSuccess(String downloadUrl) {
                    dish.setImageUrl(downloadUrl);
                    persistDish(dish);
                }

                @Override
                public void onFailure(Exception e) {
                    binding.btnSave.setEnabled(true);
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(AddEditDishActivity.this,
                            "Erreur upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            if (existingImageUrl != null) dish.setImageUrl(existingImageUrl);
            persistDish(dish);
        }
    }

    private void persistDish(Dish dish) {
        LiveData<Boolean> liveData = isEditMode ? viewModel.updateDish(dish) : viewModel.addDish(dish);
        liveData.observe(this, success -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnSave.setEnabled(true);
            if (success) {
                Toast.makeText(this, "Plat enregistré avec succès", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
            }
        });
    }
}