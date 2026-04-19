// OrderDetailAdapter.java
package com.example.acurestro.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.acurestro.R;
import com.example.acurestro.model.Order;
import java.util.List;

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
        holder.itemQTY.setText(String.valueOf(order.getQuantity()));
        holder.itemRate.setText(String.valueOf(order.getRate()));

        // Calculate total dynamically
        double total = order.getQuantity() * order.getRate();
        holder.itemTotal.setText(String.format("%.2f", total));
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
}
