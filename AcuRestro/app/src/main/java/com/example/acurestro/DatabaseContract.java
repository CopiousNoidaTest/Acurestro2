package com.example.acurestro;

public final class DatabaseContract {
    private DatabaseContract() {}  // Prevent instantiation

    public static class DataTable {
        public static final String TABLE_NAME = "AcuRestro";
        public static final String _ID = "_id";
        public static final String COLUMN_ORDERNO = "order_no";
        public static final String COLUMN_BILLNO = "bill_no";
        public static final String COLUMN_TOKENNO = "token_no";
        public static final String COLUMN_INVOICE_NO = "invoice_no";
        public static final String COLUMN_DATE = "order_date";
        public static final String COLUMN_PRODUCT = "product_name";
        public static final String COLUMN_QUANTITY = "quantity";
        public static final String COLUMN_RATE = "rate";
        public static final String COLUMN_TOTAL_AMOUNT_WITHOUT_GST = "total_amount_without_gst";
        public static final String COLUMN_CUSTOMER_MOBILE_NO = "customer_mobile_no";
        public static final String COLUMN_PAYMENT_MODE = "payment_mode";
        public static final String COLUMN_PAYMENT_STATUS = "payment_status";
        public static final String COLUMN_CASHIER_NAME = "cashier_name";
        public static final String COLUMN_RUPEES_INWORDS = "rupees_inwords";

        // ✅ 5 Extra Columns Added
        public static final String COLUMN_AMOUNT_INCLUDING_GST = "including_gst";
        public static final String COLUMN_FINAL_AMOUNT = "final_amount";
        public static final String COLUMN_SETTLEMENT_AMOUNT = "settlement_amount";
        public static final String COLUMN_EXTRA4 = "extra_column4";
        public static final String COLUMN_EXTRA5 = "extra_column5";
    }
}
