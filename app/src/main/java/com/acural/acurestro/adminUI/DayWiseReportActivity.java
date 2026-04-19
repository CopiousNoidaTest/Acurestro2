package com.acural.acurestro.adminUI;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.utils.DatabaseHelper;

import java.util.List;
import java.util.Map;

public class DayWiseReportActivity extends AppCompatActivity {

    CardView weekday, month, year;
    TextView outlet, monthOutlet, yearOutlet, noOfOrder, orderAmt, card, cash, upi, userName, baseAmt, cgst, sgst;
    ImageView dayBack;
    Button searchDay;
    LinearLayout dayLlAllUser,llclose;
    RecyclerView topItems;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";

    // Class-level variables to store the selected values
    private String selectedDay = "";
    private String selectedMonth = "";
    private String selectedYear = "";
    private int lastSelectedIndex = -1; // -1 means nothing selected yet

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_day_wise_report);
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
        // CardViews
        weekday = findViewById(R.id.card_weekday);
        month = findViewById(R.id.card_month);
        year = findViewById(R.id.card_year);
        dayBack = findViewById(R.id.imgDayBack);
        outlet = findViewById(R.id.tv_outlet);
        monthOutlet = findViewById(R.id.tv_month);
        yearOutlet = findViewById(R.id.tv_year);
        searchDay= findViewById(R.id.btn_search);
        noOfOrder= findViewById(R.id.tvOrderDay);
        orderAmt= findViewById(R.id.tvSalesAmt);
        card= findViewById(R.id.tvCardDay);
        cash= findViewById(R.id.cashDay);
        upi= findViewById(R.id.tvUpiDay);
        dayLlAllUser= findViewById(R.id.llAllUser);
        userName= findViewById(R.id.userDayWise);
        baseAmt= findViewById(R.id.dayBaeAmt);
        cgst= findViewById(R.id.dayCgst);
        sgst= findViewById(R.id.daySgst);

//        topItems= findViewById(R.id.rvMonthlyRepo);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminId = prefs.getString(KEY_ADMIN_ID, null);

        if (adminId == null) {
            Toast.makeText(this, "Admin ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        int parentId = Integer.parseInt(adminId);

        // 🟢 Set current date defaults
        java.util.Calendar calendar = java.util.Calendar.getInstance();

// Set current weekday
        int dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK);
        String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        selectedDay = days[dayOfWeek - 1];  // Calendar starts from 1=Sunday
        outlet.setText(selectedDay);

// Set current month
        int monthIndex = calendar.get(java.util.Calendar.MONTH); // 0 to 11
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "June", "July", "Aug", "Sep", "Oct", "Nov", "December"};
        selectedMonth = months[monthIndex];
        monthOutlet.setText(selectedMonth);

// Set current year
        selectedYear = String.valueOf(calendar.get(java.util.Calendar.YEAR));
        yearOutlet.setText(selectedYear);

        searchDay.setOnClickListener(v -> {
            if (!selectedDay.isEmpty() && !selectedMonth.isEmpty() && !selectedYear.isEmpty()) {
                DatabaseHelper dbHelper = new DatabaseHelper(DayWiseReportActivity.this);
                Map<String, Double> report = dbHelper.getReportForWeekday(selectedDay, selectedMonth, selectedYear, parentId);

                double totalAmountVal = report.get("total_amount");
                double cardTotal = report.get("card_total");
                double cashTotal = report.get("cash_total");
                double upiTotal = report.get("upi_total");
                int orderCount = report.get("order_count").intValue();

                // 🧮 Base amount = Total / 1.05 (5% GST)
                double baseAmountVal = totalAmountVal / 1.05;

                // 🧮 CGST & SGST (2.5% each of base)
                double sgstAmount = (baseAmountVal * 2.5) / 100.0;
                double cgstAmount = (baseAmountVal * 2.5) / 100.0;

                // 🧮 Round off values to 2 decimal places
                baseAmountVal = Math.round(baseAmountVal * 100.0) / 100.0;
                sgstAmount = Math.round(sgstAmount * 100.0) / 100.0;
                cgstAmount = Math.round(cgstAmount * 100.0) / 100.0;

                // ✅ Set values to UI
                noOfOrder.setText(String.valueOf(orderCount));
                orderAmt.setText(String.format("%.2f", totalAmountVal));
                card.setText(String.format("%.2f", cardTotal));
                cash.setText(String.format("%.2f", cashTotal));
                upi.setText(String.format("%.2f", upiTotal));

                baseAmt.setText(String.format("%.2f", baseAmountVal));
                cgst.setText(String.format("%.2f", cgstAmount));
                sgst.setText(String.format("%.2f", sgstAmount));

                Toast.makeText(this, "✅ " + orderCount + " Orders Found!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Please select Day, Month, and Year", Toast.LENGTH_SHORT).show();
            }
        });



        dayLlAllUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showUserAllDialog();
            }
        });


        // 🔥 Trigger data load immediately for default date
        searchDay.performClick();

        dayBack.setOnClickListener(v -> onBackPressed());

        weekday.setOnClickListener(v -> showWeekdayDialog());
        month.setOnClickListener(v -> showMonthDialog());
        year.setOnClickListener(v -> showYearDialog());
    }

    // Utility Method to Highlight Selection
    private void highlightTextView(TextView[] allViews, String selectedText, int selectedColor, int defaultColor) {
        for (TextView tv : allViews) {
            if (tv.getText().toString().equals(selectedText)) {
                tv.setTypeface(null, Typeface.BOLD);
                tv.setTextColor(selectedColor); // e.g. green or whatever you want
            } else {
                tv.setTypeface(null, Typeface.NORMAL);
                tv.setTextColor(defaultColor);  // e.g. black
            }
        }
    }

    private void showWeekdayDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_weekday);
        dialog.setCancelable(true);

        Button btnDoneWeek = dialog.findViewById(R.id.btnDoneWeek);
        Button weekDaySubmit = dialog.findViewById(R.id.weekDaySubmit);
        LinearLayout weekdayClose = dialog.findViewById(R.id.llWeekdayClose);

        TextView[] weekdays = {
                dialog.findViewById(R.id.tvMonday),
                dialog.findViewById(R.id.tvTuesday),
                dialog.findViewById(R.id.tvWednesday),
                dialog.findViewById(R.id.tvThursday),
                dialog.findViewById(R.id.tvFriday),
                dialog.findViewById(R.id.tvSaturday),
                dialog.findViewById(R.id.tvSunday)
        };

        int selectedColor = Color.parseColor("#00796B");
        int defaultColor = Color.BLACK;

        // Highlight the previously selected day if available
        if (!selectedDay.isEmpty()) {
            highlightTextView(weekdays, selectedDay, selectedColor, defaultColor);
        }

        for (TextView tv : weekdays) {
            tv.setOnClickListener(v -> {
                selectedDay = tv.getText().toString();
                highlightTextView(weekdays, selectedDay, selectedColor, defaultColor);
            });
        }

        weekDaySubmit.setOnClickListener(view -> {
            if (!selectedDay.isEmpty()) {
                outlet.setText(selectedDay);
            }
            dialog.dismiss();
        });

        btnDoneWeek.setOnClickListener(view -> dialog.dismiss());
        weekdayClose.setOnClickListener(view -> dialog.dismiss());

        dialog.show();
    }

    private void showMonthDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_month);

        Button btnDoneMonth = dialog.findViewById(R.id.btnDoneMonth);
        Button monthSubmit = dialog.findViewById(R.id.monthSubmit);
        LinearLayout llMonthClose = dialog.findViewById(R.id.llMonthClose);

        TextView[] months = {
                dialog.findViewById(R.id.tvJan),
                dialog.findViewById(R.id.tvFeb),
                dialog.findViewById(R.id.tvMar),
                dialog.findViewById(R.id.tvApr),
                dialog.findViewById(R.id.tvMay),
                dialog.findViewById(R.id.tvJune),
                dialog.findViewById(R.id.tvJuly),
                dialog.findViewById(R.id.tvAug),
                dialog.findViewById(R.id.tvSep),
                dialog.findViewById(R.id.tvOct),
                dialog.findViewById(R.id.tvNov),
                dialog.findViewById(R.id.tvDecember)
        };

        int selectedColor = Color.parseColor("#00796B");
        int defaultColor = Color.BLACK;

        // Highlight the previously selected month if available
        if (!selectedMonth.isEmpty()) {
            highlightTextView(months, selectedMonth, selectedColor, defaultColor);
        }

        for (TextView tv : months) {
            tv.setOnClickListener(v -> {
                selectedMonth = tv.getText().toString();
                highlightTextView(months, selectedMonth, selectedColor, defaultColor);
            });
        }

        monthSubmit.setOnClickListener(view -> {
            if (!selectedMonth.isEmpty()) {
                monthOutlet.setText(selectedMonth);
            }
            dialog.dismiss();
        });

        btnDoneMonth.setOnClickListener(view -> dialog.dismiss());
        llMonthClose.setOnClickListener(view -> dialog.dismiss());

        dialog.show();
    }

    private void showYearDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_year);

        Button btnDoneYear = dialog.findViewById(R.id.btnDoneYear);
        Button yearSubmit = dialog.findViewById(R.id.yearSubmit);
        LinearLayout llCloseYear = dialog.findViewById(R.id.llCloseYear);

        TextView[] years = {
                dialog.findViewById(R.id.tv2025),
                dialog.findViewById(R.id.tv2026),
                dialog.findViewById(R.id.tv2027),
                dialog.findViewById(R.id.tv2028),
                dialog.findViewById(R.id.tv2029),
                dialog.findViewById(R.id.tv2030)
        };

        int selectedColor = Color.parseColor("#00796B");
        int defaultColor = Color.BLACK;

        // Highlight the previously selected year if available
        if (!selectedYear.isEmpty()) {
            highlightTextView(years, selectedYear, selectedColor, defaultColor);
        }

        for (TextView tv : years) {
            tv.setOnClickListener(v -> {
                selectedYear = tv.getText().toString();
                highlightTextView(years, selectedYear, selectedColor, defaultColor);
            });
        }

        yearSubmit.setOnClickListener(view -> {
            if (!selectedYear.isEmpty()) {
                yearOutlet.setText(selectedYear);
            }
            dialog.dismiss();
        });

        btnDoneYear.setOnClickListener(view -> dialog.dismiss());
        llCloseYear.setOnClickListener(view -> dialog.dismiss());

        dialog.show();
    }

    private void showUserAllDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_user_all, null);
        Dialog dialog = new Dialog(this);
        dialog.setContentView(dialogView);
        dialog.setCancelable(true);

        ListView userListView = dialogView.findViewById(R.id.userListView);
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int parentId = Integer.parseInt(prefs.getString(KEY_ADMIN_ID, "0"));

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<String> users = dbHelper.getCashierNamesForAdmin(parentId);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, users);
        userListView.setAdapter(adapter);
        userListView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        final String[] selectedUser = {null};

        // ✅ Pre-select previously selected index if available
        if (lastSelectedIndex != -1 && lastSelectedIndex < users.size()) {
            userListView.setItemChecked(lastSelectedIndex, true);
            selectedUser[0] = users.get(lastSelectedIndex); // restore previous user
        }

        // ✅ Save selected user and index when clicked
        userListView.setOnItemClickListener((parent, view, position, id) -> {
            selectedUser[0] = users.get(position);
            lastSelectedIndex = position;
        });

        // ✅ Submit button logic
        Button submitTab = dialogView.findViewById(R.id.BTNcLOSEsUB);
        submitTab.setOnClickListener(v -> {
            if (selectedUser[0] != null) {

                // Set selected user name to main screen
                userName.setText(selectedUser[0]);

                dialog.dismiss();
            } else {
                Toast.makeText(this, "Please select a user", Toast.LENGTH_SHORT).show();
            }
        });

        // Close dialog when back/cancel is clicked
        Button closeBtn = dialogView.findViewById(R.id.btnCloseUSER);
        llclose = dialogView.findViewById(R.id.llClosee);
        llclose.setOnClickListener(v -> dialog.dismiss());
        closeBtn.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}
