package com.acural.acurestro.adminUI;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.acural.acurestro.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MyAccountActivity extends AppCompatActivity {

    TextView cafeName, compName, compEmail, expiryDate;
    Toolbar toolbar;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_ADMIN_COMPANY_NAME = "COMP_NAME";
    private static final String KEY_ADMIN_EMAILID = "EMAIL_ID";
    private static final String KEY_MEMBERSHIP_EXPIRE_AT = "MEMBERSHIP_DATE";
    private static final String KEY_ADMIN_NAME = "admin_name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_account);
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
        cafeName = findViewById(R.id.tvCafeName);
        compName = findViewById(R.id.tvSubTitle);
        compEmail = findViewById(R.id.tvEmail);
        expiryDate = findViewById(R.id.tvDate);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // back button ka click
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // ✅ SharedPreferences se data fetch
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        String adminName = prefs.getString(KEY_ADMIN_NAME, "N/A");
        String companyName = prefs.getString(KEY_ADMIN_COMPANY_NAME, "N/A");
        String email = prefs.getString(KEY_ADMIN_EMAILID, "N/A");
        String expiry = prefs.getString(KEY_MEMBERSHIP_EXPIRE_AT, "N/A");

        // ✅ Format expiry date
        String formattedDate = expiry;
        if (!expiry.equals("N/A")) {
            try {
                // Input format -> from backend
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                // Output format -> what you want
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());

                Date date = inputFormat.parse(expiry);
                if (date != null) {
                    formattedDate = outputFormat.format(date); // e.g. 16 June 2026
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        // ✅ TextViews pe set kar
        cafeName.setText(adminName);
        compName.setText(companyName);
        compEmail.setText(email);
        expiryDate.setText(formattedDate);
    }
}
