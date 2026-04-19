package com.example.acurestro.UI;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.acurestro.DatabaseHelper;
import com.example.acurestro.R;

import java.text.DateFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class ReportActivity extends AppCompatActivity {
    private EditText etFromDate, etToDate;
    private TextView totalTicket, totalAmount, baseAmount, sgst, cgst, upi, card, cash;
    private Button search, printReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        etFromDate = findViewById(R.id.etFromDate);
        etToDate = findViewById(R.id.etToDate);
        search = findViewById(R.id.btnSearch);
        printReport = findViewById(R.id.btnPrintReport);
        totalTicket = findViewById(R.id.tvTotalTicket);
        totalAmount = findViewById(R.id.tvTotalAmount);
        baseAmount = findViewById(R.id.tvBaseAmount);
        sgst = findViewById(R.id.tvSGST);
        cgst = findViewById(R.id.tvCGST);
        upi = findViewById(R.id.tvUPI);
        card = findViewById(R.id.tvCard);
        cash = findViewById(R.id.tvCash);

        etFromDate.setOnClickListener(v -> showDatePickerDialog(etFromDate));
        etToDate.setOnClickListener(v -> showDatePickerDialog(etToDate));

        search.setOnClickListener(v -> {
            String fromDate = etFromDate.getText().toString().trim();
            String toDate = etToDate.getText().toString().trim();

            if (!fromDate.isEmpty() && !toDate.isEmpty()) {
                fetchOrdersDataViaDate(fromDate, toDate);
            }
        });

        fetchPaidOrdersData();
    }

    private void showDatePickerDialog(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, (month + 1), year);
            editText.setText(selectedDate);
        },
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void fetchPaidOrdersData() {
        SQLiteDatabase db = new DatabaseHelper(this).getReadableDatabase();

        String query = "SELECT order_no, SUM(including_gst) as total_price, SUM(total_amount_without_gst) as base_price, payment_mode " +
                "FROM AcuRestro WHERE payment_status='Paid' GROUP BY order_no, payment_mode";
        Cursor cursor = db.rawQuery(query, null);

        int totalPaidOrders = 0;
        double totalPaidAmount = 0;
        double totalBaseAmount = 0;
        double upiTotal = 0, cardTotal = 0, cashTotal = 0;
        Set<String> uniqueOrders = new HashSet<>();

        if (cursor.moveToFirst()) {
            do {
                String orderNo = cursor.getString(cursor.getColumnIndexOrThrow("order_no"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("total_price"));
                double basePrice = cursor.getDouble(cursor.getColumnIndexOrThrow("base_price"));
                String paymentMode = cursor.getString(cursor.getColumnIndexOrThrow("payment_mode"));

                if (uniqueOrders.add(orderNo)) {
                    totalPaidOrders++;
                }

                totalPaidAmount += price;
                totalBaseAmount += basePrice;

                switch (paymentMode) {
                    case "UPI":
                        upiTotal += price;
                        break;
                    case "Card":
                        cardTotal += price;
                        break;
                    case "Cash":
                        cashTotal += price;
                        break;
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        // UI update
        totalTicket.setText(String.valueOf(totalPaidOrders));
        totalAmount.setText(String.format(Locale.getDefault(), "%.2f", totalPaidAmount));
        baseAmount.setText(String.format(Locale.getDefault(), "%.2f", totalBaseAmount));
        upi.setText(String.format(Locale.getDefault(), "%.2f", upiTotal));
        card.setText(String.format(Locale.getDefault(), "%.2f", cardTotal));
        cash.setText(String.format(Locale.getDefault(), "%.2f", cashTotal));
    }


    private void fetchOrdersDataViaDate(String fromDate, String toDate) {
        SQLiteDatabase db = new DatabaseHelper(this).getReadableDatabase();

        try {
            // Convert input date format to match SQLite format
            String formattedFromDate = convertDateFormat(fromDate, true);  // 12:00:00 AM
            String formattedToDate = convertDateFormat(toDate, false);     // 11:59:59 PM

            Log.d("DB_DEBUG", "Formatted From Date: " + formattedFromDate);
            Log.d("DB_DEBUG", "Formatted To Date: " + formattedToDate);

            String query = "SELECT order_no, SUM(including_gst) AS total_price, " +
                    "SUM(total_amount_without_gst) AS base_price, payment_mode " +
                    "FROM AcuRestro " +
                    "WHERE payment_status = 'Paid' " +
                    "AND order_date BETWEEN ? AND ? " +
                    "GROUP BY order_no, payment_mode";

            Cursor cursor = db.rawQuery(query, new String[]{formattedFromDate, formattedToDate});

            int totalPaidOrders = 0;
            double totalPaidAmount = 0;
            double totalBaseAmount = 0;
            double upiTotal = 0, cardTotal = 0, cashTotal = 0;
            Set<String> uniqueOrders = new HashSet<>();

            if (cursor.moveToFirst()) {
                do {
                    String orderNo = cursor.getString(cursor.getColumnIndexOrThrow("order_no"));
                    double price = cursor.getDouble(cursor.getColumnIndexOrThrow("total_price"));
                    double basePrice = cursor.getDouble(cursor.getColumnIndexOrThrow("base_price"));
                    String paymentMode = cursor.getString(cursor.getColumnIndexOrThrow("payment_mode"));

                    if (uniqueOrders.add(orderNo)) {
                        totalPaidOrders++;
                    }

                    totalPaidAmount += price;
                    totalBaseAmount += basePrice;

                    switch (paymentMode) {
                        case "UPI":
                            upiTotal += price;
                            break;
                        case "Card":
                            cardTotal += price;
                            break;
                        case "Cash":
                            cashTotal += price;
                            break;
                    }
                } while (cursor.moveToNext());

                // UI update
                totalTicket.setText(String.valueOf(totalPaidOrders));
                totalAmount.setText(String.format(Locale.getDefault(), "%.2f", totalPaidAmount));
                baseAmount.setText(String.format(Locale.getDefault(), "%.2f", totalBaseAmount));
                upi.setText(String.format(Locale.getDefault(), "%.2f", upiTotal));
                card.setText(String.format(Locale.getDefault(), "%.2f", cardTotal));
                cash.setText(String.format(Locale.getDefault(), "%.2f", cashTotal));

                Toast.makeText(this, "✅ " + totalPaidOrders + " Orders Found!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "❌ No records found!", Toast.LENGTH_SHORT).show();
            }

            cursor.close();
            db.close();

        } catch (ParseException e) {
            Log.e("DB_DEBUG", "❌ Date parsing error: " + e.getMessage());
        }
    }



    private String convertDateFormat(String inputDate, boolean isFromDate) throws ParseException {
        SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH); // Example: 06/03/2025
        SimpleDateFormat outputFormat = new SimpleDateFormat("d MMM yyyy hh:mm:ss a", Locale.ENGLISH);

        outputFormat.setDateFormatSymbols(new DateFormatSymbols() {{
            setAmPmStrings(new String[]{"am", "pm"}); // Force lowercase AM/PM
        }});

        Date date = inputFormat.parse(inputDate); // Parse input date
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        // Set time based on whether it's fromDate or toDate
        if (isFromDate) {
            calendar.set(Calendar.HOUR_OF_DAY, 0); // 12:00:00 AM
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
        } else {
            calendar.set(Calendar.HOUR_OF_DAY, 23); // 11:59:59 PM
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
        }

        return outputFormat.format(calendar.getTime()); // Convert to required format
    }
}
