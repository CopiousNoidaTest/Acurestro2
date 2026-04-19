package com.example.acurestro.model;

public class OrderHistoryResponse {
    private String orderNo;
    private String status;
    private String date;

    public OrderHistoryResponse(String orderNo, String status, String date) {
        this.orderNo = orderNo;
        this.status = status;
        this.date = date;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public String getStatus() {
        return status;
    }

    public String getDate() {
        return date;
    }
}
