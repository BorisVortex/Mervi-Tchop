package com.vortex.mervitchop.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.vortex.mervitchop.models.User;
import com.vortex.mervitchop.repositories.AuthRepository;

public class AuthViewModel extends AndroidViewModel {
    private final AuthRepository repository;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);

    public AuthViewModel(@NonNull Application application) {
        super(application);
        repository = new AuthRepository();
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public boolean isLoggedIn() {
        return repository.isLoggedIn();
    }

    public LiveData<AuthRepository.Result<User>> login(String email, String password) {
        loading.setValue(true);
        LiveData<AuthRepository.Result<User>> result = repository.login(email, password);
        result.observeForever(r -> loading.setValue(false));
        return result;
    }

    public LiveData<AuthRepository.Result<User>> register(String name, String email,
                                                          String password, String role) {
        loading.setValue(true);
        LiveData<AuthRepository.Result<User>> result =
                repository.register(name, email, password, role);
        result.observeForever(r -> loading.setValue(false));
        return result;
    }

    public void logout() {
        repository.logout();
    }
}