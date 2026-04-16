package com.vortex.mervitchop.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void saveSession(String userId, String userName, String role) {
        editor.putString(Constants.PREF_USER_ID, userId);
        editor.putString(Constants.PREF_USER_NAME, userName);
        editor.putString(Constants.PREF_USER_ROLE, role);
        editor.apply();
    }

    public void saveTableNumber(String tableNumber) {
        editor.putString(Constants.PREF_TABLE_NUMBER, tableNumber);
        editor.apply();
    }

    public String getUserId() {
        return prefs.getString(Constants.PREF_USER_ID, "");
    }

    public String getUserName() {
        return prefs.getString(Constants.PREF_USER_NAME, "");
    }

    public String getUserRole() {
        return prefs.getString(Constants.PREF_USER_ROLE, "");
    }

    public String getTableNumber() {
        return prefs.getString(Constants.PREF_TABLE_NUMBER, "1");
    }

    public boolean isLoggedIn() {
        return !getUserId().isEmpty();
    }

    public boolean isAdmin() {
        return Constants.ROLE_ADMIN.equals(getUserRole());
    }

    public void clearSession() {
        editor.clear().apply();
    }
}
