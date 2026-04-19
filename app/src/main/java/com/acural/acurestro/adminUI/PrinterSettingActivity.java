package com.acural.acurestro.adminUI;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.acural.acurestro.R;

public class PrinterSettingActivity extends AppCompatActivity {

    ImageView back;
    CheckBox logoCheck, payCheck, couponCheck, discountCheck, checkboxQR, includingCheck, gstCheckBox,
            orderCheck, tokenCheck, checkBoxMobileNo, checkBoxSettlement, checkboxKOT, checkBoxKotPrint,
            saloonCheck, oneTouchCheck, payOptionCheck;
    Button donePrinter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_printer_setting);
        ConstraintLayout mainContent1 = findViewById(R.id.main);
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
        // Bind views
        back = findViewById(R.id.imgPrinterBack);
        payCheck = findViewById(R.id.checkboxPay);
        couponCheck = findViewById(R.id.checkboxCoupon);
        discountCheck = findViewById(R.id.checkboxDiscount);
        checkboxQR = findViewById(R.id.checkboxQR);
        includingCheck = findViewById(R.id.checkboxIncluding);
        gstCheckBox= findViewById(R.id.checkboxGST);
        orderCheck= findViewById(R.id.checkboxOrderNo);
        tokenCheck= findViewById(R.id.checkboxToken);
        donePrinter = findViewById(R.id.btnDone);
        checkBoxMobileNo= findViewById(R.id.checkboxMobile);
        checkBoxSettlement= findViewById(R.id.checkboxSettlement);
        checkboxKOT= findViewById(R.id.checkboxKOT);
        checkBoxKotPrint= findViewById(R.id.checkboxReciptPrint);
        logoCheck= findViewById(R.id.checkboxLogoPrint);
        saloonCheck= findViewById(R.id.checkboxSaloon);
        oneTouchCheck= findViewById(R.id.checkboxOneTouch);
        payOptionCheck= findViewById(R.id.checkboxPayOption);

        // Load previously saved checkbox states
        SharedPreferences sharedPreferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        boolean isPayChecked = sharedPreferences.getBoolean("isPayChecked", false);
        boolean isCouponChecked = sharedPreferences.getBoolean("isCouponChecked", false);
        boolean isDiscountChecked = sharedPreferences.getBoolean("isDiscountChecked", false);
        boolean isQRChecked = sharedPreferences.getBoolean("isqrsChecked", false);
        boolean isIncludingGSTChecked = sharedPreferences.getBoolean("isIncludingChecked", false);
        boolean isGSTChecked = sharedPreferences.getBoolean("isGSTChecked", false);
        boolean isOrderChecked = sharedPreferences.getBoolean("isOrderChecked", false);
        boolean isToeknChecked = sharedPreferences.getBoolean("isTokenChecked", false);
        boolean isMobileNoChecked = sharedPreferences.getBoolean("isMobileNoChecked", false);
        boolean isSettlementChecked = sharedPreferences.getBoolean("isSettlementChecked", false);
        boolean isCheckBoxKot = sharedPreferences.getBoolean("isCheckBoxKot", false);
        boolean isCheckBoxKotPrint = sharedPreferences.getBoolean("isCheckBoxKotPrint", false);
        boolean isCheckBoxLogoPrint = sharedPreferences.getBoolean("isCheckBoxLogoPrint", false);
        boolean isCheckBoxSaloonPrint = sharedPreferences.getBoolean("isCheckBoxSaloonPrint", false);
        boolean isCheckBoxOneTouch = sharedPreferences.getBoolean("isCheckBoxOneTouch", false);
        boolean isPayOptionCheck = sharedPreferences.getBoolean("isPayOptionCheck", false);

        payCheck.setChecked(isPayChecked);
        couponCheck.setChecked(isCouponChecked);
        discountCheck.setChecked(isDiscountChecked);
        checkboxQR.setChecked(isQRChecked);
        includingCheck.setChecked(isIncludingGSTChecked);
        gstCheckBox.setChecked(isGSTChecked);
        orderCheck.setChecked(isOrderChecked);
        tokenCheck.setChecked(isToeknChecked);
        checkBoxMobileNo.setChecked(isMobileNoChecked);
        checkBoxSettlement.setChecked(isSettlementChecked);
        checkboxKOT.setChecked(isCheckBoxKot);
        checkBoxKotPrint.setChecked(isCheckBoxKotPrint);
        logoCheck.setChecked(isCheckBoxLogoPrint);
        saloonCheck.setChecked(isCheckBoxSaloonPrint);
        oneTouchCheck.setChecked(isCheckBoxOneTouch);
        payOptionCheck.setChecked(isPayOptionCheck);


        // Back button listener
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        // When payCheck is checked, uncheck checkboxKOT
        oneTouchCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                payCheck.setChecked(false);
                checkboxKOT.setChecked(false);
                checkBoxKotPrint.setChecked(false);
                couponCheck.setChecked(false);
                discountCheck.setChecked(false);
            }
        });

        // When payCheck is checked, uncheck checkboxKOT
        payCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkboxKOT.setChecked(false);
                checkBoxKotPrint.setChecked(false);
                couponCheck.setChecked(false);
                discountCheck.setChecked(false);
                oneTouchCheck.setChecked(false);
            }
        });

        // When checkboxKOT is checked, uncheck payCheck
        checkboxKOT.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                payCheck.setChecked(false);
                checkBoxKotPrint.setChecked(false);
                couponCheck.setChecked(false);
                discountCheck.setChecked(false);
                checkboxKOT.setChecked(true);
            }else{
                checkBoxKotPrint.setChecked(false);
            }
        });

        // When checkboxKOT is checked, uncheck payCheck
        checkBoxKotPrint.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkboxKOT.setChecked(false);
                payCheck.setChecked(false);
                couponCheck.setChecked(false);
                discountCheck.setChecked(false);
                checkBoxKotPrint.setChecked(true);
            }else {
                checkboxKOT.setChecked(false);
            }
        });

        // When checkboxKOT is checked, uncheck payCheck
        couponCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkboxKOT.setChecked(false);
                payCheck.setChecked(false);
                discountCheck.setChecked(true);
                checkBoxKotPrint.setChecked(false);
            }
        });

        // When checkboxKOT is checked, uncheck payCheck
        discountCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkboxKOT.setChecked(false);
                payCheck.setChecked(false);
                checkBoxKotPrint.setChecked(false);
                couponCheck.setChecked(true);
            }
        });

        // Done button listener
        donePrinter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Save checkbox states
                boolean isPayChecked = payCheck.isChecked();
                boolean isCouponChecked = couponCheck.isChecked();
                boolean isDiscountChecked = discountCheck.isChecked();
                boolean isQRChecked = checkboxQR.isChecked();
                boolean isIncludingGSTChecked = includingCheck.isChecked();
                boolean isGSTChecked = gstCheckBox.isChecked();
                boolean isOrderChecked = orderCheck.isChecked();
                boolean isToeknChecked = tokenCheck.isChecked();
                boolean isMobileNoChecked = checkBoxMobileNo.isChecked();
                boolean isSettlementChecked = checkBoxSettlement.isChecked();
                boolean isCheckBoxKot = checkboxKOT.isChecked();
                boolean isCheckBoxKotPrint = checkBoxKotPrint.isChecked();
                boolean isCheckBoxLogoPrint = logoCheck.isChecked();
                boolean isCheckBoxSaloonPrint = saloonCheck.isChecked();
                boolean oneTouchCheckPos = oneTouchCheck.isChecked();
                boolean isPayOptionChecked = payOptionCheck.isChecked();

                SharedPreferences sharedPreferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean("isPayChecked", isPayChecked);
                editor.putBoolean("isCouponChecked", isCouponChecked);
                editor.putBoolean("isDiscountChecked", isDiscountChecked);
                editor.putBoolean("isqrsChecked", isQRChecked);
                editor.putBoolean("isIncludingChecked", isIncludingGSTChecked);
                editor.putBoolean("isGSTChecked", isGSTChecked);
                editor.putBoolean("isOrderChecked", isOrderChecked);
                editor.putBoolean("isTokenChecked", isToeknChecked);
                editor.putBoolean("isMobileNoChecked", isMobileNoChecked);
                editor.putBoolean("isSettlementChecked", isSettlementChecked);
                editor.putBoolean("isCheckBoxKot", isCheckBoxKot);
                editor.putBoolean("isCheckBoxKotPrint", isCheckBoxKotPrint);
                editor.putBoolean("isCheckBoxLogoPrint", isCheckBoxLogoPrint);
                editor.putBoolean("isCheckBoxSaloonPrint", isCheckBoxSaloonPrint);
                editor.putBoolean("isCheckBoxOneTouch", oneTouchCheckPos);
                editor.putBoolean("isPayOptionCheck", isPayOptionChecked);
                editor.apply();

                Toast.makeText(PrinterSettingActivity.this, "Saved!", Toast.LENGTH_SHORT).show();
                finish(); // Go back after saving
            }
        });
    }
}
