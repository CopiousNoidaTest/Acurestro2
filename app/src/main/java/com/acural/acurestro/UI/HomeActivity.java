    package com.acural.acurestro.UI;

    import android.Manifest;
    import android.animation.ValueAnimator;
    import android.app.ComponentCaller;
    import android.bluetooth.BluetoothAdapter;
    import android.bluetooth.BluetoothDevice;
    import android.bluetooth.BluetoothSocket;
    import android.content.Intent;
    import android.content.SharedPreferences;
    import android.content.pm.PackageManager;
    import android.graphics.Bitmap;
    import android.graphics.drawable.Drawable;
    import android.os.Build;
    import android.os.Bundle;
    import android.text.Html;
    import android.util.Log;
    import android.view.Menu;
    import android.view.MenuItem;
    import android.view.View;
    import android.view.animation.AlphaAnimation;
    import android.view.animation.Animation;
    import android.view.animation.AnimationSet;
    import android.view.animation.BounceInterpolator;
    import android.view.animation.ScaleAnimation;
    import android.widget.FrameLayout;
    import android.widget.ImageView;
    import android.widget.LinearLayout;
    import android.widget.TextView;
    import android.widget.Toast;

    import androidx.annotation.NonNull;
    import androidx.annotation.Nullable;
    import androidx.annotation.RequiresPermission;
    import androidx.appcompat.app.AlertDialog;
    import androidx.appcompat.app.AppCompatActivity;
    import androidx.appcompat.widget.Toolbar;
    import androidx.constraintlayout.widget.ConstraintLayout;
    import androidx.core.app.ActivityCompat;
    import androidx.core.content.ContextCompat;
    import androidx.core.graphics.Insets;
    import androidx.core.view.GravityCompat;
    import androidx.core.view.OnApplyWindowInsetsListener;
    import androidx.core.view.ViewCompat;
    import androidx.core.view.WindowInsetsCompat;
    import androidx.drawerlayout.widget.DrawerLayout;

    import com.acural.acurestro.Api.RetrofitClient;
    import com.acural.acurestro.MainActivity;
    import com.acural.acurestro.R;
    import com.acural.acurestro.adapter.PendingOrderAdapter;
    import com.acural.acurestro.adapter.RecentOrdersAdapter;
    import com.acural.acurestro.model.CategoriesResponse;
    import com.acural.acurestro.utils.SharedPreManager;
    import com.airbnb.lottie.LottieAnimationView;
    import com.bumptech.glide.Glide;
    import com.bumptech.glide.request.target.CustomTarget;
    import com.bumptech.glide.request.transition.Transition;
    import com.google.android.material.bottomsheet.BottomSheetBehavior;
    import com.google.android.material.bottomsheet.BottomSheetDialog;
    import com.google.android.material.navigation.NavigationView;
    import com.google.gson.Gson;

    import java.io.File;
    import java.io.FileOutputStream;
    import java.io.IOException;
    import java.io.OutputStream;
    import java.util.List;
    import java.util.Set;
    import java.util.UUID;
    import java.util.concurrent.TimeUnit;

    import retrofit2.Call;
    import retrofit2.Callback;
    import retrofit2.Response;

    public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

        private DrawerLayout drawerLayout;
        LinearLayout strOrder, recentOrder, ordHistory, ordReport;
        NavigationView settingView;
        //    ImageView logButton;

        private static final int REQUEST_BLUETOOTH_CONNECT_PERMISSION = 2;
        private BluetoothDevice innerPrinterDevice;
        private BluetoothSocket bluetoothSocket;
        private OutputStream outputStream;
        private boolean isPrinterConnected = false;
        private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");


        private static final String KEY_TEMP_CODE = "TEMP_ORDER_CODE";
        private static final String KEY_TEMP_USED = "TEMP_ORDER_USED";
        private static final String PREFS_NAME = "AppPrefs";
        private static final String KEY_USER_NAME = "userName";
        private static final String KEY_USER_CITY = "USER_CITY";
        private static final String KEY_USER_PHONE_NO = "userPhoneNo";
        private static final String KEY_COMPANY_NAME = "companyName";
        private static final String KEY_USER_ADDRESS = "userAddress";
        private static final String KEY_COMPANY_LOGO = "companyLogo";
        private static final String KEY_USER_EMAIL_ID = "USER_EMAIL_ID";
        private LottieAnimationView lottieProgress;
        private TextView tvDownloadProgress;
        private int totalImagesToDownload = 0;
        private int imagesDownloaded = 0;
        private static final String TEMP_PREFS = "TempOrderPrefs";

        private View viewBlocker;
        private BluetoothAdapter bluetoothAdapter;
        private static final int REQUEST_ENABLE_BT = 1;
        private SharedPreManager sharedPreManager;
        LottieAnimationView startOrderAnim, recentOrderAnim, orderHistoryAnim, reportAnim;
        String mac1;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_home);

            ConstraintLayout mainContent = findViewById(R.id.main);
            ViewCompat.setOnApplyWindowInsetsListener(mainContent, new OnApplyWindowInsetsListener() {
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

            strOrder = findViewById(R.id.btnStartOrder);
            recentOrder= findViewById(R.id.btnRecentOrder);
            ordHistory= findViewById(R.id.btnOrderHistory);
            ordReport= findViewById(R.id.btnReport);
            //logButton= findViewById(R.id.imgHomeBack);
            lottieProgress = findViewById(R.id.lottieProgress);
            tvDownloadProgress = findViewById(R.id.tvDownloadProgress);
            viewBlocker = findViewById(R.id.viewBlocker);
            startOrderAnim= findViewById(R.id.lottieStartAnim);
            recentOrderAnim= findViewById(R.id.lottieRecentAnim);
            orderHistoryAnim= findViewById(R.id.lottieHistoryAnim);
            reportAnim= findViewById(R.id.lottieReportAnime);
            sharedPreManager = new SharedPreManager(this);
            // 🔹 Start all animations continuously
            sharedPreManager.setBoolean("tableBookingFirst", false);
            startIdleAnimations();

            // 🔹 Button Clicks
            strOrder.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, StartOrderActivity.class);
                RecentOrdersAdapter.type = "";
                PendingOrderAdapter.saveordername.clear();
                startActivity(intent);
                sharedPreManager.setBoolean("tableBookingFirst", false);
                SharedPreferences tempPrefs1 = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);

                tempPrefs1.edit()
                        .putBoolean(KEY_TEMP_USED, true)
                        .apply();
            });

            recentOrder.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, RecentOrderActivity.class);
                RecentOrdersAdapter.type = "";
                startActivity(intent);
            });

           /* ordHistory.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, OrderHistoryActivity.class);
                RecentOrdersAdapter.type = "";
                startActivity(intent);
            });
    */
            ordReport.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, ReportActivity.class);
                RecentOrdersAdapter.type = "";
                startActivity(intent);
            });

            ordHistory.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent= new Intent(HomeActivity.this, OrderHistoryActivity.class);
                    RecentOrdersAdapter.type="";
                    startActivity(intent);
                }
            });

            recentOrder.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent= new Intent(HomeActivity.this, RecentOrderActivity.class);
                    RecentOrdersAdapter.type="";
                    startActivity(intent);
                }
            });

            // Start Order button click event
            strOrder.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, StartOrderActivity.class);
                    RecentOrdersAdapter.type="";
                    PendingOrderAdapter.saveordername.clear();
                    startActivity(intent);
                }
            });

            ordReport.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent= new Intent(HomeActivity.this, ReportActivity. class);
                    RecentOrdersAdapter.type="";
                    startActivity(intent);
                }
            });

           //        logButton.setOnClickListener(v -> performLogout());

            // Setup Toolbar
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);

            // Setup Drawer Layout
            drawerLayout = findViewById(R.id.drawer_layout);
            settingView = findViewById(R.id.nav_view);
            settingView.setNavigationItemSelectedListener(this);

            View headerView = settingView.getHeaderView(0); // 0th index ka headerView uthao
            TextView tvUserName = headerView.findViewById(R.id.tvUserName);

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String userName = prefs.getString(KEY_USER_NAME, "N/A");

            tvUserName.setText(userName); // Set naam to header

            // 👇 Check if parentId is passed (from login)
            String parentId = getIntent().getStringExtra("parent_id");
            if (parentId != null && !parentId.isEmpty()) {
                downloadProductData(parentId); // ✅ this will show animation and download
            }
            attemptBluetoothConnection();
        }

        // 🔥 Continuous idle animation method
        private void startIdleAnimations() {
            startOrderAnim.setRepeatCount(ValueAnimator.INFINITE);
            startOrderAnim.playAnimation();

            recentOrderAnim.setRepeatCount(ValueAnimator.INFINITE);
            recentOrderAnim.playAnimation();

            orderHistoryAnim.setRepeatCount(ValueAnimator.INFINITE);
            orderHistoryAnim.playAnimation();

            reportAnim.setRepeatCount(ValueAnimator.INFINITE);
            reportAnim.playAnimation();
        }

        @Override
        public boolean onCreateOptionsMenu(Menu menu) {
            getMenuInflater().inflate(R.menu.toolbar_menu, menu); // Create menu with an icon
            return true;
        }

        @Override
        public boolean onOptionsItemSelected(@NonNull MenuItem item) {
            if (item.getItemId() == R.id.menu_drawer_icon) {
                drawerLayout.openDrawer(GravityCompat.END); // Open drawer from the right side
                return true;
            }
            return super.onOptionsItemSelected(item);
        }

        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem item) {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                // Handle Home Click
            } else if (id == R.id.nav_profile) {
                showProfileBottomSheet();
            } else if (id == R.id.nav_settings) {
                // Handle Settings Click
            } else if (id == R.id.nav_logout) {
                performLogout(); // 🔥 Call logout method
            }


            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        }


        private void performLogout() {
            SharedPreferences preferences = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();

            editor.clear(); // Poora SharedPreferences clear karna
            editor.apply();

            Log.d("LOGOUT_CHECK", "User logged out. isLoggedIn: " + preferences.getBoolean("isLoggedIn", false));

            Intent intent = new Intent(HomeActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }


        // Handle back button press
        @Override
        public void onBackPressed() {
            super.onBackPressed();
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Exit App");
            builder.setMessage("Are you sure you want to exit?");

            builder.setPositiveButton("Yes", (dialog, which) -> {
                finishAffinity(); // Exit the app completely
            });

            builder.setNegativeButton("No", (dialog, which) -> {
                dialog.dismiss(); // Dismiss the dialog, do nothing
            });

            AlertDialog alertDialog = builder.create();
            alertDialog.show();
        }


        private void downloadProductData(String parentId) {
            // First check if we need to download at all
            if (!shouldDownloadNewData(parentId)) {
                return;
            }

            lottieProgress.setVisibility(View.VISIBLE);
            tvDownloadProgress.setVisibility(View.VISIBLE);
            viewBlocker.setVisibility(View.VISIBLE);
            lottieProgress.playAnimation();
            tvDownloadProgress.setText("Downloading 0%");

            RetrofitClient.getApiService().categoryData(Integer.parseInt(parentId)).enqueue(new Callback<CategoriesResponse>() {
                @Override
                public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        CategoriesResponse fullResponse = response.body();

                        // ✅ Log complete API response as JSON
                        try {
                            String jsonResponse = new Gson().toJson(fullResponse);
                            Log.d("API_SUCCESS", "Full Response: " + jsonResponse);
                        } catch (Exception e) {
                            Log.e("API_LOG_ERROR", "Failed to convert response to JSON", e);
                        }

                        // Calculate hash of new data
                        String newDataHash = calculateDataHash(fullResponse);
                        String lastDataHash = getLastDataHash(parentId);

                        Log.d("LOCAL_STORE", "Parent ID: " + parentId);
                        Log.d("LOCAL_STORE", "New Data Hash: " + newDataHash);
                        Log.d("LOCAL_STORE", "Last Data Hash: " + lastDataHash);

                        // Only proceed if data has changed
                        if (!newDataHash.equals(lastDataHash)) {
                            Log.d("LOCAL_STORE", "✅ Data changed - saving new data and downloading images...");
                            saveDataAndDownloadImages(fullResponse, parentId);
                            saveLastDataHash(parentId, newDataHash);
                        } else {
                            Log.d("LOCAL_STORE", "✅ Data unchanged - no download needed");
                            hideProgressUI();
                        }
                    } else {
                        Log.e("LOCAL_STORE", "❌ API response invalid | Code: " + response.code() + " | Message: " + response.message());
                        if (response.errorBody() != null) {
                            try {
                                Log.e("LOCAL_STORE", "Error Body: " + response.errorBody().string());
                            } catch (Exception e) {
                                Log.e("LOCAL_STORE", "Failed to read error body", e);
                            }
                        }
                        hideProgressUI();
                    }
                }


                @Override
                public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                    Log.e("LOCAL_STORE", "❌ Product data fetch failed: " + t.getMessage());
                    hideProgressUI();
                }
            });
        }

        // Helper method to hide progress UI
        private void hideProgressUI() {
            runOnUiThread(() -> {
                lottieProgress.setVisibility(View.GONE);
                tvDownloadProgress.setVisibility(View.GONE);
                viewBlocker.setVisibility(View.GONE);
                lottieProgress.cancelAnimation();
            });
        }

        // Check if we should attempt to download new data
        private boolean shouldDownloadNewData(String parentId) {
            SharedPreferences prefs = getSharedPreferences("DownloadPrefs", MODE_PRIVATE);
            long lastDownloadTime = prefs.getLong("last_download_time_" + parentId, 0);

            // Only download if it's been more than 24 hours since last download
            return System.currentTimeMillis() - lastDownloadTime > TimeUnit.HOURS.toMillis(24);
        }

        // Calculate a hash of the data to detect changes
        private String calculateDataHash(CategoriesResponse response) {
            Gson gson = new Gson();
            String json = gson.toJson(response);
            return String.valueOf(json.hashCode());
        }

        // Get last stored data hash
        private String getLastDataHash(String parentId) {
            SharedPreferences prefs = getSharedPreferences("DownloadPrefs", MODE_PRIVATE);
            return prefs.getString("last_data_hash_" + parentId, "");
        }

        // Save the last data hash
        private void saveLastDataHash(String parentId, String hash) {
            SharedPreferences prefs = getSharedPreferences("DownloadPrefs", MODE_PRIVATE);
            prefs.edit()
                    .putString("last_data_hash_" + parentId, hash)
                    .putLong("last_download_time_" + parentId, System.currentTimeMillis())
                    .apply();
        }

        // Extract the data saving and image downloading logic
        private void saveDataAndDownloadImages(CategoriesResponse fullResponse, String parentId) {
            // ✅ Save entire JSON locally
            Gson gson = new Gson();
            String json = gson.toJson(fullResponse);

            try {
                FileOutputStream fos = openFileOutput("product_data.json", MODE_PRIVATE);
                fos.write(json.getBytes());
                fos.close();

                Log.d("LOCAL_STORE", "✅ Full product data saved locally");
                Log.d("LOCAL_PATH", "Saved JSON path: " + getFilesDir() + "/product_data.json");

            } catch (IOException e) {
                e.printStackTrace();
                Log.e("LOCAL_STORE", "❌ Failed to save product data: " + e.getMessage());
                return;
            }

            // ✅ Count total images
            totalImagesToDownload = 0;
            imagesDownloaded = 0;

            List<CategoriesResponse.BestSaller> bestSeller = fullResponse.getBestSaller();
            if (bestSeller != null) {
                totalImagesToDownload += bestSeller.size();
            }

            List<CategoriesResponse.Datum> categories = fullResponse.getData();
            if (categories != null) {
                for (CategoriesResponse.Datum category : categories) {
                    List<CategoriesResponse.Datum.Subcategory> subcategories = category.getSubcategories();
                    if (subcategories != null) {
                        for (CategoriesResponse.Datum.Subcategory subcategory : subcategories) {
                            if (subcategory.getProducts() != null) {
                                totalImagesToDownload += subcategory.getProducts().size();
                            }
                        }
                    }
                }
            }

            // ✅ Start image download after count
            if (bestSeller != null) {
                for (CategoriesResponse.BestSaller product : bestSeller) {
                    downloadImage(product.getImage(), product.getId());
                }
            }

            if (categories != null) {
                for (CategoriesResponse.Datum category : categories) {
                    List<CategoriesResponse.Datum.Subcategory> subcategories = category.getSubcategories();
                    if (subcategories != null) {
                        for (CategoriesResponse.Datum.Subcategory subcategory : subcategories) {
                            List<CategoriesResponse.Datum.Subcategory.Product> products = subcategory.getProducts();
                            if (products != null) {
                                for (CategoriesResponse.Datum.Subcategory.Product product : products) {
                                    downloadImage(product.getImage(), product.getId());
                                }
                            }
                        }
                    }
                }
            }
        }

        private void downloadImage(String imageUrl, int productId) {
            Glide.with(getApplicationContext())
                    .asBitmap()
                    .load(imageUrl)
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            new Thread(() -> {
                                File directory = new File(getFilesDir(), "product_images");
                                if (!directory.exists()) directory.mkdir();

                                File file = new File(directory, productId + ".png");
                                try (FileOutputStream out = new FileOutputStream(file)) {
                                    resource.compress(Bitmap.CompressFormat.PNG, 100, out);
                                    Log.d("IMG_DOWNLOAD", "✅ Image saved for ID: " + productId);
                                } catch (IOException e) {
                                    Log.e("IMG_DOWNLOAD", "❌ Failed to save image: " + e.getMessage());
                                }

                                runOnUiThread(() -> {
                                    updateProgress(); // ✅ handles % & Lottie
                                });
                            }).start();
                        }

                        @Override
                        public void onLoadFailed(@Nullable Drawable errorDrawable) {
                            Log.e("IMG_DOWNLOAD", "❌ Glide failed for ID: " + productId);
                            runOnUiThread(() -> {
                                updateProgress(); // ✅ still run to keep count moving
                            });
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {}
                    });
        }

        private void updateProgress() {
            imagesDownloaded++;
            int percent = (int) ((imagesDownloaded * 100.0f) / totalImagesToDownload);

            tvDownloadProgress.setText(Html.fromHtml(
                    "📥 <font color='#FF000000'>Downloading..</font><font color='#076CB8'><b>" + percent + "%</b></font>"
            ));

            AnimationSet animationSet = new AnimationSet(true);

    // 💥 Scale Effect
            ScaleAnimation scale = new ScaleAnimation(
                    0.9f, 1.1f, 0.9f, 1.1f,
                    Animation.RELATIVE_TO_SELF, 0.5f,
                    Animation.RELATIVE_TO_SELF, 0.5f);
            scale.setDuration(300);

    // 💫 Alpha Fade-in (optional)
            AlphaAnimation fadeIn = new AlphaAnimation(0.7f, 1f);
            fadeIn.setDuration(300);

    // 🧨 Add bounce effect using Interpolator
            scale.setInterpolator(new BounceInterpolator());

    // Add all to set
            animationSet.addAnimation(scale);
            animationSet.addAnimation(fadeIn);

            tvDownloadProgress.startAnimation(animationSet);

            if (imagesDownloaded == totalImagesToDownload) {
                lottieProgress.cancelAnimation();
                lottieProgress.setVisibility(View.GONE);
                tvDownloadProgress.setVisibility(View.GONE);
                viewBlocker.setVisibility(View.GONE);
                Toast.makeText(HomeActivity.this, "✅ All product images downloaded", Toast.LENGTH_LONG).show();
            }
        }


        @Override
        protected void onResume() {
            super.onResume();

            // ✅ Restart animations when returning to home
            startIdleAnimations();

            // ✅ Clear SharedPreferences
            SharedPreferences prefs = getSharedPreferences("ProductPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear(); // Sab remove kar dega
            editor.apply();
            sharedPreManager.setBoolean("tableBookingFirst", false);
            Log.d("SelectedProduct", "Cleared all product data on Activity A");
            SharedPreferences prefs12 = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
            mac1 = prefs12.getString("selected_printer_mac", null);
            attemptBluetoothConnection();
        }

        private void showProfileBottomSheet() {

            BottomSheetDialog sheetDialog = new BottomSheetDialog(this);
            View view = getLayoutInflater().inflate(R.layout.profile_bottomsheet, null);
            sheetDialog.setContentView(view);

            sheetDialog.setOnShowListener(dialog -> {
                BottomSheetDialog d = (BottomSheetDialog) dialog;
                FrameLayout bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                if (bottomSheet != null) {
                    BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                    behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                    behavior.setSkipCollapsed(true);
                }
            });

            // 🔥 Views
            ImageView imgProfile = view.findViewById(R.id.imgProfile);
            TextView tvName = view.findViewById(R.id.tvName);
            TextView tvEmail = view.findViewById(R.id.tvEmail);
            TextView tvPhone = view.findViewById(R.id.tvPhone);
            TextView tvCity = view.findViewById(R.id.tvCity);
            TextView tvAddress = view.findViewById(R.id.tvAddress);
            TextView compName = view.findViewById(R.id.tvCompName);
            View btnLogout = view.findViewById(R.id.btnLogout);

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

            // 🔥 Dynamic set
            tvName.setText(prefs.getString(KEY_USER_NAME, "N/A"));
            tvEmail.setText(prefs.getString(KEY_USER_EMAIL_ID, "N/A"));
            tvPhone.setText(prefs.getString(KEY_USER_PHONE_NO, "N/A"));
            tvCity.setText(prefs.getString(KEY_USER_CITY, "N/A"));
            tvAddress.setText(prefs.getString(KEY_USER_ADDRESS, "N/A"));
            compName.setText(prefs.getString(KEY_COMPANY_NAME, "N/A"));

            // 🔥 Image
            String imageUrl = prefs.getString(KEY_COMPANY_LOGO, "");
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.pro)
                    .into(imgProfile);

            btnLogout.setOnClickListener(v -> {
                performLogout();
                sheetDialog.dismiss();
            });

            sheetDialog.show();
        }
        private void attemptBluetoothConnection() {
            bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            if (bluetoothAdapter == null) {
                Toast.makeText(this, "Bluetooth is not supported on this device", Toast.LENGTH_LONG).show();
                return;
            }

            if (!bluetoothAdapter.isEnabled()) {
                Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
            } else {
                checkBluetoothConnectPermissionAndConnect();
            }
        }
        @Override
        public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data, @NonNull ComponentCaller caller) {
            super.onActivityResult(requestCode, resultCode, data, caller);
            if (requestCode == REQUEST_ENABLE_BT) {
                if (resultCode == RESULT_OK) {
                    checkBluetoothConnectPermissionAndConnect();
                } else {
                    Toast.makeText(this, "Bluetooth enabling was cancelled", Toast.LENGTH_SHORT).show();
                }
            }
        }
        private void checkBluetoothConnectPermissionAndConnect() {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, REQUEST_BLUETOOTH_CONNECT_PERMISSION);
            } else {
                if (isInnerPrinterAvailable()) {
                   //connectToInnerPrinter();
                   // connectSelectedPrinter(mac1);

                } else {
                    Toast.makeText(this, "Inner printer not available", Toast.LENGTH_SHORT).show();
                }
            }
        }
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        private boolean isInnerPrinterAvailable() {
            innerPrinterDevice = findPrinterDevice();
            return innerPrinterDevice != null;
        }
        private BluetoothDevice findPrinterDevice() {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                        != PackageManager.PERMISSION_GRANTED) {

                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.BLUETOOTH_CONNECT},
                            1001); // any request code

                    return null; // 🔧 FIX: return null instead of return;
                }
            }

            if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
                return null;
            }

            Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
            if (pairedDevices == null || pairedDevices.isEmpty()) {
                return null;
            }

            // Try to find a device that looks like a printer
            for (BluetoothDevice device : pairedDevices) {
                String deviceName = device.getName();
                if (deviceName != null && (deviceName.contains("Printer") ||
                        deviceName.contains("POS") ||
                        deviceName.contains("Print"))) {
                    Log.d("PRINTER_FOUND", "Using printer: " + deviceName + " MAC: " + device.getAddress());
                    return device;
                }
            }

            // If no printer found with keywords, just use the first device
            BluetoothDevice firstDevice = pairedDevices.iterator().next();
            Log.d("PRINTER_FALLBACK", "Using first paired device as printer: " +
                    firstDevice.getName() + " MAC: " + firstDevice.getAddress());
            return firstDevice;
        }

        /*@RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        private void connectToInnerPrinter() {

            new Thread(() -> {
                try {

                    // ⭐ If global connection exists, verify socket is really connected
                    if (BluetoothUtil.globalConnected &&
                            BluetoothUtil.globalSocket != null &&
                            BluetoothUtil.globalSocket.isConnected() &&
                            BluetoothUtil.globalOut != null) {

                        bluetoothSocket = BluetoothUtil.globalSocket;
                        outputStream = BluetoothUtil.globalOut;
                        isPrinterConnected = true;

                        runOnUiThread(() ->
                                Toast.makeText(this, "Printer Already Connected", Toast.LENGTH_SHORT).show()
                        );
                        return;
                    }

                    // ⭐ No valid connection – reset flags
                    BluetoothUtil.globalConnected = false;
                    BluetoothUtil.globalSocket = null;
                    BluetoothUtil.globalOut = null;
                    isPrinterConnected = false;


                    // ⭐ MAC retrieve
                    SharedPreferences prefs = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                    String mac = prefs.getString("selected_printer_mac", "");

                    if (mac == null || mac.isEmpty()) {
                        runOnUiThread(() ->
                                Toast.makeText(this, "Please select a printer", Toast.LENGTH_SHORT).show()
                        );
                        return;
                    }

                    BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
                    BluetoothDevice device = adapter.getRemoteDevice(mac);

                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                        // TODO: Consider calling
                        //    ActivityCompat#requestPermissions
                        // here to request the missing permissions, and then overriding
                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                        //                                          int[] grantResults)
                        // to handle the case where the user grants the permission. See the documentation
                        // for ActivityCompat#requestPermissions for more details.
                        return;
                    }
                    if (adapter.isDiscovering()) adapter.cancelDiscovery();

                    bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID);

                    // ⭐ REAL connect (blocking call)
                    bluetoothSocket.connect();

                    outputStream = bluetoothSocket.getOutputStream();

                    // ⭐ SAVE globally after success
                    BluetoothUtil.globalSocket = bluetoothSocket;
                    BluetoothUtil.globalOut = outputStream;
                    BluetoothUtil.globalConnected = true;

                    isPrinterConnected = true;

                    runOnUiThread(() ->
                            Toast.makeText(this, "Printer Connected", Toast.LENGTH_SHORT).show()
                    );

                } catch (Exception e) {

                    // ⭐ If fail → hard reset
                    BluetoothUtil.globalConnected = false;
                    BluetoothUtil.globalSocket = null;
                    BluetoothUtil.globalOut = null;
                    isPrinterConnected = false;

                    runOnUiThread(() ->
                            Toast.makeText(this, "Connect failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
                }
            }).start();
        }
    */


        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        private void connectToInnerPrinter() {
            if (isPrinterConnected || outputStream != null) return;

            innerPrinterDevice = findPrinterDevice();
            if (innerPrinterDevice == null) {
                Toast.makeText(this, "No paired printer found", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                bluetoothSocket = innerPrinterDevice.createRfcommSocketToServiceRecord(SPP_UUID);
                bluetoothSocket.connect();
                outputStream = bluetoothSocket.getOutputStream();
                isPrinterConnected = true;

                // Log successful connection
                Log.d("PRINTER_CONNECTED", "Connected to: " + innerPrinterDevice.getName() +
                        " MAC: " + innerPrinterDevice.getAddress());

            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to connect to printer", Toast.LENGTH_SHORT).show();
            }
        }
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        private BluetoothSocket createSocket(BluetoothDevice device) throws Exception {

            try {
                return device.createRfcommSocketToServiceRecord(
                        UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
                );
            } catch (Exception e) {
                // Fallback (stable)
                return (BluetoothSocket) device.getClass()
                        .getMethod("createRfcommSocket", int.class)
                        .invoke(device, 1);
            }
        }

       @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
       private void connectSelectedPrinter(String macAddress) {

           new Thread(() -> {
               try {
                   BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
                   BluetoothDevice device = null;

                   for (BluetoothDevice d : adapter.getBondedDevices()) {
                       if (d.getAddress().equals(macAddress)) {
                           device = d;
                           break;
                       }
                   }

                   if (device == null) return;

                   BluetoothSocket socket =
                           device.createRfcommSocketToServiceRecord(SPP_UUID);

                   adapter.cancelDiscovery();
                   socket.connect();

                 //  PrinterManager.getInstance().setSocket(socket);

                   runOnUiThread(() ->
                           Toast.makeText(this,
                                   "Printer connected",
                                   Toast.LENGTH_SHORT).show()
                   );

               } catch (IOException e) {
                   e.printStackTrace();
               }
           }).start();
       }

    }