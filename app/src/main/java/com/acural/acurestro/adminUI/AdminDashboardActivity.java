package com.acural.acurestro.adminUI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.acural.acurestro.MainActivity;
import com.acural.acurestro.R;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.android.material.button.MaterialButton;

import de.hdodenhof.circleimageview.CircleImageView;

public class AdminDashboardActivity extends AppCompatActivity {

    MaterialButton myAccount, profile, settings, reports, itemMaster, inverntory, barcodePrint, logOutAdmin, coupon, printerSetting;
    TextView enquiry, adminID, cmpName;
    CircleImageView adminProfileImage;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_PROFILE = "admin_ProfilePhoto";
    public static final String KEY_ADMIN_ID = "admin_id";
    private static final String KEY_ADMIN_COMPANY_NAME = "COMP_NAME";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);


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


        myAccount= findViewById(R.id.btnAccount);
        profile= findViewById(R.id.btnProfile);
        settings= findViewById(R.id.btnSetting);
        reports= findViewById(R.id.btnReports);
        itemMaster= findViewById(R.id.btnItemMaster);
        inverntory= findViewById(R.id.btnInventory);
        barcodePrint= findViewById(R.id.btnBarcodePrint);
        logOutAdmin= findViewById(R.id.btnLogout);
        coupon= findViewById(R.id.btnCoupon);
        enquiry= findViewById(R.id.tvEnquiry);
        printerSetting= findViewById(R.id.btnPrinterSetting);
        adminProfileImage= findViewById(R.id.adminProfileImage);
        adminID= findViewById(R.id.tvAdminId);
        cmpName= findViewById(R.id.tvCompanyName);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminProfile = prefs.getString(KEY_ADMIN_PROFILE, null);
        String adminId = prefs.getString(KEY_ADMIN_ID, null);
        String adminCmpName = prefs.getString(KEY_ADMIN_COMPANY_NAME, null);

        if (adminProfile != null) {
            adminProfile = adminProfile.replace("+", "%20");
            if (!adminProfile.contains("format=png")) {
                adminProfile += "&format=png";
            }
        }

        adminID.setText(adminId);
        cmpName.setText(adminCmpName);

        Log.d("ADMIDPHOTO","ADMIN_PHOT0: "+ adminProfile);
        Log.d("ADMIDPHOTO","ADMIN_PHOT0: "+ adminCmpName);


        Glide.with(this)
                .asBitmap() // 👈 Force Glide to treat it as image
                .load(adminProfile + "&format=png") // 👈 Always add this
                .placeholder(R.drawable.korea)
                .error(R.drawable.ic_launcher_background)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(adminProfileImage);

        printerSetting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(AdminDashboardActivity.this, PrinterSettingActivity.class);
                startActivity(intent);
            }
        });

        enquiry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Yahan apna business WhatsApp number daal (country code ke sath, + mat likhna)
                String phoneNumber = "919958596363"; // Example: India number (+91) 9876543210
                String message = "Hello, I have an enquiry regarding your services.";

                try {
                    // WhatsApp URL with message
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("https://wa.me/" + phoneNumber + "?text=" + Uri.encode(message)));
                    startActivity(intent);
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(AdminDashboardActivity.this, "WhatsApp not installed on this device.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        myAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(AdminDashboardActivity.this, MyAccountActivity.class);
                startActivity(intent);
            }
        });

        profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(AdminDashboardActivity.this, ProfileActivity.class);
                startActivity(intent);
            }
        });

        settings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(AdminDashboardActivity.this, SettingsActivity.class);
                startActivity(intent);
            }
        });

        reports.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(AdminDashboardActivity.this, ReportsActivity.class);
                startActivity(intent);
            }
        });

        inverntory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(AdminDashboardActivity.this, InventoryActivity.class);
                startActivity(intent);
            }
        });

        logOutAdmin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences preferences = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = preferences.edit();

                editor.clear(); // Poora SharedPreferences clear karna
                editor.apply();

                Log.d("LOGOUT_CHECK", "Admin logged out. isLoggedIn: " + preferences.getBoolean("isLoggedIn", false));

                Intent intent = new Intent(AdminDashboardActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        barcodePrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(AdminDashboardActivity.this, BarcodeActivity.class);
                startActivity(intent);
            }
        });

        coupon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(AdminDashboardActivity.this, AdminCouponActivity.class);
                startActivity(intent);
            }
        });

        itemMaster.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(AdminDashboardActivity.this, ItemMasterActivity.class);
                startActivity(intent);
            }
        });
    }

}