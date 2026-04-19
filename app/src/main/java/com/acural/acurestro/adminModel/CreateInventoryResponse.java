package com.acural.acurestro.adminModel;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class CreateInventoryResponse {

    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("inventory")
    @Expose
    private Inventory inventory;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public class Inventory {

        @SerializedName("outlet_id")
        @Expose
        private String outletId;
        @SerializedName("product_id")
        @Expose
        private String productId;
        @SerializedName("product_type")
        @Expose
        private String productType;
        @SerializedName("in_stock")
        @Expose
        private String inStock;
        @SerializedName("minimum_stock")
        @Expose
        private String minimumStock;
        @SerializedName("home_price")
        @Expose
        private String homePrice;
        @SerializedName("online_price")
        @Expose
        private String onlinePrice;
        @SerializedName("other_price")
        @Expose
        private String otherPrice;
        @SerializedName("out_stock")
        @Expose
        private Integer outStock;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("id")
        @Expose
        private Integer id;

        public String getOutletId() {
            return outletId;
        }

        public void setOutletId(String outletId) {
            this.outletId = outletId;
        }

        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public String getProductType() {
            return productType;
        }

        public void setProductType(String productType) {
            this.productType = productType;
        }

        public String getInStock() {
            return inStock;
        }

        public void setInStock(String inStock) {
            this.inStock = inStock;
        }

        public String getMinimumStock() {
            return minimumStock;
        }

        public void setMinimumStock(String minimumStock) {
            this.minimumStock = minimumStock;
        }

        public String getHomePrice() {
            return homePrice;
        }

        public void setHomePrice(String homePrice) {
            this.homePrice = homePrice;
        }

        public String getOnlinePrice() {
            return onlinePrice;
        }

        public void setOnlinePrice(String onlinePrice) {
            this.onlinePrice = onlinePrice;
        }

        public String getOtherPrice() {
            return otherPrice;
        }

        public void setOtherPrice(String otherPrice) {
            this.otherPrice = otherPrice;
        }

        public Integer getOutStock() {
            return outStock;
        }

        public void setOutStock(Integer outStock) {
            this.outStock = outStock;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

    }
}


