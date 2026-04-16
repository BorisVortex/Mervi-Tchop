package com.vortex.mervitchop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.vortex.mervitchop.activities.admin.AdminMainActivity;
import com.vortex.mervitchop.activities.client.ClientMainActivity;
import com.vortex.mervitchop.databinding.ActivityLoginBinding;
import com.vortex.mervitchop.utils.SessionManager;
import com.vortex.mervitchop.viewmodels.AuthViewModel;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        sessionManager = new SessionManager(this);

        setupObservers();
        setupClickListeners();
    }

    private void setupObservers() {
        viewModel.getLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnLogin.setEnabled(!isLoading);
        });
    }

    private void setupClickListeners() {
        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            binding.tilEmail.setError("Email requis");
            return;
        }
        if (password.isEmpty()) {
            binding.tilPassword.setError("Mot de passe requis");
            return;
        }
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        viewModel.login(email, password).observe(this, result -> {
            if (result.success) {
                sessionManager.saveSession(
                        result.data.getUid(),
                        result.data.getName(),
                        result.data.getRole()
                );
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

    private void go(Class<?> cls) {
        startActivity(new Intent(this, cls));
        finish();
    }
}