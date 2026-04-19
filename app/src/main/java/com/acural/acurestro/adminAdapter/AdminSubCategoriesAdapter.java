package com.acural.acurestro.adminAdapter;

import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.CreateCategoryResponse;
import com.acural.acurestro.adminUI.SubCategoryListActivity;

import java.util.List;

public class AdminSubCategoriesAdapter extends RecyclerView.Adapter<AdminSubCategoriesAdapter.ViewHolder> {

    private final List<CreateCategoryResponse> subCategoryList;

    public AdminSubCategoriesAdapter(List<CreateCategoryResponse> subCategoryList) {
        this.subCategoryList = subCategoryList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.admin_subcategory_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        CreateCategoryResponse category = subCategoryList.get(position);

        String categoryName = category.getData().getName();
        int categoryId = category.getData().getId(); // ✅ Correct way to get category ID

        holder.subCategoryName.setText(categoryName);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), SubCategoryListActivity.class);
            intent.putExtra("category_name", categoryName);
            intent.putExtra("category_Id", categoryId); // ✅ Now passing the correct category ID
            v.getContext().startActivity(intent);


            Log.d("CATEGORY_CLICKED", "Category Name: " + categoryName + ", ID: " + categoryId);
        });
    }



    @Override
    public int getItemCount() {
        return subCategoryList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView subCategoryName;

        public ViewHolder(View itemView) {
            super(itemView);
            subCategoryName = itemView.findViewById(R.id.tv_subCategory_name);
        }
    }
}
