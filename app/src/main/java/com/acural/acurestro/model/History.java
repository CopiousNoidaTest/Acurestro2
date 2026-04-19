
//
//public class History {
//
//    private String historyOrderNo;
//    private String HistoryBillNo;
//    private String historyTokenNo;
//    private String historyInvoiceNo;
//    private String historyDate;
//    private String historyProduct;
//    private double historyQuantity;
//    private double historyRate;
//    private double historyTotalAmountWithoutGST;
//    private String historyCustomerMobileNo;
//    private String historyPaymentMode;
//    private String historyPaymentStatus;
//    private String historyOrderCashierName;
//    public String historyRupeeInWords;
//    public double historyInvludeGST;
//    public double historyFinalAmt;
//    public double historySettleAmt;
//
//    public History(String historyOrderNo, String historyBillNo, String historyTokenNo, String historyInvoiceNo, String historyDate, String historyProduct, double historyQuantity, double historyRate, double historyTotalAmountWithoutGST, String historyCustomerMobileNo, String historyPaymentMode, String historyPaymentStatus, String historyOrderCashierName, String historyRupeeInWords, double historyInvludeGST, double historyFinalAmt, double historySettleAmt) {
//        this.historyOrderNo = historyOrderNo;
//        HistoryBillNo = historyBillNo;
//        this.historyTokenNo = historyTokenNo;
//        this.historyInvoiceNo = historyInvoiceNo;
//        this.historyDate = historyDate;
//        this.historyProduct = historyProduct;
//        this.historyQuantity = historyQuantity;
//        this.historyRate = historyRate;
//        this.historyTotalAmountWithoutGST = historyTotalAmountWithoutGST;
//        this.historyCustomerMobileNo = historyCustomerMobileNo;
//        this.historyPaymentMode = historyPaymentMode;
//        this.historyPaymentStatus = historyPaymentStatus;
//        this.historyOrderCashierName = historyOrderCashierName;
//        this.historyRupeeInWords = historyRupeeInWords;
//        this.historyInvludeGST = historyInvludeGST;
//        this.historyFinalAmt = historyFinalAmt;
//        this.historySettleAmt = historySettleAmt;
//    }
//
//    public String getHistoryOrderNo() {
//        return historyOrderNo;
//    }
//
//    public String getHistoryBillNo() {
//        return HistoryBillNo;
//    }
//
//    public String getHistoryTokenNo() {
//        return historyTokenNo;
//    }
//
//    public String getHistoryInvoiceNo() {
//        return historyInvoiceNo;
//    }
//
//    public String getHistoryDate() {
//        return historyDate;
//    }
//
//    public String getHistoryProduct() {
//        return historyProduct;
//    }
//
//    public double getHistoryQuantity() {
//        return historyQuantity;
//    }
//
//    public double getHistoryRate() {
//        return historyRate;
//    }
//
//    public double getHistoryTotalAmountWithoutGST() {
//        return historyTotalAmountWithoutGST;
//    }
//
//    public String getHistoryCustomerMobileNo() {
//        return historyCustomerMobileNo;
//    }
//
//    public String getHistoryPaymentMode() {
//        return historyPaymentMode;
//    }
//
//    public String getHistoryPaymentStatus() {
//        return historyPaymentStatus;
//    }
//
//    public String getHistoryOrderCashierName() {
//        return historyOrderCashierName;
//    }
//
//    public String getHistoryRupeeInWords() {
//        return historyRupeeInWords;
//    }
//
//    public double getHistoryInvludeGST() {
//        return historyInvludeGST;
//    }
//
//    public double getHistoryFinalAmt() {
//        return historyFinalAmt;
//    }
//
//    public double getHistorySettleAmt() {
//        return historySettleAmt;
//    }
//}



//Manish



package com.acural.acurestro.model;

import android.os.Parcel;
import android.os.Parcelable;

public class History implements Parcelable {

    private String historyOrderNo;
    private String HistoryBillNo;
    private String historyTokenNo;
    private String historyInvoiceNo;
    private String historyDate;
    private String historyProduct;
    private double historyQuantity;
    private double historyRate;
    private double historyTotalAmountWithoutGST;
    private String historyCustomerMobileNo;
    private String historyPaymentMode;
    private String historyPaymentStatus;
    private String historyOrderCashierName;
    public String historyRupeeInWords;
    public double historyInvludeGST;
    public double historyFinalAmt;
    public double historySettleAmt;

    public History(String historyOrderNo, String historyBillNo, String historyTokenNo, String historyInvoiceNo, String historyDate,
                   String historyProduct, double historyQuantity, double historyRate,
                   double historyTotalAmountWithoutGST, String historyCustomerMobileNo, String historyPaymentMode,
                   String historyPaymentStatus, String historyOrderCashierName, String historyRupeeInWords,
                   double historyInvludeGST, double historyFinalAmt, double historySettleAmt) {

        this.historyOrderNo = historyOrderNo;
        this.HistoryBillNo = historyBillNo;
        this.historyTokenNo = historyTokenNo;
        this.historyInvoiceNo = historyInvoiceNo;
        this.historyDate = historyDate;
        this.historyProduct = historyProduct;
        this.historyQuantity = historyQuantity;
        this.historyRate = historyRate;
        this.historyTotalAmountWithoutGST = historyTotalAmountWithoutGST;
        this.historyCustomerMobileNo = historyCustomerMobileNo;
        this.historyPaymentMode = historyPaymentMode;
        this.historyPaymentStatus = historyPaymentStatus;
        this.historyOrderCashierName = historyOrderCashierName;
        this.historyRupeeInWords = historyRupeeInWords;
        this.historyInvludeGST = historyInvludeGST;
        this.historyFinalAmt = historyFinalAmt;
        this.historySettleAmt = historySettleAmt;
    }

    // -------- Parcelable Constructor ----------
    protected History(Parcel in) {
        historyOrderNo = in.readString();
        HistoryBillNo = in.readString();
        historyTokenNo = in.readString();
        historyInvoiceNo = in.readString();
        historyDate = in.readString();
        historyProduct = in.readString();
        historyQuantity = in.readDouble();
        historyRate = in.readDouble();
        historyTotalAmountWithoutGST = in.readDouble();
        historyCustomerMobileNo = in.readString();
        historyPaymentMode = in.readString();
        historyPaymentStatus = in.readString();
        historyOrderCashierName = in.readString();
        historyRupeeInWords = in.readString();
        historyInvludeGST = in.readDouble();
        historyFinalAmt = in.readDouble();
        historySettleAmt = in.readDouble();
    }

    // -------- Parcelable Creator ----------
    public static final Creator<History> CREATOR = new Creator<History>() {
        @Override
        public History createFromParcel(Parcel in) {
            return new History(in);
        }

        @Override
        public History[] newArray(int size) {
            return new History[size];
        }
    };

    // -------- Write Data to Parcel ----------
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(historyOrderNo);
        dest.writeString(HistoryBillNo);
        dest.writeString(historyTokenNo);
        dest.writeString(historyInvoiceNo);
        dest.writeString(historyDate);
        dest.writeString(historyProduct);
        dest.writeDouble(historyQuantity);
        dest.writeDouble(historyRate);
        dest.writeDouble(historyTotalAmountWithoutGST);
        dest.writeString(historyCustomerMobileNo);
        dest.writeString(historyPaymentMode);
        dest.writeString(historyPaymentStatus);
        dest.writeString(historyOrderCashierName);
        dest.writeString(historyRupeeInWords);
        dest.writeDouble(historyInvludeGST);
        dest.writeDouble(historyFinalAmt);
        dest.writeDouble(historySettleAmt);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    // -------- Getters ----------
    public String getHistoryOrderNo() { return historyOrderNo; }
    public String getHistoryBillNo() { return HistoryBillNo; }
    public String getHistoryTokenNo() { return historyTokenNo; }
    public String getHistoryInvoiceNo() { return historyInvoiceNo; }
    public String getHistoryDate() { return historyDate; }
    public String getHistoryProduct() { return historyProduct; }
    public double getHistoryQuantity() { return historyQuantity; }
    public double getHistoryRate() { return historyRate; }
    public double getHistoryTotalAmountWithoutGST() { return historyTotalAmountWithoutGST; }
    public String getHistoryCustomerMobileNo() { return historyCustomerMobileNo; }
    public String getHistoryPaymentMode() { return historyPaymentMode; }
    public String getHistoryPaymentStatus() { return historyPaymentStatus; }
    public String getHistoryOrderCashierName() { return historyOrderCashierName; }
    public String getHistoryRupeeInWords() { return historyRupeeInWords; }
    public double getHistoryInvludeGST() { return historyInvludeGST; }
    public double getHistoryFinalAmt() { return historyFinalAmt; }
    public double getHistorySettleAmt() { return historySettleAmt; }
}
