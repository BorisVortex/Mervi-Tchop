package com.vortex.mervitchop.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vortex.mervitchop.activities.LoginActivity;
import com.vortex.mervitchop.activities.admin.AdminMainActivity;
import com.vortex.mervitchop.activities.client.ClientMainActivity;
import com.vortex.mervitchop.databinding.FragmentSplashBinding;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.SessionManager;

public class SplashFragment extends Fragment {
    private FragmentSplashBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentSplashBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        new Handler().postDelayed(this::checkAuthState, 2000);
    }

    private void checkAuthState() {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseFirestore.getInstance()
                    .collection(Constants.COLLECTION_USERS)
                    .document(uid)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            String role = doc.getString("role");
                            SessionManager sm = new SessionManager(requireContext());
                            sm.saveSession(uid, doc.getString("name"), role);
                            if (Constants.ROLE_ADMIN.equals(role)) {
                                go(AdminMainActivity.class);
                            } else {
                                go(ClientMainActivity.class);
                            }
                        } else {
                            go(LoginActivity.class);
                        }
                    })
                    .addOnFailureListener(e -> go(LoginActivity.class));
        } else {
            go(LoginActivity.class);
        }
    }

    private void go(Class<?> cls) {
        startActivity(new Intent(requireContext(), cls));
        requireActivity().finish();
    }
}
