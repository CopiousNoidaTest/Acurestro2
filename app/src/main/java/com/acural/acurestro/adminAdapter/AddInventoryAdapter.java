package com.acural.acurestro.adminAdapter;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.AddStockProductResponse;
import com.acural.acurestro.adminModel.AddStockResponse;
import com.acural.acurestro.adminModel.OutletResponse;
import com.acural.acurestro.adminModel.StockTransferResponse;
import com.acural.acurestro.adminUI.AddInventoryActivity;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddInventoryAdapter extends RecyclerView.Adapter<AddInventoryAdapter.InventoryViewHolder> {

    private Context context;
    private List<AddStockResponse.Inventory> inventoryList;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_ADMIN_TOKEN_NO = "TOKEN_ID";
    public static final String KEY_ADMIN_ID = "admin_id";

    AddInventoryActivity activity;
    public AddInventoryAdapter(AddInventoryActivity activity, List<AddStockResponse.Inventory> inventoryList) {
        this.activity = activity;
        this.context = activity; // ✅ IMPORTANTx
        this.inventoryList = inventoryList;
    }


    @NonNull
    @Override
    public InventoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_inventory, parent, false);
        return new InventoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InventoryViewHolder holder, int position) {
        AddStockResponse.Inventory item = inventoryList.get(position);

        // ✅ Product Name
        if (item.getProduct() != null && item.getProduct().getName() != null) {
            holder.productName.setText(item.getProduct().getName());
        } else {
            holder.productName.setText("N/A");
        }

        // ✅ Outlet ID
        holder.outletID.setText(String.valueOf(item.getOutletId()));

        // ✅ Minimum Stock
        holder.minStock.setText(String.valueOf(item.getMinimumStock()));

        // ✅ Type (Product Type)
        if (item.getProductType() != null) {
            holder.type.setText(String.valueOf(item.getProductType()));
        } else {
            holder.type.setText("N/A");
        }

        // ✅ In Stock
        holder.stockIn.setText(String.valueOf(item.getInStock()));

        holder.stockTransfer.setOnClickListener(v -> showStockTransferDialog(item, holder.getAdapterPosition()));

        // 🔹 Add Stock Button Click —> Show Dialog
        holder.btnAddStock.setOnClickListener(v -> showAddStockDialog(item));

    }

    private void showStockTransferDialog(AddStockResponse.Inventory item, int adapterPosition) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.transfer_stock);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
            );
        }

        TextInputLayout fromOutlet = dialog.findViewById(R.id.intFromOutletID);
        TextInputLayout fromSelectedProducts = dialog.findViewById(R.id.intFromSelectedProduct);
        TextInputLayout fromTotalProducts = dialog.findViewById(R.id.intFromTotalProduct);
        TextInputLayout toOutlet = dialog.findViewById(R.id.intToOutletId);
        TextInputLayout toProduct = dialog.findViewById(R.id.intToProduct);
        TextInputLayout toQTY = dialog.findViewById(R.id.intToQuantity);
        TextInputLayout reason = dialog.findViewById(R.id.intReason);

        LinearLayout close = dialog.findViewById(R.id.llClose);
        Button cancel = dialog.findViewById(R.id.btnCancel);
        Button transfer = dialog.findViewById(R.id.btnTransfer);

        // ✅ SharedPreferences
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String token = prefs.getString(KEY_ADMIN_TOKEN_NO, "");
        String adminId = prefs.getString(KEY_ADMIN_ID, "");

        // ✅ From Outlet Data Fill
        fromOutlet.getEditText().setText(String.valueOf(item.getOutletId()));
        fromSelectedProducts.getEditText().setText(item.getProduct().getName());
        fromTotalProducts.getEditText().setText(String.valueOf(item.getInStock()));

        // ✅ To Product (same as from)
        toProduct.getEditText().setText(item.getProduct().getName());

        // Disable editing for these
        fromOutlet.getEditText().setFocusable(false);
        fromSelectedProducts.getEditText().setFocusable(false);
        fromTotalProducts.getEditText().setFocusable(false);
        toProduct.getEditText().setFocusable(false);

        // ✅ Load Outlets for ToOutlet dropdown
        loadOutletsForTransfer(toOutlet, token, item.getOutletId());

        cancel.setOnClickListener(v -> dialog.dismiss());
        close.setOnClickListener(v -> dialog.dismiss());

        // ✅ On Transfer Button Click
        transfer.setOnClickListener(v -> {
            String toOutletId = toOutlet.getEditText().getText().toString().trim();
            String qty = toQTY.getEditText().getText().toString().trim();
            String reasonText = "null"; // 🔹 Hardcoded Reason

            if (qty.isEmpty() || toOutletId.isEmpty()) {
                Toast.makeText(context, "Please enter quantity and select outlet!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🟩 Add Debug Logs
            Log.d("STOCK_TRANSFER_DEBUG", "--------------------------------------");
            Log.d("STOCK_TRANSFER_DEBUG", "🚀 Stock Transfer Request Initiated");
            Log.d("STOCK_TRANSFER_DEBUG", "🟢 Token: Bearer " + token);
            Log.d("STOCK_TRANSFER_DEBUG", "🟢 Admin ID: " + adminId);
            Log.d("STOCK_TRANSFER_DEBUG", "🟢 From Outlet ID: " + item.getOutletId());
            Log.d("STOCK_TRANSFER_DEBUG", "🟢 To Outlet ID: " + toOutletId);
            Log.d("STOCK_TRANSFER_DEBUG", "🟢 Product ID: " + item.getProduct().getId());
            Log.d("STOCK_TRANSFER_DEBUG", "🟢 Product Name: " + item.getProduct().getName());
            Log.d("STOCK_TRANSFER_DEBUG", "🟢 Quantity: " + qty);
            Log.d("STOCK_TRANSFER_DEBUG", "🟢 Reason: " + reasonText);
            Log.d("STOCK_TRANSFER_DEBUG", "--------------------------------------");

            ApiInterface apiInterface = RetrofitClient.getApiService();

            Call<StockTransferResponse> call = apiInterface.stockTransferData(
                    "Bearer " + token,
                    adminId,
                    String.valueOf(item.getOutletId()), // from outlet
                    toOutletId, // to outlet
                    String.valueOf(item.getProduct().getId()), // product
                    qty, // quantity
                    reasonText
            );

            call.enqueue(new Callback<StockTransferResponse>() {
                @Override
                public void onResponse(Call<StockTransferResponse> call, Response<StockTransferResponse> response) {
                    Log.d("STOCK_TRANSFER_DEBUG", "--------------------------------------");
                    Log.d("STOCK_TRANSFER_DEBUG", "✅ API Response Received");

                    if (response.isSuccessful() && response.body() != null) {
                        Log.d("STOCK_TRANSFER_DEBUG", "✅ Server Message: " + response.body().getMessage());

                        // Optional: Log full response in JSON
                        try {
                            String jsonResponse = new Gson().toJson(response.body());
                            Log.d("STOCK_TRANSFER_RESPONSE", "📦 Response Body: " + jsonResponse);
                        } catch (Exception e) {
                            Log.e("STOCK_TRANSFER_DEBUG", "⚠️ Failed to parse response: " + e.getMessage());
                        }

                        Toast.makeText(context, "✅ " + response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        activity.fetchInventoryData(); // ✅ UI TURANT REFRESH
                    } else {
                        try {
                            String error = response.errorBody() != null ? response.errorBody().string() : "Unknown error";
                            Log.e("STOCK_TRANSFER_DEBUG", "❌ API Error: " + error);
                            Toast.makeText(context, "❌ " + error, Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            Log.e("STOCK_TRANSFER_DEBUG", "⚠️ Error parsing failure: " + e.getMessage());
                            Toast.makeText(context, "⚠️ Transfer failed!", Toast.LENGTH_SHORT).show();
                        }
                    }
                    Log.d("STOCK_TRANSFER_DEBUG", "--------------------------------------");
                }

                @Override
                public void onFailure(Call<StockTransferResponse> call, Throwable t) {
                    Log.e("STOCK_TRANSFER_DEBUG", "🚫 Network Error: " + t.getMessage());
                    Toast.makeText(context, "🚫 Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();

    }


    private void loadOutletsForTransfer(TextInputLayout toOutlet, String token, int currentOutletId) {
        ApiInterface apiInterface = RetrofitClient.getApiService();

        Call<OutletResponse> call = apiInterface.getOutletData("Bearer " + token);

        call.enqueue(new Callback<OutletResponse>() {
            @Override
            public void onResponse(Call<OutletResponse> call, Response<OutletResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    // ✅ Get outlet list correctly
                    List<OutletResponse.Datum> outlets = response.body().getData().getData();

                    if (outlets == null || outlets.isEmpty()) {
                        Toast.makeText(context, "⚠️ No outlets found!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // 🟩 Filter to remove current outlet
                    List<OutletResponse.Datum> filtered = new ArrayList<>();
                    for (OutletResponse.Datum o : outlets) {
                        if (!o.getId().equals(currentOutletId)) filtered.add(o);
                    }

                    // 🟩 Convert outlet list to dialog choices
                    String[] outletNames = new String[filtered.size()];
                    for (int i = 0; i < filtered.size(); i++) {
                        outletNames[i] = filtered.get(i).getName() + " (" + filtered.get(i).getId() + ")";
                    }

                    // 🟩 Setup dropdown click
                    toOutlet.getEditText().setFocusable(false);
                    toOutlet.getEditText().setClickable(true);
                    toOutlet.getEditText().setOnClickListener(v -> {
                        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context);
                        builder.setTitle("Select Outlet");
                        builder.setItems(outletNames, (dialog, which) -> {
                            toOutlet.getEditText().setText(String.valueOf(filtered.get(which).getId()));
                        });
                        builder.show();
                    });
                } else {
                    Toast.makeText(context, "❌ Failed to parse outlet data!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<OutletResponse> call, Throwable t) {
                Toast.makeText(context, "🚫 Failed to load outlets: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }



    private void showAddStockDialog(AddStockResponse.Inventory item) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.in_stock);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
            );
        }

        // 🔹 Views
        TextView title = dialog.findViewById(R.id.headerTitle);
        TextInputLayout productName = dialog.findViewById(R.id.intProductName);
        TextInputLayout productQty = dialog.findViewById(R.id.intProductQty);
        TextInputLayout supplierName = dialog.findViewById(R.id.intSupplierName);
        TextInputLayout reason = dialog.findViewById(R.id.intReason);
        TextInputLayout address = dialog.findViewById(R.id.intSupplierAddress);
        LinearLayout btnCancel = dialog.findViewById(R.id.llClose);
        Button addProduct = dialog.findViewById(R.id.btnSaveInventory);

        // 🔹 SharedPreferences
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String token = prefs.getString(KEY_ADMIN_TOKEN_NO, "");
        String adminId = prefs.getString(KEY_ADMIN_ID, "");

        // 🔹 Set product name in dialog title & field
        if (item.getProduct() != null && item.getProduct().getName() != null) {
            title.setText("Add Stock - " + item.getProduct().getName());
            productName.getEditText().setText(item.getProduct().getName());
        }

        // Disable editing for product name
        productName.getEditText().setFocusable(false);
        productName.getEditText().setClickable(false);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // 🔹 Add Stock Button
        // 🔹 Add Stock Button
        addProduct.setOnClickListener(v -> {
            String qty = productQty.getEditText().getText().toString().trim();
            String supplier = supplierName.getEditText().getText().toString().trim();
            String reasonText = reason.getEditText().getText().toString().trim();
            String addr = address.getEditText().getText().toString().trim();

            if (reasonText.isEmpty()) reasonText = "null";  // ✅ Handle null
            if (qty.isEmpty() || supplier.isEmpty() || addr.isEmpty()) {
                Toast.makeText(context, "Please fill all required fields!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🔍 Debug Logs Before API Call
            Log.d("ADD_STOCK_DEBUG", "🟦 Token: Bearer " + token);
            Log.d("ADD_STOCK_DEBUG", "🟦 Admin ID: " + adminId);
            Log.d("ADD_STOCK_DEBUG", "🟦 Outlet ID: " + item.getOutletId());
            Log.d("ADD_STOCK_DEBUG", "🟦 Product ID: " + item.getProduct().getId());
            Log.d("ADD_STOCK_DEBUG", "🟦 Quantity: " + qty);
            Log.d("ADD_STOCK_DEBUG", "🟦 Reason: " + reasonText);
            Log.d("ADD_STOCK_DEBUG", "🟦 Supplier: " + supplier);
            Log.d("ADD_STOCK_DEBUG", "🟦 Address: " + addr);

            ApiInterface apiInterface = RetrofitClient.getApiService();
            Call<AddStockProductResponse> call = apiInterface.addProductStockData(
                    "Bearer " + token,
                    adminId,
                    String.valueOf(item.getOutletId()),
                    String.valueOf(item.getProduct().getId()),
                    qty,
                    reasonText,
                    supplier,
                    addr
            );

            call.enqueue(new Callback<AddStockProductResponse>() {
                @Override
                public void onResponse(Call<AddStockProductResponse> call, Response<AddStockProductResponse> response) {

                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(context, "✅ " + response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    } else {
                        try {
                            String error = response.errorBody() != null ? response.errorBody().string() : "Unknown error";
                            Log.e("API_ERROR", "❌ " + error);
                            Toast.makeText(context, "❌ Server error: " + error, Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            Log.e("API_EXCEPTION", "⚠️ Exception parsing errorBody: " + e.getMessage());
                            Toast.makeText(context, "❌ Failed to add stock!", Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(Call<AddStockProductResponse> call, Throwable t) {
                    Log.e("API_FAILURE", "🚫 Network/Failure Error: " + t.getMessage());
                    Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });



        dialog.show();
    }


    @Override
    public int getItemCount() {
        return inventoryList != null ? inventoryList.size() : 0;
    }

    public static class InventoryViewHolder extends RecyclerView.ViewHolder {

        TextView productName, outletID, minStock, type, stockIn;
        ImageButton stockTransfer;
        Button btnAddStock;
        CardView cardView;

        public InventoryViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.tvProductName);
            outletID = itemView.findViewById(R.id.tvOutletId);
            minStock = itemView.findViewById(R.id.tvMinStock);
            type = itemView.findViewById(R.id.tvType);
            stockIn = itemView.findViewById(R.id.tvStockIn);
            stockTransfer = itemView.findViewById(R.id.btnTransfer);
            btnAddStock = itemView.findViewById(R.id.btnAddStock);
            cardView = (CardView) itemView;
        }
    }
}
