package com.vortex.mervitchop.fragments.client;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.vortex.mervitchop.R;
import com.vortex.mervitchop.adapters.CartAdapter;
import com.vortex.mervitchop.databinding.ActivityCartBinding;
import com.vortex.mervitchop.models.CartItem;
import com.vortex.mervitchop.models.Order;
import com.vortex.mervitchop.utils.SessionManager;
import com.vortex.mervitchop.viewmodels.CartViewModel;
import com.vortex.mervitchop.viewmodels.OrderViewModel;

import java.util.List;

public class CartFragment extends Fragment {

    private ActivityCartBinding binding;
    private CartViewModel cartViewModel;
    private OrderViewModel orderViewModel;
    private CartAdapter adapter;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = ActivityCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);
        sessionManager = new SessionManager(requireContext());

        setupRecyclerView();
        setupObservers();
        setupClickListeners();
    }

    private void setupRecyclerView() {
        adapter = new CartAdapter(
                item -> cartViewModel.updateQuantity(
                        item.getDishId(), item.getQuantity() + 1),
                item -> {
                    if (item.getQuantity() > 1)
                        cartViewModel.updateQuantity(
                                item.getDishId(), item.getQuantity() - 1);
                    else
                        cartViewModel.removeFromCart(item.getDishId());
                });
        binding.rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCart.setAdapter(adapter);
    }

    private void setupObservers() {
        cartViewModel.getCartItems().observe(getViewLifecycleOwner(), items -> {
            adapter.submitList(items);
            boolean empty = items == null || items.isEmpty();
            binding.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.layoutContent.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        cartViewModel.getTotalPrice().observe(getViewLifecycleOwner(), total ->
                binding.tvTotal.setText(String.format("%,.0f FCFA", total)));

        cartViewModel.getItemCount().observe(getViewLifecycleOwner(), count ->
                binding.tvItemCount.setText(count + " article(s)"));
    }

    private void setupClickListeners() {
        binding.btnBack.setOnClickListener(v ->
                Navigation.findNavController(requireView()).popBackStack());

        binding.btnClear.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Vider le panier ?")
                    .setMessage("Tous les articles seront supprimés.")
                    .setPositiveButton("Vider", (d, w) -> cartViewModel.clearCart())
                    .setNegativeButton("Annuler", null)
                    .show();
        });

        binding.btnOrder.setOnClickListener(v -> placeOrder());
    }

    private void placeOrder() {
        List<CartItem> items = cartViewModel.getCartItems().getValue();
        Double total = cartViewModel.getTotalPrice().getValue();
        if (items == null || items.isEmpty()) {
            Toast.makeText(requireContext(), "Panier vide", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = sessionManager.getUserId();
        String userName = sessionManager.getUserName();
        String tableNumber = sessionManager.getTableNumber();

        // Récupère la note éventuelle
        String note = "";
        if (binding.etOrderNote != null) {
            note = binding.etOrderNote.getText().toString().trim();
        }

        Order order = new Order(userId, userName, tableNumber, items, total != null ? total : 0);
        order.setNotes(note);

        binding.btnOrder.setEnabled(false);

        orderViewModel.placeOrder(order).observe(getViewLifecycleOwner(), ok -> {
            if (binding == null) return;
            binding.btnOrder.setEnabled(true);
            if (ok != null && ok) {
                String orderId = order.getId() != null ? order.getId() : "";
                cartViewModel.clearCart();
                Toast.makeText(requireContext(),
                        "Commande envoyée ! 🎉", Toast.LENGTH_SHORT).show();

                // Navigation vers le suivi de commande
                Bundle args = new Bundle();
                args.putString("orderId", orderId);
                Navigation.findNavController(requireView())
                        .navigate(R.id.action_cart_to_tracking, args);
            } else {
                Toast.makeText(requireContext(),
                        "Erreur lors de la commande", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
