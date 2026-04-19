// OrderDetailActivity.java
package com.example.acurestro.UI;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.acurestro.DatabaseHelper;
import com.example.acurestro.R;
import com.example.acurestro.adapter.OrderDetailAdapter;
import com.example.acurestro.model.Order;
import java.util.List;

public class OrderDetailActivity extends AppCompatActivity {

    TextView billNo, tokenNo, orderNo, date, totalOrderAmt, orderPaymentMode, orderMobileNo, orderCashierName, orderRupeesWord, orderIncludingGST, ORDERfINALaMT, orderSettlement;
    RecyclerView orderItemRecycler;
    ImageView qrOrderDetail;
    DatabaseHelper databaseHelper;
    OrderDetailAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        billNo = findViewById(R.id.txtBillNo);
        tokenNo = findViewById(R.id.txtTokenNo);
        orderNo = findViewById(R.id.txtOrderNo);
        date = findViewById(R.id.txtDate);
        totalOrderAmt = findViewById(R.id.txtTotalRecipt);
        orderPaymentMode = findViewById(R.id.txtPaymentWay);
        orderMobileNo = findViewById(R.id.txtMobileNo);
        orderCashierName= findViewById(R.id.txtorderCashierName);
        orderItemRecycler = findViewById(R.id.rvOrderItem);
        orderRupeesWord= findViewById(R.id.txtOrderRupeesWord);
        orderIncludingGST= findViewById(R.id.txtAmtIncludeGst);
        ORDERfINALaMT= findViewById(R.id.txtRoundedAmt);
        orderSettlement= findViewById(R.id.txtGivenTotalPayment);
        qrOrderDetail= findViewById(R.id.imgQR);

        databaseHelper = new DatabaseHelper(this);
        String orderId = getIntent().getStringExtra("ORDER_ID");

        // **Static Bitmap ko ImageView me set karo**
        if (ReciptActivity.qrBitmap != null) {
            qrOrderDetail.setImageBitmap(ReciptActivity.qrBitmap);
        }


        if (orderId != null) {
            List<Order> orderList = databaseHelper.getOrdersByOrderNo(orderId);
            if (!orderList.isEmpty()) {
                Order order = orderList.get(0); // Pehla order lo jo match kare

                billNo.setText(order.getBillNo());
                tokenNo.setText(order.getTokenNo());
                orderNo.setText(order.getOrderNo());
                date.setText(order.getDate());
                totalOrderAmt.setText(String.valueOf(order.getTotalAmountWithoutGST()));
                orderPaymentMode.setText(order.getPaymentMode());
                orderMobileNo.setText(order.getCustomerMobileNo());
                orderCashierName.setText(order.getOrderCashierName());
                orderRupeesWord.setText(order.getRupeeInWords());
                orderIncludingGST.setText(String.valueOf(order.getIncludeGST()));
                ORDERfINALaMT.setText(String.valueOf(order.getFinalAmt()));
                orderSettlement.setText(String.valueOf(order.getSettleAmt()));


                // RecyclerView setup
                adapter = new OrderDetailAdapter(this, orderList);
                orderItemRecycler.setLayoutManager(new LinearLayoutManager(this));
                orderItemRecycler.setAdapter(adapter);

            } else {
                billNo.setText("No Data Found");
                tokenNo.setText("No Data Found");
                orderNo.setText("No Data Found");
                date.setText("No Data Found");
            }
        }

    }
}
