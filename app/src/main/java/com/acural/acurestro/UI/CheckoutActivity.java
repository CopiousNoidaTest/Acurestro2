package com.acural.acurestro.UI;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.DatePickerDialog;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Parcelable;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.PaymentGetResponse;
import com.acural.acurestro.model.CouponResponse;
import com.acural.acurestro.model.LoginResponse;
import com.acural.acurestro.printerUtils.SunmiPrintHelper;
import com.acural.acurestro.utils.DatabaseHelper;
import com.acural.acurestro.utils.SessionManager;
import com.acural.acurestro.utils.SharedPreManager;
import com.airbnb.lottie.LottieAnimationView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends AppCompatActivity {

    //correct
    TextView checkoutTotal, subTotal, tvdiscountAmt, allCoupons, bestCoupon;
    GridLayout paymentGrid;
    EditText discountAmt, phoneNo;
    public static EditText  name, addressBox, birthDate, anniversaryDate, note, email;
    private Button btnTakeAway, btnDineIn, upi, online, swiggy, zomato, cash, card, magicpin, split, wallet, Continue, partialAmount;
    Button five, ten, fifteen, twenty, twentyFive, thirty, custom, btnApply, savedAmount;
    LottieAnimationView fireworkAnim;
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    CardView close;
    RadioButton percentage, amountDiscount;
    LinearLayout coupon, discount;
    private Button selectedOrderType = null;
    private Button selectedPaymentMethod = null;
    private double totalPrice = 0.0;
    private Map<Integer, String[]> selectedProducts = new HashMap<>();

    // ✅ Database Helper ka Instance
    DatabaseHelper databaseHelper;

    // ✅ Currency Formatter with commas
    private final DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
    private int lastSelectedCouponPosition = 0;
    private double originalTotal = 0.0;
    private boolean isDiscountApplied = false;

    // Global scope (above onCreate or inside class)
    String discountStr = "", discountType = "", couponCode = "", description = "";
    private boolean isManualCouponApplied = false;

    //step 3 (jis activity se print page pe ja rhe h)
    private SunmiPrintHelper sunmiPrintHelper;
    private SunmiPrintHelper sunmiPrinterService;
    ArrayList<Parcelable> pendingList;
    boolean tableStatus;
    private boolean isCheckBoxKotPrint = false;
    private String finalOrderId;
    private boolean pendingHistoryStatus;
    private String pendingStatus;
    private SharedPreManager sharedPer;

    private View mainView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        mainView = findViewById(R.id.main); // XML me id="main" hona chahiye

        ViewCompat.setOnApplyWindowInsetsListener(mainView, new OnApplyWindowInsetsListener() {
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

        Continue = findViewById(R.id.btnContinue);
        subTotal = findViewById(R.id.tvSubTotal);
        checkoutTotal = findViewById(R.id.tvCheckTotal);
        tvdiscountAmt = findViewById(R.id.tvDiscount);
        discountAmt = findViewById(R.id.edtdiscountAmount);
        percentage = findViewById(R.id.rbtnPercentage);
        amountDiscount = findViewById(R.id.rbtnAmount);
        partialAmount = findViewById(R.id.btnPartialAmount);

        btnTakeAway = findViewById(R.id.btnTakeAway);
        btnDineIn = findViewById(R.id.btnDineIn);
        close= findViewById(R.id.cardClose);
        five = findViewById(R.id.btn5);
        ten = findViewById(R.id.btn10);
        fifteen = findViewById(R.id.btn15);
        twenty = findViewById(R.id.btn20);
        twentyFive = findViewById(R.id.btn25);
        thirty = findViewById(R.id.btn30);
        custom = findViewById(R.id.btnCustom);
        allCoupons= findViewById(R.id.tvAllCoupons);
        bestCoupon= findViewById(R.id.tvBestCoupons);
        btnApply = findViewById(R.id.btnApplyCoupon);
        savedAmount= findViewById(R.id.btnSavedAmount);
        fireworkAnim= findViewById(R.id.fireworkAnim);
        paymentGrid = findViewById(R.id.paymentGrid);
        coupon= findViewById(R.id.llCoupon);
        discount= findViewById(R.id.llDiscount);

        coupon = findViewById(R.id.llCoupon);
        discount = findViewById(R.id.llDiscount);

        sharedPer = new SharedPreManager(this);
        // Get the saved preference
        SharedPreferences sharedPreferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        boolean isCouponChecked = sharedPreferences.getBoolean("isCouponChecked", false);
        boolean isDiscountChecked = sharedPreferences.getBoolean("isDiscountChecked", false);
      // pendingList = getIntent().getParcelableArrayListExtra("PENDING_LIST");

       tableStatus = getIntent().getBooleanExtra("tableStatus",false);
       finalOrderId = getIntent().getStringExtra("finalOrderId");
       pendingStatus = getIntent().getStringExtra("pending");
       pendingHistoryStatus = getIntent().getBooleanExtra("pendingHistoryStatus", false);
       // pendingList = getIntent().getParcelableArrayListExtra("PENDING_LIST");


        // Show or hide based on checkbox
        if (isCouponChecked) {
            coupon.setVisibility(View.VISIBLE);
        } else {
            coupon.setVisibility(View.GONE);
        }

        if (isDiscountChecked) {
            discount.setVisibility(View.VISIBLE);
        } else {
            discount.setVisibility(View.GONE);
        }


        databaseHelper = new DatabaseHelper(this);

        handlePendingOrderData();

        // Get adminId
        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        int adminId = prefs.getInt("admin_id", -1);
        Log.d("PAYMENT", "CheckoutActivity started | adminId=" + adminId);

        fetchPaymentOptions(adminId);



        //fix
        allCoupons.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CheckoutActivity.this, CouponActivity.class);
                intent.putExtra("selectedPosition", lastSelectedCouponPosition); // 👈 store and pass this
                startActivityForResult(intent, 101);

            }
        });


        btnApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isDiscountApplied) {
                    // Apply coupon
                    if (discountStr == null || discountStr.isEmpty() || discountType == null || discountType.isEmpty()) {
                        Toast.makeText(CheckoutActivity.this, "Please select a coupon first!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double currentTotal = Double.parseDouble(
                                checkoutTotal.getText().toString()
                                        .replace("₹", "")
                                        .replace(",", "")
                                        .trim()
                        );

                        double currentSubTotal = Double.parseDouble(
                                subTotal.getText().toString()
                                        .replace("₹", "")
                                        .replace(",", "")
                                        .trim()
                        );

                        // Store original total
                        if (originalTotal == 0) {
                            originalTotal = currentTotal;
                        }

                        double discount = Double.parseDouble(discountStr.replace(",", "").trim());
                        double finalAmount;

                        if ("percentage".equalsIgnoreCase(discountType)) {
                            finalAmount = originalTotal - (originalTotal * discount / 100.0);
                        } else {
                            finalAmount = originalTotal - discount;
                        }

                        if (finalAmount < 0) finalAmount = 0;

                        checkoutTotal.setText("₹" + String.format("%,.2f", finalAmount));

                        // Calculate and show saved amount
                        double saved = originalTotal - finalAmount;
                        savedAmount.setVisibility(View.VISIBLE);
                        savedAmount.setText("Saved ₹" + (int) saved);
                        savedAmount.setVisibility(View.VISIBLE);

                        // Play firework animation
                        fireworkAnim.setVisibility(View.VISIBLE);
                        fireworkAnim.playAnimation();

                        // Hide animation after it's done
                        fireworkAnim.addAnimatorListener(new AnimatorListenerAdapter() {
                            @Override
                            public void onAnimationEnd(Animator animation) {
                                fireworkAnim.setVisibility(View.GONE);
                            }
                        });



                        // Spannable styled "Coupon Applied"
                        String appliedTitle = "Coupon Applied: ";
                        String codeText = couponCode;
                        String discountLine = "percentage".equalsIgnoreCase(discountType)
                                ? "\nSave " + discountStr + "% with " + couponCode
                                : "\nSave ₹" + discountStr + " with " + couponCode;
                        String descriptionText = (description != null && !description.isEmpty()) ? "\n" + description : "";

                        SpannableStringBuilder ssb = new SpannableStringBuilder();
                        ssb.append(appliedTitle);
                        ssb.setSpan(new ForegroundColorSpan(Color.parseColor("#388E3C")), 0, ssb.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                        ssb.append(codeText).append(discountLine).append(descriptionText);

                        bestCoupon.setText(ssb);
                        isDiscountApplied = true;
                        btnApply.setText("Remove");

                    } catch (NumberFormatException e) {
                        Toast.makeText(CheckoutActivity.this, "Invalid discount format", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    // Remove coupon
                    checkoutTotal.setText("₹" + String.format("%,.2f", originalTotal));
                    isDiscountApplied = false;
                    btnApply.setText("Apply");
                    originalTotal = 0;

                    // Hide saved amount
                    savedAmount.setVisibility(View.GONE);

                    // Show Best Coupon in black
                    String title = "Best Coupon: ";
                    String code = couponCode != null ? couponCode : "";
                    String discountLine = "percentage".equalsIgnoreCase(discountType)
                            ? "\nSave " + discountStr + "% with " + couponCode
                            : "\nSave ₹" + discountStr + " with " + couponCode;
                    String descriptionText = (description != null && !description.isEmpty()) ? "\n" + description : "";

                    SpannableStringBuilder ssb = new SpannableStringBuilder();
                    ssb.append(title);
                    ssb.setSpan(new ForegroundColorSpan(Color.BLACK), 0, ssb.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    ssb.append(code).append(discountLine).append(descriptionText);

                    bestCoupon.setText(ssb);
                }
            }
        });


        close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onBackPressed();
                }
            });


        // ✅ Receiving data from CartActivity
        if (getIntent().getSerializableExtra("selectedProducts") != null) {
            selectedProducts = (Map<Integer, String[]>) getIntent().getSerializableExtra("selectedProducts");
        }

        // ✅ Safely parse received total price
        String receivedTotalPrice = getIntent().getStringExtra("totalPrice");
        if (receivedTotalPrice != null) {
            totalPrice = parseCurrency(receivedTotalPrice);
            subTotal.setText("₹" + currencyFormat.format(totalPrice)); // Display with ₹ and commas
            checkoutTotal.setText("₹" + currencyFormat.format(totalPrice)); // Display with ₹ and commas
        }
        SharedPreferences sharedPreferencess = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        isCheckBoxKotPrint = sharedPreferencess.getBoolean("isCheckBoxKotPrint", false);

        if (isCheckBoxKotPrint){
            Continue.setText("Continue + KOT");
            Continue.setOnClickListener(v1 -> showCustomerDetailsDialog());
        }else {
            Continue.setOnClickListener(v1 -> showCustomerDetailsDialog());

        }
        percentage.setOnClickListener(v2 -> {
            findViewById(R.id.layoutPercentageOptions).setVisibility(View.VISIBLE);
            discountAmt.setVisibility(View.GONE);
        });

        amountDiscount.setOnClickListener(v3 -> {
            discountAmt.setVisibility(View.VISIBLE);
            findViewById(R.id.layoutPercentageOptions).setVisibility(View.GONE);
        });

        btnTakeAway.setOnClickListener(v4 -> selectOrderType(btnTakeAway));
        btnDineIn.setOnClickListener(v5 -> selectOrderType(btnDineIn));

        // selectOrderType(btnTakeAway); // ✅ By default "Take Away" selected
        SharedPreferences prefs1 = getSharedPreferences("MY_PREFS", MODE_PRIVATE);
        boolean isDarkMode = prefs1.getBoolean("MODE_DARK", false);


        boolean isTableBooking = getIntent().getBooleanExtra("FROM_TABLE", false);

        if (isTableBooking) {

            // ✅ Table se aaye ho → Force DineIn
            selectOrderType(btnDineIn);
            partialAmount.setText("Add Item");

            partialAmount.setOnClickListener(view -> {
                onBackPressed();
                sharedPer.setBoolean("tableBooking", false);
            });

        } else {

            if (isDarkMode) {

                // ✅ Dark mode → DineIn
                selectOrderType(btnDineIn);
                partialAmount.setText("Add Item");

                partialAmount.setOnClickListener(view -> {
                    onBackPressed();
                });

            } else {

                // ✅ Default → TakeAway selected
                selectOrderType(btnTakeAway);

                partialAmount.setOnClickListener(view -> {
                    showPartialPaymentDialog();
                });
            }
        }

//        if (isDarkMode) {
//            selectOrderType(btnDineIn);
//            partialAmount.setText("Add Item");
//          //  binding.btnViewTable.setVisibility(View.VISIBLE);
//            partialAmount.setOnClickListener(view -> {
//                onBackPressed();
//                sharedPer.setBoolean("tableBooking", false);
//            });
//
//        } else {
//
//            selectOrderType(btnTakeAway);
//            partialAmount.setOnClickListener(view -> {
//                showPartialPaymentDialog();
//            });
//        }
//
//        selectOrderType(btnTakeAway); // ✅ By default "Take Away" selected


        // ✅ Continue Button Click with Conditions
        Continue.setOnClickListener(v15 -> {
            phoneNo = findViewById(R.id.etPhone);
            if (selectedOrderType == null) {
                Toast.makeText(this, "Please select Dine-In or Takeaway", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedPaymentMethod == null) {
                Toast.makeText(this, "Please select a Payment Method", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ If both conditions pass, open the dialog
            showCustomerDetailsDialog();
        });

        partialAmount.setOnClickListener(v16 -> showPartialPaymentDialog());

        five.setOnClickListener(v -> {
            clearAllDiscountButtons();
            highlight(five);
            applyPercentageDiscount(5);
        });

        ten.setOnClickListener(v -> {
            clearAllDiscountButtons();
            highlight(ten);
            applyPercentageDiscount(10);
        });

        fifteen.setOnClickListener(v -> {
            clearAllDiscountButtons();
            highlight(fifteen);
            applyPercentageDiscount(15);
        });

        twenty.setOnClickListener(v -> {
            clearAllDiscountButtons();
            highlight(twenty);
            applyPercentageDiscount(20);
        });

        twentyFive.setOnClickListener(v -> {
            clearAllDiscountButtons();
            highlight(twentyFive);
            applyPercentageDiscount(25);
        });

        thirty.setOnClickListener(v -> {
            clearAllDiscountButtons();
            highlight(thirty);
            applyPercentageDiscount(30);
        });


        custom.setOnClickListener(v17 -> {
            String customDiscount = discountAmt.getText().toString();
            if (!customDiscount.isEmpty()) {
                applyPercentageDiscount(Double.parseDouble(customDiscount));
            }
        });

        discountAmt.setOnEditorActionListener((v18, actionId, event) -> {
            String enteredAmount = discountAmt.getText().toString();
            if (!enteredAmount.isEmpty()) {
                applyAmountDiscount(Double.parseDouble(enteredAmount));
            }
            return true;
        });

        // ✅ Listen to changes in discountAmt EditText
        discountAmt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                applyAmountDiscount();
            }
        });

        partialAmount.setOnClickListener(v19 -> showPartialPaymentDialog());
        custom.setOnClickListener(v20 -> showCustomDiscountDialog());

        loadBestCoupon();

        //step 4
        sunmiPrintHelper = SunmiPrintHelper.getInstance();
        sunmiPrinterService = SunmiPrintHelper.getInstance();
        sunmiPrintHelper.initSunmiPrinterService(this);
        sunmiPrintHelper.initPrinter();


    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
            isManualCouponApplied = true;

            discountStr = data.getStringExtra("discount");
            discountType = data.getStringExtra("type");
            couponCode = data.getStringExtra("couponCode");
            description = data.getStringExtra("description");
            int selectedPos = data.getIntExtra("selectedPosition", 0);
            lastSelectedCouponPosition = selectedPos;

            try {
                double discount = Double.parseDouble(discountStr.replace(",", "").trim());

                if (!isDiscountApplied) {
                    originalTotal = Double.parseDouble(
                            checkoutTotal.getText().toString()
                                    .replace("₹", "")
                                    .replace(",", "")
                                    .trim()
                    );
                }

                double total = originalTotal;
                double finalAmount;

                if ("percentage".equalsIgnoreCase(discountType)) {
                    finalAmount = total - (total * discount / 100.0);
                } else {
                    finalAmount = total - discount;
                }

                if (finalAmount < 0) finalAmount = 0;

                checkoutTotal.setText("₹" + String.format("%,.2f", finalAmount));
                isDiscountApplied = true;

                // Green text only for "Coupon Applied:"
                String appliedText = "Coupon Applied:";
                String spaceAndCode = " " + couponCode;

                SpannableStringBuilder ssb = new SpannableStringBuilder();
                ssb.append(appliedText);
                ssb.setSpan(
                        new ForegroundColorSpan(Color.parseColor("#388E3C")),
                        0,
                        appliedText.length(),
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                );

                ssb.append(spaceAndCode);

                // Add discount info
                String discountLine = "percentage".equalsIgnoreCase(discountType)
                        ? "\nSave " + discountStr + "% with " + couponCode
                        : "\nSave ₹" + discountStr + " with " + couponCode;
                ssb.append(discountLine);

                if (description != null && !description.isEmpty()) {
                    ssb.append("\n").append(description);
                }

                bestCoupon.setText(ssb);
                btnApply.setVisibility(View.VISIBLE);
                btnApply.setText("Remove");

                // ✅ Show saved amount (difference between subTotal and finalAmount)
                savedAmount.setVisibility(View.VISIBLE);

                double subTotalVal = Double.parseDouble(
                        subTotal.getText().toString()
                                .replace("₹", "")
                                .replace(",", "")
                                .trim()
                );

                double saved = subTotalVal - finalAmount;
                if (saved < 0) saved = 0;

                savedAmount.setText("Saved ₹" + (int) saved);
                savedAmount.setVisibility(View.VISIBLE);

// Play firework animation
                fireworkAnim.setVisibility(View.VISIBLE);
                fireworkAnim.playAnimation();

// Hide animation after it's done
                fireworkAnim.addAnimatorListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        fireworkAnim.setVisibility(View.GONE);
                    }
                });


            } catch (NumberFormatException e) {
                e.printStackTrace();
                Toast.makeText(this, "Invalid discount format", Toast.LENGTH_SHORT).show();
            }
        }
    }



    private void loadBestCoupon() {
        // ⛔ Don't load if user has manually applied coupon
        if (isManualCouponApplied) return;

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
                        List<CouponResponse.Datum> allCoupons = response.body().getData();

                        for (CouponResponse.Datum coupon : allCoupons) {
                            if (isCouponValid(coupon.getOfferExpiry())) {
                                String discountLine;

                                if ("percentage".equalsIgnoreCase(coupon.getCouponType())) {
                                    discountLine = "Save " + coupon.getDiscountPercentage() + "% with " + coupon.getCouponCode();
                                } else {
                                    discountLine = "Save ₹" + coupon.getFixedDiscount() + " with " + coupon.getCouponCode();
                                }

                                String fullText = "Best Coupon: " + coupon.getCouponCode() + "\n" + discountLine;
                                if (coupon.getDescription() != null && !coupon.getDescription().isEmpty()) {
                                    fullText += "\n" + coupon.getDescription();
                                }

                                // Set global vars
                                couponCode = coupon.getCouponCode();
                                description = coupon.getDescription();

                                if ("percentage".equalsIgnoreCase(coupon.getCouponType())) {
                                    discountType = "percentage";
                                    discountStr = coupon.getDiscountPercentage();
                                } else {
                                    discountType = "flat";
                                    discountStr = coupon.getFixedDiscount();
                                }

                                bestCoupon.setText(fullText);
                                btnApply.setVisibility(View.VISIBLE);
                                return;
                            }
                        }

                        btnApply.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onFailure(Call<CouponResponse> call, Throwable t) {
                    Toast.makeText(CheckoutActivity.this, "Failed to load coupon", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }


    private boolean isCouponValid(String expiryDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date expiry = sdf.parse(expiryDate);
            return expiry != null && new Date().before(expiry);
        } catch (Exception e) {
            return false;
        }
    }



    private void handlePendingOrderData() {
        SharedPreferences sharedPreferences = getSharedPreferences("OrderPrefs", MODE_PRIVATE);
        boolean isFromPending = sharedPreferences.getBoolean("FROM_PENDING", false);

        if (isFromPending) {
            String totalAmount = sharedPreferences.getString("TOTAL_AMOUNT", "");

            if (totalAmount != null && !totalAmount.isEmpty()) {
                totalPrice = parseCurrency(totalAmount);
                subTotal.setText("₹" + currencyFormat.format(totalPrice));
                checkoutTotal.setText("₹" + currencyFormat.format(totalPrice));
            }

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("FROM_PENDING", false);
            editor.apply();
        }
    }


    private void showCustomDiscountDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialogue_custom_percentage, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        EditText edtCustomDiscount = dialogView.findViewById(R.id.edtCustomDiscount);
        Button btnApplyCustomDiscount = dialogView.findViewById(R.id.btnApplyCustomDiscount);

//        btnApplyCustomDiscount.setOnClickListener(v -> {
//            String discountText = edtCustomDiscount.getText().toString().trim();
//
//            if (!discountText.isEmpty()) {
//                try {
//                    double customPercentage = Double.parseDouble(discountText);
//
//                    if (customPercentage < 0 || customPercentage > 100) {
//                        edtCustomDiscount.setError("Enter a valid percentage (0-100)");
//                        return;
//                    }
//
//                    applyPercentageDiscount(customPercentage); // ✅ Custom discount apply karega
//                    dialog.dismiss();
//                } catch (NumberFormatException e) {
//                    edtCustomDiscount.setError("Invalid percentage");
//                }
//            } else {
//                edtCustomDiscount.setError("Enter a discount percentage");
//            }
//        });

        btnApplyCustomDiscount.setOnClickListener(v -> {
            String discountText = edtCustomDiscount.getText().toString().trim();

            if (!discountText.isEmpty()) {
                try {
                    double customPercentage = Double.parseDouble(discountText);

                    if (customPercentage < 1 || customPercentage > 90) {
                        edtCustomDiscount.setError("Enter a valid percentage (1-90)");
                        return;
                    }

                    // 🔥 EXACT FIX (SAME UI LIKE 5%,10%, etc.)
                    clearAllDiscountButtons();   // sab hatao
                    highlight(custom);          // custom button yellow
                    applyPercentageDiscount(customPercentage);  // discount apply

                    dialog.dismiss();
                } catch (NumberFormatException e) {
                    edtCustomDiscount.setError("Invalid percentage");
                }
            } else {
                edtCustomDiscount.setError("Enter a discount percentage");
            }
        });

    }


    private void applyAmountDiscount() {
        String enteredAmount = discountAmt.getText().toString().trim();

        if (!enteredAmount.isEmpty()) {
            try {
                double discountValue = Double.parseDouble(enteredAmount);

                if (discountValue < 0) {
                    discountAmt.setError("Discount cannot be negative");
                    return;
                }

                // ⭐ NEW LOGIC: Discount > Total ? Error!
                if (discountValue > totalPrice) {
                    discountAmt.setError("Invalid discount! Cannot exceed total amount.");
                    tvdiscountAmt.setText("₹0");
                    checkoutTotal.setText("₹" + currencyFormat.format(totalPrice)); // original total show
                    return;
                }

                double newTotal = totalPrice - discountValue;

                checkoutTotal.setText("₹" + currencyFormat.format(newTotal));
                tvdiscountAmt.setText("₹" + currencyFormat.format(discountValue));

            } catch (NumberFormatException e) {
                discountAmt.setError("Invalid amount");
            }
        } else {
            tvdiscountAmt.setText("₹0");
            checkoutTotal.setText("₹" + currencyFormat.format(totalPrice));
        }
    }


    // ✅ Function to remove ₹ symbol and parse the numeric value safely
    private double parseCurrency(String price) {
        try {
            return Double.parseDouble(price.replaceAll("[^\\d.]", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }


    private void setDiscountButtonListener(Button button, double percentage) {
        button.setOnClickListener(v -> applyPercentageDiscount(percentage));
    }

    private void applyPercentageDiscount(double percentage) {
        double discount = (totalPrice * percentage) / 100;
        double newTotal = totalPrice - discount;
        checkoutTotal.setText("₹" + currencyFormat.format(newTotal)); // Display with ₹ and commas
        tvdiscountAmt.setText("₹" + currencyFormat.format(discount)); // Display with ₹ and commas
    }

    private void applyAmountDiscount(double amount) {
        double newTotal = totalPrice - amount;
        if (newTotal < 0) newTotal = 0;
        checkoutTotal.setText("₹" + currencyFormat.format(newTotal)); // Display with ₹ and commas
        tvdiscountAmt.setText("₹" + currencyFormat.format(amount)); // Display with ₹ and commas
    }

    public void showCustomerDetailsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_customer_details, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();

        // **Initialize Views**
        ImageView btnClose = dialogView.findViewById(R.id.btnClose);
        name = dialogView.findViewById(R.id.etName);
        EditText phone = dialogView.findViewById(R.id.etPhone);
        EditText searchBox = dialogView.findViewById(R.id.etSearchPhone);
        addressBox = dialogView.findViewById(R.id.etAddress);
        birthDate = dialogView.findViewById(R.id.etBirthDate);
        anniversaryDate = dialogView.findViewById(R.id.etAnniversary);
        note = dialogView.findViewById(R.id.etNote);
        email = dialogView.findViewById(R.id.etEmail);
        Button completeCheckout = dialogView.findViewById(R.id.btnCompleteCheckout);
        Button skip = dialogView.findViewById(R.id.btnSkip);
        ListView listView = dialogView.findViewById(R.id.listView);

        birthDate.setOnClickListener(v -> openDatePicker(birthDate));
        anniversaryDate.setOnClickListener(v -> openDatePicker(anniversaryDate));


        // **Database Helper**
        DatabaseHelper dbHelper = new DatabaseHelper(dialogView.getContext());

        // **List for Storing Filtered Data**
        List<String[]> customers = new ArrayList<>();
        List<String> customerPhones = new ArrayList<>();

        // **ListView Adapter**
        ArrayAdapter<String> adapter = new ArrayAdapter<>(dialogView.getContext(), android.R.layout.simple_list_item_1, customerPhones);
        listView.setAdapter(adapter);
        listView.setVisibility(View.GONE); // Initially hide ListView

        // **Search Functionality**
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();

                if (!query.isEmpty()) {
                    customers.clear();
                    customerPhones.clear();
                    customers.addAll(dbHelper.getFilteredCustomers(query));

                    for (String[] customer : customers) {
                        customerPhones.add(customer[1]); // Adding phone numbers
                    }

                    adapter.notifyDataSetChanged();

                    // **Show ListView only when data is available**
                    if (!customerPhones.isEmpty()) {
                        listView.setVisibility(View.VISIBLE);
                    } else {
                        listView.setVisibility(View.GONE);
                    }
                } else {
                    listView.setVisibility(View.GONE);
                }
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });

        searchBox.setOnTouchListener((v, event) -> {
            final int DRAWABLE_RIGHT = 2;

            if (event.getAction() == MotionEvent.ACTION_UP) {

                if (event.getRawX() >= (searchBox.getRight()
                        - searchBox.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {

                    v.performClick(); // 👈 ADD THIS LINE (fixes warning)

                    String enteredPhone = searchBox.getText().toString().trim();

                    if (enteredPhone.isEmpty()) {
                        Toast.makeText(dialogView.getContext(), "Please enter phone number", Toast.LENGTH_SHORT).show();
                        return true;
                    }

                    customers.clear();
                    customers.addAll(dbHelper.getFilteredCustomers(enteredPhone));

                    if (!customers.isEmpty()) {

                        String[] customer = customers.get(0);

                        name.setText(customer[0]);
                        phone.setText(customer[1]);
                        addressBox.setText(customer[2]);     // address
                        email.setText(customer[3]);          // email
                        birthDate.setText(customer[4]);      // birthdate
                        anniversaryDate.setText(customer[5]); // anniversary
                        note.setText(customer[6]);
                        Log.e("CHECKOUT",
                                "\nName = " + name.getText().toString() +
                                        "\nPhone = " + phone.getText().toString() +
                                        "\nAddress = " + addressBox.getText().toString() +
                                        "\nEmail = " + email.getText().toString() +
                                        "\nBirthDate = " + birthDate.getText().toString() +
                                        "\nAnniversary = " + anniversaryDate.getText().toString() +
                                        "\nNote = " + note.getText().toString()
                        );


                        Toast.makeText(dialogView.getContext(), "Customer found!", Toast.LENGTH_SHORT).show();

                        listView.setVisibility(View.GONE);

                    } else {
                        Toast.makeText(dialogView.getContext(), "No customer found!", Toast.LENGTH_SHORT).show();
                    }

                    return true;
                }
            }

            return false;
        });



        listView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedPhone = adapter.getItem(position);

            for (String[] customer : customers) {
                if (customer[1].equals(selectedPhone)) {

                   //  name.setText(customer[0]);           // name
                    phone.setText(customer[1]);          // phone
//                    addressBox.setText(customer[2]);     // address
//                    email.setText(customer[6]);          // email
//                    birthDate.setText(customer[4]);      // birthdate
//                    anniversaryDate.setText(customer[5]); // anniversary
//                    note.setText(customer[3]);           // note

                    break;
                }
            }

            // ⭐⭐ YEH LINE ADD KAR — Isse searchBox me selected phone set hoga
            searchBox.setText(selectedPhone);
            searchBox.setSelection(selectedPhone.length());

            listView.setVisibility(View.GONE);
        });


        // **Close Dialog on Close Button Click**
        btnClose.setOnClickListener(v -> dialog.dismiss());

        // **Handle "Complete Checkout" Click**
        completeCheckout.setOnClickListener(v -> {
            String customerName = name.getText().toString().trim();
            String customerPhone = phone.getText().toString().trim();
            String customerAddress = addressBox.getText().toString().trim();
            String customerNote= note.getText().toString().trim();
            String customerBirthDate= birthDate.getText().toString().trim();
            String customerAnniversary= anniversaryDate.getText().toString().trim();
            String customerEmail= email.getText().toString().trim();

            // 🔥 FULL DEBUG LOG – CHECK ALL VALUES
            Log.d("CHECKOUT_DATA",
                    "\nName = " + customerName +
                            "\nPhone = " + customerPhone +
                            "\nEmail = " + customerEmail +
                            "\nAddress = " + customerAddress +
                            "\nBirthDate = " + customerBirthDate +
                            "\nAnniversary = " + customerAnniversary +
                            "\nNote = " + customerNote
            );

            if (customerName.isEmpty()) {
                Toast.makeText(dialogView.getContext(), "Please enter customer name", Toast.LENGTH_SHORT).show();
            } else if (customerPhone.isEmpty()) {
                Toast.makeText(dialogView.getContext(), "Please enter customer phone number", Toast.LENGTH_SHORT).show();
            } else {

                dbHelper.insertCustomer(
                        customerName,
                        customerPhone,
                        customerAddress,
                        customerEmail,
                        customerBirthDate,
                        customerAnniversary,
                        customerNote
                );




                Toast.makeText(dialogView.getContext(), "Customer Saved Successfully", Toast.LENGTH_SHORT).show();

                // ✅ Check saloon setting
                SharedPreferences sharedPreferences = dialogView.getContext().getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                boolean isSaloonChecked = sharedPreferences.getBoolean("isCheckBoxSaloonPrint", false);

                Intent intent;
                if (isSaloonChecked) {
                    intent = new Intent(dialogView.getContext(), SaloonServiceActivity.class);
                } else {
                    intent = new Intent(dialogView.getContext(), ReciptActivity.class);
                }

                intent.putExtra("customerName", customerName);
                intent.putExtra("customerAddress", customerAddress);
                intent.putExtra("customerPhone", customerPhone);
                intent.putExtra("customerNote", customerNote);
                intent.putExtra("customerBirthDate", customerBirthDate);
                intent.putExtra("customerAnniversary", customerAnniversary);
                intent.putExtra("customerEmail", customerEmail);
                intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
                intent.putExtra("paymentMethod", selectedPaymentMethod.getText().toString());
                intent.putExtra("checkoutTotal", checkoutTotal.getText().toString());
                dialogView.getContext().startActivity(intent);
                dialog.dismiss();
            }
        });

        // **Handle "Skip" Click**
        skip.setOnClickListener(v -> {

            SharedPreferences sharedPreferences = dialogView.getContext().getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
            boolean isSaloonChecked = sharedPreferences.getBoolean("isCheckBoxSaloonPrint", false);

            Intent intent;
            if (isSaloonChecked) {
                intent = new Intent(dialogView.getContext(), SaloonServiceActivity.class);
            } else {

                intent = new Intent(dialogView.getContext(), ReciptActivity.class);
            }


            intent.putExtra("customerName", "");           // ✅ Empty string
            intent.putExtra("customerAddress", "");         // ✅ Empty string
            intent.putExtra("customerName", name.getText().toString().trim());
            intent.putExtra("customerPhone", phone.getText().toString().trim());
           // intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);

            if (tableStatus){
                HashMap<Integer, String[]> selectedProducts =
                        (HashMap<Integer, String[]>) getIntent().getSerializableExtra("PENDING_LIST");
                intent.putExtra("selectedProducts",  (HashMap<Integer, String[]>)  selectedProducts);

                // intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) pendingList);
            }else {
                intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
            }
            intent.putExtra("paymentMethod", selectedPaymentMethod.getText().toString());
            intent.putExtra("checkoutTotal", checkoutTotal.getText().toString());
            intent.putExtra("finalOrderId", finalOrderId);
            intent.putExtra("pending", pendingStatus);
            intent.putExtra("pendingHistoryStatus", pendingHistoryStatus);
            dialogView.getContext().startActivity(intent);
            dialog.dismiss();
        });
    }

    private void selectOrderType(Button selectedButton) {
        if (selectedOrderType != null) {
            resetButtonUI(selectedOrderType);
        }
        selectedOrderType = selectedButton;
        applySelectedUI(selectedOrderType);
    }

    private void selectPaymentMethod(Button selectedButton) {
        if (selectedPaymentMethod != null) {
            resetButtonUI(selectedPaymentMethod);
        }
        selectedPaymentMethod = selectedButton;
        applySelectedUI(selectedPaymentMethod);
    }

    private void applySelectedUI(Button button) {
        int[] colorIds = {
                R.color.payment_color_3,
                R.color.payment_color_2,
                R.color.red
        };

        Object tagObj = button.getTag();
        int index = 0; // default fallback color index

        if (tagObj instanceof Integer) {
            index = (Integer) tagObj;
        }

        int colorResId = colorIds[index];

        button.setBackgroundTintList(ContextCompat.getColorStateList(this, colorResId));
        button.setTextColor(Color.WHITE);
    }


    private void resetButtonUI(Button button) {
        button.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));
        button.setTextColor(Color.BLACK);
    }

    public void showPartialPaymentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.partial_payment_dialog, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        // Find Views
        Button btnSubmit = dialogView.findViewById(R.id.btnpartialSubmit);
        TextView totalAmount = dialogView.findViewById(R.id.btnTotalAmount);
        EditText etAmount = dialogView.findViewById(R.id.edtAmount);

        // Set current checkout total in dialog
        totalAmount.setText(checkoutTotal.getText().toString());

        // Handle Submit Click
        btnSubmit.setOnClickListener(v -> {
            String enteredAmountStr = etAmount.getText().toString().trim();

            if (!enteredAmountStr.isEmpty()) {
                try {
                    // Parse entered amount (remove ₹ if present)
                    double enteredAmount = parseCurrency(enteredAmountStr);

                    // Get current total (remove ₹ symbol and parse)
                    double currentTotal = parseCurrency(checkoutTotal.getText().toString());

                    // Calculate new total
                    double newTotal = currentTotal - enteredAmount;
                    if (newTotal < 0) newTotal = 0; // Ensure not negative

                    // Update checkoutTotal with new value
                    checkoutTotal.setText("₹" + currencyFormat.format(newTotal));

                    Toast.makeText(this, "₹" + currencyFormat.format(enteredAmount) + " deducted", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();

                } catch (NumberFormatException e) {
                    etAmount.setError("Invalid amount");
                }
            } else {
                etAmount.setError("Please enter amount");
            }
        });
    }

    public boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();

            boolean isConnected = activeNetworkInfo != null && activeNetworkInfo.isConnected();
            Log.d("NETWORK_CHECK", "🔌 Network connected: " + isConnected);
            return isConnected;
        }

        Log.d("NETWORK_CHECK", "⚠️ ConnectivityManager is null");
        return false;
    }


    private void fetchPaymentOptions(int adminId) {
        long startTime = System.currentTimeMillis();

        // 1️⃣ First, check offline
        SharedPreferences sp = getSharedPreferences("OfflineData", MODE_PRIVATE);
        String offlineJson = sp.getString("payment_options", null);
        if (offlineJson != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<List<PaymentGetResponse.Datum>>() {}.getType();
            List<PaymentGetResponse.Datum> offlineList = gson.fromJson(offlineJson, type);
            if (offlineList != null && !offlineList.isEmpty()) {
                Log.d("PAYMENT", "⚡ Using offline payment list, size=" + offlineList.size());
                populatePaymentGrid(offlineList);
            }
        }

        // 2️⃣ Then, try online fetch (even if offline shown, it will update if available)
        if (isNetworkAvailable(this)) {
            ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);
            Call<PaymentGetResponse> call = apiInterface.getPaymentData(0, "", adminId);

            call.enqueue(new Callback<PaymentGetResponse>() {
                @Override
                public void onResponse(Call<PaymentGetResponse> call, Response<PaymentGetResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<PaymentGetResponse.Datum> onlineList = response.body().getData();
                        if (onlineList != null && !onlineList.isEmpty()) {
                            Log.d("PAYMENT", "🌐 Online payment list received, size=" + onlineList.size());
                            // Save offline for future
                            String json = new Gson().toJson(onlineList);
                            getSharedPreferences("OfflineData", MODE_PRIVATE)
                                    .edit().putString("payment_options", json).apply();

                            // Refresh grid with online data
                            paymentGrid.removeAllViews(); // Clear old buttons
                            populatePaymentGrid(onlineList);
                        } else {
                            Log.w("PAYMENT", "⚠️ Online payment list empty, offline already shown if available");
                        }
                    } else {
                        Log.w("PAYMENT", "⚠️ API Response unsuccessful");
                    }
                    Log.d("PAYMENT", "⏱️ Payment fetch took " + (System.currentTimeMillis() - startTime) + " ms");
                }

                @Override
                public void onFailure(Call<PaymentGetResponse> call, Throwable t) {
                    Log.e("PAYMENT", "❌ API Failure: " + t.getMessage(), t);
                    Toast.makeText(CheckoutActivity.this, "Failed to load online payments", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Log.d("PAYMENT", "📴 No network, only offline payments used");
        }
    }

    // 💡 Function to populate Grid
    private void populatePaymentGrid(List<PaymentGetResponse.Datum> list) {
        paymentGrid.removeAllViews();

        for (int i = 0; i < list.size(); i++) {
            PaymentGetResponse.Datum payment = list.get(i);
            AppCompatButton button = new AppCompatButton(this);
            button.setText(payment.getName());
            button.setTextColor(ContextCompat.getColor(this, R.color.black));
            button.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.white)));

            int[] colorIds = {R.color.payment_color_3, R.color.payment_color_2, R.color.red};
            int colorIndex = i % colorIds.length;
            button.setTag(colorIndex);

            button.setOnClickListener(v -> {
                if (selectedPaymentMethod != null && selectedPaymentMethod != button) {
                    resetButtonUI(selectedPaymentMethod);
                }
                selectedPaymentMethod = button;
                applySelectedUI(selectedPaymentMethod);
            });

            paymentGrid.addView(button);
        }

        // ✅ Post to UI thread to avoid blink
        if (!list.isEmpty()) {
            paymentGrid.post(() -> {
                AppCompatButton firstButton = (AppCompatButton) paymentGrid.getChildAt(0);
                selectedPaymentMethod = firstButton;
                applySelectedUI(firstButton);
            });
        }
    }

    private void highlight(Button b) {
        b.setSelected(true);
        b.setTextColor(Color.BLACK);
    }

    private void unHighlight(Button b) {
        b.setSelected(false);
        b.setTextColor(Color.BLACK);
    }


    private void clearAllDiscountButtons() {
        unHighlight(five);
        unHighlight(ten);
        unHighlight(fifteen);
        unHighlight(twenty);
        unHighlight(twentyFive);
        unHighlight(thirty);
        unHighlight(custom);
    }


    private void openDatePicker(EditText targetEditText) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(
                CheckoutActivity.this,
                (view, selectedYear, selectedMonth, selectedDay) -> {

                    selectedMonth = selectedMonth + 1; // Month starts from 0
                    String finalDate = String.format(Locale.getDefault(),
                            "%02d-%02d-%04d", selectedDay, selectedMonth, selectedYear);

                    targetEditText.setText(finalDate);
                },
                year, month, day
        );

        datePicker.show();
    }
    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private BluetoothSocket createBluetoothSocket(BluetoothDevice device) {
        try {
            return device.createRfcommSocketToServiceRecord(SPP_UUID);
        } catch (Exception ignore) {}

        try {
            return (BluetoothSocket) device.getClass()
                    .getMethod("createRfcommSocket", int.class)
                    .invoke(device, 1);   // ⭐ channel 1 (stable)
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}

