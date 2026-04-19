package com.acural.acurestro.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.Order;

import java.util.ArrayList;
import java.util.List;

public class  CancelItemAdapter extends RecyclerView.Adapter<CancelItemAdapter.ViewHolder> {
    private Context context;
    private List<Order> items;
    private List<Order> selectedItems = new ArrayList<>();

    public CancelItemAdapter(Context context, List<Order> items) {
        this.context = context;
        this.items = items;
    }

    public List<Order> getSelectedItems() {
        List<Order> selected = new ArrayList<>();
        for (Order item : items) {
            if (item.isMarkedCancelled()) {
                selected.add(item);
            }
        }
        return selected;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cancel_checkbox, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Order item = items.get(position);
        holder.name.setText(item.getProduct());

        holder.checkbox.setOnCheckedChangeListener(null); // important to avoid recycling issues
        holder.checkbox.setChecked(item.isMarkedCancelled()); // ✅ reflect DB value

        holder.checkbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (item.isMarkedCancelled()) {
                // Already cancelled: force checkbox to stay checked & show toast
                holder.checkbox.setChecked(true);
                Toast.makeText(context, "Item already cancelled", Toast.LENGTH_SHORT).show();
            } else {
                if (isChecked) {
                    item.setMarkedCancelled(true);
                    selectedItems.add(item);
                } else {
                    item.setMarkedCancelled(false);
                    selectedItems.remove(item);
                }
            }
        });

    }


    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        CheckBox checkbox;

        ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.txtItemName);
            checkbox = itemView.findViewById(R.id.checkboxItem);
        }
    }

}
