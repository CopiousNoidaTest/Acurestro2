package com.acural.acurestro.adminUI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminAdapter.CreateTableAdapter;
import com.acural.acurestro.adminModel.CreateTableResponse;
import com.acural.acurestro.adminModel.DeleteTableResponse;
import com.acural.acurestro.adminModel.EditTableResponse;
import com.acural.acurestro.model.TableResponse;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminTableActivity extends AppCompatActivity {

    RecyclerView table;
    Button addTable;
    ImageView backTab;
    CreateTableAdapter tableAdapter;
    List<TableResponse.Datum> tableList;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_ADMIN_TOKEN_NO = "TOKEN_ID";
    public static final String KEY_ADMIN_ID = "admin_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_table_admin);



        LinearLayout mainContent1 = findViewById(R.id.rootLayout);
        ViewCompat.setOnApplyWindowInsetsListener(mainContent1, new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {

                Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());

                int bottomPadding = Math.max(systemBarsInsets.bottom, imeInsets.bottom);

                v.setPadding(
                        systemBarsInsets.left,
                        systemBarsInsets.top,
                        systemBarsInsets.right,
                        bottomPadding
                );

                return WindowInsetsCompat.CONSUMED;
            }
        });

        table = findViewById(R.id.rvTable);
        backTab= findViewById(R.id.imgBackTable);
        backTab.setOnClickListener(v -> onBackPressed());
        table.setLayoutManager(new LinearLayoutManager(this));


        addTable = findViewById(R.id.btnAddTable);
        addTable.setOnClickListener(v -> openAddTableDialog());

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String tokenID = prefs.getString(KEY_ADMIN_TOKEN_NO, null);
        String adminID = prefs.getString(KEY_ADMIN_ID, null);
        Log.d("ADMIN_TABLE", "TokenID = " + tokenID);
        Log.d("ADMIN_TABLE", "AdminID = " + adminID);

        if (tokenID == null) {
            Toast.makeText(this, "Token missing!", Toast.LENGTH_SHORT).show();
            return;
        }

        String authHeader = "Bearer " + tokenID;
        tableView(authHeader);
    }

    private void openAddTableDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_table, null);
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(AdminTableActivity.this);
        builder.setView(dialogView);
        final androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();

        TextInputEditText etTableName = dialogView.findViewById(R.id.edtTableName);
        TextInputEditText etTableMembers = dialogView.findViewById(R.id.edtTableMembers); // Agar member bhi input hai
        Button btnSave = dialogView.findViewById(R.id.btnAddTable);
        ImageView close = dialogView.findViewById(R.id.btnTableClose);

        close.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String tableName = etTableName.getText().toString().trim();
            String membersStr = etTableMembers.getText().toString().trim();
            int members = membersStr.isEmpty() ? 0 : Integer.parseInt(membersStr);

            if (tableName.isEmpty()) {
                etTableName.setError("Enter table name");
                return;
            }

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String adminID = prefs.getString(KEY_ADMIN_ID, null);
            String tokenID = prefs.getString(KEY_ADMIN_TOKEN_NO, null);
            if (adminID == null || tokenID == null) {
                Toast.makeText(this, "Admin ID or Token missing!", Toast.LENGTH_SHORT).show();
                return;
            }

            String authHeader = "Bearer " + tokenID;

            // API call to create table
            Call<CreateTableResponse> call = RetrofitClient.getApiService()
                    .createTableData(authHeader, adminID, tableName, members);


            call.enqueue(new Callback<CreateTableResponse>() {
                @Override
                public void onResponse(Call<CreateTableResponse> call, Response<CreateTableResponse> response) {

                    Log.e("CREATE_TABLE", "➡️ Request URL: " + call.request().url());

                    if (response.isSuccessful() && response.body() != null && response.body().getStatus()) {

                        Log.e("CREATE_TABLE", "✅ Success: " + response.body().getMessage());
                        Toast.makeText(AdminTableActivity.this, "Table created!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();

                        // Refresh table list
                        tableView(authHeader);

                    } else {

                        Log.e("CREATE_TABLE", "⚠️ FAILED | Code: " + response.code());

                        if (response.errorBody() != null) {
                            try {
                                String errorJson = response.errorBody().string();
                                Log.e("CREATE_TABLE", "❌ Error Body: " + errorJson);
                            } catch (Exception e) {
                                Log.e("CREATE_TABLE", "❌ Error while parsing error body: " + e.getMessage());
                            }
                        }

                        Toast.makeText(AdminTableActivity.this, "Failed to create table", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<CreateTableResponse> call, Throwable t) {
                    Log.e("CREATE_TABLE", "🔥 Network Failure: " + t.getMessage(), t);
                    Toast.makeText(AdminTableActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        });
    }


    private void tableView(String authHeader) {
        Call<TableResponse> call = RetrofitClient.getApiService().getAdminTableData(authHeader);
        call.enqueue(new Callback<TableResponse>() {
            @Override
            public void onResponse(Call<TableResponse> call, Response<TableResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    tableList = response.body().getData();
                    tableAdapter = new CreateTableAdapter(tableList, table -> {
                        // Open modify dialog when clicked
                        openModifyTableDialog(authHeader, table);
                    });
                    table.setAdapter(tableAdapter);
                }
            }

            @Override
            public void onFailure(Call<TableResponse> call, Throwable t) {
                Toast.makeText(AdminTableActivity.this, "Failed to load tables", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void openModifyTableDialog(String authHeader, TableResponse.Datum table) {
        View dialogView = getLayoutInflater().inflate(R.layout.modify_table, null);
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setView(dialogView);
        androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();

        TextInputEditText edtTable = dialogView.findViewById(R.id.edtTable);
        TextInputEditText edtTableMember = dialogView.findViewById(R.id.edtTableMember);
        Button btnUpdate = dialogView.findViewById(R.id.btnTableUpdate);
        Button btnDelete = dialogView.findViewById(R.id.btnTableDelete);
        ImageView close = dialogView.findViewById(R.id.btnPaymentClose);

        // Pre-fill data
        edtTable.setText(table.getName());
        edtTableMember.setText(String.valueOf(table.getMember()));

        close.setOnClickListener(v -> dialog.dismiss());

        // ✅ Update button
        btnUpdate.setOnClickListener(v -> {
            String newName = edtTable.getText().toString().trim();
            String newMembers = edtTableMember.getText().toString().trim();

            Call<EditTableResponse> call = RetrofitClient.getApiService()
                    .adminEditTable(authHeader, table.getId(), newName, newMembers);

            call.enqueue(new Callback<EditTableResponse>() {
                @Override
                public void onResponse(Call<EditTableResponse> call, Response<EditTableResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getStatus()) {
                        Toast.makeText(AdminTableActivity.this, "Table updated!", Toast.LENGTH_SHORT).show();

                        // Update adapter
                        table.setName(newName);
                        table.setMember(Integer.valueOf(newMembers));
                        tableAdapter.updateItem(table);

                        dialog.dismiss();
                    } else {
                        Toast.makeText(AdminTableActivity.this, "Failed to update table", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<EditTableResponse> call, Throwable t) {
                    Log.e("EDIT_TABLE", "Error: " + t.getMessage(), t);
                }
            });
        });

        // ✅ Delete button
        btnDelete.setOnClickListener(v -> {
            Call<DeleteTableResponse> call = RetrofitClient.getApiService()
                    .deleteTable(authHeader, table.getId());

            call.enqueue(new Callback<DeleteTableResponse>() {
                @Override
                public void onResponse(Call<DeleteTableResponse> call, Response<DeleteTableResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getStatus()) {
                        Toast.makeText(AdminTableActivity.this, "Table deleted!", Toast.LENGTH_SHORT).show();
                        tableAdapter.removeItem(table);
                        dialog.dismiss();
                    } else {
                        Toast.makeText(AdminTableActivity.this, "Failed to delete table", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<DeleteTableResponse> call, Throwable t) {
                    Log.e("DELETE_TABLE", "Error: " + t.getMessage(), t);
                }
            });
        });
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(AdminTableActivity.this, ItemMasterActivity.class);
        startActivity(intent);
        finish();
    }

}
