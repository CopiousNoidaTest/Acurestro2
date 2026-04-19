package com.acural.acurestro.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.UI.HistoryDetailActivity;
import com.acural.acurestro.UI.PendingOrdersActivity;
import com.acural.acurestro.model.OrderHistoryResponse;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.ViewHolder> {
    private List<OrderHistoryResponse> orderList;
    private Context context;

    public OrderHistoryAdapter(Context context, List<OrderHistoryResponse> orderList) {
        this.orderList = orderList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderHistoryResponse order = orderList.get(position);
        holder.txOrderNumber.setText(order.getOrderNo().replaceAll("\\D+", ""));
        holder.txStatus.setText(order.getStatus());
        String dateText = (order.getDate() != null && !order.getDate().isEmpty()) ? order.getDate() : "N/A";
        holder.txDate.setText(dateText);

        if (order.getStatus().equalsIgnoreCase("Paid")) {
            holder.txStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.sky_blue));
        } else {
            holder.txStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.red));
        }

        holder.itemView.setOnClickListener(v -> {
            if(order.getStatus().equals("Pending")){
                Intent intent = new Intent(context, PendingOrdersActivity.class);
                intent.putExtra("orderIdHistory", order.getOrderNo());
                intent.putExtra("pendingHistoryStatus", true);
                intent.putExtra("pending", "Pending");
                context.startActivity(intent);
            }else {
                Intent intent = new Intent(context, HistoryDetailActivity.class);
                intent.putExtra("ORDER_IDHistory", order.getOrderNo());
                intent.putExtra("ORDER_STATUS", order.getStatus());
                Log.d("TAG", "onBindViewHolder: "+order.getOrderNo());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public void updateList(List<OrderHistoryResponse> newList) {
        if (newList == null) {
            orderList = new ArrayList<>(); // Prevent null pointer
        } else {
            orderList = newList;
        }
        notifyDataSetChanged();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txOrderNumber, txStatus, txDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txOrderNumber = itemView.findViewById(R.id.txOrderNumber);
            txStatus = itemView.findViewById(R.id.txStatus);
            txDate = itemView.findViewById(R.id.txDate);
        }
    }

    private String formatOrderWith834(String value) {
        if (value == null) return "";

        // Extract digits only
        String digits = value.replaceAll("\\D+", "");

        // If already starts with 834, return as-is
        if (digits.startsWith("834")) {
            return digits;
        }

        // Otherwise prepend 834
        return "834" + digits;
    }

}
