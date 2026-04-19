package com.acural.acurestro.model;

import com.google.gson.annotations.SerializedName;

public class CancelOrderRequest {

    @SerializedName("order_no") // ✅ backend ko ye chahiye
    private String orderNo;

    public CancelOrderRequest(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }
}
