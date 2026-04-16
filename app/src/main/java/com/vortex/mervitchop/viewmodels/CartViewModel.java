package com.vortex.mervitchop.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.vortex.mervitchop.models.CartItem;
import com.vortex.mervitchop.models.Dish;

import java.util.ArrayList;
import java.util.List;

public class CartViewModel extends AndroidViewModel {
    private final MutableLiveData<List<CartItem>> cartItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Double> totalPrice = new MutableLiveData<>(0.0);
    private final MutableLiveData<Integer> itemCount = new MutableLiveData<>(0);

    public CartViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<CartItem>> getCartItems() {
        return cartItems;
    }

    public LiveData<Double> getTotalPrice() {
        return totalPrice;
    }

    public LiveData<Integer> getItemCount() {
        return itemCount;
    }

    public void addToCart(Dish dish) {
        List<CartItem> current = new ArrayList<>(cartItems.getValue());
        boolean found = false;
        for (CartItem item : current) {
            if (item.getDishId().equals(dish.getId())) {
                item.setQuantity(item.getQuantity() + 1);
                found = true;
                break;
            }
        }
        if (!found) current.add(new CartItem(dish, 1));
        updateCart(current);
    }

    public void removeFromCart(String dishId) {
        List<CartItem> current = new ArrayList<>(cartItems.getValue());
        current.removeIf(item -> item.getDishId().equals(dishId));
        updateCart(current);
    }

    public void updateQuantity(String dishId, int quantity) {
        List<CartItem> current = new ArrayList<>(cartItems.getValue());
        if (quantity <= 0) {
            removeFromCart(dishId);
            return;
        }
        for (CartItem item : current) {
            if (item.getDishId().equals(dishId)) {
                item.setQuantity(quantity);
                break;
            }
        }
        updateCart(current);
    }

    public void clearCart() {
        updateCart(new ArrayList<>());
    }

    private void updateCart(List<CartItem> items) {
        cartItems.setValue(items);
        double total = 0;
        int count = 0;
        for (CartItem item : items) {
            total += item.getSubTotal();
            count += item.getQuantity();
        }
        totalPrice.setValue(total);
        itemCount.setValue(count);
    }

    public boolean isCartEmpty() {
        List<CartItem> items = cartItems.getValue();
        return items == null || items.isEmpty();
    }
}