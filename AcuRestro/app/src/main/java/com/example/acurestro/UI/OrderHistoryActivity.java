package com.example.acurestro.UI;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acurestro.DatabaseHelper;
import com.example.acurestro.R;
import com.example.acurestro.adapter.OrderHistoryAdapter;
import com.example.acurestro.model.OrderHistoryResponse;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private EditText searchBar;
    private RecyclerView recyclerViewOrders;
    private OrderHistoryAdapter adapter;
    private DatabaseHelper databaseHelper;
    private TextView itemCounts;
    private List<OrderHistoryResponse> orderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        searchBar = findViewById(R.id.search_bar);
        recyclerViewOrders = findViewById(R.id.recyclerViewOrders);
        itemCounts = findViewById(R.id.historyItemCount);

        recyclerViewOrders.setLayoutManager(new LinearLayoutManager(this));
        databaseHelper = new DatabaseHelper(this);

        loadOrderHistory(); // Initially load orders and set count

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterOrders(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // Load order history and update count
    private void loadOrderHistory() {
        orderList = databaseHelper.getAllOrdersForHistory();
        adapter = new OrderHistoryAdapter(this, orderList);
        recyclerViewOrders.setAdapter(adapter);

        // FIX: Convert to string to prevent crash
        itemCounts.setText(String.valueOf(orderList.size()));
    }

    // Filter orders and update count dynamically
    private void filterOrders(String query) {
        List<OrderHistoryResponse> filteredList = new ArrayList<>();
        for (OrderHistoryResponse order : orderList) {
            if (order.getOrderNo().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(order);
            }
        }
        adapter.updateList(filteredList);

        // FIX: Convert to string to prevent crash
        itemCounts.setText(String.valueOf(filteredList.size()));
    }

}
