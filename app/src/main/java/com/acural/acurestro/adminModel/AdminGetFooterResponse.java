package com.acural.acurestro.adminModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class AdminGetFooterResponse {

    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("title")
    @Expose
    private String title;
    @SerializedName("content")
    @Expose
    private String content;
    @SerializedName("created_by")
    @Expose
    private Integer createdBy;
    @SerializedName("visibility")
    @Expose
    private String visibility;
    @SerializedName("created_at")
    @Expose
    private String createdAt;
    @SerializedName("updated_at")
    @Expose
    private String updatedAt;
    @SerializedName("creator")
    @Expose
    private Creator creator;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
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

    public Creator getCreator() {
        return creator;
    }

    public void setCreator(Creator creator) {
        this.creator = creator;
    }

    public class Creator {

        @SerializedName("id")
        @Expose
        private Integer id;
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
        @SerializedName("shop_type")
        @Expose
        private Object shopType;
        @SerializedName("company_name")
        @Expose
        private String companyName;
        @SerializedName("gst_number")
        @Expose
        private String gstNumber;
        @SerializedName("status")
        @Expose
        private String status;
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
        @SerializedName("parent_id")
        @Expose
        private Integer parentId;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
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
        private String pincode;
        @SerializedName("outlet_id")
        @Expose
        private Object outletId;
        @SerializedName("membership_expires_at")
        @Expose
        private String membershipExpiresAt;
        @SerializedName("profile_photo_url")
        @Expose
        private String profilePhotoUrl;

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

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public Object getShopType() {
            return shopType;
        }

        public void setShopType(Object shopType) {
            this.shopType = shopType;
        }

        public String getCompanyName() {
            return companyName;
        }

        public void setCompanyName(String companyName) {
            this.companyName = companyName;
        }

        public String getGstNumber() {
            return gstNumber;
        }

        public void setGstNumber(String gstNumber) {
            this.gstNumber = gstNumber;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public Object getEmailVerifiedAt() {
            return emailVerifiedAt;
        }

        public void setEmailVerifiedAt(Object emailVerifiedAt) {
            this.emailVerifiedAt = emailVerifiedAt;
        }

        public Object getTwoFactorConfirmedAt() {
            return twoFactorConfirmedAt;
        }

        public void setTwoFactorConfirmedAt(Object twoFactorConfirmedAt) {
            this.twoFactorConfirmedAt = twoFactorConfirmedAt;
        }

        public Object getCurrentTeamId() {
            return currentTeamId;
        }

        public void setCurrentTeamId(Object currentTeamId) {
            this.currentTeamId = currentTeamId;
        }

        public Object getProfilePhotoPath() {
            return profilePhotoPath;
        }

        public void setProfilePhotoPath(Object profilePhotoPath) {
            this.profilePhotoPath = profilePhotoPath;
        }

        public Integer getParentId() {
            return parentId;
        }

        public void setParentId(Integer parentId) {
            this.parentId = parentId;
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

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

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

        public String getPincode() {
            return pincode;
        }

        public void setPincode(String pincode) {
            this.pincode = pincode;
        }

        public Object getOutletId() {
            return outletId;
        }

        public void setOutletId(Object outletId) {
            this.outletId = outletId;
        }

        public String getMembershipExpiresAt() {
            return membershipExpiresAt;
        }

        public void setMembershipExpiresAt(String membershipExpiresAt) {
            this.membershipExpiresAt = membershipExpiresAt;
        }

        public String getProfilePhotoUrl() {
            return profilePhotoUrl;
        }

        public void setProfilePhotoUrl(String profilePhotoUrl) {
            this.profilePhotoUrl = profilePhotoUrl;
        }

    }
}


