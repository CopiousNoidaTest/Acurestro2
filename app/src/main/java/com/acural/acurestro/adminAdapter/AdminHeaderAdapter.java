package com.acural.acurestro.adminAdapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.AdminGetHeaderResponse;

import java.util.List;

public class AdminHeaderAdapter extends RecyclerView.Adapter<AdminHeaderAdapter. HeaderViewHolder> {

    List<AdminGetHeaderResponse> body;
    OnHeaderClickListener listener;

    public AdminHeaderAdapter(List<AdminGetHeaderResponse> body, OnHeaderClickListener listener) {
        this.body = body;
        this.listener = listener;
    }

    public interface OnHeaderClickListener {
        void onHeaderClick(AdminGetHeaderResponse item);
    }

    @NonNull
    @Override
    public HeaderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(parent.getContext()).inflate(R.layout.row_header, parent, false);
        return new HeaderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HeaderViewHolder holder, int position) {

        AdminGetHeaderResponse item = body.get(position);

        holder.headerId.setText(String.valueOf(item.getId()));
        holder.headerTitle.setText(item.getTitle());
        holder.headerContent.setText(item.getContent());
        holder.headerVisibility.setText(item.getVisibility());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onHeaderClick(item);
        });

    }

    @Override
    public int getItemCount() {
        return body.size();
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder{

        TextView headerId, headerTitle, headerVisibility, headerContent;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);

            headerId= itemView.findViewById(R.id.tvHeaderId);
            headerTitle= itemView.findViewById(R.id.tvHeaderTitle);
            headerVisibility= itemView.findViewById(R.id.tvHeaderVisibility);
            headerContent= itemView.findViewById(R.id.tvHeaderContent);

        }
    }
}
