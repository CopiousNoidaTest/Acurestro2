package com.acural.acurestro.model;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;


public class CouponResponse {

    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("data")
    @Expose
    private List<Datum> data;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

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
    public class Datum {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("admin_id")
        @Expose
        private Integer adminId;
        @SerializedName("coupon_code")
        @Expose
        private String couponCode;
        @SerializedName("coupon_type")
        @Expose
        private String couponType;
        @SerializedName("maximum_amount")
        @Expose
        private String maximumAmount;
        @SerializedName("fixed_discount")
        @Expose
        private String fixedDiscount;
        @SerializedName("discount_percentage")
        @Expose
        private String discountPercentage;
        @SerializedName("total_amount")
        @Expose
        private String totalAmount;
        @SerializedName("product_id")
        @Expose
        private Integer productId;
        @SerializedName("product_discount_percentage")
        @Expose
        private String productDiscountPercentage;
        @SerializedName("product_discount_fixed")
        @Expose
        private String productDiscountFixed;
        @SerializedName("special_discount_percentage")
        @Expose
        private String specialDiscountPercentage;
        @SerializedName("special_discount_total_amount")
        @Expose
        private String specialDiscountTotalAmount;
        @SerializedName("offer_expiry")
        @Expose
        private String offerExpiry;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("description")
        @Expose
        private String description;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getAdminId() {
            return adminId;
        }

        public void setAdminId(Integer adminId) {
            this.adminId = adminId;
        }

        public String getCouponCode() {
            return couponCode;
        }

        public void setCouponCode(String couponCode) {
            this.couponCode = couponCode;
        }

        public String getCouponType() {
            return couponType;
        }

        public void setCouponType(String couponType) {
            this.couponType = couponType;
        }

        public String getMaximumAmount() {
            return maximumAmount;
        }

        public void setMaximumAmount(String maximumAmount) {
            this.maximumAmount = maximumAmount;
        }

        public String getFixedDiscount() {
            return fixedDiscount;
        }

        public void setFixedDiscount(String fixedDiscount) {
            this.fixedDiscount = fixedDiscount;
        }

        public String getDiscountPercentage() {
            return discountPercentage;
        }

        public void setDiscountPercentage(String discountPercentage) {
            this.discountPercentage = discountPercentage;
        }

        public String getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(String totalAmount) {
            this.totalAmount = totalAmount;
        }

        public Integer getProductId() {
            return productId;
        }

        public void setProductId(Integer productId) {
            this.productId = productId;
        }

        public String getProductDiscountPercentage() {
            return productDiscountPercentage;
        }

        public void setProductDiscountPercentage(String productDiscountPercentage) {
            this.productDiscountPercentage = productDiscountPercentage;
        }

        public String getProductDiscountFixed() {
            return productDiscountFixed;
        }

        public void setProductDiscountFixed(String productDiscountFixed) {
            this.productDiscountFixed = productDiscountFixed;
        }

        public String getSpecialDiscountPercentage() {
            return specialDiscountPercentage;
        }

        public void setSpecialDiscountPercentage(String specialDiscountPercentage) {
            this.specialDiscountPercentage = specialDiscountPercentage;
        }

        public String getSpecialDiscountTotalAmount() {
            return specialDiscountTotalAmount;
        }

        public void setSpecialDiscountTotalAmount(String specialDiscountTotalAmount) {
            this.specialDiscountTotalAmount = specialDiscountTotalAmount;
        }

        public String getOfferExpiry() {
            return offerExpiry;
        }

        public void setOfferExpiry(String offerExpiry) {
            this.offerExpiry = offerExpiry;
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

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

    }
}

