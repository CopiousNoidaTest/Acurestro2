package com.acural.acurestro.UI;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adapter.OrderDetailAdapter;
import com.acural.acurestro.model.Order;
import com.acural.acurestro.utils.DatabaseHelper;

import java.util.List;

public class CancelOrderActivity extends AppCompatActivity {

    TextView billNo, tokenNo, orderNo, date, totalOrderAmt, orderPaymentMode, orderMobileNo, orderCashierName,
            orderRupeesWord, orderIncludingGST, ORDERfINALaMT, orderSettlement, restroName, restroType, headerCancel, footerCancel, headerLine, footerLine;
    RecyclerView orderItemRecycler;
    TextView CancelAd, CancelAdSecond, CancelAdThird, CancelPhone;
    ImageView qrOrderDetail;
    DatabaseHelper databaseHelper;
    LinearLayout pendingqr, pendingOrder, pendingToken, pendingGst, hideCancelFooter, footerHide;
    OrderDetailAdapter adapter;
    String orderId;
    private boolean isQRChecked = false;
    private boolean isGSTChecked = false;
    private boolean isOrderChecked = false;
    private boolean isToeknChecked = false;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_USER_ADDRESS = "userAddress";
    private static final String KEY_USER_OUTLET_ADDRESS = "USER_OUTLET_address";
    private static final String KEY_USER_PHONE_NO = "userPhoneNo";
    private static final String KEY_RESTROTYPE = "restroTYPE";
    private static final String KEY_COMPANY_NAME = "companyName";
    private static final String KEY_HEADER_TEXT = "header_text";
    private static final String KEY_FOOTER_TEXT = "footer_text";
    private static final String KEY_HEADER_TEMPLATE_TEXT = "headerTemplate_text";
    private static final String KEY_FOOTER_TEMPLATE_TEXT = "footerTemplate_text";
    private static final String KEY_USER_OUTLET_ADDRESS_SECOND = "KEY_USER_OUTLET_ADDRESS_SECOND";
    private static final String KEY_USER_OUTLET_ADDRESS_THIRD = "KEY_USER_OUTLET_ADDRESS_THIRD";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ Screen size detection
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;
        double screenSizeInches = Math.sqrt(widthInches * widthInches + heightInches * heightInches);

        // ✅ If 8 inch or more, load large layout
        if (screenSizeInches >= 8.0) {
            setContentView(R.layout.large_cancel);
        } else {
            setContentView(R.layout.activity_cancel_order);
        }

        billNo = findViewById(R.id.txtBillNop);
        tokenNo = findViewById(R.id.txtTokenNop);
        orderNo = findViewById(R.id.txtOrderNop);
        date = findViewById(R.id.txtDatep);
        totalOrderAmt = findViewById(R.id.txtTotalReciptp);
        orderPaymentMode = findViewById(R.id.txtPaymentWayp);
        orderMobileNo = findViewById(R.id.txtMobileNop);
        orderCashierName = findViewById(R.id.txtorderCashierNamep);
        orderItemRecycler = findViewById(R.id.rvOrderItemp);
        orderRupeesWord = findViewById(R.id.txtOrderRupeesWordp);
        orderIncludingGST = findViewById(R.id.txtAmtIncludeGstp);
        ORDERfINALaMT = findViewById(R.id.txtRoundedAmtp);
        orderSettlement = findViewById(R.id.txtGivenTotalPaymentp);
        qrOrderDetail = findViewById(R.id.imgQRp);
        pendingqr = findViewById(R.id.tvPendingQR);
        pendingOrder = findViewById(R.id.llCancelOrderNo);
        pendingToken = findViewById(R.id.llCancelToken);
        pendingGst = findViewById(R.id.llCancelGstin);
        CancelAd = findViewById(R.id.tvCancelAd);
        CancelPhone = findViewById(R.id.tvCancelPhoneNo);
        restroName = findViewById(R.id.tvRestroName);
        restroType = findViewById(R.id.tvCnlShop);
        headerCancel= findViewById(R.id.tvCancelHeader);
        footerCancel= findViewById(R.id.tvFooterCancel);
        hideCancelFooter= findViewById(R.id.llCancelFooterHide);
        headerLine= findViewById(R.id.tvCancelHeaderLine);
        footerLine= findViewById(R.id.tvFooterCancelLine);
        footerHide= findViewById(R.id.llCancelFooter);
        CancelAdSecond= findViewById(R.id.tvCancelAdSecond);
        CancelAdThird= findViewById(R.id.tvCancelAdThird);

        SharedPreferences sharedPreferencess = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        isQRChecked = sharedPreferencess.getBoolean("isqrsChecked", false); // ✅ class-level variable set ho gaya
        boolean isIncludingGSTChecked = sharedPreferencess.getBoolean("isIncludingChecked", false); // default false
        isGSTChecked = sharedPreferencess.getBoolean("isGSTChecked", false);
        isOrderChecked = sharedPreferencess.getBoolean("isOrderChecked", false);
        isToeknChecked = sharedPreferencess.getBoolean("isTokenChecked", false);

        if (isQRChecked) {
            qrOrderDetail.setVisibility(View.VISIBLE);
        } else {
            qrOrderDetail.setVisibility(View.GONE);
        }

        if (pendingqr != null) {
            pendingqr.setVisibility(isQRChecked ? View.VISIBLE : View.GONE);
        }

        if (isIncludingGSTChecked) {
            orderIncludingGST.setVisibility(View.VISIBLE);
        } else {
            orderIncludingGST.setVisibility(View.GONE);
        }

        if (isGSTChecked) {
            pendingGst.setVisibility(View.VISIBLE);
        } else {
            pendingGst.setVisibility(View.GONE);
        }


        if (isOrderChecked) {
            pendingOrder.setVisibility(View.VISIBLE);
        } else {
            pendingOrder.setVisibility(View.GONE);
        }

        if (isToeknChecked) {
            pendingToken.setVisibility(View.VISIBLE);
        } else {
            pendingToken.setVisibility(View.GONE);
        }

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String address = prefs.getString(KEY_USER_OUTLET_ADDRESS, "N/A");
        String phone = prefs.getString(KEY_USER_PHONE_NO, "N/A");
        String compName = prefs.getString(KEY_COMPANY_NAME, "N/A");
        String compShopType = prefs.getString(KEY_RESTROTYPE, "N/A");
        String headerView = prefs.getString(KEY_HEADER_TEXT, "N/A");
        String footerView = prefs.getString(KEY_FOOTER_TEXT, "N/A");
        String headerLineTwo= prefs.getString(KEY_HEADER_TEMPLATE_TEXT, "N/A");
        String footerLineTwo= prefs.getString(KEY_FOOTER_TEMPLATE_TEXT, "N/A");
        String addressSecond= prefs.getString(KEY_USER_OUTLET_ADDRESS_SECOND, "N/A");
        String addressThird= prefs.getString(KEY_USER_OUTLET_ADDRESS_THIRD, "N/A");

        CancelAd.setText(address);
        CancelPhone.setText(phone);
        restroName.setText(compName);
        restroType.setText(compShopType);
        headerCancel.setText(headerView);
        footerCancel.setText(footerView);
        headerLine.setText(headerLineTwo);
        footerLine.setText(footerLineTwo);
        CancelAdSecond.setText(addressSecond);
        CancelAdThird.setText(addressThird);

        // SECOND ADDRESS HANDLING
        if (addressSecond != null
                && !addressSecond.trim().isEmpty()
                && !addressSecond.equalsIgnoreCase("null")
                && !addressSecond.equalsIgnoreCase("N/A")) {

            CancelAdSecond.setVisibility(View.VISIBLE);
            CancelAdSecond.setText(addressSecond);

        } else {
            CancelAdSecond.setVisibility(View.GONE);
        }

        // THIRD ADDRESS HANDLING
        if (addressThird != null
                && !addressThird.trim().isEmpty()
                && !addressThird.equalsIgnoreCase("null")
                && !addressThird.equalsIgnoreCase("N/A")) {

            CancelAdThird.setVisibility(View.VISIBLE);
            CancelAdThird.setText(addressThird);

        } else {
            CancelAdThird.setVisibility(View.GONE);
        }


        // HEADER HIDE LOGIC
        String headerLineText = headerLine.getText() != null ? headerLine.getText().toString().trim() : "";
        if (headerLineText.isEmpty() || headerLineText.equals("N/A")) {
            headerLine.setVisibility(View.GONE);
        } else {
            headerLine.setVisibility(View.VISIBLE);
        }

        // FOOTER HIDE LOGIC
        String footerLineText = footerLine.getText() != null ? footerLine.getText().toString().trim() : "";
        if (footerLineText.isEmpty() || footerLineText.equals("N/A")) {
            footerLine.setVisibility(View.GONE);
            footerHide.setVisibility(View.GONE);
        } else {
            footerLine.setVisibility(View.VISIBLE);
            footerHide.setVisibility(View.VISIBLE);
        }

        // HEADER HIDE LOGIC
        String headerText = headerCancel.getText() != null ? headerCancel.getText().toString().trim() : "";
        if (headerText.isEmpty() || headerText.equals("N/A")) {
            headerCancel.setVisibility(View.GONE);
        } else {
            headerCancel.setVisibility(View.VISIBLE);
        }

        // FOOTER HIDE LOGIC
        String footerText = footerCancel.getText() != null ? footerCancel.getText().toString().trim() : "";
        if (footerText.isEmpty() || footerText.equals("N/A")) {
            footerCancel.setVisibility(View.GONE);
            hideCancelFooter.setVisibility(View.GONE);
        } else {
            footerCancel.setVisibility(View.VISIBLE);
            hideCancelFooter.setVisibility(View.VISIBLE);
        }

        databaseHelper = new DatabaseHelper(this);
        orderId = getIntent().getStringExtra("ORDER_ID");

        if (ReciptActivity.qrBitmap != null) {
            qrOrderDetail.setImageBitmap(ReciptActivity.qrBitmap);
        }

        if (orderId != null) {
            List<Order> orderList = databaseHelper.getOrdersByOrderNo(orderId);
            if (!orderList.isEmpty()) {
                Order order = orderList.get(0);

                billNo.setText(order.getBillNo());
                tokenNo.setText(order.getTokenNo());
                orderNo.setText(order.getOrderNo());
                date.setText(order.getDate());
                totalOrderAmt.setText(String.valueOf(order.getFinalAmt()));
                orderPaymentMode.setText(order.getPaymentMode());
                orderMobileNo.setText(order.getCustomerMobileNo());
                orderCashierName.setText(order.getOrderCashierName());
                orderRupeesWord.setText(order.getRupeeInWords());
                orderIncludingGST.setText(String.valueOf(order.getIncludeGST()));
                ORDERfINALaMT.setText(String.valueOf(order.getFinalAmt()));
                orderSettlement.setText(String.valueOf(order.getSettleAmt()));

                adapter = new OrderDetailAdapter(this, orderList);
                orderItemRecycler.setLayoutManager(new LinearLayoutManager(this));
                orderItemRecycler.setNestedScrollingEnabled(false);
                orderItemRecycler.setHasFixedSize(false); // important if height varies
                orderItemRecycler.setAdapter(adapter);

            }
        }
    }
}
