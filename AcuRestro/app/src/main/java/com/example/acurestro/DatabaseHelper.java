package com.example.acurestro;

import static com.example.acurestro.DatabaseContract.DataTable.COLUMN_CUSTOMER_MOBILE_NO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.acurestro.model.History;
import com.example.acurestro.model.Order;
import com.example.acurestro.model.OrderHistoryResponse;
import com.example.acurestro.model.Pending;
import com.example.acurestro.model.RecentOrderResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


//right Code
public class DatabaseHelper extends SQLiteOpenHelper {


    private static final String DATABASE_NAME = "AcuRestro.db";
    private static final int DATABASE_VERSION = 2; // ✅ Increased version


    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }


    // Table names
    private static final String TABLE_CUSTOMER = "Customer";
    // Columns for Customer table
    private static final String COLUMN_CUSTOMER_ID = "customer_id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_PHONE = "phone";
    // Create table Customer
    private static final String CREATE_TABLE_CUSTOMER = "CREATE TABLE " + TABLE_CUSTOMER + " (" +
            COLUMN_CUSTOMER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_NAME + " TEXT, " +
            COLUMN_PHONE + " TEXT UNIQUE" + ")";



    @Override
    public void onCreate(SQLiteDatabase db) {
        String SQL_CREATE_DATA_TABLE = "CREATE TABLE " + DatabaseContract.DataTable.TABLE_NAME + " (" +
                DatabaseContract.DataTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                DatabaseContract.DataTable.COLUMN_ORDERNO + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_BILLNO + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_TOKENNO + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_INVOICE_NO + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_DATE + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_PRODUCT + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_QUANTITY + " INTEGER, " +
                DatabaseContract.DataTable.COLUMN_RATE + " REAL, " +
                DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST + " REAL, " +
                COLUMN_CUSTOMER_MOBILE_NO + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_CASHIER_NAME + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_RUPEES_INWORDS + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_AMOUNT_INCLUDING_GST + " REAL, " +
                DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + " REAL, " +
                DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT + " REAL, " +
                DatabaseContract.DataTable.COLUMN_EXTRA4 + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_EXTRA5 + " TEXT);";

        db.execSQL(SQL_CREATE_DATA_TABLE);
        db.execSQL(CREATE_TABLE_CUSTOMER);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) { // ✅ If upgrading from v1 to v2
            db.execSQL("ALTER TABLE " + DatabaseContract.DataTable.TABLE_NAME + " ADD COLUMN " + DatabaseContract.DataTable.COLUMN_AMOUNT_INCLUDING_GST + " REAL;");
            db.execSQL("ALTER TABLE " + DatabaseContract.DataTable.TABLE_NAME + " ADD COLUMN " + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + " REAL;");
            db.execSQL("ALTER TABLE " + DatabaseContract.DataTable.TABLE_NAME + " ADD COLUMN " + DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT + " REAL;");
            db.execSQL("ALTER TABLE " + DatabaseContract.DataTable.TABLE_NAME + " ADD COLUMN " + DatabaseContract.DataTable.COLUMN_EXTRA4 + " TEXT;");
            db.execSQL("ALTER TABLE " + DatabaseContract.DataTable.TABLE_NAME + " ADD COLUMN " + DatabaseContract.DataTable.COLUMN_EXTRA5 + " TEXT;");


            db.execSQL(CREATE_TABLE_CUSTOMER);
        }
    }




    // ✅ Insert a new order into the database
    public boolean insertOrder(String orderNo, String billNo, String tokenNo, String invoiceNo,
                               String productName, int quantity, double rate,
                               double totalAmountWithoutGST, String customerMobileNo,
                               String paymentMode, String paymentStatus,
                               String cashierName, String rupeesInWords, double amtIncludeGst, double finalAmt, double settlementAmt) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DatabaseContract.DataTable.COLUMN_ORDERNO, orderNo);
        values.put(DatabaseContract.DataTable.COLUMN_BILLNO, billNo);
        values.put(DatabaseContract.DataTable.COLUMN_TOKENNO, tokenNo);
        values.put(DatabaseContract.DataTable.COLUMN_INVOICE_NO, invoiceNo);
        values.put(DatabaseContract.DataTable.COLUMN_DATE, getCurrentDateTime());
        values.put(DatabaseContract.DataTable.COLUMN_PRODUCT, productName);
        values.put(DatabaseContract.DataTable.COLUMN_QUANTITY, quantity);
        values.put(DatabaseContract.DataTable.COLUMN_RATE, rate);
        values.put(DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST, totalAmountWithoutGST);
        values.put(COLUMN_CUSTOMER_MOBILE_NO, customerMobileNo);
        values.put(DatabaseContract.DataTable.COLUMN_PAYMENT_MODE, paymentMode);
        values.put(DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS, paymentStatus);
        // ✅ Extra columns added at last
        values.put(DatabaseContract.DataTable.COLUMN_CASHIER_NAME,cashierName);
        values.put(DatabaseContract.DataTable.COLUMN_RUPEES_INWORDS, rupeesInWords);
        values.put(DatabaseContract.DataTable.COLUMN_AMOUNT_INCLUDING_GST, amtIncludeGst);
        values.put(DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT, finalAmt);
        values.put(DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT, settlementAmt);

        long result = db.insert(DatabaseContract.DataTable.TABLE_NAME, null, values);
        db.close();

        return result != -1;
    }

    // ✅ Get recent orders, displaying only the latest entry per order
    public List<RecentOrderResponse> getRecentOrders() {
        return getOrdersByStatus(null); // Fetch all orders
    }




    public List<RecentOrderResponse> getOrdersByStatus(String status) {
        List<RecentOrderResponse> orderList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT DISTINCT " +
                DatabaseContract.DataTable.COLUMN_ORDERNO + ", " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + ", " +
                "MAX(" + DatabaseContract.DataTable.COLUMN_DATE + ") AS " + DatabaseContract.DataTable.COLUMN_DATE +
                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                (status != null ? " WHERE " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = ?" : "") +
                " GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
                " ORDER BY " + DatabaseContract.DataTable.COLUMN_DATE + " DESC";

        Cursor cursor;
        if (status != null) {
            cursor = db.rawQuery(query, new String[]{status});
        } else {
            cursor = db.rawQuery(query, null);
        }

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    int orderNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_ORDERNO);
                    int paymentStatusIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS);
                    int dateIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_DATE);

                    String orderNo = orderNoIndex != -1 ? cursor.getString(orderNoIndex) : "N/A";
                    String paymentStatus = paymentStatusIndex != -1 ? cursor.getString(paymentStatusIndex) : "N/A";
                    String dateTime = dateIndex != -1 ? cursor.getString(dateIndex) : "N/A";

                    orderList.add(new RecentOrderResponse(orderNo, paymentStatus, dateTime));

                } while (cursor.moveToNext());
            }
            cursor.close();
        }

        db.close();
        return orderList;
    }




    // ✅ Get all orders for history (Fixed Date)
    public List<OrderHistoryResponse> getAllOrdersForHistory() {
        List<OrderHistoryResponse> orderList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT DISTINCT " +
                DatabaseContract.DataTable.COLUMN_ORDERNO + ", " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + ", " +
                DatabaseContract.DataTable.COLUMN_DATE +  // ✅ Fetch full date
                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " IN ('Paid', 'Pending')" +
                " GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
                " ORDER BY " + DatabaseContract.DataTable.COLUMN_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    String orderNo = cursor.getString(0);
                    String status = cursor.getString(1);
                    String date = cursor.getString(2); // ✅ Now full date will come

                    orderList.add(new OrderHistoryResponse(orderNo, status, date));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        return orderList;
    }




    public List<RecentOrderResponse> getTodaysOrders() {
        List<RecentOrderResponse> orderList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT DISTINCT " +
                DatabaseContract.DataTable.COLUMN_ORDERNO + ", " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + ", " +
                DatabaseContract.DataTable.COLUMN_DATE +
                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE strftime('%Y-%m-%d', " + DatabaseContract.DataTable.COLUMN_DATE + ") = strftime('%Y-%m-%d', 'now', 'localtime')" +
                " GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
                " ORDER BY " + DatabaseContract.DataTable.COLUMN_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String orderNo = cursor.getString(0);
                String paymentStatus = cursor.getString(1);
                String date = cursor.getString(2);
                orderList.add(new RecentOrderResponse(orderNo, paymentStatus, date));
            }
            cursor.close();
        }
        db.close();
        return orderList;
    }




    public List<Order> getOrdersByOrderNo(String orderNo) {
        List<Order> orderList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseContract.DataTable.TABLE_NAME + " WHERE " + DatabaseContract.DataTable.COLUMN_ORDERNO + " = ?", new String[]{orderNo});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int orderNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_ORDERNO);
                int billNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_BILLNO);
                int tokenNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_TOKENNO);
                int invoiceNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_INVOICE_NO);
                int dateIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_DATE);
                int productIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PRODUCT);
                int quantityIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_QUANTITY);
                int rateIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_RATE);
                int totalAmountIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST);
                int customerMobileIndex = cursor.getColumnIndex(COLUMN_CUSTOMER_MOBILE_NO);
                int paymentModeIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PAYMENT_MODE);
                int paymentStatusIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS);
                int orderCashierName= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CASHIER_NAME);
                int rupeesINwords= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_RUPEES_INWORDS);
                int includeGst= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_AMOUNT_INCLUDING_GST);
                int finalAmt= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT);
                int settlementAMT= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT);

                // **Handle -1 cases properly**
                String orderNoValue = orderNoIndex != -1 ? cursor.getString(orderNoIndex) : "N/A";
                String billNoValue = billNoIndex != -1 ? cursor.getString(billNoIndex) : "N/A";
                String tokenNoValue = tokenNoIndex != -1 ? cursor.getString(tokenNoIndex) : "N/A";
                String invoiceNoValue = invoiceNoIndex != -1 ? cursor.getString(invoiceNoIndex) : "N/A";
                String dateValue = dateIndex != -1 ? cursor.getString(dateIndex) : "N/A";
                String productValue = productIndex != -1 ? cursor.getString(productIndex) : "N/A";
                int quantityValue = quantityIndex != -1 ? cursor.getInt(quantityIndex) : 0;
                double rateValue = rateIndex != -1 ? cursor.getDouble(rateIndex) : 0.0;
                double totalAmountValue = totalAmountIndex != -1 ? cursor.getDouble(totalAmountIndex) : 0.0;
                String customerMobileValue = customerMobileIndex != -1 ? cursor.getString(customerMobileIndex) : "N/A";
                String paymentModeValue = paymentModeIndex != -1 ? cursor.getString(paymentModeIndex) : "N/A";
                String paymentStatusValue = paymentStatusIndex != -1 ? cursor.getString(paymentStatusIndex) : "N/A";
                String cashierNameValue = orderCashierName != -1 ? cursor.getString(orderCashierName) : "N/A";
                String rupeesInWordsValue = rupeesINwords != -1 ? cursor.getString(rupeesINwords) : "N/A";
                double amountIncludeGst = includeGst != -1 ? cursor.getDouble(includeGst) : 0.0;
                double finalAmnt = finalAmt != -1 ? cursor.getDouble(finalAmt) : 0.0;
                double settleValue = settlementAMT != -1 ? cursor.getDouble(settlementAMT) : 0.0;


                // **Create Order Object**
                Order order = new Order(orderNoValue, billNoValue, tokenNoValue, invoiceNoValue, dateValue, productValue,
                        quantityValue, rateValue, totalAmountValue, customerMobileValue, paymentModeValue, paymentStatusValue, cashierNameValue,rupeesInWordsValue, amountIncludeGst,finalAmnt,settleValue);

                orderList.add(order);
            }
            cursor.close();
        }
        db.close();
        return orderList;
    }




    public List<History> getOrdersByOrderNoInOrderHistory(String orderNo) {
        List<History> historyList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE " + DatabaseContract.DataTable.COLUMN_ORDERNO + " = ?", new String[]{orderNo});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int orderNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_ORDERNO);
                int billNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_BILLNO);
                int tokenNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_TOKENNO);
                int invoiceNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_INVOICE_NO);
                int dateIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_DATE);
                int productIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PRODUCT);
                int quantityIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_QUANTITY);
                int rateIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_RATE);
                int totalAmountIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST);
                int customerMobileIndex = cursor.getColumnIndex(COLUMN_CUSTOMER_MOBILE_NO);
                int paymentModeIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PAYMENT_MODE);
                int paymentStatusIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS);
                int cashierNameIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CASHIER_NAME);
                int rupeesInWordsIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_RUPEES_INWORDS);
                int includeGstIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_AMOUNT_INCLUDING_GST);
                int finalAmtIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT);
                int settlementAmtIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT);

                // **Handle -1 cases properly**
                String orderNoValue = orderNoIndex != -1 ? cursor.getString(orderNoIndex) : "N/A";
                String billNoValue = billNoIndex != -1 ? cursor.getString(billNoIndex) : "N/A";
                String tokenNoValue = tokenNoIndex != -1 ? cursor.getString(tokenNoIndex) : "N/A";
                String invoiceNoValue = invoiceNoIndex != -1 ? cursor.getString(invoiceNoIndex) : "N/A";
                String dateValue = dateIndex != -1 ? cursor.getString(dateIndex) : "N/A";
                String productValue = productIndex != -1 ? cursor.getString(productIndex) : "N/A";
                int quantityValue = quantityIndex != -1 ? cursor.getInt(quantityIndex) : 0;
                double rateValue = rateIndex != -1 ? cursor.getDouble(rateIndex) : 0.0;
                double totalAmountValue = totalAmountIndex != -1 ? cursor.getDouble(totalAmountIndex) : 0.0;
                String customerMobileValue = customerMobileIndex != -1 ? cursor.getString(customerMobileIndex) : "N/A";
                String paymentModeValue = paymentModeIndex != -1 ? cursor.getString(paymentModeIndex) : "N/A";
                String paymentStatusValue = paymentStatusIndex != -1 ? cursor.getString(paymentStatusIndex) : "N/A";
                String cashierNameValue = cashierNameIndex != -1 ? cursor.getString(cashierNameIndex) : "N/A";
                String rupeesInWordsValue = rupeesInWordsIndex != -1 ? cursor.getString(rupeesInWordsIndex) : "N/A";
                double amountIncludeGst = includeGstIndex != -1 ? cursor.getDouble(includeGstIndex) : 0.0;
                double finalAmountValue = finalAmtIndex != -1 ? cursor.getDouble(finalAmtIndex) : 0.0;
                double settlementAmountValue = settlementAmtIndex != -1 ? cursor.getDouble(settlementAmtIndex) : 0.0;

                // **Create History Object**
                History history = new History(orderNoValue, billNoValue, tokenNoValue, invoiceNoValue, dateValue, productValue,
                        quantityValue, rateValue, totalAmountValue, customerMobileValue, paymentModeValue, paymentStatusValue,
                        cashierNameValue, rupeesInWordsValue, amountIncludeGst, finalAmountValue, settlementAmountValue);

                historyList.add(history);
            }
            cursor.close();
        }
        db.close();
        return historyList;
    }




    public List<Pending> getOrdersByOrderNoInPendingStatus(String orderNo) {
        List<Pending> pendingList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseContract.DataTable.TABLE_NAME +
                        " WHERE " + DatabaseContract.DataTable.COLUMN_ORDERNO + " = ? AND " +
                        DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = ?",
                new String[]{orderNo, "Pending"});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int orderNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_ORDERNO);
                int billNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_BILLNO);
                int tokenNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_TOKENNO);
                int invoiceNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_INVOICE_NO);
                int dateIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_DATE);
                int productIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PRODUCT);
                int quantityIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_QUANTITY);
                int rateIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_RATE);
                int totalAmountIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST);
                int customerMobileIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_MOBILE_NO);
                int paymentModeIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PAYMENT_MODE);
                int paymentStatusIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS);
                int cashierNameIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CASHIER_NAME);
                int rupeesInWordsIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_RUPEES_INWORDS);
                int includeGstIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_AMOUNT_INCLUDING_GST);
                int finalAmtIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT);
                int settlementAmtIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT);

                // **Handle -1 cases properly**
                String orderNoValue = orderNoIndex != -1 ? cursor.getString(orderNoIndex) : "N/A";
                String billNoValue = billNoIndex != -1 ? cursor.getString(billNoIndex) : "N/A";
                String tokenNoValue = tokenNoIndex != -1 ? cursor.getString(tokenNoIndex) : "N/A";
                String invoiceNoValue = invoiceNoIndex != -1 ? cursor.getString(invoiceNoIndex) : "N/A";
                String dateValue = dateIndex != -1 ? cursor.getString(dateIndex) : "N/A";
                String productValue = productIndex != -1 ? cursor.getString(productIndex) : "N/A";
                int quantityValue = quantityIndex != -1 ? cursor.getInt(quantityIndex) : 0;
                double rateValue = rateIndex != -1 ? cursor.getDouble(rateIndex) : 0.0;
                double totalAmountValue = totalAmountIndex != -1 ? cursor.getDouble(totalAmountIndex) : 0.0;
                String customerMobileValue = customerMobileIndex != -1 ? cursor.getString(customerMobileIndex) : "N/A";
                String paymentModeValue = paymentModeIndex != -1 ? cursor.getString(paymentModeIndex) : "N/A";
                String paymentStatusValue = paymentStatusIndex != -1 ? cursor.getString(paymentStatusIndex) : "N/A";
                String cashierNameValue = cashierNameIndex != -1 ? cursor.getString(cashierNameIndex) : "N/A";
                String rupeesInWordsValue = rupeesInWordsIndex != -1 ? cursor.getString(rupeesInWordsIndex) : "N/A";
                double amountIncludeGst = includeGstIndex != -1 ? cursor.getDouble(includeGstIndex) : 0.0;
                double finalAmountValue = finalAmtIndex != -1 ? cursor.getDouble(finalAmtIndex) : 0.0;
                double settlementAmountValue = settlementAmtIndex != -1 ? cursor.getDouble(settlementAmtIndex) : 0.0;

                // **Create Pending Object**
                Pending pendingOrder = new Pending(orderNoValue, billNoValue, tokenNoValue, invoiceNoValue, dateValue, productValue,
                        quantityValue, rateValue, totalAmountValue, customerMobileValue, paymentModeValue, paymentStatusValue,
                        cashierNameValue, rupeesInWordsValue, amountIncludeGst, finalAmountValue, settlementAmountValue);

                pendingList.add(pendingOrder);
            }
            cursor.close();
        }
        db.close();
        return pendingList;
    }




    // ✅ Get current date-time
    private String getCurrentDateTime() {
        return java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());
    }




    public void insertCustomer(String name, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_PHONE, phone);

        long result = db.insert(TABLE_CUSTOMER, null, values);
        if (result == -1) {
            Log.e("DB_ERROR", "Failed to insert customer");
        } else {
            Log.d("DB_SUCCESS", "Customer inserted successfully");
        }
        db.close();
    }



    public List<String[]> getFilteredCustomers(String phoneStart) {
        List<String[]> customers = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT name, phone FROM " + TABLE_CUSTOMER + " WHERE phone LIKE ? ORDER BY phone ASC",
                new String[]{phoneStart + "%"});

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0);
                String phone = cursor.getString(1);
                customers.add(new String[]{name, phone});
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return customers;
    }




    public void deletePendingOrder(String orderNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("AcuRestro", "order_no = ? AND payment_status = ?", new String[]{orderNo, "Pending"});
        db.close();
    }


}
