package com.acural.acurestro.adminAdapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.CreateSubCategoryResponse;
import com.acural.acurestro.adminUI.AdminChildActivity;
import com.acural.acurestro.model.ProductResponse;

import java.util.ArrayList;
import java.util.List;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ProductViewHolder> {

    private List<CreateSubCategoryResponse> subCategoryList;
    private Context context;

    public AdminProductAdapter(Context context, List<CreateSubCategoryResponse> subCategoryList) {
        this.context = context;
        this.subCategoryList = subCategoryList != null ? new ArrayList<>(subCategoryList) : new ArrayList<>();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_products, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        CreateSubCategoryResponse subCategory = subCategoryList.get(position);
        if (subCategory != null && subCategory.getData() != null) {
            holder.productsName.setText(subCategory.getData().getName());

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, AdminChildActivity.class);
                intent.putExtra("subCategoryName", subCategory.getData().getName());
                intent.putExtra("subCategoryID", subCategory.getData().getId());
                context.startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return subCategoryList.size();
    }

    public void updateList(List<CreateSubCategoryResponse> newList) {
        subCategoryList.clear();
        if (newList != null) subCategoryList.addAll(newList);
        notifyDataSetChanged();
    }

    /** ✅ NEW: Update product list for a subcategory **/
    public void updateProductList(int subCategoryId, List<ProductResponse.Datum> products) {
        for (CreateSubCategoryResponse sub : subCategoryList) {
            if (sub.getData().getId() == subCategoryId) {
                sub.setProducts(products); // ✅ Setter must be in model
                break;
            }
        }
        notifyDataSetChanged();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView productsName;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productsName = itemView.findViewById(R.id.tv_products_name);
        }
    }
}
