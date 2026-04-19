package com.acural.acurestro.adminModel;

public class ItemReports {

    String name;
    int quantity;
    double totalRate;
    String sellDate;
    String paymentMode;

    public ItemReports(String name, int quantity, double totalRate, String sellDate, String paymentMode) {
        this.name = name;
        this.quantity = quantity;
        this.totalRate = totalRate;
        this.sellDate = sellDate;
        this.paymentMode = paymentMode;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalRate() {
        return totalRate;
    }

    public String getSellDate() {
        return sellDate;
    }

    public String getPaymentMode() {
        return paymentMode;
    }
}


