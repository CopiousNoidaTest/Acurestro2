package com.acural.acurestro.model;

public class Product {
    private int id;
    private String name;
    private double qty;
    private double price;
    private double rate;

    public Product(int id, String name, double qty, double price, double rate) {
        this.id = id;
        this.name = name;
        this.qty = qty;
        this.price = price;
        this.rate = rate;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getQty() { return qty; }
    public double getPrice() { return price; }
    public double getRate() { return rate; }
}

