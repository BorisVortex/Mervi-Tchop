package com.vortex.mervitchop.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.vortex.mervitchop.models.Dish;
import com.vortex.mervitchop.utils.Constants;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DishRepository {
    private final FirebaseFirestore db;

    public DishRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public LiveData<List<Dish>> getAllDishes() {
        MutableLiveData<List<Dish>> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_DISHES)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        result.setValue(new ArrayList<>());
                        return;
                    }
                    result.setValue(snapshot.toObjects(Dish.class));
                });
        return result;
    }

    public LiveData<List<Dish>> getDishesByCategory(String categoryId) {
        MutableLiveData<List<Dish>> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_DISHES)
                .whereEqualTo("categoryId", categoryId)
                .whereEqualTo("available", true)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        result.setValue(new ArrayList<>());
                        return;
                    }
                    result.setValue(snapshot.toObjects(Dish.class));
                });
        return result;
    }

    public LiveData<List<Dish>> getPopularDishes() {
        MutableLiveData<List<Dish>> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_DISHES)
                .whereEqualTo("popular", true)
                .whereEqualTo("available", true)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        result.setValue(new ArrayList<>());
                        return;
                    }
                    result.setValue(snapshot.toObjects(Dish.class));
                });
        return result;
    }

    public LiveData<Boolean> addDish(Dish dish) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_DISHES)
                .add(dish)
                .addOnSuccessListener(ref -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
        return result;
    }

    public LiveData<Boolean> updateDish(Dish dish) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        dish.setUpdatedAt(new Date());
        db.collection(Constants.COLLECTION_DISHES)
                .document(dish.getId())
                .set(dish)
                .addOnSuccessListener(v -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
        return result;
    }

    public LiveData<Boolean> toggleAvailability(String dishId, boolean available) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_DISHES)
                .document(dishId)
                .update("available", available, "updatedAt", new Date())
                .addOnSuccessListener(v -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
        return result;
    }

    public LiveData<Boolean> deleteDish(String dishId) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_DISHES)
                .document(dishId)
                .delete()
                .addOnSuccessListener(v -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
        return result;
    }
}