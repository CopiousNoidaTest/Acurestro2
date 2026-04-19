package com.example.acurestro.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acurestro.DatabaseHelper;
import com.example.acurestro.R;
import com.example.acurestro.adapter.OrderDetailAdapter;
import com.example.acurestro.adapter.PendingOrderAdapter;
import com.example.acurestro.adapter.RecentOrdersAdapter;
import com.example.acurestro.model.Order;
import com.example.acurestro.model.Pending;

import java.util.ArrayList;
import java.util.List;
//fix
public class PendingOrdersActivity extends AppCompatActivity {

    TextView billNo, tokenNo, orderNo, date, totalOrderAmt, orderPaymentMode, orderMobileNo, orderCashierName, orderRupeesWord, orderIncludingGST, ORDERfINALaMT, orderSettlement;
    RecyclerView pendingItemRecycler;
    DatabaseHelper databaseHelper;
    PendingOrderAdapter adapter;
    Button goToCart, proceedPayment;
    ImageView pendingQR;

    public  static  String ORDER_ID;

    //for recyclerview
    List<Pending> pendingList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_orders);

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

                editor.putString("ORDER_NO", orderNo.getText().toString());
                editor.putString("BILL_NO", billNo.getText().toString());
                editor.putString("TOKEN_NO", tokenNo.getText().toString());
                editor.putString("DATE", date.getText().toString());
                editor.putBoolean("FROM_PENDING", true);  // Flag set karna
                editor.apply();
                RecentOrdersAdapter.orderNumberGloble= orderNo.getText().toString();
                RecentOrdersAdapter.billNumberGloble= billNo.getText().toString();
                RecentOrdersAdapter.tokenNumberGloble= tokenNo.getText().toString();
                RecentOrdersAdapter.qrGloble= pendingQR.toString();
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

                //for recyclerview
                intent.putParcelableArrayListExtra("PENDING_LIST", new ArrayList<>(pendingList));
                startActivity(intent);

            }
        });


        if (orderId != null) {
            List<Pending> pendingList = databaseHelper.getOrdersByOrderNoInPendingStatus(orderId);
            if (!pendingList.isEmpty()) {
                Pending pending = pendingList.get(0); // Pehla order lo jo match kare

                billNo.setText(pending.getBillNo());
                tokenNo.setText(pending.getTokenNo());
                orderNo.setText(pending.getOrderNo());
                date.setText(pending.getDate());
                totalOrderAmt.setText(String.valueOf(pending.getTotalAmountWithoutGST()));
                orderPaymentMode.setText(pending.getPaymentMode());
                orderMobileNo.setText(pending.getCustomerMobileNo());
                orderCashierName.setText(pending.getOrderCashierName());
                orderRupeesWord.setText(pending.getRupeeInWords());
                orderIncludingGST.setText(String.valueOf(pending.getIncludeGST()));
                ORDERfINALaMT.setText(String.valueOf(pending.getFinalAmt()));
                orderSettlement.setText(String.valueOf(pending.getSettleAmt()));

                // RecyclerView setup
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