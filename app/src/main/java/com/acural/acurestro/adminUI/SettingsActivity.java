package com.acural.acurestro.adminUI;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.SettingResponse;
import com.acural.acurestro.adminModel.UserListResponse;
import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsActivity extends AppCompatActivity {

    TextInputLayout selectUser, newPassword, confirmPassword;
    Button submit;
//    Switch askPass, askPin;
    LottieAnimationView lottieView;
    Toolbar toolbar;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";
    private static final String KEY_ADMIN_TOKEN_NO = "TOKEN_ID";
    private String selectedUserId = null;
    private static final String TAG = "UPDATE_PASSWORD_API";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        selectUser= findViewById(R.id.intSelectUser);
        newPassword= findViewById(R.id.intNew);
        confirmPassword= findViewById(R.id.intConfirm);
        submit= findViewById(R.id.btnsetSubmit);
//        askPass= findViewById(R.id.switchAdminPassword);
//        askPin= findViewById(R.id.switchPIN);
        lottieView = findViewById(R.id.lottieView);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // back button ka click
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Select User click listener fix
        selectUser.getEditText().setFocusable(false); // disable typing
        selectUser.getEditText().setClickable(true);
        selectUser.getEditText().setOnClickListener(v -> fetchUsers());

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminId = prefs.getString(KEY_ADMIN_ID, null);
        String tokenID = prefs.getString(KEY_ADMIN_TOKEN_NO, null);

        Log.d("PREF_SETTING","Admin_id: "+ adminId);
        Log.d("PREF_SETTING","Token_id: "+ tokenID);

        if (adminId == null || tokenID == null) {
            Toast.makeText(this, "Admin ID not found", Toast.LENGTH_SHORT).show();
            Toast.makeText(this, "Token ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Submit Button Click Listener
        submit.setOnClickListener(v -> updatePassword());
    }

    private void fetchUsers() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminId = prefs.getString(KEY_ADMIN_ID, null);
        String tokenID = prefs.getString(KEY_ADMIN_TOKEN_NO, null);

        if (adminId == null || tokenID == null) {
            Toast.makeText(this, "Missing admin details", Toast.LENGTH_SHORT).show();
            return;
        }

        String authHeader = "Bearer " + tokenID;

        ApiInterface api = RetrofitClient.getApiService();
        Call<UserListResponse> call = api.getUserListData(Integer.parseInt(adminId), authHeader);

        call.enqueue(new Callback<UserListResponse>() {
            @Override
            public void onResponse(Call<UserListResponse> call, Response<UserListResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<UserListResponse.Datum> userList = response.body().getData();

                    if (userList != null && !userList.isEmpty()) {
                        showUserDialog(userList);

                        // inside onResponse() after userList fetched
                        Gson gson = new Gson();
                        String userListJson = gson.toJson(userList);

                        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                        prefs.edit().putString("USER_LIST_JSON", userListJson).apply();

                        Log.d("SAVE_USER_LIST", "User list saved in prefs: " + userListJson);

                    } else {
                        Toast.makeText(SettingsActivity.this, "No users found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(SettingsActivity.this, "Failed to load users", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserListResponse> call, Throwable t) {
                Toast.makeText(SettingsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showUserDialog(List<UserListResponse.Datum> userList) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.pass_menu, null);

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.CustomAlertDialogTheme)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        dialogView.findViewById(R.id.btnClose).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.llDialogClose).setOnClickListener(v -> dialog.dismiss());

        LinearLayout userListLayout = (LinearLayout) ((ScrollView) dialogView.findViewById(R.id.scrollSection))
                .getChildAt(0);

        userListLayout.removeAllViews();

        for (UserListResponse.Datum user : userList) {
            TextView tv = new TextView(this);
            tv.setText(user.getName());
            tv.setTextSize(16);
            tv.setTextColor(getResources().getColor(R.color.black));
            tv.setBackgroundColor(getResources().getColor(R.color.white));
            tv.setPadding(24, 24, 24, 24);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 8, 0, 8);
            tv.setLayoutParams(params);

            tv.setOnClickListener(v -> {
                // ✅ Naam TextInputLayout me show hoga
                selectUser.getEditText().setText(user.getName());

                // ✅ ID variable me save hogi
                selectedUserId = String.valueOf(user.getId());

                Log.d("SELECTED_USER", "ID: " + selectedUserId + " | Name: " + user.getName());

                dialog.dismiss();
            });

            userListLayout.addView(tv);
        }

        dialog.show();
    }

    private void updatePassword() {
        // Validation
        if (selectedUserId == null) {
            Toast.makeText(this, "Please select a user first", Toast.LENGTH_SHORT).show();
            return;
        }

        String newPass = newPassword.getEditText().getText().toString().trim();
        String confirmPass = confirmPassword.getEditText().getText().toString().trim();

        if (newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(this, "Please enter both password fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        // API Call
        ApiInterface api = RetrofitClient.getApiService();
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String token = prefs.getString("TOKEN_ID", "");

        Call<SettingResponse> call = api.adminUpdatePass(
                "Bearer " + token,        // ✅ Token added
                Integer.parseInt(selectedUserId),
                newPass,
                confirmPass
        );

        call.enqueue(new Callback<SettingResponse>() {
            @Override
            public void onResponse(Call<SettingResponse> call, Response<SettingResponse> response) {

                Log.e(TAG, "➡️ Request URL: " + call.request().url());

                if (response.isSuccessful() && response.body() != null) {

                    Log.e(TAG, "✅ Success: " + response.body().getMessage());
                    showAnimation(); // Animation call

                } else {

                    Log.e(TAG, "⚠️ FAILED | Code: " + response.code());
                    if (response.errorBody() != null) {
                        try {
                            Log.e(TAG, "❌ Error Body: " + response.errorBody().string());
                        } catch (Exception e) {
                            Log.e(TAG, "❌ Error parsing body: " + e.getMessage());
                        }
                    }

                    Toast.makeText(SettingsActivity.this, "Failed to update password", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SettingResponse> call, Throwable t) {
                Log.e(TAG, "🔥 Network Failure: " + t.getMessage());
                Toast.makeText(SettingsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void showAnimation() {
        FrameLayout overlay = findViewById(R.id.overlay);
        overlay.setVisibility(View.VISIBLE);   // background dim visible karo
        lottieView.setVisibility(View.VISIBLE);

        lottieView.setRepeatCount(0); // only once play
        lottieView.playAnimation();

        // 2 second ke baad hide kar do
        new Handler().postDelayed(() -> {
            lottieView.cancelAnimation();
            lottieView.setVisibility(View.GONE);
            overlay.setVisibility(View.GONE); // overlay bhi hatado

            // ✅ Yaha pe saare fields clear kar do
            if (selectUser.getEditText() != null) {
                selectUser.getEditText().setText("");
            }
            if (newPassword.getEditText() != null) {
                newPassword.getEditText().setText("");
            }
            if (confirmPassword.getEditText() != null) {
                confirmPassword.getEditText().setText("");
            }

            // ✅ selectedUserId bhi null kar do
            selectedUserId = null;

        }, 2000);
    }

}
