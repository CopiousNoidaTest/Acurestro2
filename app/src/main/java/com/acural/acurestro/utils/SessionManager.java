package com.acural.acurestro.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.acural.acurestro.model.LoginResponse;
import com.google.gson.Gson;

public class SessionManager {
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_USER_RESPONSE = "user_response";
    private static final String KEY_PARENT_ID = "parent_id";
    private static final String KEY_USER_ID = "user_id";
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private Gson gson;

    public SessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
        gson = new Gson();
    }

    // ✅ Save full LoginResponse, parentId and userId
    public void saveUserResponse(LoginResponse response) {
        if (response != null && response.getUser() != null) {
            String json = gson.toJson(response);
            editor.putString(KEY_USER_RESPONSE, json);
            editor.apply();
            Log.d("SESSION_SAVE", "User data saved: " + json);

            // ✅ Save Parent ID
            String parentId = response.getUser().getParentIdAsString();
            if (parentId != null) {
                saveParentId(parentId);
            } else {
                Log.d("SESSION_SAVE", "Parent ID is null, skipping storage.");
            }

            // ✅ Save User ID
            String userId = String.valueOf(response.getUser().getId()); // ✅ Converts Integer to String
            if (userId != null) {
                saveUserId(userId);
            } else {
                Log.d("SESSION_SAVE", "User ID is null, skipping storage.");
            }
        }
    }

    public LoginResponse getUserResponse() {
        String json = sharedPreferences.getString(KEY_USER_RESPONSE, null);
        Log.d("SESSION_RETRIEVE", "Stored JSON: " + json);

        if (json != null) {
            return gson.fromJson(json, LoginResponse.class);
        }
        return null;
    }

    public void saveParentId(String parentId) {
        editor.putString(KEY_PARENT_ID, parentId);
        boolean isSaved = editor.commit();
        Log.d("SESSION_PARENT_SAVE", "Parent ID saved: " + parentId + " | Success: " + isSaved);
    }

    public String getParentId() {
        String parentId = sharedPreferences.getString(KEY_PARENT_ID, null);
        Log.d("SESSION_PARENT_RETRIEVE", "Retrieved Parent ID: " + parentId);
        return parentId;
    }

    // ✅ NEW: Save and retrieve User ID
    public void saveUserId(String userId) {
        editor.putString(KEY_USER_ID, userId);
        boolean isSaved = editor.commit();
        Log.d("SESSION_USERID_SAVE", "User ID saved: " + userId + " | Success: " + isSaved);
    }

    public String getUserId() {
        String userId = sharedPreferences.getString(KEY_USER_ID, null);
        Log.d("SESSION_USERID_RETRIEVE", "Retrieved User ID: " + userId);
        return userId;
    }

    public void clearSession() {
        editor.clear();
        boolean isCleared = editor.commit();
        Log.d("SESSION_CLEAR", "User session cleared | Success: " + isCleared);
    }
}

