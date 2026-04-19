package com.acural.acurestro.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ProductResponseSearch {

    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("product_id")
    @Expose
    private Integer productId;
    @SerializedName("outlet_id")
    @Expose
    private Integer outletId;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("selling_price")
    @Expose
    private String sellingPrice;
    @SerializedName("price1")
    @Expose
    private Object price1;
    @SerializedName("price2")
    @Expose
    private Object price2;
    @SerializedName("price3")
    @Expose
    private Object price3;
    @SerializedName("mrp")
    @Expose
    private double mrp;
    @SerializedName("discount")
    @Expose
    private Object discount;
    @SerializedName("best_saller_product")
    @Expose
    private String bestSallerProduct;
    @SerializedName("image")
    @Expose
    private String image;
    @SerializedName("created_at")
    @Expose
    private Object createdAt;
    @SerializedName("updated_at")
    @Expose
    private String updatedAt;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public Integer getOutletId() {
        return outletId;
    }

    public void setOutletId(Integer outletId) {
        this.outletId = outletId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(String sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public Object getPrice1() {
        return price1;
    }

    public void setPrice1(Object price1) {
        this.price1 = price1;
    }

    public Object getPrice2() {
        return price2;
    }

    public void setPrice2(Object price2) {
        this.price2 = price2;
    }

    public Object getPrice3() {
        return price3;
    }

    public void setPrice3(Object price3) {
        this.price3 = price3;
    }

    public double getMrp() {
        return mrp;
    }

    public void setMrp(double mrp) {
        this.mrp = mrp;
    }

    public Object getDiscount() {
        return discount;
    }

    public void setDiscount(Object discount) {
        this.discount = discount;
    }

    public String getBestSallerProduct() {
        return bestSallerProduct;
    }

    public void setBestSallerProduct(String bestSallerProduct) {
        this.bestSallerProduct = bestSallerProduct;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Object getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Object createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

}
