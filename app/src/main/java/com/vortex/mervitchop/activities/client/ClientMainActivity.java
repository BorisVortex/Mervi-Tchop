package com.vortex.mervitchop.activities.client;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.databinding.ActivityClientMainBinding;
import com.vortex.mervitchop.fragments.client.HomeFragment;
import com.vortex.mervitchop.fragments.client.MenuFragment;
import com.vortex.mervitchop.fragments.client.ProfileFragment;
import com.vortex.mervitchop.utils.SessionManager;
import com.vortex.mervitchop.viewmodels.CartViewModel;

public class ClientMainActivity extends AppCompatActivity
        implements BottomNavigationView.OnItemSelectedListener {

    private ActivityClientMainBinding binding;
    private CartViewModel cartViewModel;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityClientMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        sessionManager = new SessionManager(this);

        setupUI();
        loadFragment(new HomeFragment());
    }

    private void setupUI() {
        binding.bottomNav.setOnItemSelectedListener(this);
        String table = sessionManager.getTableNumber();
        binding.tvTableNumber.setText("Table " + table);

        binding.fabCart.setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));

        // Badge panier
        cartViewModel.getItemCount().observe(this, count -> {
            if (count > 0) {
                binding.tvCartBadge.setVisibility(android.view.View.VISIBLE);
                binding.tvCartBadge.setText(String.valueOf(count));
            } else {
                binding.tvCartBadge.setVisibility(android.view.View.GONE);
            }
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment fragment = null;
        int id = item.getItemId();
        if (id == R.id.nav_home) fragment = new HomeFragment();
        else if (id == R.id.nav_menu) fragment = new MenuFragment();
        else if (id == R.id.nav_profile) fragment = new ProfileFragment();
        if (fragment != null) loadFragment(fragment);
        return true;
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    public CartViewModel getCartViewModel() {
        return cartViewModel;
    }
}