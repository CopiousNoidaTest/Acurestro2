package com.acural.acurestro.adminUI;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminAdapter.CategoryItemWiseRepoAdapter;
import com.acural.acurestro.adminAdapter.CategoryReportAdapter;
import com.acural.acurestro.adminModel.CategoryReportModel;
import com.acural.acurestro.adminModel.ItemReport;
import com.acural.acurestro.utils.DatabaseHelper;

import java.util.Calendar;
import java.util.List;

public class CategoriesItemWiseActivity extends AppCompatActivity {

    ImageView backReport;
    LinearLayout all, llclose;
    EditText fromDate, toDate;
    Button searchBtn, closeTab, submitTab;
    RecyclerView itemWiseRepo, categoryWiseRepo;
    TextView userSelected;
    private int lastSelectedIndex = -1; // -1 means nothing selected yet
    private boolean isLargeScreen = false;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ Screen size detection
//        DisplayMetrics metrics = new DisplayMetrics();
//        getWindowManager().getDefaultDisplay().getMetrics(metrics);
//        float widthInches = metrics.widthPixels / metrics.xdpi;
//        float heightInches = metrics.heightPixels / metrics.ydpi;
//        double screenSizeInches = Math.sqrt(widthInches * widthInches + heightInches * heightInches);
//
//        // ✅ If 8 inch or more, load large layout
//        if (screenSizeInches >= 8.0) {
//            isLargeScreen = true;
//            setContentView(R.layout.large_activity_categories_item_wise);
//        } else {
//            isLargeScreen = false;
//            setContentView(R.layout.activity_categories_item_wise);
//        }
//        LinearLayout mainContent1 = findViewById(R.id.main);
//        ViewCompat.setOnApplyWindowInsetsListener(mainContent1, new OnApplyWindowInsetsListener() {
//            @Override
//            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
//
//                Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//                Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
//
//                int bottomPadding = Math.max(systemBarsInsets.bottom, imeInsets.bottom);
//
//                v.setPadding(
//                        systemBarsInsets.left,
//                        systemBarsInsets.top,
//                        systemBarsInsets.right,
//                        bottomPadding
//                );
//
//                return WindowInsetsCompat.CONSUMED;
//            }
//        });




        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);

        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;
        double screenSizeInches = Math.sqrt(widthInches * widthInches + heightInches * heightInches);

        if (screenSizeInches >= 8.0) {
            isLargeScreen = true;
            setContentView(R.layout.large_activity_categories_item_wise);
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_categories_item_wise);
        }

// 🔥 Root view lo (never null)
        View mainContent1 = findViewById(android.R.id.content);

        ViewCompat.setOnApplyWindowInsetsListener(mainContent1, (v, insets) -> {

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
        });


        all = findViewById(R.id.llAll);
        fromDate = findViewById(R.id.etFromDateCa);
        toDate = findViewById(R.id.etToDateCa);
        searchBtn = findViewById(R.id.btnSearchCa);
        itemWiseRepo= findViewById(R.id.rvItemWiseRepo);
        backReport= findViewById(R.id.imgBackReport);
        userSelected= findViewById(R.id.userSearchEditText);
        categoryWiseRepo= findViewById(R.id.rvCategoriesRepo);

        // ✅ Bidirectional date selection
        fromDate.setOnClickListener(v -> showDatePickerDialog(fromDate, toDate));
        toDate.setOnClickListener(v -> showDatePickerDialog(toDate, fromDate));


        backReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        searchBtn.setOnClickListener(v -> {

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String adminId = prefs.getString(KEY_ADMIN_ID, null);

            if (adminId == null) {
                Toast.makeText(this, "Admin ID not found", Toast.LENGTH_SHORT).show();
                return;
            }

            int parentId = Integer.parseInt(adminId);


            String from = fromDate.getText().toString().trim();
            String to = toDate.getText().toString().trim();

            DatabaseHelper dbHelper = new DatabaseHelper(CategoriesItemWiseActivity.this);
            List<ItemReport> reportList = dbHelper.getItemWiseReport(from, to, parentId);

            CategoryItemWiseRepoAdapter adapter = new CategoryItemWiseRepoAdapter(reportList);
            itemWiseRepo.setLayoutManager(new LinearLayoutManager(this));
            itemWiseRepo.setNestedScrollingEnabled(false);
            itemWiseRepo.setHasFixedSize(false); // important if height varies
            itemWiseRepo.setAdapter(adapter);
        });


        // ✅ Set today's date by default
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
        String today = sdf.format(Calendar.getInstance().getTime());
        fromDate.setText(today);
        toDate.setText(today);

        // ✅ Auto-trigger search for today’s date
        searchBtn.post(() -> searchBtn.performClick());


        all.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showUserAllDialog();
            }
        });

        categoryWiseRepo.setLayoutManager(new LinearLayoutManager(this));

        loadCategoryWiseData();
    }

    private void showDatePickerDialog(EditText targetEditText, EditText otherDateEditText) {
        final Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String selectedDate = String.format(java.util.Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    targetEditText.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());

        try {
            String otherDateStr = otherDateEditText.getText().toString().trim();
            if (!otherDateStr.isEmpty()) {
                Calendar otherCal = Calendar.getInstance();
                otherCal.setTime(sdf.parse(otherDateStr));

                // ✅ If editing "fromDate" — disable after "toDate"
                if (targetEditText.getId() == R.id.etFromDateCa) {
                    datePickerDialog.getDatePicker().setMaxDate(otherCal.getTimeInMillis());
                }
                // ✅ If editing "toDate" — disable before "fromDate"
                else if (targetEditText.getId() == R.id.etToDateCa) {
                    datePickerDialog.getDatePicker().setMinDate(otherCal.getTimeInMillis());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        datePickerDialog.show();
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
                userSelected.setText(selectedUser[0]);

                // Load filtered report
                String from = fromDate.getText().toString().trim();
                String to = toDate.getText().toString().trim();

                List<ItemReport> reportList = dbHelper.getItemWiseReportCashier(from, to, parentId, selectedUser[0]);

                CategoryItemWiseRepoAdapter adapter1 = new CategoryItemWiseRepoAdapter(reportList);
                itemWiseRepo.setLayoutManager(new LinearLayoutManager(this));
                itemWiseRepo.setAdapter(adapter1);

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


    private void loadCategoryWiseData() {
        DatabaseHelper db = new DatabaseHelper(this);
        List<CategoryReportModel> categoryData = db.getCategoryWiseData();

        // Adapter with click listener
        CategoryReportAdapter adapter = new CategoryReportAdapter(categoryData, categoryName -> {
            // ✅ Log clicked category
            Log.d("CATEGORY_CLICK", "Clicked Category: " + categoryName);

            // Get dates
            String from = fromDate.getText().toString().trim();
            String to = toDate.getText().toString().trim();

            // Get adminId
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            int parentId = Integer.parseInt(prefs.getString(KEY_ADMIN_ID, "0"));

            // Fetch items of that category
            List<ItemReport> itemList = db.getItemWiseReportByCategory(from, to, parentId, categoryName);

            // ✅ Log all items fetched for this category
            for (ItemReport item : itemList) {
                Log.d("CATEGORY_ITEMS", "Item: " + item.getName() + ", Qty: " + item.getQuantity() + ", Total: " + item.getTotalPrice());
            }

            // Set in itemWiseRepo
            CategoryItemWiseRepoAdapter itemAdapter = new CategoryItemWiseRepoAdapter(itemList);
            itemWiseRepo.setLayoutManager(new LinearLayoutManager(this));
            itemWiseRepo.setAdapter(itemAdapter);
        });

        categoryWiseRepo.setAdapter(adapter);
    }



}
