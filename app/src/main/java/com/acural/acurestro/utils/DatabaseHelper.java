package com.acural.acurestro.utils;

import static com.acural.acurestro.utils.DatabaseContract.DataTable.COLUMN_CATEGORY_OF_PRODUCT;
import static com.acural.acurestro.utils.DatabaseContract.DataTable.COLUMN_CUSTOMER_MOBILE_NO;
import static com.acural.acurestro.utils.DatabaseContract.DataTable.COLUMN_DATE;
import static com.acural.acurestro.utils.DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT;
import static com.acural.acurestro.utils.DatabaseContract.DataTable.COLUMN_ORDERNO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.acural.acurestro.adminModel.CategoryReportModel;
import com.acural.acurestro.adminModel.ItemReport;
import com.acural.acurestro.adminModel.ItemReports;
import com.acural.acurestro.model.History;
import com.acural.acurestro.model.Order;
import com.acural.acurestro.model.OrderHistoryResponse;
import com.acural.acurestro.model.Pending;
import com.acural.acurestro.model.RecentOrderResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
    private static final String COLUMN_CUSTOMER_ADDRESS = "address";
    private static final String COLUMN_CUSTOMER_EMAILID = "email";
    private static final String COLUMN_CUSTOMER_BIRTHDATE = "birth_DATE";
    private static final String COLUMN_CUSTOMER_ANNIVERSARY = "anniversary_date";
    private static final String COLUMN_CUSTOMER_NOTE = "note";


    // Create table Customer
    private static final String CREATE_TABLE_CUSTOMER = "CREATE TABLE " + TABLE_CUSTOMER + " (" +
            COLUMN_CUSTOMER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_NAME + " TEXT, " +
            COLUMN_CUSTOMER_ADDRESS + " TEXT, " +
            COLUMN_CUSTOMER_EMAILID + " TEXT, " +
            COLUMN_CUSTOMER_BIRTHDATE + " TEXT, " +
            COLUMN_CUSTOMER_ANNIVERSARY + " TEXT, " +
            COLUMN_CUSTOMER_NOTE + " TEXT, " +
            COLUMN_PHONE + " TEXT UNIQUE" + ")";



    @Override
    public void onCreate(SQLiteDatabase db) {
        String SQL_CREATE_DATA_TABLE = "CREATE TABLE " + DatabaseContract.DataTable.TABLE_NAME + " (" +
                DatabaseContract.DataTable._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ORDERNO + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_BILLNO + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_TOKENNO + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_INVOICE_NO + " TEXT, " +
                COLUMN_DATE + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_PRODUCT + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_PRODUCT_ID + " INTEGER, " +
                COLUMN_CATEGORY_OF_PRODUCT + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_QUANTITY + " INTEGER, " +
                DatabaseContract.DataTable.COLUMN_RATE + " REAL, " +
                DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST + " REAL, " +
                COLUMN_CUSTOMER_MOBILE_NO + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_CASHIER_NAME + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_RUPEES_INWORDS + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_AMOUNT_INCLUDING_GST + " REAL, " +
                COLUMN_FINAL_AMOUNT + " REAL, " +
                DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT + " REAL, " +
                DatabaseContract.DataTable.COLUMN_SYNC_STATUS + " INTEGER, " +
                DatabaseContract.DataTable.COLUMN_CANCEL_FLAG + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_USER_ID + " INTEGER, " +
                DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " INTEGER, " +
                DatabaseContract.DataTable.COLUMN_USER_NAME + " INTEGER, " +
                DatabaseContract.DataTable.COLUMN_OUTLET_ID + " INTEGER, " +

                DatabaseContract.DataTable.COLUMN_CUSTOMER_ADDRESS + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_CUSTOMER_Email + " TEXT, " +
                DatabaseContract.DataTable.COLUMN_CUSTOMER_Birthday + " INTEGER, " +
                DatabaseContract.DataTable.COLUMN_CUSTOMER_Anniversary + " INTEGER, " +
                DatabaseContract.DataTable.COLUMN_CUSTOMER_Notes + " TEXT, " +


                DatabaseContract.DataTable.COLUMN_CUSTOMER_NAME + " TEXT);";

        db.execSQL(SQL_CREATE_DATA_TABLE);
        db.execSQL(CREATE_TABLE_CUSTOMER);
    }



    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) { // ✅ If upgrading from v1 to v2
            db.execSQL("ALTER TABLE " + DatabaseContract.DataTable.TABLE_NAME + " ADD COLUMN " + DatabaseContract.DataTable.COLUMN_AMOUNT_INCLUDING_GST + " REAL;");
            db.execSQL("ALTER TABLE " + DatabaseContract.DataTable.TABLE_NAME + " ADD COLUMN " + COLUMN_FINAL_AMOUNT + " REAL;");
            db.execSQL("ALTER TABLE " + DatabaseContract.DataTable.TABLE_NAME + " ADD COLUMN " + DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT + " REAL;");
            db.execSQL("ALTER TABLE " + DatabaseContract.DataTable.TABLE_NAME + " ADD COLUMN " + DatabaseContract.DataTable.COLUMN_SYNC_STATUS + " INTEGER;");
            db.execSQL("ALTER TABLE " + DatabaseContract.DataTable.TABLE_NAME + " ADD COLUMN " + DatabaseContract.DataTable.COLUMN_CUSTOMER_NAME + " TEXT;");


            db.execSQL(CREATE_TABLE_CUSTOMER);
        }
    }




    // ✅ Insert a new order into the database
    public boolean insertOrder(String orderNo, String billNo, String tokenNo, String invoiceNo,
                               String productName, double quantity, double rate,
                               double totalAmountWithoutGST, String customerMobileNo,
                               String paymentMode, String paymentStatus,
                               String cashierName, String rupeesInWords, double amtIncludeGst, double finalAmt,
                               double settlementAmt, int syncStatus, String customerName, int userId, int userParendId,
                               String userName, String categoryName, int outletID, int productId, String customerAddress,
                               String customerEmail, String customerBirthDate, String customerAnniversary, String customerNotes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_ORDERNO, orderNo);
        values.put(DatabaseContract.DataTable.COLUMN_BILLNO, billNo);
        values.put(DatabaseContract.DataTable.COLUMN_TOKENNO, tokenNo);
        values.put(DatabaseContract.DataTable.COLUMN_INVOICE_NO, invoiceNo);
        values.put(COLUMN_DATE, getCurrentDateTime());
        values.put(DatabaseContract.DataTable.COLUMN_PRODUCT, productName);
        values.put(DatabaseContract.DataTable.COLUMN_PRODUCT_ID, productId);
        values.put(COLUMN_CATEGORY_OF_PRODUCT, categoryName);
        values.put(DatabaseContract.DataTable.COLUMN_QUANTITY, quantity);
        values.put(DatabaseContract.DataTable.COLUMN_RATE, rate);
        values.put(DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST, totalAmountWithoutGST);
        values.put(COLUMN_CUSTOMER_MOBILE_NO, customerMobileNo);
        values.put(DatabaseContract.DataTable.COLUMN_PAYMENT_MODE, paymentMode);
        values.put(DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS, paymentStatus);
        values.put(DatabaseContract.DataTable.COLUMN_CASHIER_NAME,cashierName);
        values.put(DatabaseContract.DataTable.COLUMN_RUPEES_INWORDS, rupeesInWords);
        values.put(DatabaseContract.DataTable.COLUMN_AMOUNT_INCLUDING_GST, amtIncludeGst);
        values.put(COLUMN_FINAL_AMOUNT, finalAmt);
        values.put(DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT, settlementAmt);
        values.put(DatabaseContract.DataTable.COLUMN_SYNC_STATUS, syncStatus);
        values.put(DatabaseContract.DataTable.COLUMN_CUSTOMER_NAME, customerName);
        values.put(DatabaseContract.DataTable.COLUMN_USER_ID, userId);
        values.put(DatabaseContract.DataTable.COLUMN_USER_PARENT_ID, userParendId);
        values.put(DatabaseContract.DataTable.COLUMN_USER_NAME, userName);
        values.put(DatabaseContract.DataTable.COLUMN_OUTLET_ID, outletID);

        values.put(DatabaseContract.DataTable.COLUMN_CUSTOMER_ADDRESS, customerAddress);
        values.put(DatabaseContract.DataTable.COLUMN_CUSTOMER_Email, customerEmail);

        values.put(DatabaseContract.DataTable.COLUMN_CUSTOMER_Birthday,
                convertToYMD(customerBirthDate)
        );


        values.put(DatabaseContract.DataTable.COLUMN_CUSTOMER_Anniversary,
                convertToYMD(customerAnniversary)
        );


        values.put(DatabaseContract.DataTable.COLUMN_CUSTOMER_Notes, customerNotes);

        long result = db.insert(DatabaseContract.DataTable.TABLE_NAME, null, values);
        db.close();

        return result != -1;
    }

    // ✅ Get recent orders, displaying only the latest entry per order
    public List<RecentOrderResponse> getRecentOrders(int userId) {
        return getOrdersByStatus(null, userId); // Fetch all orders of this user
    }





  /*  public List<RecentOrderResponse> getOrdersByStatus(String status, int userId) {
        List<RecentOrderResponse> orderList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT DISTINCT " +
                COLUMN_ORDERNO + ", " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + ", " +
                "MAX(" + COLUMN_DATE + ") AS " + COLUMN_DATE +
                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE " + DatabaseContract.DataTable.COLUMN_USER_ID + " = ?" +
                (status != null ? " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = ?" : "") +
                " GROUP BY " + COLUMN_ORDERNO +
                " ORDER BY " + COLUMN_DATE + " DESC";

        Cursor cursor;
        if (status != null) {
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId), status});
        } else {
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        }

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    String orderNo = cursor.getString(0);
                    String paymentStatus = cursor.getString(1);
                    String dateTime = cursor.getString(2);

                    orderList.add(new RecentOrderResponse(orderNo, paymentStatus, dateTime));

                } while (cursor.moveToNext());
            }
            cursor.close();
        }

        db.close();
        return orderList;
    }*/
  public List<RecentOrderResponse>  getOrdersByStatus(String status, int userId) {

      List<RecentOrderResponse> orderList = new ArrayList<>();
      SQLiteDatabase db = this.getReadableDatabase();

      // Base Query
      String query =
              "SELECT " +
                      "DISTINCT " + COLUMN_ORDERNO + ", " +
                      DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + ", " +
                      "MAX(" + COLUMN_DATE + ") AS " + COLUMN_DATE +
                      " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                      " WHERE " + DatabaseContract.DataTable.COLUMN_USER_ID + " = ? ";

      // Add status filter only if status is not null or empty
      List<String> args = new ArrayList<>();
      args.add(String.valueOf(userId));

      if (status != null && !status.trim().isEmpty()) {
          query += " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = ? ";
          args.add(status);
      }

      // Group and Order
      query += " GROUP BY " + COLUMN_ORDERNO +
              " ORDER BY " + COLUMN_DATE + " DESC";

      Cursor cursor = db.rawQuery(query, args.toArray(new String[0]));

      if (cursor != null) {
          while (cursor.moveToNext()) {

              String orderNo = cursor.getString(0);
              String paymentStatus = cursor.getString(1);
              String dateTime = cursor.getString(2);

              orderList.add(new RecentOrderResponse(orderNo, paymentStatus, dateTime));
          }
          cursor.close();
      }

      db.close();
      return orderList;
  }






    // ✅ Get all orders for history (Fixed Date)
    public List<OrderHistoryResponse> getAllOrdersForHistory(int userId) {
        List<OrderHistoryResponse> orderList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT DISTINCT " +
                COLUMN_ORDERNO + ", " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + ", " +
                COLUMN_DATE +
                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " IN ('Paid', 'Pending', 'Cancelled')" +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_ID + " = ?" +
                " GROUP BY " + COLUMN_ORDERNO +
                " ORDER BY " + COLUMN_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String orderNo = cursor.getString(0);
                String status = cursor.getString(1);
                String date = cursor.getString(2);

                orderList.add(new OrderHistoryResponse(orderNo, status, date));
            }
            cursor.close();
        }
        db.close();
        return orderList;
    }

    public void updateOrderStatus1(String orderNo, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS, newStatus);

        db.update(DatabaseContract.DataTable.TABLE_NAME,
                values,
                COLUMN_ORDERNO + "=?",
                new String[]{orderNo});

        db.close();
    }






    public List<RecentOrderResponse> getTodaysOrders() {
        List<RecentOrderResponse> orderList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT DISTINCT " +
                COLUMN_ORDERNO + ", " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + ", " +
                COLUMN_DATE +
                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE strftime('%Y-%m-%d', " + COLUMN_DATE + ") = strftime('%Y-%m-%d', 'now', 'localtime')" +
                " GROUP BY " + COLUMN_ORDERNO +
                " ORDER BY " + COLUMN_DATE + " DESC";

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
        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseContract.DataTable.TABLE_NAME + " WHERE " + COLUMN_ORDERNO + " = ?", new String[]{orderNo});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int orderNoIndex = cursor.getColumnIndex(COLUMN_ORDERNO);
                int billNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_BILLNO);
                int tokenNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_TOKENNO);
                int invoiceNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_INVOICE_NO);
                int dateIndex = cursor.getColumnIndex(COLUMN_DATE);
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
                int finalAmt= cursor.getColumnIndex(COLUMN_FINAL_AMOUNT);
                int settlementAMT= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT);
                int customerName= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_NAME);

                int customer_EMAILID= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_Email);
                int customer_Address= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_ADDRESS);
                int customer_Notes= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_Notes);
                int customer_bday= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_Birthday);
                int customer_anni= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_Anniversary);


                int customer_productID= cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PRODUCT_ID);

                // **Handle -1 cases properly**
                String orderNoValue = orderNoIndex != -1 ? cursor.getString(orderNoIndex) : "N/A";
                String billNoValue = billNoIndex != -1 ? cursor.getString(billNoIndex) : "N/A";
                String tokenNoValue = tokenNoIndex != -1 ? cursor.getString(tokenNoIndex) : "N/A";
                String invoiceNoValue = invoiceNoIndex != -1 ? cursor.getString(invoiceNoIndex) : "N/A";
                String dateValue = dateIndex != -1 ? cursor.getString(dateIndex) : "N/A";
                String productValue = productIndex != -1 ? cursor.getString(productIndex) : "N/A";
                double  quantityValue = quantityIndex != -1 ? cursor.getDouble(quantityIndex) : 0.0;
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
                String custmName= customerName != -1 ? cursor.getString(customerName) : "N/A";

                String custmEmail= customer_EMAILID != -1 ? cursor.getString(customer_EMAILID) : "N/A";
                String custmAddress= customer_Address != -1 ? cursor.getString(customer_Address) : "N/A";
                String custmNotes= customer_Notes != -1 ? cursor.getString(customer_Notes) : "N/A";
                String custmBday= customer_bday != -1 ? cursor.getString(customer_bday) : "N/A";
                String custmAnniversary= customer_anni != -1 ? cursor.getString(customer_anni) : "N/A";

                int productID= customer_productID != -1 ? cursor.getInt(customerName) : 0;


                // After creating Order object
                Order order = new Order(orderNoValue, billNoValue, tokenNoValue, invoiceNoValue, dateValue, productValue,
                        quantityValue, rateValue, totalAmountValue, customerMobileValue, paymentModeValue, paymentStatusValue,
                        cashierNameValue, rupeesInWordsValue, amountIncludeGst, finalAmnt, settleValue, custmName, custmEmail, custmAddress, custmNotes,
                        custmBday, custmAnniversary,productID);

                // ✅ Handle cancel_flag
                int cancelFlagIndex = cursor.getColumnIndex("cancel_flag");
                if (cancelFlagIndex != -1) {
                    String cancelFlag = cursor.getString(cancelFlagIndex);
                    if ("0".equals(cancelFlag) || "1".equals(cancelFlag)) {
                        order.setMarkedCancelled(true);  // 🔴 Show red in UI
                    } else {
                        order.setMarkedCancelled(false); // ⚪ Show white
                    }
                } else {
                    order.setMarkedCancelled(false);
                }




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
                " WHERE " + COLUMN_ORDERNO + " = ?", new String[]{orderNo});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int orderNoIndex = cursor.getColumnIndex(COLUMN_ORDERNO);
                int billNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_BILLNO);
                int tokenNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_TOKENNO);
                int invoiceNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_INVOICE_NO);
                int dateIndex = cursor.getColumnIndex(COLUMN_DATE);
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
                int finalAmtIndex = cursor.getColumnIndex(COLUMN_FINAL_AMOUNT);
                int settlementAmtIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT);

                // **Handle -1 cases properly**
                String orderNoValue = orderNoIndex != -1 ? cursor.getString(orderNoIndex) : "N/A";
                String billNoValue = billNoIndex != -1 ? cursor.getString(billNoIndex) : "N/A";
                String tokenNoValue = tokenNoIndex != -1 ? cursor.getString(tokenNoIndex) : "N/A";
                String invoiceNoValue = invoiceNoIndex != -1 ? cursor.getString(invoiceNoIndex) : "N/A";
                String dateValue = dateIndex != -1 ? cursor.getString(dateIndex) : "N/A";
                String productValue = productIndex != -1 ? cursor.getString(productIndex) : "N/A";
                double quantityValue = quantityIndex != -1 ? cursor.getDouble(quantityIndex) : 0.0;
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
                        " WHERE " + COLUMN_ORDERNO + " = ? AND " +
                        DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = ?",
                new String[]{orderNo, "Pending"});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int productIdIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PRODUCT_ID); // ✅ NEW
                int orderNoIndex = cursor.getColumnIndex(COLUMN_ORDERNO);
                int billNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_BILLNO);
                int tokenNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_TOKENNO);
                int invoiceNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_INVOICE_NO);
                int dateIndex = cursor.getColumnIndex(COLUMN_DATE);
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
                int finalAmtIndex = cursor.getColumnIndex(COLUMN_FINAL_AMOUNT);
                int settlementAmtIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT);

                // **Handle -1 cases properly**
                int productIdValue = productIdIndex != -1 ? cursor.getInt(productIdIndex) : 0;
                String orderNoValue = orderNoIndex != -1 ? cursor.getString(orderNoIndex) : "N/A";
                String billNoValue = billNoIndex != -1 ? cursor.getString(billNoIndex) : "N/A";
                String tokenNoValue = tokenNoIndex != -1 ? cursor.getString(tokenNoIndex) : "N/A";
                String invoiceNoValue = invoiceNoIndex != -1 ? cursor.getString(invoiceNoIndex) : "N/A";
                String dateValue = dateIndex != -1 ? cursor.getString(dateIndex) : "N/A";
                String productValue = productIndex != -1 ? cursor.getString(productIndex) : "N/A";
                double quantityValue = quantityIndex != -1 ? cursor.getDouble(quantityIndex) : 0.0;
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
                Pending pendingOrder = new Pending(productIdValue, orderNoValue, billNoValue, tokenNoValue, invoiceNoValue, dateValue, productValue,
                        quantityValue, rateValue, totalAmountValue, customerMobileValue, paymentModeValue, paymentStatusValue,
                        cashierNameValue, rupeesInWordsValue, amountIncludeGst, finalAmountValue, settlementAmountValue);

                pendingList.add(pendingOrder);
            }
            cursor.close();
        }
        db.close();
        return pendingList;
    }

    private String getCurrentDateOnly() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(new Date());
    }


    private String convertToYMD(String inputDate) {
        if (inputDate == null || inputDate.trim().isEmpty()) {
            return null;   // ❌ return today's date mat karo!
        }

        try {
            SimpleDateFormat from = new SimpleDateFormat("dd-MM-yyyy");
            SimpleDateFormat to = new SimpleDateFormat("yyyy-MM-dd");
            return to.format(from.parse(inputDate));
        } catch (Exception e) {
            return null;   // ❌ invalid → null return
        }
    }



    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new Date());
    }


    public void insertCustomer(String name, String phone, String address, String email,
                               String birthDate, String anniversary, String note) {

        Log.d("DB_INSERT_VALUES",
                "\nName: " + name +
                        "\nPhone: " + phone +
                        "\nAddress: " + address +
                        "\nEmail: " + email +
                        "\nBirthDate: " + birthDate +
                        "\nAnniversary: " + anniversary +
                        "\nNote: " + note
        );

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_CUSTOMER_ADDRESS, address);
        values.put(COLUMN_CUSTOMER_EMAILID, email);
        values.put(COLUMN_CUSTOMER_BIRTHDATE, birthDate);
        values.put(COLUMN_CUSTOMER_ANNIVERSARY, anniversary);
        values.put(COLUMN_CUSTOMER_NOTE, note);

        long result = db.insert(TABLE_CUSTOMER, null, values);

        if (result == -1) {
            Log.e("DB_ERROR", "❌ Failed to insert customer");
        } else {
            Log.d("DB_SUCCESS", "✅ Customer inserted! RowId = " + result);
        }

        db.close();
    }




    public List<String[]> getFilteredCustomers(String phoneStart)    {
        List<String[]> customers = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT name, phone, address, email, birth_DATE, anniversary_date, note " +
                        "FROM " + TABLE_CUSTOMER + " WHERE phone LIKE ? ORDER BY phone ASC",
                new String[]{phoneStart + "%"}
        );

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0);
                String phone = cursor.getString(1);
                String address = cursor.getString(2);
                String email = cursor.getString(3);
                String birthDate = cursor.getString(4);
                String anniversary = cursor.getString(5);
                String note = cursor.getString(6);

                customers.add(new String[]{
                        name, phone, address, email, birthDate, anniversary, note
                });

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return customers;
    }

//    public List<String[]> getFilteredCustomers(String phoneStart) {
//        List<String[]> customers = new ArrayList<>();
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        Cursor cursor = db.rawQuery(
//                "SELECT name, address, email, birth_DATE, anniversary_date, note, phone " +
//                        "FROM " + TABLE_CUSTOMER + " WHERE phone LIKE ? ORDER BY phone ASC",
//                new String[]{phoneStart + "%"}
//        );
//
//        if (cursor.moveToFirst()) {
//            do {
//                String name = cursor.getString(0);
//                String address = cursor.getString(1);
//                String email = cursor.getString(2);
//                String birthDate = cursor.getString(3);
//                String anniversary = cursor.getString(4);
//                String note = cursor.getString(5);
//                String phone = cursor.getString(6);
//
//                customers.add(new String[]{
//                        name, phone, address, email, birthDate, anniversary, note
//                });
//
//            } while (cursor.moveToNext());
//        }
//
//        cursor.close();
//        db.close();
//        return customers;
//    }




    public void deletePendingOrder(String orderNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("AcuRestro", "order_no = ? AND payment_status = ?", new String[]{orderNo, "Pending"});
        db.close();
    }


    public List<Order> getPaidOrdersFromDatabase() {
        List<Order> paidOrderList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to fetch paid AND unsynced orders (sync_status = 0)
        String query = "SELECT o.*, c." + COLUMN_PHONE + " AS customer_phone " +
                "FROM " + DatabaseContract.DataTable.TABLE_NAME + " o " +
                "LEFT JOIN " + TABLE_CUSTOMER + " c ON o." + COLUMN_CUSTOMER_MOBILE_NO + " = c." + COLUMN_PHONE + " " +
                "WHERE o." + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = ? AND o.sync_status = 0";

        Cursor cursor = db.rawQuery(query, new String[]{"Paid"});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                // Get all indexes
                int orderNoIndex = cursor.getColumnIndex(COLUMN_ORDERNO);
                int billNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_BILLNO);
                int tokenNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_TOKENNO);
                int invoiceNoIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_INVOICE_NO);
                int dateIndex = cursor.getColumnIndex(COLUMN_DATE);
                int productIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PRODUCT);
                int quantityIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_QUANTITY);
                int rateIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_RATE);
                int totalAmountIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST);
                int customerMobileIndex = cursor.getColumnIndex("customer_phone");
                int paymentModeIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PAYMENT_MODE);
                int paymentStatusIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS);
                int cashierNameIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CASHIER_NAME);
                int rupeesInWordsIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_RUPEES_INWORDS);
                int includeGstIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_AMOUNT_INCLUDING_GST);
                int finalAmtIndex = cursor.getColumnIndex(COLUMN_FINAL_AMOUNT);
                int settlementAmtIndex = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_SETTLEMENT_AMOUNT);
                int settlementCustomerName = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_NAME);


                int settlementCustomerEmail = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_Email);
                int settlementCustomerAddress = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_ADDRESS);
                int settlementCustomerNotes = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_Notes);
                int settlementCustomerBday = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_Birthday);
                int settlementCustomerAnni = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_CUSTOMER_Anniversary);



                int settlementProductId = cursor.getColumnIndex(DatabaseContract.DataTable.COLUMN_PRODUCT_ID);

                // Get values with null check
                String orderNoValue = orderNoIndex != -1 ? cursor.getString(orderNoIndex) : "N/A";
                String billNoValue = billNoIndex != -1 ? cursor.getString(billNoIndex) : "N/A";
                String tokenNoValue = tokenNoIndex != -1 ? cursor.getString(tokenNoIndex) : "N/A";
                String invoiceNoValue = invoiceNoIndex != -1 ? cursor.getString(invoiceNoIndex) : "N/A";
                String dateValue = dateIndex != -1 ? cursor.getString(dateIndex) : "N/A";
                String productValue = productIndex != -1 ? cursor.getString(productIndex) : "N/A";
                double quantityValue = quantityIndex != -1 ? cursor.getDouble(quantityIndex) : 0;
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
                String customerNameValue = settlementCustomerName != -1 ? cursor.getString(settlementCustomerName) : "N/A";

                String customerEmailValue = settlementCustomerEmail != -1 ? cursor.getString(settlementCustomerEmail) : "N/A";
                String customerAddressValue = settlementCustomerAddress != -1 ? cursor.getString(settlementCustomerAddress) : "N/A";
                String customerBdayValue = settlementCustomerNotes != -1 ? cursor.getString(settlementCustomerNotes) : "N/A";
                String customerAnniversaryValue = settlementCustomerBday != -1 ? cursor.getString(settlementCustomerBday) : "N/A";
                String customerNotesValue = settlementCustomerAnni != -1 ? cursor.getString(settlementCustomerAnni) : "N/A";
                int customerProductID = settlementProductId != -1 ? cursor.getInt(settlementProductId) : 0;

                Log.d("CHECK_PRODUCT_ID", "✔ ProductID: " + customerProductID + " | Name: " + productValue);

                // Create order object
                Order paidOrder = new Order(orderNoValue, billNoValue, tokenNoValue, invoiceNoValue, dateValue, productValue,
                        quantityValue, rateValue, totalAmountValue, customerMobileValue, paymentModeValue, paymentStatusValue,
                        cashierNameValue, rupeesInWordsValue, amountIncludeGst, finalAmountValue, settlementAmountValue, customerNameValue, customerEmailValue,
                        customerAddressValue, customerBdayValue, customerAnniversaryValue, customerNotesValue, customerProductID);

                paidOrderList.add(paidOrder);
            }
            cursor.close();
        }
        db.close();
        return paidOrderList;
    }



    public void updateOrderStatus(String orderNo, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("payment_status", newStatus);
        db.update("AcuRestro", values, "order_no = ?", new String[]{orderNo});
        db.close();
    }



    // Update sync status after successful sync
    public void updateOrderSyncStatus(String orderNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("sync_status", 1);  // 1 means synced
        db.update("AcuRestro", values, "order_no=?", new String[]{orderNo});
        db.close();
    }




    //FIX
//    public double getTotalFinalAmount(String fromDate, String toDate, int parentId) {
//        double total = 0.0;
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT SUM(sub." + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") FROM (" +
//                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ", MAX(" + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") AS " + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT +
//                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
//                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
//                "GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
//                ") AS sub";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId)});
//        if (cursor.moveToFirst()) {
//            total = cursor.getDouble(0);
//        }
//        cursor.close();
//        db.close();
//        return total;
//    }


    // ✅ Total Final Amount (ALL users for this admin, only PAID, not CANCELLED)
    public double getTotalFinalAmount(String fromDate, String toDate, int parentId) {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT SUM(sub." + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") FROM (" +
                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ", " +
                "MAX(" + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") AS " + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT +
                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " +   // ⭐ IMPORTANT
                " GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
                ") AS sub";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId)});
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }




//    public int getTotalOrders(String fromDate, String toDate, int parentId) {
//        int count = 0;
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT COUNT(DISTINCT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ") FROM " +
//                DatabaseContract.DataTable.TABLE_NAME +
//                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ?";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId)});
//        if (cursor.moveToFirst()) {
//            count = cursor.getInt(0);
//        }
//        cursor.close();
//        db.close();
//        return count;
//    }


    // ✅ Total Orders (only PAID)
    public int getTotalOrders(String fromDate, String toDate, int parentId) {
        int count = 0;
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT COUNT(DISTINCT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ") FROM " +
                DatabaseContract.DataTable.TABLE_NAME +
                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid'";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId)});
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }




//    public double getPaymentTotalByMode(String fromDate, String toDate, String mode, int parentId) {
//        double total = 0.0;
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT SUM(sub." + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") FROM (" +
//                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ", MAX(" + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") AS " + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT +
//                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
//                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " = ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
//                "GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
//                ") AS sub";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, mode, String.valueOf(parentId)});
//        if (cursor.moveToFirst()) {
//            total = cursor.getDouble(0);
//        }
//        cursor.close();
//        db.close();
//        return total;
//    }



    // ✅ Total by payment mode (ALL users, only PAID)
    public double getPaymentTotalByMode(String fromDate, String toDate, String mode, int parentId) {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT SUM(sub." + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") FROM (" +
                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ", " +
                "MAX(" + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") AS " + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT +
                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " +
                " GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
                ") AS sub";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, mode, String.valueOf(parentId)});
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }



    // DatabaseHelper class mein yeh naye methods add karen:

//    public double getTotalFinalAmountForUser(String fromDate, String toDate, int parentId, String userName) {
//        double total = 0.0;
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT SUM(sub." + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") FROM (" +
//                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ", MAX(" + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") AS " + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT +
//                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
//                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_NAME + " = ? " +
//                "GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
//                ") AS sub";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId), userName});
//        if (cursor.moveToFirst()) {
//            total = cursor.getDouble(0);
//        }
//        cursor.close();
//        db.close();
//        return total;
//    }


    // ✅ Total Final Amount (single cashier, only PAID)
    public double getTotalFinalAmountForUser(String fromDate, String toDate, int parentId, String userName) {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT SUM(sub." + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") FROM (" +
                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ", " +
                "MAX(" + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") AS " + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT +
                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_NAME + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " + // ⭐
                " GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
                ") AS sub";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId), userName});
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }


//    public int getTotalOrdersForUser(String fromDate, String toDate, int parentId, String userName) {
//        int count = 0;
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT COUNT(DISTINCT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ") FROM " +
//                DatabaseContract.DataTable.TABLE_NAME +
//                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_NAME + " = ?";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId), userName});
//        if (cursor.moveToFirst()) {
//            count = cursor.getInt(0);
//        }
//        cursor.close();
//        db.close();
//        return count;
//    }



    // ✅ Total Orders (per cashier, only PAID)
    public int getTotalOrdersForUser(String fromDate, String toDate, int parentId, String userName) {
        int count = 0;
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT COUNT(DISTINCT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ") FROM " +
                DatabaseContract.DataTable.TABLE_NAME +
                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_NAME + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid'";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId), userName});
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }



//    public double getPaymentTotalByModeForUser(String fromDate, String toDate, String mode, int parentId, String userName) {
//        double total = 0.0;
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT SUM(sub." + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") FROM (" +
//                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ", MAX(" + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") AS " + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT +
//                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
//                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " = ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_NAME + " = ? " +
//                "GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
//                ") AS sub";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, mode, String.valueOf(parentId), userName});
//        if (cursor.moveToFirst()) {
//            total = cursor.getDouble(0);
//        }
//        cursor.close();
//        db.close();
//        return total;
//    }



    // ✅ Total by payment mode (per cashier, only PAID)
    public double getPaymentTotalByModeForUser(String fromDate, String toDate, String mode, int parentId, String userName) {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT SUM(sub." + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") FROM (" +
                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ", " +
                "MAX(" + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") AS " + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT +
                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_NAME + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " + // ⭐
                " GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
                ") AS sub";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, mode, String.valueOf(parentId), userName});
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }



    // 🔹 Total Base Amount (all users)
//    public double getTotalBaseAmount(String fromDate, String toDate, int parentId) {
//        double total = 0.0;
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT SUM(sub.total_base) FROM (" +
//                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO +
//                ", SUM(" + DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST + ") AS total_base " +
//                "FROM " + DatabaseContract.DataTable.TABLE_NAME +
//                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
//                "GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO + ") AS sub";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId)});
//        if (cursor.moveToFirst()) total = cursor.getDouble(0);
//
//        cursor.close();
//        db.close();
//        return total;
//    }


    // ✅ Base Amount (ALL users, only PAID)
    public double getTotalBaseAmount(String fromDate, String toDate, int parentId) {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT SUM(sub.total_base) FROM (" +
                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ", " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST + ") AS total_base " +
                "FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " + // ⭐
                " GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
                ") AS sub";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId)});
        if (cursor.moveToFirst()) total = cursor.getDouble(0);

        cursor.close();
        db.close();
        return total;
    }


    // 🔹 Total Base Amount (specific user)
//    public double getTotalBaseAmountForUser(String fromDate, String toDate, int parentId, String userName) {
//        double total = 0.0;
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT SUM(sub.total_base) FROM (" +
//                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO +
//                ", SUM(" + DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST + ") AS total_base " +
//                "FROM " + DatabaseContract.DataTable.TABLE_NAME +
//                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_NAME + " = ? " +
//                "GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO + ") AS sub";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId), userName});
//        if (cursor.moveToFirst()) total = cursor.getDouble(0);
//
//        cursor.close();
//        db.close();
//        return total;
//    }



    // ✅ Base Amount (per cashier, only PAID)
    public double getTotalBaseAmountForUser(String fromDate, String toDate, int parentId, String userName) {
        double total = 0.0;
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT SUM(sub.total_base) FROM (" +
                "SELECT " + DatabaseContract.DataTable.COLUMN_ORDERNO + ", " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST + ") AS total_base " +
                "FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_USER_NAME + " = ? " +
                " AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " + // ⭐
                " GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
                ") AS sub";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId), userName});
        if (cursor.moveToFirst()) total = cursor.getDouble(0);

        cursor.close();
        db.close();
        return total;
    }



    public Map<String, Double> getReportForWeekday(String weekday, String month, String year, int parentId) {
        Map<String, Double> result = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        int dayNum = convertWeekdayToNumber(weekday);
        String monthNum = convertMonthToNumber(month);

        String query =
                "SELECT " +
                        "COUNT(*) AS order_count, " +
                        "SUM(order_total) AS total_amount, " +
                        "SUM(CASE WHEN payment_mode = 'Card' THEN order_total ELSE 0 END) AS card_total, " +
                        "SUM(CASE WHEN payment_mode = 'Cash' THEN order_total ELSE 0 END) AS cash_total, " +
                        "SUM(CASE WHEN payment_mode = 'UPI' THEN order_total ELSE 0 END) AS upi_total " +
                        "FROM (" +
                        "   SELECT " +
                        "       " + DatabaseContract.DataTable.COLUMN_ORDERNO + " AS order_no, " +
                        "       " + DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " AS payment_mode, " +
                        "       MAX(" + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") AS order_total " +
                        "   FROM " + DatabaseContract.DataTable.TABLE_NAME + " " +
                        "   WHERE strftime('%Y', " + DatabaseContract.DataTable.COLUMN_DATE + ") = ? " +
                        "     AND strftime('%m', " + DatabaseContract.DataTable.COLUMN_DATE + ") = ? " +
                        "     AND strftime('%w', " + DatabaseContract.DataTable.COLUMN_DATE + ") = ? " +
                        "     AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                        "   GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
                        ") AS sub";

        Cursor cursor = db.rawQuery(query, new String[]{year, monthNum, String.valueOf(dayNum), String.valueOf(parentId)});

        if (cursor.moveToFirst()) {
            result.put("order_count", cursor.getDouble(0));
            result.put("total_amount", cursor.getDouble(1));
            result.put("card_total", cursor.getDouble(2));
            result.put("cash_total", cursor.getDouble(3));
            result.put("upi_total", cursor.getDouble(4));
        }

        cursor.close();
        db.close();
        return result;
    }



    private int convertWeekdayToNumber(String weekday) {
        switch (weekday.toLowerCase()) {
            case "sunday": return 0;
            case "monday": return 1;
            case "tuesday": return 2;
            case "wednesday": return 3;
            case "thursday": return 4;
            case "friday": return 5;
            case "saturday": return 6;
            default: return -1;
        }
    }



    private String convertMonthToNumber(String month) {
        try {
            Date date = new SimpleDateFormat("MMM", Locale.ENGLISH).parse(month.substring(0, 3));
            return new SimpleDateFormat("MM").format(date);
        } catch (Exception e) {
            return "01"; // default to January
        }
    }



    public List<ItemReport> getItemWiseReport(String fromDate, String toDate, int parentId) {
        List<ItemReport> itemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " +
                DatabaseContract.DataTable.COLUMN_PRODUCT + " AS itemName, " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + ") AS totalQty, " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_RATE + ") AS totalPrice " +
                "FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE substr(" + COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                "GROUP BY " + DatabaseContract.DataTable.COLUMN_PRODUCT +
                " ORDER BY totalQty DESC";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId)});

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0);
                int qty = cursor.getInt(1);
                double price = cursor.getDouble(2);

                itemList.add(new ItemReport(name, qty, price));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return itemList;
    }



//    public List<ItemReport> getItemWiseReportCashier(String fromDate, String toDate, int parentId, String userName) {
//        List<ItemReport> itemList = new ArrayList<>();
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT " +
//                DatabaseContract.DataTable.COLUMN_PRODUCT + " AS itemName, " +
//                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + ") AS totalQty, " +
//                "SUM(" + DatabaseContract.DataTable.COLUMN_RATE + ") AS totalPrice " +
//                "FROM " + DatabaseContract.DataTable.TABLE_NAME +
//                " WHERE substr(" + COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_NAME + " = ? " +
//                "GROUP BY " + DatabaseContract.DataTable.COLUMN_PRODUCT +
//                " ORDER BY totalQty DESC";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId), userName});
//
//        if (cursor.moveToFirst()) {
//            do {
//                String name = cursor.getString(0);
//                int qty = cursor.getInt(1);
//                double price = cursor.getDouble(2);
//                itemList.add(new ItemReport(name, qty, price));
//            } while (cursor.moveToNext());
//        }
//
//        cursor.close();
//        db.close();
//        return itemList;
//    }


    public List<ItemReport> getItemWiseReportCashier(String fromDate, String toDate, int parentId, String userName) {
        List<ItemReport> itemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " +
                DatabaseContract.DataTable.COLUMN_PRODUCT + " AS itemName, " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + ") AS totalQty, " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + " * " + DatabaseContract.DataTable.COLUMN_RATE + ") AS totalPrice " +
                "FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_USER_NAME + " = ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " +   // 🔥 FIX
                "GROUP BY " + DatabaseContract.DataTable.COLUMN_PRODUCT +
                " ORDER BY totalQty DESC";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId), userName});

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0);
                int qty = cursor.getInt(1);
                double price = cursor.getDouble(2);
                itemList.add(new ItemReport(name, qty, price));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return itemList;
    }



//    public List<ItemReports> getItemReportByDateRange(String fromDate, String toDate, int parentId) {
//        List<ItemReports> reportList = new ArrayList<>();
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT " +
//                DatabaseContract.DataTable.COLUMN_PRODUCT + ", " +
//                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + ") AS total_qty, " +
//                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + " * " + DatabaseContract.DataTable.COLUMN_RATE + ") AS total_value, " +
//                "MIN(" + DatabaseContract.DataTable.COLUMN_DATE + ") AS first_date, " +
//                DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " " +
//                "FROM " + DatabaseContract.DataTable.TABLE_NAME + " " +
//                "WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
//                "GROUP BY " + DatabaseContract.DataTable.COLUMN_PRODUCT + ", " +
//                DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " " +
//                "ORDER BY total_qty DESC";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId)});
//
//        if (cursor.moveToFirst()) {
//            do {
//                String name = cursor.getString(0);
//                int qty = cursor.getInt(1);
//                double totalAmount = cursor.getDouble(2);
//                String sellDate = cursor.getString(3);
//                String paymentMode = cursor.getString(4);
//
//                reportList.add(new ItemReports(name, qty, totalAmount, sellDate, paymentMode));
//            } while (cursor.moveToNext());
//        }
//
//        cursor.close();
//        db.close();
//        return reportList;
//    }


    public List<ItemReports> getItemReportByDateRange(String fromDate, String toDate, int parentId) {
        List<ItemReports> reportList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " +
                DatabaseContract.DataTable.COLUMN_PRODUCT + ", " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + ") AS total_qty, " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + " * " + DatabaseContract.DataTable.COLUMN_RATE + ") AS total_value, " +
                "MIN(" + DatabaseContract.DataTable.COLUMN_DATE + ") AS first_date, " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " " +
                "FROM " + DatabaseContract.DataTable.TABLE_NAME + " " +
                "WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " +   // 🔥 VERY IMPORTANT FIX
                "GROUP BY " + DatabaseContract.DataTable.COLUMN_PRODUCT + ", " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " " +
                "ORDER BY total_qty DESC";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId)});

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0);
                int qty = cursor.getInt(1);
                double totalAmount = cursor.getDouble(2);
                String sellDate = cursor.getString(3);
                String paymentMode = cursor.getString(4);

                reportList.add(new ItemReports(name, qty, totalAmount, sellDate, paymentMode));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return reportList;
    }


    public void cancelSingleOrderItem(String orderNo, String productName) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS, "Cancelled");

        db.update(DatabaseContract.DataTable.TABLE_NAME, values,
                "order_no = ? AND " + DatabaseContract.DataTable.COLUMN_PRODUCT + " = ?",
                new String[]{orderNo, productName});
        db.close();
    }



    public void markItemCancelled(String orderNo, String productName) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Step 1: Check current cancel_flag
        Cursor cursor = db.query(
                DatabaseContract.DataTable.TABLE_NAME,
                new String[]{"cancel_flag"},
                "order_no = ? AND " + DatabaseContract.DataTable.COLUMN_PRODUCT + " = ?",
                new String[]{orderNo, productName},
                null, null, null
        );

        if (cursor != null && cursor.moveToFirst()) {
            int colIndex = cursor.getColumnIndex("cancel_flag");

            if (colIndex != -1) {
                String currentFlag = cursor.getString(colIndex);

                if (currentFlag == null || currentFlag.trim().isEmpty() || "null".equalsIgnoreCase(currentFlag)) {
                    // ❌ NULL or blank → mark as 0 (cancelled but not synced)
                    ContentValues values = new ContentValues();
                    values.put("cancel_flag", "0");

                    db.update(DatabaseContract.DataTable.TABLE_NAME, values,
                            "order_no = ? AND " + DatabaseContract.DataTable.COLUMN_PRODUCT + " = ?",
                            new String[]{orderNo, productName});
                    Log.d("CANCEL_FLAG", "✅ cancel_flag set to 0 for item: " + productName);

                } else if ("0".equals(currentFlag)) {
                    Log.d("CANCEL_FLAG", "⚠️ Already 0 for: " + productName);

                } else if ("1".equals(currentFlag)) {
                    Log.d("CANCEL_FLAG", "🛑 Already synced (1). Won't update: " + productName);
                    // Don't touch synced data
                }
            }

            cursor.close();
        }

        db.close();
    }



//
//    // 🔹 All users (total report)
//    public Map<String, Double> getSalesReportByDateRange(String fromDate, String toDate, int parentId) {
//        Map<String, Double> result = new HashMap<>();
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query =
//                "SELECT " +
//                        "COUNT(DISTINCT order_no) AS order_count, " +
//                        "SUM(final_amount) AS total_amount, " +
//                        "SUM(order_base) AS base_amount, " +
//                        "SUM(CASE WHEN payment_mode = 'Cash' THEN final_amount ELSE 0 END) AS cash_total, " +
//                        "SUM(CASE WHEN payment_mode = 'UPI' THEN final_amount ELSE 0 END) AS upi_total, " +
//                        "SUM(CASE WHEN payment_mode = 'Card' THEN final_amount ELSE 0 END) AS card_total " +
//                        "FROM ( " +
//                        "   SELECT " +
//                        "       " + DatabaseContract.DataTable.COLUMN_ORDERNO + " AS order_no, " +
//                        "       MAX(" + DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + ") AS payment_mode, " +
//                        "       SUM(" + DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST + ") AS order_base, " +
//                        "       MAX(" + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") AS final_amount " +
//                        "   FROM " + DatabaseContract.DataTable.TABLE_NAME +
//                        "   WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                        "     AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
//                        "   GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
//                        ") AS order_summary";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId)});
//        if (cursor.moveToFirst()) {
//            result.put("order_count", cursor.getDouble(cursor.getColumnIndexOrThrow("order_count")));
//            result.put("total_amount", cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount")));
//            result.put("base_amount", cursor.getDouble(cursor.getColumnIndexOrThrow("base_amount")));
//            result.put("cash_total", cursor.getDouble(cursor.getColumnIndexOrThrow("cash_total")));
//            result.put("upi_total", cursor.getDouble(cursor.getColumnIndexOrThrow("upi_total")));
//            result.put("card_total", cursor.getDouble(cursor.getColumnIndexOrThrow("card_total")));
//        }
//
//        cursor.close();
//        db.close();
//        return result;
//    }



    public Map<String, Double> getSalesReportByDateRange(String fromDate, String toDate, int parentId) {
        Map<String, Double> result = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT " +
                        "COUNT(DISTINCT order_no) AS order_count, " +
                        "SUM(final_amount) AS total_amount, " +
                        "SUM(order_base) AS base_amount, " +
                        "SUM(CASE WHEN payment_mode = 'Cash' THEN final_amount ELSE 0 END) AS cash_total, " +
                        "SUM(CASE WHEN payment_mode = 'UPI' THEN final_amount ELSE 0 END) AS upi_total, " +
                        "SUM(CASE WHEN payment_mode = 'Card' THEN final_amount ELSE 0 END) AS card_total " +
                        "FROM ( " +
                        "   SELECT " +
                        "       " + DatabaseContract.DataTable.COLUMN_ORDERNO + " AS order_no, " +
                        "       MAX(" + DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + ") AS payment_mode, " +
                        "       SUM(" + DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST + ") AS order_base, " +
                        "       MAX(" + DatabaseContract.DataTable.COLUMN_FINAL_AMOUNT + ") AS final_amount " +
                        "   FROM " + DatabaseContract.DataTable.TABLE_NAME +
                        "   WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                        "     AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                        "     AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " +   // 🔥 CRITICAL FIX
                        "   GROUP BY " + DatabaseContract.DataTable.COLUMN_ORDERNO +
                        ") AS order_summary";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId)});
        if (cursor.moveToFirst()) {
            result.put("order_count", cursor.getDouble(cursor.getColumnIndexOrThrow("order_count")));
            result.put("total_amount", cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount")));
            result.put("base_amount", cursor.getDouble(cursor.getColumnIndexOrThrow("base_amount")));
            result.put("cash_total", cursor.getDouble(cursor.getColumnIndexOrThrow("cash_total")));
            result.put("upi_total", cursor.getDouble(cursor.getColumnIndexOrThrow("upi_total")));
            result.put("card_total", cursor.getDouble(cursor.getColumnIndexOrThrow("card_total")));
        }

        cursor.close();
        db.close();
        return result;
    }



//    // 🔹 Specific user report
//    public Map<String, Double> getCashierWiseReport(String fromDate, String toDate, int parentId, String cashierName) {
//        Map<String, Double> result = new HashMap<>();
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query =
//                "SELECT " +
//                        "COUNT(DISTINCT order_no) AS order_count, " +
//                        "SUM(final_amount) AS total_amount, " +
//                        "SUM(order_base) AS base_amount, " +
//                        "SUM(CASE WHEN payment_mode = 'Cash' THEN final_amount ELSE 0 END) AS cash_total, " +
//                        "SUM(CASE WHEN payment_mode = 'UPI' THEN final_amount ELSE 0 END) AS upi_total, " +
//                        "SUM(CASE WHEN payment_mode = 'Card' THEN final_amount ELSE 0 END) AS card_total " +
//                        "FROM ( " +
//                        "   SELECT " +
//                        "       order_no, " +
//                        "       MAX(payment_mode) AS payment_mode, " +
//                        "       SUM(total_amount_without_gst) AS order_base, " +
//                        "       MAX(final_amount) AS final_amount " +
//                        "   FROM AcuRestro " +
//                        "   WHERE substr(order_date, 1, 10) BETWEEN ? AND ? " +
//                        "     AND userParent_ID = ? " +
//                        "     AND cashier_name = ? " +
//                        "   GROUP BY order_no " +
//                        ") AS order_summary";
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId), cashierName});
//        if (cursor.moveToFirst()) {
//            result.put("order_count", cursor.getDouble(cursor.getColumnIndexOrThrow("order_count")));
//            result.put("total_amount", cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount")));
//            result.put("base_amount", cursor.getDouble(cursor.getColumnIndexOrThrow("base_amount")));
//            result.put("cash_total", cursor.getDouble(cursor.getColumnIndexOrThrow("cash_total")));
//            result.put("upi_total", cursor.getDouble(cursor.getColumnIndexOrThrow("upi_total")));
//            result.put("card_total", cursor.getDouble(cursor.getColumnIndexOrThrow("card_total")));
//        }
//
//        cursor.close();
//        db.close();
//        return result;
//    }

    public Map<String, Double> getCashierWiseReport(String fromDate, String toDate, int parentId, String cashierName) {
        Map<String, Double> result = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT " +
                        "COUNT(DISTINCT order_no) AS order_count, " +
                        "SUM(final_amount) AS total_amount, " +
                        "SUM(order_base) AS base_amount, " +
                        "SUM(CASE WHEN payment_mode = 'Cash' THEN final_amount ELSE 0 END) AS cash_total, " +
                        "SUM(CASE WHEN payment_mode = 'UPI' THEN final_amount ELSE 0 END) AS upi_total, " +
                        "SUM(CASE WHEN payment_mode = 'Card' THEN final_amount ELSE 0 END) AS card_total " +
                        "FROM ( " +
                        "   SELECT " +
                        "       order_no, " +
                        "       MAX(payment_mode) AS payment_mode, " +
                        "       SUM(total_amount_without_gst) AS order_base, " +
                        "       MAX(final_amount) AS final_amount " +
                        "   FROM AcuRestro " +
                        "   WHERE substr(order_date, 1, 10) BETWEEN ? AND ? " +
                        "     AND userParent_ID = ? " +
                        "     AND cashier_name = ? " +
                        "     AND payment_status = 'Paid' " +      // 🔥 VERY IMPORTANT FIX
                        "   GROUP BY order_no " +
                        ") AS order_summary";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId), cashierName});
        if (cursor.moveToFirst()) {
            result.put("order_count", cursor.getDouble(cursor.getColumnIndexOrThrow("order_count")));
            result.put("total_amount", cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount")));
            result.put("base_amount", cursor.getDouble(cursor.getColumnIndexOrThrow("base_amount")));
            result.put("cash_total", cursor.getDouble(cursor.getColumnIndexOrThrow("cash_total")));
            result.put("upi_total", cursor.getDouble(cursor.getColumnIndexOrThrow("upi_total")));
            result.put("card_total", cursor.getDouble(cursor.getColumnIndexOrThrow("card_total")));
        }

        cursor.close();
        db.close();
        return result;
    }



    public List<String> getCashierNamesForAdmin(int adminId) {
        List<String> cashierList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT DISTINCT " + DatabaseContract.DataTable.COLUMN_USER_NAME +
                " FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(adminId)});

        if (cursor.moveToFirst()) {
            do {
                String cashierName = cursor.getString(0);
                cashierList.add(cashierName);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return cashierList;
    }


//    public List<ItemReport> getItemWiseReportByCategory(String fromDate, String toDate, int adminId, String categoryName) {
//        List<ItemReport> reportList = new ArrayList<>();
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT " +
//                DatabaseContract.DataTable.COLUMN_PRODUCT + ", " +
//                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + "), " +
//                "SUM(" + DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST + ") " +
//                "FROM " + DatabaseContract.DataTable.TABLE_NAME +
//                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
//                "AND " + DatabaseContract.DataTable.COLUMN_CATEGORY_OF_PRODUCT + " = ? " +
//                "GROUP BY " + DatabaseContract.DataTable.COLUMN_PRODUCT;
//
//        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(adminId), categoryName});
//
//        if (cursor.moveToFirst()) {
//            do {
//                ItemReport report = new ItemReport();
//                report.setName(cursor.getString(0));
//                report.setQuantity(cursor.getInt(1));
//                report.setTotalPrice(cursor.getDouble(2));
//                reportList.add(report);
//            } while (cursor.moveToNext());
//        }
//
//        cursor.close();
//        db.close();
//        return reportList;
//    }


    public List<ItemReport> getItemWiseReportByCategory(String fromDate, String toDate, int adminId, String categoryName) {
        List<ItemReport> reportList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " +
                DatabaseContract.DataTable.COLUMN_PRODUCT + ", " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + "), " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_TOTAL_AMOUNT_WITHOUT_GST + ") " +
                "FROM " + DatabaseContract.DataTable.TABLE_NAME +
                " WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_CATEGORY_OF_PRODUCT + " = ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " +   // 🔥 FIX HERE
                "GROUP BY " + DatabaseContract.DataTable.COLUMN_PRODUCT;

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(adminId), categoryName});

        if (cursor.moveToFirst()) {
            do {
                ItemReport report = new ItemReport();
                report.setName(cursor.getString(0));
                report.setQuantity(cursor.getInt(1));
                report.setTotalPrice(cursor.getDouble(2));
                reportList.add(report);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return reportList;
    }




    public void updateCancelFlagToSynced(String orderId, String productName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("cancel_flag", "1"); // 👈 sync done
        db.update("AcuRestro", values, "order_no=? AND product_name=?", new String[]{orderId, productName});
    }


//    public List<CategoryReportModel> getCategoryWiseData() {
//        List<CategoryReportModel> list = new ArrayList<>();
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        String query = "SELECT categoryName_Product, SUM(order_total) AS totalPrice, SUM(qty_total) AS totalQty " +
//                "FROM ( " +
//                "   SELECT order_no, categoryName_Product, " +
//                "   SUM(DISTINCT rate * quantity) AS order_total, " +
//                "   SUM(quantity) AS qty_total " +
//                "   FROM " + DatabaseContract.DataTable.TABLE_NAME + " " +
//                "   GROUP BY order_no, categoryName_Product " +
//                ") AS grouped_orders " +
//                "GROUP BY categoryName_Product";
//
//
//        Cursor cursor = db.rawQuery(query, null);
//
//        if (cursor != null) {
//            try {
//                int categoryIndex = cursor.getColumnIndex("categoryName_Product");
//                int totalPriceIndex = cursor.getColumnIndex("totalPrice");
//                int totalQtyIndex = cursor.getColumnIndex("totalQty");
//
//                if (cursor.moveToFirst()) {
//                    do {
//                        String categoryName = categoryIndex != -1 ? cursor.getString(categoryIndex) : "Unknown";
//                        double totalPrice = totalPriceIndex != -1 ? cursor.getDouble(totalPriceIndex) : 0.0;
//                        int quantity = totalQtyIndex != -1 ? cursor.getInt(totalQtyIndex) : 0;
//
//                        // ✅ Log for debugging
//                        Log.d("CATEGORY_SUMMARY", "Category: " + categoryName + ", Price: ₹" + totalPrice + ", Qty: " + quantity);
//
//                        list.add(new CategoryReportModel(categoryName, totalPrice, quantity));
//                    } while (cursor.moveToNext());
//                }
//            } finally {
//                cursor.close();
//            }
//        }
//
//        db.close();
//        return list;
//    }


    public List<CategoryReportModel> getCategoryWiseData() {
        List<CategoryReportModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT categoryName_Product, " +
                        "SUM(item_total) AS totalPrice, " +
                        "SUM(total_qty) AS totalQty " +
                        "FROM ( " +
                        "   SELECT " +
                        "       order_no, " +
                        "       categoryName_Product, " +
                        "       SUM(quantity) AS total_qty, " +
                        "       SUM(quantity * rate) AS item_total " +
                        "   FROM " + DatabaseContract.DataTable.TABLE_NAME + " " +
                        "   WHERE " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " +   // 🔥 FIX
                        "   GROUP BY order_no, categoryName_Product " +
                        ") AS grouped_orders " +
                        "GROUP BY categoryName_Product";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            try {
                int categoryIndex = cursor.getColumnIndex("categoryName_Product");
                int totalPriceIndex = cursor.getColumnIndex("totalPrice");
                int totalQtyIndex = cursor.getColumnIndex("totalQty");

                if (cursor.moveToFirst()) {
                    do {
                        String categoryName = cursor.getString(categoryIndex);
                        double totalPrice = cursor.getDouble(totalPriceIndex);
                        int quantity = cursor.getInt(totalQtyIndex);

                        Log.d("CATEGORY_SUMMARY", "Category: " + categoryName +
                                ", Price: ₹" + totalPrice + ", Qty: " + quantity);

                        list.add(new CategoryReportModel(categoryName, totalPrice, quantity));
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }

        db.close();
        return list;
    }


    // ✅ Specific User ka Item Report
    public List<ItemReports> getItemReportByDateRangeForUser(String fromDate, String toDate, int parentId, String userName) {
        List<ItemReports> reportList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " +
                DatabaseContract.DataTable.COLUMN_PRODUCT + ", " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + ") AS total_qty, " +
                "SUM(" + DatabaseContract.DataTable.COLUMN_QUANTITY + " * " + DatabaseContract.DataTable.COLUMN_RATE + ") AS total_value, " +
                "MIN(" + DatabaseContract.DataTable.COLUMN_DATE + ") AS first_date, " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " " +
                "FROM " + DatabaseContract.DataTable.TABLE_NAME + " " +
                "WHERE substr(" + DatabaseContract.DataTable.COLUMN_DATE + ", 1, 10) BETWEEN ? AND ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_USER_PARENT_ID + " = ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_USER_NAME + " = ? " +
                "AND " + DatabaseContract.DataTable.COLUMN_PAYMENT_STATUS + " = 'Paid' " +
                "GROUP BY " + DatabaseContract.DataTable.COLUMN_PRODUCT + ", " +
                DatabaseContract.DataTable.COLUMN_PAYMENT_MODE + " " +
                "ORDER BY total_qty DESC";

        Cursor cursor = db.rawQuery(query, new String[]{fromDate, toDate, String.valueOf(parentId), userName});

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0);
                int qty = cursor.getInt(1);
                double totalAmount = cursor.getDouble(2);
                String sellDate = cursor.getString(3);
                String paymentMode = cursor.getString(4);

                reportList.add(new ItemReports(name, qty, totalAmount, sellDate, paymentMode));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return reportList;
    }

    public void updatePendingQuantity(String orderNo, String productName, double quantity, double rate) {
        SQLiteDatabase db = this.getWritableDatabase();
        double total = rate * quantity;

        ContentValues values = new ContentValues();
        values.put("quantity", quantity);
        values.put("rate", rate);
        values.put("totalAmount", total);

        db.update("pending_orders", values, "orderNo=? AND product=?", new String[]{orderNo, productName});
        db.close();

        Log.d("DB_UPDATE", "Updated pending_orders -> " +
                "orderNo=" + orderNo + ", product=" + productName +
                ", qty=" + quantity + ", total=" + total);
    }


    public void updateItemStatus(String orderNo, String productName, String status) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("payment_statusss", status);  // <<-- MUST HAVE COLUMN IN TABLE

        db.update(
                DatabaseContract.DataTable.TABLE_NAME,
                values,
                "order_no = ? AND product_name = ?",
                new String[]{orderNo, productName}
        );

        db.close();
        Log.d("payment_statusss", "Status updated to " + status + " for product: " + productName);
    }

}