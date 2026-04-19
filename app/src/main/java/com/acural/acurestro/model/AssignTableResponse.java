package com.acural.acurestro.model;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class AssignTableResponse {

    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("table_details")
    @Expose
    private TableDetails tableDetails;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public TableDetails getTableDetails() {
        return tableDetails;
    }

    public void setTableDetails(TableDetails tableDetails) {
        this.tableDetails = tableDetails;
    }

    public class TableDetails {

        @SerializedName("table_id")
        @Expose
        private String tableId;
        @SerializedName("status")
        @Expose
        private String status;
        @SerializedName("coustomer_name")
        @Expose
        private String coustomerName;
        @SerializedName("user_id")
        @Expose
        private String userId;
        @SerializedName("number_of_people")
        @Expose
        private String numberOfPeople;
        @SerializedName("total_amount")
        @Expose
        private String totalAmount;
        @SerializedName("advance_payment")
        @Expose
        private String advancePayment;
        @SerializedName("due_payment")
        @Expose
        private String duePayment;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("id")
        @Expose
        private Integer id;

        public String getTableId() {
            return tableId;
        }

        public void setTableId(String tableId) {
            this.tableId = tableId;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getCoustomerName() {
            return coustomerName;
        }

        public void setCoustomerName(String coustomerName) {
            this.coustomerName = coustomerName;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getNumberOfPeople() {
            return numberOfPeople;
        }

        public void setNumberOfPeople(String numberOfPeople) {
            this.numberOfPeople = numberOfPeople;
        }

        public String getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(String totalAmount) {
            this.totalAmount = totalAmount;
        }

        public String getAdvancePayment() {
            return advancePayment;
        }

        public void setAdvancePayment(String advancePayment) {
            this.advancePayment = advancePayment;
        }

        public String getDuePayment() {
            return duePayment;
        }

        public void setDuePayment(String duePayment) {
            this.duePayment = duePayment;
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


