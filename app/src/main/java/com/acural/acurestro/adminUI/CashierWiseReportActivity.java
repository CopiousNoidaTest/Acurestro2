package com.acural.acurestro.adminUI;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminAdapter.CashierWiseRepoAdapter;
import com.acural.acurestro.utils.DatabaseHelper;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CashierWiseReportActivity extends AppCompatActivity {

    RecyclerView cashierName;
    TextView tvCashier, tvOrderofNo, tvCaSalesAmt, tvCashCa, tvUPI_Ca, tvCard_Ca, salesAmnt_Ca, sgst_Ca, cgst_Ca;
    ImageView btnClosee, imgReportBack;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cahier_wise_report);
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
        // Bind recyclerView
        cashierName = findViewById(R.id.rvCashierName);
        imgReportBack = findViewById(R.id.imgReportBack);

        imgReportBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        cashierName.setLayoutManager(new LinearLayoutManager(this)); // ✅ MUST for RecyclerView

        // Get admin ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminIdStr = prefs.getString(KEY_ADMIN_ID, null);

        Log.d("Debug", "adminId: " + adminIdStr);

        if (adminIdStr != null) {
            int adminId = Integer.parseInt(adminIdStr);

            DatabaseHelper dbHelper = new DatabaseHelper(this);
            List<String> cashierNames = dbHelper.getCashierNamesForAdmin(adminId);

            Log.d("CASHIER_LIST", "Total: " + cashierNames.size());
            for (String name : cashierNames) {
                Log.d("CASHIER_NAME", name);
            }

            if (cashierNames.isEmpty()) {
                Log.d("CASHIER_LIST", "❌ No cashier found for adminId: " + adminId);
            }

            CashierWiseRepoAdapter adapter = new CashierWiseRepoAdapter(cashierNames, new CashierWiseRepoAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(String cashierName) {
                    showCashierDialog(cashierName); // 🔥 Show dialog with clicked name
                }
            });
            cashierName.setAdapter(adapter);

        } else {
            Log.e("Debug", "⚠️ adminId not found in SharedPreferences");
        }
    }


    private void showCashierDialog(String cashierName) {
        Dialog dialog = new Dialog(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.cashier_details_dialog, null);
        dialog.setContentView(dialogView);
        dialog.setCancelable(true);

        tvCashier = dialogView.findViewById(R.id.tvCashier);
        tvOrderofNo = dialogView.findViewById(R.id.tvOrderofNo);
        tvCaSalesAmt = dialogView.findViewById(R.id.tvCaSalesAmt);
        salesAmnt_Ca = dialogView.findViewById(R.id.tvBaseAmnt);
        sgst_Ca = dialogView.findViewById(R.id.tvSgstAmt);
        cgst_Ca = dialogView.findViewById(R.id.tvCgstAmt);
        tvCashCa = dialogView.findViewById(R.id.tvCashCa);
        tvUPI_Ca = dialogView.findViewById(R.id.tvUPI_Ca);
        tvCard_Ca = dialogView.findViewById(R.id.tvCard_Ca);
        btnClosee = dialogView.findViewById(R.id.btnClosee);

        tvCashier.setText(cashierName);

        btnClosee.setOnClickListener(v -> dialog.dismiss());

        // ✅ Date range (adjust if needed)
        String fromDate = "2024-01-01";
        String toDate = "2025-12-31";

        // ✅ Get admin_id (parent)
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        int parentId = Integer.parseInt(prefs.getString("admin_id", "0"));

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        Map<String, Double> result = dbHelper.getCashierWiseReport(fromDate, toDate, parentId, cashierName);

        int OrderofNo = result.getOrDefault("order_count", 0.0).intValue();
        double CaSalesAmt = result.getOrDefault("total_amount", 0.0);
        double baseAmountValue = result.getOrDefault("base_amount", 0.0);
        double CashCa = result.getOrDefault("cash_total", 0.0);
        double UPI_Ca = result.getOrDefault("upi_total", 0.0);
        double card_Ca = result.getOrDefault("card_total", 0.0);


        // ✅ GST Calculation (difference logic)
        double gstValue = CaSalesAmt - baseAmountValue;
        double sgstAmount = gstValue / 2.0;
        double cgstAmount = gstValue / 2.0;


        // ✅ Round
        CaSalesAmt = Math.round(CaSalesAmt * 100.0) / 100.0;
        baseAmountValue = Math.round(baseAmountValue * 100.0) / 100.0;
        sgstAmount = Math.round(sgstAmount * 100.0) / 100.0;
        cgstAmount = Math.round(cgstAmount * 100.0) / 100.0;

        // ✅ Format numbers to 2 decimal places
        String formattedTotal = String.format(Locale.getDefault(), "%.2f", CaSalesAmt);
        String formattedBase = String.format(Locale.getDefault(), "%.2f", baseAmountValue);
        String formattedCash = String.format(Locale.getDefault(), "%.2f", CashCa);
        String formattedUpi = String.format(Locale.getDefault(), "%.2f", UPI_Ca);
        String formattedCard = String.format(Locale.getDefault(), "%.2f", card_Ca);
        String formattedSgst = String.format(Locale.getDefault(), "%.2f", sgstAmount);
        String formattedCgst = String.format(Locale.getDefault(), "%.2f", cgstAmount);


        // ✅ Set UI
        tvOrderofNo.setText(String.valueOf(OrderofNo));
        tvCaSalesAmt.setText("₹" + formattedTotal);
        tvCashCa.setText("₹" + formattedCash);
        tvUPI_Ca.setText("₹" + formattedUpi);
        tvCard_Ca.setText("₹" + formattedCard);
        salesAmnt_Ca.setText("₹" + formattedBase);
        sgst_Ca.setText("₹" + formattedSgst);
        cgst_Ca.setText("₹" + formattedCgst);

        Log.d("SALES_REPORT_USER", "User: " + cashierName +
                " | Total: " + CaSalesAmt +
                " | Base: " + baseAmountValue +
                " | GST: " + gstValue +
                " | SGST: " + sgstAmount +
                " | CGST: " + cgstAmount);

        dialog.show();

//// Set dialog size to wrap_content
//        dialog.getWindow().setLayout(
//                ViewGroup.LayoutParams.WRAP_CONTENT,
//                ViewGroup.LayoutParams.WRAP_CONTENT
//        );

    }



}
