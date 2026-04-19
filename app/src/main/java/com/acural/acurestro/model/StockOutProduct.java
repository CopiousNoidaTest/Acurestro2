package com.acural.acurestro.model;

import com.google.gson.annotations.SerializedName;

public class StockOutProduct {

    @SerializedName("product_id")
    private int productId;

    @SerializedName("quantity")
    private double quantity;

    @SerializedName("reason")
    private String reason;

    public StockOutProduct(int productId, double quantity, String reason) {
        this.productId = productId;
        this.quantity = quantity;
        this.reason = reason;
    }
}



