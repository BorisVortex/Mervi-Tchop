package com.vortex.mervitchop.activities.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vortex.mervitchop.activities.LoginActivity;
import com.vortex.mervitchop.databinding.ActivityAdminProfileBinding;
import com.vortex.mervitchop.models.User;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.ImageUploader;
import com.vortex.mervitchop.utils.SessionManager;

public class AdminProfileActivity extends AppCompatActivity {

    private ActivityAdminProfileBinding binding;
    private SessionManager sessionManager;
    private User currentUser;

    private final ActivityResultLauncher<String> photoPicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) uploadPhoto(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        sessionManager = new SessionManager(this);

        setupToolbar();
        loadProfile();
        setupClickListeners();
    }

    private void setupToolbar() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.tvTitle.setText("Mon profil");
    }

    private void loadProfile() {
        String uid = sessionManager.getUserId();
        binding.progressBar.setVisibility(View.VISIBLE);

        FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    binding.progressBar.setVisibility(View.GONE);
                    if (doc.exists()) {
                        currentUser = doc.toObject(User.class);
                        populateUI();
                    }
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Erreur chargement profil", Toast.LENGTH_SHORT).show();
                });
    }

    private void populateUI() {
        if (currentUser == null) return;
        binding.etName.setText(currentUser.getName());
        binding.etEmail.setText(currentUser.getEmail());
        binding.etPhone.setText(currentUser.getPhone());
        binding.tvRole.setText("Administrateur");
        binding.tvEmail.setText(currentUser.getEmail());

        if (currentUser.getPhotoUrl() != null && !currentUser.getPhotoUrl().isEmpty()) {
            Glide.with(this).load(currentUser.getPhotoUrl())
                    .circleCrop()
                    .into(binding.ivAvatar);
        }
    }

    private void setupClickListeners() {
        binding.ivEditPhoto.setOnClickListener(v -> photoPicker.launch("image/*"));

        binding.btnSave.setOnClickListener(v -> {
            String name = binding.etName.getText().toString().trim();
            String phone = binding.etPhone.getText().toString().trim();
            if (name.isEmpty()) {
                binding.tilName.setError("Nom requis");
                return;
            }
            saveProfile(name, phone);
        });

        binding.btnChangePassword.setOnClickListener(v -> {
            String email = sessionManager.getUserId();
            FirebaseAuth.getInstance().sendPasswordResetEmail(
                            currentUser != null ? currentUser.getEmail() : "")
                    .addOnSuccessListener(v2 -> Toast.makeText(this,
                            "Email de réinitialisation envoyé", Toast.LENGTH_LONG).show())
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        binding.btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            sessionManager.clearSession();
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
        });
    }

    private void saveProfile(String name, String phone) {
        binding.btnSave.setEnabled(false);
        String uid = sessionManager.getUserId();
        FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_USERS)
                .document(uid)
                .update("name", name, "phone", phone)
                .addOnSuccessListener(v -> {
                    binding.btnSave.setEnabled(true);
                    sessionManager.saveSession(uid, name, sessionManager.getUserRole());
                    Toast.makeText(this, "Profil mis à jour ✅", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    binding.btnSave.setEnabled(true);
                    Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void uploadPhoto(Uri uri) {
        binding.progressBar.setVisibility(View.VISIBLE);
        ImageUploader.uploadImage(uri, Constants.STORAGE_USERS, new ImageUploader.UploadCallback() {
            @Override
            public void onSuccess(String url) {
                binding.progressBar.setVisibility(View.GONE);
                Glide.with(AdminProfileActivity.this).load(url).circleCrop().into(binding.ivAvatar);
                String uid = sessionManager.getUserId();
                FirebaseFirestore.getInstance()
                        .collection(Constants.COLLECTION_USERS)
                        .document(uid)
                        .update("photoUrl", url);
            }

            @Override
            public void onFailure(Exception e) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminProfileActivity.this,
                        "Erreur upload: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}