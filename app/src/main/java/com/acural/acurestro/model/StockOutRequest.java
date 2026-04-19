package com.acural.acurestro.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class StockOutRequest {

    @SerializedName("user_id")
    private int userId;

    @SerializedName("outlet_id")
    private String outletId;   // ⚠ MUST be int, not String

    @SerializedName("products")
    private List<StockOutProduct> products;

    public StockOutRequest(int userId, String outletId, List<StockOutProduct> products) {
        this.userId = userId;
        this.outletId = outletId;
        this.products = products;
    }
}

