package com.acural.acurestro.adminUI;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminAdapter.AdminFooterAdapter;
import com.acural.acurestro.adminAdapter.AdminHeaderAdapter;
import com.acural.acurestro.adminModel.AdminFooterResponse;
import com.acural.acurestro.adminModel.AdminGetFooterResponse;
import com.acural.acurestro.adminModel.AdminGetHeaderResponse;
import com.acural.acurestro.adminModel.AdminHeaderResponse;
import com.acural.acurestro.adminModel.DeleteFooterResponse;
import com.acural.acurestro.adminModel.DeleteHeaderResponse;
import com.acural.acurestro.adminModel.EditFooterResponse;
import com.acural.acurestro.adminModel.EditHeaderResponse;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TemplateManagerActivity extends AppCompatActivity {

    RecyclerView header, footer;
    Button addHeader, addFooter;
    ImageView backBtn;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_template_manager);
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


        header= findViewById(R.id.rvHeaderFooterList);
        footer= findViewById(R.id.rvFooterList);
        addHeader= findViewById(R.id.btn_add_header);
        addFooter= findViewById(R.id.btn_add_footer);
        backBtn= findViewById(R.id.imgRecBack);

        addHeader.setOnClickListener(v -> openAddHeaderDialog());
        addFooter.setOnClickListener(v -> openAddFooterDialog());

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        getHeader();
        getFooter();

    }

    private void getFooter() {

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminId = prefs.getString(KEY_ADMIN_ID, "0");

        RetrofitClient.getApiService().getAdminFooter(adminId)
                .enqueue(new Callback<List<AdminGetFooterResponse>>() {
                    @Override
                    public void onResponse(Call<List<AdminGetFooterResponse>> call, Response<List<AdminGetFooterResponse>> response) {

                        List<AdminGetFooterResponse> footerList = response.body();
                        AdminFooterAdapter adminFooterAdapter= new AdminFooterAdapter(footerList, item -> openModifyFooterDialog(item));
                        footer.setAdapter(adminFooterAdapter);
                    }

                    @Override
                    public void onFailure(Call<List<AdminGetFooterResponse>> call, Throwable throwable) {

                    }
                });
    }

    private void getHeader() {

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminId = prefs.getString(KEY_ADMIN_ID, "0");

        RetrofitClient.getApiService().getAdminHeader(adminId)
                .enqueue(new Callback<List<AdminGetHeaderResponse>>() {
                    @Override
                    public void onResponse(Call<List<AdminGetHeaderResponse>> call, Response<List<AdminGetHeaderResponse>> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            List<AdminGetHeaderResponse> headerList = response.body();

                            AdminHeaderAdapter adminHeaderAdapter = new AdminHeaderAdapter(headerList,
                                    item -> openModifyHeaderDialog(item));
                            header.setAdapter(adminHeaderAdapter);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<AdminGetHeaderResponse>> call, Throwable throwable) {
                        Log.i("PREFS_API", "FAILURE: "+ throwable.getMessage());
                    }
                });
    }


    private void openAddHeaderDialog() {

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_header);
        dialog.setCancelable(true);

        dialog.show();

        // 👇 Ye line FULL WIDTH kar degi
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextInputLayout enterTitle = dialog.findViewById(R.id.layoutHeaderTitle);
        TextInputLayout enterContent = dialog.findViewById(R.id.layoutHeaderContent);
        TextInputLayout enterVisibility = dialog.findViewById(R.id.layoutHeaderVisibility);
        ImageView back = dialog.findViewById(R.id.btnHeaderClose);
        Button createHeader = dialog.findViewById(R.id.btnApplyCreateHeader);

        EditText visibilityEdit = enterVisibility.getEditText();


        // User manual type na kare
        visibilityEdit.setFocusable(false);
        visibilityEdit.setClickable(true);

        visibilityEdit.setOnClickListener(v -> {
            showVisibilityMenu(v, visibilityEdit);
        });


        createHeader.setOnClickListener(v -> {

            String title = enterTitle.getEditText().getText().toString().trim();
            String content = enterContent.getEditText().getText().toString().trim();
            String visibility = enterVisibility.getEditText().getText().toString().trim();

            if (title.isEmpty() || content.isEmpty() || visibility.isEmpty()) {
                Toast.makeText(this, "Please fill all mandatory fields!", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String adminId = prefs.getString(KEY_ADMIN_ID, "0");

            ApiInterface apiInterface = RetrofitClient.getApiService();

            Call<AdminHeaderResponse> call = apiInterface.sendDataHeader(
                    title,
                    content,
                    visibility,
                    adminId
            );

            call.enqueue(new Callback<AdminHeaderResponse>() {
                @Override
                public void onResponse(Call<AdminHeaderResponse> call, Response<AdminHeaderResponse> response) {

                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(TemplateManagerActivity.this, "Header Created Successfully", Toast.LENGTH_SHORT).show();
                        getHeader();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(TemplateManagerActivity.this, "Failed to create header", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<AdminHeaderResponse> call, Throwable t) {
                    Toast.makeText(TemplateManagerActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        });

        back.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void openAddFooterDialog() {

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_footer);
        dialog.setCancelable(true);

        dialog.show();

        // 👇 Ye line FULL WIDTH kar degi
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }


        TextInputLayout enterTitlee = dialog.findViewById(R.id.layoutFooterTitle);
        TextInputLayout enterContentt = dialog.findViewById(R.id.layoutFooterContent);
        TextInputLayout enterVisibilityy = dialog.findViewById(R.id.layoutFooterVisibility);
        ImageView back = dialog.findViewById(R.id.btnFooterClose);
        Button createHeader = dialog.findViewById(R.id.btnApplyCreateFooter);

        EditText visibilityEdit = enterVisibilityy.getEditText();


        // User manual type na kare
        visibilityEdit.setFocusable(false);
        visibilityEdit.setClickable(true);

        visibilityEdit.setOnClickListener(v -> {
            showVisibilityMenu(v, visibilityEdit);
        });


        createHeader.setOnClickListener(v -> {

            String title = enterTitlee.getEditText().getText().toString().trim();
            String content = enterContentt.getEditText().getText().toString().trim();
            String visibility = enterVisibilityy.getEditText().getText().toString().trim();

            if (title.isEmpty() || content.isEmpty() || visibility.isEmpty()) {
                Toast.makeText(this, "Please fill all mandatory fields!", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String adminId = prefs.getString(KEY_ADMIN_ID, "0");

            ApiInterface apiInterface = RetrofitClient.getApiService();

            Call<AdminFooterResponse> call = apiInterface.sendDataFooter(
                    title,
                    content,
                    visibility,
                    adminId
            );

            call.enqueue(new Callback<AdminFooterResponse>() {
                @Override
                public void onResponse(Call<AdminFooterResponse> call, Response<AdminFooterResponse> response) {

                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(TemplateManagerActivity.this, "Footer Created Successfully", Toast.LENGTH_SHORT).show();
                        getFooter();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(TemplateManagerActivity.this, "Failed to create footer", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<AdminFooterResponse> call, Throwable t) {
                    Toast.makeText(TemplateManagerActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        });

        back.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }


    private void showVisibilityMenu(View anchor, EditText visibilityEdit) {

        androidx.appcompat.widget.PopupMenu popupMenu =
                new androidx.appcompat.widget.PopupMenu(this, anchor);

        popupMenu.getMenu().add("all");
        popupMenu.getMenu().add("own");

        popupMenu.setOnMenuItemClickListener(item -> {
            visibilityEdit.setText(item.getTitle().toString());
            return true;
        });

        popupMenu.show();
    }


    private void openModifyHeaderDialog(AdminGetHeaderResponse item) {

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_modify_header);
        dialog.setCancelable(true);
        dialog.show();

        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextInputLayout titleL = dialog.findViewById(R.id.edtTitle);
        TextInputLayout contentL = dialog.findViewById(R.id.edtLayoutContentTypee);
        TextInputLayout visibilityL = dialog.findViewById(R.id.edtLayoutVisibility);

        Button updateBtn = dialog.findViewById(R.id.btnDeleteUpdate);
        Button deleteBtn = dialog.findViewById(R.id.btnHeaderDelete);
        ImageView close = dialog.findViewById(R.id.btnHeaderClose);

        EditText visibilityEdit = visibilityL.getEditText();

        // User manual type na kare
        visibilityEdit.setFocusable(false);
        visibilityEdit.setClickable(true);

        visibilityEdit.setOnClickListener(v -> {
            showVisibilityMenu(v, visibilityEdit);
        });


        // Pre-fill
        titleL.getEditText().setText(item.getTitle());
        contentL.getEditText().setText(item.getContent());
        visibilityL.getEditText().setText(item.getVisibility());

        // ========================= UPDATE =========================
        updateBtn.setOnClickListener(v -> {
            String t = titleL.getEditText().getText().toString().trim();
            String c = contentL.getEditText().getText().toString().trim();
            String vis = visibilityL.getEditText().getText().toString().trim();

            RetrofitClient.getApiService().adminEditHeader(
                    item.getId(),
                    t, c, vis
            ).enqueue(new Callback<EditHeaderResponse>() {
                @Override
                public void onResponse(Call<EditHeaderResponse> call, Response<EditHeaderResponse> response) {

                    Toast.makeText(TemplateManagerActivity.this, "Updated Successfully", Toast.LENGTH_SHORT).show();
                    getHeader();
                    dialog.dismiss();
                }

                @Override
                public void onFailure(Call<EditHeaderResponse> call, Throwable t) {
                    Toast.makeText(TemplateManagerActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // ========================= DELETE =========================
        deleteBtn.setOnClickListener(v -> {

            RetrofitClient.getApiService().deleteHeader(item.getId())
                    .enqueue(new Callback<DeleteHeaderResponse>() {
                        @Override
                        public void onResponse(Call<DeleteHeaderResponse> call, Response<DeleteHeaderResponse> response) {

                            Toast.makeText(TemplateManagerActivity.this, "Deleted Successfully", Toast.LENGTH_SHORT).show();
                            getHeader();
                            dialog.dismiss();
                        }

                        @Override
                        public void onFailure(Call<DeleteHeaderResponse> call, Throwable t) {
                            Toast.makeText(TemplateManagerActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        close.setOnClickListener(v -> dialog.dismiss());
    }


    private void openModifyFooterDialog(AdminGetFooterResponse item) {

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_modify_footer);
        dialog.setCancelable(true);
        dialog.show();

        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextInputLayout titleFooter = dialog.findViewById(R.id.edtFooterTitle);
        TextInputLayout contentFooter = dialog.findViewById(R.id.edtFooterContent);
        TextInputLayout visibilityFooter = dialog.findViewById(R.id.edtFooterVisibility);

        Button updateBtnFooter = dialog.findViewById(R.id.btnFooterUpdate);
        Button deleteBtnFooter = dialog.findViewById(R.id.btnFooterDelete);
        ImageView close = dialog.findViewById(R.id.btnFooterClose);

        EditText visibilityEdit = visibilityFooter.getEditText();

        // User manual type na kare
        visibilityEdit.setFocusable(false);
        visibilityEdit.setClickable(true);

        visibilityEdit.setOnClickListener(v -> {
            showVisibilityMenu(v, visibilityEdit);
        });


        // Pre-fill
        titleFooter.getEditText().setText(item.getTitle());
        contentFooter.getEditText().setText(item.getContent());
        visibilityFooter.getEditText().setText(item.getVisibility());

        // ========================= UPDATE =========================
        updateBtnFooter.setOnClickListener(v -> {
            String t = titleFooter.getEditText().getText().toString().trim();
            String c = contentFooter.getEditText().getText().toString().trim();
            String vis = visibilityFooter.getEditText().getText().toString().trim();

            RetrofitClient.getApiService().adminEditFooter(
                    item.getId(),
                    t, c, vis
            ).enqueue(new Callback<EditFooterResponse>() {
                @Override
                public void onResponse(Call<EditFooterResponse> call, Response<EditFooterResponse> response) {

                    Toast.makeText(TemplateManagerActivity.this, "Updated Successfully", Toast.LENGTH_SHORT).show();
                    getFooter();
                    dialog.dismiss();
                }

                @Override
                public void onFailure(Call<EditFooterResponse> call, Throwable t) {
                    Toast.makeText(TemplateManagerActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // ========================= DELETE =========================
        deleteBtnFooter.setOnClickListener(v -> {

            RetrofitClient.getApiService().deleteFooter(item.getId())
                    .enqueue(new Callback<DeleteFooterResponse>() {
                        @Override
                        public void onResponse(Call<DeleteFooterResponse> call, Response<DeleteFooterResponse> response) {

                            Toast.makeText(TemplateManagerActivity.this, "Deleted Successfully", Toast.LENGTH_SHORT).show();
                            getFooter();
                            dialog.dismiss();
                        }

                        @Override
                        public void onFailure(Call<DeleteFooterResponse> call, Throwable t) {
                            Toast.makeText(TemplateManagerActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        close.setOnClickListener(v -> dialog.dismiss());
    }


}