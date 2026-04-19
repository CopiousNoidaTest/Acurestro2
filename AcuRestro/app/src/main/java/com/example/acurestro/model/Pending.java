package com.example.acurestro.model;

import android.os.Parcel;
import android.os.Parcelable;

public class Pending implements Parcelable {
    private String orderNo, billNo, tokenNo, invoiceNo, date, product;
    private int quantity;
    private double rate, totalAmountWithoutGST;
    private String customerMobileNo, paymentMode, paymentStatus, orderCashierName, rupeeInWords;
    private double includeGST, finalAmt, settleAmt; // ✅ Fix spelling (was 'invludeGST')

    public Pending(String orderNo, String billNo, String tokenNo, String invoiceNo, String date,
                   String product, int quantity, double rate, double totalAmountWithoutGST,
                   String customerMobileNo, String paymentMode, String paymentStatus,
                   String orderCashierName, String rupeeInWords, double includeGST, // ✅ Fix spelling
                   double finalAmt, double settleAmt) {
        this.orderNo = orderNo;
        this.billNo = billNo;
        this.tokenNo = tokenNo;
        this.invoiceNo = invoiceNo;
        this.date = date;
        this.product = product;
        this.quantity = quantity;
        this.rate = rate;
        this.totalAmountWithoutGST = totalAmountWithoutGST;
        this.customerMobileNo = customerMobileNo;
        this.paymentMode = paymentMode;
        this.paymentStatus = paymentStatus;
        this.orderCashierName = orderCashierName;
        this.rupeeInWords = rupeeInWords;
        this.includeGST = includeGST; // ✅ Fix spelling
        this.finalAmt = finalAmt;
        this.settleAmt = settleAmt;
    }

    protected Pending(Parcel in) {
        orderNo = in.readString();
        billNo = in.readString();
        tokenNo = in.readString();
        invoiceNo = in.readString();
        date = in.readString();
        product = in.readString();
        quantity = in.readInt();
        rate = in.readDouble();
        totalAmountWithoutGST = in.readDouble();
        customerMobileNo = in.readString();
        paymentMode = in.readString();
        paymentStatus = in.readString();
        orderCashierName = in.readString();
        rupeeInWords = in.readString();
        includeGST = in.readDouble(); // ✅ Fix spelling
        finalAmt = in.readDouble();
        settleAmt = in.readDouble();
    }

    public static final Creator<Pending> CREATOR = new Creator<Pending>() {
        @Override
        public Pending createFromParcel(Parcel in) {
            return new Pending(in);
        }

        @Override
        public Pending[] newArray(int size) {
            return new Pending[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(orderNo);
        dest.writeString(billNo);
        dest.writeString(tokenNo);
        dest.writeString(invoiceNo);
        dest.writeString(date);
        dest.writeString(product);
        dest.writeInt(quantity);
        dest.writeDouble(rate);
        dest.writeDouble(totalAmountWithoutGST);
        dest.writeString(customerMobileNo);
        dest.writeString(paymentMode);
        dest.writeString(paymentStatus);
        dest.writeString(orderCashierName);
        dest.writeString(rupeeInWords);
        dest.writeDouble(includeGST); // ✅ Fix spelling
        dest.writeDouble(finalAmt);
        dest.writeDouble(settleAmt);
    }

    // ✅ Getter Methods (fix error "Cannot resolve method 'getBillNo'")
    public String getOrderNo() { return orderNo; }
    public String getBillNo() { return billNo; }
    public String getTokenNo() { return tokenNo; }
    public String getInvoiceNo() { return invoiceNo; }
    public String getDate() { return date; }
    public String getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getRate() { return rate; }
    public double getTotalAmountWithoutGST() { return totalAmountWithoutGST; }
    public String getCustomerMobileNo() { return customerMobileNo; }
    public String getPaymentMode() { return paymentMode; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getOrderCashierName() { return orderCashierName; }
    public String getRupeeInWords() { return rupeeInWords; }
    public double getIncludeGST() { return includeGST; } // ✅ Fix spelling
    public double getFinalAmt() { return finalAmt; }
    public double getSettleAmt() { return settleAmt; }
}
