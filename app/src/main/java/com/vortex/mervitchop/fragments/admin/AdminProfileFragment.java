package com.vortex.mervitchop.fragments.admin;

import android.content.Intent;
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
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vortex.mervitchop.activities.LoginActivity;
import com.vortex.mervitchop.databinding.ActivityAdminProfileBinding;
import com.vortex.mervitchop.models.User;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.ImageUploader;
import com.vortex.mervitchop.utils.SessionManager;

public class AdminProfileFragment extends Fragment {

    private ActivityAdminProfileBinding binding;
    private SessionManager sessionManager;
    private User currentUser;

    private final ActivityResultLauncher<String> photoPicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) uploadPhoto(uri);
                    });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = ActivityAdminProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new SessionManager(requireContext());

        loadProfile();
        setupClickListeners();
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
                    Toast.makeText(requireContext(),
                            "Erreur chargement profil", Toast.LENGTH_SHORT).show();
                });
    }

    private void populateUI() {
        if (currentUser == null) return;
        binding.etName.setText(currentUser.getName());
        binding.etEmail.setText(currentUser.getEmail());
        binding.etPhone.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "");
        binding.tvEmail.setText(currentUser.getEmail());
        binding.tvRole.setText("Administrateur");

        if (currentUser.getPhotoUrl() != null && !currentUser.getPhotoUrl().isEmpty()) {
            Glide.with(this)
                    .load(currentUser.getPhotoUrl())
                    .circleCrop()
                    .into(binding.ivAvatar);
        }
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v ->
                Navigation.findNavController(requireView()).popBackStack());

        binding.ivEditPhoto.setOnClickListener(v -> photoPicker.launch("image/*"));

        binding.btnSave.setOnClickListener(v -> {
            String name = binding.etName.getText().toString().trim();
            String phone = binding.etPhone.getText().toString().trim();
            if (name.isEmpty()) {
                binding.tilName.setError("Nom requis");
                return;
            }
            binding.tilName.setError(null);
            saveProfile(name, phone);
        });

        binding.btnChangePassword.setOnClickListener(v -> {
            if (currentUser == null) return;
            FirebaseAuth.getInstance()
                    .sendPasswordResetEmail(currentUser.getEmail())
                    .addOnSuccessListener(v2 -> Toast.makeText(requireContext(),
                            "Email de réinitialisation envoyé ✉️", Toast.LENGTH_LONG).show())
                    .addOnFailureListener(e -> Toast.makeText(requireContext(),
                            "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        binding.btnLogout.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Se déconnecter")
                    .setMessage("Voulez-vous vraiment vous déconnecter ?")
                    .setPositiveButton("Déconnecter", (d, w) -> {
                        FirebaseAuth.getInstance().signOut();
                        sessionManager.clearSession();
                        startActivity(new Intent(requireContext(), LoginActivity.class));
                        requireActivity().finishAffinity();
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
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
                    if (binding == null) return;
                    binding.btnSave.setEnabled(true);
                    sessionManager.saveSession(uid, name, sessionManager.getUserRole());
                    Toast.makeText(requireContext(),
                            "Profil mis à jour ✅", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    if (binding == null) return;
                    binding.btnSave.setEnabled(true);
                    Toast.makeText(requireContext(),
                            "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void uploadPhoto(Uri uri) {
        binding.progressBar.setVisibility(View.VISIBLE);
        ImageUploader.uploadImage(uri, Constants.STORAGE_USERS,
                new ImageUploader.UploadCallback() {
                    @Override
                    public void onSuccess(String url) {
                        if (binding == null) return;
                        binding.progressBar.setVisibility(View.GONE);
                        Glide.with(AdminProfileFragment.this)
                                .load(url).circleCrop().into(binding.ivAvatar);
                        String uid = sessionManager.getUserId();
                        FirebaseFirestore.getInstance()
                                .collection(Constants.COLLECTION_USERS)
                                .document(uid).update("photoUrl", url);
                    }

                    @Override
                    public void onFailure(Exception e) {
                        if (binding == null) return;
                        binding.progressBar.setVisibility(View.GONE);
                        Toast.makeText(requireContext(),
                                "Erreur upload", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
