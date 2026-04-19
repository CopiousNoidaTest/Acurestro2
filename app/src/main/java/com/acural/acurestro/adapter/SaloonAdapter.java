package com.acural.acurestro.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;

import java.util.ArrayList;
import java.util.Map;

public class SaloonAdapter extends RecyclerView.Adapter<SaloonAdapter.SaloonViewHolder> {

    private final Context context;
    private final ArrayList<String> productList;  // List of product names

    public SaloonAdapter(Context context, Map<Integer, String[]> selectedProducts) {
        this.context = context;
        this.productList = new ArrayList<>();
        for (String[] item : selectedProducts.values()) {
            if (item.length > 0) {
                productList.add(item[0]); // Item name
            }
        }
    }

    @NonNull
    @Override
    public SaloonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_saloon, parent, false);
        return new SaloonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SaloonViewHolder holder, int position) {
        String service = productList.get(position);
        holder.saloonService.setText(service);

        // TODO: setup spinner if needed (like assigning user to that service)
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class SaloonViewHolder extends RecyclerView.ViewHolder {

        TextView saloonService;
        Spinner saloonUser;

        public SaloonViewHolder(@NonNull View itemView) {
            super(itemView);
            saloonService = itemView.findViewById(R.id.tvHairItem);
            saloonUser = itemView.findViewById(R.id.spnUser);
        }
    }
}
