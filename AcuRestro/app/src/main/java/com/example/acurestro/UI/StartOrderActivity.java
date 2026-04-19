package com.example.acurestro.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acurestro.Api.RetrofitClient;
import com.example.acurestro.DatabaseHelper;
import com.example.acurestro.R;
import com.example.acurestro.adapter.CategoryAdapter;
import com.example.acurestro.adapter.ProductAdapter;
import com.example.acurestro.adapter.SubcategoryAdapter;
import com.example.acurestro.model.CategoriesResponse;
import com.example.acurestro.model.Pending;
import com.example.acurestro.model.ProductResponse;
import com.example.acurestro.model.SubCategoriesResponse;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
//fix
public class StartOrderActivity extends AppCompatActivity {

    private RecyclerView rvCategories, rvSubCategories, rvProductCategories;
    private TextView itemCountTextView, grandTotalTextView, confirmBtn, cartBadge;
    private Button cart;

    private ProductAdapter productAdapter;
    private Map<Integer, String[]> selectedProducts = new HashMap<>();
    private Set<Integer> selectedProductIds = new HashSet<>();
    private int selectedItemCount = 0;
    private double totalAmount = 0.0;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start_order);

        cart = findViewById(R.id.btnCart);
        cartBadge = findViewById(R.id.tvCartBadge);
        itemCountTextView = findViewById(R.id.tvItemCount);
        grandTotalTextView = findViewById(R.id.tvGrandTotal);
        confirmBtn = findViewById(R.id.tvConfirm);

        rvCategories = findViewById(R.id.rvCategories);
        rvSubCategories = findViewById(R.id.rvSubCategories);
        rvProductCategories = findViewById(R.id.rvProductCategories);

        rvCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvSubCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        rvProductCategories.setLayoutManager(new GridLayoutManager(this, 3));

        cart.setOnClickListener(v -> openCartActivity());
        itemCountTextView.setOnClickListener(v -> openCartActivity());
        confirmBtn.setOnClickListener(v -> openCartActivity());

        databaseHelper = new DatabaseHelper(this);

        // Check if coming from pending orders
        checkPendingOrderData();

        fetchCategories();
        updateTotalUI();
    }

    private void openCartActivity() {
        if (selectedItemCount == 0) {
            Toast.makeText(this, "Please select your products", Toast.LENGTH_SHORT).show();
            return;  // ❌ Stop further execution if no product is selected
        }

        Intent intent = new Intent(StartOrderActivity.this, CartActivity.class);
        intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
        startActivity(intent);
    }

    private void fetchCategories() {
        RetrofitClient.getApiService().categoryData(1).enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CategoryAdapter categoryAdapter = new CategoryAdapter(response.body(), StartOrderActivity.this::fetchSubCategories);
                    rvCategories.setAdapter(categoryAdapter);
                }
            }

            @Override
            public void onFailure(Call<CategoriesResponse> call, Throwable throwable) {
                Log.e("API_ERROR", "Failed to fetch categories: " + throwable.getMessage());
            }
        });
    }

    private void fetchSubCategories(int categoryId) {
        RetrofitClient.getApiService().subCategoryData(categoryId).enqueue(new Callback<SubCategoriesResponse>() {
            @Override
            public void onResponse(Call<SubCategoriesResponse> call, Response<SubCategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SubcategoryAdapter subcategoryAdapter = new SubcategoryAdapter(response.body(), StartOrderActivity.this::fetchProductCategories);
                    rvSubCategories.setAdapter(subcategoryAdapter);
                }
            }

            @Override
            public void onFailure(Call<SubCategoriesResponse> call, Throwable throwable) {
                Log.e("API_ERROR", "Failed to fetch subcategories: " + throwable.getMessage());
            }
        });
    }

    private void fetchProductCategories(int subcategoryId) {
        RetrofitClient.getApiService().productCategoryData(subcategoryId).enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ProductResponse.Datum> productList = response.body().getData();

                    // Initialize adapter with the same selectedProductIds set
                    productAdapter = new ProductAdapter(productList, StartOrderActivity.this::updateSelectedProducts, selectedProductIds);

                    rvProductCategories.setAdapter(productAdapter);
                }
            }

            @Override
            public void onFailure(Call<ProductResponse> call, Throwable throwable) {
                Log.e("API_ERROR", "Failed to fetch product categories: " + throwable.getMessage());
            }
        });
    }

    private void updateSelectedProducts(int productId, String productName, double price, boolean isSelected) {
        if (isSelected) {
            selectedProducts.put(productId, new String[]{productName, String.valueOf(price)});
            selectedItemCount++;
            totalAmount += price;
        } else {
            selectedProducts.remove(productId);
            selectedItemCount--;
            totalAmount -= price;
        }

        updateTotalUI();

        // **Make Sure UI Refreshes**
        if (productAdapter != null) {
            productAdapter.notifyDataSetChanged();  // **Force Full UI Refresh**
        }
    }

    private void updateTotalUI() {
        itemCountTextView.setText(String.valueOf(selectedItemCount));
        grandTotalTextView.setText("₹" + String.format("%.2f", totalAmount));

        if (selectedItemCount > 0) {
            cartBadge.setText(String.valueOf(selectedItemCount));
            cartBadge.setVisibility(View.VISIBLE);
        } else {
            cartBadge.setVisibility(View.GONE);
        }

        if (productAdapter != null) {
            productAdapter.notifyDataSetChanged();  // Ensure adapter updates after data change
        }
    }

    @Override
    public void onBackPressed() {
        Intent upIntent = new Intent(this, HomeActivity.class);
        upIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(upIntent);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    //fix
    private void checkPendingOrderData() {
        SharedPreferences sharedPreferences = getSharedPreferences("OrderPrefs", MODE_PRIVATE);
        boolean isFromPending = sharedPreferences.getBoolean("FROM_PENDING", false);

        if (isFromPending) {
            String orderNo = sharedPreferences.getString("ORDER_NO", "");
            if (!orderNo.isEmpty()) {
                List<Pending> pendingList = databaseHelper.getOrdersByOrderNoInPendingStatus(orderNo);
                loadPendingProducts(pendingList);
            }

            // Reset the flag so it doesn't interfere later
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("FROM_PENDING", false);
            editor.apply();
        }
    }



    //fix
    private void loadPendingProducts(List<Pending> pendingList) {
        if (pendingList != null && !pendingList.isEmpty()) {
            for (Pending p : pendingList) {
                int productId = p.getProduct().hashCode(); // Unique key
                double price = p.getRate();
                int quantity = p.getQuantity();

                if (!selectedProducts.containsKey(productId)) {
                    selectedProducts.put(productId, new String[]{p.getProduct(), String.valueOf(price), String.valueOf(quantity)});
                    selectedItemCount += quantity;
                    totalAmount += (price * quantity);
                }
            }
            updateTotalUI();
        }
    }


}
