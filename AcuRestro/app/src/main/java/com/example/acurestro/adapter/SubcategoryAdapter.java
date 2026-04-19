package com.example.acurestro.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.acurestro.R;
import com.example.acurestro.model.SubCategoriesResponse;

public class SubcategoryAdapter extends RecyclerView.Adapter<SubcategoryAdapter.SubcategoryViewHolder> {
    private SubCategoriesResponse list;
    private OnSubCategoryClickListener onCategoryClickListener;
    private int selectedPosition = -1; // To track selected item

    public interface OnSubCategoryClickListener {
        void onSubCategoryClick(int subcategoryId);
    }

    public SubcategoryAdapter(SubCategoriesResponse list, OnSubCategoryClickListener listener) {
        this.list = list;
        this.onCategoryClickListener = listener;
    }

    @NonNull
    @Override
    public SubcategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subcategory, parent, false);
        return new SubcategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubcategoryViewHolder holder, int position) {
        holder.subcategoryName.setText(list.getData().get(position).getName());

        // Dynamic background with rounded corners
        GradientDrawable bgDrawable = new GradientDrawable();
        bgDrawable.setCornerRadius(25f); // Rounded corners

        if (selectedPosition == position) {
            // Selected item styling
            bgDrawable.setColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.teal_700)); // Dark teal
            holder.subcategoryName.setTextColor(Color.WHITE);
            holder.subcategoryName.setTextSize(16f);
            holder.subcategoryName.setTypeface(null, android.graphics.Typeface.BOLD);
        } else {
            // Unselected item styling with gradient
            bgDrawable.setColors(new int[]{Color.parseColor("#F5F5F5"), Color.parseColor("#E0E0E0")}); // Light gray gradient
            holder.subcategoryName.setTextColor(Color.BLACK);
            holder.subcategoryName.setTextSize(14f);
            holder.subcategoryName.setTypeface(null, android.graphics.Typeface.NORMAL);
        }

        holder.itemView.setBackground(bgDrawable);

        // Handle item click
        holder.itemView.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition == RecyclerView.NO_POSITION) return;

            selectedPosition = currentPosition;
            notifyDataSetChanged(); // Refresh UI

            if (onCategoryClickListener != null) {
                onCategoryClickListener.onSubCategoryClick(list.getData().get(currentPosition).getId()); // Send category ID
            }
        });

        // Smooth fade animation
        holder.itemView.setAlpha(0f);
        holder.itemView.animate().alpha(1f).setDuration(300).start();
    }

    @Override
    public int getItemCount() {
        return list.getData().size();
    }

    public static class SubcategoryViewHolder extends RecyclerView.ViewHolder {
        TextView subcategoryName;

        public SubcategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            subcategoryName = itemView.findViewById(R.id.tvSubcategory);
        }
    }
}
