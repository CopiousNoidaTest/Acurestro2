package com.acural.acurestro.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adapter.PendingOrderAdapter;
import com.acural.acurestro.adapter.RecentOrdersAdapter;
import com.acural.acurestro.model.Pending;
import com.acural.acurestro.utils.DatabaseHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

//fix
public class
PendingOrdersActivity extends AppCompatActivity {

    TextView billNo, tokenNo, orderNo, date, totalOrderAmt, orderPaymentMode, orderMobileNo,
            orderCashierName, orderRupeesWord, orderIncludingGST, ORDERfINALaMT, orderSettlement, restroName, restroType, header, footer,
            headerLine, footerLine, addSecond, addThird;
    public static RecyclerView pendingItemRecycler;
    TextView restroAddressPending, restroPhoneNoPending;
    DatabaseHelper databaseHelper;
    PendingOrderAdapter adapter;
    Button goToCart, proceedPayment;
    LinearLayout largeQR, gst, order, token, hideFooter, hideLineFooter;
    ImageView pendingQR;
    //String orderId1;
    String finalOrderId;
    private boolean pendingHistoryStatus;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_USER_ADDRESS = "userAddress";
    private static final String KEY_USER_OUTLET_ADDRESS = "USER_OUTLET_address";
    private static final String KEY_USER_PHONE_NO = "userPhoneNo";
    private static final String KEY_COMPANY_NAME = "companyName";
    private static final String KEY_RESTROTYPE = "restroTYPE";
    private static final String KEY_HEADER_TEXT = "header_text";
    private static final String KEY_FOOTER_TEXT = "footer_text";
    private static final String KEY_HEADER_TEMPLATE_TEXT = "headerTemplate_text";
    private static final String KEY_FOOTER_TEMPLATE_TEXT = "footerTemplate_text";
    private static final String KEY_USER_OUTLET_ADDRESS_SECOND = "KEY_USER_OUTLET_ADDRESS_SECOND";
    private static final String KEY_USER_OUTLET_ADDRESS_THIRD = "KEY_USER_OUTLET_ADDRESS_THIRD";
    private boolean isLargeScreen = false;
    public  static  String ORDER_ID;
    private boolean isQRChecked = false;
    private boolean isGSTChecked = false;
    private boolean isOrderChecked = false;
    private boolean isToeknChecked = false;
    //for recyclerview
    List<Pending> pendingList = new ArrayList<>();
    private String pendingStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;
        double screenSizeInches = Math.sqrt(widthInches * widthInches + heightInches * heightInches);

        if (screenSizeInches >= 8.0) {
            isLargeScreen = true;
            setContentView(R.layout.large_pending);
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_pending_orders);
        }

        NestedScrollView mainContent1 = findViewById(R.id.main);

        if (mainContent1 != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainContent1, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        systemBars.left,
                        systemBars.top,
                        systemBars.right,
                        systemBars.bottom
                );
                return insets;
            });
        }
        billNo = findViewById(R.id.txtPendingBillNo);
        tokenNo = findViewById(R.id.txtPendingTokenNo);
        orderNo = findViewById(R.id.txtPendingOrderNo);
        date = findViewById(R.id.txtPendingDate);
        totalOrderAmt = findViewById(R.id.txtPendingTotalRecipt);
        orderPaymentMode = findViewById(R.id.txtPendingPaymentWay);
        orderMobileNo = findViewById(R.id.txtPendingMobileNo);
        orderCashierName= findViewById(R.id.txtPendingorderCashierName);
        pendingItemRecycler = findViewById(R.id.rvPendingOrderItem);
        orderRupeesWord= findViewById(R.id.txtPendingOrderRupeesWord);
        orderIncludingGST= findViewById(R.id.txtPendingAmtIncludeGst);
        ORDERfINALaMT= findViewById(R.id.txtPendingRoundedAmt);
        orderSettlement= findViewById(R.id.txtPendingGivenTotalPayment);
        goToCart= findViewById(R.id.btnPendingCancel);
        proceedPayment= findViewById(R.id.btnPendingContinue);
        pendingQR= findViewById(R.id.imgPendingQR);
        largeQR= findViewById(R.id.tvScanPendingQR);
        gst= findViewById(R.id.llGST);
        order= findViewById(R.id.llPendingOrd);
        token= findViewById(R.id.llTokenPending);
        restroAddressPending= findViewById(R.id.tvPendingRestroAd);
        restroPhoneNoPending= findViewById(R.id.tvPendingRestroPhoneNo);
        restroName= findViewById(R.id.tvPendingRestroName);
        restroType= findViewById(R.id.tvRestroTypePending);
        header= findViewById(R.id.tvHeader);
        footer= findViewById(R.id.tvFooter);
        hideFooter= findViewById(R.id.llFooterHidden);
        headerLine= findViewById(R.id.tvHeaderLine);
        footerLine= findViewById(R.id.tvFooterLine);
        hideLineFooter= findViewById(R.id.llFooter);
        addSecond= findViewById(R.id.tvPendingRestroAdSecond);
        addThird= findViewById(R.id.tvPendingRestroAdThird);
        pendingStatus = getIntent().getStringExtra("pending");

        SharedPreferences sharedPreferencess = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        isQRChecked = sharedPreferencess.getBoolean("isqrsChecked", false); // ✅ class-level variable set ho gaya
        boolean isIncludingGSTChecked = sharedPreferencess.getBoolean("isIncludingChecked", false); // default false
        isGSTChecked = sharedPreferencess.getBoolean("isGSTChecked", false);
        isOrderChecked = sharedPreferencess.getBoolean("isOrderChecked", false);
        isToeknChecked = sharedPreferencess.getBoolean("isTokenChecked", false);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String address = prefs.getString(KEY_USER_OUTLET_ADDRESS, "N/A");
        String phone = prefs.getString(KEY_USER_PHONE_NO, "N/A");
        String comName = prefs.getString(KEY_COMPANY_NAME, "N/A");
        String penType = prefs.getString(KEY_RESTROTYPE, "N/A");
        String headerType = prefs.getString(KEY_HEADER_TEXT, "N/A");
        String footerType = prefs.getString(KEY_FOOTER_TEXT, "N/A");
        String headerLineTwo= prefs.getString(KEY_HEADER_TEMPLATE_TEXT, "N/A");
        String footerLineTwo= prefs.getString(KEY_FOOTER_TEMPLATE_TEXT, "N/A");
        String addressSecond = prefs.getString(KEY_USER_OUTLET_ADDRESS_SECOND, "N/A");
        String addressThird = prefs.getString(KEY_USER_OUTLET_ADDRESS_THIRD, "N/A");


        restroAddressPending.setText(address);
        restroPhoneNoPending.setText(phone);
        restroName.setText(comName);
        restroType.setText(penType);
        header.setText(headerType);
        footer.setText(footerType);
        headerLine.setText(headerLineTwo);
        footerLine.setText(footerLineTwo);
        addSecond.setText(addressSecond);
        addThird.setText(addressThird);

        // SECOND ADDRESS HANDLING
        if (addressSecond != null
                && !addressSecond.trim().isEmpty()
                && !addressSecond.equalsIgnoreCase("null")
                && !addressSecond.equalsIgnoreCase("N/A")) {

            addSecond.setVisibility(View.VISIBLE);
            addSecond.setText(addressSecond);

        } else {
            addSecond.setVisibility(View.GONE);
        }

        // THIRD ADDRESS HANDLING
        if (addressThird != null
                && !addressThird.trim().isEmpty()
                && !addressThird.equalsIgnoreCase("null")
                && !addressThird.equalsIgnoreCase("N/A")) {

            addThird.setVisibility(View.VISIBLE);
            addThird.setText(addressThird);

        } else {
            addThird.setVisibility(View.GONE);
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
            hideLineFooter.setVisibility(View.GONE);
        } else {
            footerLine.setVisibility(View.VISIBLE);
            hideLineFooter.setVisibility(View.VISIBLE);
        }

        if (isQRChecked) {
            pendingQR.setVisibility(View.VISIBLE);
        } else {
            pendingQR.setVisibility(View.GONE);
        }

        if (largeQR != null) {
            largeQR.setVisibility(isQRChecked ? View.VISIBLE : View.GONE);
        }

        if (isIncludingGSTChecked) {
            orderIncludingGST.setVisibility(View.VISIBLE);
        } else {
            orderIncludingGST.setVisibility(View.GONE);
        }

        if (isGSTChecked) {
            gst.setVisibility(View.VISIBLE);
        } else {
            gst.setVisibility(View.GONE);
        }


        if (isOrderChecked) {
            order.setVisibility(View.VISIBLE);
        } else {
            order.setVisibility(View.GONE);
        }

        if (isToeknChecked) {
            token.setVisibility(View.VISIBLE);
        } else {
            token.setVisibility(View.GONE);
        }


        // HEADER HIDE LOGIC
        String headerText = header.getText() != null ? header.getText().toString().trim() : "";
        if (headerText.isEmpty() || headerText.equals("N/A")) {
            header.setVisibility(View.GONE);
        } else {
            header.setVisibility(View.VISIBLE);
        }

        // FOOTER HIDE LOGIC
        String footerText = footer.getText() != null ? footer.getText().toString().trim() : "";
        if (footerText.isEmpty() || footerText.equals("N/A")) {
            footer.setVisibility(View.GONE);
            hideFooter.setVisibility(View.GONE);
        } else {
            footer.setVisibility(View.VISIBLE);
            hideFooter.setVisibility(View.VISIBLE);
        }

        // **Static Bitmap ko ImageView me set karo**
        if (ReciptActivity.qrBitmap != null) {
            pendingQR.setImageBitmap(ReciptActivity.qrBitmap);
        }

        databaseHelper = new DatabaseHelper(this);
        String orderId = getIntent().getStringExtra("ORDER_ID");

        ORDER_ID=orderId;

        //fix
        goToCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences sharedPreferences = getSharedPreferences("OrderPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();

                // 🔹 Save order info
                editor.putString("ORDER_NO", orderNo.getText().toString());
                editor.putString("BILL_NO", billNo.getText().toString());
                editor.putString("TOKEN_NO", tokenNo.getText().toString());
                editor.putString("DATE", date.getText().toString());
                editor.putBoolean("FROM_PENDING", true);  // Flag set karna
                editor.apply();



                // 🔹 Set static globals (if needed elsewhere)
                RecentOrdersAdapter.orderNumberGloble = orderNo.getText().toString();
                RecentOrdersAdapter.billNumberGloble = billNo.getText().toString();
                RecentOrdersAdapter.tokenNumberGloble = tokenNo.getText().toString();
                RecentOrdersAdapter.qrGloble = pendingQR.toString();

                // ✅ Debugging logs
                android.util.Log.d("GOTO_CART", "🟢 GoToCart Clicked");
                android.util.Log.d("GOTO_CART", "ORDER_NO: " + orderNo.getText().toString());
                android.util.Log.d("GOTO_CART", "BILL_NO: " + billNo.getText().toString());
                android.util.Log.d("GOTO_CART", "TOKEN_NO: " + tokenNo.getText().toString());
                android.util.Log.d("GOTO_CART", "DATE: " + date.getText().toString());
                android.util.Log.d("GOTO_CART", "FROM_PENDING: true");

                // ✅ Log pending items
                if (pendingList != null && !pendingList.isEmpty()) {
                    android.util.Log.d("GOTO_CART", "PendingItemRecycler Count: " + pendingList.size());
                    for (Pending pending : pendingList) {
                        android.util.Log.d("GOTO_CART_ITEM", "🧾 ID=" + pending.getProductID()
                                + " | Name=" + pending.getProduct()
                                + " | Qty=" + pending.getQuantity()
                                + " | Rate=" + pending.getRate()
                                + " | Total=" + (pending.getQuantity() * pending.getRate()));
                    }
                } else {
                    android.util.Log.e("GOTO_CART", "⚠️ pendingList is NULL or EMPTY");
                }

                // ✅ Save pending product details in SharedPreferences as string
                SharedPreferences itemPrefs = getSharedPreferences("PendingDataPrefs", MODE_PRIVATE);
                SharedPreferences.Editor itemEditor = itemPrefs.edit();
                StringBuilder builder = new StringBuilder();

                if (pendingList != null) {
                    for (Pending item : pendingList) {
                        builder.append(item.getProductID()).append("|")
                                .append(item.getProduct()).append("|")
                                .append(item.getQuantity()).append("|")
                                .append(item.getRate()).append("|")
                                .append(item.getQuantity() * item.getRate()).append(";");
                    }
                }

                itemEditor.putString("PENDING_ITEMS_DATA", builder.toString());
                itemEditor.apply();

                android.util.Log.d("GOTO_CART", "📦 Saved Pending Items Data: " + builder.toString());

                // ✅ Launch StartOrderActivity
                Intent intent = new Intent(PendingOrdersActivity.this, StartOrderActivity.class);
                startActivity(intent);
            }
        });



        //fix
        proceedPayment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences sharedPreferences = getSharedPreferences("OrderPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();

                editor.putString("TOTAL_AMOUNT", totalOrderAmt.getText().toString());

                RecentOrdersAdapter.orderNumberGloble= orderNo.getText().toString();
                RecentOrdersAdapter.billNumberGloble= billNo.getText().toString();
                RecentOrdersAdapter.tokenNumberGloble= tokenNo.getText().toString();

                editor.putBoolean("FROM_PENDING", true); // ✅ Yahan flag set karna zaroori hai
                editor.apply();

                Intent intent = new Intent(PendingOrdersActivity.this, CheckoutActivity.class);
                intent.putExtra("IS_PENDING_FLOW", true);
                //for recyclerview
                //intent.putParcelableArrayListExtra("PENDING_LIST", new ArrayList<>(pendingList));
                if (pendingList != null && !pendingList.isEmpty()) {
                    HashMap<Integer, String[]> selectedProducts = new HashMap<>();

                    int index = 0;

                    for (Pending p : pendingList) {
                        selectedProducts.put(index, new String[]{
                                String.valueOf(p.getProductID()),
                                p.getProduct(),
                                String.valueOf(p.getQuantity()),
                                String.valueOf(p.getRate()),
                                String.valueOf(p.getTotalAmountWithoutGST())
                        });
                        index++;
                    }

                    //intent.putParcelableArrayListExtra("PENDING_LIST", new ArrayList<>(selectedProducts));
                    intent.putExtra("PENDING_LIST", selectedProducts);
                    intent.putExtra("tableStatus", true);
                    intent.putExtra("finalOrderId", finalOrderId);
                    intent.putExtra("pendingHistoryStatus", pendingHistoryStatus);
                    intent.putExtra("pending", pendingStatus);
                }

                startActivity(intent);


            }
        });



        String orderIdRecent = getIntent().getStringExtra("ORDER_ID");
        String orderIdHistory = getIntent().getStringExtra("orderIdHistory");
        pendingHistoryStatus = getIntent().getBooleanExtra("pendingHistoryStatus", false);

        if (orderIdHistory != null && !orderIdHistory.isEmpty()) {
            finalOrderId = orderIdHistory;   // From HistoryDetailActivity
        } else {
            finalOrderId = orderIdRecent;    // From RecentOrders
        }


        if (finalOrderId != null && !finalOrderId.isEmpty()) {

            pendingList = databaseHelper.getOrdersByOrderNoInPendingStatus(finalOrderId);

            if (!pendingList.isEmpty()) {

                Pending pending = pendingList.get(0);
                String formattedNo = pending.getBillNo().replaceAll("\\D+", "");
                billNo.setText(formattedNo);
                tokenNo.setText(pending.getTokenNo());
                orderNo.setText(pending.getOrderNo());
                date.setText(pending.getDate());
                totalOrderAmt.setText(String.valueOf(pending.getFinalAmt()));
                orderPaymentMode.setText(pending.getPaymentMode());
                orderMobileNo.setText(pending.getCustomerMobileNo());
                orderCashierName.setText(pending.getOrderCashierName());
                orderRupeesWord.setText(pending.getRupeeInWords());
                orderIncludingGST.setText(String.valueOf(pending.getIncludeGST()));
                ORDERfINALaMT.setText(String.valueOf(pending.getFinalAmt()));
                orderSettlement.setText(String.valueOf(pending.getSettleAmt()));

                adapter = new PendingOrderAdapter(this, pendingList);
                pendingItemRecycler.setLayoutManager(new LinearLayoutManager(this));
                pendingItemRecycler.setAdapter(adapter);

            } else {
                billNo.setText("No Data Found");
                tokenNo.setText("No Data Found");
                orderNo.setText("No Data Found");
                date.setText("No Data Found");
            }

        }

    }

}