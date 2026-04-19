package com.acural.acurestro.model;

public class ProductHis {
    private String name;
    private double price;
    private double quantity;

    public ProductHis(String name, double price, double quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
    public double getQuantity() { return quantity; }
    public double getTotal() { return price * quantity; }
}
