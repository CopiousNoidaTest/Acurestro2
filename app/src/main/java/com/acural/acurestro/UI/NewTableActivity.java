    package com.acural.acurestro.UI;

    import android.app.Dialog;
    import android.content.Context;
    import android.content.Intent;
    import android.content.SharedPreferences;
    import android.graphics.Color;
    import android.graphics.drawable.ColorDrawable;
    import android.os.Bundle;
    import android.util.DisplayMetrics;
    import android.util.Log;
    import android.view.View;
    import android.widget.AdapterView;
    import android.widget.ArrayAdapter;
    import android.widget.ImageView;
    import android.widget.LinearLayout;
    import android.widget.ProgressBar;
    import android.widget.Spinner;
    import android.widget.TextView;
    import android.widget.Toast;

    import androidx.appcompat.app.AppCompatActivity;
    import androidx.core.graphics.Insets;
    import androidx.core.view.ViewCompat;
    import androidx.core.view.WindowInsetsCompat;
    import androidx.recyclerview.widget.GridLayoutManager;
    import androidx.recyclerview.widget.RecyclerView;

    import com.acural.acurestro.Api.ApiInterface;
    import com.acural.acurestro.Api.RetrofitClient;
    import com.acural.acurestro.R;
    import com.acural.acurestro.adapter.NewTableAdapter;
    import com.acural.acurestro.adapter.NewTableAdapterDetail;
    import com.acural.acurestro.model.TableResponseNew;
    import com.acural.acurestro.utils.SessionManager;
    import com.acural.acurestro.utils.SharedPreManager;
    import com.google.android.material.button.MaterialButton;

    import org.json.JSONObject;

    import java.text.SimpleDateFormat;
    import java.util.ArrayList;
    import java.util.Date;
    import java.util.HashMap;
    import java.util.List;
    import java.util.Locale;
    import java.util.Map;

    import okhttp3.ResponseBody;
    import retrofit2.Call;
    import retrofit2.Callback;
    import retrofit2.Response;

    public class NewTableActivity extends AppCompatActivity {

        TextView totalTable, freeTable, occupiedTable;
        private static final String PREFS_NAME = "AppPrefs";
        private static final String KEY_USER_ID = "USER_ID";
        private static final String KEY_USER_TOKEN_NO = "USER_TOKEN_ID";
        private static final String KEY_SELECTED_TABLE_ID = "SELECTED_TABLE_ID";
        private static final String KEY_SELECTED_TABLE_NAME = "SELECTED_TABLE_NAME";
        private RecyclerView newTable, newTableRight;
        private List<TableResponseNew.Table> tableList;
        private NewTableAdapter adapter;
        private NewTableAdapterDetail detailAdapter;
        boolean isTablet = false;
        String currentDateTime;
        LinearLayout openFreeTable;
        //List<String>  addFreeTableList;
        Map<String, Integer> addFreeTableList;
        String tokenID;
        String userId;
        SharedPreferences prefs1;
        String currentUserId;

        ProgressBar progressBar;
        private SharedPreManager sharedPreManager;
    //    List<TableResponseNew.Table.MergedTable> tableListMerage;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);

            prefs1 = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            currentUserId = String.valueOf(prefs1.getInt(KEY_USER_ID, -1));

            setContentView(R.layout.activity_new_table);

            DisplayMetrics dm = getResources().getDisplayMetrics();
            float widthDp = dm.widthPixels / dm.density;
            float heightDp = dm.heightPixels / dm.density;
            float smallest = Math.min(widthDp, heightDp);

            Log.d("SW_CHECK", "widthDp=" + widthDp + " heightDp=" + heightDp + " smallestDp=" + smallest);
            LinearLayout mainContent1 = findViewById(R.id.main1);
            if (mainContent1 != null) {
                ViewCompat.setOnApplyWindowInsetsListener(mainContent1, (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                });
            }
            newTable = findViewById(R.id.rvNewTable);
            newTableRight = findViewById(R.id.rvNewTableRight);
            openFreeTable = findViewById(R.id.openFreeTable);
            totalTable = findViewById(R.id.tvTotalTableCount);
            freeTable = findViewById(R.id.tvFreeTableCount);
            occupiedTable = findViewById(R.id.tvOccupiedTableCount);
            progressBar=findViewById(R.id.progressBar);
            sharedPreManager = new SharedPreManager(this);


            androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            currentDateTime =  new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
            isTablet = (newTableRight != null);

            // Back arrow click
            toolbar.setNavigationOnClickListener(v -> finish());
            newTable.setLayoutManager(new GridLayoutManager(this,2));

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            tokenID = prefs.getString(KEY_USER_TOKEN_NO, null);
            SessionManager sessionManager = new SessionManager(this);
            userId = sessionManager.getUserId();
            if (tokenID == null) {
                Toast.makeText(this, "Token missing!", Toast.LENGTH_SHORT).show();
                return;
            }
            String totalAmount = getIntent().getStringExtra("mukesh");

            String authHeader = "Bearer " + tokenID;
            loadTables(authHeader);

            openFreeTable.setOnClickListener(view -> {
                openListDialog(this, addFreeTableList);

            });
        }


        private void loadTables(String authHeader) {

            progressBar.setVisibility(View.VISIBLE);

            Call<TableResponseNew> call = RetrofitClient.getApiService().getTableData(authHeader);
            call.enqueue(new Callback<TableResponseNew>() {
                @Override
                public void onResponse(Call<TableResponseNew> call, Response<TableResponseNew> response) {

                    progressBar.setVisibility(View.GONE);

                    if (!response.isSuccessful() || response.body() == null) {
                        Toast.makeText(NewTableActivity.this, "Failed to load tables", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<TableResponseNew.Table> tableList = response.body().getTables();
                  //  tableListMerage = response.body().getTablesMerge();

                    // ----------- TABLE COUNTS -----------
                    int total = tableList.size();
                    int occupied = 0;
                    int free = 0;
                    addFreeTableList = new HashMap<>();
                    for (TableResponseNew.Table tb : tableList) {
                        String st = tb.getStatus() != null ? tb.getStatus().toLowerCase() : "free";

                        if (st.equals("ongoing") || st.equals("reserved")|| st.equals("merged")|| st.equals("joined")) {
                            occupied++;
                        } else {
                            free++;
                        }
                        if (st.equals("free")){
                            addFreeTableList.put(tb.getTableName(), tb.getId());

                        }
                    }

                    totalTable.setText(String.valueOf(total));
                    freeTable.setText(String.valueOf(free));
                    occupiedTable.setText(String.valueOf(occupied));

                    adapter = new NewTableAdapter(tableList, table -> {

                        String status = table.getStatus() != null ? table.getStatus().toLowerCase() : "free";

                        // =================== PHONE FLOW ===================
    //                    if (!isTablet) {
    //
    //                        // ⭐⭐ IMPORTANT FIX → Flag set karna hai
    //                        SharedPreferences prefPhone = getSharedPreferences("TableSelection", MODE_PRIVATE);
    //                        prefPhone.edit()
    //                                .putBoolean("FROM_NEW_TABLE", true)
    //                                .apply();
    //
    //                        if (status.equals("ongoing") || status.equals("reserved")) {
    //
    //                            Intent i = new Intent(NewTableActivity.this, NewTableDetailActivity.class);
    //                            i.putExtra("SELECTED_TABLE_ID", table.getId());
    //                            startActivity(i);
    //
    //                        } else {
    //
    //                            SharedPreferences prefs = getSharedPreferences("TableSelection", MODE_PRIVATE);
    //                            prefs.edit()
    //                                    .putString("SELECTED_TABLE_ID", String.valueOf(table.getId()))
    //                                    .putString("SELECTED_TABLE_NAME", table.getTableName())
    //                                    .putBoolean("FROM_NEW_TABLE", true)
    //                                    .apply();
    //
    //
    //                            Intent i = new Intent(NewTableActivity.this, StartOrderActivity.class);
    //                            i.putExtra("SELECTED_TABLE_ID", table.getId());
    //                            i.putExtra("SELECTED_TABLE_NAME", table.getTableName());
    //                            i.putExtra("IS_PHONE_TABLE_FLOW", true);
    //                            startActivity(i);
    ////                            sharedPreManager.setBoolean("tableBooking", true);
    ////                            sharedPreManager.setInt("tableBookingId", table.getId());
    ////                            sharedPreManager.setString("tableTime_" + table.getId(), currentDateTime);
    //
    //                            long bookingStartTime = System.currentTimeMillis();
    //
    //                            sharedPreManager.setBoolean("tableBooking", true);
    //                            sharedPreManager.setInt("tableBookingId", table.getId());
    //
    //                            sharedPreManager.setLong(
    //                                    "tableStartTime_" + table.getId(),
    //                                    bookingStartTime
    //                            );
    //
    //                        }
    //                        return;
    //                    }



                        if (!isTablet) {

                            // ⭐⭐ IMPORTANT FIX → Flag set karna hai
                            SharedPreferences prefPhone = getSharedPreferences("TableSelection", MODE_PRIVATE);
                            prefPhone.edit()
                                    .putBoolean("FROM_NEW_TABLE", true)
                                    .apply();

                            if (status.equals("ongoing") || status.equals("reserved")) {

                                // ✅ ONLY ADD THIS LOGIC (nothing removed)
                                if (table.getUsers() != null && table.getUsers().equals(currentUserId)) {

                                    Intent i = new Intent(NewTableActivity.this, NewTableDetailActivity.class);
                                    i.putExtra("SELECTED_TABLE_ID", table.getId());
                                    startActivity(i);

                                } else {
                                    Toast.makeText(
                                            NewTableActivity.this,
                                            "This table is booked by another user",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }

                            } else {

                                SharedPreferences prefs = getSharedPreferences("TableSelection", MODE_PRIVATE);
                                prefs.edit()
                                        .putString("SELECTED_TABLE_ID", String.valueOf(table.getId()))
                                        .putString("SELECTED_TABLE_NAME", table.getTableName())
                                        .putBoolean("FROM_NEW_TABLE", true)
                                        .apply();

                                Intent i = new Intent(NewTableActivity.this, StartOrderActivity.class);
                                i.putExtra("SELECTED_TABLE_ID", table.getId());
                                i.putExtra("SELECTED_TABLE_NAME", table.getTableName());
                                i.putExtra("IS_PHONE_TABLE_FLOW", true);
                                startActivity(i);

                                long bookingStartTime = System.currentTimeMillis();

                                sharedPreManager.setBoolean("tableBooking", true);
                                sharedPreManager.setInt("tableBookingId", table.getId());

                                sharedPreManager.setLong(
                                        "tableStartTime_" + table.getId(),
                                        bookingStartTime
                                );
                            }
                            return;
                        }





                        // =================== TABLET FLOW ===================
                        if (status.equals("ongoing") || status.equals("reserved")) {

                            Toast.makeText(NewTableActivity.this, "Table already booked!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        SharedPreferences prefs = getSharedPreferences("TableSelection", MODE_PRIVATE);
                        prefs.edit()
                                .putString("SELECTED_TABLE_ID", String.valueOf(table.getId()))
                                .putString("SELECTED_TABLE_NAME", table.getTableName())
                                .putBoolean("FROM_NEW_TABLE", true)
                                .apply();

                        Intent i = new Intent(NewTableActivity.this, StartOrderActivity.class);
                        i.putExtra("SELECTED_TABLE_ID", table.getId());
                        i.putExtra("SELECTED_TABLE_NAME", table.getTableName());
                        i.putExtra("IS_PHONE_TABLE_FLOW", true);
                        sharedPreManager.setInt("tableBookingId", table.getId());
                        startActivity(i);
                        finish();
    //                    sharedPreManager.setBoolean("tableBooking", true);
    //                    sharedPreManager.setString("tableTime_" + table.getId(), currentDateTime);
                        long bookingStartTime = System.currentTimeMillis();

                        sharedPreManager.setBoolean("tableBooking", true);
                        sharedPreManager.setInt("tableBookingId", table.getId());

                        sharedPreManager.setLong(
                                "tableStartTime_" + table.getId(),
                                bookingStartTime
                        );

                    });

                    newTable.setAdapter(adapter);

                    // =================== RIGHT SIDE (ONLY ONGOING TABLES) ===================
    //                if (isTablet && newTableRight != null) {
    //
    //                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
    //                    int currentUserId = prefs.getInt(KEY_USER_ID, -1);
    //
    //                    List<TableResponseNew.Table> ongoingTables = new ArrayList<>();
    //
    //                    Log.d("TAG", "onResponse: this is show "+tableList);
    //                    for (TableResponseNew.Table tb : tableList) {
    //                        if (tb.getStatus() != null && (tb.getStatus().equalsIgnoreCase("ongoing")|| tb.getStatus().equalsIgnoreCase("joined"))) {
    //                            ongoingTables.add(tb);
    //                        }
    //                    }

    //                    Log.d("TAG", "onResponse: this is show "+ongoingTables);
    //                    // 👉 Pass **table objects**, not integer IDs
    //                    detailAdapter = new NewTableAdapterDetail(NewTableActivity.this, ongoingTables, true);
    //
    //                    newTableRight.setLayoutManager(new GridLayoutManager(NewTableActivity.this, 2));
    //                    newTableRight.setAdapter(detailAdapter);
    //                }



                    if (isTablet && newTableRight != null) {


                        List<TableResponseNew.Table> ongoingTables = new ArrayList<>();

                        Log.d("TAG", "All tables: " + tableList);

                        for (TableResponseNew.Table tb : tableList) {

                            if (tb.getStatus() != null && (tb.getStatus().equalsIgnoreCase("ongoing") || tb.getStatus().equalsIgnoreCase("joined")) && tb.getUsers().equals(currentUserId) ) {
                                ongoingTables.add(tb);
                            }
                        }

                        Log.d("TAG", "Filtered ongoing tables: " + ongoingTables);

                        detailAdapter = new NewTableAdapterDetail(
                                NewTableActivity.this,
                                ongoingTables,
                                true
                        );

                        newTableRight.setLayoutManager(new GridLayoutManager(NewTableActivity.this, 2));
                        newTableRight.setAdapter(detailAdapter);
                    }




                }
                @Override
                public void onFailure(Call<TableResponseNew> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(NewTableActivity.this, "Failed to load tables", Toast.LENGTH_SHORT).show();
                }
            });
        }


        public void refreshTables() {
            SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            String tokenID = prefs.getString("USER_TOKEN_ID", null);
            if(tokenID != null){
                loadTables("Bearer " + tokenID);
            }
        }


        //    private void loadTables(String authHeader) {
    //        Call<TableResponse> call = RetrofitClient.getApiService().getTableData(authHeader);
    //        call.enqueue(new Callback<TableResponse>() {
    //            @Override
    //            public void onResponse(Call<TableResponse> call, Response<TableResponse> response) {
    //                if (response.isSuccessful() && response.body() != null) {
    //                    tableList = response.body().getData();
    //                    Log.d("TABLE_API", "Tables: " + new Gson().toJson(tableList));
    //
    //                    if (tableList != null && !tableList.isEmpty()) {
    //
    //
    //                        adapter = new NewTableAdapter(tableList, table -> {
    //
    //                            SharedPreferences prefsPhone = getSharedPreferences("TableSelection", MODE_PRIVATE);
    //                            boolean isBooked = prefsPhone.getBoolean("TABLE_SELECTED_" + table.getId(), false);
    //
    //
    //
    //                            if (!isTablet) {
    //
    //                                if (isBooked) {
    //                                    // PHONE → SHOW DETAILS
    //                                    Intent intent = new Intent(NewTableActivity.this, NewTableDetailActivity.class);
    //                                    intent.putExtra("SELECTED_TABLE_ID", table.getId());
    //                                    startActivity(intent);
    //                                } else {
    //                                    // PHONE → GO TO ORDER SCREEN (NO BOOKING HERE)
    //                                    Intent intent = new Intent(NewTableActivity.this, StartOrderActivity.class);
    //                                    intent.putExtra("SELECTED_TABLE_ID", table.getId());
    //                                    intent.putExtra("SELECTED_TABLE_NAME", table.getName());
    //                                    startActivity(intent);
    //                                }
    //
    //                                return;
    //                            }
    //
    //
    //
    //
    //                            // ============================
    //                            // 💻 TABLET FLOW (unchanged)
    //                            // ============================
    //
    //
    //                            SharedPreferences prefs = getSharedPreferences("TableSelection", MODE_PRIVATE);
    //                            prefs.edit()
    //                                    .putInt(KEY_SELECTED_TABLE_ID, table.getId())
    //                                    .putString(KEY_SELECTED_TABLE_NAME, table.getName())
    //                                    .putBoolean("FROM_NEW_TABLE", true)
    //                                    .apply();
    //
    //                            Intent intent = new Intent(NewTableActivity.this, StartOrderActivity.class);
    //                            intent.putExtra("SELECTED_TABLE_ID", table.getId());
    //                            intent.putExtra("SELECTED_TABLE_NAME", table.getName());
    //                            intent.putExtra("FROM_NEW_TABLE_CLEAR", true);
    //                            startActivity(intent);
    //                            finish();
    //                        });
    //
    //
    //
    //
    //
    //                        newTable.setAdapter(adapter);
    //
    //
    //
    //
    //                        if(isTablet) {
    //                            newTableRight.setLayoutManager(new GridLayoutManager(NewTableActivity.this, 2));
    //
    //                            detailAdapter = new NewTableAdapterDetail(
    //                                    NewTableActivity.this,
    //                                    getAllSavedTableIds()
    //                            );
    //
    //                            detailAdapter.setOnOrderCompleteListener(tableId -> {
    //                                if (adapter != null) adapter.notifyDataSetChanged();
    //
    //                                int total = tableList.size();
    //                                int occupied = getAllSavedTableIds().size();
    //                                int free = total - occupied;
    //
    //                                totalTable.setText(String.valueOf(total));
    //                                occupiedTable.setText(String.valueOf(occupied));
    //                                freeTable.setText(String.valueOf(free));
    //                            });
    //
    //                            newTableRight.setAdapter(detailAdapter);
    //                        }
    //
    //
    //                        // Initial count update
    //                        int total = tableList.size();
    //                        int occupied = getAllSavedTableIds().size();
    //                        int free = total - occupied;
    //
    //
    //                        if(isTablet){
    //                            totalTable.setText(String.valueOf(total));
    //                            occupiedTable.setText(String.valueOf(occupied));
    //                            freeTable.setText(String.valueOf(free));
    //
    //                        }
    //
    //
    //                        checkAndHighlightSelectedTable();
    //                    } else {
    //                        Toast.makeText(NewTableActivity.this, "No tables available", Toast.LENGTH_SHORT).show();
    //                    }
    //                } else {
    //                    Toast.makeText(NewTableActivity.this, "Failed to load tables", Toast.LENGTH_SHORT).show();
    //                }
    //            }
    //
    //            @Override
    //            public void onFailure(Call<TableResponse> call, Throwable t) {
    //                Toast.makeText(NewTableActivity.this, "Failed to load tables", Toast.LENGTH_SHORT).show();
    //            }
    //        });
    //    }
        private List<Integer> getAllSavedTableIds() {
            SharedPreferences prefs = getSharedPreferences("TableSelection", MODE_PRIVATE);
            List<Integer> tableIds = new ArrayList<>();
            if (tableList != null) {
                for (TableResponseNew.Table t : tableList) {
                    if (prefs.getBoolean("TABLE_SELECTED_" + t.getId(), false)) {
                        tableIds.add(t.getId());
                    }
                }
            }
            return tableIds;
        }

       private void openListDialog(Context context, Map<String, Integer> freeTableMap) {

           Dialog dialog = new Dialog(context);
           dialog.setContentView(R.layout.dialog_list_marge_table);
           dialog.setCancelable(true);

           if (dialog.getWindow() != null) {
               dialog.getWindow().setBackgroundDrawable(
                       new ColorDrawable(Color.TRANSPARENT)
               );
           }

           Spinner spinnerFromTable = dialog.findViewById(R.id.spinnerFromTable);
           Spinner spinnerToTable = dialog.findViewById(R.id.spinnerToTable);
           TextView title = dialog.findViewById(R.id.tvTitle);
           MaterialButton mergeBtn = dialog.findViewById(R.id.margeTable);
           ImageView back = dialog.findViewById(R.id.Back);

           title.setText("Select Merge Table");

           // 🔹 Convert Map → List (Spinner needs list)
           List<String> tableNames = new ArrayList<>(freeTableMap.keySet());

           // 🔹 FROM adapter
           ArrayAdapter<String> fromAdapter = new ArrayAdapter<>(
                   context,
                   android.R.layout.simple_spinner_item,
                   tableNames
           );
           fromAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
           spinnerFromTable.setAdapter(fromAdapter);

           // 🔹 FROM → TO logic
           spinnerFromTable.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
               @Override
               public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                   String selectedFrom = tableNames.get(position);

                   // 🔹 Remove selected FROM table from TO list
                   List<String> toList = new ArrayList<>(tableNames);
                   toList.remove(selectedFrom);

                   ArrayAdapter<String> toAdapter = new ArrayAdapter<>(
                           context,
                           android.R.layout.simple_spinner_item,
                           toList
                   );
                   toAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                   spinnerToTable.setAdapter(toAdapter);
               }

               @Override
               public void onNothingSelected(AdapterView<?> parent) {}
           });

           // 🔹 Merge button click
           mergeBtn.setOnClickListener(v -> {

               String fromTableName = spinnerFromTable.getSelectedItem().toString();
               String toTableName = spinnerToTable.getSelectedItem().toString();

               int fromTableId = freeTableMap.get(fromTableName);
               int toTableId = freeTableMap.get(toTableName);

               Log.d("MERGE_TABLE", "FROM: " + fromTableName + " (ID=" + fromTableId + ") " + "TO: " + toTableName + " (ID=" + toTableId + ")" + tokenID+"Bearer");
               // 🔹 Payload (same as Postman)
               Map<String, Object> body = new HashMap<>();
               body.put("table_1_id", fromTableId);
               body.put("table_2_id", toTableId);
               body.put("user_id", userId);

               ApiInterface api = RetrofitClient.getApiService();
               api.mergeTables("Bearer " + tokenID, body)
                       .enqueue(new Callback<ResponseBody>() {
                           @Override
                           public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                               try {
                                   if (response.isSuccessful() && response.body() != null) {
                                       try {
                                           String jsonString = response.body().string(); // ✅ actual JSON
                                           JSONObject jsonObject = new JSONObject(jsonString);

                                           String message = jsonObject.optString("message");
                                           String status=jsonObject.optString("status");
                                           Log.d("TAG", "API SUCCESS MESSAGE: " + message);
                                           Log.d("TAG", "API SUCCESS MESSAGE: " + status);

                                           // 🔥 1. Progress bar show
                                           progressBar.setVisibility(View.VISIBLE);

                                           // 🔥 2. Table list turant refresh
                                           refreshTables();

                                       } catch (Exception e) {
                                           e.printStackTrace();
                                       }
                                   } else {
                                       Log.d("TAG", "onResponse: api failed");
                                   }

                               }catch (Exception e){
                                   e.fillInStackTrace();
                               }
                           }

                           @Override
                           public void onFailure(Call<ResponseBody> call, Throwable throwable) {

                               Log.d("TAG", "onResponse: api Successfully");
                           }
                       });
               dialog.dismiss();
           });

           back.setOnClickListener(v -> dialog.dismiss());

           dialog.show();
       }


        @Override
        protected void onDestroy() {
            super.onDestroy();
            if (detailAdapter != null) {
                detailAdapter.stopTimer();
            }
        }


    }
