package com.example.acurestro.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.acurestro.R;
import com.example.acurestro.model.ProductResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashMap;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<ProductResponse.Datum> productList;
    private OnProductSelectListener onProductSelectListener;
    private Set<Integer> selectedProductIds;
    private HashMap<Integer, Integer> productColorMap;  // **To store color for each product**

    // **Define 10 fixed colors**
    private final int[] COLORS = {
            Color.parseColor("#FFC107"), // Amber
            Color.parseColor("#FF5722"), // Deep Orange
            Color.parseColor("#4CAF50"), // Green
            Color.parseColor("#2196F3"), // Blue
            Color.parseColor("#9C27B0"), // Purple
            Color.parseColor("#E91E63"), // Pink
            Color.parseColor("#795548"), // Brown
            Color.parseColor("#607D8B"), // Blue Grey
            Color.parseColor("#3F51B5"), // Indigo
            Color.parseColor("#00BCD4")  // Cyan
    };

    public ProductAdapter(List<ProductResponse.Datum> productList, OnProductSelectListener listener, Set<Integer> selectedProductIds) {
        this.productList = productList;
        this.onProductSelectListener = listener;
        this.selectedProductIds = selectedProductIds;
        this.productColorMap = new HashMap<>();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        ProductResponse.Datum datum = productList.get(position);
        int productId = datum.getId();
        String productName = datum.getName();
        double productPrice = Double.parseDouble(datum.getBasePrice());

        holder.productName.setText(productName);
        holder.productPrice.setText("₹" + productPrice);

        // **Check if product is selected**
        if (selectedProductIds.contains(productId)) {
            if (!productColorMap.containsKey(productId)) {
                // **Assign a new color based on selection count**
                int colorIndex = productColorMap.size() % COLORS.length;
                productColorMap.put(productId, COLORS[colorIndex]);
            }
            holder.itemView.setBackgroundColor(productColorMap.get(productId));
            holder.productName.setTextColor(Color.WHITE);
            holder.productPrice.setTextColor(Color.WHITE);
        } else {
            holder.itemView.setBackgroundColor(Color.parseColor("#FFFFFF"));
            holder.productName.setTextColor(Color.BLACK);
            holder.productPrice.setTextColor(Color.BLACK);
            productColorMap.remove(productId); // **Remove color mapping on deselect**
        }

        // **Handle click for selection toggle**
        holder.itemView.setOnClickListener(v -> {
            if (selectedProductIds.contains(productId)) {
                selectedProductIds.remove(productId);
                productColorMap.remove(productId);  // **Remove color on deselect**
            } else {
                selectedProductIds.add(productId);
                int colorIndex = productColorMap.size() % COLORS.length;
                productColorMap.put(productId, COLORS[colorIndex]);
            }

            notifyItemChanged(position);  // ✅ Only refresh the clicked item
            onProductSelectListener.onProductSelected(productId, productName, productPrice, selectedProductIds.contains(productId));
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView productName, productPrice;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.tvProductName);
            productPrice = itemView.findViewById(R.id.tvProductPrice);
        }
    }

    public interface OnProductSelectListener {
        void onProductSelected(int productId, String productName, double price, boolean isSelected);
    }
}
