package com.acural.acurestro.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.Pending;

import java.util.ArrayList;
import java.util.List;

public class PendingOrderAdapter extends RecyclerView.Adapter<PendingOrderAdapter.ViewHolder> {

    private Context context;
    private List<Pending> pendingOrders;
    //color
    public static List<String> saveordername = new ArrayList<>();

    public PendingOrderAdapter(Context context, List<Pending> pendingOrders) {
        this.context = context;
        this.pendingOrders = pendingOrders;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.pending_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pending pending = pendingOrders.get(position);

        holder.itemName.setText(pending.getProduct());
        holder.itemQTY.setText(String.valueOf(pending.getQuantity()));
        holder.itemRate.setText(String.valueOf(pending.getRate()));

        // Calculate total dynamically
        double total = pending.getQuantity() * pending.getRate();
        holder.itemTotal.setText(String.format("%.2f", total));
        saveordername.add(pending.getProduct());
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
