package com.acural.acurestro.adminUI;

import android.app.DatePickerDialog;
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

import androidx.appcompat.app.AlertDialog;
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
import com.acural.acurestro.adminAdapter.CouponAdapter;
import com.acural.acurestro.adminModel.CouponDelete;
import com.acural.acurestro.adminModel.CouponUpdateResponse;
import com.acural.acurestro.adminModel.CreateCoupnResponse;
import com.acural.acurestro.model.CouponResponse;
import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminCouponActivity extends AppCompatActivity {

    Button addCoupon;
    ImageView coponBack;
    RecyclerView coupon;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_coupon);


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


        addCoupon = findViewById(R.id.btn_add_coupon);
        coponBack = findViewById(R.id.imgCopBackk);
        coupon= findViewById(R.id.rvGetCoupon);

        coponBack.setOnClickListener(v -> onBackPressed());
        addCoupon.setOnClickListener(v -> openAddCouponDialog());

        fetchAllCoupons();
    }

    private void openAddCouponDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_coupon);
        dialog.setCancelable(true);

        // All input layouts
        TextInputLayout layoutCpnCode = dialog.findViewById(R.id.layoutCouponCode);
        TextInputLayout layoutCpnType = dialog.findViewById(R.id.layoutCouponType);
        TextInputLayout layoutExpryDate = dialog.findViewById(R.id.layoutOfferExpiry);
        TextInputLayout layoutMaxAmt = dialog.findViewById(R.id.layoutMaxAmt);
        TextInputLayout layoutDiscAmt = dialog.findViewById(R.id.layoutEnterDiscPer);
        TextInputLayout layoutTotalAmt = dialog.findViewById(R.id.layoutTotalAmt);
        TextInputLayout layoutProductID = dialog.findViewById(R.id.layoutProductId);
        TextInputLayout layoutDiscPercent = dialog.findViewById(R.id.layoutProductDiscPercent);
        TextInputLayout layoutFixedDisc = dialog.findViewById(R.id.layoutFixedDiscount);
        TextInputLayout layoutSpeclDiscPer = dialog.findViewById(R.id.layoutSpecialDiscPer);
        TextInputLayout layoutDiscTotalAmt = dialog.findViewById(R.id.layoutDiscountTotalAmt);
        TextInputLayout layoutDesc = dialog.findViewById(R.id.layoutDescription);
        TextInputEditText cpnType = dialog.findViewById(R.id.txtCouponType);
        Button btnApply = dialog.findViewById(R.id.btnApplyCreateCoupon);
        ImageView backCoup= dialog. findViewById(R.id.btnClose);
        backCoup.setOnClickListener(v -> dialog.dismiss());
        LottieAnimationView lottieView = dialog.findViewById(R.id.lottieView);

        // Hide unnecessary fields initially
        hideAllFields(layoutCpnCode, layoutExpryDate, layoutMaxAmt, layoutDiscAmt, layoutTotalAmt,
                layoutProductID, layoutDiscPercent, layoutFixedDisc, layoutSpeclDiscPer, layoutDiscTotalAmt, layoutDesc);

        // Setup coupon type selection
        String[] couponTypes = {"Fixed", "Percentage", "Special"};
        cpnType.setFocusable(false);
        cpnType.setClickable(true);
        layoutExpryDate.getEditText().setFocusable(false);
        layoutExpryDate.getEditText().setClickable(true);

        cpnType.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Select Coupon Type");
            builder.setItems(couponTypes, (dialog1, which) -> {
                String selectedType = couponTypes[which];
                cpnType.setText(selectedType);
                updateUIForCouponType(selectedType, layoutCpnCode, layoutExpryDate, layoutMaxAmt,
                        layoutDiscPercent, layoutFixedDisc, layoutSpeclDiscPer, layoutDiscTotalAmt, layoutDesc);
            });
            builder.show();
        });

        // Expiry date picker
        layoutExpryDate.getEditText().setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String formattedDate = String.format("%04d/%02d/%02d",
                                selectedYear, selectedMonth + 1, selectedDay);
                        layoutExpryDate.getEditText().setText(formattedDate);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });

        // Create coupon (API call)
        btnApply.setOnClickListener(v -> {
            String couponCode = getText(layoutCpnCode);
            String couponType = getText(layoutCpnType);
            String offerExpiry = getText(layoutExpryDate);
            String maximumAmount = getText(layoutMaxAmt);
            String discountPercentage = getText(layoutDiscAmt);
            String totalAmount = getText(layoutTotalAmt);
            String productId = getText(layoutProductID);
            String productDiscountPercentage = getText(layoutDiscPercent);
            String productDiscountFixed = getText(layoutFixedDisc);
            String specialDiscountPercentage = getText(layoutSpeclDiscPer);
            String specialDiscountTotalAmount = getText(layoutDiscTotalAmt);
            String description = getText(layoutDesc);

            if (couponCode.isEmpty() || couponType.isEmpty() || offerExpiry.isEmpty()) {
                Toast.makeText(this, "Please fill all mandatory fields!", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String adminId = prefs.getString(KEY_ADMIN_ID, "0");

            ApiInterface apiInterface = RetrofitClient.getApiService();
            Call<CreateCoupnResponse> call = apiInterface.createCouponData(
                    adminId,
                    couponCode,
                    couponType,
                    offerExpiry,
                    maximumAmount.isEmpty() ? null : maximumAmount,
                    discountPercentage.isEmpty() ? null : discountPercentage,
                    totalAmount.isEmpty() ? null : totalAmount,
                    productId.isEmpty() ? null : productId,
                    productDiscountPercentage.isEmpty() ? null : productDiscountPercentage,
                    productDiscountFixed.isEmpty() ? null : productDiscountFixed,
                    specialDiscountPercentage.isEmpty() ? null : specialDiscountPercentage,
                    specialDiscountTotalAmount.isEmpty() ? null : specialDiscountTotalAmount,
                    description
            );

            call.enqueue(new Callback<CreateCoupnResponse>() {
                @Override
                public void onResponse(Call<CreateCoupnResponse> call, Response<CreateCoupnResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(AdminCouponActivity.this, "Coupon Created Successfully!", Toast.LENGTH_SHORT).show();
                        lottieView.setVisibility(View.VISIBLE);
                        lottieView.playAnimation();

                        lottieView.postDelayed(() -> {
                            lottieView.setVisibility(View.GONE);
                            dialog.dismiss();

                            fetchAllCoupons();

                        }, 2000);
                    } else {
                        Log.e("AdminCouponAPI", "Failed to create coupon! Code: " + response.code());
                        try {
                            Log.e("AdminCouponAPI", "ErrorBody: " + response.errorBody().string());
                        } catch (Exception e) { e.printStackTrace(); }
                        Toast.makeText(AdminCouponActivity.this, "Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<CreateCoupnResponse> call, Throwable t) {
                    Log.e("AdminCouponAPI", "Error: " + t.getMessage(), t);
                    Toast.makeText(AdminCouponActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });


        dialog.show();
    }

    // Hide all layouts initially
    private void hideAllFields(TextInputLayout... layouts) {
        for (TextInputLayout layout : layouts) {
            layout.setVisibility(View.GONE);
        }
    }

    private void updateUIForCouponType(String type, TextInputLayout layoutCpnCode, TextInputLayout layoutExpryDate,
                                       TextInputLayout layoutMaxAmt, TextInputLayout layoutDiscPercent,
                                       TextInputLayout layoutFixedDisc, TextInputLayout layoutSpeclDiscPer,
                                       TextInputLayout layoutDiscTotalAmt, TextInputLayout layoutDesc) {

        layoutCpnCode.setVisibility(View.VISIBLE);
        layoutExpryDate.setVisibility(View.VISIBLE);
        layoutMaxAmt.setVisibility(View.VISIBLE);
        layoutDesc.setVisibility(View.VISIBLE);

        layoutDiscPercent.setVisibility(View.GONE);
        layoutFixedDisc.setVisibility(View.GONE);
        layoutSpeclDiscPer.setVisibility(View.GONE);
        layoutDiscTotalAmt.setVisibility(View.GONE);

        switch (type) {
            case "Fixed":
                layoutFixedDisc.setVisibility(View.VISIBLE);
                break;
            case "Percentage":
                layoutDiscPercent.setVisibility(View.VISIBLE);
                break;
            case "Special":
                layoutSpeclDiscPer.setVisibility(View.VISIBLE);
                layoutDiscTotalAmt.setVisibility(View.VISIBLE);
                break;
        }
    }

    private String getText(TextInputLayout layout) {
        return layout.getEditText() != null ? layout.getEditText().getText().toString().trim() : "";
    }


    private void fetchAllCoupons() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminId = prefs.getString(KEY_ADMIN_ID, "0");

        ApiInterface api = RetrofitClient.getClient().create(ApiInterface.class);
        Call<CouponResponse> call = api.getCouponData(Integer.parseInt(adminId));

        call.enqueue(new Callback<CouponResponse>() {
            @Override
            public void onResponse(Call<CouponResponse> call, Response<CouponResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CouponAdapter adapter = new CouponAdapter(response.body().getData(), coupon -> {
                        // ✅ Coupon pe click hua to dialog open karo
                        openModifyCouponDialog(coupon);
                    });

                    coupon.setLayoutManager(new LinearLayoutManager(AdminCouponActivity.this));
                    coupon.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<CouponResponse> call, Throwable t) {
                Toast.makeText(AdminCouponActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void openModifyCouponDialog(CouponResponse.Datum coupon) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_modify_coupon);
        dialog.setCancelable(true);

        TextInputLayout layoutExpiry = dialog.findViewById(R.id.edtExpiryDate);
        TextInputLayout layoutMax = dialog.findViewById(R.id.edtLayoutPayemtTypee);
        TextInputEditText edtExpiry = dialog.findViewById(R.id.edExpiryDate);
        TextInputEditText edtMax = dialog.findViewById(R.id.edtMaxDiscount);
        Button btnUpdate = dialog.findViewById(R.id.btnCouponUpdate);
        Button btnDelete = dialog.findViewById(R.id.btnCouponDelete);
        ImageView btnClose = dialog.findViewById(R.id.btnPaymentClose);

        // ✅ Prefill fields
        edtExpiry.setText(coupon.getOfferExpiry());
        edtMax.setText(coupon.getMaximumAmount());

        // ✅ Close button
        btnClose.setOnClickListener(v -> dialog.dismiss());

        // ✅ Date picker for expiry
        edtExpiry.setFocusable(false);
        edtExpiry.setClickable(true);
        edtExpiry.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, y, m, d) -> {
                edtExpiry.setText(String.format("%04d/%02d/%02d", y, m + 1, d));
            }, year, month, day);
            datePickerDialog.show();
        });

        // ✅ Update coupon
        btnUpdate.setOnClickListener(v -> {
            String newExpiry = edtExpiry.getText().toString().trim();
            String newMax = edtMax.getText().toString().trim();

            if (newExpiry.isEmpty() || newMax.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiInterface api = RetrofitClient.getApiService();
            Call<CouponUpdateResponse> call = api.adminEditCoupon(coupon.getId(), newExpiry, newMax);
            call.enqueue(new Callback<CouponUpdateResponse>() {
                @Override
                public void onResponse(Call<CouponUpdateResponse> call, Response<CouponUpdateResponse> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(AdminCouponActivity.this, "Coupon updated", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        fetchAllCoupons(); // RecyclerView refresh
                    }
                }

                @Override
                public void onFailure(Call<CouponUpdateResponse> call, Throwable t) {
                    Toast.makeText(AdminCouponActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // ✅ Delete coupon
        btnDelete.setOnClickListener(v -> {
            ApiInterface api = RetrofitClient.getApiService();
            Call<CouponDelete> call = api.deleteCoupon(coupon.getId());
            call.enqueue(new Callback<CouponDelete>() {
                @Override
                public void onResponse(Call<CouponDelete> call, Response<CouponDelete> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(AdminCouponActivity.this, "Coupon deleted", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        fetchAllCoupons(); // RecyclerView refresh
                    }
                }

                @Override
                public void onFailure(Call<CouponDelete> call, Throwable t) {
                    Toast.makeText(AdminCouponActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }


}
