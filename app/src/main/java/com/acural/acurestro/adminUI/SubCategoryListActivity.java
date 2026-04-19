package com.acural.acurestro.adminUI;

import android.app.Dialog;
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
import com.acural.acurestro.adminAdapter.SubCategoryListAdapter;
import com.acural.acurestro.adminModel.CreateSubCategoryResponse;
import com.acural.acurestro.model.SubCategoriesResponse;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SubCategoryListActivity extends AppCompatActivity {

    Button addSubCategory;
    RecyclerView subCateryRv;
    ImageView backSub;
    private SubCategoryListAdapter subCategoryListAdapter;
    private List<SubCategoriesResponse.Datum> subcategoryList;

    private SharedPreferences prefs;
    private static final String PREFS_NAME = "SubCategoryPrefs";
    private ApiInterface apiService;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sub_category_list);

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

        addSubCategory = findViewById(R.id.btn_addSubCategory);
        subCateryRv = findViewById(R.id.rvSubCategoriesList);
        backSub = findViewById(R.id.imgBack);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        apiService = RetrofitClient.getClient().create(ApiInterface.class);

        backSub.setOnClickListener(v -> onBackPressed());

        categoryId = getIntent().getIntExtra("category_Id", -1);
        String categoryName = getIntent().getStringExtra("category_name");

        if (categoryId == -1) {
            Toast.makeText(this, "Invalid category ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setTitle(categoryName);

        subcategoryList = new ArrayList<>();
        subCategoryListAdapter = new SubCategoryListAdapter(this, subcategoryList);
        subCateryRv.setLayoutManager(new LinearLayoutManager(this));
        subCateryRv.setAdapter(subCategoryListAdapter);

        addSubCategory.setOnClickListener(v -> showAddSubCategoryDialog());

        fetchSubCategoriesFromApi(categoryId);
    }

    private void showAddSubCategoryDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.activity_add_sub_category);
        dialog.show();

        ImageView btnClosee = dialog.findViewById(R.id.btnSubClose);
        btnClosee.setOnClickListener(v -> dialog.dismiss());

//        RadioButton subRadioInclude = dialog.findViewById(R.id.radioIncludeSub);
//        RadioButton subRadioExclude = dialog.findViewById(R.id.radioExcludeSub);
        LinearLayout subtaxLayout = dialog.findViewById(R.id.taxLayoutSub);
        LinearLayout subllExcludeLayout = dialog.findViewById(R.id.llExcludeLayoutSub);
        Button btnAddSubCategory = dialog.findViewById(R.id.btnAddCategorySub);
        TextInputLayout subcategoryNameLayout = dialog.findViewById(R.id.edtSubCategoryNameLayout);
        TextInputEditText subcategoryNameEditText = dialog.findViewById(R.id.edtSubCategoryName);

        subtaxLayout.setVisibility(View.GONE);
        subllExcludeLayout.setVisibility(View.GONE);

//        subRadioInclude.setOnClickListener(v -> {
//            subtaxLayout.setVisibility(View.VISIBLE);
//            subllExcludeLayout.setVisibility(View.GONE);
//        });
//
//        subRadioExclude.setOnClickListener(v -> {
//            subllExcludeLayout.setVisibility(View.VISIBLE);
//            subtaxLayout.setVisibility(View.GONE);
//        });

        btnAddSubCategory.setOnClickListener(v -> {
            String subcategoryName = subcategoryNameEditText.getText().toString().trim();
            if (subcategoryName.isEmpty()) {
                subcategoryNameLayout.setError("Sub Category Name is required");
                return;
            }

            subcategoryNameLayout.setError(null);

            SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            String adminIdStr = prefs.getString("admin_id", "-1");
            int user_id = Integer.parseInt(adminIdStr);

            if (user_id == -1) {
                Toast.makeText(this, "User ID not found. Please login again.", Toast.LENGTH_SHORT).show();
                return;
            }

            addSubCategoryToServer(subcategoryName, categoryId, user_id, dialog);
        });
    }

    private void addSubCategoryToServer(String name, int category_id, int user_id, Dialog dialog) {
        Log.d("CATEGORY_ID", "Sending Category ID: " + category_id);

        Call<CreateSubCategoryResponse> call = apiService.createSubCategoryAdminData(name, category_id, user_id);
        call.enqueue(new Callback<CreateSubCategoryResponse>() {
            @Override
            public void onResponse(Call<CreateSubCategoryResponse> call, Response<CreateSubCategoryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SubCategoriesResponse.Datum newSub = new SubCategoriesResponse.Datum();
                    newSub.setId(response.body().getData().getId());
                    newSub.setName(response.body().getData().getName());
                    newSub.setCategoryId(category_id);
                    newSub.setUserId(user_id);

                    boolean exists = false;
                    for (SubCategoriesResponse.Datum item : subcategoryList) {
                        if (item.getId() == newSub.getId()) {
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        subcategoryList.add(newSub);
                        subCategoryListAdapter.notifyDataSetChanged();
                        saveSubCategories(category_id);
                        Toast.makeText(SubCategoryListActivity.this, "Sub Category added successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(SubCategoryListActivity.this, "Sub Category already exists!", Toast.LENGTH_SHORT).show();
                    }

                    dialog.dismiss();
                } else {
                    Toast.makeText(SubCategoryListActivity.this, "Failed to add sub category!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<CreateSubCategoryResponse> call, Throwable t) {
                Log.e("API_ERROR", "Failed: " + t.getMessage());
                Toast.makeText(SubCategoryListActivity.this, "Network error!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchSubCategoriesFromApi(int categoryId) {
        Call<SubCategoriesResponse> call = apiService.subCategoryData(categoryId);
        call.enqueue(new Callback<SubCategoriesResponse>() {
            @Override
            public void onResponse(Call<SubCategoriesResponse> call, Response<SubCategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<SubCategoriesResponse.Datum> serverData = response.body().getData();
                    subcategoryList.clear();
                    subcategoryList.addAll(serverData);
                    subCategoryListAdapter.notifyDataSetChanged();
                    saveSubCategories(categoryId);
                } else {
                    Toast.makeText(SubCategoryListActivity.this, "Failed to load subcategories", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SubCategoriesResponse> call, Throwable t) {
                Toast.makeText(SubCategoryListActivity.this, "API error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveSubCategories(int categoryId) {
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(subcategoryList);
        editor.putString(String.valueOf(categoryId), json);
        editor.apply();
        Log.d("SAVE_SUBCATEGORIES", "Saved for category: " + categoryId + " | Data: " + json);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchSubCategoriesFromApi(categoryId);
    }
}
