package com.acural.acurestro.adminModel;

import com.google.gson.annotations.SerializedName;

public class OrderItemSync {

    private String product_name;
    private double  quantity;
    @SerializedName("product_id")
    private int productID;
    private double product_price;
    private double product_total_amount;
    private double total_amount_without_gst;
    // Constructor, Getters & Setters


    public OrderItemSync(String product_name, double  quantity, int productID,
                         double product_price, double product_total_amount, double total_amount_without_gst) {
        this.product_name = product_name;
        this.quantity = quantity;
        this.productID = productID;
        this.product_price = product_price;
        this.product_total_amount = product_total_amount;
        this.total_amount_without_gst = total_amount_without_gst;
    }


    public int getProductID() {
        return productID;
    }

    public void setProductID(int productID) {
        this.productID = productID;
    }

    public String getProduct_name() {
        return product_name;
    }

    public void setProduct_name(String product_name) {
        this.product_name = product_name;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public double getProduct_price() {
        return product_price;
    }

    public void setProduct_price(double product_price) {
        this.product_price = product_price;
    }

    public double getProduct_total_amount() {
        return product_total_amount;
    }

    public void setProduct_total_amount(double product_total_amount) {
        this.product_total_amount = product_total_amount;
    }

    public double getTotal_amount_without_gst() {
        return total_amount_without_gst;
    }

    public void setTotal_amount_without_gst(double total_amount_without_gst) {
        this.total_amount_without_gst = total_amount_without_gst;
    }
}
