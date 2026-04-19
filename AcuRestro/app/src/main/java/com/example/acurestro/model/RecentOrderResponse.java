package com.example.acurestro.model;

public class RecentOrderResponse {
    private String orderNumber;
    private String paymentStatus;
    private String date;

    public RecentOrderResponse(String orderNumber, String paymentStatus, String date) {
        this.orderNumber = orderNumber;
        this.paymentStatus = paymentStatus;
        this.date = date;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getDate() {
        return date;
    }
}
