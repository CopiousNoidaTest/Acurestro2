package com.acural.acurestro.adminModel;

public class CategoryReportModel {
    private String categoryName;
    private double totalPrice;
    private int quantity; // 👈 add this

    public CategoryReportModel(String categoryName, double totalPrice, int quantity) {
        this.categoryName = categoryName;
        this.totalPrice = totalPrice;
        this.quantity = quantity;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public int getQuantity() {
        return quantity;
    }
}


