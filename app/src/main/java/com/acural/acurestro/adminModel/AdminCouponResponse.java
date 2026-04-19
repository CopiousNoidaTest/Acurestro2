package com.acural.acurestro.adminModel;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class AdminCouponResponse {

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


