package com.acural.acurestro.adapter;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.ProductResponseSearch;

import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

    private List<ProductResponseSearch> productList;

    public SearchAdapter(List<ProductResponseSearch> productList) {
        this.productList = productList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.view_linear, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductResponseSearch product = productList.get(position);

        holder.productName.setText(product.getName() != null ? product.getName() : "No Name");

        double mrp = product.getMrp() != 0 ? product.getMrp() : 0;
        holder.productPrice.setText("₹ " + mrp);

        // ✅ Background color list
        int[] colors = {
                android.graphics.Color.parseColor("#FFEBEE"), // Light Red
                android.graphics.Color.parseColor("#E8F5E9"), // Light Green
                android.graphics.Color.parseColor("#E3F2FD"), // Light Blue
                android.graphics.Color.parseColor("#FFF3E0"), // Light Orange
                android.graphics.Color.parseColor("#F3E5F5")  // Light Purple
        };

        // ✅ Set background color based on position (repeat pattern)
        int colorIndex = position % colors.length;
        holder.itemView.setBackgroundColor(colors[colorIndex]);

        holder.itemView.setOnClickListener(v -> {
            String id = product.getProductId() != null
                    ? String.valueOf(product.getProductId())
                    : (product.getId() != null ? String.valueOf(product.getId()) : "N/A");

            String name = product.getName() != null ? product.getName() : "No Name";
            double price = product.getMrp();

            // Save in SharedPreferences
            SharedPreferences prefs = v.getContext().getSharedPreferences("ProductPrefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("id", id);
            editor.putString("name", name);
            editor.putFloat("price", (float) price);
            editor.apply();

            android.util.Log.d("SearchAdapter", "Saved → ID: " + id + " | Name: " + name + " | Price: ₹" + price);

            // ✅ Finish Activity and go back
            ((Activity) v.getContext()).finish();
        });
    }



    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView productName, productPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.tvProductNameTab);
            productPrice = itemView.findViewById(R.id.tvProductPriceTab);
        }
    }
}
