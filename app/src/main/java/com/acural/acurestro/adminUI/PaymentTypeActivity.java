package com.acural.acurestro.adminUI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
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
import com.acural.acurestro.adminAdapter.GetPaymentAdapter;
import com.acural.acurestro.adminModel.PaymentCreateResponse;
import com.acural.acurestro.adminModel.PaymentGetResponse;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentTypeActivity extends AppCompatActivity {

    ImageView backPayment;
    Button newPaymentType;
    RecyclerView getPayment;
    ApiInterface apiInterface;
    GetPaymentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_type);
        LinearLayout mainContent1 = findViewById(R.id.rootLayout);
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
        backPayment = findViewById(R.id.imgBackPayment);
        newPaymentType = findViewById(R.id.btnAddPaymentType);
        getPayment = findViewById(R.id.rvGetPayment);

        getPayment.setLayoutManager(new LinearLayoutManager(this));

        apiInterface = RetrofitClient.getClient().create(ApiInterface.class);

        // 🟢 Get adminId from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String adminIdStr = prefs.getString("admin_id", "-1");
        int adminId = Integer.parseInt(adminIdStr);


        getPaymentData(adminId);

        backPayment.setOnClickListener(v -> onBackPressed());

        newPaymentType.setOnClickListener(v -> openAddPaymentDialog());
    }

    private void getPaymentData(int adminId) {
        Log.d("PaymentDebug", "Fetching data for admin_id: " + adminId); // LOG

        Call<PaymentGetResponse> call = apiInterface.getPaymentData(0, "", adminId);
        call.enqueue(new Callback<PaymentGetResponse>() {
            @Override
            public void onResponse(Call<PaymentGetResponse> call, Response<PaymentGetResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d("PaymentDebug", "API Success: " + new Gson().toJson(response.body())); // LOG full response

                    if (response.body().getStatus() == 200) {
                        List<PaymentGetResponse.Datum> allPayments = response.body().getData();
                        adapter = new GetPaymentAdapter(allPayments);
                        getPayment.setAdapter(adapter);
                        Log.d("PaymentDebug", "✅ Adapter set with size: " + allPayments.size());


                    } else {
                        Log.e("PaymentDebug", "API returned status != 1");
                    }
                } else {
                    Log.e("PaymentDebug", "Response failed or empty");
                }
            }

            @Override
            public void onFailure(Call<PaymentGetResponse> call, Throwable t) {
                Log.e("PaymentDebug", "API Failure: " + t.getMessage()); // LOG failure
            }
        });
    }

    private void openAddPaymentDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.add_new_payment_type, null);

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(PaymentTypeActivity.this);
        builder.setView(dialogView);

        final androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();

        TextInputEditText etPaymentName = dialogView.findViewById(R.id.edtnewPaymentType);
        Button btnSave = dialogView.findViewById(R.id.btnAddNewPayment);
        ImageView close = dialogView.findViewById(R.id.btnNewPaymentClose);

        close.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String newPayment = etPaymentName.getText().toString().trim();

            // ✅ Get adminId from SharedPreferences
            SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            String adminIdStr = prefs.getString("admin_id", "-1");
            int adminId = Integer.parseInt(adminIdStr);

            Log.d("PaymentDebugC", "Entered payment name: " + newPayment);
            Log.d("PaymentDebugc", "Fetched adminId from SharedPreferences: " + adminId);

            if (!newPayment.isEmpty()) {
                // 🚀 API Call to create new payment method
                Log.d("PaymentDebugC", "Making API call to createPaymentData()");
                Call<PaymentCreateResponse> call = apiInterface.createPaymentData(newPayment, adminId);
                call.enqueue(new Callback<PaymentCreateResponse>() {
                    @Override
                    public void onResponse(Call<PaymentCreateResponse> call, Response<PaymentCreateResponse> response) {
                        Log.d("PaymentDebugC", "API Response received");

                        if (response.isSuccessful() && response.body() != null) {
                            PaymentCreateResponse res = response.body();
                            Log.d("PaymentDebugC", "API Success: " + new Gson().toJson(res));

                            if (res.getStatus() == 200) {
                                Toast.makeText(PaymentTypeActivity.this, "✅ Added: " + res.getData().getName(), Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                getPaymentData(adminId); // 🔄 Refresh list
                            } else {
                                Toast.makeText(PaymentTypeActivity.this, "Server Error: " + res.getMessage(), Toast.LENGTH_SHORT).show();
                                Log.e("PaymentDebugC", "Server Error: " + res.getMessage());
                            }
                        } else {
                            Toast.makeText(PaymentTypeActivity.this, "Failed to add payment type", Toast.LENGTH_SHORT).show();
                            Log.e("PaymentDebugC", "API response unsuccessful or body null");
                        }
                    }

                    @Override
                    public void onFailure(Call<PaymentCreateResponse> call, Throwable t) {
                        Toast.makeText(PaymentTypeActivity.this, "API Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e("PaymentDebugC", "API Failure: " + t.getMessage());
                    }
                });
            } else {
                etPaymentName.setError("Enter payment type");
                Log.w("PaymentDebugC", "Empty payment type entered");
            }
        });
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(PaymentTypeActivity.this, ItemMasterActivity.class);
        startActivity(intent);
        finish();
    }

}