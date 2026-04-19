package com.example.acurestro.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acurestro.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final List<Map.Entry<Integer, String[]>> selectedProductsList;
    private final OnCartUpdatedListener cartUpdatedListener;

    public interface OnCartUpdatedListener {
        void onCartUpdated();
    }

    public CartAdapter(Map<Integer, String[]> selectedProducts, OnCartUpdatedListener listener) {
        this.selectedProductsList = new ArrayList<>(selectedProducts.entrySet());
        this.cartUpdatedListener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.cart_item, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Map.Entry<Integer, String[]> entry = selectedProductsList.get(position);
        String[] productData = entry.getValue();

        String productName = productData[0];
        double pricePerItem = Double.parseDouble(productData[1]);

        // ✅ Ensure array length is at least 3 (if not, set default quantity = 1)
        if (productData.length < 3) {
            entry.setValue(new String[]{productName, productData[1], "1"}); // Default quantity = 1
        }

        int quantity = Integer.parseInt(entry.getValue()[2]);
        double totalPrice = pricePerItem * quantity;

        holder.item.setText(productName);
        holder.price.setText("₹" + String.format("%.2f", totalPrice));
        holder.productQty.setText(String.valueOf(quantity));

        // 🔺 Increase Quantity
        holder.increase.setOnClickListener(v -> {
            int newQuantity = Integer.parseInt(entry.getValue()[2]) + 1;
            entry.getValue()[2] = String.valueOf(newQuantity); // ✅ Update quantity
            holder.productQty.setText(String.valueOf(newQuantity));

            double newTotalPrice = pricePerItem * newQuantity;
            holder.price.setText("₹" + String.format("%.2f", newTotalPrice));

            cartUpdatedListener.onCartUpdated();
        });

        // 🔻 Decrease Quantity (Min = 1)
        holder.decrease.setOnClickListener(v -> {
            int currentQuantity = Integer.parseInt(entry.getValue()[2]);
            if (currentQuantity > 1) {
                int newQuantity = currentQuantity - 1;
                entry.getValue()[2] = String.valueOf(newQuantity); // ✅ Update quantity
                holder.productQty.setText(String.valueOf(newQuantity));

                double newTotalPrice = pricePerItem * newQuantity;
                holder.price.setText("₹" + String.format("%.2f", newTotalPrice));

                cartUpdatedListener.onCartUpdated();
            }
        });
    }

    @Override
    public int getItemCount() {
        return selectedProductsList.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView item, price, productQty;
        ImageButton decrease, increase;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);

            item = itemView.findViewById(R.id.tvItem);
            price = itemView.findViewById(R.id.tvPrice);
            decrease = itemView.findViewById(R.id.btnItemDecrease);
            productQty = itemView.findViewById(R.id.tvItemQuantity);
            increase = itemView.findViewById(R.id.btnItemIncrease);
        }
    }
}
