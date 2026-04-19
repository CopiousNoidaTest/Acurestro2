package com.acural.acurestro.adminUI;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminAdapter.OutletAdapter;
import com.acural.acurestro.adminModel.CreateOutletResponse;
import com.acural.acurestro.adminModel.OutletResponse;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    Button addOutlet;
    RecyclerView allOutlet;
    ImageView proBack;
    private List<OutletResponse.Datum> outletList;
    private OutletAdapter adapter;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";
    private static final String KEY_ADMIN_TOKEN_NO = "TOKEN_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        LinearLayout mainContent1 = findViewById(R.id.main);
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

        addOutlet = findViewById(R.id.btn_add_outlet);
        allOutlet = findViewById(R.id.admin_recycler_addOutlet);
        proBack = findViewById(R.id.imgProBack);

        outletList = new ArrayList<>();
        adapter = new OutletAdapter(outletList, this::openUpdateOutletDialog);
        allOutlet.setLayoutManager(new LinearLayoutManager(this));
        allOutlet.setAdapter(adapter);

        // Fetch outlets
        fetchAllOutlets();

        proBack.setOnClickListener(v -> onBackPressed());
        addOutlet.setOnClickListener(v -> openAddOutletDialog());
    }

    private void openAddOutletDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_outlet);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
            );
        }

        TextInputLayout layoutName = dialog.findViewById(R.id.intOutletName);
        TextInputLayout layoutCity = dialog.findViewById(R.id.intOutletCity);
        TextInputLayout layoutState = dialog.findViewById(R.id.intState);

        String[] states = {
                "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh", "Goa", "Gujarat",
                "Haryana", "Himachal Pradesh", "Jharkhand", "Karnataka", "Kerala", "Madhya Pradesh",
                "Maharashtra", "Manipur", "Meghalaya", "Mizoram", "Nagaland", "Odisha",
                "Punjab", "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura",
                "Uttar Pradesh", "Uttarakhand", "West Bengal", "Delhi", "Jammu & Kashmir", "Ladakh"
        };

        AutoCompleteTextView autoState = dialog.findViewById(R.id.autoState);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, states);
        autoState.setAdapter(adapter);

        autoState.setOnClickListener(v -> autoState.showDropDown());

        TextInputLayout layoutPincode = dialog.findViewById(R.id.intPincode);
        TextInputLayout layoutAddress = dialog.findViewById(R.id.intAddress);
        TextInputLayout layoutManagerName = dialog.findViewById(R.id.intManagerName);
        TextInputLayout layoutPhone = dialog.findViewById(R.id.intPhoneNo);
        TextInputLayout layoutManagerEmailID = dialog.findViewById(R.id.intManagerEmailID);
        Button btnSave = dialog.findViewById(R.id.btnSaveOutlet);
        ImageView btnClose = dialog.findViewById(R.id.btnClose);

        btnClose.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String name = layoutName.getEditText().getText().toString().trim();
            String city = layoutCity.getEditText().getText().toString().trim();
            String state = autoState.getText().toString().trim();
            String pin = layoutPincode.getEditText().getText().toString().trim();
            String address = layoutAddress.getEditText().getText().toString().trim();
            String manager = layoutManagerName.getEditText().getText().toString().trim();
            String phone = layoutPhone.getEditText().getText().toString().trim();
            String email = layoutManagerEmailID.getEditText().getText().toString().trim();

            // Validation
            if (name.isEmpty()) { layoutName.setError("Enter Outlet Name"); return; } else { layoutName.setError(null); }
            if (city.isEmpty()) { layoutCity.setError("Enter City"); return; } else { layoutCity.setError(null); }
            if (state.isEmpty()) { layoutState.setError("Enter State"); return; } else { layoutState.setError(null); }
            if (pin.isEmpty()) { layoutPincode.setError("Enter Pincode"); return; } else { layoutPincode.setError(null); }
            if (address.isEmpty()) { layoutAddress.setError("Enter Address"); return; } else { layoutAddress.setError(null); }
            if (manager.isEmpty()) { layoutManagerName.setError("Enter Manager Name"); return; } else { layoutManagerName.setError(null); }
            if (phone.isEmpty()) { layoutPhone.setError("Enter Phone"); return; } else { layoutPhone.setError(null); }

            // Validation
            if (email.isEmpty()) {
                layoutManagerEmailID.setError("Enter Email");
                return;
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                layoutManagerEmailID.setError("Enter valid Email");
                return;
            } else {
                layoutManagerEmailID.setError(null);
            }

            // ✅ API call
            ApiInterface api = RetrofitClient.getClient().create(ApiInterface.class);
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String adminId = prefs.getString(KEY_ADMIN_ID, "0"); // fallback "0" if not found
            String token = prefs.getString(KEY_ADMIN_TOKEN_NO, ""); // token le le shared prefs se
            Call<CreateOutletResponse> call = api.createOutletData(
                    "Bearer " + token,
                    adminId,
                    name,
                    address,
                    city,
                    state,
                    Integer.parseInt(pin),
                    manager,
                    phone,
                    email
            );

            call.enqueue(new Callback<CreateOutletResponse>() {
                @Override
                public void onResponse(Call<CreateOutletResponse> call, Response<CreateOutletResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Log.e("OUTLET_API", "✅ Success: " + response.body().getMessage());
                        Toast.makeText(ProfileActivity.this, "Outlet Created Successfully!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        fetchAllOutlets();
                    } else {
                        Log.e("OUTLET_API", "🚨 Failed: " + response.code() + " | " + response.message());
                    }
                }

                @Override
                public void onFailure(Call<CreateOutletResponse> call, Throwable t) {
                    Toast.makeText(ProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    public void fetchAllOutlets() {
        ApiInterface api = RetrofitClient.getClient().create(ApiInterface.class);
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(KEY_ADMIN_TOKEN_NO, "");

        Call<OutletResponse> call = api.getOutletData("Bearer " + token);
        call.enqueue(new Callback<OutletResponse>() {
            @Override
            public void onResponse(Call<OutletResponse> call, Response<OutletResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().getData() != null) {
                        List<OutletResponse.Datum> outlets = response.body().getData().getData();
                        if (outlets != null) {
                            outletList.clear();
                            outletList.addAll(outlets);
                            adapter.notifyDataSetChanged();
                            Log.e("OUTLET_API", "✅ Total outlets: " + outlets.size());
                        }
                    }
                } else {
                    Log.e("OUTLET_API", "🚨 Failed: " + response.code() + " | " + response.message());
                }
            }

            @Override
            public void onFailure(Call<OutletResponse> call, Throwable t) {
                Log.e("OUTLET_API", "❌ Error: " + t.getMessage());
            }
        });
    }


    private void openUpdateOutletDialog(OutletResponse.Datum outlet) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_update_outlet);

        if (dialog.getWindow() !=null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        dialog.show();

        TextInputLayout name = dialog.findViewById(R.id.upOutletName);
        TextInputLayout city = dialog.findViewById(R.id.upOutletCity);
        TextInputLayout state = dialog.findViewById(R.id.upState);
        TextInputLayout pincode = dialog.findViewById(R.id.upPincode);
        TextInputLayout address = dialog.findViewById(R.id.upAddress);
        TextInputLayout manager = dialog.findViewById(R.id.upManagerName);
        TextInputLayout phone = dialog.findViewById(R.id.upPhoneNo);
        TextInputLayout email = dialog.findViewById(R.id.upManagerEmailID);
        Button btnSubmit = dialog.findViewById(R.id.btnUpOutlet);
        ImageView btnClose = dialog.findViewById(R.id.btnClose);

        // Prefill fields
        name.getEditText().setText(outlet.getName());
        city.getEditText().setText(outlet.getCity());
        state.getEditText().setText(outlet.getState());
        pincode.getEditText().setText(String.valueOf(outlet.getPincode())); // int -> String
        address.getEditText().setText(outlet.getAddress());
        manager.getEditText().setText(outlet.getOutletsManagerName());
        phone.getEditText().setText(outlet.getOutletsManagerPhone());
        email.getEditText().setText(outlet.getOutletsManagerEmail());


        btnClose.setOnClickListener(v -> dialog.dismiss());

        btnSubmit.setOnClickListener(v -> {
            String nameTxt = name.getEditText().getText().toString().trim();
            String cityTxt = city.getEditText().getText().toString().trim();
            String stateTxt = state.getEditText().getText().toString().trim();
            String pinTxt = pincode.getEditText().getText().toString().trim();
            String addrTxt = address.getEditText().getText().toString().trim();
            String manTxt = manager.getEditText().getText().toString().trim();
            String phoneTxt = phone.getEditText().getText().toString().trim();
            String emailTxt = email.getEditText().getText().toString().trim();

            // ✅ Build dynamic params map
            Map<String, String> params = new HashMap<>();
            if (!nameTxt.isEmpty()) params.put("name", nameTxt);
            if (!addrTxt.isEmpty()) params.put("address", addrTxt);
            if (!cityTxt.isEmpty()) params.put("city", cityTxt);
            if (!stateTxt.isEmpty()) params.put("state", stateTxt);
            if (!pinTxt.isEmpty()) params.put("pincode", pinTxt);
            if (!manTxt.isEmpty()) params.put("outlets_manager_name", manTxt);
            if (!phoneTxt.isEmpty()) params.put("outlets_manager_phone", phoneTxt);
            if (!emailTxt.isEmpty()) params.put("outlets_manager_email", emailTxt);

            // Agar user ne kuchh nahi likha
            if (params.isEmpty()) {
                Toast.makeText(this, "Please update at least one field!", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Call API
            ApiInterface api = RetrofitClient.getClient().create(ApiInterface.class);
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String token = prefs.getString(KEY_ADMIN_TOKEN_NO, "");

            Call<UpdateOutletResponse> call = api.adminEditOutlet("Bearer " + token, outlet.getId(), params);

            Log.e("UPDATE_OUTLET", "➡ URL: " + call.request().url());

            call.enqueue(new Callback<UpdateOutletResponse>() {
                @Override
                public void onResponse(Call<UpdateOutletResponse> call, Response<UpdateOutletResponse> response) {
                    Log.d("UPDATE_OUTLET", "✅ Response code: " + response.code());
                    Log.d("UPDATE_OUTLET", "URL: " + call.request().url());

                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(ProfileActivity.this, "Outlet Updated ✅", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        fetchAllOutlets();
                    } else {
                        String err = "";
                        try {
                            if (response.errorBody() != null)
                                err = response.errorBody().string();
                        } catch (Exception e) {
                            err = e.getMessage();
                        }
                        Log.e("UPDATE_OUTLET", "❌ Update failed: " + err);
                        Toast.makeText(ProfileActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<UpdateOutletResponse> call, Throwable t) {
                    Log.e("UPDATE_OUTLET", "❌ Failure: " + t.getMessage());
                    Log.e("UPDATE_OUTLET", "Request URL: " + call.request().url());
                    Toast.makeText(ProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }



}
