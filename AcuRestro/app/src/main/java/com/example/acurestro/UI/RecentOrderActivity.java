package com.example.acurestro.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acurestro.DatabaseHelper;
import com.example.acurestro.MainActivity;
import com.example.acurestro.R;
import com.example.acurestro.adapter.RecentOrdersAdapter;
import com.example.acurestro.model.RecentOrderResponse;
import com.google.android.material.tabs.TabItem;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RecentOrderActivity extends AppCompatActivity {
//right
    private TabLayout tabLayout;
    private RecyclerView recyclerView;
    private RecentOrdersAdapter adapter;
    private DatabaseHelper dbHelper;
    TabItem inProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recent);

        tabLayout = findViewById(R.id.tabLayout);
        recyclerView = findViewById(R.id.recyclerViewOrders);
        inProgress= findViewById(R.id.tabInProgress);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DatabaseHelper(this);


        loadTodaysOrders();

        // Load "In Progress" orders by default
        loadRecentOrders("Pending");


        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    loadRecentOrders("Pending");
                } else if (tab.getPosition() == 1) {
                    loadRecentOrders("Paid");

                    // Pending orders ko delete kar do jo is Paid order se match kare
                    List<RecentOrderResponse> ordersList = dbHelper.getOrdersByStatus("Paid");
                    for (RecentOrderResponse order : ordersList) {
                        removePendingOrder(order.getOrderNumber());
                    }
                } else if (tab.getPosition() == 2) {
                    loadRecentOrders("Cancelled");
                }
            }


            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });


    }

    private void loadRecentOrders(String status) {
        List<RecentOrderResponse> ordersList = dbHelper.getOrdersByStatus(status);

        if (ordersList != null && !ordersList.isEmpty()) {
            adapter = new RecentOrdersAdapter(this, ordersList);
            recyclerView.setAdapter(adapter);
        } else {
            Toast.makeText(this, "No " + status + " orders found!", Toast.LENGTH_SHORT).show();
            recyclerView.setAdapter(null); // Clear the RecyclerView
        }
    }

    private void loadTodaysOrders() {
        List<RecentOrderResponse> orderList = dbHelper.getTodaysOrders();
        adapter = new RecentOrdersAdapter(this, orderList);
        recyclerView.setAdapter(adapter);
    }



    private void removePendingOrder(String paidOrderNo) {
        // Database se pending order delete kar
        dbHelper.deletePendingOrder(paidOrderNo);

        // RecyclerView se remove karne ke liye adapter se bhi delete karna hoga
        if (adapter != null) {
            adapter.removePendingOrder(paidOrderNo);
        }
    }


}
