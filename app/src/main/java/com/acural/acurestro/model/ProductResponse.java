package com.acural.acurestro.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ProductResponse {

    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("data")
    @Expose
    private List<Datum> data;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Datum> getData() {
        return data;
    }

    public void setData(List<Datum> data) {
        this.data = data;
    }
    public static class Datum {

        @SerializedName("gst_type")
        @Expose
        private String gstType;

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("base_price")
        @Expose
        private String basePrice;
        @SerializedName("category_id")
        @Expose
        private Integer categoryId;
        @SerializedName("subcategory_id")
        @Expose
        private Integer subcategoryId;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("gst")
        @Expose
        private Integer gst;
        @SerializedName("mrp")
        @Expose
        private double mrp;

        @SerializedName("outlet_selling_price")
        @Expose
        private double outlet_selling_price;
        @SerializedName("image")
        @Expose
        private String image;
        @SerializedName("barcode")
        @Expose
        private Object barcode;
        @SerializedName("selling_price")
        @Expose
        private Object sellingPrice;

        @SerializedName("product_unit_type")
        @Expose
        private Object productUnitType;

        public String getGstType() {
            return gstType;
        }

        public void setGstType(String gstType) {
            this.gstType = gstType;
        }
        public double getOutlet_selling_price() {
            return outlet_selling_price;
        }

        public void setOutlet_selling_price(double outlet_selling_price) {
            this.outlet_selling_price = outlet_selling_price;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getBasePrice() {
            return basePrice;
        }

        public void setBasePrice(String basePrice) {
            this.basePrice = basePrice;
        }

        public Integer getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(Integer categoryId) {
            this.categoryId = categoryId;
        }

        public Integer getSubcategoryId() {
            return subcategoryId;
        }

        public void setSubcategoryId(Integer subcategoryId) {
            this.subcategoryId = subcategoryId;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }

        public Integer getGst() {
            return gst;
        }

        public void setGst(Integer gst) {
            this.gst = gst;
        }

        public double getMrp() {
            return mrp;
        }

        public void setMrp(double mrp) {
            this.mrp = mrp;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public Object getBarcode() {
            return barcode;
        }

        public void setBarcode(Object barcode) {
            this.barcode = barcode;
        }

        public Object  getProductUnitType() {
            return productUnitType;
        }

        public void setProductUnitType(Object  productUnitType) {
            this.productUnitType = productUnitType;
        }

        public Object getSellingPrice() {
            return sellingPrice;
        }

        public void setSellingPrice(Object sellingPrice) {
            this.sellingPrice = sellingPrice;
        }

    }


}
