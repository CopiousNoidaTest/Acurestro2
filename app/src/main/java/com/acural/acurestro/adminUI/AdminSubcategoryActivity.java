package com.acural.acurestro.adminUI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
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
import com.acural.acurestro.adminAdapter.AdminSubCategoriesAdapter;
import com.acural.acurestro.adminModel.CreateCategoryResponse;
import com.acural.acurestro.model.CategoriesResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminSubcategoryActivity extends AppCompatActivity {

    ImageView back;
    RecyclerView subCategoryItem;
    List<CreateCategoryResponse> subCategoryList;
    AdminSubCategoriesAdapter adapter;
    SharedPreferences prefs;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_CATEGORY_LIST = "category_list";
    private ApiInterface apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_subcategory);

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


        TextView tvNote = findViewById(R.id.tv_note);

        apiService = RetrofitClient.getClient().create(ApiInterface.class);
        tvNote.setSelected(true);

        back= findViewById(R.id.imgSubBack);
        subCategoryItem = findViewById(R.id.subCategoryRecyclerview);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        subCategoryList = new ArrayList<>(); // ✅ NullPointer ka fix
        adapter = new AdminSubCategoriesAdapter(subCategoryList);
        subCategoryItem.setLayoutManager(new LinearLayoutManager(this));
        subCategoryItem.setAdapter(adapter);

        SharedPreferences prefs = getSharedPreferences("GlobalPrefs", MODE_PRIVATE);
        String categoryId = prefs.getString("selected_category_id", null);
        String categoryName = prefs.getString("selected_category_name", "Category");

        Log.d("CATEGORY_RETRIEVE", "Retrieved Category ID: " + categoryId);
        Log.d("CATEGORY_RETRIEVE", "Retrieved Category Name: " + categoryName);

//        loadCategories();



        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        // 🟢 Get adminId from SharedPreferences
        SharedPreferences prefs1 = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminIdStr = prefs1.getString("admin_id", "-1");
        int adminId = Integer.parseInt(adminIdStr);

        if (adminId == -1) {
            Toast.makeText(this, "Admin ID not found. Please login again.", Toast.LENGTH_SHORT).show();
        } else {
            fetchCategoriesInSubFromApi(adminId);
        }
    }

    private void fetchCategoriesInSubFromApi(int adminId) {
        Log.d("FETCH_SUB_API", "API call started with adminId: " + adminId);

        Call<CategoriesResponse> call = apiService.categoryData(adminId);
        call.enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
                Log.d("FETCH_SUB_API", "API response received");

                if (response.isSuccessful() && response.body() != null) {
                    List<CategoriesResponse.Datum> serverData = response.body().getData();
                    Log.d("FETCH_SUB_API", "Server Data Size: " + (serverData != null ? serverData.size() : 0));

                    // 🔁 Convert serverData (Datum) to CreateCategoryResponse
                    List<CreateCategoryResponse> convertedList = new ArrayList<>();
                    for (CategoriesResponse.Datum datum : serverData) {
                        Log.d("FETCH_SUB_API", "Category ID: " + datum.getId() + ", Name: " + datum.getName());
                        convertedList.add(new CreateCategoryResponse(datum.getId(), datum.getName()));
                    }

                    subCategoryList.clear();
                    subCategoryList.addAll(convertedList);
                    adapter.notifyDataSetChanged();
                    Log.d("FETCH_SUB_API", "SubCategory list updated in adapter");

                } else {
                    Log.e("FETCH_SUB_API", "Response not successful or body null");
                    Toast.makeText(AdminSubcategoryActivity.this, "Failed to load categories", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                Log.e("FETCH_SUB_API", "API call failed: " + t.getMessage(), t);
                Toast.makeText(AdminSubcategoryActivity.this, "API error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

//    private void loadCategories() {
//        Gson gson = new Gson();
//        String json = prefs.getString(KEY_CATEGORY_LIST, null);
//        Type type = new TypeToken<ArrayList<CreateCategoryResponse>>() {}.getType(); // ✅ Correct Type
//
//        subCategoryList = gson.fromJson(json, type);
//
//        if (subCategoryList == null) {
//            subCategoryList = new ArrayList<>();
//        }
//    }


    @Override
    public void onBackPressed() {
        Intent intent = new Intent(AdminSubcategoryActivity.this, ItemMasterActivity.class);
        startActivity(intent);
        finish();  // ✅ Activity ko properly finish karega
    }
}


