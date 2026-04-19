package com.acural.acurestro.UI;

import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adapter.RecentOrdersAdapter;
import com.acural.acurestro.model.RecentOrderResponse;
import com.acural.acurestro.utils.DatabaseHelper;
import com.acural.acurestro.utils.SessionManager;
import com.google.android.material.tabs.TabItem;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class RecentOrderActivity extends AppCompatActivity {

    //right
    ImageView recBack;
    private TabLayout tabLayout;
    private RecyclerView recyclerView;
    private RecentOrdersAdapter adapter;
    private DatabaseHelper dbHelper;
    TabItem inProgress;
    private boolean isFirstLoad = true;
    private int userId;
    private boolean isLargeScreen = false;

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
            setContentView(R.layout.activity_recent_large);
            Log.d("ScreenCheck", "Loaded Layout: activity_start_order_tab (Width >= 8 inch)");
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_recent);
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

        tabLayout = findViewById(R.id.tabLayout);
        recyclerView = findViewById(R.id.recyclerViewOrders);
        inProgress= findViewById(R.id.tabInProgress);
        recBack= findViewById(R.id.imgRecBack);

        SessionManager sessionManager = new SessionManager(this);
        // 🔴 PEHLE YAHAN LOCAL VARIABLE THA: int userId = ...
        // ✅ AB CLASS-LEVEL VARIABLE USE KAR RHE HAIN:
        userId = Integer.parseInt(sessionManager.getUserId());

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DatabaseHelper(this);

        loadTodaysOrders();

        // Load "In Progress" orders by default
        loadRecentOrders("Pending", userId);

        recBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {

            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    loadRecentOrders("Pending", userId);
                } else if (tab.getPosition() == 1) {
                    loadRecentOrders("Paid", userId);

                    List<RecentOrderResponse> ordersList = dbHelper.getOrdersByStatus("Paid", userId);
                    for (RecentOrderResponse order : ordersList) {
                        removePendingOrder(order.getOrderNumber());
                    }
                } else if (tab.getPosition() == 2) {
                    loadRecentOrders("Cancelled", userId);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });

    }

    private void loadRecentOrders(String status, int userId) {
        List<RecentOrderResponse> ordersList = dbHelper.getOrdersByStatus(status, userId);

        if (ordersList != null && !ordersList.isEmpty()) {
            adapter = new RecentOrdersAdapter(this, ordersList);
            recyclerView.setAdapter(adapter);

        } else {
            if (!isFirstLoad) { // ✅ Pehli baar open hone pe toast avoid karega
                switch (status) {
                    case "Pending":
                        Toast.makeText(this, "No Pending Orders Found!", Toast.LENGTH_SHORT).show();
                        break;
                    case "Paid":
                        Toast.makeText(this, "No Paid Orders Found!", Toast.LENGTH_SHORT).show();
                        break;
                    case "Cancelled":
                        Toast.makeText(this, "No Cancelled Orders Found!", Toast.LENGTH_SHORT).show();
                        break;
                }
            }
            recyclerView.setAdapter(null);
        }

        isFirstLoad = false; // ✅ First load complete ho gaya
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

    @Override
    protected void onResume() {
        super.onResume();

        // ✅ Agar order cancel hua hai to "Cancelled" tab load kare
        String refreshTab = getIntent().getStringExtra("REFRESH_TAB");
        if (refreshTab != null && refreshTab.equals("Cancelled")) {
            tabLayout.getTabAt(2).select();  // "Cancelled" tab ko select karo
            // NEW (correct):
            loadRecentOrders("Cancelled", userId);

            // OPTIONAL: taaki next time normal flow chale
            getIntent().removeExtra("REFRESH_TAB");
        }
    }

    // ✅ Back button click hone par "Cancelled" tab open karo
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("REFRESH_TAB", "Cancelled");
        startActivity(intent);
        finish();
    }

}
