package com.acural.acurestro.adminUI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.UserListResponse;
import com.google.gson.Gson;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ItemMasterActivity extends AppCompatActivity {

    LinearLayout categories, subCategories, items, table, paymentType, importCSV,templateMange;
    ImageView back;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";
    private static final String KEY_ADMIN_TOKEN_NO = "TOKEN_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_master);

        ConstraintLayout mainContent1 = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(mainContent1, new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {

                Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());

                int bottomPadding = Math.max(systemBarsInsets.bottom, imeInsets.bottom);

                v.setPadding(
                        systemBarsInsets.left,
                        systemBarsInsets.top,
                        systemBarsInsets.right,
                        bottomPadding
                );

                return WindowInsetsCompat.CONSUMED;
            }
        });

        categories= findViewById(R.id.llCategories);
        subCategories= findViewById(R.id.llSubCategories);
        back= findViewById(R.id.imgItemBack);
        items= findViewById(R.id.llItems);
        table= findViewById(R.id.llTable);
        paymentType= findViewById(R.id.llPaymentType);
        importCSV= findViewById(R.id.llImportItemCSV);
        templateMange= findViewById(R.id.llManageTemplate);

        templateMange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ItemMasterActivity.this, TemplateManagerActivity.class);
                startActivity(intent);
                onBackPressed();
            }
        });

        table.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ItemMasterActivity.this, AdminTableActivity.class);
                startActivity(intent);
                onBackPressed();
            }
        });

        importCSV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ItemMasterActivity.this, ImportCSVActivity.class);
                startActivity(intent);
            }
        });

        paymentType.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ItemMasterActivity.this, PaymentTypeActivity.class);
                startActivity(intent);
                onBackPressed();
            }
        });

        items.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ItemMasterActivity.this, AdminProductActivity.class);
                startActivity(intent);
                onBackPressed();
            }
        });

        categories.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ItemMasterActivity.this, AdminCategoryActivity.class);
                startActivity(intent);
                onBackPressed();
            }
        });

        subCategories.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ItemMasterActivity.this, AdminSubcategoryActivity.class);
                startActivity(intent);
                onBackPressed();
            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        fetchUsers();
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
                        // ✅ Save directly to SharedPreferences
                        String userListJson = new Gson().toJson(userList);
                        prefs.edit().putString("USER_LIST_JSON", userListJson).apply();

                        Log.d("SAVE_USER_LIST", "User list saved: " + userListJson);
                    } else {
                        Log.d("SAVE_USER_LIST", "No users found");
                    }
                } else {
                    Log.d("SAVE_USER_LIST", "Failed to load users");
                }
            }

            @Override
            public void onFailure(Call<UserListResponse> call, Throwable t) {
                Log.d("SAVE_USER_LIST", "API Error: " + t.getMessage());
            }
        });
    }

}