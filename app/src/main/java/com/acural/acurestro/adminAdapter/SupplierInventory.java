package com.acural.acurestro.adminAdapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.SupplierResponse;

import java.util.List;

public class SupplierInventory extends RecyclerView.Adapter<SupplierInventory.SupplierViewHolder> {

    private final List<SupplierResponse.Stockout> stockoutList;

    public SupplierInventory(List<SupplierResponse.Stockout> stockoutList) {
        this.stockoutList = stockoutList;
    }

    @NonNull
    @Override
    public SupplierViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_supplier, parent, false);
        return new SupplierViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SupplierViewHolder holder, int position) {
        SupplierResponse.Stockout stockout = stockoutList.get(position);

        // Handle null values safely
        String supplierName = stockout.getName() != null ? stockout.getName().toString() : "N/A";
        String supplierAddress = stockout.getAddress() != null ? stockout.getAddress().toString() : "N/A";
        String productName = stockout.getProduct() != null ? stockout.getProduct().getName() : "N/A";
        String qty = stockout.getQuantity() != null ? stockout.getQuantity().toString() : "0";
        String unitType = stockout.getProduct() != null ? stockout.getProduct().getProductUnitType() : "-";
        String date = stockout.getCreatedAt() != null ? stockout.getCreatedAt().split(" ")[0] : "-";

        // Bind data to views
        holder.name.setText(supplierName);
        holder.address.setText(supplierAddress);
        holder.productName.setText(productName);
        holder.unitType.setText(unitType);
        holder.date.setText(date);
        holder.qty.setText(qty);
    }

    @Override
    public int getItemCount() {
        return stockoutList != null ? stockoutList.size() : 0;
    }

    public static class SupplierViewHolder extends RecyclerView.ViewHolder {

        TextView name, address, productName, qty, unitType, date;

        public SupplierViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.suppName);
            address = itemView.findViewById(R.id.suppAddress);
            productName = itemView.findViewById(R.id.suppProductName);
            qty = itemView.findViewById(R.id.suppQTY);
            unitType = itemView.findViewById(R.id.suppUnitType);
            date = itemView.findViewById(R.id.suppDate);
        }
    }
}
