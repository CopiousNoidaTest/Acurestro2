package com.example.acurestro.model;

public class History {

    private String historyOrderNo;
    private String HistoryBillNo;
    private String historyTokenNo;
    private String historyInvoiceNo;
    private String historyDate;
    private String historyProduct;
    private int historyQuantity;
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

    public History(String historyOrderNo, String historyBillNo, String historyTokenNo, String historyInvoiceNo, String historyDate, String historyProduct, int historyQuantity, double historyRate, double historyTotalAmountWithoutGST, String historyCustomerMobileNo, String historyPaymentMode, String historyPaymentStatus, String historyOrderCashierName, String historyRupeeInWords, double historyInvludeGST, double historyFinalAmt, double historySettleAmt) {
        this.historyOrderNo = historyOrderNo;
        HistoryBillNo = historyBillNo;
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

    public String getHistoryOrderNo() {
        return historyOrderNo;
    }

    public String getHistoryBillNo() {
        return HistoryBillNo;
    }

    public String getHistoryTokenNo() {
        return historyTokenNo;
    }

    public String getHistoryInvoiceNo() {
        return historyInvoiceNo;
    }

    public String getHistoryDate() {
        return historyDate;
    }

    public String getHistoryProduct() {
        return historyProduct;
    }

    public int getHistoryQuantity() {
        return historyQuantity;
    }

    public double getHistoryRate() {
        return historyRate;
    }

    public double getHistoryTotalAmountWithoutGST() {
        return historyTotalAmountWithoutGST;
    }

    public String getHistoryCustomerMobileNo() {
        return historyCustomerMobileNo;
    }

    public String getHistoryPaymentMode() {
        return historyPaymentMode;
    }

    public String getHistoryPaymentStatus() {
        return historyPaymentStatus;
    }

    public String getHistoryOrderCashierName() {
        return historyOrderCashierName;
    }

    public String getHistoryRupeeInWords() {
        return historyRupeeInWords;
    }

    public double getHistoryInvludeGST() {
        return historyInvludeGST;
    }

    public double getHistoryFinalAmt() {
        return historyFinalAmt;
    }

    public double getHistorySettleAmt() {
        return historySettleAmt;
    }
}
