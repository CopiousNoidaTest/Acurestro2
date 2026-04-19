package com.acural.acurestro.model;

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

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
