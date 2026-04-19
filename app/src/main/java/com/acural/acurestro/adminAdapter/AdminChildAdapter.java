package com.acural.acurestro.adminAdapter;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.AdminProductResponse;
import com.acural.acurestro.adminModel.DeleteProductResponse;
import com.acural.acurestro.adminModel.ProductUpdateResponse;
import com.acural.acurestro.adminUI.AdminChildActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminChildAdapter extends RecyclerView.Adapter<AdminChildAdapter.ChildViewHolder> {
    private List<AdminProductResponse.Data> itemList;
    private Context context;
    private String subCategory;
    private ApiInterface apiInterface; // Declare ApiInterface
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    public AdminChildAdapter(Context context, List<AdminProductResponse.Data> itemList, String subCategory,
                             ActivityResultLauncher<Intent> imagePickerLauncher) {

        this.context = context;
        this.itemList = itemList;
        this.subCategory = subCategory;
        this.imagePickerLauncher = imagePickerLauncher; // ✅ assign launcher

        apiInterface = RetrofitClient.getClient().create(ApiInterface.class);
    }


    @NonNull
    @Override
    public ChildViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.items_admin_items, parent, false);
        return new ChildViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChildViewHolder holder, int position) {
        AdminProductResponse.Data item = itemList.get(position);
        holder.itemName.setText(item.getName());
        holder.itemPrice.setText("₹" + item.getMrp());

        holder.itemView.setOnClickListener(v -> showModifyProductDialog(position));
    }

    private void showModifyProductDialog(int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.activity_modify_item_child, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.show();

        ImageView close = dialogView.findViewById(R.id.btnModItemClose);
        TextInputEditText nameEditText = dialogView.findViewById(R.id.edtCategoryNameModItem);
        TextInputEditText priceEditText = dialogView.findViewById(R.id.edtCategoryNameModItemPrice);

        TextInputEditText gst = dialogView.findViewById(R.id.edtProductGstType);
        TextInputEditText gstType = dialogView.findViewById(R.id.edTProductGstType);
        TextInputEditText sellingPrice = dialogView.findViewById(R.id.edtProductSelling);
        TextInputEditText basePrice = dialogView.findViewById(R.id.edtProductBasePrice);
        TextInputEditText unitType = dialogView.findViewById(R.id.edtProductUnitType);

        // Make it non-editable and clickable only
        unitType.setInputType(InputType.TYPE_NULL);
        unitType.setFocusable(false);
        unitType.setClickable(true);


        unitType.setOnClickListener(v -> {
            // Spinner options
            String[] unitOptions = {"Piece", "Weight", "Special"};

            AlertDialog.Builder builder1 = new AlertDialog.Builder(context);
            builder1.setTitle("Select Unit Type");
            builder1.setItems(unitOptions, (dialogInterface, which) -> {
                // Set selected value to edit text
                unitType.setText(unitOptions[which]);
            });
            builder1.show();
        });

        TextInputEditText productImage = dialogView.findViewById(R.id.edtProductImage);
        ImageView imgPreview = dialogView.findViewById(R.id.imgPreview);

        imgPreview.setOnClickListener(v -> {
            ((AdminChildActivity) context).currentPreviewImageView = imgPreview;
            ((AdminChildActivity) context).currentImageEditField = productImage;

            Intent pick = new Intent(Intent.ACTION_PICK);
            pick.setType("image/*");
            imagePickerLauncher.launch(pick);
        });

        Button btnUpdate = dialogView.findViewById(R.id.btnCategoryUpdateModItem);
        Button btnDelete = dialogView.findViewById(R.id.btnCategoryDeleteModItem);

        AdminProductResponse.Data selectedItem = itemList.get(position);
        nameEditText.setText(selectedItem.getName());
        priceEditText.setText(selectedItem.getMrp());
        gst.setText(selectedItem.getGst());
        gstType.setText(selectedItem.getGstType());
        sellingPrice.setText(selectedItem.getSellingPrice());
        basePrice.setText(selectedItem.getBasePrice());
        unitType.setText(selectedItem.getProductUnitType());


        String imageUrl = selectedItem.getImage();
        productImage.setText(imageUrl);

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.acurestroimg) // optional
                    .error(R.drawable.acurestroimg) // optional
                    .into(imgPreview);
        }


        close.setOnClickListener(v -> dialog.dismiss());

        btnUpdate.setOnClickListener(v -> {
            AlertDialog.Builder confirmDialog = new AlertDialog.Builder(context);
            confirmDialog.setTitle("Confirm Update");
            confirmDialog.setMessage("Are you sure you want to update this item?");
            confirmDialog.setPositiveButton("Yes", (dialogInterface, i) -> {

                String updatedName = nameEditText.getText().toString().trim();
                String updatedPrice = priceEditText.getText().toString().trim();
                String updatedGst = gst.getText().toString().trim();
                String updatedGstType = gstType.getText().toString().trim();
                String updatedSellingPrice = sellingPrice.getText().toString().trim();
                String updatedBasePrice = basePrice.getText().toString().trim();
                String updatedUnitType = unitType.getText().toString().trim();
                String updatedImage = productImage.getText().toString().trim();

                if (updatedName.isEmpty() || updatedPrice.isEmpty()) {
                    Toast.makeText(context, "Name and Price cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                int productId = selectedItem.getId();

                // Fetch category_id, subcategory_id, coupon_code agar available hai
                String categoryId = selectedItem.getCategoryId() != null ? selectedItem.getCategoryId() : "";
                String subcategoryId = selectedItem.getSubcategoryId() != null ? selectedItem.getSubcategoryId() : "";
                String couponCode = null;

                Log.d("UPDATE_DEBUG", "--------- PRODUCT UPDATE DATA ---------");
                Log.d("UPDATE_DEBUG", "Product ID: " + productId);
                Log.d("UPDATE_DEBUG", "Name: " + updatedName);
                Log.d("UPDATE_DEBUG", "Price: " + updatedPrice);
                Log.d("UPDATE_DEBUG", "GST: " + updatedGst);
                Log.d("UPDATE_DEBUG", "GST Type: " + updatedGstType);
                Log.d("UPDATE_DEBUG", "Selling Price: " + updatedSellingPrice);
                Log.d("UPDATE_DEBUG", "Base Price: " + updatedBasePrice);
                Log.d("UPDATE_DEBUG", "Unit Type: " + updatedUnitType);
                Log.d("UPDATE_DEBUG", "Image Sent: " + updatedImage); // ✅ Yeh important hai
                Log.d("UPDATE_DEBUG", "---------------------------------------");

                // ✅ Full update API call
                apiInterface.adminProductUpdate(
                        productId,
                        updatedName,
                        updatedPrice,
                        updatedGst,
                        categoryId,
                        subcategoryId,
                        updatedGstType,
                        updatedUnitType,
                        couponCode,
                        updatedSellingPrice,
                        updatedBasePrice,
                        updatedImage
                ).enqueue(new Callback<ProductUpdateResponse>() {
                    @Override
                    public void onResponse(Call<ProductUpdateResponse> call, Response<ProductUpdateResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getStatus() == 200) {
                            // 🔄 Update local list
                            selectedItem.setName(updatedName);
                            selectedItem.setMrp(updatedPrice);
                            selectedItem.setGst(updatedGst);
                            selectedItem.setGstType(updatedGstType);
                            selectedItem.setSellingPrice(updatedSellingPrice);
                            selectedItem.setBasePrice(updatedBasePrice);
                            selectedItem.setProductUnitType(updatedUnitType);
                            selectedItem.setImage(updatedImage);

                            notifyItemChanged(position);
                            saveUpdatedList();
                            dialog.dismiss();
                            Toast.makeText(context, "Product updated successfully ✅", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Server update failed ❌", Toast.LENGTH_SHORT).show();
                            Log.e("UPDATE_DEBUG", "Error code: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<ProductUpdateResponse> call, Throwable t) {
                        Toast.makeText(context, "API error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e("UPDATE_DEBUG", "Failure: " + t.getMessage());
                    }
                });

            });
            confirmDialog.setNegativeButton("No", (dialogInterface, i) -> dialogInterface.dismiss());
            confirmDialog.show();
        });


        btnDelete.setOnClickListener(v -> {
            AlertDialog.Builder confirmDialog = new AlertDialog.Builder(context);
            confirmDialog.setTitle("Confirm Delete");
            confirmDialog.setMessage("Are you sure you want to delete this item?");
            confirmDialog.setPositiveButton("Yes", (dialogInterface, i) -> {

                // ✅ Log the item info
                if (selectedItem != null) {
                    Log.d("DELETE_DEBUG", "Selected Item Name: " + selectedItem.getName());
                    Log.d("DELETE_DEBUG", "Selected Item ID: " + selectedItem.getId());
                } else {
                    Log.d("DELETE_DEBUG", "selectedItem is NULL");
                }

                if (selectedItem != null && selectedItem.getId() != null) {
                    int productId = selectedItem.getId();

                    apiInterface.adminDeleteProduct(productId).enqueue(new retrofit2.Callback<DeleteProductResponse>() {
                        @Override
                        public void onResponse(Call<DeleteProductResponse> call, retrofit2.Response<DeleteProductResponse> response) {
                            if (response.isSuccessful()) {
                                Log.d("DELETE_DEBUG", "Deleted from server successfully. Removing locally...");
                                itemList.remove(position);
                                notifyItemRemoved(position);
                                saveUpdatedList();
                                dialog.dismiss();
                            } else {
                                Log.e("DELETE_DEBUG", "Server failed to delete. Response code: " + response.code());
                                Toast.makeText(context, "Server failed to delete product", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<DeleteProductResponse> call, Throwable t) {
                            Log.e("DELETE_DEBUG", "API failure: " + t.getMessage());
                            Toast.makeText(context, "API error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(context, "Invalid product to delete", Toast.LENGTH_SHORT).show();
                }

            });
            confirmDialog.setNegativeButton("No", (dialogInterface, i) -> dialogInterface.dismiss());
            confirmDialog.show();
        });

    }

    private void saveUpdatedList() {
        SharedPreferences prefs = context.getSharedPreferences("SubCategoryPrefs_Products", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        List<String> updatedRawList = new ArrayList<>();

        for (AdminProductResponse.Data item : itemList) {
            updatedRawList.add(item.getName() + " - ₹" + item.getMrp());
        }

        editor.putString(subCategory, gson.toJson(updatedRawList));
        editor.apply();
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ChildViewHolder extends RecyclerView.ViewHolder {
        TextView itemName, itemPrice;

        public ChildViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.txtItemName);
            itemPrice = itemView.findViewById(R.id.txtItemPrice);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }
}