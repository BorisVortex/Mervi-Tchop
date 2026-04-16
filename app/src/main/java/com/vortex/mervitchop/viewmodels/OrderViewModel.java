package com.vortex.mervitchop.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.vortex.mervitchop.models.Order;
import com.vortex.mervitchop.repositories.OrderRepository;

import java.util.List;

public class OrderViewModel extends AndroidViewModel {
    private final OrderRepository repository;

    public OrderViewModel(@NonNull Application application) {
        super(application);
        repository = new OrderRepository();
    }

    public LiveData<Boolean> placeOrder(Order order) {
        return repository.placeOrder(order);
    }

    public LiveData<List<Order>> getAllOrders() {
        return repository.getAllOrders();
    }

    public LiveData<List<Order>> getOrdersByUser(String userId) {
        return repository.getOrdersByUser(userId);
    }

    public LiveData<List<Order>> getPendingOrders() {
        return repository.getPendingOrders();
    }

    public LiveData<Boolean> updateOrderStatus(String id, String s) {
        return repository.updateOrderStatus(id, s);
    }
}