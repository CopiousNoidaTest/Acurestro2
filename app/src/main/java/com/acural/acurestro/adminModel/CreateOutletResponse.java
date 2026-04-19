package com.acural.acurestro.adminModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class CreateOutletResponse {

    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("data")
    @Expose
    private Data data;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {

        @SerializedName("name")
        @Expose
        private String name;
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
        @SerializedName("admin_id")
        @Expose
        private String adminId;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("id")
        @Expose
        private Integer id;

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

        public String getOutletsManagerName() {
            return outletsManagerName;
        }

        public void setOutletsManagerName(String outletsManagerName) {
            this.outletsManagerName = outletsManagerName;
        }

        public String getOutletsManagerPhone() {
            return outletsManagerPhone;
        }

        public void setOutletsManagerPhone(String outletsManagerPhone) {
            this.outletsManagerPhone = outletsManagerPhone;
        }

        public String getOutletsManagerEmail() {
            return outletsManagerEmail;
        }

        public void setOutletsManagerEmail(String outletsManagerEmail) {
            this.outletsManagerEmail = outletsManagerEmail;
        }

        public String getAdminId() {
            return adminId;
        }

        public void setAdminId(String adminId) {
            this.adminId = adminId;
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


