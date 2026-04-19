package com.acural.acurestro.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.History;

import java.util.List;

public class HistoryDetailAdapter extends RecyclerView.Adapter<HistoryDetailAdapter.ViewHolder> {

    private Context context;
    private List<History> historyList;

    // ✅ Constructor with Context & List of History
    public HistoryDetailAdapter(Context context, List<History> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        History history = historyList.get(position);

        // ✅ Setting values properly
        holder.historyItemName.setText(history.getHistoryProduct());
        holder.historyItemQty.setText(String.valueOf(history.getHistoryQuantity()));
        holder.historyItemRate.setText(String.valueOf(history.getHistoryRate()));

        // Calculate total dynamically
        double total = history.getHistoryQuantity() * history.getHistoryRate();
        holder.historyItemAmount.setText(String.format("%.2f", total));




    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView historyItemName, historyItemQty, historyItemRate, historyItemAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            historyItemName = itemView.findViewById(R.id.tvHistoryItemName);
            historyItemQty = itemView.findViewById(R.id.tvHistoryItemqty);
            historyItemRate = itemView.findViewById(R.id.tvHistoryItemRate);
            historyItemAmount = itemView.findViewById(R.id.tvHistoryItemTotal);
        }
    }

    public List<History> getHistoryList() {
        return historyList;
    }
}



//=====================
//

//
//import android.content.Context;
//import android.util.Log;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.example.acurestro.R;
//
//import com.example.acurestro.model.History;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class HistoryDetailAdapter extends RecyclerView.Adapter<HistoryDetailAdapter.ViewHolder> {
//
//    private Context context;
//    private List<History> historyList;
//
//    // -----------------------------------------
//    // ✅ Safe Constructor → No crash on null
//    // -----------------------------------------
//    public HistoryDetailAdapter(Context context, List<History> historyList) {
//        this.context = context;
//        this.historyList = historyList != null ? historyList : new ArrayList<>();
//
//    }
//
//    @NonNull
//    @Override
//    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(context)
//                .inflate(R.layout.item_order_history, parent, false);
//        return new ViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//
//        History history = historyList.get(position);
//
//        if (history == null) {
//            Log.e("HISTORY_ADAPTER", "⚠ Null history item at position " + position);
//            return;
//        }
//
//        String name = history.getHistoryProduct();
//        double qty = history.getHistoryQuantity();
//        double rate = history.getHistoryRate();
//
//        double total = qty * rate;
//
//        // -----------------------------------------
//        // 🔥 Set values safely
//        // -----------------------------------------
//        holder.historyItemName.setText(name != null ? name : "—");
//        holder.historyItemQty.setText(String.valueOf(qty));
//        holder.historyItemRate.setText(String.format("%.2f", rate));
//        holder.historyItemAmount.setText(String.format("%.2f", total));
//
//        // -----------------------------------------
//        // 🔥 Add logs for debugging
//        // -----------------------------------------
//        Log.d("HISTORY_ADAPTER",
//                "Name: " + name +
//                        " | Qty: " + qty +
//                        " | Rate: " + rate +
//                        " | Total: " + total);
//    }
//
//    @Override
//    public int getItemCount() {
//        return historyList.size();
//    }
//
//    public static class ViewHolder extends RecyclerView.ViewHolder {
//        TextView historyItemName, historyItemQty, historyItemRate, historyItemAmount;
//
//        public ViewHolder(@NonNull View itemView) {
//            super(itemView);
//
//            historyItemName = itemView.findViewById(R.id.tvHistoryItemName);
//            historyItemQty = itemView.findViewById(R.id.tvHistoryItemqty);
//            historyItemRate = itemView.findViewById(R.id.tvHistoryItemRate);
//            historyItemAmount = itemView.findViewById(R.id.tvHistoryItemTotal);
//        }
//    }
//
//    // -----------------------------------------
//    // 🔥 Getter for ReciptAdapter
//    // -----------------------------------------
//    public List<History> getHistoryList() {
//        return historyList;
//    }
//
//
//}




