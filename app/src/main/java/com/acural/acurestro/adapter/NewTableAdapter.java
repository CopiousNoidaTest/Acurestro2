package com.acural.acurestro.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.TableResponseNew;

import java.util.List;

public class NewTableAdapter extends RecyclerView.Adapter<NewTableAdapter.TableNewViewHolder> {

    private final List<TableResponseNew.Table> tableList;
    private final OnTableClickListener listener;

    public interface OnTableClickListener {
        void onTableClick(TableResponseNew.Table table);
    }

    public NewTableAdapter(List<TableResponseNew.Table> tableList, OnTableClickListener listener) {
        this.tableList = tableList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TableNewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_new_table, parent, false);
        return new TableNewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TableNewViewHolder holder, int position) {

        TableResponseNew.Table table = tableList.get(position);

        holder.btn_tableName.setText(table.getTableName());

        // ================ STATUS LOGIC ===============
        String status = table.getStatus() != null ? table.getStatus().toLowerCase() : "free";

        switch (status) {
            case "ongoing":
                holder.btn_tableName.setBackgroundResource(R.drawable.bg_table_selected);
                holder.btn_tableName.setTextColor(holder.itemView.getContext().getColor(android.R.color.white));
                break;

            case "reserved":
                holder.btn_tableName.setBackgroundResource(R.drawable.bg_table_reserved);
                holder.btn_tableName.setTextColor(holder.itemView.getContext().getColor(R.color.black));
                break;

            case "merged":
                holder.btn_tableName.setBackgroundResource(R.drawable.bg_table_merge);
                holder.btn_tableName.setTextColor(holder.itemView.getContext().getColor(android.R.color.white));
                holder.btn_tableName.setClickable(false);
                holder.btn_tableName.setEnabled(false);
                break;
            case "joined":
                holder.btn_tableName.setBackgroundResource(R.drawable.bg_table_merge);
                holder.btn_tableName.setTextColor(holder.itemView.getContext().getColor(R.color.white));
                holder.btn_tableName.setClickable(true);
                holder.btn_tableName.setEnabled(true);
                break;

            default:

                holder.btn_tableName.setBackgroundResource(R.drawable.bg_table_normal);
                holder.btn_tableName.setTextColor(holder.itemView.getContext().getColor(R.color.black));
                holder.btn_tableName.setClickable(true);
                holder.btn_tableName.setEnabled(true);
                break;
        }


        // =============== CHAIRS LOGIC (NO CHANGE) ===============
        int member = table.getChairs();

        int each = member / 4;
        int extra = member % 4;

        addSeats(holder.topSeats, each + (extra > 0 ? 1 : 0));
        addSeats(holder.rightSeats, each + (extra > 1 ? 1 : 0));
        addSeats(holder.bottomSeats, each + (extra > 2 ? 1 : 0));
        addSeats(holder.leftSeats, each);

        // ================= CLICK =================
        holder.btn_tableName.setOnClickListener(v -> {

            if (listener != null) listener.onTableClick(table);

        });
    }

    @Override
    public int getItemCount() {
        return tableList != null ? tableList.size() : 0;
    }

    public static class TableNewViewHolder extends RecyclerView.ViewHolder {

        TextView btn_tableName;
        LinearLayout topSeats, bottomSeats, leftSeats, rightSeats;

        public TableNewViewHolder(@NonNull View itemView) {
            super(itemView);
            btn_tableName = itemView.findViewById(R.id.btn_tableName);
            topSeats = itemView.findViewById(R.id.layoutTopSeats);
            bottomSeats = itemView.findViewById(R.id.layoutBottomSeats);
            leftSeats = itemView.findViewById(R.id.layoutLeftSeats);
            rightSeats = itemView.findViewById(R.id.layoutRightSeats);
        }
    }

    private void addSeats(LinearLayout parent, int count) {
        parent.removeAllViews();
        for (int i = 0; i < count; i++) {
            View seat = new View(parent.getContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(14, 24);
            params.setMargins(4, 4, 4, 4);
            seat.setLayoutParams(params);
            seat.setBackgroundResource(R.drawable.seat_bg);
            parent.addView(seat);
        }
    }
}
