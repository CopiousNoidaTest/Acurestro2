package com.acural.acurestro.adminModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class StockTransferResponse {

    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("from_inventory")
    @Expose
    private FromInventory fromInventory;
    @SerializedName("to_inventory")
    @Expose
    private ToInventory toInventory;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public FromInventory getFromInventory() {
        return fromInventory;
    }

    public void setFromInventory(FromInventory fromInventory) {
        this.fromInventory = fromInventory;
    }

    public ToInventory getToInventory() {
        return toInventory;
    }

    public void setToInventory(ToInventory toInventory) {
        this.toInventory = toInventory;
    }

    public class FromInventory {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("product_id")
        @Expose
        private Integer productId;
        @SerializedName("product_type")
        @Expose
        private String productType;
        @SerializedName("product_unit")
        @Expose
        private Object productUnit;
        @SerializedName("minimum_stock")
        @Expose
        private Integer minimumStock;
        @SerializedName("in_stock")
        @Expose
        private Integer inStock;
        @SerializedName("out_stock")
        @Expose
        private Integer outStock;
        @SerializedName("home_price")
        @Expose
        private Object homePrice;
        @SerializedName("online_price")
        @Expose
        private Object onlinePrice;
        @SerializedName("other_price")
        @Expose
        private Object otherPrice;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("outlet_id")
        @Expose
        private Integer outletId;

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

        public String getProductType() {
            return productType;
        }

        public void setProductType(String productType) {
            this.productType = productType;
        }

        public Object getProductUnit() {
            return productUnit;
        }

        public void setProductUnit(Object productUnit) {
            this.productUnit = productUnit;
        }

        public Integer getMinimumStock() {
            return minimumStock;
        }

        public void setMinimumStock(Integer minimumStock) {
            this.minimumStock = minimumStock;
        }

        public Integer getInStock() {
            return inStock;
        }

        public void setInStock(Integer inStock) {
            this.inStock = inStock;
        }

        public Integer getOutStock() {
            return outStock;
        }

        public void setOutStock(Integer outStock) {
            this.outStock = outStock;
        }

        public Object getHomePrice() {
            return homePrice;
        }

        public void setHomePrice(Object homePrice) {
            this.homePrice = homePrice;
        }

        public Object getOnlinePrice() {
            return onlinePrice;
        }

        public void setOnlinePrice(Object onlinePrice) {
            this.onlinePrice = onlinePrice;
        }

        public Object getOtherPrice() {
            return otherPrice;
        }

        public void setOtherPrice(Object otherPrice) {
            this.otherPrice = otherPrice;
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

        public Integer getOutletId() {
            return outletId;
        }

        public void setOutletId(Integer outletId) {
            this.outletId = outletId;
        }

    }

    public class ToInventory {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("product_id")
        @Expose
        private Integer productId;
        @SerializedName("product_type")
        @Expose
        private String productType;
        @SerializedName("product_unit")
        @Expose
        private Object productUnit;
        @SerializedName("minimum_stock")
        @Expose
        private Integer minimumStock;
        @SerializedName("in_stock")
        @Expose
        private Integer inStock;
        @SerializedName("out_stock")
        @Expose
        private Integer outStock;
        @SerializedName("home_price")
        @Expose
        private Object homePrice;
        @SerializedName("online_price")
        @Expose
        private Object onlinePrice;
        @SerializedName("other_price")
        @Expose
        private Object otherPrice;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("outlet_id")
        @Expose
        private Integer outletId;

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

        public String getProductType() {
            return productType;
        }

        public void setProductType(String productType) {
            this.productType = productType;
        }

        public Object getProductUnit() {
            return productUnit;
        }

        public void setProductUnit(Object productUnit) {
            this.productUnit = productUnit;
        }

        public Integer getMinimumStock() {
            return minimumStock;
        }

        public void setMinimumStock(Integer minimumStock) {
            this.minimumStock = minimumStock;
        }

        public Integer getInStock() {
            return inStock;
        }

        public void setInStock(Integer inStock) {
            this.inStock = inStock;
        }

        public Integer getOutStock() {
            return outStock;
        }

        public void setOutStock(Integer outStock) {
            this.outStock = outStock;
        }

        public Object getHomePrice() {
            return homePrice;
        }

        public void setHomePrice(Object homePrice) {
            this.homePrice = homePrice;
        }

        public Object getOnlinePrice() {
            return onlinePrice;
        }

        public void setOnlinePrice(Object onlinePrice) {
            this.onlinePrice = onlinePrice;
        }

        public Object getOtherPrice() {
            return otherPrice;
        }

        public void setOtherPrice(Object otherPrice) {
            this.otherPrice = otherPrice;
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

        public Integer getOutletId() {
            return outletId;
        }

        public void setOutletId(Integer outletId) {
            this.outletId = outletId;
        }

    }

}



