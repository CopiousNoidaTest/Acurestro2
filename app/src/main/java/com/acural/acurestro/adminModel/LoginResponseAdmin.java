package com.acural.acurestro.adminModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class LoginResponseAdmin {

    @SerializedName("massage")
    @Expose
    private String massage;
    @SerializedName("token")
    @Expose
    private String token;
    @SerializedName("user")
    @Expose
    private User user;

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

    public class User {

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
        private Object address;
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
        @SerializedName("parent_id")
        @Expose
        private Integer parentId;
        @SerializedName("token")
        @Expose
        private Object token;
        @SerializedName("profile_photo_url")
        @Expose
        private String profilePhotoUrl;

        @SerializedName("company_name")
        @Expose
        private String companyName;

        @SerializedName("membership_expires_at")
        @Expose
        private String membershipExpiresAt;

        public String getMembershipExpiresAt() {
            return membershipExpiresAt;
        }

        public void setMembershipExpiresAt(String membershipExpiresAt) {
            this.membershipExpiresAt = membershipExpiresAt;
        }

        public String getCompanyName() {
            return companyName;
        }

        public void setCompanyName(String companyName) {
            this.companyName = companyName;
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

        public Object getAddress() {
            return address;
        }

        public void setAddress(Object address) {
            this.address = address;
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

        public Integer getParentId() {
            return parentId;
        }

        public void setParentId(Integer parentId) {
            this.parentId = parentId;
        }

        public Object getToken() {
            return token;
        }

        public void setToken(Object token) {
            this.token = token;
        }

        public String getProfilePhotoUrl() {
            return profilePhotoUrl;
        }

        public void setProfilePhotoUrl(String profilePhotoUrl) {
            this.profilePhotoUrl = profilePhotoUrl;
        }

    }

}


