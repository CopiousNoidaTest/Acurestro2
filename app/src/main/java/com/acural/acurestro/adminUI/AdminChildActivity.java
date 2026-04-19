package com.acural.acurestro.adminUI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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
import com.acural.acurestro.adminAdapter.AdminChildAdapter;
import com.acural.acurestro.adminModel.AdminProductResponse;
import com.acural.acurestro.model.ProductResponse;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminChildActivity extends AppCompatActivity {

    RecyclerView itemsAdminRecyclerView;
    private ApiInterface apiService;
    private int subCategoryID;
    private int storedCategoryID;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_OUTLET_ID = "outlet_id";
    public ImageView currentPreviewImageView;
    public androidx.appcompat.widget.AppCompatEditText currentImageEditField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_child);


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

        itemsAdminRecyclerView = findViewById(R.id.recyclerViewAdminItems);
        itemsAdminRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fetch subCategoryID and categoryID from Intent
        subCategoryID = getIntent().getIntExtra("subCategoryID", -1);
        storedCategoryID = getIntent().getIntExtra("category_Id", -1);

        Log.d("ADMIN_CHILD_ACTIVITY", "SubCategoryID: " + subCategoryID + ", CategoryID: " + storedCategoryID);

        // Fetch the products for this subcategory
        fetchProductsForSubcategory(subCategoryID);
    }

    // ✅ Image Picker launcher (Safe & Correct Location)
    public ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedUri = result.getData().getData();

                    if (currentPreviewImageView != null) {
                        currentPreviewImageView.setImageURI(selectedUri);
                    }
                    if (currentImageEditField != null) {
                        currentImageEditField.setText(selectedUri.toString());
                    }
                }
            }
    );

    private void fetchProductsForSubcategory(int subCategoryID) {

        // 👇 Get outletId from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String outletId = prefs.getString(KEY_OUTLET_ID, "");

        if (outletId.isEmpty()) {
            Log.e("PREFS_PRODUCT", "OUTLET_ID is empty or not found in SharedPreferences");
        } else {
            Log.d("PREFS_PRODUCT", "OUTLET_ID: " + outletId);
        }

        apiService = RetrofitClient.getClient().create(ApiInterface.class);

        // Call the API for products based on subCategoryID
        Call<ProductResponse> call = apiService.productAdminCategoryData(subCategoryID);

        call.enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ProductResponse.Datum> products = response.body().getData();
                    Log.d("API_RESPONSE", "Products for subcategory " + subCategoryID + ": " + products);

                    if (products != null && !products.isEmpty()) {
                        // Convert ProductResponse.Datum to AdminProductResponse.Data
                        List<AdminProductResponse.Data> productList = new ArrayList<>();
                        for (ProductResponse.Datum product : products) {
                            AdminProductResponse.Data data = new AdminProductResponse.Data();
                            data.setId(product.getId());
                            data.setName(product.getName());
                            data.setMrp(String.valueOf(product.getMrp()));
                            data.setGst(product.getGst() != null ? String.valueOf(product.getGst()) : "");
                            data.setGstType(product.getGstType());
                            data.setSellingPrice((String) product.getSellingPrice());
                            data.setBasePrice(product.getBasePrice());
                            data.setProductUnitType((String) product.getProductUnitType());
                            data.setImage(product.getImage());
                            data.setCategoryId(String.valueOf(product.getCategoryId()));
                            data.setSubcategoryId(String.valueOf(product.getSubcategoryId()));
                            productList.add(data);
                        }

                        AdminChildAdapter adapter = new AdminChildAdapter(
                                AdminChildActivity.this,
                                productList,
                                String.valueOf(subCategoryID),
                                imagePickerLauncher   // <-- yeh add karo
                        );

                        itemsAdminRecyclerView.setAdapter(adapter);
                    } else {
                        Toast.makeText(AdminChildActivity.this, "No products found for this subcategory.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AdminChildActivity.this, "Failed to load products", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ProductResponse> call, Throwable t) {
                Toast.makeText(AdminChildActivity.this, "API error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private List<AdminProductResponse.Data> getItemsForSubCategory(String subCategory) {
        SharedPreferences prefs = getSharedPreferences("SubCategoryPrefs_Products", MODE_PRIVATE);
        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<String>>() {}.getType();

        String json = prefs.getString(subCategory, null);
        List<String> rawList = gson.fromJson(json, type);
        List<AdminProductResponse.Data> convertedList = new ArrayList<>();

        if (rawList != null) {
            for (String item : rawList) {
                String[] parts = item.split(" - ₹");
                if (parts.length == 2) {
                    AdminProductResponse.Data data = new AdminProductResponse.Data();
                    data.setName(parts[0]);
                    data.setMrp(parts[1]);
                    convertedList.add(data);
                }
            }
        }
        return convertedList;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // ❌ Don't load from SharedPreferences here
        // fetchProductsForSubcategory() se latest API data le lo
        fetchProductsForSubcategory(subCategoryID);  // ✅ Yeh line add karo
    }

}