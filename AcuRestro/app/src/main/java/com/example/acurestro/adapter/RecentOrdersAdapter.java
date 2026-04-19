package com.example.acurestro.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.acurestro.DatabaseHelper;
import com.example.acurestro.R;
import com.example.acurestro.UI.OrderDetailActivity;
import com.example.acurestro.UI.PendingOrdersActivity;
import com.example.acurestro.model.RecentOrderResponse;

import java.util.List;

public class RecentOrdersAdapter extends RecyclerView.Adapter<RecentOrdersAdapter.ViewHolder> {

    private List<RecentOrderResponse> ordersList;
    private Context context;
    public  static String orderNumberGloble,billNumberGloble,tokenNumberGloble,qrGloble,type;

    public RecentOrdersAdapter(Context context, List<RecentOrderResponse> ordersList) {
        this.context = context;
        this.ordersList = ordersList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recent, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecentOrderResponse order = ordersList.get(position);
        holder.txtOrderNumber.setText(order.getOrderNumber());
        holder.txtStatus.setText(order.getPaymentStatus());
        holder.txtDate.setText(order.getDate());

        // Click listener for opening order details
        holder.itemView.setOnClickListener(v -> {
            Intent intent;
            if (order.getPaymentStatus().equalsIgnoreCase("Pending")) {
                type="Pending";
                // Open Pending Orders Activity
                intent = new Intent(context, PendingOrdersActivity.class);
            } else {
                // Open Order Details Activity
                type="";
                intent = new Intent(context, OrderDetailActivity.class);
            }
            intent.putExtra("ORDER_ID", order.getOrderNumber()); // Pass Order ID
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return ordersList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtOrderNumber, txtStatus, txtDate;

        public ViewHolder(View itemView) {
            super(itemView);
            txtOrderNumber = itemView.findViewById(R.id.txtOrderNumber);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtDate = itemView.findViewById(R.id.txtDate);
        }
    }

    public void removePendingOrder(String paidOrderNo) {
        for (int i = 0; i < ordersList.size(); i++) {
            if (ordersList.get(i).getOrderNumber().equals(paidOrderNo) &&
                    ordersList.get(i).getPaymentStatus().equalsIgnoreCase("Pending")) {

                // SQLite se delete kar raha hai
                DatabaseHelper dbHelper = new DatabaseHelper(context);
                dbHelper.deletePendingOrder(paidOrderNo);

                // RecyclerView se remove kar raha hai
                ordersList.remove(i);
                notifyItemRemoved(i);
                break;
            }
        }
    }

}
