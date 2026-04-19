package com.acural.acurestro.adminUI;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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
import com.acural.acurestro.adminAdapter.AddInventoryAdapter;
import com.acural.acurestro.adminModel.AddStockResponse;
import com.acural.acurestro.adminModel.CreateInventoryResponse;
import com.acural.acurestro.adminModel.OutletResponse;
import com.acural.acurestro.adminModel.OutletWiseProductResponse;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddInventoryActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_ADMIN_TOKEN_NO = "TOKEN_ID";
    public static final String KEY_ADMIN_ID = "admin_id";

    RecyclerView getInventory;
    AddInventoryAdapter adapter;
    Button addInventory;
    ImageView back;
    String selectedOutletId = "", selectedProductId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_inventory);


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


        getInventory = findViewById(R.id.rvGetInventory);
        addInventory = findViewById(R.id.btn_add_inventory);

        back= findViewById(R.id.inventoryBack);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        getInventory.setLayoutManager(new LinearLayoutManager(this));

        addInventory.setOnClickListener(v -> openAddOutletDialog());

        fetchInventoryData();
    }

    private void openAddOutletDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.add_inventory);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
            );
        }

        LinearLayout btnClose = dialog.findViewById(R.id.imgClose);
        TextInputLayout selectOutlet = dialog.findViewById(R.id.intSelectOutlet);
        TextInputLayout selectProduct = dialog.findViewById(R.id.intInventoryProduct);
        TextInputLayout productUnitType = dialog.findViewById(R.id.intProductType);
        TextInputLayout initialStock = dialog.findViewById(R.id.intInitialStock);
        TextInputLayout minimumStock = dialog.findViewById(R.id.intMinimumStock);
        TextInputLayout supplierName = dialog.findViewById(R.id.intSupplierName);
        TextInputLayout supplierAddress = dialog.findViewById(R.id.intSupplierAddress);
        Button saveInventory = dialog.findViewById(R.id.btnSaveInventory);

        btnClose.setOnClickListener(v -> dialog.dismiss());

        // Disable typing in dropdowns
        selectOutlet.getEditText().setFocusable(false);
        selectOutlet.getEditText().setClickable(true);
        selectOutlet.getEditText().setInputType(0);

        selectProduct.getEditText().setFocusable(false);
        selectProduct.getEditText().setClickable(true);
        selectProduct.getEditText().setInputType(0);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(KEY_ADMIN_TOKEN_NO, "");
        String adminId = prefs.getString(KEY_ADMIN_ID, "");

        // 🔹 SELECT OUTLET
        selectOutlet.getEditText().setOnClickListener(v -> {
            ApiInterface apiInterface = RetrofitClient.getApiService();
            Call<OutletResponse> call = apiInterface.getOutletData("Bearer " + token);
            call.enqueue(new Callback<OutletResponse>() {
                @Override
                public void onResponse(Call<OutletResponse> call, Response<OutletResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<OutletResponse.Datum> outlets = response.body().getData().getData();
                        if (outlets != null && !outlets.isEmpty()) {
                            List<String> outletNames = new ArrayList<>();
                            for (OutletResponse.Datum o : outlets) {
                                outletNames.add(o.getName());
                            }

                            AlertDialog.Builder builder = new AlertDialog.Builder(AddInventoryActivity.this);
                            builder.setTitle("Select Outlet");
                            builder.setItems(outletNames.toArray(new String[0]), (dialogInterface, i) -> {
                                selectOutlet.getEditText().setText(outletNames.get(i));
                                selectedOutletId = String.valueOf(outlets.get(i).getId());
                            });
                            builder.show();
                        }
                    } else {
                        Toast.makeText(AddInventoryActivity.this, "Failed to load outlets", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<OutletResponse> call, Throwable t) {
                    Toast.makeText(AddInventoryActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // 🔹 SELECT PRODUCT (ALL PRODUCTS)
        selectProduct.getEditText().setOnClickListener(v -> {
            if (selectedOutletId.isEmpty()) {
                Toast.makeText(AddInventoryActivity.this, "Please select outlet first!", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiInterface apiInterface = RetrofitClient.getApiService();
            Call<OutletWiseProductResponse> call = apiInterface.getAllProducts("Bearer " + token, selectedOutletId);

            call.enqueue(new Callback<OutletWiseProductResponse>() {
                @Override
                public void onResponse(Call<OutletWiseProductResponse> call, Response<OutletWiseProductResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getProducts() != null) {
                        List<OutletWiseProductResponse.Product> products = response.body().getProducts();
                        if (!products.isEmpty()) {
                            List<String> productNames = new ArrayList<>();
                            for (OutletWiseProductResponse.Product p : products) {
                                productNames.add(p.getName());
                            }

                            AlertDialog.Builder builder = new AlertDialog.Builder(AddInventoryActivity.this);
                            builder.setTitle("Select Product");
                            builder.setItems(productNames.toArray(new String[0]), (dialogInterface, i) -> {
                                selectProduct.getEditText().setText(productNames.get(i));
                                selectedProductId = String.valueOf(products.get(i).getId());
                            });
                            builder.show();
                        } else {
                            Toast.makeText(AddInventoryActivity.this, "No products found for this outlet", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(AddInventoryActivity.this, "Failed to load products", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<OutletWiseProductResponse> call, Throwable t) {
                    Toast.makeText(AddInventoryActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // 🔹 UNIT TYPE SELECTOR
        productUnitType.getEditText().setFocusable(false);
        productUnitType.getEditText().setClickable(true);

        productUnitType.getEditText().setOnClickListener(v -> {
            String[] options = {"Weight", "Piece"};

            AlertDialog.Builder builder = new AlertDialog.Builder(AddInventoryActivity.this);
            builder.setTitle("Select Unit Type")
                    .setItems(options, (dialogg, which) -> {
                        productUnitType.getEditText().setText(options[which]);
                        dialogg.dismiss();
                    })
                    .show();
        });

        // 🔹 SAVE INVENTORY
        saveInventory.setOnClickListener(v -> {
            String outletName = selectOutlet.getEditText().getText().toString().trim();
            String productName = selectProduct.getEditText().getText().toString().trim();
            String unitType = productUnitType.getEditText().getText().toString().trim();
            String inStock = initialStock.getEditText().getText().toString().trim();
            String minStock = minimumStock.getEditText().getText().toString().trim();
            String supplier = supplierName.getEditText().getText().toString().trim();
            String address = supplierAddress.getEditText().getText().toString().trim();

            if (outletName.isEmpty() || productName.isEmpty() || unitType.isEmpty() ||
                    inStock.isEmpty() || minStock.isEmpty() || supplier.isEmpty() || address.isEmpty()) {
                Toast.makeText(AddInventoryActivity.this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiInterface apiInterface = RetrofitClient.getApiService();
            Call<CreateInventoryResponse> call = apiInterface.createInventoryData(
                    "Bearer " + token,
                    selectedOutletId,
                    selectedProductId,
                    adminId,
                    unitType,
                    inStock,
                    minStock,
                    "00", "00", "00",   // Dummy prices for now
                    supplier,
                    address
            );

            call.enqueue(new Callback<CreateInventoryResponse>() {
                @Override
                public void onResponse(Call<CreateInventoryResponse> call, Response<CreateInventoryResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(AddInventoryActivity.this, "✅ " + response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        fetchInventoryData();
                    } else {
                        Toast.makeText(AddInventoryActivity.this, "Inventory already exists for this product.", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<CreateInventoryResponse> call, Throwable t) {
                    Toast.makeText(AddInventoryActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    // 🔹 FETCH INVENTORY DATA
    public void fetchInventoryData() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(KEY_ADMIN_TOKEN_NO, "");

        if (token.isEmpty()) {
            Toast.makeText(this, "Token not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiInterface apiInterface = RetrofitClient.getApiService();
        Call<AddStockResponse> call = apiInterface.getInventoryData("Bearer " + token);

        call.enqueue(new Callback<AddStockResponse>() {
            @Override
            public void onResponse(Call<AddStockResponse> call, Response<AddStockResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<AddStockResponse.Inventory> inventoryList = response.body().getInventories();
                    if (inventoryList != null && !inventoryList.isEmpty()) {
                        adapter = new AddInventoryAdapter(AddInventoryActivity.this, inventoryList);
                        getInventory.setAdapter(adapter);
                    } else {
                        Toast.makeText(AddInventoryActivity.this, "No inventory data found.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AddInventoryActivity.this, "Failed to fetch data.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AddStockResponse> call, Throwable t) {
                Toast.makeText(AddInventoryActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(AddInventoryActivity.this, InventoryActivity.class);
        startActivity(intent);
        finish();  // ✅ Activity ko properly finish karega
    }
}
