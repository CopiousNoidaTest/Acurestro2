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
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminAdapter.SupplierInventory;
import com.acural.acurestro.adminModel.SupplierResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SupplierActivity extends AppCompatActivity {

    private ImageView back;
    private RecyclerView suppRecycler;
    private SupplierInventory adapter;

    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_ADMIN_TOKEN_NO = "TOKEN_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_supplier);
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

        back = findViewById(R.id.supBack);
        suppRecycler = findViewById(R.id.rvSuppInventory);

        suppRecycler.setLayoutManager(new LinearLayoutManager(this));

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        fetchSupplierData();
    }

    private void fetchSupplierData() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(KEY_ADMIN_TOKEN_NO, null);

        if (token == null) {
            Toast.makeText(this, "⚠️ Token missing. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiInterface apiInterface = RetrofitClient.getApiService();

        Call<SupplierResponse> call = apiInterface.getSupplierInventory("Bearer " + token);
        call.enqueue(new Callback<SupplierResponse>() {
            @Override
            public void onResponse(Call<SupplierResponse> call, Response<SupplierResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<SupplierResponse.Stockout> stockouts = response.body().getStockouts();
                    if (stockouts != null && !stockouts.isEmpty()) {
                        adapter = new SupplierInventory(stockouts);
                        suppRecycler.setAdapter(adapter);
                    } else {
                        Toast.makeText(SupplierActivity.this, "No supplier data found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(SupplierActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
                    Log.e("SUPPLIER_API", "Response Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<SupplierResponse> call, Throwable t) {
                Toast.makeText(SupplierActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("SUPPLIER_API", "Failure: " + t.getMessage());
            }
        });
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(SupplierActivity.this, InventoryActivity.class);
        startActivity(intent);
        finish();  // ✅ Activity ko properly finish karega
    }
}
