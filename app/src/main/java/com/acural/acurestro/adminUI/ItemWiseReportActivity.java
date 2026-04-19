package com.acural.acurestro.adminUI;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.os.Bundle;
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
import com.acural.acurestro.adminAdapter.ItemWiseReportAdapter;
import com.acural.acurestro.adminModel.ItemReports;
import com.acural.acurestro.utils.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ItemWiseReportActivity extends AppCompatActivity {

    ImageView backk, drop;
    Button searchItemWise;
    EditText startDate, endDate;
    RecyclerView itemWiseReportRv;
    TextView itemWiseUser;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";
    private List<String> allUserNames = new ArrayList<>();
    private DatabaseHelper databaseHelper;

    private String selectedUser = "All Users"; // ✅ Default

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_wise_report);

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

        backk = findViewById(R.id.imgItemBack);
        searchItemWise = findViewById(R.id.btnSeartItemWise);
        startDate = findViewById(R.id.startDateItem);
        endDate = findViewById(R.id.endDateItem);
        itemWiseReportRv = findViewById(R.id.rvItemReport);
        itemWiseUser= findViewById(R.id.edtUserSelect);
        drop= findViewById(R.id.adDropdownIcon);

        // Load all users
        loadAllUserNames();

        // 👤 Default user = All Users
        itemWiseUser.setText("All Users");

        // 👤 User selection dialog
        itemWiseUser.setOnClickListener(v -> showUserSelectionDialog());
        drop.setOnClickListener(v -> showUserSelectionDialog());

        backk.setOnClickListener(v -> onBackPressed());

        searchItemWise.setOnClickListener(v -> {
            loadItemWiseReport();
        });

        // 🔥 1. Set today's date by default
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(Calendar.getInstance().getTime());
        startDate.setText(today);
        endDate.setText(today);

        // 🔥 2. DatePicker for startDate
        startDate.setOnClickListener(v -> showDatePicker(startDate, endDate));

        // 🔥 3. DatePicker for endDate
        endDate.setOnClickListener(v -> showDatePicker(endDate, startDate));


        // ✅ Auto-trigger search for today’s date (All Users)
        searchItemWise.post(() -> searchItemWise.performClick());
    }


    private void showDatePicker(EditText targetEditText, EditText otherDateEditText) {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    targetEditText.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        try {
            String otherDateStr = otherDateEditText.getText().toString().trim();
            if (!otherDateStr.isEmpty()) {
                Calendar otherCal = Calendar.getInstance();
                otherCal.setTime(sdf.parse(otherDateStr));

                // ✅ If editing startDate — disable after endDate
                if (targetEditText.getId() == R.id.startDateItem) {
                    datePickerDialog.getDatePicker().setMaxDate(otherCal.getTimeInMillis());
                }
                // ✅ If editing endDate — disable before startDate
                else if (targetEditText.getId() == R.id.endDateItem) {
                    datePickerDialog.getDatePicker().setMinDate(otherCal.getTimeInMillis());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        datePickerDialog.show();
    }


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
        LinearLayout closeD= dialogView.findViewById(R.id.tvClose);
        rvUsers.setLayoutManager(new LinearLayoutManager(this));

        // ✅ Close dialog on click
        closeD.setOnClickListener(v -> dialog.dismiss());

        CashierWiseRepoAdapter adapter = new CashierWiseRepoAdapter(allUserNames, cashierName -> {
            selectedUser = cashierName;
            itemWiseUser.setText(cashierName);
            loadItemWiseReport();
            dialog.dismiss();
        });
        rvUsers.setAdapter(adapter);

        dialog.show();
    }

    // 🔹 Load Item Wise Report (with user filter)
    private void loadItemWiseReport() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminId = prefs.getString(KEY_ADMIN_ID, null);

        if (adminId == null) {
            Toast.makeText(this, "Admin ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        int parentId = Integer.parseInt(adminId);

        String from = startDate.getText().toString().trim();
        String to = endDate.getText().toString().trim();

        List<ItemReports> itemList;
        if (selectedUser.equals("All Users")) {
            // ✅ All Users ka report
            itemList = databaseHelper.getItemReportByDateRange(from, to, parentId);
        } else {
            // ✅ Specific User ka report
            itemList = databaseHelper.getItemReportByDateRangeForUser(from, to, parentId, selectedUser);
        }

        itemWiseReportRv.setLayoutManager(new LinearLayoutManager(this));
        itemWiseReportRv.setAdapter(new ItemWiseReportAdapter(itemList));
    }
}
