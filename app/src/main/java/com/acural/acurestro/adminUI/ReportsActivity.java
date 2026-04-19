package com.acural.acurestro.adminUI;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.acural.acurestro.R;

public class ReportsActivity extends AppCompatActivity {

    LinearLayout salesSummary, salesReport, dayWiseReport, categoriesItem, itemWiseReport, cashierWiseReport;
    ImageView reportBack;
    View view;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        ConstraintLayout mainContent1 = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(mainContent1, new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {

                Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());

                int bottomPadding = Math.max(systemBarsInsets.bottom, imeInsets.bottom);

                v.setPadding(
                        systemBarsInsets.left,
                        systemBarsInsets.top,
                        systemBarsInsets.right,
                        bottomPadding
                );

                return WindowInsetsCompat.CONSUMED;
            }
        });

        salesSummary= findViewById(R.id.llSalesSummary);
        salesReport= findViewById(R.id.llSalesReports);
        dayWiseReport= findViewById(R.id.llDyWiseReport);
        categoriesItem= findViewById(R.id.llCategoriesItemWiseRepo);
        itemWiseReport= findViewById(R.id.llItemWiseReportt);
        cashierWiseReport= findViewById(R.id.llCashierWiseReport);
        reportBack= findViewById(R.id.imgReportBack);
        view= findViewById(R.id.view);

        dayWiseReport.setVisibility(View.GONE);
        view.setVisibility(View.GONE);


        reportBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        cashierWiseReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ReportsActivity.this, CashierWiseReportActivity.class);
                startActivity(intent);
            }
        });

        itemWiseReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ReportsActivity.this, ItemWiseReportActivity.class);
                startActivity(intent);
            }
        });

        salesSummary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ReportsActivity.this, SalesSummaryActivity.class);
                startActivity(intent);
            }
        });

        salesReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ReportsActivity.this, SalesReportActivity.class);
                startActivity(intent);
            }
        });

        dayWiseReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ReportsActivity.this, DayWiseReportActivity.class);
                startActivity(intent);
            }
        });

        categoriesItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(ReportsActivity.this, CategoriesItemWiseActivity.class);
                startActivity(intent);
            }
        });
    }
}