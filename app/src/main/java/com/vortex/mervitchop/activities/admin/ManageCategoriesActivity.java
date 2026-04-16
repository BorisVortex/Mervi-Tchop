package com.vortex.mervitchop.activities.admin;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.vortex.mervitchop.adapters.CategoryAdapter;
import com.vortex.mervitchop.databinding.ActivityManageCategoriesBinding;
import com.vortex.mervitchop.databinding.BottomsheetCategoryBinding;
import com.vortex.mervitchop.models.Category;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.ImageUploader;
import com.vortex.mervitchop.viewmodels.MenuViewModel;

public class ManageCategoriesActivity extends AppCompatActivity {

    private ActivityManageCategoriesBinding binding;
    private MenuViewModel viewModel;
    private CategoryAdapter adapter;
    private Uri selectedImageUri;
    private BottomSheetDialog bottomSheet;
    private BottomsheetCategoryBinding bsBinding;
    private Category editingCategory = null;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    if (bsBinding != null) {
                        bsBinding.ivPreview.setImageURI(uri);
                        bsBinding.ivPreview.setVisibility(View.VISIBLE);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManageCategoriesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(MenuViewModel.class);

        setupToolbar();
        setupRecyclerView();
        observeCategories();

        binding.fabAddCategory.setOnClickListener(v -> openBottomSheet(null));
    }

    private void setupToolbar() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.tvTitle.setText("Gérer les catégories");
    }

    private void setupRecyclerView() {
        adapter = new CategoryAdapter(category -> openBottomSheet(category));
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCategories.setAdapter(adapter);
    }

    private void observeCategories() {
        viewModel.getCategories().observe(this, categories -> {
            adapter.submitList(categories);
            binding.tvCount.setText(categories.size() + " catégorie(s)");
            binding.layoutEmpty.setVisibility(categories.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void openBottomSheet(Category category) {
        editingCategory = category;
        selectedImageUri = null;

        bottomSheet = new BottomSheetDialog(this);
        bsBinding = BottomsheetCategoryBinding.inflate(LayoutInflater.from(this));
        bottomSheet.setContentView(bsBinding.getRoot());

        if (category != null) {
            // Mode édition
            bsBinding.tvBsTitle.setText("Modifier la catégorie");
            bsBinding.etCategoryName.setText(category.getName());
            bsBinding.etCategoryDesc.setText(category.getDescription());
            bsBinding.switchActive.setChecked(category.isActive());
            if (category.getImageUrl() != null && !category.getImageUrl().isEmpty()) {
                com.bumptech.glide.Glide.with(this)
                        .load(category.getImageUrl())
                        .into(bsBinding.ivPreview);
                bsBinding.ivPreview.setVisibility(View.VISIBLE);
            }
        } else {
            bsBinding.tvBsTitle.setText("Nouvelle catégorie");
            bsBinding.switchActive.setChecked(true);
        }

        bsBinding.btnChooseImage.setOnClickListener(v -> imagePicker.launch("image/*"));
        bsBinding.btnSave.setOnClickListener(v -> saveCategory());

        // Long press sur item existant → option suppression
        if (category != null) {
            bsBinding.btnDelete.setVisibility(View.VISIBLE);
            bsBinding.btnDelete.setOnClickListener(v -> {
                bottomSheet.dismiss();
                confirmDelete(category);
            });
        } else {
            bsBinding.btnDelete.setVisibility(View.GONE);
        }

        bottomSheet.show();
    }

    private void saveCategory() {
        String name = bsBinding.etCategoryName.getText().toString().trim();
        String desc = bsBinding.etCategoryDesc.getText().toString().trim();

        if (name.isEmpty()) {
            bsBinding.tilName.setError("Nom requis");
            return;
        }

        bsBinding.btnSave.setEnabled(false);
        bsBinding.progressBar.setVisibility(View.VISIBLE);

        if (selectedImageUri != null) {
            ImageUploader.uploadImage(selectedImageUri, Constants.STORAGE_CATEGORIES, new ImageUploader.UploadCallback() {
                @Override
                public void onSuccess(String url) {
                    persist(name, desc, url);
                }

                @Override
                public void onFailure(Exception e) {
                    bsBinding.btnSave.setEnabled(true);
                    bsBinding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(ManageCategoriesActivity.this, "Erreur image", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            String existingUrl = editingCategory != null ? editingCategory.getImageUrl() : null;
            persist(name, desc, existingUrl);
        }
    }

    private void persist(String name, String desc, String imageUrl) {
        Category cat;
        if (editingCategory != null) {
            cat = editingCategory;
            cat.setName(name);
            cat.setDescription(desc);
            if (imageUrl != null) cat.setImageUrl(imageUrl);
            cat.setActive(bsBinding.switchActive.isChecked());
        } else {
            cat = new Category(name, desc);
            cat.setImageUrl(imageUrl != null ? imageUrl : "");
            cat.setActive(bsBinding.switchActive.isChecked());
        }

        androidx.lifecycle.LiveData<Boolean> live = editingCategory != null
                ? viewModel.updateCategory(cat)
                : viewModel.addCategory(cat);

        live.observe(this, ok -> {
            if (ok != null) {
                bsBinding.progressBar.setVisibility(View.GONE);
                if (ok) {
                    Toast.makeText(this, "Catégorie enregistrée ✅", Toast.LENGTH_SHORT).show();
                    bottomSheet.dismiss();
                } else {
                    bsBinding.btnSave.setEnabled(true);
                    Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void confirmDelete(Category category) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer « " + category.getName() + " » ?")
                .setMessage("Tous les plats de cette catégorie resteront mais sans catégorie associée.")
                .setPositiveButton("Supprimer", (d, w) ->
                        viewModel.deleteCategory(category.getId()).observe(this, ok -> {
                            if (ok != null && ok)
                                Toast.makeText(this, "Catégorie supprimée", Toast.LENGTH_SHORT).show();
                        }))
                .setNegativeButton("Annuler", null)
                .show();
    }
}