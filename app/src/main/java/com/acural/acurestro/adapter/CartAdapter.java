package com.acural.acurestro.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final List<Map.Entry<Integer, String[]>> selectedProductsList;
    private final Map<Integer, String[]> selectedProductsMap;
    private final OnCartUpdatedListener cartUpdatedListener;

    public interface OnCartUpdatedListener {
        void onQuantityChanged(int productId, double newQuantity);
        void onItemLongPressed(int productId);
    }

    public CartAdapter(Map<Integer, String[]> selectedProducts, OnCartUpdatedListener listener) {
        this.selectedProductsMap = selectedProducts;
        this.selectedProductsList = new ArrayList<>(selectedProducts.entrySet());
        this.cartUpdatedListener = listener;
    }


    public List<Map.Entry<Integer, String[]>> getSelectedProductsList() {
        return new ArrayList<>(selectedProductsMap.entrySet());
    }
    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.cart_item, parent, false);
        return new CartViewHolder(view);
    }


    //old
//    @Override
//    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
//        Map.Entry<Integer, String[]> entry = selectedProductsList.get(position);
//        String[] productData = entry.getValue();
//
//        String productName = productData[0];
//        double totalFromServer = Double.parseDouble(productData[1]);
//        String quantityStr = productData[2];   // Exact quantity string from server
//        double pricePerItem = Double.parseDouble(productData[3]);
//
//        double quantityDouble = Double.parseDouble(quantityStr);
//        double totalPrice = pricePerItem * quantityDouble;
//
//        holder.item.setText(productName);
//        holder.price.setText("₹" + String.format("%.2f", totalPrice));
//        holder.productQty.setText(quantityStr);  // ✅ EXACTLY jaise server se aaya
//
//        Log.d("CART_ADAPTER", "Bind => Product: " + productName +
//                ", Qty: " + quantityStr +
//                ", PricePerItem: " + pricePerItem +
//                ", Total: " + totalPrice +
//                " (ServerTotal=" + totalFromServer + ")");
//
//        // 🔼 Increase Quantity (increment by 1, decimal part maintain nahi)
//        holder.increase.setOnClickListener(v -> {
//            double currentQty = Double.parseDouble(productData[2]);
//            double newQty = currentQty + 1;  // integer increment
//            productData[2] = String.format("%.3f", newQty);  // 1.000, 2.000 etc.
//
//            holder.productQty.setText(productData[2]);
//            holder.price.setText("₹" + String.format("%.2f", pricePerItem * newQty));
//
//            cartUpdatedListener.onQuantityChanged(entry.getKey(), Double.parseDouble(productData[2]));
//
//        });
//
//        // 🔽 Decrease Quantity
//        holder.decrease.setOnClickListener(v -> {
//            double currentQty = Double.parseDouble(productData[2]);
//            double newQty = currentQty - 1;
//
//            if (newQty > 0) {
//                productData[2] = String.format("%.3f", newQty);
//                holder.productQty.setText(productData[2]);
//                holder.price.setText("₹" + String.format("%.2f", pricePerItem * newQty));
//                cartUpdatedListener.onQuantityChanged(entry.getKey(), Double.parseDouble(productData[2]));
//
//            } else {
//                cartUpdatedListener.onQuantityChanged(entry.getKey(), 0.0);
//
//            }
//        });
//
//        // 🗑 Long press delete
//        holder.itemView.setOnLongClickListener(v -> {
//            cartUpdatedListener.onItemLongPressed(entry.getKey());
//            return true;
//        });
//    }


    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Map.Entry<Integer, String[]> entry = selectedProductsList.get(position);
        String[] productData = entry.getValue();

        String productName = productData[0];
        double totalFromServer = Double.parseDouble(productData[1]);
        String quantityStr = productData[2];
        double pricePerItem = Double.parseDouble(productData[3]);
        String basePrice = (productData.length > 4) ? productData[4] : "0.0"; // ✅ safe base price

        double quantityDouble = Double.parseDouble(quantityStr);
        double totalPrice = pricePerItem * quantityDouble;

        holder.item.setText(productName);
        holder.price.setText("₹" + String.format("%.2f", totalPrice));
        holder.productQty.setText(quantityStr);

        Log.d("CART_ADAPTER", "Bind => Product: " + productName +
                ", Qty: " + quantityStr +
                ", Rate: " + pricePerItem +
                ", Total: " + totalPrice +
                ", BasePrice: " + basePrice +
                " (ServerTotal=" + totalFromServer + ")");

        // 🔼 Increase Quantity
        holder.increase.setOnClickListener(v -> {
            double currentQty = Double.parseDouble(productData[2]);
            double newQty = currentQty + 1;
            productData[2] = String.format("%.3f", newQty);

            double newTotal = pricePerItem * newQty;
            productData[1] = String.format("%.2f", newTotal); // ✅ FIX: update total price in map

            holder.productQty.setText(productData[2]);
            holder.price.setText("₹" + String.format("%.2f", newTotal));

            // 🧠 Debug log
            Log.d("CART_ADAPTER_INC", "⬆️ Increased: " + productName);
            Log.d("CART_ADAPTER_INC", "   Qty: " + newQty);
            Log.d("CART_ADAPTER_INC", "   Rate: ₹" + pricePerItem);
            Log.d("CART_ADAPTER_INC", "   Base Price: ₹" + basePrice);
            Log.d("CART_ADAPTER_INC", "   Total: ₹" + newTotal);
            Log.d("CART_ADAPTER_INC", "-----------------------------------------");

            cartUpdatedListener.onQuantityChanged(entry.getKey(), newQty);
        });

        // 🔽 Decrease Quantity
        holder.decrease.setOnClickListener(v -> {
            double currentQty = Double.parseDouble(productData[2]);
            double newQty = currentQty - 1;

            if (newQty > 0) {
                productData[2] = String.format("%.3f", newQty);
                double newTotal = pricePerItem * newQty;
                productData[1] = String.format("%.2f", newTotal); // ✅ FIX: update total price in map

                holder.productQty.setText(productData[2]);
                holder.price.setText("₹" + String.format("%.2f", newTotal));

                // 🧠 Debug log
                Log.d("CART_ADAPTER_DEC", "⬇️ Decreased: " + productName);
                Log.d("CART_ADAPTER_DEC", "   Qty: " + newQty);
                Log.d("CART_ADAPTER_DEC", "   Rate: ₹" + pricePerItem);
                Log.d("CART_ADAPTER_DEC", "   Base Price: ₹" + basePrice);
                Log.d("CART_ADAPTER_DEC", "   Total: ₹" + newTotal);
                Log.d("CART_ADAPTER_DEC", "-----------------------------------------");

                cartUpdatedListener.onQuantityChanged(entry.getKey(), newQty);
            } else {
                Log.d("CART_ADAPTER_DEC", "🗑 Quantity reached 0, removing item: " + productName);
                cartUpdatedListener.onQuantityChanged(entry.getKey(), 0.0);
            }
        });

        // 🗑 Long press delete
        holder.itemView.setOnLongClickListener(v -> {
            cartUpdatedListener.onItemLongPressed(entry.getKey());
            return true;
        });
    }



    @Override
    public int getItemCount() {
        return selectedProductsList.size();
    }

    public void updateCartList() {
        selectedProductsList.clear();
        selectedProductsList.addAll(selectedProductsMap.entrySet());
        notifyDataSetChanged();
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


    private String formatQuantity(double value) {
        if (value == Math.floor(value)) {
            // ✅ pure integer h (1.000, 2.000) to sirf integer dikha
            return String.valueOf((int) value);
        } else {
            // ✅ warna jitna decimal h utna hi rakho
            return String.format("%.3f", value);
        }
    }

}
