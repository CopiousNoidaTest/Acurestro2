package com.acural.acurestro.adminAdapter;

import android.content.Context;
import android.content.SharedPreferences;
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
import com.acural.acurestro.adminModel.DeleteSubCategoryResponse;
import com.acural.acurestro.adminModel.SubCategoriesUpdateResponse;
import com.acural.acurestro.adminUI.SubCategoryListActivity;
import com.acural.acurestro.model.SubCategoriesResponse;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SubCategoryListAdapter extends RecyclerView.Adapter<SubCategoryListAdapter.SubCategoryList> {

    private List<SubCategoriesResponse.Datum> subcategoryList;
    private final Context subcontext;
    private final ApiInterface apiService;

    public SubCategoryListAdapter(Context context, List<SubCategoriesResponse.Datum> subcategoryList) {
        this.subcontext = context;
        this.subcategoryList = subcategoryList;
        this.apiService = RetrofitClient.getClient().create(ApiInterface.class);
    }

    @NonNull
    @Override
    public SubCategoryList onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.admin_subcategory_list, parent, false);
        return new SubCategoryList(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubCategoryList holder, int position) {
        SubCategoriesResponse.Datum subCategory = subcategoryList.get(position);
        holder.subCategoryName.setText(subCategory.getName());
        holder.itemView.setOnClickListener(v -> showModifySubCategoryDialog(position));
    }

    private void showModifySubCategoryDialog(int position) {
        if (position < 0 || position >= subcategoryList.size()) {
            Log.e("SubCategoryAdapter", "Invalid position: " + position);
            Toast.makeText(subcontext, "Subcategory not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(subcontext);
        View dialogView = LayoutInflater.from(subcontext).inflate(R.layout.activity_modify_sub_categories, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.show();

        ImageView close = dialogView.findViewById(R.id.btnModSubClose);
        TextInputEditText subcategoryNameEditTextMod = dialogView.findViewById(R.id.edtCategoryNameModSub);
        Button btnUpdateCategoryMod = dialogView.findViewById(R.id.btnCategoryUpdateModSub);
        Button btnDeleteCategoryMod = dialogView.findViewById(R.id.btnCategoryDeleteModSub);

        SubCategoriesResponse.Datum subCategory = subcategoryList.get(position);
        subcategoryNameEditTextMod.setText(subCategory.getName());

        close.setOnClickListener(v -> dialog.dismiss());

        btnUpdateCategoryMod.setOnClickListener(v -> {
            String newName = subcategoryNameEditTextMod.getText().toString().trim();
            if (newName.isEmpty()) {
                Toast.makeText(subcontext, "Please enter subcategory name", Toast.LENGTH_SHORT).show();
                return;
            }
            showSubCategoryConfirmationDialog("Update", position, newName, dialog);
        });

        btnDeleteCategoryMod.setOnClickListener(v -> showSubCategoryConfirmationDialog("Delete", position, null, dialog));
    }

    private void showSubCategoryConfirmationDialog(String action, int position, String newName, AlertDialog parentDialog) {
        AlertDialog.Builder builder = new AlertDialog.Builder(subcontext);
        builder.setTitle("Confirmation");
        builder.setMessage("Are you sure you want to " + action.toLowerCase() + " this subcategory?");

        builder.setPositiveButton("Yes", (dialog, which) -> {
            String categoryName = ((SubCategoryListActivity) subcontext).getIntent().getStringExtra("category_name");
            SubCategoriesResponse.Datum selectedSubCategory = subcategoryList.get(position);

            if (action.equals("Update") && newName != null && !newName.isEmpty()) {
                int subCategoryId = selectedSubCategory.getId();
                int categoryId = selectedSubCategory.getCategoryId();
                Object userIdObj = selectedSubCategory.getUserId();
                String userId = (userIdObj != null) ? userIdObj.toString() : "0";

                Log.d("SubCategoryUpdate", "Request => ID: " + subCategoryId + ", Name: " + newName);

                Call<SubCategoriesUpdateResponse> call = apiService.adminSubCategoriesUpdate(subCategoryId, newName, userId, categoryId);
                call.enqueue(new Callback<SubCategoriesUpdateResponse>() {
                    @Override
                    public void onResponse(Call<SubCategoriesUpdateResponse> call, Response<SubCategoriesUpdateResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getStatus() == 200) {
                            selectedSubCategory.setName(newName);
                            notifyItemChanged(position);
                            saveSubCategories(categoryName);
                            Toast.makeText(subcontext, "Updated successfully ✅", Toast.LENGTH_SHORT).show();
                            parentDialog.dismiss();
                        } else {
                            Toast.makeText(subcontext, "Failed to update ❌", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<SubCategoriesUpdateResponse> call, Throwable t) {
                        Toast.makeText(subcontext, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            } else if (action.equals("Delete")) {
                int subcategoryId = selectedSubCategory.getId();
                Call<DeleteSubCategoryResponse> call = apiService.adminDeleteSubCategory(subcategoryId);
                call.enqueue(new Callback<DeleteSubCategoryResponse>() {
                    @Override
                    public void onResponse(Call<DeleteSubCategoryResponse> call, Response<DeleteSubCategoryResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            subcategoryList.remove(position);
                            notifyItemRemoved(position);
                            saveSubCategories(categoryName);
                            Toast.makeText(subcontext, "Deleted successfully ✅", Toast.LENGTH_SHORT).show();
                            parentDialog.dismiss();
                        } else {
                            Toast.makeText(subcontext, "Failed to delete ❌", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<DeleteSubCategoryResponse> call, Throwable t) {
                        Toast.makeText(subcontext, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void saveSubCategories(String categoryName) {
        SharedPreferences prefs = subcontext.getSharedPreferences("SubCategoryPrefs_child", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(subcategoryList);
        editor.putString(categoryName, json);
        editor.apply();
    }

    @Override
    public int getItemCount() {
        return subcategoryList.size();
    }

    public static class SubCategoryList extends RecyclerView.ViewHolder {
        TextView subCategoryName;
        public SubCategoryList(@NonNull View itemView) {
            super(itemView);
            subCategoryName = itemView.findViewById(R.id.tv_subcategory_nameList);
        }
    }

    public void updateList(List<SubCategoriesResponse.Datum> newList) {
        this.subcategoryList = new ArrayList<>(newList);
        notifyDataSetChanged();
    }
}
