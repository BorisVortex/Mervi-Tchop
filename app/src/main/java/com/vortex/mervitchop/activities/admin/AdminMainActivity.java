package com.vortex.mervitchop.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.activities.LoginActivity;
import com.vortex.mervitchop.databinding.ActivityAdminMainBinding;
import com.vortex.mervitchop.fragments.admin.AdminDashboardFragment;
import com.vortex.mervitchop.fragments.admin.AdminMenuFragment;
import com.vortex.mervitchop.fragments.admin.AdminOrdersFragment;
import com.vortex.mervitchop.utils.SessionManager;
import com.vortex.mervitchop.viewmodels.AuthViewModel;
import androidx.lifecycle.ViewModelProvider;

public class AdminMainActivity extends AppCompatActivity
        implements BottomNavigationView.OnItemSelectedListener {

    private ActivityAdminMainBinding binding;
    private AuthViewModel authViewModel;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding       = ActivityAdminMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel  = new ViewModelProvider(this).get(AuthViewModel.class);
        sessionManager = new SessionManager(this);

        setupUI();
        //loadFragment(new AdminDashboardFragment());
    }

    private void setupUI() {
        String name = sessionManager.getUserName();
        binding.tvAdminName.setText("Bonjour, " + name);
        binding.bottomNav.setOnItemSelectedListener(this);

        binding.btnLogout.setOnClickListener(v -> {
            authViewModel.logout();
            sessionManager.clearSession();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment fragment = null;
        int id = item.getItemId();

        if      (id == R.id.nav_dashboard) fragment = new AdminDashboardFragment();
        else if (id == R.id.nav_menu)      fragment = new AdminMenuFragment();
        else if (id == R.id.nav_orders)    fragment = new AdminOrdersFragment();
        if (fragment != null) loadFragment(fragment);
        return true;
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}