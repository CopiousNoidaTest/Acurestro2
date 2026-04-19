package com.acural.acurestro.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;

import java.util.List;

public class KOT_Adapter extends RecyclerView.Adapter<KOT_Adapter.kotViewHolder> {

    private List<String[]> items;

    public KOT_Adapter(List<String[]> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public kotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.kot_item, parent, false);
        return new kotViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull kotViewHolder holder, int position) {
        String[] item = items.get(position);
        holder.serialNo.setText(String.valueOf(position + 1));
        holder.itemName.setText(item[0]); // product name
        holder.itemQty.setText(item[2]);  // quantity
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class kotViewHolder extends RecyclerView.ViewHolder {
        TextView serialNo, itemName, itemQty;

        public kotViewHolder(@NonNull View itemView) {
            super(itemView);
            serialNo = itemView.findViewById(R.id.tvSerialName);
            itemName = itemView.findViewById(R.id.tvItemNameKOT);
            itemQty = itemView.findViewById(R.id.tvQtyKot);
        }
    }
}

