package com.acural.acurestro.model;

public class Order {
    private String orderNo;
    private String billNo;
    private String tokenNo;
    private String invoiceNo;
    private String date;
    private String product;
    private double quantity;
    private int productID;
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
    public String customerName;
    private String customerEmail;
    private String customerAddress;
    private String customerNote;
    private String customerBirthDate;
    private String customerAnniversary;

    private boolean isMarkedCancelled = false;

    public boolean isMarkedCancelled() {
        return isMarkedCancelled;
    }

    public void setMarkedCancelled(boolean cancelled) {
        this.isMarkedCancelled = cancelled;
    }



    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public void setTokenNo(String tokenNo) {
        this.tokenNo = tokenNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public void setProductID(int productID) {
        this.productID = productID;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    public void setTotalAmountWithoutGST(double totalAmountWithoutGST) {
        this.totalAmountWithoutGST = totalAmountWithoutGST;
    }

    public void setCustomerMobileNo(String customerMobileNo) {
        this.customerMobileNo = customerMobileNo;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setOrderCashierName(String orderCashierName) {
        this.orderCashierName = orderCashierName;
    }

    public void setRupeeInWords(String rupeeInWords) {
        this.rupeeInWords = rupeeInWords;
    }

    public void setInvludeGST(double invludeGST) {
        this.invludeGST = invludeGST;
    }

    public void setFinalAmt(double finalAmt) {
        this.finalAmt = finalAmt;
    }

    public void setSettleAmt(double settleAmt) {
        this.settleAmt = settleAmt;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    // Constructor
    public Order(String orderNo, String billNo, String tokenNo, String invoiceNo, String date,
                 String product, double quantity, double rate, double totalAmountWithoutGST,
                 String customerMobileNo, String paymentMode, String paymentStatus, String orderCashierName, String rupeeInWords,
                 double invludeGST, double finalAmt, double settleAmt, String customerName, String customerEmail, String customerAddress,
                 String customerNote, String customerBirthDate, String customerAnniversary, int productID) {

        this.orderNo = orderNo;
        this.billNo = billNo;
        this.tokenNo = tokenNo;
        this.invoiceNo = invoiceNo;
        this.date = date;
        this.product = product;
        this.productID= productID;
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
        this.customerName= customerName;

        // NEW FIELDS
        this.customerEmail = customerEmail;
        this.customerAddress = customerAddress;
        this.customerNote = customerNote;
        this.customerBirthDate = customerBirthDate;
        this.customerAnniversary = customerAnniversary;
    }


    // Getters
    public String getOrderNo() { return orderNo; }
    public String getBillNo() { return billNo; }
    public String getTokenNo() { return tokenNo; }
    public String getInvoiceNo() { return invoiceNo; }
    public String getDate() { return date; }
    public String getProduct() { return product; }
    public double getQuantity() { return quantity; }
    public int getProductID() { return productID; }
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
    public String getcustomerName() {return customerName;}


    public String getCustomerEmail() { return customerEmail; }
    public String getCustomerAddress() { return customerAddress; }
    public String getCustomerNote() { return customerNote; }
    public String getCustomerBirthDate() { return customerBirthDate; }
    public String getCustomerAnniversary() { return customerAnniversary; }

}
