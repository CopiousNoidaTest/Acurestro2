package com.example.acurestro;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.acurestro.Api.RetrofitClient;
import com.example.acurestro.UI.HomeActivity;
import com.example.acurestro.model.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_LOGIN_DATE = "login_date"; // Store login date
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn"; // Track login status
    private static final String KEY_USER_NAME = "userName";  // Store cashier name

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        progressBar = findViewById(R.id.progress_bar);

        // Check if user should be logged out
        if (shouldLogout()) {
            logoutUser();
        } else if (isUserLoggedIn()) {
            // If already logged in, directly go to HomeActivity
            Intent intent = new Intent(MainActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        }

        // Get references to UI elements
        EditText usernameEditText = findViewById(R.id.username_edit_text);
        EditText passwordEditText = findViewById(R.id.password_edit_text);
        Button loginButton = findViewById(R.id.login_button);

        // Set up login button click listener
        loginButton.setOnClickListener(v -> {
            String username = usernameEditText.getText().toString();
            String password = passwordEditText.getText().toString();

            // Show progress bar while making request
            progressBar.setVisibility(View.VISIBLE);

            RetrofitClient.getApiService().loginData(username, password).enqueue(new Callback<LoginResponse>() {
                @Override
                public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null) {
                        LoginResponse loginResponse = response.body();
                        String cashierName = loginResponse.getUser().getName();

                        // ✅ Fix: Store login details on successful login
                        storeLoginDetails();

                        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString(KEY_USER_NAME, cashierName);
                        editor.apply();

                        Log.d("SharedPreferences", "Cashier Name Saved: " + cashierName);

                        Toast.makeText(MainActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(MainActivity.this, "Login Failed", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<LoginResponse> call, Throwable throwable) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "Login Failed: " + throwable.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    // ✅ Store login date and set isLoggedIn = true
    private void storeLoginDetails() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());

        editor.putString(KEY_LOGIN_DATE, currentDate);
        editor.putBoolean(KEY_IS_LOGGED_IN, true); // Set logged-in status
        editor.apply();
    }

    // ✅ Check if user should be logged out
    private boolean shouldLogout() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String storedDate = sharedPreferences.getString(KEY_LOGIN_DATE, null);

        if (storedDate == null) return false; // No login found

        // Get today's date
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());

        // If login date is not today, return true (logout required)
        return !storedDate.equals(todayDate);
    }

    // ✅ Check if user is already logged in
    private boolean isUserLoggedIn() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false); // Default is false
    }

    // ✅ Logout User & Redirect to Login Screen
    private void logoutUser() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_LOGIN_DATE);
        editor.remove(KEY_IS_LOGGED_IN); // Remove login status
        editor.apply();

        Toast.makeText(this, "You have been logged out automatically at 12 AM", Toast.LENGTH_LONG).show();

        // Redirect to login screen
        Intent intent = new Intent(MainActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
