package com.acural.acurestro.adapter;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.CategoriesResponse;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {
    private CategoriesResponse list;
    private OnCategoryClickListener listener;
    private int selectedPosition = -1; // To track selected item

    public interface OnCategoryClickListener {
        void onCategoryClick(int categoryId);
    }

    public CategoryAdapter(CategoriesResponse list, OnCategoryClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    // Add this to your CategoryAdapter class
    public void resetSelection() {
        selectedPosition = -1;
        notifyDataSetChanged();
    }


    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.categoryName.setText(list.getData().get(position).getName());

        // Dynamic background with rounded corners
        GradientDrawable bgDrawable = new GradientDrawable();
        bgDrawable.setCornerRadius(25f); // Rounded corners

        if (selectedPosition == position) {
            // Selected item = no border, solid teal background
            bgDrawable.setColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.test2));
            bgDrawable.setStroke(0, Color.TRANSPARENT);
            holder.categoryName.setTextColor(Color.WHITE);
            holder.categoryName.setTextSize(16f);
            holder.categoryName.setTypeface(null, Typeface.BOLD);
        } else {
            // Unselected = white bg + black border
            bgDrawable.setColor(Color.WHITE);
            bgDrawable.setStroke(2, Color.BLACK);
            holder.categoryName.setTextColor(Color.BLACK);
            holder.categoryName.setTextSize(14f);
            holder.categoryName.setTypeface(null, Typeface.NORMAL);
        }


        holder.itemView.setBackground(bgDrawable);

        // Handle item click
        holder.itemView.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition == RecyclerView.NO_POSITION) return;

            selectedPosition = currentPosition;
            notifyDataSetChanged(); // Refresh UI

            if (listener != null) {
                listener.onCategoryClick(list.getData().get(currentPosition).getId()); // Send category ID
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

    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView categoryName;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryName = itemView.findViewById(R.id.tvCategory);
        }
    }
}
