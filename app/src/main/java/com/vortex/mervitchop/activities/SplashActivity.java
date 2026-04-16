package com.vortex.mervitchop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.activities.admin.AdminMainActivity;
import com.vortex.mervitchop.activities.client.ClientMainActivity;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_splash);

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
                            SessionManager sm = new SessionManager(this);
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
        startActivity(new Intent(this, cls));
        finish();
    }
}