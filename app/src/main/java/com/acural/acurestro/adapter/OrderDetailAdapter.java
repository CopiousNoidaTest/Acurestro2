// OrderDetailAdapter.java
package com.acural.acurestro.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.Order;

import java.util.List;
import java.util.Locale;

public class OrderDetailAdapter extends RecyclerView.Adapter<OrderDetailAdapter.OrderViewHolder> {
    private Context context;
    private List<Order> orderList;

    public OrderDetailAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_item, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.itemName.setText(order.getProduct());


        // ✅ FIX: Decimal quantity ko properly format karo
        double quantity = order.getQuantity();

        // Check if quantity has decimal part
        if (quantity == (int) quantity) {
            // Integer value (e.g., 1.0 -> 1)
            holder.itemQTY.setText(String.valueOf((int) quantity));
        } else {
            // Decimal value (e.g., 0.500, 1.333)
            // 3 decimal places tak show karo
            holder.itemQTY.setText(String.format(Locale.US, "%.3f", quantity));
        }


        holder.itemRate.setText(String.valueOf(order.getRate()));

        // Calculate total dynamically
        double total = order.getQuantity() * order.getRate();
        holder.itemTotal.setText(String.format("%.2f", total));

        if (order.isMarkedCancelled()) {
            // Set all text fields to red if cancelled
            int redColor = Color.RED;
            holder.itemName.setTextColor(redColor);
            holder.itemQTY.setTextColor(redColor);
            holder.itemRate.setTextColor(redColor);
            holder.itemTotal.setTextColor(redColor);
        } else {
            // Normal black color
            int blackColor = Color.BLACK;
            holder.itemName.setTextColor(blackColor);
            holder.itemQTY.setTextColor(blackColor);
            holder.itemRate.setTextColor(blackColor);
            holder.itemTotal.setTextColor(blackColor);
        }
    }


    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView itemName, itemQTY, itemRate, itemTotal;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.txtItemName);
            itemQTY = itemView.findViewById(R.id.txtItemqty);
            itemRate = itemView.findViewById(R.id.txtItemRate);
            itemTotal = itemView.findViewById(R.id.txtItemTotal);
        }
    }

    public List<Order> getOrderList() {
        return orderList;
    }


    public void removeItem(Order item) {
        orderList.remove(item);
    }

    public void setOrderList(List<Order> newList) {
        this.orderList = newList;
    }

}
