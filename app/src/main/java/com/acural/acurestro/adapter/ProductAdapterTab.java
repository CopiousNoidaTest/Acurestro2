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
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.UI.StartOrderActivity;
import com.acural.acurestro.model.ProductResponse;
import com.acural.acurestro.utils.SharedPreManager;
import com.acural.acurestro.utils.TableCartManager;
import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ProductAdapterTab extends RecyclerView.Adapter<ProductAdapterTab.TabViewHolder> {

    private List<ProductResponse.Datum> productList;
    private OnProductSelectListener onProductSelectListener;
    private Set<Integer> selectedProductIds;
    private HashMap<Integer, Integer> productColorMap;
    private Map<Integer, Map<Integer, String[]>> tableProductMap = new HashMap<>();
    private int viewType = 1; // 0 = list (no image), 1 = grid (with image)
    private SharedPreManager sharedPreManager;

    private final int[] COLORS = {
            Color.parseColor("#D0DEF9"),
            Color.parseColor("#F9EBDB"),
            Color.parseColor("#F8E2F0"),
            Color.parseColor("#D9D0FC"),
            Color.parseColor("#C6F3E6"),
            Color.parseColor("#FAE6DF")
    };

    public ProductAdapterTab(List<ProductResponse.Datum> productList,
                             OnProductSelectListener listener,
                             Set<Integer> selectedProductIds) {
        this.productList = productList;
        this.onProductSelectListener = listener;
        this.selectedProductIds = selectedProductIds;
        this.productColorMap = new HashMap<>();
    }

    public void setViewType(int viewType) {
        this.viewType = viewType;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return viewType;
    }

    @NonNull
    @Override
    public TabViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if (viewType == 0) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.view_linear, parent, false);
        } else {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_tab, parent, false);
        }
        return new TabViewHolder(view, viewType);
    }

    @Override
    public void onBindViewHolder(@NonNull TabViewHolder holder, int position) {
        Context context = holder.itemView.getContext();
        sharedPreManager = new SharedPreManager(context);
        ProductResponse.Datum datum = productList.get(position);
        int productId = datum.getId();
        String productName = datum.getName();
        double productPrice = datum.getMrp();
        String basePrice = datum.getBasePrice();

        holder.productNameTab.setText(productName);
        holder.productPriceTab.setText("₹" + productPrice);

        int tealColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.teal_700);

        if (selectedProductIds.contains(productId)) {
            holder.productNameTab.setTextColor(tealColor);
            holder.productPriceTab.setTextColor(tealColor);
        } else {
            holder.productNameTab.setTextColor(Color.BLACK);
            holder.productPriceTab.setTextColor(Color.BLACK);
        }

        // Set background color for both layouts
        if (holder.productInfoLayoutTab != null) {
            if (!productColorMap.containsKey(productId)) {
                int colorIndex = position % COLORS.length;
                productColorMap.put(productId, COLORS[colorIndex]);
            }
            int bgColor = productColorMap.get(productId);

            if (holder.productInfoLayoutTab instanceof CardView) {
                ((CardView) holder.productInfoLayoutTab).setCardBackgroundColor(bgColor);
            } else {
                holder.productInfoLayoutTab.setBackgroundColor(bgColor);
            }
        }

        // Load image only for grid view layouts
        if (viewType != 0 && holder.productImageTab != null) {
            String imageUrl = datum.getImage();
            Glide.with(holder.productImageTab.getContext())
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_placeholder)
                    .into(holder.productImageTab);
        }

        holder.itemView.setOnClickListener(v -> {
            double basePriceValue = 0.0;
            try {

            } catch (Exception e) {
                Log.e("ProductAdapterTab", "Invalid base price for " + productName + ": " + basePrice);
            }

            String unitType = (datum.getProductUnitType() != null)
                    ? datum.getProductUnitType().toString()
                    : "PIECE";

            Log.d("Product_Click",
                    "🟢 Clicked Product: " + productName +
                            " | ID: " + productId +
                            " | MRP: " + productPrice +
                            " | BasePrice: " + basePriceValue +
                            " | gst: " + datum.getGst() +
                            " | gst_type: " + datum.getGstType() +
                            " | UnitType: " + unitType
            );


            if ("WEIGHT".equalsIgnoreCase(unitType)) {
                // 🧠 For WEIGHT type, open custom dialog
                openProductDialog(
                        holder.itemView.getContext(),
                        datum,
                        onProductSelectListener,
                        selectedProductIds,
                        tealColor,
                        holder.productNameTab,
                        holder.productPriceTab
                );
            } else {
                if (!(context instanceof StartOrderActivity)) return;

                StartOrderActivity activity = (StartOrderActivity) context;
                TableCartManager tableCartManager = new TableCartManager(context);

                // Load full table cart map
                Map<Integer, Map<Integer, String[]>> tableProductMap = tableCartManager.loadTableProductMap();
                if (tableProductMap == null) tableProductMap = new HashMap<>();

                // Local selected products in current session
                HashMap<Integer, String[]> selectedProducts = activity.getSelectedProducts();

                double newQty = 1.0;
                double unitPrice = productPrice;
                double totalPrice = productPrice;

                // Increase qty if product already exists in session map
                if (selectedProducts.containsKey(productId)) {
                    String[] existing = selectedProducts.get(productId);
                    try {
                        newQty = Double.parseDouble(existing[2]) + 1.0;
                        unitPrice = Double.parseDouble(existing[3]);
                        totalPrice = unitPrice * newQty;
                    } catch (Exception e) {
                        newQty = 1.0;
                        totalPrice = productPrice;
                    }
                }

                boolean isTableBooking = sharedPreManager.getBoolean("tableBookingFirst");
                int tableId = sharedPreManager.getInt("tableBookingId");

                // Update session selectedProducts
                selectedProducts.put(productId, new String[]{
                        productName,
                        String.format(Locale.US, "%.2f", totalPrice),
                        String.format(Locale.US, "%.3f", newQty),
                        String.format(Locale.US, "%.2f", unitPrice),
                        String.format(Locale.US, "%.2f", basePriceValue)
                });

                if (!activity.getSelectedProductIds().contains(productId))
                    activity.getSelectedProductIds().add(productId);

                // Update selectedProductList properly
                ProductResponse.Datum existingItem = null;
                for (ProductResponse.Datum item : activity.getSelectedProductList()) {
                    if (item.getId() == productId) {
                        existingItem = item;
                        break;
                    }
                }

                if (existingItem != null) {
                    existingItem.setOutlet_selling_price(unitPrice);
                } else {
                    datum.setOutlet_selling_price(unitPrice);
                    datum.setName(productName);
                    activity.getSelectedProductList().add(datum);
                }

                activity.updateCartSummary();

                // Save/update table cart in SharedPreferences if table booking
                if (isTableBooking && tableId > 0) {
                    Map<Integer, String[]> tableProducts = tableProductMap.get(tableId);
                    if (tableProducts == null) tableProducts = new HashMap<>();

                    tableProducts.put(productId, new String[]{
                            productName,
                            String.format(Locale.US, "%.2f", totalPrice),
                            String.format(Locale.US, "%.3f", newQty),
                            String.format(Locale.US, "%.2f", unitPrice),
                            String.format(Locale.US, "%.2f", basePriceValue)
                    });

                    tableProductMap.put(tableId, tableProducts);
                    tableCartManager.saveTableProductMap(tableProductMap);

                    Log.d("TABLE_CART", "Table " + tableId + " updated with product " + productName);
                }

                // Update RecyclerView
                if (activity.getCartAdapterTab() != null) {
                    activity.getCartAdapterTab().setSelectedProducts(selectedProducts);
                    activity.getCartAdapterTab().setSelectedProductList(activity.getSelectedProductList());
                    activity.getCartAdapterTab().notifyDataSetChanged();
                }
            }
        });


    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class TabViewHolder extends RecyclerView.ViewHolder {
        TextView productNameTab, productPriceTab;
        ImageView productImageTab;
        View productInfoLayoutTab;

        public TabViewHolder(@NonNull View itemView, int viewType) {
            super(itemView);
            productNameTab = itemView.findViewById(R.id.tvProductNameTab);
            productPriceTab = itemView.findViewById(R.id.tvProductPriceTab);
            productInfoLayoutTab = itemView.findViewById(R.id.productInfoLayoutTab);

            if (viewType == 0) {
                productImageTab = null;
            } else {
                productImageTab = itemView.findViewById(R.id.productImageTab);
            }
        }
    }

    public interface OnProductSelectListener {
        void onProductSelected(int productId, String productName, double price);
    }

    private void openProductDialog(Context context,
                                   ProductResponse.Datum product,
                                   OnProductSelectListener listener,
                                   Set<Integer> selectedProductIds,
                                   int tealColor,
                                   TextView tvName,
                                   TextView tvPrice) {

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
                                String.format(Locale.US, "%.2f", unitPriceFinal),
                                String.format(Locale.US, "%.2f", Double.parseDouble(product.getBasePrice())) // 4 -> base price ✅
                        });

                Log.d("ProductDialog", "SAVE_CLICKED -> ProductID: " + product.getId()
                        + " | Name: " + product.getName()
                        + " | Qty: " + String.format(Locale.US, "%.3f", enteredQty)
                        + " | UnitPrice: " + unitPriceFinal
                        + " | FinalPrice: " + finalPrice
                        + " | BasePrice: " + product.getBasePrice()
                );

                // ✅ Step 1: SharedPreferences me store karo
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

                // ✅ Pretty Log Print
                Log.d("ProductSavePrefs",
                        "\nproduct id = " + productId +
                                "\nproduct name = " + nameValue +
                                "\nqty = " + qtyValue +
                                "\nunitPrice = " + unitPriceValue +
                                "\nfinal price = " + finalPriceValue
                );

                if (!activity.getSelectedProductIds().contains(product.getId())) {
                    activity.getSelectedProductIds().add(product.getId());
                    activity.getSelectedProductList().add(product);
                }

                if (activity.getCartAdapterTab() != null) {
                    activity.getCartAdapterTab().notifyDataSetChanged();
                }
                activity.updateCartSummary();
            }

            // ✅ Add product ID to selected set for UI update
            if (!selectedProductIds.contains(product.getId())) {
                selectedProductIds.add(product.getId());
            }


            // ✅ Update color directly (no full rebind)
            tvName.setTextColor(ContextCompat.getColor(context, R.color.teal_700));
            tvPrice.setTextColor(ContextCompat.getColor(context, R.color.teal_700));

            // ✅ Soft scale animation only
            View root = ((ViewGroup) tvName.getParent());
            if (root != null) animateCardSelection(root);


            dialog.dismiss();
        });


        dialog.show();
    }


    public int getPositionById(int id) {
        for (int i = 0; i < productList.size(); i++) {
            if (productList.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }
    private void animateCardSelection(View view) {
        view.animate()
                .scaleX(1.05f)
                .scaleY(1.05f)
                .setDuration(150)
                .withEndAction(() -> {
                    view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(150)
                            .start();
                })
                .start();
    }
    private void syncSelectedLists(StartOrderActivity activity,
                                   ProductResponse.Datum datum,
                                   int productId,
                                   String productName,
                                   double unitPrice) {

        if (!activity.getSelectedProductIds().contains(productId)) {
            activity.getSelectedProductIds().add(productId);
        }

        boolean exists = false;
        for (ProductResponse.Datum d : activity.getSelectedProductList()) {
            if (d.getId() == productId) {
                exists = true;
                break;
            }
        }

        if (!exists) {
            ProductResponse.Datum item = new ProductResponse.Datum();
            item.setId(productId);
            item.setName(productName);
            item.setOutlet_selling_price(unitPrice);
            activity.getSelectedProductList().add(item);
        }
    }

    private String format2(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private String format3(double value) {
        return String.format(Locale.US, "%.3f", value);
    }


}