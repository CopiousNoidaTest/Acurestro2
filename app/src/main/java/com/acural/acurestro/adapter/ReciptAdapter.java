package com.acural.acurestro.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.ProductHis;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
/*

public class ReciptAdapter extends RecyclerView.Adapter<ReciptAdapter.ReciptViewHolder> {
    private final List<Map.Entry<Integer, String[]>> selectedProductsList;

    public ReciptAdapter(Map<Integer, String[]> selectedProducts) {
        this.selectedProductsList = new ArrayList<>(selectedProducts.entrySet());
    }

    // 👇 ADD THIS GETTER METHOD
    public List<Map.Entry<Integer, String[]>> getSelectedProductsList() {
        return selectedProductsList;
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

        // ------------------- DEBUG LOG -------------------
        Log.d("ReciptAdapter", "Position: " + position
                + " | ProductID: " + entry.getKey()
                + " | Name: " + productData[0]
                + " | PricePerItem: " + productData[1]
                + " | Quantity: " + productData[2]);

        // ✅ Product Name
        holder.item.setText(productData[0]);

        // ✅ Correct
        double pricePerItem;
        if (productData.length > 3) {
            pricePerItem = Double.parseDouble(productData[3]); // sahi per-unit price
        } else {
            pricePerItem = Double.parseDouble(productData[1]); // fallback (agar 3rd index na ho)
        }

        holder.rate.setText("₹" + String.format("%.2f", pricePerItem));
        Log.d("ReciptAdapter", "TotalPrice for ProductID " + entry.getKey() + ": " + pricePerItem);

        // ✅ Quantity old index = 2
        double quantity = Double.parseDouble(productData[2]);
        holder.qty.setText(String.valueOf(quantity));

        // ✅ Total Price (Rate * Quantity)
        double totalPrice = pricePerItem * quantity;
        holder.itemTotal.setText("₹" + String.format("%.2f", totalPrice));

        // ------------------- DEBUG LOG FOR TOTAL -------------------
        Log.d("ReciptAdapter", "TotalPrice for ProductID " + entry.getKey() + ": " + totalPrice);
    }

    @Override
    public int getItemCount() {
        return selectedProductsList.size();
    }

    public static class ReciptViewHolder extends RecyclerView.ViewHolder {
        TextView item, qty, rate, itemTotal;

        public ReciptViewHolder(@NonNull View itemView) {3`
            super(itemView);
            item = itemView.findViewById(R.id.tvItemName);
            qty = itemView.findViewById(R.id.tvItemqty);
            rate = itemView.findViewById(R.id.tvItemRate);
            itemTotal = itemView.findViewById(R.id.tvItemTotal);
        }
    }

}
*/


public class ReciptAdapter extends RecyclerView.Adapter<ReciptAdapter.ReciptViewHolder> {

    private List<Map.Entry<Integer, String[]>> mapList = null;
    private List<ProductHis> productHisList = null;
    private boolean isHistory = false;


    // 👉 Constructor for Pending Order (Map Data)
    public ReciptAdapter(Map<Integer, String[]> selectedProducts) {
        if (selectedProducts != null) {
            this.mapList = new ArrayList<>(selectedProducts.entrySet());
        }
        this.isHistory = false;
    }

    public boolean isHistory() {
        return isHistory;
    }


    public List<Map.Entry<Integer, String[]>> getSelectedProductsList() {
        return mapList;
    }


    @NonNull
    @Override
    public ReciptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.customer_item, parent, false);
        return new ReciptViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReciptViewHolder holder, int position) {
        Map.Entry<Integer, String[]> entry = mapList.get(position);
        String[] productData = entry.getValue();

        /* ---------- ITEM NAME (ONLY NAME WILL SHOW) ---------- */
        String itemName = getOnlyName(productData[0], productData[1]);
        holder.item.setText(itemName);

        /* ---------- QUANTITY ---------- */
        double quantity;
        try {
            quantity = Double.parseDouble(productData[2]);
        } catch (Exception e) {
            quantity = 0;
        }
        holder.qty.setText(String.valueOf(quantity));

        /* ---------- PRICE ---------- */
        double pricePerItem;
        try {
            pricePerItem = Double.parseDouble(productData[3]);
        } catch (Exception e) {
            pricePerItem = 0;
        }
        holder.rate.setText("₹" + String.format("%.2f", pricePerItem));

        /* ---------- TOTAL ---------- */
        double total = quantity * pricePerItem;
        holder.itemTotal.setText("₹" + String.format("%.2f", total));


    }

    @Override
    public int getItemCount() {
        if (isHistory) {
            return productHisList == null ? 0 : productHisList.size();
        } else {
            return mapList == null ? 0 : mapList.size();
        }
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
    private String getOnlyName(String value0, String value1) {

        // case 1: value 0 null या empty
        if (value0 == null || value0.trim().isEmpty()) {
            return value1;
        }

        // case 2: value 0 number है (0,1,2,10 etc.)
        if (value0.matches("\\d+")) {
            return value1;
        }

        // case 3: value 0  valid name है
        return value0;
    }

    // 🔹 Call this to dynamically update the list
    public void updateList(Map<Integer, String[]> newMap) {
        mapList.clear();
        if (newMap != null) {
            mapList.addAll(newMap.entrySet());
        }
        notifyDataSetChanged();
    }
}


