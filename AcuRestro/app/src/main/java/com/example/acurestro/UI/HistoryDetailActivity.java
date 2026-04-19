package com.example.acurestro.UI;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.acurestro.DatabaseHelper;
import com.example.acurestro.R;
import com.example.acurestro.adapter.HistoryDetailAdapter;
import com.example.acurestro.model.History;
import java.util.List;

public class HistoryDetailActivity extends AppCompatActivity {

    TextView historyOrdNo, historyBillNo, historyTokenNo, historyDate, historyOrderTotalAmt, historyPaymentMode, historyMobileNo, historyCashierName, historyRupeesWord, historyIncludingGST, historyFinalAmt, historySettlement;
    RecyclerView historyItemRecycler;
    DatabaseHelper databaseHelper;
    HistoryDetailAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_detail);

        // ✅ Initializing Views
        historyOrdNo = findViewById(R.id.txtHistoryOrderNo);
        historyBillNo = findViewById(R.id.txtHistoryBillNo);
        historyTokenNo = findViewById(R.id.txtHistoryTokenNo);
        historyDate = findViewById(R.id.txtHistoryDate);
        historyOrderTotalAmt = findViewById(R.id.txtHistoryTotalRecipt);
        historyPaymentMode = findViewById(R.id.txtHistoryPaymentWay);
        historyMobileNo = findViewById(R.id.txtHistoryMobileNo);
        historyCashierName = findViewById(R.id.txtHistoryorderCashierName);
        historyRupeesWord = findViewById(R.id.txtHistoryOrderRupeesWord);
        historyIncludingGST = findViewById(R.id.txtHistoryAmtIncludeGst);
        historyFinalAmt = findViewById(R.id.txtHistoryRoundedAmt);
        historySettlement = findViewById(R.id.txtHistoryGivenTotalPayment);
        historyItemRecycler = findViewById(R.id.rvHistoryOrderItem);

        // ✅ Database Helper
        databaseHelper = new DatabaseHelper(this);
        String orderId = getIntent().getStringExtra("ORDER_IDHistory");

        if (orderId != null) {
            List<History> historyList = databaseHelper.getOrdersByOrderNoInOrderHistory(orderId);
            if (!historyList.isEmpty()) {
                History history = historyList.get(0);

                // ✅ Setting Values
                historyOrdNo.setText(history.getHistoryOrderNo());
                historyBillNo.setText(history.getHistoryBillNo());
                historyTokenNo.setText(history.getHistoryTokenNo());
                historyDate.setText(history.getHistoryDate());
                historyOrderTotalAmt.setText(String.valueOf(history.getHistoryTotalAmountWithoutGST()));
                historyPaymentMode.setText(history.getHistoryPaymentMode());
                historyMobileNo.setText(history.getHistoryCustomerMobileNo());
                historyCashierName.setText(history.getHistoryOrderCashierName());
                historyRupeesWord.setText(history.getHistoryRupeeInWords());
                historyIncludingGST.setText(String.valueOf(history.getHistoryInvludeGST()));
                historyFinalAmt.setText(String.valueOf(history.getHistoryFinalAmt()));
                historySettlement.setText(String.valueOf(history.getHistorySettleAmt()));

                // ✅ Setup RecyclerView
                adapter = new HistoryDetailAdapter(this, historyList);
                historyItemRecycler.setLayoutManager(new LinearLayoutManager(this));
                historyItemRecycler.setAdapter(adapter);
            } else {
                // ✅ Handling Empty Data Case
                historyBillNo.setText("No Data Found");
                historyTokenNo.setText("No Data Found");
                historyOrdNo.setText("No Data Found");
                historyDate.setText("No Data Found");
            }
        }
    }
}
