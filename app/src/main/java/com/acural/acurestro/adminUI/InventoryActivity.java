package com.acural.acurestro.adminUI;

import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.acural.acurestro.R;

public class InventoryActivity extends AppCompatActivity {

    LinearLayout addStock, supplierAccept, buyerInventory, transferStock, stockRequest, addRecipe, itemWieseRecipe, recipeStock, rawMaterial, rawStock;
    ImageView invBack;
    private boolean isLargeScreen = false;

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
            setContentView(R.layout.large_inventory);
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_inventory);
        }

        LinearLayout mainContent1 = findViewById(R.id.main);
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
        invBack= findViewById(R.id.imgInvBack);
        addStock= findViewById(R.id.tvAddStock);
        supplierAccept= findViewById(R.id.tvSupplierInventory);
        buyerInventory= findViewById(R.id.tvBuyerInventory);
//        transferStock= findViewById(R.id.tvTransferItemStock);
//        stockRequest= findViewById(R.id.tvStockHistory);
//        addRecipe= findViewById(R.id.tvAddRecipeStock);
//        itemWieseRecipe= findViewById(R.id.tvItemWise);
//        recipeStock= findViewById(R.id.tvRecipeStock);
//        rawMaterial= findViewById(R.id.tvRawMaterial);
//        rawStock= findViewById(R.id.tvRawAccept);

        invBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        supplierAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(InventoryActivity.this, BuyerInventoryActivity.class);
                startActivity(intent);
                onBackPressed();
            }
        });
        buyerInventory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(InventoryActivity.this, SupplierActivity.class);
                startActivity(intent);
                onBackPressed();
            }
        });

        addStock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(InventoryActivity.this, AddInventoryActivity.class);
                startActivity(intent);
                onBackPressed();
            }
        });
    }
}