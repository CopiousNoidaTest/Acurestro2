package com.example.acurestro.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.acurestro.R;
import com.example.acurestro.UI.HistoryDetailActivity;
import com.example.acurestro.UI.OrderDetailActivity;
import com.example.acurestro.model.OrderHistoryResponse;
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
        holder.txOrderNumber.setText(order.getOrderNo());
        holder.txStatus.setText(order.getStatus());
        String dateText = (order.getDate() != null && !order.getDate().isEmpty()) ? order.getDate() : "N/A";
        holder.txDate.setText(dateText);

        if (order.getStatus().equalsIgnoreCase("Paid")) {
            holder.txStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.sky_blue));
        } else {
            holder.txStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.red));
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, HistoryDetailActivity.class);
            intent.putExtra("ORDER_IDHistory", order.getOrderNo());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public void updateList(List<OrderHistoryResponse> newList) {
        orderList = newList;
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
}
