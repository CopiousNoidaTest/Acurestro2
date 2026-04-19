package com.acural.acurestro.adapter;

import static android.content.Context.MODE_PRIVATE;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.UI.ReciptActivity;
import com.acural.acurestro.UI.StartOrderActivity;
import com.acural.acurestro.model.Product;
import com.acural.acurestro.model.TableResponseNew;
import com.acural.acurestro.utils.SharedPreManager;

import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewTableAdapterDetail extends RecyclerView.Adapter<NewTableAdapterDetail.NewTableDetailViewHolder> {


    // ⏱️ Handler for live table time refresh
    private android.os.Handler timerHandler =
            new android.os.Handler(android.os.Looper.getMainLooper());

    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            notifyDataSetChanged(); // 🔁 refresh all table times
            timerHandler.postDelayed(this, 60000); // every 1 minute
        }
    };


    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_TOKEN_NO = "USER_TOKEN_ID";
    private static final String TEMP_PREFS = "TempOrderPrefs";
    private static final String KEY_TEMP_USED = "TEMP_ORDER_USED";

    private static final String KEY_TEMP_CODE = "TEMP_ORDER_CODE";
    public  static String orderNumberGloble,typeTable;
    private Context context;
    private SharedPreManager sharedPreManager;
    private List<Integer> tableIds; // just ids ka list aayega

    // 🔥 Map to store products per table
    private Map<Integer, List<Product>> tableProductsMap = new HashMap<>();

    // 👉 NEW: API table list store
    private List<TableResponseNew.Table> apiTables = new ArrayList<>();
    List<TableResponseNew.Table> ongoingTables;
    Map<String, Integer> addFreeTableList;

    boolean isTableBooking1 = false;
    public interface OnOrderCompleteListener {
        void onOrderCompleted(int tableId);
    }

    private OnOrderCompleteListener orderCompleteListener;

    public void setOnOrderCompleteListener(OnOrderCompleteListener listener) {
        this.orderCompleteListener = listener;
    }


    // ORIGINAL constructor (not removed)
    public NewTableAdapterDetail(Context context, List<Integer> tableIds) {
        this.context = context;
        this.tableIds = tableIds;
    }

    // NEW constructor (only added)
    public NewTableAdapterDetail(Context context, List<TableResponseNew.Table> tables, boolean isApiMode) {
        this.context = context;

        this.apiTables = tables;  // store API tables

        this.tableIds = new ArrayList<>();
        for (TableResponseNew.Table t : tables) {
            this.tableIds.add(t.getId());
        }
        timerHandler.post(timerRunnable);
    }


    @NonNull
    @Override
    public NewTableDetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_table_detail, parent, false);
        return new NewTableDetailViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewTableDetailViewHolder holder, int position) {
        sharedPreManager = new SharedPreManager(context);
        int tableId = tableIds.get(position);

        // 🌟 Find API table object
        TableResponseNew.Table apiTable = apiTables.stream().filter(t -> t.getId() == tableId).findFirst().orElse(null);

        // ================= MERGED / STATUS UI =================
        if (apiTable != null && apiTable.getStatus() != null) {

            String status = apiTable.getStatus().toLowerCase();

            if (status.equals("merge")) {

                // 🔥 MERGED TABLE UI
                holder.ongoing.setBackgroundResource(
                        R.color.purple
                );

                typeTable = "MERGED";

            } else if (status.equals("ongoing") || status.equals("reserved")|| status.equals("joined")) {


                // 🔥 NORMAL ONGOING UI
                holder.ongoing.setBackgroundResource(R.color.payment_color_3);
                holder.itemView.setBackgroundResource(R.drawable.bg_card);
                typeTable = "ONGOING";

            } else {

                // FREE or others
                holder.itemView.setBackgroundResource(
                        R.drawable.bg_card
                );
                typeTable = "FREE";
            }
        }


        SharedPreferences prefs = context.getSharedPreferences("TableSelection", MODE_PRIVATE);
        SharedPreferences prefss = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // 👤 Cashier Name
        String userName = prefss.getString(KEY_USER_NAME, "Unknown");
        holder.cashierName.setText(userName);

        // 🪑 Table Name
        String tableNameLocal = prefs.getString("TABLE_NAME_" + tableId, "Unknown");

        if (apiTable != null) {
            holder.tableName.setText(apiTable.getTableName());
        } else {
            holder.tableName.setText(tableNameLocal);
        }

        // 🔢 Order No
        String orderNo = prefs.getString("ORDER_NO_" + tableId, "--");
        String shortOrderNo = orderNo;
        if (orderNo != null && orderNo.length() > 2) {
            shortOrderNo = orderNo.substring(orderNo.length() - 2);
        }
        holder.orderNo.setText("#" + shortOrderNo);
        // ⏱️ LIVE TABLE TIME (from booking till now)
        long startTime = sharedPreManager.getLong(
                "tableStartTime_" + tableId,
                0
        );

        if (startTime > 0) {
            holder.tableTime.setText(getElapsedTime(startTime));
        } else {
            holder.tableTime.setText("0 min");
        }




        // ⬇️ Products (OLD logic untouched)
        List<Product> productList = new ArrayList<>();
        Map<String, ?> allPrefs = prefs.getAll();
        for (String key : allPrefs.keySet()) {
            if (key.startsWith("TABLE_" + tableId + "_PRODUCT_") && key.endsWith("_NAME")) {
                String productIdStr = key.replace("TABLE_" + tableId + "_PRODUCT_", "").replace("_NAME", "");
                int productId = Integer.parseInt(productIdStr);
                String name = prefs.getString(key, "Unknown");
                double qty = Double.parseDouble(prefs.getString("TABLE_" + tableId + "_PRODUCT_" + productId + "_QTY", "0"));
                //double price = Double.parseDouble(prefs.getString("TABLE_" + tableId + "_PRODUCT_" + productId + "_PRICE", "0"));
                double price = 0.0;
                String priceStr = prefs.getString("TABLE_" + tableId + "_PRODUCT_" + productId + "_PRICE", "0");
                try {
                    price = Double.parseDouble(priceStr);
                } catch (Exception e) {
                    Log.e("PRICE_ERROR", "Invalid price: " + priceStr);
                }


                double rate = Double.parseDouble(prefs.getString("TABLE_" + tableId + "_PRODUCT_" + productId + "_RATE", "0"));

                productList.add(new Product(productId, name, qty, price, rate));
            }
        }
        tableProductsMap.put(tableId, productList);

        String roundedAmt = sharedPreManager.getString("totalAmount_" + tableId);
        String roundedAmt1 = sharedPreManager.getString("totalAmount_1" + tableId);
        String roundedAmt12 = sharedPreManager.getString("Amt" + tableId);
        String directAmt12 = sharedPreManager.getString("directAmt12" + tableId);
        boolean isTableBooking = sharedPreManager.getBoolean("tableBookingFirstAmount");
        boolean directTable = sharedPreManager.getBoolean("directTable");
        isTableBooking1 = sharedPreManager.getBoolean("tableBookingFirstAmount1");

        if (isTableBooking1 && isTableBooking) {
            holder.tableAmt.setText(roundedAmt1);

        } else if (directTable && directAmt12 != null && directAmt12.equals(directAmt12)) {
            holder.tableAmt.setText(roundedAmt12);

        } else {
            holder.tableAmt.setText(roundedAmt);
        }



      /*  holder.completeOrder.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            int currentTableId = tableIds.get(currentPos);qq

            // --------------- 🔥 API CALL TO FREE TABLE -------------------
            SharedPreferences prefAuth = context.getSharedPreferences("AppPrefs", MODE_PRIVATE);
            String token = prefAuth.getString("USER_TOKEN_ID", null);

            if (token != null) {
                RetrofitClient.getApiService()
                        .setTableFree("Bearer " + token, currentTableId)
                        .enqueue(new Callback<CompleteTableResponse>() {
                            @Override
                            public void onResponse(Call<CompleteTableResponse> call, Response<CompleteTableResponse> response) {
                                Log.d("FREE_TABLE", "API success for Table: " + currentTableId);
                            }

                            @Override
                            public void onFailure(Call<CompleteTableResponse> call, Throwable t) {
                                Log.e("FREE_TABLE", "API Failed: " + t.getMessage());
                            }
                        });
            }
            // -------------------------------------------------------------


            // 🔥 REMOVE LOCAL TABLE DATA (NO CHANGE)
            SharedPreferences.Editor editor = prefs.edit();
            editor.remove("TABLE_SELECTED_" + currentTableId);
            editor.remove("TABLE_NAME_" + currentTableId);
            editor.remove("ORDER_NO_" + currentTableId);
            editor.remove("ROUNDED_AMT_" + currentTableId);
            editor.remove("TABLE_START_TIME_" + currentTableId);
            editor.apply();

            Toast.makeText(context, "Order Completed ✅", Toast.LENGTH_SHORT).show();

            tableIds.remove(currentPos);
            notifyItemRemoved(currentPos);

            if (orderCompleteListener != null) {
                orderCompleteListener.onOrderCompleted(currentTableId);
            }
        });*/

        holder.changeTable.setOnClickListener(view -> {

            SharedPreferences prefs1 =
                    context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String tokenID = prefs1.getString(KEY_USER_TOKEN_NO, null);

            if (tokenID == null) {
                Toast.makeText(context, "Token missing!", Toast.LENGTH_SHORT).show();
                return;
            }

            String authHeader = "Bearer " + tokenID;

            RetrofitClient.getApiService()
                    .getTableData(authHeader)
                    .enqueue(new Callback<TableResponseNew>() {
                        @Override
                        public void onResponse(Call<TableResponseNew> call,
                                               Response<TableResponseNew> response) {

                            if (response.isSuccessful() && response.body() != null) {

                                addFreeTableList = new HashMap<>();
                                List<TableResponseNew.Table> allTables = response.body().getTables();
                                changeTableMethods(tableId, allTables);
                            }
                        }

                        @Override
                        public void onFailure(Call<TableResponseNew> call,
                                              Throwable t) {
                            Toast.makeText(context,
                                    "API Error", Toast.LENGTH_SHORT).show();
                        }
                    });
        });


        holder.addItems.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            int currentTableId = tableIds.get(currentPos);
            Log.d("ADD_ITEMS_FLOW", "✅ Clicked on AddItems | tableId=" + currentTableId);

            SharedPreferences pref = context.getSharedPreferences("TableSelection", Context.MODE_PRIVATE);
            pref.edit().putBoolean("FROM_ADD_ITEMS_NEW_TABLE", true).apply();

            List<Product> products = getTableProductsFromPrefs(currentTableId, prefs);
            Log.d("ADD_ITEMS_FLOW", "Products found for table " + currentTableId + " = "
                    + (products != null ? products.size() : 0));

            Intent intent = new Intent(context, StartOrderActivity.class);
            String roundAmt = sharedPreManager.getString("totalAmount_" + tableId);
            // Old values fetch karlo
            String oldOrderNo = prefs.getString("ORDER_NO_" + currentTableId, "--");
            String oldRoundedAmt = prefs.getString("ROUNDED_AMT_" + currentTableId, "--");

            Log.d("ADD_ITEMS_FLOW", "OldOrderNo=" + oldOrderNo + " | OldRoundedAmt=" + oldRoundedAmt);

            // Pass to StartOrder (jo aage ReciptActivity ko pass karega)
            intent.putExtra("TABLE_ID", currentTableId);
            intent.putExtra("FROM_TABLE", true);
            intent.putExtra("OLD_ORDER_NO", oldOrderNo);
            intent.putExtra("OLD_ROUNDED_AMT", oldRoundedAmt);

            Log.d("ADD_ITEMS_FLOW", "OldOrderNo=" + oldOrderNo + " | OldRoundedAmt=" + oldRoundedAmt);
            if (products != null && !products.isEmpty()) {
                ArrayList<Integer> productIds = new ArrayList<>();
                ArrayList<String> productNames = new ArrayList<>();
                ArrayList<Double> productQtys = new ArrayList<>();
                ArrayList<Double> productPrice = new ArrayList<>();
                ArrayList<Double> productRate = new ArrayList<>();

                for (Product p : products) {
                    productIds.add(p.getId());
                    productNames.add(p.getName());
                    productQtys.add(p.getQty());
                    productPrice.add(p.getPrice());
                    productRate.add(p.getRate());
                }

                Log.d("ADD_ITEMS_FLOW", "Passing products to StartOrderActivity. Size=" + productIds.size());

                intent.putExtra("FROM_ADD_ITEMS", true);
                intent.putIntegerArrayListExtra("PRODUCT_IDS", productIds);
                intent.putStringArrayListExtra("PRODUCT_NAMES", productNames);
                intent.putExtra("PRODUCT_QTYS", productQtys);
                intent.putExtra("PRODUCT_PRICE", productPrice);
                intent.putExtra("PRODUCT_RATE", productRate);
                intent.putExtra("SELECTED_TABLE_ID", currentTableId);
                intent.putExtra("directAmt", roundAmt);
                intent.putExtra("directAmt12", roundedAmt12);
                sharedPreManager.setInt("tableBookingId", currentTableId);
                sharedPreManager.setBoolean("tableBookingFirst", true);
                sharedPreManager.setBoolean("tableBookingFirstAmount", true);

                //?//gk,eojgep foj

            } else {
                Log.d("ADD_ITEMS_FLOW", "No products found for this table in prefs.");
            }

            Log.d("ADD_ITEMS_FLOW", "➡️ Starting StartOrderActivity from NewTableAdapterDetail");
            context.startActivity(intent);
        });


        // 🖨 PRINT BILL
        holder.printBill.setOnClickListener(v -> {

            int currentPos = holder.getAdapterPosition();
            int currentTableId = tableIds.get(currentPos);

            SharedPreferences pref = context.getSharedPreferences("TableSelection", MODE_PRIVATE);
            String tName = pref.getString("TABLE_NAME_" + currentTableId, "--");
            String oNo = pref.getString("ORDER_NO_" + currentTableId, "--");
            String rAmt = pref.getString("ROUNDED_AMT_" + currentTableId, "--");

            rAmt = sharedPreManager.getString("totalAmount_" + tableId);
            List<Product> products = getTableProductsFromPrefs(currentTableId, pref);

            Map<Integer, String[]> selectedProducts = new HashMap<>();
            for (Product p : products) {
                selectedProducts.put(p.getId(), new String[]{
                        p.getName(),
                        String.valueOf(p.getPrice()),
                        String.valueOf(p.getQty()),
                        String.valueOf(p.getRate())
                });
            }

            Intent intent = new Intent(context, ReciptActivity.class);
            intent.putExtra("SELECTED_TABLE_ID", currentTableId);
            intent.putExtra("SELECTED_TABLE_NAME", tName);
            intent.putExtra("ORDER_NO", oNo);
            intent.putExtra("ROUNDED_AMT", rAmt);
            intent.putExtra("selectedProducts", (Serializable) selectedProducts);
            intent.putExtra("FROM_TABLE_PRINT", true);
            intent.putExtra("paymentMethod", "Cash");
            intent.putExtra("checkoutTotal", rAmt);
            intent.putExtra("tableStatus", true);
            //intent.putExtra("pending", "Pending");
            sharedPreManager.setInt("tableBookingId", currentTableId);
            sharedPreManager.setBoolean("tableBookingFirst", true);
            sharedPreManager.setBoolean("tableBookingFirstAmount", true);
            SharedPreferences tempPrefs1 = context.getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
            boolean tableOrderStatus = sharedPreManager.getBoolean("tableOrderStatus");
            if (tableOrderStatus){
                sharedPreManager.setBoolean("tableOrderStatus", true);

                tempPrefs1.edit()
                        .putBoolean(KEY_TEMP_USED, true)
                        .apply();
            }else {
                sharedPreManager.setBoolean("tableOrderStatus", false);
                tempPrefs1.edit()
                        .putBoolean(KEY_TEMP_USED, false)
                        .apply();
            }

           // sharedPreManager.setString("tableIdStore", String.valueOf(currentTableId));
            context.startActivity(intent);
            SharedPreferences tempPrefs = context.getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);

          /*  tempPrefs.edit()
                    .putBoolean(KEY_TEMP_USED, true)
                   // .remove("TEMP_ORDER_NO")
                    .apply();*/

        });

    }

    private void changeTableMethods(int tableId,
                                    List<TableResponseNew.Table> apiTable) {

        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_custom);
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT)
            );
        }

        Button submitBtn = dialog.findViewById(R.id.submitBtn);
        ImageView btnNo = dialog.findViewById(R.id.dismis);
        EditText editText = dialog.findViewById(R.id.editText);
        Spinner spinnerToTable = dialog.findViewById(R.id.spinnerToTable);

        List<TableResponseNew.Table> spinnerTables = new ArrayList<>();
        List<String> spinnerNames = new ArrayList<>();

        for (TableResponseNew.Table table : apiTable) {
            String st = table.getStatus() != null ? table.getStatus().toLowerCase() : "free";
            if (table.getId() == tableId) {
                // 🔹 Current table → EditText only
                editText.setText(table.getTableName());
                editText.setEnabled(false);
            } else {
                // 🔹 ALL OTHER tables → Spinner
               if(st.equals("free")){
                   spinnerTables.add(table);
                   spinnerNames.add(table.getTableName());
               }
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context,
                R.layout.spinner_item,
                spinnerNames
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerToTable.setAdapter(adapter);

        submitBtn.setOnClickListener(v -> {

            int pos = spinnerToTable.getSelectedItemPosition();
            TableResponseNew.Table selectedTable =
                    spinnerTables.get(pos);

            Log.d("CHANGE_TABLE",
                    "FROM: " + tableId +
                            " TO: " + selectedTable.getId());
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String tokenID = prefs.getString(KEY_USER_TOKEN_NO, null);
            Map<String, Object> body = new HashMap<>();
            body.put("from_table_id", tableId);
            body.put("to_table_id", selectedTable.getId());

            Log.d("TAG", "changeTableMethods: thisi si "+"Bearer " +tokenID);
            ApiInterface api = RetrofitClient.getApiService();
            api.getChangetTable("Bearer " +tokenID, body)
                            .enqueue(new Callback<ResponseBody>() {
                                @Override
                                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {

                                    try {
                                        if (response.isSuccessful() && response.body() != null) {

                                            // ✅ Correct way to read JSON
                                            String jsonString = response.body().string();
                                            JSONObject jsonObject1 = new JSONObject(jsonString);

                                            // ✅ status is STRING, not boolean
                                            String status = jsonObject1.getString("status");
                                            String msg = jsonObject1.getString("message");

                                            if (status.equalsIgnoreCase("success")) {

                                                JSONObject dataObject = jsonObject1.getJSONObject("data");

                                                int id = dataObject.getInt("id");
                                                int tableId = dataObject.getInt("table_id");

                                                Log.d("API", "Order ID: " + id);
                                                Log.d("API", "Table ID: " + tableId);

                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                                            }

                                        } else {
                                            Log.d("TAG", "API not successful");
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }

                                }

                                @Override
                                public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                                    Log.d("TAG", "onFailure: this is failed api ");
                                }
                            });

            dialog.dismiss();
        });

        btnNo.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }



    private List<Product> getTableProductsFromPrefs(int tableId, SharedPreferences prefs) {
        List<Product> productList = new ArrayList<>();

        try {
            Map<String, ?> allPrefs = prefs.getAll();
            for (String key : allPrefs.keySet()) {
                if (key.startsWith("TABLE_" + tableId + "_PRODUCT_") && key.endsWith("_NAME")) {
                    String productIdStr = key.replace("TABLE_" + tableId + "_PRODUCT_", "").replace("_NAME", "");
                    int productId = Integer.parseInt(productIdStr);

                    String name = prefs.getString(key, "Unknown");
                    double qty = Double.parseDouble(prefs.getString("TABLE_" + tableId + "_PRODUCT_" + productId + "_QTY", "0"));
                    double price = Double.parseDouble(prefs.getString("TABLE_" + tableId + "_PRODUCT_" + productId + "_PRICE", "0"));
                    double rate = Double.parseDouble(prefs.getString("TABLE_" + tableId + "_PRODUCT_" + productId + "_RATE", "0"));
                    productList.add(new Product(productId, name, qty, price, rate));
                }
            }
        } catch (Exception e) {
            Log.e("TABLE_PRODUCTS", "Error: " + e.getMessage());
        }

        return productList;
    }


    @Override
    public int getItemCount() {
        return (tableIds != null) ? tableIds.size() : 0;
    }

    public static class NewTableDetailViewHolder extends RecyclerView.ViewHolder {

        TextView cashierName, tableName, orderNo, tableTime, tableAmt;
        ImageButton completeOrder, addItems, printBill, changeTable;
        LinearLayout ongoing;

        public NewTableDetailViewHolder(@NonNull View itemView) {
            super(itemView);

            cashierName = itemView.findViewById(R.id.tvCashierNameTable);
            tableName = itemView.findViewById(R.id.tvTableNameTable);
            orderNo = itemView.findViewById(R.id.tvOrderNoTable);
            tableTime = itemView.findViewById(R.id.tvTableTimeTable);
            tableAmt = itemView.findViewById(R.id.tvAmountTable);
           //completeOrder = itemView.findViewById(R.id.imgCompleteOrder);
            addItems = itemView.findViewById(R.id.imgAddItems);
            printBill = itemView.findViewById(R.id.imgPrintBill);
            changeTable = itemView.findViewById(R.id.changeTable);
            ongoing = itemView.findViewById(R.id.ongoing);
        }
    }

    private String getElapsedTime(long startTimeMillis) {
        long diff = System.currentTimeMillis() - startTimeMillis;

        long minutes = diff / (1000 * 60);
        long hours = minutes / 60;
        minutes = minutes % 60;

        if (hours > 0) {
            return hours + " hr " + minutes + " min";
        } else {
            return minutes + " min";
        }
    }


    public void stopTimer() {
        timerHandler.removeCallbacks(timerRunnable);
    }

}
