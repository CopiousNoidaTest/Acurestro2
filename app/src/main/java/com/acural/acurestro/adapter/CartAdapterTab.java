// Updated CartAdapterTab.java
package com.acural.acurestro.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.UI.StartOrderActivity;
import com.acural.acurestro.model.ProductResponse;
import com.acural.acurestro.utils.SharedPreManager;
import com.acural.acurestro.utils.TableCartManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CartAdapterTab extends RecyclerView.Adapter<CartAdapterTab.TabViewHolder> {

    private List<ProductResponse.Datum> selectedProductList;
    public Map<Integer, String[]> selectedProducts;
    private TextView grandTotalTextView;
    private CartUpdateListener listener;
    private Set<Integer> selectedProductIds;
    private Context context;
    private SharedPreManager sharedPreManager;
    int tableId;


    public List<Map.Entry<Integer, String[]>> getSelectedProductsList() {
        return new ArrayList<>(selectedProducts.entrySet());
    }


    public interface CartUpdateListener {
        void onCartUpdated();
        void onProductRemoved(int productId);
    }


    public CartUpdateListener getListener() {
        return listener;
    }


    public CartAdapterTab(Context context, List<ProductResponse.Datum> selectedProductList,
                          Map<Integer, String[]> selectedProducts,
                          Set<Integer> selectedProductIds,
                          TextView grandTotalTextView,
                          CartUpdateListener listener) {
        this.context = context;
        this.selectedProductList = selectedProductList;
        this.selectedProducts = selectedProducts;
        this.selectedProductIds = selectedProductIds;
        this.grandTotalTextView = grandTotalTextView;
        this.listener = listener;
    }


    @NonNull
    @Override
    public TabViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.cart_item_tab, parent, false);
        return new TabViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull TabViewHolder holder, int position) {
        sharedPreManager = new SharedPreManager(context);
        TableCartManager tableCartManager = new TableCartManager(context);
        boolean isTableBooking = sharedPreManager.getBoolean("tableBookingFirst");
        tableId = sharedPreManager.getInt("tableBookingId");
        ProductResponse.Datum product = selectedProductList.get(position);
        int productId = product.getId();

        String[] productData = selectedProducts.get(productId);
        if (productData == null) return;

// inside onBindViewHolder
        double unitPrice;
        double quantity = 1.0;
        try {
            quantity = Double.parseDouble(productData[2]);
        } catch (Exception e) {
            quantity = 1.0;
        }

// Try to read unitPrice robustly
        if (productData.length > 3) {
            try {
                unitPrice = Double.parseDouble(productData[3]);
            } catch (Exception e) {
                // fallback: try to infer from productData[1]
                try {
                    double maybe = Double.parseDouble(productData[1]);
                    unitPrice = quantity > 0 ? maybe / quantity : maybe;
                } catch (Exception ex) {
                    unitPrice = 0.0;
                }
            }
        } else {
            // older format: productData[1] might be unitPrice or totalPrice -> infer
            try {
                double maybe = Double.parseDouble(productData[1]);
                unitPrice = quantity > 0 ? maybe / quantity : maybe;

                // Normalize and replace map entry with 4-element array (so future reads are consistent)
                selectedProducts.put(productId, new String[]{
                        productData[0],
                        String.format(Locale.US, "%.2f", maybe),               // total (may be unit*qty or unit)
                        String.format(Locale.US, "%.3f", quantity),
                        String.format(Locale.US, "%.2f", unitPrice)
                });

                Log.d("CART_DEBUG", "onBindViewHolder -> normalized productData for id=" + productId
                        + " | derivedUnit=" + unitPrice + " | qty=" + quantity + " | rawField=" + maybe);

            } catch (Exception e) {
                unitPrice = 0.0;
            }
        }

        double totalPrice = unitPrice * quantity;

// Debug log
        Log.d("CartAdapterTab", "onBindViewHolder -> ProductID: " + productId
                + " | Name: " + productData[0]
                + " | Qty: " + quantity
                + " | UnitPrice: " + unitPrice
                + " | TotalPrice: " + totalPrice);

        holder.tabName.setText(productData[0]);
        holder.productQtyTab.setText(String.format(Locale.US, "%.3f", quantity));
        holder.tabPrice.setText("₹" + String.format(Locale.US, "%.2f", totalPrice));

        holder.increaseTab.setOnClickListener(v -> {
            // Load full table cart map
            Map<Integer, Map<Integer, String[]>> tableProductMap =
                    tableCartManager.loadTableProductMap();
            if (tableProductMap == null) tableProductMap = new HashMap<>();

            Map<Integer, String[]> tableProducts = tableProductMap.get(tableId);
            if (tableProducts == null) tableProducts = new HashMap<>();

// ✅ hamesha latest lo
            String[] currentData = selectedProducts.get(productId);
            double currentQty = Double.parseDouble(currentData[2]);
            double unit = Double.parseDouble(currentData[3]);

// ✅ preserve base price if already present
            double basePriceValue = 0.0;
            if (currentData.length > 4) {
                try {
                    basePriceValue = Double.parseDouble(currentData[4]);
                } catch (Exception ignored) {}
            } else {
                try {
                    basePriceValue = Double.parseDouble(product.getBasePrice());
                } catch (Exception ignored) {}
            }

            currentQty += 1.0;
            double newTotal = unit * currentQty;

// ✅ YOUR EXACT DATA FORMAT
            String[] updatedData = new String[]{
                    currentData[0], // product name
                    String.format(Locale.US, "%.2f", newTotal),   // total
                    String.format(Locale.US, "%.3f", currentQty), // qty
                    String.format(Locale.US, "%.2f", unit),       // unit price
                    String.format(Locale.US, "%.2f", basePriceValue)
            };

// ✅ update runtime map
            selectedProducts.put(productId, updatedData);

// ✅ update table-wise map
            tableProducts.put(productId, updatedData);
            tableProductMap.put(tableId, tableProducts);
            // ✅ persist
            if(isTableBooking){
                tableCartManager.saveTableProductMap(tableProductMap);
            }

// UI update
            holder.productQtyTab.setText(String.format(Locale.US, "%.3f", currentQty));
            holder.tabPrice.setText("₹" + String.format(Locale.US, "%.2f", newTotal));

            Log.d("GRAND_TOTAL_DEBUG", "INCREASE -> id=" + productId
                    + " | qty=" + currentQty
                    + " | unit=" + unit
                    + " | total=" + newTotal
                    + " | basePrice=" + basePriceValue
            );


            updateGrandTotal();
            if (listener != null) listener.onCartUpdated();
        });


        holder.decreaseTab.setOnClickListener(v -> {

            // Load full table cart map
            Map<Integer, Map<Integer, String[]>> tableProductMap =
                    tableCartManager.loadTableProductMap();
            if (tableProductMap == null) tableProductMap = new HashMap<>();

            String[] currentData = selectedProducts.get(productId);

            double currentQty = Double.parseDouble(currentData[2]);
            double unit = Double.parseDouble(currentData[3]);

            // preserve base price
            double basePriceValue;
            try {
                basePriceValue = currentData.length > 4
                        ? Double.parseDouble(currentData[4])
                        : Double.parseDouble(product.getBasePrice());
            } catch (Exception e) {
                basePriceValue = 0.0;
            }

            if (currentQty > 1.0) {

                currentQty -= 1.0;
                double newTotal = unit * currentQty;

                Map<Integer, String[]> tableProducts = tableProductMap.get(tableId);
                if (tableProducts == null) tableProducts = new HashMap<>();

                // ✅ FULL & CONSISTENT DATA
                String[] updatedData = new String[]{
                        currentData[0], // product name
                        String.format(Locale.US, "%.2f", newTotal),
                        String.format(Locale.US, "%.3f", currentQty),
                        String.format(Locale.US, "%.2f", unit),
                        String.format(Locale.US, "%.2f", basePriceValue)
                };

                // save in table map
                tableProducts.put(productId, updatedData);
                tableProductMap.put(tableId, tableProducts);
                if (isTableBooking) {
                    tableCartManager.saveTableProductMap(tableProductMap);
                }
                // ✅ keep runtime map in sync
                selectedProducts.put(productId, updatedData);

                // UI update
                holder.productQtyTab.setText(String.format(Locale.US, "%.3f", currentQty));
                holder.tabPrice.setText("₹" + String.format(Locale.US, "%.2f", newTotal));

                Log.d("GRAND_TOTAL_DEBUG",
                        "DECREASE -> id=" + productId
                                + " | qty=" + currentQty
                                + " | unit=" + unit
                                + " | total=" + newTotal
                                + " | basePrice=" + basePriceValue
                );

                updateGrandTotal();
                if (listener != null) listener.onCartUpdated();
            } else {
                // ✅ 1 se 0 karne par confirmation dialog
                new AlertDialog.Builder(holder.itemView.getContext())
                        .setTitle("Remove Item")
                        .setMessage("Do you want to remove this item from the cart?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            selectedProducts.remove(productId);
                            selectedProductIds.remove(productId);
                            Iterator<ProductResponse.Datum> iterator = selectedProductList.iterator();
                            while (iterator.hasNext()) {
                                if (iterator.next().getId() == productId) {
                                    iterator.remove();
                                    break;
                                }
                            }
                            notifyDataSetChanged();
                            updateGrandTotal();
                            if (listener != null) {
                                listener.onCartUpdated();
                                listener.onProductRemoved(productId);
                            }

                            Log.d("GRAND_TOTAL_DEBUG", "REMOVE_CONFIRMED -> id=" + productId);
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });



        holder.itemView.setOnClickListener(v -> {
            if (context instanceof StartOrderActivity) {
                StartOrderActivity activity = (StartOrderActivity) context;
                HashMap<Integer, String[]> selectedProductsMap = activity.getSelectedProducts();

                String[] productDataa = selectedProductsMap.get(productId);

                // ✅ NULL-SAFE check for unitType
                String unitType = product.getProductUnitType() != null ? product.getProductUnitType().toString() : "";

                if ("WEIGHT".equalsIgnoreCase(unitType)) {
                    if (productDataa != null && productDataa.length > 3) {
                        try {
                            double testUnit = Double.parseDouble(productDataa[3]);
                            Log.d("CartAdapterTabb", "Dialog Open -> Matched ProductID: " + productId + " | UnitPrice=" + testUnit);
                            openProductDialog(product, productDataa);
                        } catch (Exception e) {
                            Log.d("CartAdapterTabb", "Dialog NOT Opened -> Invalid unit price for ProductID: " + productId);
                        }
                    } else {
                        Log.d("CartAdapterTabb", "Dialog NOT Opened -> productData invalid ya length < 4 | ProductID: " + productId);
                    }
                } else {
                    Log.d("CartAdapterTabb", "Dialog NOT Opened -> Product is not WEIGHT type or unitType is null | ProductID: " + productId);
                }
            }
        });




        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Remove Item")
                    .setMessage("Do you want to remove this item from the cart?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        selectedProducts.remove(productId);
                        selectedProductIds.remove(productId);
                        Iterator<ProductResponse.Datum> iterator = selectedProductList.iterator();
                        while (iterator.hasNext()) {
                            if (iterator.next().getId() == productId) {
                                iterator.remove();
                                break;
                            }
                        }
                        notifyDataSetChanged();
                        updateGrandTotal();
                        if (listener != null) {
                            listener.onCartUpdated();
                            listener.onProductRemoved(productId);
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
            return true;
        });
    }


    private void openProductDialog(ProductResponse.Datum product, String[] productData) {

        if (productData == null || productData.length < 4) {
            Log.e("CartAdapterTabb", "Invalid productData -> Dialog not opened");
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.product_unit, null);
        builder.setView(view);

        TextView tvProductName = view.findViewById(R.id.tvProductName);
        TextView etProductPrice = view.findViewById(R.id.etProductPrice);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        EditText enterPrice = view.findViewById(R.id.tvEnterPrice);
        EditText productQty = view.findViewById(R.id.etEnterQty);
        LinearLayout llCancel = view.findViewById(R.id.llClose);
        Button btnSave = view.findViewById(R.id.btnSave);
        ImageButton decreaseBtn = view.findViewById(R.id.imgItemDecreaseTab);
        ImageButton increaseBtn = view.findViewById(R.id.imgItemIncreaseTab);
        TextView qty = view.findViewById(R.id.imgItemQuantityTab);
        TextView tvProductPriceBelow = view.findViewById(R.id.tvProductPriceBelow);

        // Get current values from productData
        double unitPrice = Double.parseDouble(productData[3]);
        double currentQuantity = Double.parseDouble(productData[2]);
        double currentTotalPrice = Double.parseDouble(productData[1]);

        // Set initial values
        qty.setText(String.format(Locale.US, "%.3f", currentQuantity));
        productQty.setText(String.format(Locale.US, "%.3f", currentQuantity));
        etProductPrice.setText(String.format(Locale.US, "%.2f", currentTotalPrice));
        enterPrice.setText(String.format(Locale.US, "%.2f", currentTotalPrice));
        tvProductPriceBelow.setText("₹" + String.format(Locale.US, "%.2f", unitPrice) + " per KG");

        final double[] currentQty = {currentQuantity};

        // increase button
        increaseBtn.setOnClickListener(v -> {
            currentQty[0] += 1.000;

            String formattedQty = String.format(Locale.US, "%.3f", currentQty[0]);
            qty.setText(formattedQty);
            productQty.setText(formattedQty);

            double newPrice = currentQty[0] * unitPrice;
            etProductPrice.setText(String.format(Locale.US, "%.2f", newPrice));
            enterPrice.setText(String.format(Locale.US, "%.2f", newPrice));
        });

        // decrease button
        decreaseBtn.setOnClickListener(v -> {
            if (currentQty[0] > 1.000) {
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

        // enterPrice watcher
        enterPrice.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    double enteredAmount = Double.parseDouble(s.toString());

                    if (unitPrice > 0) {
                        currentQty[0] = enteredAmount / unitPrice;

                        String formattedQty = String.format(Locale.US, "%.3f", currentQty[0]);
                        qty.setText(formattedQty);
                        productQty.setText(formattedQty);

                        etProductPrice.setText(String.format(Locale.US, "%.2f", enteredAmount));
                    }
                } catch (Exception e) {
                    qty.setText("0.000");
                    productQty.setText("0.000");
                    etProductPrice.setText("0.00");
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
            double unitPriceFinal = unitPrice;

            if (context instanceof StartOrderActivity) {
                StartOrderActivity activity = (StartOrderActivity) context;
                HashMap<Integer, String[]> selectedProducts = activity.getSelectedProducts();

                selectedProducts.put(product.getId(),
                        new String[]{
                                product.getName(),                                // 0 -> name
                                String.format(Locale.US, "%.2f", finalPrice),     // 1 -> final price
                                String.format(Locale.US, "%.3f", enteredQty),     // 2 -> qty
                                String.format(Locale.US, "%.2f", unitPriceFinal)  // 3 -> per unit price
                        });

                Log.d("CartProductDialog", "SAVE_CLICKED -> ProductID: " + product.getId()
                        + " | Name: " + product.getName()
                        + " | Qty: " + String.format(Locale.US, "%.3f", enteredQty)
                        + " | UnitPrice: " + unitPriceFinal
                        + " | FinalPrice: " + finalPrice);

                // ✅ SharedPreferences me store karo
                SharedPreferences prefs = context.getSharedPreferences("SavedProducts", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();

                int productId = product.getId();
                String nameKey = "name_" + productId;
                String qtyKey = "qty_" + productId;
                String unitPriceKey = "unitPrice_" + productId;
                String finalPriceKey = "finalPrice_" + productId;

                String nameValue = product.getName();
                String qtyValue = String.format(Locale.US, "%.3f", enteredQty);
                String unitPriceValue = String.format(Locale.US, "%.2f", unitPriceFinal);
                String finalPriceValue = String.format(Locale.US, "%.2f", finalPrice);

                editor.putString(nameKey, nameValue);
                editor.putString(qtyKey, qtyValue);
                editor.putString(unitPriceKey, unitPriceValue);
                editor.putString(finalPriceKey, finalPriceValue);

                editor.apply(); // ✅ Save changes

                Log.d("CartProductSavePrefs",
                        "\nproduct id = " + productId +
                                "\nproduct name = " + nameValue +
                                "\nqty = " + qtyValue +
                                "\nunitPrice = " + unitPriceValue +
                                "\nfinal price = " + finalPriceValue);

                if (!activity.getSelectedProductIds().contains(product.getId())) {
                    activity.getSelectedProductIds().add(product.getId());
                    activity.getSelectedProductList().add(product);
                }

                if (activity.getCartAdapterTab() != null) {
                    activity.getCartAdapterTab().notifyDataSetChanged();
                }
                activity.updateCartSummary();
            }

            dialog.dismiss();
        });

        dialog.show();
    }


    private void updateGrandTotal() {
        double grandTotal = 0.0;
        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
            String[] v = entry.getValue();
            double qty = 0.0;
            double unit = 0.0;
            try {
                qty = Double.parseDouble(v[2]);
            } catch (Exception e) { qty = 1.0; }

            if (v.length > 3) {
                try {
                    unit = Double.parseDouble(v[3]);
                } catch (Exception e) {
                    // fallback to infer
                    try {
                        double raw = Double.parseDouble(v[1]);
                        unit = qty > 0 ? raw / qty : raw;
                    } catch (Exception ex) {
                        unit = 0.0;
                    }
                }
            } else {
                try {
                    double raw = Double.parseDouble(v[1]);
                    unit = qty > 0 ? raw / qty : raw;
                } catch (Exception e) {
                    unit = 0.0;
                }
            }

            grandTotal += unit * qty;
        }

        String formattedTotal = "₹" + String.format(Locale.US, "%.2f", grandTotal);

        Log.d("GRAND_TOTAL_DEBUG", "CartAdapterTab.updateGrandTotal -> Calculated=" + grandTotal + " | Formatted=" + formattedTotal);

        grandTotalTextView.setText(formattedTotal);
        sharedPreManager.setString("totalAmount_1" + tableId, String.valueOf(formattedTotal));
        Log.d("GRAND_TOTAL_DEBUG", "CartAdapterTab.updateGrandTotal -> grandTotalTextView now=" + grandTotalTextView.getText().toString());
    }


    @Override
    public int getItemCount() {
        return selectedProductList.size();
    }


    public void updateCartList() {
        selectedProductList.clear();
        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
            int id = entry.getKey();
            String[] data = entry.getValue();
            ProductResponse.Datum product = new ProductResponse.Datum();
            product.setId(id);
            product.setName(data[0]);
            product.setMrp((int) Double.parseDouble(data[1]));
            selectedProductList.add(product);
        }
        notifyDataSetChanged();
    }


    public static class TabViewHolder extends RecyclerView.ViewHolder {
        TextView tabName, tabPrice, productQtyTab;
        ImageButton decreaseTab, increaseTab;

        public TabViewHolder(@NonNull View itemView) {
            super(itemView);
            tabName = itemView.findViewById(R.id.tvItemTab);
            tabPrice = itemView.findViewById(R.id.tvPriceTab);
            decreaseTab = itemView.findViewById(R.id.btnItemDecreaseTab);
            increaseTab = itemView.findViewById(R.id.btnItemIncreaseTab);
            productQtyTab = itemView.findViewById(R.id.tvItemQuantityTab);
        }
    }
    public void clearCartData() {
        selectedProducts.clear();
        selectedProductList.clear();
        notifyDataSetChanged();
    }

    // 👇 Add these below
    public void setSelectedProducts(Map<Integer, String[]> selectedProducts) {
        this.selectedProducts = selectedProducts;
        notifyDataSetChanged();
    }

    public void setSelectedProductList(List<ProductResponse.Datum> selectedProductList) {
        this.selectedProductList = selectedProductList;
        notifyDataSetChanged();
    }

}