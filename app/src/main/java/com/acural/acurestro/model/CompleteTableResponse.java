package com.acural.acurestro.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class CompleteTableResponse {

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

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("table_id")
        @Expose
        private Integer tableId;
        @SerializedName("status")
        @Expose
        private String status;
        @SerializedName("coustomer_name")
        @Expose
        private String coustomerName;
        @SerializedName("user_id")
        @Expose
        private Object userId;
        @SerializedName("reserved_at")
        @Expose
        private Object reservedAt;
        @SerializedName("expected_end_at")
        @Expose
        private Object expectedEndAt;
        @SerializedName("number_of_people")
        @Expose
        private Object numberOfPeople;
        @SerializedName("total_amount")
        @Expose
        private Object totalAmount;
        @SerializedName("advance_payment")
        @Expose
        private Object advancePayment;
        @SerializedName("due_payment")
        @Expose
        private Object duePayment;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getTableId() {
            return tableId;
        }

        public void setTableId(Integer tableId) {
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

        public Object getUserId() {
            return userId;
        }

        public void setUserId(Object userId) {
            this.userId = userId;
        }

        public Object getReservedAt() {
            return reservedAt;
        }

        public void setReservedAt(Object reservedAt) {
            this.reservedAt = reservedAt;
        }

        public Object getExpectedEndAt() {
            return expectedEndAt;
        }

        public void setExpectedEndAt(Object expectedEndAt) {
            this.expectedEndAt = expectedEndAt;
        }

        public Object getNumberOfPeople() {
            return numberOfPeople;
        }

        public void setNumberOfPeople(Object numberOfPeople) {
            this.numberOfPeople = numberOfPeople;
        }

        public Object getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(Object totalAmount) {
            this.totalAmount = totalAmount;
        }

        public Object getAdvancePayment() {
            return advancePayment;
        }

        public void setAdvancePayment(Object advancePayment) {
            this.advancePayment = advancePayment;
        }

        public Object getDuePayment() {
            return duePayment;
        }

        public void setDuePayment(Object duePayment) {
            this.duePayment = duePayment;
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

    }

}


