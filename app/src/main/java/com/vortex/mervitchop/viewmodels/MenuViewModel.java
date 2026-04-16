package com.vortex.mervitchop.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.vortex.mervitchop.models.Category;
import com.vortex.mervitchop.models.Dish;
import com.vortex.mervitchop.repositories.CategoryRepository;
import com.vortex.mervitchop.repositories.DishRepository;

import java.util.List;

public class MenuViewModel extends AndroidViewModel {
    private final CategoryRepository categoryRepo;
    private final DishRepository dishRepo;

    public MenuViewModel(@NonNull Application application) {
        super(application);
        categoryRepo = new CategoryRepository();
        dishRepo = new DishRepository();
    }

    public LiveData<List<Category>> getCategories() {
        return categoryRepo.getCategories();
    }

    public LiveData<List<Dish>> getAllDishes() {
        return dishRepo.getAllDishes();
    }

    public LiveData<List<Dish>> getDishesByCategory(String categoryId) {
        return dishRepo.getDishesByCategory(categoryId);
    }

    public LiveData<List<Dish>> getPopularDishes() {
        return dishRepo.getPopularDishes();
    }

    public LiveData<Boolean> addCategory(Category category) {
        return categoryRepo.addCategory(category);
    }

    public LiveData<Boolean> updateCategory(Category category) {
        return categoryRepo.updateCategory(category);
    }

    public LiveData<Boolean> deleteCategory(String id) {
        return categoryRepo.deleteCategory(id);
    }

    public LiveData<Boolean> addDish(Dish dish) {
        return dishRepo.addDish(dish);
    }

    public LiveData<Boolean> updateDish(Dish dish) {
        return dishRepo.updateDish(dish);
    }

    public LiveData<Boolean> toggleDishAvailability(String dishId, boolean available) {
        return dishRepo.toggleAvailability(dishId, available);
    }

    public LiveData<Boolean> deleteDish(String dishId) {
        return dishRepo.deleteDish(dishId);
    }
}
