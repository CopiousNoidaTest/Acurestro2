package com.acural.acurestro.adminUI;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class SalesSummaryActivity extends AppCompatActivity {

    TextView card, upi, cash, adCGST, adSGST, baseAmt;
    ImageView salesBack, salesSetting, salesPrint, salesMail, dropIcon;
    EditText toDate, endDate;
    TextView userName;
    Button salesSearch;
    TextView grossSales, totalSales;
    private DatabaseHelper databaseHelper;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";
    private List<String> allUserNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_summary);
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
        databaseHelper = new DatabaseHelper(this);

        // Initialize views
        salesBack = findViewById(R.id.imgSalesBack);
        salesSetting = findViewById(R.id.imgSetting);
        salesPrint = findViewById(R.id.imgPrint);
        salesMail = findViewById(R.id.imgMail);
        toDate = findViewById(R.id.salesToDate);
        endDate = findViewById(R.id.salesEndDate);
        salesSearch = findViewById(R.id.salesSearch);
        grossSales = findViewById(R.id.tvGrossSales);
        totalSales = findViewById(R.id.tvTotalSales);
        card = findViewById(R.id.tvCard);
        upi = findViewById(R.id.tvUPI);
        cash = findViewById(R.id.tvCash);
        adCGST = findViewById(R.id.tvAdCGST);
        adSGST = findViewById(R.id.tvAdSGST);
        baseAmt = findViewById(R.id.tvAdBaseAmt);
        userName = findViewById(R.id.edtUserSelect);
        dropIcon= findViewById(R.id.addropdownIcon);

        // Load all users
        loadAllUserNames();

        // 👤 User selection dialog
        userName.setOnClickListener(v -> showUserSelectionDialog());

        dropIcon.setOnClickListener(v -> showUserSelectionDialog());

        // 🔙 Back button
        salesBack.setOnClickListener(v -> onBackPressed());

        // 🔍 Search button
        salesSearch.setOnClickListener(v -> {
            String from = toDate.getText().toString();
            String to = endDate.getText().toString();
            String selectedUser = userName.getText().toString().trim();
            loadSummaryData(from, to, selectedUser);
        });

        // 📅 Default date = today
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1; // 0-based
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        String currentDate = day + "/" + month + "/" + year;

        toDate.setText(currentDate);
        endDate.setText(currentDate);

        // 📅 Date pickers
        toDate.setOnClickListener(v -> showDatePickerDialog(toDate));
        endDate.setOnClickListener(v -> showDatePickerDialog(endDate));

        // 🚀 Auto-load data for today (all users)
        loadSummaryData(currentDate, currentDate, "");
    }

    // 🔹 Load all cashiers
    private void loadAllUserNames() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminId = prefs.getString(KEY_ADMIN_ID, null);

        if (adminId != null) {
            allUserNames = databaseHelper.getCashierNamesForAdmin(Integer.parseInt(adminId));
            // “All Users” option at top
            allUserNames.add(0, "All Users");
        }
    }

    // 🔹 Show cashier selection popup
    private void showUserSelectionDialog() {
        Dialog dialog = new Dialog(this, android.R.style.Theme_Material_Light_Dialog_NoActionBar);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_user_list, null);
        dialog.setContentView(dialogView);
        dialog.setCancelable(true);

        RecyclerView rvUsers = dialogView.findViewById(R.id.rvUsers);
        LinearLayout closeSales= dialogView.findViewById(R.id.tvClose);
        rvUsers.setLayoutManager(new LinearLayoutManager(this));

        // ✅ Close dialog on click
        closeSales.setOnClickListener(v -> dialog.dismiss());

        CashierWiseRepoAdapter adapter = new CashierWiseRepoAdapter(allUserNames, cashierName -> {
            userName.setText(cashierName);
            String from = toDate.getText().toString();
            String to = endDate.getText().toString();
            String userForQuery = cashierName.equals("All Users") ? "" : cashierName;
            loadSummaryData(from, to, userForQuery);
            dialog.dismiss();
        });
        rvUsers.setAdapter(adapter);

        dialog.show();
    }

    // 🔹 Load summary data
    private void loadSummaryData(String from, String to, String selectedUser) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminId = prefs.getString(KEY_ADMIN_ID, null);

        Log.d("Debug_Database", "adminId: " + adminId + ", Selected User: " + selectedUser);

        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy");
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd");

            Date fromDate = inputFormat.parse(from);
            Date toDateValue = inputFormat.parse(to);

            String fromStr = dbFormat.format(fromDate);
            String toStr = dbFormat.format(toDateValue);

            DatabaseHelper dbHelper = new DatabaseHelper(this);

            double totalAmount, baseAmountValue;
            int totalOrders;
            double cardTotal, upiTotal, cashTotal;

            if (selectedUser.isEmpty() || selectedUser.equals("All Users")) {
                totalAmount = dbHelper.getTotalFinalAmount(fromStr, toStr, Integer.parseInt(adminId));
                baseAmountValue = dbHelper.getTotalBaseAmount(fromStr, toStr, Integer.parseInt(adminId)); // ✅ NEW
                totalOrders = dbHelper.getTotalOrders(fromStr, toStr, Integer.parseInt(adminId));
                cardTotal = dbHelper.getPaymentTotalByMode(fromStr, toStr, "Card", Integer.parseInt(adminId));
                upiTotal = dbHelper.getPaymentTotalByMode(fromStr, toStr, "UPI", Integer.parseInt(adminId));
                cashTotal = dbHelper.getPaymentTotalByMode(fromStr, toStr, "Cash", Integer.parseInt(adminId));
            } else {
                totalAmount = dbHelper.getTotalFinalAmountForUser(fromStr, toStr, Integer.parseInt(adminId), selectedUser);
                baseAmountValue = dbHelper.getTotalBaseAmountForUser(fromStr, toStr, Integer.parseInt(adminId), selectedUser); // ✅ NEW
                totalOrders = dbHelper.getTotalOrdersForUser(fromStr, toStr, Integer.parseInt(adminId), selectedUser);
                cardTotal = dbHelper.getPaymentTotalByModeForUser(fromStr, toStr, "Card", Integer.parseInt(adminId), selectedUser);
                upiTotal = dbHelper.getPaymentTotalByModeForUser(fromStr, toStr, "UPI", Integer.parseInt(adminId), selectedUser);
                cashTotal = dbHelper.getPaymentTotalByModeForUser(fromStr, toStr, "Cash", Integer.parseInt(adminId), selectedUser);
            }

            // ✅ GST Calculation same as ReportActivity
            double gstValue = totalAmount - baseAmountValue;
            double sgstAmount = gstValue / 2.0;
            double cgstAmount = gstValue / 2.0;

            // Round off
            totalAmount = Math.round(totalAmount * 100.0) / 100.0;
            baseAmountValue = Math.round(baseAmountValue * 100.0) / 100.0;
            sgstAmount = Math.round(sgstAmount * 100.0) / 100.0;
            cgstAmount = Math.round(cgstAmount * 100.0) / 100.0;

            // ✅ Set on UI
            grossSales.setText(String.format("%.2f", totalAmount));
            totalSales.setText(String.valueOf(totalOrders));
            baseAmt.setText(String.format("%.2f", baseAmountValue));
            adSGST.setText(String.format("%.2f", sgstAmount));
            adCGST.setText(String.format("%.2f", cgstAmount));
            card.setText(String.format("%.2f", cardTotal));
            upi.setText(String.format("%.2f", upiTotal));
            cash.setText(String.format("%.2f", cashTotal));

            Log.d("SALES_DEBUG", "✅ Total=" + totalAmount + " | Base=" + baseAmountValue + " | SGST=" + sgstAmount + " | CGST=" + cgstAmount);

        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Invalid date format", Toast.LENGTH_SHORT).show();
        }
    }


    // 🔹 Date Picker
    private void showDatePickerDialog(EditText targetEditText) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    targetEditText.setText(selectedDate);
                }, year, month, day);

        // 🔹 If endDate clicked, restrict its min date to toDate
        if (targetEditText == endDate) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                Date fromDate = sdf.parse(toDate.getText().toString());
                if (fromDate != null) {
                    // Set min selectable date in calendar
                    datePickerDialog.getDatePicker().setMinDate(fromDate.getTime());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        datePickerDialog.show();
    }


}
