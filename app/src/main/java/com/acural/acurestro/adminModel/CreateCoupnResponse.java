package com.acural.acurestro.adminModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class CreateCoupnResponse {

    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("coupon")
    @Expose
    private Coupon coupon;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Coupon getCoupon() {
        return coupon;
    }

    public void setCoupon(Coupon coupon) {
        this.coupon = coupon;
    }


    public class Coupon {

        @SerializedName("admin_id")
        @Expose
        private String adminId;
        @SerializedName("coupon_code")
        @Expose
        private String couponCode;
        @SerializedName("coupon_type")
        @Expose
        private String couponType;
        @SerializedName("offer_expiry")
        @Expose
        private String offerExpiry;
        @SerializedName("maximum_amount")
        @Expose
        private Object maximumAmount;
        @SerializedName("discount_percentage")
        @Expose
        private Object discountPercentage;
        @SerializedName("total_amount")
        @Expose
        private Object totalAmount;
        @SerializedName("product_id")
        @Expose
        private Object productId;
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
        @SerializedName("description")
        @Expose
        private String description;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("id")
        @Expose
        private Integer id;

        public String getAdminId() {
            return adminId;
        }

        public void setAdminId(String adminId) {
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

        public String getOfferExpiry() {
            return offerExpiry;
        }

        public void setOfferExpiry(String offerExpiry) {
            this.offerExpiry = offerExpiry;
        }

        public Object getMaximumAmount() {
            return maximumAmount;
        }

        public void setMaximumAmount(Object maximumAmount) {
            this.maximumAmount = maximumAmount;
        }

        public Object getDiscountPercentage() {
            return discountPercentage;
        }

        public void setDiscountPercentage(Object discountPercentage) {
            this.discountPercentage = discountPercentage;
        }

        public Object getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(Object totalAmount) {
            this.totalAmount = totalAmount;
        }

        public Object getProductId() {
            return productId;
        }

        public void setProductId(Object productId) {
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

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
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
