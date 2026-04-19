package com.acural.acurestro.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class LoginResponse {

    @SerializedName("massage")
    @Expose
    private String massage;

    @SerializedName("token")
    @Expose
    private String token;

    @SerializedName("user")
    @Expose
    private User user;

    @SerializedName("admin_details")
    @Expose
    private AdminDetail adminDetails;

    @SerializedName("company_logo")
    @Expose
    private String companyLogo;

    @SerializedName("outlet_id")
    @Expose
    private String outletId;

    // ✅ New GST Config Section
    @SerializedName("gst-config")
    @Expose
    private GstConfig gstConfig;

    // ⭐ NEW FIELD ADDED (EXACT NAME FROM BACKEND)
    @SerializedName("outlet_Details")
    @Expose
    private OutletDetails outletDetails;

    public OutletDetails getOutletDetails() {
        return outletDetails;
    }

    public void setOutletDetails(OutletDetails outletDetails) {
        this.outletDetails = outletDetails;
    }

    public GstConfig getGstConfig() {
        return gstConfig;
    }

    public void setGstConfig(GstConfig gstConfig) {
        this.gstConfig = gstConfig;
    }

    public String getOutletId() { return outletId; }
    public void setOutletId(String outletId) { this.outletId = outletId; }

    public String getMassage() {
        return massage;
    }

    public void setMassage(String massage) {
        this.massage = massage;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public AdminDetail getAdminDetails() {
        return adminDetails;
    }

    public void setAdminDetails(AdminDetail adminDetails) {
        this.adminDetails = adminDetails;
    }

    public String getCompanyLogo() {
        return companyLogo;
    }

    public void setCompanyLogo(String companyLogo) {
        this.companyLogo = companyLogo;
    }

    // ------------------- GST CONFIG CLASS -------------------
    public static class GstConfig {
        @SerializedName("id")
        @Expose
        private int id;

        @SerializedName("admin_id")
        @Expose
        private int adminId;

        @SerializedName("gst_type")
        @Expose
        private String gstType;

        @SerializedName("gst_rate")
        @Expose
        private String gstRate;

        @SerializedName("created_at")
        @Expose
        private String createdAt;

        @SerializedName("updated_at")
        @Expose
        private String updatedAt;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public int getAdminId() { return adminId; }
        public void setAdminId(int adminId) { this.adminId = adminId; }

        public String getGstType() { return gstType; }
        public void setGstType(String gstType) { this.gstType = gstType; }

        public String getGstRate() { return gstRate; }
        public void setGstRate(String gstRate) { this.gstRate = gstRate; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

        public String getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    }

    // ------------------- USER CLASS -------------------
    public class User {
        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("parent_id")
        @Expose
        private Integer parentId;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("email")
        @Expose
        private String email;
        @SerializedName("phone")
        @Expose
        private String phone;
        @SerializedName("address")
        @Expose
        private String address;
        @SerializedName("status")
        @Expose
        private String status;
        @SerializedName("role")
        @Expose
        private String role;
        @SerializedName("city")
        @Expose
        private String city;
        @SerializedName("state")
        @Expose
        private String state;
        @SerializedName("pincode")
        @Expose
        private Object pincode;
        @SerializedName("gst_number")
        @Expose
        private Object gstNumber;
        @SerializedName("shop_type")
        @Expose
        private Object shopType;
        @SerializedName("company_name")
        @Expose
        private Object companyName;
        @SerializedName("email_verified_at")
        @Expose
        private Object emailVerifiedAt;
        @SerializedName("two_factor_confirmed_at")
        @Expose
        private Object twoFactorConfirmedAt;
        @SerializedName("current_team_id")
        @Expose
        private Object currentTeamId;
        @SerializedName("profile_photo_path")
        @Expose
        private Object profilePhotoPath;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("token")
        @Expose
        private Object token;
        @SerializedName("profile_photo_url")
        @Expose
        private String profilePhotoUrl;

        @SerializedName("outlet_id")
        @Expose
        private String outletId;

        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        public String getParentIdAsString() {
            return parentId != null ? String.valueOf(parentId) : "";
        }
        public void setParentIdAsString(Integer parentId) { this.parentId = parentId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public Object getGstNumber() { return gstNumber; }
        public void setGstNumber(Object gstNumber) { this.gstNumber = gstNumber; }
        public Object getShopType() { return shopType; }
        public void setShopType(Object shopType) { this.shopType = shopType; }
        public Object getCompanyName() { return companyName; }
        public void setCompanyName(Object companyName) { this.companyName = companyName; }
        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
        public String getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
        public Object getToken() { return token; }
        public void setToken(Object token) { this.token = token; }
        public String getProfilePhotoUrl() { return profilePhotoUrl; }
        public void setProfilePhotoUrl(String profilePhotoUrl) { this.profilePhotoUrl = profilePhotoUrl; }
        public String getOutletId() { return outletId; }
        public void setOutletId(String outletId) { this.outletId = outletId; }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }
    }

    // ------------------- ADMIN CLASS -------------------
    public class AdminDetail {
        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("parent_id")
        @Expose
        private Integer parentId;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("email")
        @Expose
        private String email;
        @SerializedName("phone")
        @Expose
        private String phone;
        @SerializedName("address")
        @Expose
        private String address;
        @SerializedName("status")
        @Expose
        private String status;
        @SerializedName("role")
        @Expose
        private String role;
        @SerializedName("gst_number")
        @Expose
        private String gstNumber;
        @SerializedName("shop_type")
        @Expose
        private String shopType;
        @SerializedName("company_name")
        @Expose
        private String companyName;
        @SerializedName("email_verified_at")
        @Expose
        private Object emailVerifiedAt;
        @SerializedName("two_factor_confirmed_at")
        @Expose
        private Object twoFactorConfirmedAt;
        @SerializedName("current_team_id")
        @Expose
        private Object currentTeamId;
        @SerializedName("profile_photo_path")
        @Expose
        private Object profilePhotoPath;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("token")
        @Expose
        private Object token;
        @SerializedName("profile_photo_url")
        @Expose
        private String profilePhotoUrl;

        @SerializedName("outlet_id")
        @Expose
        private Object outletId;

        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        public Integer getParentId() { return parentId; }
        public void setParentId(Integer parentId) { this.parentId = parentId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getGstNumber() { return gstNumber; }
        public void setGstNumber(String gstNumber) { this.gstNumber = gstNumber; }
        public String getShopType() { return shopType; }
        public void setShopType(String shopType) { this.shopType = shopType; }
        public String getCompanyName() { return companyName; }
        public void setCompanyName(String companyName) { this.companyName = companyName; }
        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
        public String getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
        public Object getToken() { return token; }
        public void setToken(Object token) { this.token = token; }
        public String getProfilePhotoUrl() { return profilePhotoUrl; }
        public void setProfilePhotoUrl(String profilePhotoUrl) { this.profilePhotoUrl = profilePhotoUrl; }
        public Object getOutletId() { return outletId; }
        public void setOutletId(Object outletId) { this.outletId = outletId; }
    }



    public class OutletDetails {

        @SerializedName("id")
        @Expose
        private Integer id;

        @SerializedName("name")
        @Expose
        private String name;

        @SerializedName("admin_id")
        @Expose
        private String adminId;

        @SerializedName("address")
        @Expose
        private String address;

        @SerializedName("city")
        @Expose
        private String city;

        @SerializedName("state")
        @Expose
        private String state;

        @SerializedName("pincode")
        @Expose
        private String pincode;

        @SerializedName("outlets_manager_name")
        @Expose
        private String outletsManagerName;

        @SerializedName("outlets_manager_phone")
        @Expose
        private String outletsManagerPhone;

        @SerializedName("outlets_manager_email")
        @Expose
        private String outletsManagerEmail;

        @SerializedName("outlet_status")
        @Expose
        private Integer outletStatus;

        @SerializedName("address2")
        @Expose
        private String address2;

        @SerializedName("address3")
        @Expose
        private String address3;

        @SerializedName("col4")
        @Expose
        private Object col4;

        @SerializedName("created_at")
        @Expose
        private String createdAt;

        @SerializedName("updated_at")
        @Expose
        private String updatedAt;

        // ---------------- GETTERS & SETTERS ----------------

        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getAdminId() { return adminId; }
        public void setAdminId(String adminId) { this.adminId = adminId; }

        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getState() { return state; }
        public void setState(String state) { this.state = state; }

        public String getPincode() { return pincode; }
        public void setPincode(String pincode) { this.pincode = pincode; }

        public String getOutletsManagerName() { return outletsManagerName; }
        public void setOutletsManagerName(String outletsManagerName) { this.outletsManagerName = outletsManagerName; }

        public String getOutletsManagerPhone() { return outletsManagerPhone; }
        public void setOutletsManagerPhone(String outletsManagerPhone) { this.outletsManagerPhone = outletsManagerPhone; }

        public String getOutletsManagerEmail() { return outletsManagerEmail; }
        public void setOutletsManagerEmail(String outletsManagerEmail) { this.outletsManagerEmail = outletsManagerEmail; }

        public Integer getOutletStatus() { return outletStatus; }
        public void setOutletStatus(Integer outletStatus) { this.outletStatus = outletStatus; }

        public String getAddress2() { return address2; }
        public void setAddress2(String address2) { this.address2 = address2; }

        public String getAddress3() { return address3; }
        public void setAddress3(String address3) { this.address3 = address3; }

        public Object getCol4() { return col4; }
        public void setCol4(Object col4) { this.col4 = col4; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

        public String getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    }

}
