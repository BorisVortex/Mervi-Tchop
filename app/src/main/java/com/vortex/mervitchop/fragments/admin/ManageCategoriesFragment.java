package com.vortex.mervitchop.fragments.admin;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.vortex.mervitchop.adapters.CategoryAdapter;
import com.vortex.mervitchop.databinding.ActivityManageCategoriesBinding;
import com.vortex.mervitchop.databinding.BottomsheetCategoryBinding;
import com.vortex.mervitchop.models.Category;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.ImageUploader;
import com.vortex.mervitchop.viewmodels.MenuViewModel;

public class ManageCategoriesFragment extends Fragment {

    private ActivityManageCategoriesBinding binding;
    private MenuViewModel viewModel;
    private CategoryAdapter adapter;
    private BottomSheetDialog bottomSheet;
    private BottomsheetCategoryBinding bsBinding;
    private Uri selectedImageUri;
    private Category editingCategory;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null && bsBinding != null) {
                    selectedImageUri = uri;
                    bsBinding.ivPreview.setImageURI(uri);
                    bsBinding.ivPreview.setVisibility(View.VISIBLE);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = ActivityManageCategoriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MenuViewModel.class);

        setupToolbar();
        setupRecyclerView();
        observeCategories();

        binding.fabAddCategory.setOnClickListener(v -> openBottomSheet(null));
    }

    private void setupToolbar() {
        binding.btnBack.setOnClickListener(v ->
                Navigation.findNavController(requireView()).popBackStack());
    }

    private void setupRecyclerView() {
        adapter = new CategoryAdapter(category -> openBottomSheet(category));
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCategories.setAdapter(adapter);
    }

    private void observeCategories() {
        viewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            adapter.submitList(categories);
            int n = categories != null ? categories.size() : 0;
            binding.tvCount.setText(n + " catégorie(s)");
            binding.layoutEmpty.setVisibility(n == 0 ? View.VISIBLE : View.GONE);
        });
    }

    private void openBottomSheet(@Nullable Category category) {
        editingCategory  = category;
        selectedImageUri = null;

        bottomSheet = new BottomSheetDialog(requireContext());
        bsBinding   = BottomsheetCategoryBinding.inflate(getLayoutInflater());
        bottomSheet.setContentView(bsBinding.getRoot());

        if (category != null) {
            bsBinding.tvBsTitle.setText("Modifier la catégorie");
            bsBinding.etCategoryName.setText(category.getName());
            bsBinding.etCategoryDesc.setText(category.getDescription());
            bsBinding.switchActive.setChecked(category.isActive());
            if (category.getImageUrl() != null && !category.getImageUrl().isEmpty()) {
                Glide.with(this).load(category.getImageUrl()).into(bsBinding.ivPreview);
                bsBinding.ivPreview.setVisibility(View.VISIBLE);
            }
            bsBinding.btnDelete.setVisibility(View.VISIBLE);
            bsBinding.btnDelete.setOnClickListener(v -> {
                bottomSheet.dismiss();
                confirmDelete(category);
            });
        } else {
            bsBinding.tvBsTitle.setText("Nouvelle catégorie");
            bsBinding.switchActive.setChecked(true);
            bsBinding.btnDelete.setVisibility(View.GONE);
        }

        bsBinding.btnChooseImage.setOnClickListener(v -> imagePicker.launch("image/*"));
        bsBinding.btnSave.setOnClickListener(v -> saveCategory());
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
            ImageUploader.uploadImage(selectedImageUri, Constants.STORAGE_CATEGORIES,
                    new ImageUploader.UploadCallback() {
                        @Override
                        public void onSuccess(String url) { persist(name, desc, url); }
                        @Override
                        public void onFailure(Exception e) {
                            resetBsState();
                            Toast.makeText(requireContext(),
                                    "Erreur image", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            String url = editingCategory != null ? editingCategory.getImageUrl() : "";
            persist(name, desc, url);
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

        live.observe(getViewLifecycleOwner(), ok -> {
            resetBsState();
            if (ok != null && ok) {
                Toast.makeText(requireContext(),
                        "Catégorie enregistrée ✅", Toast.LENGTH_SHORT).show();
                bottomSheet.dismiss();
            } else {
                Toast.makeText(requireContext(),
                        "Erreur d'enregistrement", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete(Category category) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Supprimer « " + category.getName() + " » ?")
                .setMessage("Cette action est irréversible.")
                .setPositiveButton("Supprimer", (d, w) ->
                        viewModel.deleteCategory(category.getId())
                                .observe(getViewLifecycleOwner(), ok -> {
                                    if (ok != null && ok)
                                        Toast.makeText(requireContext(),
                                                "Catégorie supprimée", Toast.LENGTH_SHORT).show();
                                }))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void resetBsState() {
        if (bsBinding != null) {
            bsBinding.btnSave.setEnabled(true);
            bsBinding.progressBar.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}