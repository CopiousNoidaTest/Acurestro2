package com.acural.acurestro.adminAdapter;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.CategoryUpdateResponse;
import com.acural.acurestro.adminModel.CreateCategoryResponse;
import com.acural.acurestro.adminModel.DeleteCategoryResponse;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminCategoryAdapter extends RecyclerView.Adapter<AdminCategoryAdapter.AdminViewHolder> {

    private Context context;
    private List<CreateCategoryResponse> categoryList;
    private ApiInterface apiService;

    public AdminCategoryAdapter(Context context, List<CreateCategoryResponse> categoryList) {
        this.context = context;
        this.categoryList = categoryList;
        this.apiService = RetrofitClient.getClient().create(ApiInterface.class);
    }

    @NonNull
    @Override
    public AdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.admin_category_item, parent, false);
        return new AdminViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull AdminViewHolder holder, int position) {
        CreateCategoryResponse category = categoryList.get(position);
        holder.categoryName.setText(category.getName());

        holder.itemView.setOnClickListener(v -> showModifyCategoryDialog(position));
    }


    private void showModifyCategoryDialog(int position) {
        if (position < 0 || position >= categoryList.size()) {
            Toast.makeText(context, "Invalid category selected ❌", Toast.LENGTH_SHORT).show();
            Log.e("ModifyDialog", "Invalid position: " + position + ", Size: " + categoryList.size());
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.activity_modify_category, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.show();

        ImageView close = dialog.findViewById(R.id.btnModClose);
        TextInputEditText categoryNameEditTextMod = dialog.findViewById(R.id.edtCategoryNameMod);
        Button btnUpdateCategoryMod = dialog.findViewById(R.id.btnModCategoryUpdate);
        Button btnDeleteCategoryMod = dialog.findViewById(R.id.btnModCategoryDelete);

        categoryNameEditTextMod.setText(categoryList.get(position).getName());

        close.setOnClickListener(v -> dialog.dismiss());

        btnUpdateCategoryMod.setOnClickListener(v -> {
            String newName = categoryNameEditTextMod.getText().toString().trim();
            showConfirmationDialog("Update", position, newName, dialog);
        });

        btnDeleteCategoryMod.setOnClickListener(v -> {
            showConfirmationDialog("Delete", position, null, dialog);
        });
    }


    private void showConfirmationDialog(String action, int position, String newName, AlertDialog parentDialog) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Confirmation");
        builder.setMessage("Are you sure you want to " + action.toLowerCase() + " this category?");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            if (action.equals("Update") && newName != null && !newName.isEmpty()) {
                updateCategoryOnServer(position, newName, parentDialog);
            } else if (action.equals("Delete")) {
                deleteCategoryFromServer(position, parentDialog);
            }
        });

        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void updateCategoryOnServer(int position, String newName, AlertDialog parentDialog) {
        CreateCategoryResponse categoryToUpdate = categoryList.get(position);
        int categoryId = categoryToUpdate.getId();

        // Call API to update
        Call<CategoryUpdateResponse> call = apiService.adminCategoriesUpdate(categoryId, newName);
        call.enqueue(new Callback<CategoryUpdateResponse>() {
            @Override
            public void onResponse(Call<CategoryUpdateResponse> call, Response<CategoryUpdateResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CategoryUpdateResponse updateResponse = response.body();

                    Log.d("UPDATE_RESPONSE", "Status: " + updateResponse.getStatus());
                    Log.d("UPDATE_RESPONSE", new Gson().toJson(response.body()));

                    // Check if status is 1 or use a fallback
                    if (response.isSuccessful() && response.body() != null) {
                        CategoryUpdateResponse updateResponsee = response.body();

                        Log.d("UPDATE_RESPONSE", "Status: " + updateResponsee.getStatus());
                        Log.d("UPDATE_RESPONSE", new Gson().toJson(response.body()));

                        // ✅ Check against 200, not 1
                        if (updateResponsee.getStatus() == 200) {
                            categoryList.get(position).getData().setName(newName);
                            notifyItemChanged(position);
                            saveCategories();
                            Toast.makeText(context, "Category updated successfully ✅", Toast.LENGTH_SHORT).show();
                            parentDialog.dismiss();
                        } else {
                            Toast.makeText(context, "Server response: Failed to update ❌", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(context, "API failed ❌", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    Toast.makeText(context, "API failed ❌", Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onFailure(Call<CategoryUpdateResponse> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void deleteCategoryFromServer(int position, AlertDialog parentDialog) {
        if (position < 0 || position >= categoryList.size()) {
            Toast.makeText(context, "Invalid position ❌", Toast.LENGTH_SHORT).show();
            return;
        }

        CreateCategoryResponse categoryToDelete = categoryList.get(position);
        int categoryId = categoryToDelete.getId();

        Call<DeleteCategoryResponse> call = apiService.adminDeleteCategory(categoryId);
        call.enqueue(new Callback<DeleteCategoryResponse>() {
            @Override
            public void onResponse(Call<DeleteCategoryResponse> call, Response<DeleteCategoryResponse> response) {
                if (response.isSuccessful()) {
                    // Remove item from list
                    categoryList.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, categoryList.size()); // Keeps index clean

                    // Save changes locally
                    saveCategories();

                    Toast.makeText(context, "Category deleted successfully ✅", Toast.LENGTH_SHORT).show();

                    // Dismiss the dialog
                    parentDialog.dismiss();

                    // Optional: ensure no invalid click happens on recycled views
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        notifyDataSetChanged(); // Full refresh (especially useful if fast click happens)
                    }, 300);
                } else {
                    Toast.makeText(context, "Failed to delete category ❌", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<DeleteCategoryResponse> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void saveCategories() {
        SharedPreferences prefs = context.getSharedPreferences("CategoryPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(categoryList);
        editor.putString("category_list", json);
        editor.apply();
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    public static class AdminViewHolder extends RecyclerView.ViewHolder {
        TextView categoryName;

        public AdminViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryName = itemView.findViewById(R.id.tv_category_name);
        }
    }
}
