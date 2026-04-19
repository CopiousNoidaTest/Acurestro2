package com.example.acurestro.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acurestro.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReciptAdapter extends RecyclerView.Adapter<ReciptAdapter.ReciptViewHolder> {
    private final List<Map.Entry<Integer, String[]>> selectedProductsList;

    public ReciptAdapter(Map<Integer, String[]> selectedProducts) {
        this.selectedProductsList = new ArrayList<>(selectedProducts.entrySet());
    }

    @NonNull
    @Override
    public ReciptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.customer_item, parent, false);
        return new ReciptViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReciptViewHolder holder, int position) {
        Map.Entry<Integer, String[]> entry = selectedProductsList.get(position);
        String[] productData = entry.getValue();

        // ✅ Product Name
        holder.item.setText(productData[0]);

        // ✅ Rate per Item
        double pricePerItem = Double.parseDouble(productData[1]);
        holder.rate.setText("₹" + String.format("%.2f", pricePerItem));

        // ✅ Quantity
        int quantity = Integer.parseInt(productData[2]);
        holder.qty.setText(String.valueOf(quantity));

        // ✅ Total Price (Rate * Quantity)
        double totalPrice = pricePerItem * quantity;
        holder.itemTotal.setText("₹" + String.format("%.2f", totalPrice));
    }

    @Override
    public int getItemCount() {
        return selectedProductsList.size();
    }

    public static class ReciptViewHolder extends RecyclerView.ViewHolder {
        TextView item, qty, rate, itemTotal;

        public ReciptViewHolder(@NonNull View itemView) {
            super(itemView);

            item = itemView.findViewById(R.id.tvItemName);
            qty = itemView.findViewById(R.id.tvItemqty);
            rate = itemView.findViewById(R.id.tvItemRate);
            itemTotal = itemView.findViewById(R.id.tvItemTotal);
        }
    }
}
