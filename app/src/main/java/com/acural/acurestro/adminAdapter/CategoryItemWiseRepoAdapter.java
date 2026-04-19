package com.acural.acurestro.adminAdapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.ItemReport;

import java.util.List;

public class CategoryItemWiseRepoAdapter extends RecyclerView.Adapter<CategoryItemWiseRepoAdapter.ItemWiseViewHolder> {

    List<ItemReport> itemList;

    public CategoryItemWiseRepoAdapter(List<ItemReport> itemList) {
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public ItemWiseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_wiese, parent, false);
        return new ItemWiseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemWiseViewHolder holder, int position) {
        ItemReport item = itemList.get(position);
        holder.itemName.setText(item.getName());
        holder.itemQty.setText(String.valueOf(item.getQuantity()));
        holder.itemPrice.setText(String.format("₹%.2f", item.getTotalPrice()));
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ItemWiseViewHolder extends RecyclerView.ViewHolder {
        TextView itemName, itemPrice, itemQty;

        public ItemWiseViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.itemName);
            itemPrice = itemView.findViewById(R.id.itemPrice);
            itemQty = itemView.findViewById(R.id.itemQty);
        }
    }
}

