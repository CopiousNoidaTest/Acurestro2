package com.acural.acurestro.adminAdapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.ItemReports;

import java.util.List;

public class ItemWiseReportAdapter extends RecyclerView.Adapter<ItemWiseReportAdapter.ItemWiseReportViewHolder> {

    List<ItemReports> itemList;

    public ItemWiseReportAdapter(List<ItemReports> itemList) {
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public ItemWiseReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_item_wise, parent, false);
        return new ItemWiseReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemWiseReportViewHolder holder, int position) {
        ItemReports item = itemList.get(position);
        holder.itemRepo.setText(item.getName());
        holder.noOfItems.setText("×" + item.getQuantity());
        holder.intoOfqty.setText(String.format("₹%.2f", item.getTotalRate()));
        // ✅ Hide these views
        holder.sellDate.setVisibility(View.GONE);
        holder.paymentMode.setVisibility(View.GONE);

        // Agar kabhi show karna ho to use View.VISIBLE
        // holder.sellDate.setVisibility(View.VISIBLE);
        // holder.paymentMode.setVisibility(View.VISIBLE);
    }


    @Override
    public int getItemCount() {
        return itemList != null ? itemList.size() : 0;
    }

    public static class ItemWiseReportViewHolder extends RecyclerView.ViewHolder {

        TextView itemRepo, noOfItems, intoOfqty, sellDate, paymentMode;

        public ItemWiseReportViewHolder(@NonNull View itemView) {
            super(itemView);

            itemRepo = itemView.findViewById(R.id.tvItemReport);
            noOfItems = itemView.findViewById(R.id.noOfItems);
            intoOfqty = itemView.findViewById(R.id.intoOfqty);
            sellDate = itemView.findViewById(R.id.tvSellDate);
            paymentMode = itemView.findViewById(R.id.tvPaymentType);
        }
    }
}

