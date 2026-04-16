package com.vortex.mervitchop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.vortex.mervitchop.activities.admin.AdminMainActivity;
import com.vortex.mervitchop.activities.client.ClientMainActivity;
import com.vortex.mervitchop.databinding.ActivityRegisterBinding;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.SessionManager;
import com.vortex.mervitchop.viewmodels.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private AuthViewModel viewModel;
    private SessionManager sessionManager;
    private String selectedRole = Constants.ROLE_CLIENT;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        sessionManager = new SessionManager(this);

        setupRoleToggle();
        setupObservers();
        setupClickListeners();
    }

    private void setupRoleToggle() {
        // Par défaut : Client sélectionné
        binding.cardClient.setStrokeColor(getColor(com.vortex.mervitchop.R.color.primary));
        binding.cardAdmin.setStrokeColor(getColor(com.vortex.mervitchop.R.color.divider));

        binding.cardClient.setOnClickListener(v -> {
            selectedRole = Constants.ROLE_CLIENT;
            binding.cardClient.setStrokeColor(getColor(com.vortex.mervitchop.R.color.primary));
            binding.cardAdmin.setStrokeColor(getColor(com.vortex.mervitchop.R.color.divider));
            binding.cardClient.setCardBackgroundColor(getColor(com.vortex.mervitchop.R.color.primary_light));
            binding.cardAdmin.setCardBackgroundColor(getColor(com.vortex.mervitchop.R.color.surface));
            // Masque le champ numéro de table pour les clients
            binding.tilTableNumber.setVisibility(View.VISIBLE);
            binding.tilAdminCode.setVisibility(View.GONE);
        });

        binding.cardAdmin.setOnClickListener(v -> {
            selectedRole = Constants.ROLE_ADMIN;
            binding.cardAdmin.setStrokeColor(getColor(com.vortex.mervitchop.R.color.primary));
            binding.cardClient.setStrokeColor(getColor(com.vortex.mervitchop.R.color.divider));
            binding.cardAdmin.setCardBackgroundColor(getColor(com.vortex.mervitchop.R.color.primary_light));
            binding.cardClient.setCardBackgroundColor(getColor(com.vortex.mervitchop.R.color.surface));
            binding.tilTableNumber.setVisibility(View.GONE);
            binding.tilAdminCode.setVisibility(View.VISIBLE);
        });
    }

    private void setupObservers() {
        viewModel.getLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnRegister.setEnabled(!isLoading);
        });
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnRegister.setOnClickListener(v -> attemptRegister());
        binding.tvLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirm = binding.etConfirmPassword.getText().toString().trim();

        // Validation
        if (name.isEmpty()) {
            binding.tilName.setError("Nom requis");
            return;
        }
        if (email.isEmpty()) {
            binding.tilEmail.setError("Email requis");
            return;
        }
        if (password.length() < 6) {
            binding.tilPassword.setError("Minimum 6 caractères");
            return;
        }
        if (!password.equals(confirm)) {
            binding.tilConfirmPassword.setError("Les mots de passe ne correspondent pas");
            return;
        }

        // Validation code admin
        if (Constants.ROLE_ADMIN.equals(selectedRole)) {
            String code = binding.etAdminCode.getText().toString().trim();
            if (!"MERVI2024".equals(code)) {
                binding.tilAdminCode.setError("Code administrateur invalide");
                return;
            }
        }

        clearErrors();

        viewModel.register(name, email, password, selectedRole).observe(this, result -> {
            if (result.success) {
                sessionManager.saveSession(
                        result.data.getUid(),
                        result.data.getName(),
                        result.data.getRole()
                );
                // Sauvegarde numéro de table pour les clients
                if (Constants.ROLE_CLIENT.equals(selectedRole)) {
                    String table = binding.etTableNumber.getText().toString().trim();
                    sessionManager.saveTableNumber(table.isEmpty() ? "1" : table);
                }
                if (result.data.isAdmin()) {
                    go(AdminMainActivity.class);
                } else {
                    go(ClientMainActivity.class);
                }
            } else {
                Toast.makeText(this, result.error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearErrors() {
        binding.tilName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);
    }

    private void go(Class<?> cls) {
        startActivity(new Intent(this, cls));
        finishAffinity();
    }
}