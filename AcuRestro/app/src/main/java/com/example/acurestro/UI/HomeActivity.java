package com.example.acurestro.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.acurestro.R;
import com.example.acurestro.adapter.RecentOrdersAdapter;
import com.google.android.material.navigation.NavigationView;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    Button strOrder, recentOrder, ordHistory, ordReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        strOrder = findViewById(R.id.btnStartOrder);
        recentOrder= findViewById(R.id.btnRecentOrder);
        ordHistory= findViewById(R.id.btnOrderHistory);
        ordReport= findViewById(R.id.btnReport);


        ordHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(HomeActivity.this, OrderHistoryActivity.class);
                RecentOrdersAdapter.type="";
                startActivity(intent);
            }
        });

        recentOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(HomeActivity.this, RecentOrderActivity.class);
                RecentOrdersAdapter.type="";
                startActivity(intent);
            }
        });

        // Start Order button click event
        strOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, StartOrderActivity.class);
                RecentOrdersAdapter.type="";
                startActivity(intent);
            }
        });

        ordReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(HomeActivity.this, ReportActivity. class);
                RecentOrdersAdapter.type="";
                startActivity(intent);
            }
        });

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Setup Drawer Layout
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu); // Create menu with an icon
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_drawer_icon) {
            drawerLayout.openDrawer(GravityCompat.END); // Open drawer from the right side
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) {
            // Handle Home Click
        } else if (id == R.id.nav_profile) {
            // Handle Profile Click
        } else if (id == R.id.nav_settings) {
            // Handle Settings Click
        } else if (id == R.id.nav_logout) {
            // Handle Logout Click
        }

        drawerLayout.closeDrawer(GravityCompat.END);
        return true;
    }

    // Handle back button press
    @Override
    public void onBackPressed() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Exit App");
        builder.setMessage("Are you sure you want to exit?");

        builder.setPositiveButton("Yes", (dialog, which) -> {
            finishAffinity(); // Exit the app completely
        });

        builder.setNegativeButton("No", (dialog, which) -> {
            dialog.dismiss(); // Dismiss the dialog, do nothing
        });

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }
}
