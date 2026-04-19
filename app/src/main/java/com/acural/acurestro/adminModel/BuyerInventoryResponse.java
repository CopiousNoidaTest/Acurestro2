package com.acural.acurestro.adminModel;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class BuyerInventoryResponse {

    @SerializedName("stockInSuppliers")
    @Expose
    private List<StockInSupplier> stockInSuppliers;

    public List<StockInSupplier> getStockInSuppliers() {
        return stockInSuppliers;
    }

    public void setStockInSuppliers(List<StockInSupplier> stockInSuppliers) {
        this.stockInSuppliers = stockInSuppliers;
    }

    public class Product {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("base_price")
        @Expose
        private String basePrice;
        @SerializedName("subcategory_id")
        @Expose
        private Integer subcategoryId;
        @SerializedName("category_id")
        @Expose
        private Integer categoryId;
        @SerializedName("mrp")
        @Expose
        private String mrp;
        @SerializedName("gst_type")
        @Expose
        private String gstType;
        @SerializedName("gst")
        @Expose
        private String gst;
        @SerializedName("image")
        @Expose
        private String image;
        @SerializedName("barcode")
        @Expose
        private Object barcode;
        @SerializedName("best_saller_product")
        @Expose
        private String bestSallerProduct;
        @SerializedName("selling_price")
        @Expose
        private String sellingPrice;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("product_unit_type")
        @Expose
        private String productUnitType;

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

        public Integer getSubcategoryId() {
            return subcategoryId;
        }

        public void setSubcategoryId(Integer subcategoryId) {
            this.subcategoryId = subcategoryId;
        }

        public Integer getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(Integer categoryId) {
            this.categoryId = categoryId;
        }

        public String getMrp() {
            return mrp;
        }

        public void setMrp(String mrp) {
            this.mrp = mrp;
        }

        public String getGstType() {
            return gstType;
        }

        public void setGstType(String gstType) {
            this.gstType = gstType;
        }

        public String getGst() {
            return gst;
        }

        public void setGst(String gst) {
            this.gst = gst;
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

        public String getBestSallerProduct() {
            return bestSallerProduct;
        }

        public void setBestSallerProduct(String bestSallerProduct) {
            this.bestSallerProduct = bestSallerProduct;
        }

        public String getSellingPrice() {
            return sellingPrice;
        }

        public void setSellingPrice(String sellingPrice) {
            this.sellingPrice = sellingPrice;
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

        public String getProductUnitType() {
            return productUnitType;
        }

        public void setProductUnitType(String productUnitType) {
            this.productUnitType = productUnitType;
        }

    }

    public class StockInSupplier {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("product_id")
        @Expose
        private Integer productId;
        @SerializedName("type")
        @Expose
        private String type;
        @SerializedName("quantity")
        @Expose
        private Integer quantity;
        @SerializedName("reason")
        @Expose
        private String reason;
        @SerializedName("user_id")
        @Expose
        private Integer userId;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("address")
        @Expose
        private String address;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("outlet_id")
        @Expose
        private Integer outletId;
        @SerializedName("product")
        @Expose
        private Product product;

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

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public Integer getUserId() {
            return userId;
        }

        public void setUserId(Integer userId) {
            this.userId = userId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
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

        public Product getProduct() {
            return product;
        }

        public void setProduct(Product product) {
            this.product = product;
        }

    }
}

