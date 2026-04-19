package com.example.acurestro.model;

public class Order {
    private String orderNo;
    private String billNo;
    private String tokenNo;
    private String invoiceNo;
    private String date;
    private String product;
    private int quantity;
    private double rate;
    private double totalAmountWithoutGST;
    private String customerMobileNo;
    private String paymentMode;
    private String paymentStatus;
    private String orderCashierName;
    public String rupeeInWords;
    public double invludeGST;
    public double finalAmt;
    public double settleAmt;

    // Constructor
    public Order(String orderNo, String billNo, String tokenNo, String invoiceNo, String date,
                 String product, int quantity, double rate, double totalAmountWithoutGST,
                 String customerMobileNo, String paymentMode, String paymentStatus, String orderCashierName, String rupeeInWords, double invludeGST, double finalAmt, double settleAmt) {
        this.orderNo = orderNo;
        this.billNo = billNo;
        this.tokenNo = tokenNo;
        this.invoiceNo = invoiceNo;
        this.date = date;
        this.product = product;
        this.quantity = quantity;
        this.rate = rate;
        this.totalAmountWithoutGST = totalAmountWithoutGST;
        this.customerMobileNo = customerMobileNo;
        this.paymentMode = paymentMode;
        this.paymentStatus = paymentStatus;
        this.orderCashierName= orderCashierName;
        this.rupeeInWords= rupeeInWords;
        this.invludeGST= invludeGST;
        this.finalAmt= finalAmt;
        this.settleAmt= settleAmt;
    }

    // Getters
    public String getOrderNo() { return orderNo; }
    public String getBillNo() { return billNo; }
    public String getTokenNo() { return tokenNo; }
    public String getInvoiceNo() { return invoiceNo; }
    public String getDate() { return date; }
    public String getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getRate() { return rate; }
    public double getTotalAmountWithoutGST() { return totalAmountWithoutGST; }
    public String getCustomerMobileNo() { return customerMobileNo; }
    public String getPaymentMode() { return paymentMode; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getOrderCashierName() {return orderCashierName;}
    public String getRupeeInWords() {return rupeeInWords;}
    public double getIncludeGST() {return invludeGST;}
    public double getFinalAmt() {return finalAmt;}
    public double getSettleAmt() {return settleAmt;}


}
