package com.acural.acurestro.utils;


import android.content.Context;
import android.content.SharedPreferences;

public class SharedPreManager {

    private static final String PREF_NAME = "MyAppPrefs";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public SharedPreManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Save String
    public void setString(String key, String value) {
        editor.putString(key, value);
        editor.apply();
    }

    // Get String
    public String getString(String key) {
        return sharedPreferences.getString(key, "");
    }

    // Save Int
    public void setInt(String key, int value) {
        editor.putInt(key, value);
        editor.apply();
    }

    // Get Int
    public int getInt(String key) {
        return sharedPreferences.getInt(key, 0);
    }

    // Save Boolean
    public void setBoolean(String key, boolean value) {
        editor.putBoolean(key, value);
        editor.apply();
    }

    // Get Boolean
    public boolean getBoolean(String key) {
        return sharedPreferences.getBoolean(key, false);
    }

    // Clear single key
    public void remove(String key) {
        editor.remove(key);
        editor.apply();
    }

    // Clear all data
    public void clearAll() {
        editor.clear();
        editor.apply();
    }

    // Save Long (for time in millis)
    public void setLong(String key, long value) {
        editor.putLong(key, value);
        editor.apply();
    }

    // Get Long
    public long getLong(String key, long defaultValue) {
        return sharedPreferences.getLong(key, defaultValue);
    }




}
