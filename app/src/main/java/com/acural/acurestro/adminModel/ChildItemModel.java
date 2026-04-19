package com.acural.acurestro.adminModel;

public class ChildItemModel {
    private String name;
    private String price;

    // ✅ Constructor
    public ChildItemModel(String name, String price) {
        this.name = name;
        this.price = price;
    }

    // ✅ Getter and Setter Methods
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }
}
