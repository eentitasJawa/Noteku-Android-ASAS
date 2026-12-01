package com.example.noteku;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(
                "NoteKuSession",
                Context.MODE_PRIVATE
        );

        editor = preferences.edit();
    }

    public void createSession(long userId, String username) {
        editor.putBoolean("isLogin", true);
        editor.putLong("userId", userId);
        editor.putString("username", username);
        editor.apply();
    }

    // Untuk kompatibilitas dengan pemanggilan lama
    public void createSession(String username) {
        editor.putBoolean("isLogin", true);
        editor.putString("username", username);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return preferences.getBoolean("isLogin", false);
    }

    public String getUsername() {
        return preferences.getString("username", "");
    }

    public long getUserId() {
        return preferences.getLong("userId", -1);
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
