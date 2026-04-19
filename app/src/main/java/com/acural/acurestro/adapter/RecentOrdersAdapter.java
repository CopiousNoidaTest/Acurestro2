package com.acural.acurestro.adapter;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.UI.CancelOrderActivity;
import com.acural.acurestro.UI.OrderDetailActivity;
import com.acural.acurestro.UI.PendingOrdersActivity;
import com.acural.acurestro.model.RecentOrderResponse;
import com.acural.acurestro.utils.DatabaseHelper;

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
        holder.txtOrderNumber.setText(order.getOrderNumber().replaceAll("\\D+", ""));
        holder.txtStatus.setText(order.getPaymentStatus());
        holder.txtDate.setText(order.getDate());

        // Click listener for opening order details
        holder.itemView.setOnClickListener(v -> {
            Intent intent;

            SharedPreferences sharedPreferences = context.getSharedPreferences("OrderPrefs", MODE_PRIVATE);
            sharedPreferences.edit().clear().apply();

            if (order.getPaymentStatus().equalsIgnoreCase("Pending")) {
                type="Pending";
                // Open Pending Orders Activity
                intent = new Intent(context, PendingOrdersActivity.class);
            } else if (order.getPaymentStatus().equalsIgnoreCase("Paid")){
                // Open Order Details Activity
                type="";
                intent = new Intent(context, OrderDetailActivity.class);
            } else  {
                type="";
                intent = new Intent(context, CancelOrderActivity.class);
            }
            intent.putExtra("ORDER_ID", order.getOrderNumber()); // Pass Order ID
            intent.putExtra("pending", "Pending");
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
