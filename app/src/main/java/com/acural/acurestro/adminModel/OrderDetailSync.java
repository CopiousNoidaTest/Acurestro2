package com.acural.acurestro.adminModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class OrderDetailSync {

    private String order_no;
    private String user_id;
    private String bill_no;
    private String token_no;
    private String order_date;
    private String invoice_no;
    private String customer_name;
    private String customer_phone;
    private String payment_mode;
    private String payment_status;
    private String cashier_name;
    private String rupees_inword;
    private double including_gst;
    private double final_amount;
    private CustomerSync customer;

    private List<OrderItemSync> items;
    @SerializedName("outlet_id")
    @Expose
    private String outletId;

    public OrderDetailSync(String order_no, String user_id, String bill_no, String token_no, String order_date,
                           String invoice_no, String customer_name, String customer_phone, String payment_mode,
                           String payment_status, String cashier_name, String rupees_inword, double including_gst,
                           double final_amount, List<OrderItemSync> items, CustomerSync customer, String outletId) {
        this.order_no = order_no;
        this.user_id = user_id;
        this.bill_no = bill_no;
        this.token_no = token_no;
        this.order_date = order_date;
        this.invoice_no = invoice_no;
        this.customer_name = customer_name;
        this.customer_phone = customer_phone;
        this.payment_mode = payment_mode;
        this.payment_status = payment_status;
        this.cashier_name = cashier_name;
        this.rupees_inword = rupees_inword;
        this.including_gst = including_gst;
        this.final_amount = final_amount;
        this.items = items;
        this.customer = customer;
        this.outletId = outletId;
    }

    public String getOrder_no() {
        return order_no;
    }

    public void setOrder_no(String order_no) {
        this.order_no = order_no;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getBill_no() {
        return bill_no;
    }

    public void setBill_no(String bill_no) {
        this.bill_no = bill_no;
    }

    public String getToken_no() {
        return token_no;
    }

    public void setToken_no(String token_no) {
        this.token_no = token_no;
    }

    public String getOrder_date() {
        return order_date;
    }

    public void setOrder_date(String order_date) {
        this.order_date = order_date;
    }

    public String getInvoice_no() {
        return invoice_no;
    }

    public void setInvoice_no(String invoice_no) {
        this.invoice_no = invoice_no;
    }

    public String getCustomer_name() {
        return customer_name;
    }

    public void setCustomer_name(String customer_name) {
        this.customer_name = customer_name;
    }

    public String getCustomer_phone() {
        return customer_phone;
    }

    public void setCustomer_phone(String customer_phone) {
        this.customer_phone = customer_phone;
    }

    public String getPayment_mode() {
        return payment_mode;
    }

    public void setPayment_mode(String payment_mode) {
        this.payment_mode = payment_mode;
    }

    public String getPayment_status() {
        return payment_status;
    }

    public void setPayment_status(String payment_status) {
        this.payment_status = payment_status;
    }

    public String getCashier_name() {
        return cashier_name;
    }

    public void setCashier_name(String cashier_name) {
        this.cashier_name = cashier_name;
    }

    public String getRupees_inword() {
        return rupees_inword;
    }

    public void setRupees_inword(String rupees_inword) {
        this.rupees_inword = rupees_inword;
    }

    public double getIncluding_gst() {
        return including_gst;
    }

    public void setIncluding_gst(double including_gst) {
        this.including_gst = including_gst;
    }

    public double getFinal_amount() {
        return final_amount;
    }

    public void setFinal_amount(double final_amount) {
        this.final_amount = final_amount;
    }

    public List<OrderItemSync> getItems() {
        return items;
    }

    public void setItems(List<OrderItemSync> items) {
        this.items = items;
    }

    public CustomerSync getCustomer() { return customer; }
    public void setCustomer(CustomerSync customer) { this.customer = customer; }

}
