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
import com.acural.acurestro.adminAdapter.BuyerInventoryAdapter;
import com.acural.acurestro.adminModel.BuyerInventoryResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuyerInventoryActivity extends AppCompatActivity {

    ImageView back;
    RecyclerView buyer;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_ADMIN_TOKEN_NO = "TOKEN_ID";

    BuyerInventoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buyer_inventory);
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


        back = findViewById(R.id.buyBack);
        buyer = findViewById(R.id.rvBuyInventory);

        buyer.setLayoutManager(new LinearLayoutManager(this));

        back.setOnClickListener(v -> onBackPressed());

        fetchBuyerInventory();
    }

    private void fetchBuyerInventory() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(KEY_ADMIN_TOKEN_NO, null);

        if (token == null) {
            Toast.makeText(this, "Token not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);
        Call<BuyerInventoryResponse> call = apiInterface.getBuyerInventory("Bearer " + token);

        call.enqueue(new Callback<BuyerInventoryResponse>() {
            @Override
            public void onResponse(Call<BuyerInventoryResponse> call, Response<BuyerInventoryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<BuyerInventoryResponse.StockInSupplier> list = response.body().getStockInSuppliers();
                    if (list != null && !list.isEmpty()) {
                        adapter = new BuyerInventoryAdapter(BuyerInventoryActivity.this, list);
                        buyer.setAdapter(adapter);
                    } else {
                        Toast.makeText(BuyerInventoryActivity.this, "No inventory data found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(BuyerInventoryActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
                    Log.e("BuyerInventory", "Response error: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<BuyerInventoryResponse> call, Throwable t) {
                Toast.makeText(BuyerInventoryActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("BuyerInventory", "onFailure: ", t);
            }
        });
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(BuyerInventoryActivity.this, InventoryActivity.class);
        startActivity(intent);
        finish();  // ✅ Activity ko properly finish karega
    }
}
