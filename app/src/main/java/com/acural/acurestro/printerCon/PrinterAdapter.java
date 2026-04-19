package com.acural.acurestro.printerCon;

import android.bluetooth.BluetoothDevice;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PrinterAdapter extends RecyclerView.Adapter<PrinterAdapter.PrinterViewHolder> {

    public interface OnPrinterClickListener {
        void onClick(BluetoothDevice device);
    }

    private final List<BluetoothDevice> printers;
    private final OnPrinterClickListener listener;

    public PrinterAdapter(List<BluetoothDevice> printers,
                          OnPrinterClickListener listener) {
        this.printers = printers;
        this.listener = listener;
    }

    static class PrinterViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;

        PrinterViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(android.R.id.text1);
        }
    }

    @NonNull
    @Override
    public PrinterViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);
        return new PrinterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PrinterViewHolder holder,
            int position
    ) {
        BluetoothDevice device = printers.get(position);

        String name = device.getName() != null
                ? device.getName()
                : device.getAddress();

        holder.tvName.setText(name);

        holder.itemView.setOnClickListener(v -> listener.onClick(device));
    }

    @Override
    public int getItemCount() {
        return printers.size();
    }
}
