package com.acural.acurestro.adminAdapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.CategoryReportModel;

import java.util.List;

public class CategoryReportAdapter extends RecyclerView.Adapter<CategoryReportAdapter.CategoryViewHolder> {

    private List<CategoryReportModel> categoryList;
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(String categoryName);
    }

    public CategoryReportAdapter(List<CategoryReportModel> categoryList, OnCategoryClickListener listener) {
        this.categoryList = categoryList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_catagories_wisess, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryReportModel model = categoryList.get(position);
        holder.categoryName.setText(model.getCategoryName());
        holder.categoryPrice.setText("₹" + String.format("%.2f", model.getTotalPrice()));
        holder.categoryQTY.setText(String.valueOf(model.getQuantity()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCategoryClick(model.getCategoryName());
        });
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView categoryName, categoryPrice, categoryQTY;
        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryName = itemView.findViewById(R.id.tvCategoryName);
            categoryPrice = itemView.findViewById(R.id.tvCategoryPrice);
            categoryQTY = itemView.findViewById(R.id.tvCategoryQty);
        }
    }
}
