package com.acural.acurestro.adminAdapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.TableResponse;

import java.util.List;

public class CreateTableAdapter extends RecyclerView.Adapter<CreateTableAdapter.TableViewHolder> {

    private final List<TableResponse.Datum> tableList;
    private final OnTableClickListener listener;

    public interface OnTableClickListener {
        void onTableClick(TableResponse.Datum table);
    }

    public CreateTableAdapter(List<TableResponse.Datum> tableList, OnTableClickListener listener) {
        this.tableList = tableList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TableViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_table, parent, false);
        return new TableViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TableViewHolder holder, int position) {
        TableResponse.Datum table = tableList.get(position);
        holder.tableName.setText(table.getName());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTableClick(table);
        });
    }

    @Override
    public int getItemCount() {
        return tableList.size();
    }

    public void removeItem(TableResponse.Datum table) {
        int index = tableList.indexOf(table);
        if (index != -1) {
            tableList.remove(index);
            notifyItemRemoved(index);
        }
    }

    public void updateItem(TableResponse.Datum updatedTable) {
        for (int i = 0; i < tableList.size(); i++) {
            if (tableList.get(i).getId().equals(updatedTable.getId())) {
                tableList.set(i, updatedTable);
                notifyItemChanged(i);
                break;
            }
        }
    }

    public static class TableViewHolder extends RecyclerView.ViewHolder {
        TextView tableName;

        public TableViewHolder(@NonNull View itemView) {
            super(itemView);
            tableName = itemView.findViewById(R.id.tvTableNameAdmin);
        }
    }
}
