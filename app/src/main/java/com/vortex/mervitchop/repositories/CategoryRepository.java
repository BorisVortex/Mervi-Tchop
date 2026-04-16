package com.vortex.mervitchop.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.vortex.mervitchop.models.Category;
import com.vortex.mervitchop.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {
    private final FirebaseFirestore db;

    public CategoryRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public LiveData<List<Category>> getCategories() {
        MutableLiveData<List<Category>> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_CATEGORIES)
                .whereEqualTo("active", true)
                .orderBy("order", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        result.setValue(new ArrayList<>());
                        return;
                    }
                    List<Category> categories = snapshot.toObjects(Category.class);
                    result.setValue(categories);
                });
        return result;
    }

    public LiveData<Boolean> addCategory(Category category) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_CATEGORIES)
                .add(category)
                .addOnSuccessListener(ref -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
        return result;
    }

    public LiveData<Boolean> updateCategory(Category category) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_CATEGORIES)
                .document(category.getId())
                .set(category)
                .addOnSuccessListener(v -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
        return result;
    }

    public LiveData<Boolean> deleteCategory(String categoryId) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        db.collection(Constants.COLLECTION_CATEGORIES)
                .document(categoryId)
                .delete()
                .addOnSuccessListener(v -> result.setValue(true))
                .addOnFailureListener(e -> result.setValue(false));
        return result;
    }
}