package com.acural.acurestro.adminAdapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.BuyerInventoryResponse;

import java.util.List;

public class BuyerInventoryAdapter extends RecyclerView.Adapter<BuyerInventoryAdapter.BuyerViewHolder> {

    private Context context;
    private List<BuyerInventoryResponse.StockInSupplier> list;

    public BuyerInventoryAdapter(Context context, List<BuyerInventoryResponse.StockInSupplier> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public BuyerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_buyer, parent, false);
        return new BuyerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BuyerViewHolder holder, int position) {
        BuyerInventoryResponse.StockInSupplier item = list.get(position);

        holder.supName.setText(item.getName() != null ? item.getName() : "N/A");
        holder.suppAddress.setText(item.getAddress() != null ? item.getAddress() : "N/A");

        if (item.getProduct() != null) {
            holder.supProductName.setText(item.getProduct().getName());
            holder.suppUnitType.setText(item.getProduct().getProductUnitType());
        } else {
            holder.supProductName.setText("Unknown Product");
            holder.suppUnitType.setText("N/A");
        }

        holder.supQTY.setText(String.valueOf(item.getQuantity()));
        holder.suppDate.setText(item.getCreatedAt());
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class BuyerViewHolder extends RecyclerView.ViewHolder {

        TextView supName, suppAddress, supProductName, supQTY, suppUnitType, suppDate;

        public BuyerViewHolder(@NonNull View itemView) {
            super(itemView);

            supName = itemView.findViewById(R.id.suppName);
            suppAddress = itemView.findViewById(R.id.suppAddress);
            supProductName = itemView.findViewById(R.id.suppProductName);
            supQTY = itemView.findViewById(R.id.suppQTY);
            suppUnitType = itemView.findViewById(R.id.suppUnitType);
            suppDate = itemView.findViewById(R.id.suppDate);
        }
    }
}
