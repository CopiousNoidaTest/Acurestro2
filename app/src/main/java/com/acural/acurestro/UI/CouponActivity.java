package com.acural.acurestro.UI;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adapter.CouponAdapter;
import com.acural.acurestro.model.CouponResponse;
import com.acural.acurestro.model.LoginResponse;
import com.acural.acurestro.utils.SessionManager;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


//fix
public class CouponActivity extends AppCompatActivity {

    TextView discountAmt;
    EditText tvSearch;
    Button apply;
    ImageView coupnBack;
    RecyclerView couponRecyclerview;
    List<CouponResponse.Datum> couponList = new ArrayList<>();
    CouponAdapter couponAdapter;
    int selectedCouponPos = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coupon);

        coupnBack = findViewById(R.id.imgCouponBack);
        discountAmt = findViewById(R.id.tvAmount);
        tvSearch = findViewById(R.id.etCoupon);
        apply = findViewById(R.id.btnApply);
        couponRecyclerview = findViewById(R.id.rvCoupon);

        couponRecyclerview.setLayoutManager(new LinearLayoutManager(this));

        selectedCouponPos = getIntent().getIntExtra("selectedPosition", 0);

        apply.setOnClickListener(v -> {
            String discount = discountAmt.getText().toString().replace("₹", "").replace("%", "").trim();

            CouponResponse.Datum selectedCoupon = couponAdapter.getSelectedCoupon(); // ✅ use filtered list's selected item

            if (selectedCoupon == null) {
                Toast.makeText(this, "Please select a coupon", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent resultIntent = new Intent();
            resultIntent.putExtra("discount", discount);
            resultIntent.putExtra("type", discountAmt.getText().toString().contains("%") ? "percentage" : "fixed");
            resultIntent.putExtra("selectedPosition", couponAdapter.getSelectedPosition()); // yeh waise optional hai
            resultIntent.putExtra("couponCode", selectedCoupon.getCouponCode());
            resultIntent.putExtra("description", selectedCoupon.getDescription());
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        tvSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterCoupons(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        coupnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        getCoupons();
    }

    private void getCoupons() {
        SessionManager sessionManager = new SessionManager(this);
        LoginResponse response = sessionManager.getUserResponse();

        if (response != null && response.getUser() != null) {
            int adminId = Integer.parseInt(response.getUser().getParentIdAsString());

            ApiInterface api = RetrofitClient.getClient().create(ApiInterface.class);
            Call<CouponResponse> call = api.getCouponData(adminId);

            call.enqueue(new Callback<CouponResponse>() {

                @Override
                public void onResponse(Call<CouponResponse> call, Response<CouponResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Log.d("CouponAPI", "Success Response: " + new Gson().toJson(response.body())); // Log the full response

                        CouponResponse couponResponse = response.body();
                        List<CouponResponse.Datum> allCoupons = couponResponse.getData();

                        for (CouponResponse.Datum item : allCoupons) {
                            if (isCouponValid(item.getOfferExpiry())) {
                                couponList.add(item);
                            }
                        }

                        couponAdapter = new CouponAdapter(couponList, selectedCouponPos, discountText -> {
                            discountAmt.setText(discountText);
                        });
                        couponRecyclerview.setAdapter(couponAdapter);

                        if (!couponList.isEmpty() && selectedCouponPos < couponList.size()) {
                            CouponResponse.Datum selectedCoupon = couponList.get(selectedCouponPos);
                            String discountText;
                            if ("fixed".equalsIgnoreCase(selectedCoupon.getCouponType())) {
                                discountText = "₹" + selectedCoupon.getFixedDiscount();
                            } else if ("percentage".equalsIgnoreCase(selectedCoupon.getCouponType())) {
                                discountText = selectedCoupon.getDiscountPercentage() + "%";
                            } else {
                                discountText = "Special Offer";
                            }
                            discountAmt.setText(discountText);
                        }

                        couponAdapter.notifyDataSetChanged();
                    } else {
                        Log.e("CouponAPI", "Error Response Code: " + response.code());
                        Log.e("CouponAPI", "Error Body: " + response.errorBody());
                        Toast.makeText(CouponActivity.this, "Failed to load coupons", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<CouponResponse> call, Throwable t) {
                    Log.e("CouponAPI", "Request Failed: " + t.getMessage(), t);
                    Toast.makeText(CouponActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }

            });

        } else {
            Toast.makeText(this, "Admin ID not found", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isCouponValid(String expiryDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date expiry = sdf.parse(expiryDate);
            return expiry != null && new Date().before(expiry);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void filterCoupons(String keyword) {
        List<CouponResponse.Datum> filteredList = new ArrayList<>();

        for (CouponResponse.Datum item : couponList) {
            if (item.getCouponCode().toLowerCase().contains(keyword.toLowerCase())) {
                filteredList.add(item);
            }
        }

        couponAdapter.updateList(filteredList);
    }

}
