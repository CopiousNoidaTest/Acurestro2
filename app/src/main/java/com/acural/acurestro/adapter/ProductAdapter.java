package com.acural.acurestro.adapter;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.UI.StartOrderActivity;
import com.acural.acurestro.model.ProductResponse;
import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<ProductResponse.Datum> productList;
    private OnProductSelectListener onProductSelectListener;
    private Set<Integer> selectedProductIds;
    private HashMap<Integer, Integer> productColorMap;

    private final int[] COLORS = {
            Color.parseColor("#FFC107"), // Amber
            Color.parseColor("#FF5722"), // Deep Orange
            Color.parseColor("#4CAF50"), // Green
            Color.parseColor("#2196F3"), // Blue
            Color.parseColor("#9C27B0"), // Purple
            Color.parseColor("#E91E63"), // Pink
            Color.parseColor("#795548"), // Brown
            Color.parseColor("#607D8B"), // Blue Grey
            Color.parseColor("#3F51B5"), // Indigo
            Color.parseColor("#00BCD4")  // Cyan
    };

    public ProductAdapter(List<ProductResponse.Datum> productList, OnProductSelectListener listener, Set<Integer> selectedProductIds) {
        this.productList = productList;
        this.onProductSelectListener = listener;
        this.selectedProductIds = selectedProductIds;
        this.productColorMap = new HashMap<>();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        ProductResponse.Datum datum = productList.get(position);
        int productId = datum.getId();
        String productName = datum.getName();
        double productPrice = datum.getMrp();
        String basePrice= datum.getBasePrice();

        holder.productName.setText(productName);
        holder.productPrice.setText("₹" + productPrice);

        // Background color logic
        if (!productColorMap.containsKey(productId)) {
            int colorIndex = position % COLORS.length;
            productColorMap.put(productId, COLORS[colorIndex]);
        }
        int bgColor = productColorMap.get(productId);
        holder.productInfoLayout.setBackgroundColor(bgColor);

        // Selected color logic
        if (selectedProductIds.contains(productId)) {
            holder.productName.setTextColor(Color.WHITE);
            holder.productPrice.setTextColor(Color.WHITE);
        } else {
            holder.productName.setTextColor(Color.BLACK);
            holder.productPrice.setTextColor(Color.BLACK);
        }

        // ✅ Load product image using Glide
        String imageUrl = datum.getImage();
        Glide.with(holder.productImage.getContext())
                .load(imageUrl)
                .placeholder(R.drawable.ic_placeholder)
                .into(holder.productImage);

        // ✅ OnClick handling based on unitType (PIECE / WEIGHT)
        holder.itemView.setOnClickListener(v -> {

            double basePriceValue = 0.0;
            try {
                basePriceValue = Double.parseDouble(basePrice);
            } catch (Exception e) {
                Log.e("ProductAdapter", "Invalid base price for " + productName + ": " + basePrice);
            }


            String unitType = (datum.getProductUnitType() != null)
                    ? datum.getProductUnitType().toString()
                    : "PIECE"; // fallback

            Log.d("Product_Clickkk", "🟢 Clicked Product: " + productName + " | ID: " + productId + " | MRP: " + productPrice + " | BasePrice: " + basePriceValue + " | UnitType: " + unitType );

            if ("WEIGHT".equalsIgnoreCase(unitType)) {
                // 👇 Same dialog jesa ProductAdapterTab me hai
                openProductDialog(
                        holder.itemView.getContext(),
                        datum,
                        onProductSelectListener,
                        selectedProductIds,
                        holder.productName,
                        holder.productPrice
                );
            } else if ("PIECE".equalsIgnoreCase(unitType)) {

            if (holder.itemView.getContext() instanceof StartOrderActivity) {
                StartOrderActivity activity = (StartOrderActivity) holder.itemView.getContext();
                HashMap<Integer, String[]> selectedProducts = activity.getSelectedProducts();

                double newQty = 1.000;
                double totalPrice = productPrice;
                double unitPrice = productPrice;

                // ✅ agar product pehle se cart me hai to qty badhao
                if (selectedProducts.containsKey(productId)) {
                    String[] existing = selectedProducts.get(productId);
                    try {
                        double existingQty = Double.parseDouble(existing[2]);
                        newQty = existingQty + 1.000;
                        unitPrice = Double.parseDouble(existing[3]);
                        totalPrice = unitPrice * newQty;
                    } catch (Exception e) {
                        newQty = 1.000;
                        totalPrice = productPrice;
                    }
                }

                // ✅ update ya add product details
                selectedProducts.put(productId, new String[]{
                        productName,                                   // 0 -> name
                        String.format(Locale.US, "%.2f", totalPrice),   // 1 -> total price
                        String.format(Locale.US, "%.3f", newQty),       // 2 -> qty
                        String.format(Locale.US, "%.2f", unitPrice),    // 3 -> per unit price
                        String.format(Locale.US, "%.2f", basePriceValue) // 4 -> base price
                });

                Log.d("ProductDialog", "SAVE_CLICKED (PIECE) -> ProductID: " + productId +
                        " | Name: " + productName +
                        " | Qty: " + newQty +
                        " | UnitPrice: " + unitPrice +
                        " | FinalPrice: " + totalPrice +
                        " | BasePrice: " + basePriceValue);

                // ✅ Highlight & maintain selection
                if (!selectedProductIds.contains(productId)) {
                    selectedProductIds.add(productId);
                }
                holder.productName.setTextColor(Color.WHITE);
                holder.productPrice.setTextColor(Color.WHITE);

                // ✅ Add to list if not already there
                if (!activity.getSelectedProductList().contains(datum)) {
                    activity.getSelectedProductList().add(datum);
                }

                // ✅ Refresh cart info (no animation)
                activity.updateCartSummary();
                activity.updateItemCount();

                // ✅ Refresh only this item
                notifyItemChanged(holder.getAdapterPosition());
            }
        }

    });
    }


    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView productName, productPrice;
        ImageView productImage;
        View productInfoLayout;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.tvProductName);
            productPrice = itemView.findViewById(R.id.tvProductPrice);
            productImage = itemView.findViewById(R.id.productImage);
            productInfoLayout = itemView.findViewById(R.id.productInfoLayout); // colored background layout
        }
    }

    public interface OnProductSelectListener {
        void onProductSelected(int productId, String productName, double price);


    }

    private void openProductDialog(Context context,
                                   ProductResponse.Datum product,
                                   OnProductSelectListener listener,
                                   Set<Integer> selectedProductIds,
                                   TextView tvName,
                                   TextView tvPrice)  {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.product_unit, null);
        builder.setView(view);

        TextView tvProductName = view.findViewById(R.id.tvProductName);
        TextView etProductPrice = view.findViewById(R.id.etProductPrice);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        TextInputEditText enterPrice = view.findViewById(R.id.tvEnterPrice);
        TextInputEditText productQty = view.findViewById(R.id.etEnterQty);
        LinearLayout llCancel = view.findViewById(R.id.llClose);
        Button btnSave = view.findViewById(R.id.btnSave);
        ImageButton decreaseBtn = view.findViewById(R.id.imgItemDecreaseTab);
        ImageButton increaseBtn = view.findViewById(R.id.imgItemIncreaseTab);
        TextView qty = view.findViewById(R.id.imgItemQuantityTab);
        TextView tvProductPriceBelow = view.findViewById(R.id.tvProductPriceBelow);

        // Default qty hamesha 1.000 rahegi
        double[] currentQty = {1.000};
        double unitPrice = product.getMrp(); // ✅ direct double

        // pehle se set kar do UI me
        qty.setText(String.format(Locale.US, "%.3f", currentQty[0]));
        productQty.setText(String.format(Locale.US, "%.3f", currentQty[0]));
        etProductPrice.setText(String.format(Locale.US, "%.2f", currentQty[0] * unitPrice));
        enterPrice.setText(String.format(Locale.US, "%.2f", currentQty[0] * unitPrice));
        tvProductPriceBelow.setText("₹" + String.format(Locale.US, "%.2f", unitPrice) + " per KG");

        // increase button
        increaseBtn.setOnClickListener(v -> {
            currentQty[0] += 1.000;  // ✅ qty increase

            String formattedQty = String.format(Locale.US, "%.3f", currentQty[0]);
            qty.setText(formattedQty);
            productQty.setText(formattedQty);

            double newPrice = currentQty[0] * unitPrice;
            etProductPrice.setText(String.format(Locale.US, "%.2f", newPrice));
            enterPrice.setText(String.format(Locale.US, "%.2f", newPrice));
        });

        // decrease button
        decreaseBtn.setOnClickListener(v -> {
            if (currentQty[0] > 1.000) {   // ✅ qty kabhi 1 se neeche na jaye
                currentQty[0] -= 1.000;

                String formattedQty = String.format(Locale.US, "%.3f", currentQty[0]);
                qty.setText(formattedQty);
                productQty.setText(formattedQty);

                double newPrice = currentQty[0] * unitPrice;
                etProductPrice.setText(String.format(Locale.US, "%.2f", newPrice));
                enterPrice.setText(String.format(Locale.US, "%.2f", newPrice));
            }
        });

        // set product data
        tvProductName.setText(product.getName());

        // Flag to avoid infinite loop
        final boolean[] isUpdating = {false};

        // enterPrice watcher (FIXED)
        enterPrice.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdating[0]) return; // ✅ skip if update is programmatic

                try {
                    if (s.toString().trim().isEmpty()) {
                        // ✅ Clear state - blank rakho, user ko type karne do
                        isUpdating[0] = true;
                        qty.setText("");
                        productQty.setText("");
                        etProductPrice.setText("");
                        isUpdating[0] = false;
                        return;
                    }

                    double enteredAmount = Double.parseDouble(s.toString());
                    if (unitPrice > 0) {
                        currentQty[0] = enteredAmount / unitPrice;

                        isUpdating[0] = true; // start programmatic update
                        String formattedQty = String.format(Locale.US, "%.3f", currentQty[0]);
                        qty.setText(formattedQty);
                        productQty.setText(formattedQty);
                        etProductPrice.setText(String.format(Locale.US, "%.2f", enteredAmount));
                        isUpdating[0] = false; // reset flag
                    }
                } catch (Exception e) {
                    // ❌ Pehle 0.000 dikhate the → ab blank rakho
                    isUpdating[0] = true;
                    qty.setText("");
                    productQty.setText("");
                    etProductPrice.setText("");
                    isUpdating[0] = false;
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });


        // productQty watcher (FIXED - same behavior as enterPrice)
        productQty.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdating[0]) return; // programmatic update skip

                try {
                    if (s.toString().trim().isEmpty()) {
                        // ✅ Clear state - blank rakho, user ko type karne do
                        isUpdating[0] = true;
                        qty.setText("");
                        etProductPrice.setText("");
                        enterPrice.setText("");
                        isUpdating[0] = false;
                        return;
                    }

                    double enteredQty = Double.parseDouble(s.toString());
                    currentQty[0] = enteredQty;
                    double newPrice = currentQty[0] * unitPrice;

                    isUpdating[0] = true;
                    String formattedQty = String.format(Locale.US, "%.3f", currentQty[0]);
                    qty.setText(formattedQty);
                    etProductPrice.setText(String.format(Locale.US, "%.2f", newPrice));
                    enterPrice.setText(String.format(Locale.US, "%.2f", newPrice));
                    isUpdating[0] = false;
                } catch (Exception e) {
                    // Agar invalid input hai to blank kar do, 0.000 mat dikhana
                    isUpdating[0] = true;
                    qty.setText("");
                    etProductPrice.setText("");
                    enterPrice.setText("");
                    isUpdating[0] = false;
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });


        AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        llCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String qtyStr = qty.getText().toString().trim();
            if (qtyStr.isEmpty()) {
                Toast.makeText(context, "⚠️ Enter valid qty", Toast.LENGTH_SHORT).show();
                return;
            }

            double enteredQty = Double.parseDouble(qtyStr);
            double finalPrice = Double.parseDouble(etProductPrice.getText().toString().trim());
            double unitPriceFinal = unitPrice; // ✅ ye wahi hai jo tvProductPriceBelow me show ho raha hai

            if (context instanceof StartOrderActivity) {
                StartOrderActivity activity = (StartOrderActivity) context;
                HashMap<Integer, String[]> selectedProducts = activity.getSelectedProducts();

                selectedProducts.put(product.getId(),
                        new String[]{
                                product.getName(),                                // 0 -> name
                                String.format(Locale.US, "%.2f", finalPrice),     // 1 -> final price
                                String.format(Locale.US, "%.3f", enteredQty),     // 2 -> qty
                                String.format(Locale.US, "%.2f", unitPriceFinal), // 3 -> per unit price (tvProductPriceBelow)
                                String.format(Locale.US, "%.2f", Double.parseDouble(product.getBasePrice()))
                        });

                Log.d("ProductDialog", "SAVE_CLICKED -> ProductID: " + product.getId()
                        + " | Name: " + product.getName()
                        + " | Qty: " + String.format(Locale.US, "%.3f", enteredQty)
                        + " | UnitPrice: " + unitPriceFinal
                        + " | FinalPrice: " + finalPrice
                        + " | BasePrice: " + product.getBasePrice()
                );

                // ✅ SharedPreferences save
                SharedPreferences prefs = context.getSharedPreferences("SavedProducts", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();

                int productId = product.getId();
                editor.putString("name_" + productId, product.getName());
                editor.putString("qty_" + productId, String.format(Locale.US, "%.3f", enteredQty));
                editor.putString("unitPrice_" + productId, String.format(Locale.US, "%.2f", unitPriceFinal));
                editor.putString("finalPrice_" + productId, String.format(Locale.US, "%.2f", finalPrice));
                editor.apply();

                // ✅ Add product to selected lists
                if (!activity.getSelectedProductIds().contains(product.getId())) {
                    activity.getSelectedProductIds().add(product.getId());
                    activity.getSelectedProductList().add(product);
                }

                if (activity.getCartAdapterTab() != null) {
                    activity.getCartAdapterTab().notifyDataSetChanged();
                }
                activity.updateCartSummary();
                activity.updateItemCount();
            }

            // 👉 Fix: update selection & refresh UI immediately
            if (!selectedProductIds.contains(product.getId())) {
                selectedProductIds.add(product.getId());
            }

            tvName.setTextColor(Color.WHITE);
            tvPrice.setTextColor(Color.WHITE);

            notifyDataSetChanged(); // ✅ force refresh so highlight dikh jaye

            dialog.dismiss();
        });



        dialog.show();
    }


}
