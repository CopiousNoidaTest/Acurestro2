package com.acural.acurestro.UI;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.acural.acurestro.R;


public class NavSettingActivity extends AppCompatActivity {

    ImageView printerDropDown, whatsappDropdown, onlineOrder, dineIn, otherPrinter, imgBack;
    TextView printerDropDown1;
    LinearLayout printerExpandableLayout, whatsappExpandableLayout, onlineLayout, dineInLayout, otherLayout, cashCounterPrinter;
//    public static  CheckBox twoInch, threeInch;
    private boolean isLargeScreen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Detect screen size
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;
        double screenSizeInches = Math.sqrt(widthInches * widthInches + heightInches * heightInches);

        isLargeScreen = screenSizeInches >= 8.0;
        setContentView(isLargeScreen ? R.layout.activity_nav_setting_large : R.layout.activity_nav_setting);

        LinearLayout mainContent = findViewById(R.id.main);
        if (mainContent != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainContent, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        systemBars.left,
                        systemBars.top,
                        systemBars.right,
                        systemBars.bottom
                );
                return insets;
            });
        }

        printerDropDown = findViewById(R.id.printerDropDown);
        printerDropDown1 = findViewById(R.id.printerDropDown1);
        printerExpandableLayout = findViewById(R.id.printerExpandableLayout);
        whatsappDropdown = findViewById(R.id.whatsappDropdown);
        whatsappExpandableLayout = findViewById(R.id.whatsappExpandableLayout);
        onlineOrder = findViewById(R.id.onlineOrder);
        onlineLayout = findViewById(R.id.OnlineExpandableLayout);
        dineIn = findViewById(R.id.dineIn);
        dineInLayout = findViewById(R.id.DineInExpandableLayout);
        otherPrinter = findViewById(R.id.otherPrinter);
        otherLayout = findViewById(R.id.otherExpandableLayout);
        imgBack= findViewById(R.id.imgBackPayment);
//        twoInch= findViewById(R.id.checkBox2Inch);
//        threeInch= findViewById(R.id.checkBox3Inch);
        cashCounterPrinter= findViewById(R.id.llCashCounterPrinter);

        cashCounterPrinter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
              //  Intent intent= new Intent(NavSettingActivity.this, BluetoothPrinterActivity.class);
                Intent intent= new Intent(NavSettingActivity.this, CashCounterPrintrerActivity.class);
                startActivity(intent);
            }
        });


        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        otherPrinter.setOnClickListener(v -> {
            if (otherLayout.getVisibility() == View.VISIBLE) {
                otherLayout.setVisibility(View.GONE);
                otherPrinter.setRotation(0);
                otherPrinter.clearColorFilter(); // Remove color (or set default)
            } else {
                otherLayout.setVisibility(View.VISIBLE);
                otherPrinter.setRotation(180);
                otherPrinter.setColorFilter(ContextCompat.getColor(this, R.color.teal_700), PorterDuff.Mode.SRC_IN); // Set black color
            }
        });

        dineIn.setOnClickListener(v -> {
            if (dineInLayout.getVisibility() == View.VISIBLE) {
                dineInLayout.setVisibility(View.GONE);
                dineIn.setRotation(0);
                dineIn.clearColorFilter(); // Remove color (or set default)
            } else {
                dineInLayout.setVisibility(View.VISIBLE);
                dineIn.setRotation(180);
                dineIn.setColorFilter(ContextCompat.getColor(this, R.color.teal_700), PorterDuff.Mode.SRC_IN); // Set black color
            }
        });

        printerDropDown.setOnClickListener(v -> {
            if (printerExpandableLayout.getVisibility() == View.VISIBLE) {
                printerExpandableLayout.setVisibility(View.GONE);
                printerDropDown.setRotation(0);
                printerDropDown.clearColorFilter(); // Remove color (or set default)
            } else {
                printerExpandableLayout.setVisibility(View.VISIBLE);
                printerDropDown.setRotation(180);
                printerDropDown.setColorFilter(ContextCompat.getColor(this, R.color.teal_700), PorterDuff.Mode.SRC_IN); // Set black color
            }
        });

        printerDropDown1.setOnClickListener(v -> {
            if (printerExpandableLayout.getVisibility() == View.VISIBLE) {
                printerExpandableLayout.setVisibility(View.GONE);
               /* printerDropDown.setRotation(0);
                printerDropDown.clearColorFilter(); // Remove color (or set default)*/
            } else {
                printerExpandableLayout.setVisibility(View.VISIBLE);
              /*  printerDropDown.setRotation(180);
                printerDropDown.setColorFilter(ContextCompat.getColor(this, R.color.teal_700), PorterDuff.Mode.SRC_IN); // Set black color*/
            }
        });

        whatsappDropdown.setOnClickListener(v -> {
            if (whatsappExpandableLayout.getVisibility() == View.VISIBLE) {
                whatsappExpandableLayout.setVisibility(View.GONE);
                whatsappDropdown.setRotation(0);
                whatsappDropdown.clearColorFilter(); // Remove color (or set default)
            } else {
                whatsappExpandableLayout.setVisibility(View.VISIBLE);
                whatsappDropdown.setRotation(180);
                whatsappDropdown.setColorFilter(ContextCompat.getColor(this, R.color.teal_700), PorterDuff.Mode.SRC_IN);
            }
        });

        onlineOrder.setOnClickListener(v -> {
            if (onlineLayout.getVisibility() == View.VISIBLE) {
                onlineLayout.setVisibility(View.GONE);
                onlineOrder.setRotation(0);
                onlineOrder.clearColorFilter(); // Remove color (or set default)
            } else {
                onlineLayout.setVisibility(View.VISIBLE);
                onlineOrder.setRotation(180);
                onlineOrder.setColorFilter(ContextCompat.getColor(this, R.color.teal_700), PorterDuff.Mode.SRC_IN); // Set black color
            }
        });

//        SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
//        SharedPreferences.Editor editor = preferences.edit();
//
//        // Get saved value
//        String selectedSize = preferences.getString("printerSize", "2inch"); // default 2inch
//
//        // Set checkbox according to saved value
//        if (selectedSize.equals("2inch")) {
//            twoInch.setChecked(true);
//            threeInch.setChecked(false);
//        } else {
//            threeInch.setChecked(true);
//            twoInch.setChecked(false);
//        }
//
//
//        // Set listener
//        twoInch.setOnCheckedChangeListener((buttonView, isChecked) -> {
//            if (isChecked) {
//                threeInch.setChecked(false);
//                editor.putString("printerSize", "2inch");
//                editor.apply(); // Save selection
//            }
//        });
//
//        threeInch.setOnCheckedChangeListener((buttonView, isChecked) -> {
//            if (isChecked) {
//                twoInch.setChecked(false);
//                editor.putString("printerSize", "3inch");
//                editor.apply(); // Save selection
//            }
//        });


    }
}