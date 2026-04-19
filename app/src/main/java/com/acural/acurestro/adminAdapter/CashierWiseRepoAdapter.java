package com.acural.acurestro.adminAdapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;

import java.util.List;

public class CashierWiseRepoAdapter extends RecyclerView.Adapter<CashierWiseRepoAdapter.ViewHolder> {

    private List<String> cashierNames;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(String cashierName);
    }

    public CashierWiseRepoAdapter(List<String> cashierNames, OnItemClickListener listener) {
        this.cashierNames = cashierNames;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cashier_name, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String name = cashierNames.get(position);
        holder.cashierName.setText(name);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(name);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cashierNames.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView cashierName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cashierName = itemView.findViewById(R.id.tv_cashier_name);
        }
    }
}


