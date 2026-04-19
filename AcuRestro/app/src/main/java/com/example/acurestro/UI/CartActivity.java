package com.example.acurestro.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acurestro.DatabaseHelper;
import com.example.acurestro.R;
import com.example.acurestro.adapter.CartAdapter;

import java.util.HashMap;
import java.util.Map;

public class CartActivity extends AppCompatActivity {

    private RecyclerView cartItem;
    private CartAdapter cartAdapter;
    private TextView itemTotal, totalPrice, totalQuantity;
    Button back, checkOut;
    private Map<Integer, String[]> selectedProducts = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        totalQuantity= findViewById(R.id.tvTotalQuantity);
        itemTotal = findViewById(R.id.tvItemTotal);
        totalPrice = findViewById(R.id.tvTotalPrice);
        checkOut= findViewById(R.id.btncheckout);
        cartItem = findViewById(R.id.rvCartItem);
        back= findViewById(R.id.btnBack);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();  // ✅ Close current activity and go back to previous one with existing data
            }
        });

// CartActivity.java - Pass selected cart items to ReciptActivity
        checkOut.setOnClickListener(v -> {
            Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
            intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
            intent.putExtra("totalPrice", totalPrice.getText().toString());
            startActivity(intent);
        });

        cartItem.setLayoutManager(new LinearLayoutManager(this));

        if (getIntent().getSerializableExtra("selectedProducts") != null) {
            selectedProducts = (Map<Integer, String[]>) getIntent().getSerializableExtra("selectedProducts");
        }

        // ✅ Ensure all entries have at least 3 elements (name, price, quantity)
        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
            if (entry.getValue().length < 3) {
                selectedProducts.put(entry.getKey(), new String[]{entry.getValue()[0], entry.getValue()[1], "1"}); // Default quantity = 1
            }
        }

        // ✅ Pass correct method reference
        cartAdapter = new CartAdapter(selectedProducts, this::updateCartSummary);
        cartItem.setAdapter(cartAdapter);











        updateCartSummary();  // Initial update
    }

    public void updateCartSummary() {
        int uniqueItems = selectedProducts.size(); // ✅ Count only unique products
        int totalItems = 0;
        double totalAmount = 0.0;

        for (String[] values : selectedProducts.values()) {
            int quantity = Integer.parseInt(values[2]);
            double price = Double.parseDouble(values[1]);

            totalItems += quantity;
            totalAmount += price * quantity;
        }

        itemTotal.setText(String.valueOf(uniqueItems));  // ✅ Show only unique item count
        totalQuantity.setText(String.valueOf(totalItems)); // 🆗 Already correct
        totalPrice.setText("₹" + String.format("%.2f", totalAmount));
    }

}
