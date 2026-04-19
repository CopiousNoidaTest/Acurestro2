package com.acural.acurestro.adminUI;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SalesReportActivity extends AppCompatActivity {

    LinearLayout todayReport, allUser;
    ImageView repoBack;
    TextView orders, salesAmt, cash, upi, card, currentDay, setUserName, baseAmout, cgst, sgst;
    String selectedDuration = "Today"; // Default selection
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_report);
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
        todayReport = findViewById(R.id.llToday);
        orders = findViewById(R.id.tvOrderRepo);
        salesAmt = findViewById(R.id.tvRepoSalesAmt);
        cash = findViewById(R.id.tvOnline);
        upi = findViewById(R.id.tvIncome);
        card = findViewById(R.id.tvExpense);
        currentDay = findViewById(R.id.tvCurrentDay);
        repoBack = findViewById(R.id.imgReportBack);
        baseAmout= findViewById(R.id.tvBaseSaAmt);
        cgst= findViewById(R.id.tvcgstSa);
        sgst= findViewById(R.id.tvSaSgst);


        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminId = prefs.getString(KEY_ADMIN_ID, null);

        if (adminId == null) {
            Toast.makeText(this, "Admin ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        int parentId = Integer.parseInt(adminId);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        loadSalesData(today, today, parentId); // show today’s data


        repoBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                onBackPressed();
            }
        });

        // Set default text
        currentDay.setText(selectedDuration);

        todayReport.setOnClickListener(v -> showDurationDialog());
    }

    private void showDurationDialog() {
        Dialog dialog = new Dialog(SalesReportActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_week_duration);
        dialog.setCancelable(true);

        LinearLayout llWeekClose = dialog.findViewById(R.id.llWeekClose);
        TextView tvToday = dialog.findViewById(R.id.tvToday);
        TextView tvYesterday = dialog.findViewById(R.id.tvYesterday);
        TextView tvThisWeek = dialog.findViewById(R.id.tvThisWeek);
        TextView tvThisMonth = dialog.findViewById(R.id.tvThisMonth);
        TextView tvLastMonth = dialog.findViewById(R.id.tvLastMonth);
        allUser= dialog.findViewById(R.id.llAllUser);
        setUserName= dialog.findViewById(R.id.edtUserSelect);
//      TextView tvCustom = dialog.findViewById(R.id.tvCustom);
        Button repoClose = dialog.findViewById(R.id.btnClose);
        Button repoSubmit = dialog.findViewById(R.id.btnSubmit);

        allUser.setOnClickListener(v -> {
            Dialog userDialog = new Dialog(SalesReportActivity.this);
            userDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            userDialog.setContentView(R.layout.dialog_user_list);

            RecyclerView rvUsers = userDialog.findViewById(R.id.rvUsers);
            LinearLayout tvClose = userDialog.findViewById(R.id.tvClose);

            rvUsers.setLayoutManager(new LinearLayoutManager(SalesReportActivity.this));

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String adminId = prefs.getString(KEY_ADMIN_ID, null);
            if (adminId == null) {
                Toast.makeText(this, "Admin ID not found", Toast.LENGTH_SHORT).show();
                return;
            }
            int parentId = Integer.parseInt(adminId);

            DatabaseHelper dbHelper = new DatabaseHelper(SalesReportActivity.this);
            List<String> cashierList = dbHelper.getCashierNamesForAdmin(parentId);

            // ✅ "All Users" option ko top me add kar
            cashierList.add(0, "All Users");

            CashierWiseRepoAdapter adapter = new CashierWiseRepoAdapter(cashierList, name -> {
                setUserName.setText(name);   // 🔥 selected cashier name set
                userDialog.dismiss();
            });

            rvUsers.setAdapter(adapter);

            // ✅ close button
            tvClose.setOnClickListener(c -> userDialog.dismiss());

            userDialog.show();
        });




        // Temporary variable to hold selection
        final String[] tempSelection = {selectedDuration};

        // Reset colors
        int defaultColor = Color.BLACK;
        int selectedColor = Color.parseColor("#00796B");

        // Function to highlight selected option
        // Function to highlight selected option
        Runnable highlightSelection = () -> {
            // Reset all to default
            tvToday.setTextColor(defaultColor);
            tvYesterday.setTextColor(defaultColor);
            tvThisWeek.setTextColor(defaultColor);
            tvThisMonth.setTextColor(defaultColor);
            tvLastMonth.setTextColor(defaultColor);
//            tvCustom.setTextColor(defaultColor);

            tvToday.setTypeface(null, Typeface.NORMAL);
            tvYesterday.setTypeface(null, Typeface.NORMAL);
            tvThisWeek.setTypeface(null, Typeface.NORMAL);
            tvThisMonth.setTypeface(null, Typeface.NORMAL);
            tvLastMonth.setTypeface(null, Typeface.NORMAL);
//            tvCustom.setTypeface(null, Typeface.NORMAL);

            // Highlight selected
            switch (tempSelection[0]) {
                case "Today":
                    tvToday.setTextColor(selectedColor);
                    tvToday.setTypeface(null, Typeface.BOLD);
                    break;
                case "Yesterday":
                    tvYesterday.setTextColor(selectedColor);
                    tvYesterday.setTypeface(null, Typeface.BOLD);
                    break;
                case "This Week":
                    tvThisWeek.setTextColor(selectedColor);
                    tvThisWeek.setTypeface(null, Typeface.BOLD);
                    break;
                case "This Month":
                    tvThisMonth.setTextColor(selectedColor);
                    tvThisMonth.setTypeface(null, Typeface.BOLD);
                    break;
                case "Last Month":
                    tvLastMonth.setTextColor(selectedColor);
                    tvLastMonth.setTypeface(null, Typeface.BOLD);
                    break;
//                case "Custom":
//                    tvCustom.setTextColor(selectedColor);
//                    tvCustom.setTypeface(null, Typeface.BOLD);
//                    break;
            }
        };

        // Set initial highlight
        highlightSelection.run();

        // Selection listeners
        tvToday.setOnClickListener(v -> {
            tempSelection[0] = "Today";
            highlightSelection.run();
        });

        tvYesterday.setOnClickListener(v -> {
            tempSelection[0] = "Yesterday";
            highlightSelection.run();
        });

        tvThisWeek.setOnClickListener(v -> {
            tempSelection[0] = "This Week";
            highlightSelection.run();
        });

        tvThisMonth.setOnClickListener(v -> {
            tempSelection[0] = "This Month";
            highlightSelection.run();
        });

        tvLastMonth.setOnClickListener(v -> {
            tempSelection[0] = "Last Month";
            highlightSelection.run();
        });

//        tvCustom.setOnClickListener(v -> {
//            tempSelection[0] = "Custom";
//            highlightSelection.run();
//        });

        repoSubmit.setOnClickListener(v -> {

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String adminId = prefs.getString(KEY_ADMIN_ID, null);

            if (adminId == null) {
                Toast.makeText(this, "Admin ID not found", Toast.LENGTH_SHORT).show();
                return;
            }

            int parentId = Integer.parseInt(adminId);

            selectedDuration = tempSelection[0];
            currentDay.setText(selectedDuration);

            String fromDate = "", toDate = "";

            Calendar cal = Calendar.getInstance();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            switch (selectedDuration) {
                case "Today":
                    fromDate = toDate = sdf.format(cal.getTime());
                    break;
                case "Yesterday":
                    cal.add(Calendar.DATE, -1);
                    fromDate = toDate = sdf.format(cal.getTime());
                    break;
                case "This Week":
                    cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
                    fromDate = sdf.format(cal.getTime());
                    cal.add(Calendar.DATE, 6);
                    toDate = sdf.format(cal.getTime());
                    break;
                case "This Month":
                    cal.set(Calendar.DAY_OF_MONTH, 1);
                    fromDate = sdf.format(cal.getTime());
                    cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
                    toDate = sdf.format(cal.getTime());
                    break;
                case "Last Month":
                    cal.add(Calendar.MONTH, -1);
                    cal.set(Calendar.DAY_OF_MONTH, 1);
                    fromDate = sdf.format(cal.getTime());
                    cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
                    toDate = sdf.format(cal.getTime());
                    break;
                default:
                    Toast.makeText(this, "Custom range not supported yet", Toast.LENGTH_SHORT).show();
                    return;
            }

            String selectedUser = setUserName.getText().toString();

            if (selectedUser.equalsIgnoreCase("All Users") || selectedUser.isEmpty()) {
                loadSalesData(fromDate, toDate, parentId); // 🔥 all user case
            } else {
                loadSalesDataForUser(fromDate, toDate, parentId, selectedUser); // 🔥 individual user
            }


            dialog.dismiss();
        });


        // Close buttons
        llWeekClose.setOnClickListener(v -> dialog.dismiss());
        repoClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }


    private void loadSalesData(String fromDate, String toDate, int parentId) {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        Map<String, Double> report = dbHelper.getSalesReportByDateRange(fromDate, toDate, parentId);

        double totalAmount = report.getOrDefault("total_amount", 0.0);
        double baseAmountValue = report.getOrDefault("base_amount", 0.0);
        double cashTotal = report.getOrDefault("cash_total", 0.0);
        double upiTotal = report.getOrDefault("upi_total", 0.0);
        double cardTotal = report.getOrDefault("card_total", 0.0);
        int totalOrders = report.getOrDefault("order_count", 0.0).intValue();

        // ✅ GST Calculation (difference logic)
        double gstValue = totalAmount - baseAmountValue;
        double sgstAmount = gstValue / 2.0;
        double cgstAmount = gstValue / 2.0;

        // ✅ Round
        totalAmount = Math.round(totalAmount * 100.0) / 100.0;
        baseAmountValue = Math.round(baseAmountValue * 100.0) / 100.0;
        sgstAmount = Math.round(sgstAmount * 100.0) / 100.0;
        cgstAmount = Math.round(cgstAmount * 100.0) / 100.0;

        // ✅ Format numbers to 2 decimal places
        String formattedTotal = String.format(Locale.getDefault(), "%.2f", totalAmount);
        String formattedBase = String.format(Locale.getDefault(), "%.2f", baseAmountValue);
        String formattedCash = String.format(Locale.getDefault(), "%.2f", cashTotal);
        String formattedUpi = String.format(Locale.getDefault(), "%.2f", upiTotal);
        String formattedCard = String.format(Locale.getDefault(), "%.2f", cardTotal);
        String formattedSgst = String.format(Locale.getDefault(), "%.2f", sgstAmount);
        String formattedCgst = String.format(Locale.getDefault(), "%.2f", cgstAmount);

        // ✅ Set UI
        orders.setText(String.valueOf(totalOrders));
        salesAmt.setText("₹" + formattedTotal);
        cash.setText("₹" + formattedCash);
        upi.setText("₹" + formattedUpi);
        card.setText("₹" + formattedCard);
        baseAmout.setText("₹" + formattedBase);
        sgst.setText("₹" + formattedSgst);
        cgst.setText("₹" + formattedCgst);


        Log.d("SALES_REPORT", "Total: " + totalAmount +
                " | Base: " + baseAmountValue +
                " | GST: " + gstValue +
                " | SGST: " + sgstAmount +
                " | CGST: " + cgstAmount);
    }

    private void loadSalesDataForUser(String fromDate, String toDate, int parentId, String userName) {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        Map<String, Double> report = dbHelper.getCashierWiseReport(fromDate, toDate, parentId, userName);

        double totalAmount = report.getOrDefault("total_amount", 0.0);
        double baseAmountValue = report.getOrDefault("base_amount", 0.0);
        double cashTotal = report.getOrDefault("cash_total", 0.0);
        double upiTotal = report.getOrDefault("upi_total", 0.0);
        double cardTotal = report.getOrDefault("card_total", 0.0);
        int totalOrders = report.getOrDefault("order_count", 0.0).intValue();

        // ✅ GST Calculation (difference logic)
        double gstValue = totalAmount - baseAmountValue;
        double sgstAmount = gstValue / 2.0;
        double cgstAmount = gstValue / 2.0;

        // ✅ Round
        totalAmount = Math.round(totalAmount * 100.0) / 100.0;
        baseAmountValue = Math.round(baseAmountValue * 100.0) / 100.0;
        sgstAmount = Math.round(sgstAmount * 100.0) / 100.0;
        cgstAmount = Math.round(cgstAmount * 100.0) / 100.0;

        // ✅ Set UI
        orders.setText(String.valueOf(totalOrders));
        salesAmt.setText("₹" + totalAmount);
        cash.setText("₹" + cashTotal);
        upi.setText("₹" + upiTotal);
        card.setText("₹" + cardTotal);
        baseAmout.setText("₹" + baseAmountValue);
        sgst.setText("₹" + sgstAmount);
        cgst.setText("₹" + cgstAmount);

        Log.d("SALES_REPORT_USER", "User: " + userName +
                " | Total: " + totalAmount +
                " | Base: " + baseAmountValue +
                " | GST: " + gstValue +
                " | SGST: " + sgstAmount +
                " | CGST: " + cgstAmount);
    }




}
