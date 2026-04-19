package com.acural.acurestro.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class CancelOrderResponse {

    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("order")
    @Expose
    private Order order;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }


    public class Order {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("user_id")
        @Expose
        private Integer userId;
        @SerializedName("customer_name")
        @Expose
        private String customerName;
        @SerializedName("total_price")
        @Expose
        private Object totalPrice;
        @SerializedName("payment_status")
        @Expose
        private String paymentStatus;
        @SerializedName("order_status")
        @Expose
        private String orderStatus;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("order_no")
        @Expose
        private String orderNo;
        @SerializedName("bill_no")
        @Expose
        private String billNo;
        @SerializedName("token_no")
        @Expose
        private String tokenNo;
        @SerializedName("order_date")
        @Expose
        private String orderDate;
        @SerializedName("invoice_no")
        @Expose
        private String invoiceNo;
        @SerializedName("customer_phone")
        @Expose
        private String customerPhone;
        @SerializedName("payment_mode")
        @Expose
        private String paymentMode;
        @SerializedName("cashier_name")
        @Expose
        private String cashierName;
        @SerializedName("rupees_inword")
        @Expose
        private String rupeesInword;
        @SerializedName("including_gst")
        @Expose
        private Integer includingGst;
        @SerializedName("final_amount")
        @Expose
        private Integer finalAmount;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getUserId() {
            return userId;
        }

        public void setUserId(Integer userId) {
            this.userId = userId;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public Object getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(Object totalPrice) {
            this.totalPrice = totalPrice;
        }

        public String getPaymentStatus() {
            return paymentStatus;
        }

        public void setPaymentStatus(String paymentStatus) {
            this.paymentStatus = paymentStatus;
        }

        public String getOrderStatus() {
            return orderStatus;
        }

        public void setOrderStatus(String orderStatus) {
            this.orderStatus = orderStatus;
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

        public String getOrderNo() {
            return orderNo;
        }

        public void setOrderNo(String orderNo) {
            this.orderNo = orderNo;
        }

        public String getBillNo() {
            return billNo;
        }

        public void setBillNo(String billNo) {
            this.billNo = billNo;
        }

        public String getTokenNo() {
            return tokenNo;
        }

        public void setTokenNo(String tokenNo) {
            this.tokenNo = tokenNo;
        }

        public String getOrderDate() {
            return orderDate;
        }

        public void setOrderDate(String orderDate) {
            this.orderDate = orderDate;
        }

        public String getInvoiceNo() {
            return invoiceNo;
        }

        public void setInvoiceNo(String invoiceNo) {
            this.invoiceNo = invoiceNo;
        }

        public String getCustomerPhone() {
            return customerPhone;
        }

        public void setCustomerPhone(String customerPhone) {
            this.customerPhone = customerPhone;
        }

        public String getPaymentMode() {
            return paymentMode;
        }

        public void setPaymentMode(String paymentMode) {
            this.paymentMode = paymentMode;
        }

        public String getCashierName() {
            return cashierName;
        }

        public void setCashierName(String cashierName) {
            this.cashierName = cashierName;
        }

        public String getRupeesInword() {
            return rupeesInword;
        }

        public void setRupeesInword(String rupeesInword) {
            this.rupeesInword = rupeesInword;
        }

        public Integer getIncludingGst() {
            return includingGst;
        }

        public void setIncludingGst(Integer includingGst) {
            this.includingGst = includingGst;
        }

        public Integer getFinalAmount() {
            return finalAmount;
        }

        public void setFinalAmount(Integer finalAmount) {
            this.finalAmount = finalAmount;
        }

    }
}

