package com.acural.acurestro.adminUI;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminAdapter.AdminCategoryAdapter;
import com.acural.acurestro.adminModel.CreateCategoryResponse;
import com.acural.acurestro.model.CategoriesResponse;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AdminCategoryActivity extends AppCompatActivity {

    ImageView backAdminCategory;
    private RecyclerView adminRecycler;
    private Button addCategory;
    private AdminCategoryAdapter adapter;
    private List<CreateCategoryResponse> categoryList;
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "CategoryPrefs";
    private static final String KEY_CATEGORY_LIST = "category_list";
    private ApiInterface apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_admin);

        LinearLayout mainContent1 = findViewById(R.id.main);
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


        addCategory = findViewById(R.id.btn_add_category);
        adminRecycler = findViewById(R.id.admin_recycler_view);
        backAdminCategory = findViewById(R.id.imgcatBack);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        apiService = RetrofitClient.getClient().create(ApiInterface.class); // ✅ Initialize API

        // ✅ Load saved categories
        loadCategories();

        Log.d("SharedPreferences", "Saved Categories: " + prefs.getString(KEY_CATEGORY_LIST, "No Data"));

        categoryList = new ArrayList<>(); // always start fresh
        adapter = new AdminCategoryAdapter(this, categoryList);
        adminRecycler.setLayoutManager(new LinearLayoutManager(this));
        adminRecycler.setAdapter(adapter);

        // 🟢 Get adminId from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String adminIdStr = prefs.getString("admin_id", "-1");
        int adminId = Integer.parseInt(adminIdStr);

        if (adminId == -1) {
            Toast.makeText(this, "Admin ID not found. Please login again.", Toast.LENGTH_SHORT).show();
        } else {
            fetchCategoriesFromApi(adminId);
        }

        backAdminCategory.setOnClickListener(v -> onBackPressed());

        addCategory.setOnClickListener(v -> showAddCategoryDialog());
    }


    private void fetchCategoriesFromApi(int adminId) {
        Call<CategoriesResponse> call = apiService.categoryData(adminId);
        call.enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<CategoriesResponse.Datum> serverData = response.body().getData();

                    // 🔁 Convert serverData (Datum) to CreateCategoryResponse
                    List<CreateCategoryResponse> convertedList = new ArrayList<>();
                    for (CategoriesResponse.Datum datum : serverData) {
                        convertedList.add(new CreateCategoryResponse(datum.getId(), datum.getName()));
                    }

                    categoryList.clear();
                    categoryList.addAll(convertedList);
                    adapter.notifyDataSetChanged();
                    saveCategories();  // ✅ Save updated list to SharedPreferences

                } else {
                    Toast.makeText(AdminCategoryActivity.this, "Failed to load categories", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                Toast.makeText(AdminCategoryActivity.this, "API error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void showAddCategoryDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.activity_add_category);

        dialog.show();

        ImageView btnClose = dialog.findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> dialog.dismiss());

//        RadioButton radioInclude = dialog.findViewById(R.id.radioInclude);
//        RadioButton radioExclude = dialog.findViewById(R.id.radioExclude);
        LinearLayout taxLayout = dialog.findViewById(R.id.taxLayout);
        LinearLayout llExcludeLayout = dialog.findViewById(R.id.llExcludeLayout);
        Button btnAddCategory = dialog.findViewById(R.id.btnAddCategory);
        TextInputLayout categoryNameLayout = dialog.findViewById(R.id.edtCategoryNameLayout);
        TextInputEditText categoryNameEditText = dialog.findViewById(R.id.edtCategoryName);

        taxLayout.setVisibility(View.GONE);
        llExcludeLayout.setVisibility(View.GONE);

//        radioInclude.setOnClickListener(v -> {
//            taxLayout.setVisibility(View.VISIBLE);
//            llExcludeLayout.setVisibility(View.GONE);
//        });
//
//        radioExclude.setOnClickListener(v -> {
//            llExcludeLayout.setVisibility(View.VISIBLE);
//            taxLayout.setVisibility(View.GONE);
//        });

        btnAddCategory.setOnClickListener(v -> {
            String categoryName = categoryNameEditText.getText().toString().trim();
            if (categoryName.isEmpty()) {
                categoryNameLayout.setError("Category Name is required");
            } else {
                categoryNameLayout.setError(null);

                // 🟢 Get adminId from SharedPreferences
                SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                String adminIdStr = prefs.getString("admin_id", "-1");
                int adminId = Integer.parseInt(adminIdStr);

                if (adminId == -1) {
                    Toast.makeText(this, "Admin ID not found. Please login again.", Toast.LENGTH_SHORT).show();
                } else {
                    addCategoryToServer(categoryName, adminId, dialog);
                }
            }
        });
    }


    private void addCategoryToServer(String name, int adminId, Dialog dialog) {
        Call<CreateCategoryResponse> call = apiService.createCategoryAdminData(name, adminId);
        call.enqueue(new Callback<CreateCategoryResponse>() {
            @Override
            public void onResponse(Call<CreateCategoryResponse> call, Response<CreateCategoryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categoryList.add(response.body());  // ✅ Add full object instead of just name
                    adapter.notifyDataSetChanged();
                    saveCategories();
                    dialog.dismiss();
                    Toast.makeText(AdminCategoryActivity.this, "Category added successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(AdminCategoryActivity.this, "Failed to add category!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<CreateCategoryResponse> call, Throwable t) {
                Log.e("API_ERROR", "Failed: " + t.getMessage());
                Toast.makeText(AdminCategoryActivity.this, "Network error!", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void saveCategories() {
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();

        String json = gson.toJson(categoryList);
        editor.putString(KEY_CATEGORY_LIST, json);
        editor.apply();


    }


    private void loadCategories() {
        Gson gson = new Gson();
        String json = prefs.getString(KEY_CATEGORY_LIST, null);
        Type type = new TypeToken<ArrayList<CreateCategoryResponse>>() {}.getType();

        try {
            categoryList = gson.fromJson(json, type);
            if (categoryList == null) {
                categoryList = new ArrayList<>();
            }
        } catch (JsonSyntaxException e) {
            categoryList = new ArrayList<>();
        }
    }



    @Override
    public void onBackPressed() {
        Intent intent = new Intent(AdminCategoryActivity.this, ItemMasterActivity.class);
        startActivity(intent);
        finish();
    }

}
