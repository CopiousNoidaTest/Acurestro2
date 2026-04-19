package com.acural.acurestro.adminModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class AddStockResponse {

    @SerializedName("inventories")
    @Expose
    private List<Inventory> inventories;

    public List<Inventory> getInventories() {
        return inventories;
    }

    public void setInventories(List<Inventory> inventories) {
        this.inventories = inventories;
    }

    public class Inventory {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("product_id")
        @Expose
        private Integer productId;
        @SerializedName("product_type")
        @Expose
        private Object productType;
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

        public Object getProductType() {
            return productType;
        }

        public void setProductType(Object productType) {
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

        public Product getProduct() {
            return product;
        }

        public void setProduct(Product product) {
            this.product = product;
        }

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
        private Object sellingPrice;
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

        public Object getSellingPrice() {
            return sellingPrice;
        }

        public void setSellingPrice(Object sellingPrice) {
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

}


