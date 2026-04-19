package com.acural.acurestro.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.Order;

import java.util.List;

public class CancelOrderAdapter extends RecyclerView.Adapter<CancelOrderAdapter.PendingViewHolder> {

    private Context context;
    private List<Order> orderList;

    public CancelOrderAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public PendingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.pendingorder_item, parent, false);
        return new PendingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PendingViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.itemNamep.setText(order.getProduct());
        holder.itemQTYp.setText(String.valueOf(order.getQuantity()));
        holder.itemRatep.setText(String.valueOf(order.getRate()));

        // Calculate total dynamically
        double total = order.getQuantity() * order.getRate();
        holder.itemTotalp.setText(String.format("%.2f", total));
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class PendingViewHolder extends RecyclerView.ViewHolder {
        TextView itemNamep, itemQTYp, itemRatep, itemTotalp;

        public PendingViewHolder(@NonNull View itemView) {
            super(itemView);
            itemNamep = itemView.findViewById(R.id.txtItemNamep);
            itemQTYp = itemView.findViewById(R.id.txtItemqtyp);
            itemRatep = itemView.findViewById(R.id.txtItemRatep);
            itemTotalp = itemView.findViewById(R.id.txtItemTotalp);
        }
    }
}
