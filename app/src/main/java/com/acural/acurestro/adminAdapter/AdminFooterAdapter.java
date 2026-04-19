package com.acural.acurestro.adminAdapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.AdminGetFooterResponse;

import java.util.List;

public class AdminFooterAdapter extends RecyclerView.Adapter <AdminFooterAdapter.FooterViewHolder> {

    List<AdminGetFooterResponse> body;
    OnFooterClickListener listener;


    public AdminFooterAdapter (List<AdminGetFooterResponse> body, OnFooterClickListener listener){
        this.body= body;
        this.listener = listener;
    }

    public interface OnFooterClickListener {
        void onFooterClick(AdminGetFooterResponse item);
    }

    @NonNull
    @Override
    public FooterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(parent.getContext()).inflate(R.layout.row_footer, parent, false);
        return new FooterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FooterViewHolder holder, int position) {

        AdminGetFooterResponse item= body.get(position);

        holder.footerId.setText(String.valueOf(item.getId()));
        holder.footerTitle.setText(item.getTitle());
        holder.footerVisibility.setText(item.getVisibility());
        holder.footerContent.setText(item.getContent());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onFooterClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return body.size();
    }

    public static class FooterViewHolder extends RecyclerView.ViewHolder{

        TextView footerId, footerTitle, footerVisibility, footerContent;

        public FooterViewHolder(@NonNull View itemView) {
            super(itemView);

            footerId = itemView.findViewById(R.id.tvFooterId);
            footerTitle = itemView.findViewById(R.id.tvFooterTitle);
            footerVisibility = itemView.findViewById(R.id.tvFooterVisibility);
            footerContent = itemView.findViewById(R.id.tvFooterContent);
        }
    }
}
