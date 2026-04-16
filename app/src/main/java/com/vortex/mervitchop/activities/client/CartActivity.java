package com.vortex.mervitchop.activities.client;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.vortex.mervitchop.adapters.CartAdapter;
import com.vortex.mervitchop.databinding.ActivityCartBinding;
import com.vortex.mervitchop.models.CartItem;
import com.vortex.mervitchop.models.Order;
import com.vortex.mervitchop.utils.SessionManager;
import com.vortex.mervitchop.viewmodels.CartViewModel;
import com.vortex.mervitchop.viewmodels.OrderViewModel;

import java.util.List;

public class CartActivity extends AppCompatActivity {
    private ActivityCartBinding binding;
    private CartViewModel cartViewModel;
    private OrderViewModel orderViewModel;
    private CartAdapter adapter;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        sessionManager = new SessionManager(this);

        setupRecyclerView();
        setupObservers();
        setupClickListeners();
    }

    private void setupRecyclerView() {
        adapter = new CartAdapter(
                item -> cartViewModel.updateQuantity(item.getDishId(), item.getQuantity() + 1),
                item -> {
                    if (item.getQuantity() > 1)
                        cartViewModel.updateQuantity(item.getDishId(), item.getQuantity() - 1);
                    else
                        cartViewModel.removeFromCart(item.getDishId());
                }
        );
        binding.rvCart.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCart.setAdapter(adapter);
    }

    private void setupObservers() {
        cartViewModel.getCartItems().observe(this, items -> {
            adapter.submitList(items);
            boolean empty = items == null || items.isEmpty();
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.layoutContent.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        cartViewModel.getTotalPrice().observe(this, total ->
                binding.tvTotal.setText(String.format("%,.0f FCFA", total)));

        cartViewModel.getItemCount().observe(this, count ->
                binding.tvItemCount.setText(count + " article(s)"));
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnOrder.setOnClickListener(v -> placeOrder());
        binding.btnClear.setOnClickListener(v -> cartViewModel.clearCart());
    }

    private void placeOrder() {
        List<CartItem> items = cartViewModel.getCartItems().getValue();
        double total = cartViewModel.getTotalPrice().getValue();
        String userId = sessionManager.getUserId();
        String userName = sessionManager.getUserName();
        String tableNumber = sessionManager.getTableNumber();

        if (items == null || items.isEmpty()) {
            Toast.makeText(this, "Votre panier est vide", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnOrder.setEnabled(false);
        Order order = new Order(userId, userName, tableNumber, items, total);

        orderViewModel.placeOrder(order).observe(this, success -> {
            binding.btnOrder.setEnabled(true);
            if (success) {
                cartViewModel.clearCart();
                Toast.makeText(this, "Commande passée avec succès! 🎉", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de la commande", Toast.LENGTH_SHORT).show();
            }
        });
    }
}