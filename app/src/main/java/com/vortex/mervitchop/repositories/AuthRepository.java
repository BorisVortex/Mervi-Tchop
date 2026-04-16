package com.vortex.mervitchop.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vortex.mervitchop.models.User;
import com.vortex.mervitchop.utils.Constants;

public class AuthRepository {
    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    public AuthRepository() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public LiveData<FirebaseUser> getCurrentUser() {
        MutableLiveData<FirebaseUser> result = new MutableLiveData<>();
        result.setValue(auth.getCurrentUser());
        return result;
    }

    public LiveData<Result<User>> login(String email, String password) {
        MutableLiveData<Result<User>> result = new MutableLiveData<>();
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    fetchUserProfile(uid, result);
                })
                .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    public LiveData<Result<User>> register(String name, String email,
                                           String password, String role) {
        MutableLiveData<Result<User>> result = new MutableLiveData<>();
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    User user = new User(uid, name, email, role);
                    db.collection(Constants.COLLECTION_USERS)
                            .document(uid)
                            .set(user)
                            .addOnSuccessListener(v -> result.setValue(Result.success(user)))
                            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
                })
                .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    private void fetchUserProfile(String uid, MutableLiveData<Result<User>> result) {
        db.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        User user = doc.toObject(User.class);
                        result.setValue(Result.success(user));
                    } else {
                        result.setValue(Result.error("Profil utilisateur introuvable"));
                    }
                })
                .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
    }

    public void logout() {
        auth.signOut();
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    // Generic Result wrapper
    public static class Result<T> {
        public final T data;
        public final String error;
        public final boolean success;

        private Result(T data, String error, boolean success) {
            this.data = data;
            this.error = error;
            this.success = success;
        }

        public static <T> Result<T> success(T data) {
            return new Result<>(data, null, true);
        }

        public static <T> Result<T> error(String error) {
            return new Result<>(null, error, false);
        }
    }
}
