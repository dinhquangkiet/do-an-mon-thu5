package com.example.travelling.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "TravelAppSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_IS_ADMIN = "isAdmin";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_FULL_NAME = "fullName";
    private static final String KEY_NOTIFICATION_ENABLED = "notificationEnabled";
    
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;
    
    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }
    
    public void createLoginSession(int userId, String username, String email, 
                                  String fullName, boolean isAdmin) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_FULL_NAME, fullName);
        editor.putBoolean(KEY_IS_ADMIN, isAdmin);
        editor.commit();
    }
    
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    
    public boolean isAdmin() {
        return pref.getBoolean(KEY_IS_ADMIN, false);
    }
    
    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }
    
    public String getUsername() {
        return pref.getString(KEY_USERNAME, "");
    }
    
    public String getUserEmail() {
        return pref.getString(KEY_USER_EMAIL, "");
    }
    
    public String getFullName() {
        return pref.getString(KEY_FULL_NAME, "");
    }
    
    public void setNotificationEnabled(boolean enabled) {
        editor.putBoolean(KEY_NOTIFICATION_ENABLED, enabled);
        editor.commit();
    }
    
    public boolean isNotificationEnabled() {
        return pref.getBoolean(KEY_NOTIFICATION_ENABLED, true);
    }
    
    public void logout() {
        logoutUser();
    }
    
    public void logoutUser() {
        editor.clear();
        editor.commit();
    }
}