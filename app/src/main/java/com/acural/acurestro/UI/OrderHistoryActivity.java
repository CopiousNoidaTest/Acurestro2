package com.acural.acurestro.UI;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adapter.OrderHistoryAdapter;
import com.acural.acurestro.model.OrderHistoryResponse;
import com.acural.acurestro.utils.DatabaseHelper;
import com.acural.acurestro.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private EditText searchBar;
    private RecyclerView recyclerViewOrders;
    private OrderHistoryAdapter adapter;
    private DatabaseHelper databaseHelper;
    private TextView itemCounts;
    private boolean isLargeScreen = false;
    private List<OrderHistoryResponse> orderList = new ArrayList<>();
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);

        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;

        Log.d("ScreenCheck", "Width (inches): " + widthInches + ", Height (inches): " + heightInches);

        if (widthInches >= 8.0) {
            isLargeScreen = true;
            setContentView(R.layout.activity_history_large);
            Log.d("ScreenCheck", "Loaded Layout: activity_start_order_tab (Width >= 8 inch)");
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_order_history);
            Log.d("ScreenCheck", "Loaded Layout: activity_start_order (Width < 8 inch)");
        }
        View mainContent1 = findViewById(R.id.main);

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

        searchBar = findViewById(R.id.search_bar);
        recyclerViewOrders = findViewById(R.id.recyclerViewOrders);
        itemCounts = findViewById(R.id.historyItemCount);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

// Back icon set karo
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back); // apna drawable icon lagao

// Back icon pe click ka listener
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed(); // ya finish(); bhi kar sakte ho
            }
        });



        recyclerViewOrders.setLayoutManager(new LinearLayoutManager(this));
        databaseHelper = new DatabaseHelper(this);

        SessionManager sessionManager = new SessionManager(this);
        userId = Integer.parseInt(sessionManager.getUserId());

        //loadOrderHistory(userId);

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
    private void loadOrderHistory(int userId) {
        orderList = databaseHelper.getAllOrdersForHistory(userId);
        adapter = new OrderHistoryAdapter(this, orderList);
        recyclerViewOrders.setAdapter(adapter);
        adapter.notifyDataSetChanged();
        itemCounts.setText(String.valueOf(orderList.size()));
    }


    // Filter orders and update count dynamically
    private void filterOrders(String query) {

        if (adapter == null || orderList == null) {
            Log.e("FILTER", "Adapter or orderList is null");
            return;
        }

        List<OrderHistoryResponse> filteredList = new ArrayList<>();

        for (OrderHistoryResponse order : orderList) {
            if (order.getOrderNo() != null &&
                    order.getOrderNo().toLowerCase().contains(query.toLowerCase())) {

                filteredList.add(order);
            }
        }

        adapter.updateList(filteredList);
        itemCounts.setText(String.valueOf(filteredList.size()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrderHistory(userId);   // Auto refresh when coming back
    }

}
