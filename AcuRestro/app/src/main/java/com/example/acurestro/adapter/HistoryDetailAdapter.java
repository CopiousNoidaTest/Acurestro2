package com.example.acurestro.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.acurestro.R;
import com.example.acurestro.model.History;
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
}
