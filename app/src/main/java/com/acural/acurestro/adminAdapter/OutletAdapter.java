package com.acural.acurestro.adminAdapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.OutletResponse;

import java.util.List;

public class OutletAdapter extends RecyclerView.Adapter<OutletAdapter.OutletViewHolder> {

    private List<OutletResponse.Datum> outletList;
    private OnOutletClickListener listener;

    public interface OnOutletClickListener {
        void onOutletClick(OutletResponse.Datum outlet);
    }

    public OutletAdapter(List<OutletResponse.Datum> outletList, OnOutletClickListener listener) {
        this.outletList = outletList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OutletViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_outlet_name, parent, false);
        return new OutletViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OutletViewHolder holder, int position) {
        OutletResponse.Datum outlet = outletList.get(position);
        holder.outletName.setText(outlet.getName());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOutletClick(outlet);
        });
    }

    @Override
    public int getItemCount() {
        return outletList.size();
    }

    static class OutletViewHolder extends RecyclerView.ViewHolder {
        TextView outletName;
        public OutletViewHolder(@NonNull View itemView) {
            super(itemView);
            outletName = itemView.findViewById(R.id.tv_outlet_name);
        }
    }
}

