package com.acural.acurestro.utils;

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
        public static final String COLUMN_PRODUCT_ID = "product_ID";
        public static final String COLUMN_CATEGORY_OF_PRODUCT = "categoryName_Product";
        public static final String COLUMN_QUANTITY = "quantity";
        public static final String COLUMN_RATE = "rate";
        public static final String COLUMN_TOTAL_AMOUNT_WITHOUT_GST = "total_amount_without_gst";
        public static final String COLUMN_CUSTOMER_MOBILE_NO = "customer_mobile_no";
        public static final String COLUMN_PAYMENT_MODE = "payment_mode";
        public static final String COLUMN_PAYMENT_STATUS = "payment_status";
        public static final String COLUMN_CASHIER_NAME = "cashier_name";
        public static final String COLUMN_RUPEES_INWORDS = "rupees_inwords";
        public static final String COLUMN_AMOUNT_INCLUDING_GST = "including_gst";
        public static final String COLUMN_FINAL_AMOUNT = "final_amount";
        public static final String COLUMN_SETTLEMENT_AMOUNT = "settlement_amount";
        public static final String COLUMN_SYNC_STATUS = "sync_status";
        public static final String COLUMN_CANCEL_FLAG = "cancel_flag ";
        public static final String COLUMN_CUSTOMER_NAME = "customer_name";
        public static final String COLUMN_USER_ID = "user_ID";
        public static final String COLUMN_USER_PARENT_ID = "userParent_ID";
        public static final String COLUMN_USER_NAME = "userName";
        public static final String COLUMN_OUTLET_ID = "outletID";
        public static final String COLUMN_CUSTOMER_ADDRESS = "customerAddress";
        public static final String COLUMN_CUSTOMER_Email = "customerEmail";
        public static final String COLUMN_CUSTOMER_Birthday = "customerBirthday";
        public static final String COLUMN_CUSTOMER_Anniversary = "customerAnniversary";
        public static final String COLUMN_CUSTOMER_Notes = "customerNotes";
    }
}
