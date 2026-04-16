package com.vortex.mervitchop.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.vortex.mervitchop.models.Order;
import com.vortex.mervitchop.utils.Constants;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OrderRepository {
    private final FirebaseFirestore db;

    public OrderRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public LiveData<Boolean> placeOrder(Order order) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_ORDERS)
                .add(order)
                .addOnSuccessListener(ref -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
        return result;
    }

    public LiveData<List<Order>> getAllOrders() {
        MutableLiveData<List<Order>> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_ORDERS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        result.setValue(new ArrayList<>());
                        return;
                    }
                    result.setValue(snapshot.toObjects(Order.class));
                });
        return result;
    }

    public LiveData<List<Order>> getOrdersByUser(String userId) {
        MutableLiveData<List<Order>> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_ORDERS)
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        result.setValue(new ArrayList<>());
                        return;
                    }
                    result.setValue(snapshot.toObjects(Order.class));
                });
        return result;
    }

    public LiveData<List<Order>> getPendingOrders() {
        MutableLiveData<List<Order>> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_ORDERS)
                .whereEqualTo("status", Constants.STATUS_PENDING)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        result.setValue(new ArrayList<>());
                        return;
                    }
                    result.setValue(snapshot.toObjects(Order.class));
                });
        return result;
    }

    public LiveData<Boolean> updateOrderStatus(String orderId, String newStatus) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_ORDERS)
                .document(orderId)
                .update("status", newStatus, "updatedAt", new Date())
                .addOnSuccessListener(v -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
        return result;
    }
}