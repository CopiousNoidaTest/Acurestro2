package com.example.acurestro.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acurestro.R;
import com.example.acurestro.model.Pending;

import java.util.List;

public class PendingOrderAdapter extends RecyclerView.Adapter<PendingOrderAdapter.ViewHolder> {

    private Context context;
    private List<Pending> pendingOrders;

    public PendingOrderAdapter(Context context, List<Pending> pendingOrders) {
        this.context = context;
        this.pendingOrders = pendingOrders;
    }

    @NonNull
    @Override
    public PendingOrderAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.pending_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PendingOrderAdapter.ViewHolder holder, int position) {
        Pending pending = pendingOrders.get(position);

        holder.itemName.setText(pending.getProduct());
        holder.itemQTY.setText(String.valueOf(pending.getQuantity()));
        holder.itemRate.setText(String.valueOf(pending.getRate()));

        // Calculate total dynamically
        double total = pending.getQuantity() * pending.getRate();
        holder.itemTotal.setText(String.format("%.2f", total));
    }

    @Override
    public int getItemCount() {
        return pendingOrders.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView itemName, itemQTY, itemRate, itemTotal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.tvPendingItemName);
            itemQTY = itemView.findViewById(R.id.tvPendingItemqty);
            itemRate = itemView.findViewById(R.id.tvPendingItemRate);
            itemTotal = itemView.findViewById(R.id.tvPendingItemTotal);
        }
    }
}
