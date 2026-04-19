package com.acural.acurestro;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.UI.HomeActivity;
import com.acural.acurestro.adminModel.AdminHeaderFooter;
import com.acural.acurestro.adminModel.LoginResponseAdmin;
import com.acural.acurestro.adminModel.PaymentGetResponse;
import com.acural.acurestro.adminUI.AdminDashboardActivity;
import com.acural.acurestro.model.HeaderFooterResponse;
import com.acural.acurestro.model.LoginResponse;
import com.acural.acurestro.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_USER_TYPE = "user_type";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_PARENT_ID = "parentId";
    private static final String KEY_USER_ADDRESS = "userAddress";
    private static final String KEY_USER_PHONE_NO = "userPhoneNo";
    private static final String KEY_COMPANY_NAME = "companyName";
    private static final String KEY_COMPANY_LOGO = "companyLogo";
    private static final String KEY_RESTROTYPE = "restroTYPE";
    private static final String KEY_GST_NO = "gstNo";
    private static final String KEY_ADMIN_COMPANY_NAME = "COMP_NAME";
    private static final String KEY_ADMIN_TOKEN_NO = "TOKEN_ID";
    private static final String KEY_ADMIN_EMAILID = "EMAIL_ID";
    private static final String KEY_MEMBERSHIP_EXPIRE_AT = "MEMBERSHIP_DATE";
    private static final String KEY_ADMIN_NAME = "admin_name";
    private static final String KEY_USER_TOKEN_NO = "USER_TOKEN_ID";
    private static final String KEY_USER_EMAIL_ID = "USER_EMAIL_ID";
    private static final String KEY_USER_GST_TYPE = "USER_GST_TYPE";
    private static final String KEY_USER_GST_RATE = "USER_GST_RATE";
    private static final String KEY_USER_OUTLET_ADDRESS_SECOND = "KEY_USER_OUTLET_ADDRESS_SECOND";
    private static final String KEY_USER_OUTLET_ADDRESS_THIRD = "KEY_USER_OUTLET_ADDRESS_THIRD";
    private static final String KEY_USER_ID = "USER_ID";
    private static final String KEY_OUTLET_STATE = "KEY_OUTLET_STATE";
    private static final String KEY_OUTLET_CITY = "KEY_OUTLET_CITY";
    private static final String KEY_USER_OUTLET_ADDRESS = "USER_OUTLET_address";
    private static final String KEY_USER_STATE = "USER_STATE";
    private static final String KEY_USER_CITY = "USER_CITY";
    private static final String KEY_OUTLET_ID = "outlet_id";
    public static final String KEY_ADMIN_ID = "admin_id";
    public static final String KEY_ADMIN_PROFILE = "admin_ProfilePhoto";
    private static final String KEY_LOGIN_DATE = "login_date";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_HEADER_TEXT = "header_text";
    private static final String KEY_FOOTER_TEXT = "footer_text";
    private static final String KEY_HEADER_TEMPLATE_TEXT = "headerTemplate_text";
    private static final String KEY_FOOTER_TEMPLATE_TEXT = "footerTemplate_text";

    private ProgressBar progressBar;


//    private int totalImagesToDownload = 0;
//    private int imagesDownloaded = 0;
//
//    // Add at top:
//    private LottieAnimationView lottieProgress;
//    private TextView tvDownloadProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 👇 YAHI PE CALL KAR
        if (!isNetworkAvailable(this)) {
            Log.d("NETWORK_STATUS", "🚫 No Internet. Will load from local storage");
        } else {
            Log.d("NETWORK_STATUS", "✅ Internet is available. Fetching from API");
        }

        progressBar = findViewById(R.id.progress_bar);

        SessionManager sessionManager = new SessionManager(this);
        LoginResponse response = sessionManager.getUserResponse();

        if (response != null) {
            Log.d("SESSION_CHECK", "Full User Response: " + new Gson().toJson(response));

            String parentId = sessionManager.getParentId();
            Log.d("SESSION_PARENT", "Retrieved Parent ID: " + parentId);
        } else {
            Log.d("SESSION_CHECK", "No data found in SharedPreferences");
        }

        if (response != null) {
            Log.d("SESSION_CHECK", "Full User Response: " + new Gson().toJson(response));

            String userId = sessionManager.getUserId();
            Log.d("SESSION_PARENT", "Retrieved user ID: " + userId);
        } else {
            Log.d("SESSION_CHECK", "No data found in SharedPreferences");
        }

        if (shouldLogout()) {
            logoutUser();
        } else {
            checkLoginStatus();
        }

        EditText usernameEditText = findViewById(R.id.username_edit_text);
        EditText passwordEditText = findViewById(R.id.password_edit_text);
        Button loginButton = findViewById(R.id.login_button);

//        lottieProgress = findViewById(R.id.lottieProgress);
//        tvDownloadProgress = findViewById(R.id.tvDownloadProgress);

        loginButton.setOnClickListener(v -> {
            String username = usernameEditText.getText().toString();
            String password = passwordEditText.getText().toString();
            progressBar.setVisibility(View.VISIBLE);
            performLogin(username, password);
        });

        printSavedProductData();

    }



    private void checkLoginStatus() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String userType = sharedPreferences.getString(KEY_USER_TYPE, "");

        if ("admin".equals(userType)) {
            startActivity(new Intent(MainActivity.this, AdminDashboardActivity.class));
            finish();
        } else if ("user".equals(userType)) {
            startActivity(new Intent(MainActivity.this, HomeActivity.class));
            finish();
        }
    }


    private void performLogin(String username, String password) {
        RetrofitClient.getApiService().loginData(username, password).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    if (loginResponse.getUser() != null) {
                        SessionManager sessionManager = new SessionManager(MainActivity.this);
                        sessionManager.saveUserResponse(loginResponse);

                        String cashierName = loginResponse.getUser().getName();
                        String address = loginResponse.getUser().getAddress();
                        String phone = loginResponse.getUser().getPhone();
                        String restroType = loginResponse.getAdminDetails().getShopType();
                        String gstNo = loginResponse.getAdminDetails().getGstNumber();
                        String companyName = loginResponse.getAdminDetails().getCompanyName();
                        String compantyLogo = loginResponse.getCompanyLogo();
                        String outletId = loginResponse.getUser().getOutletId();
                        String city = loginResponse.getUser().getCity();
                        String state = loginResponse.getUser().getState();
                        String parentId = loginResponse.getUser().getParentIdAsString();
                        String token_id= loginResponse.getToken();
                        String email_id= loginResponse.getUser().getEmail();
                        int user_id= loginResponse.getUser().getId();
                        String outlet_address= loginResponse.getOutletDetails().getAddress();
                        String outlet_address_second= loginResponse.getOutletDetails().getAddress2();
                        String outlet_address_third= loginResponse.getOutletDetails().getAddress3();
                        String outlet_state= loginResponse.getOutletDetails().getState();
                        String outlet_city= loginResponse.getOutletDetails().getCity();

//                        LoginResponse.GstConfig gstConfig = loginResponse.getGstConfig();
//                        String gstType = gstConfig.getGstType();   // e.g. "item_wise"
//                        String gstRate = gstConfig.getGstRate();   // e.g. "10.00"

                        // ⭐ GST DYNAMIC + NULL SAFE
                        LoginResponse.GstConfig gstConfig = loginResponse.getGstConfig();

                        String gstType = null;
                        String gstRate = null;

                        if (gstConfig != null) {
                            gstType = gstConfig.getGstType() != null ? gstConfig.getGstType() : null;
                            gstRate = gstConfig.getGstRate() != null ? gstConfig.getGstRate() : null;
                        }



                        // ✅ Save to SharedPreferences
                        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putString(KEY_USER_NAME, cashierName);
                        editor.putString(KEY_OUTLET_ID, outletId);
                        editor.putString(KEY_PARENT_ID, parentId);
                        editor.putString(KEY_USER_ADDRESS, address);
                        editor.putString(KEY_USER_PHONE_NO, phone);
                        editor.putString(KEY_COMPANY_NAME, companyName);
                        editor.putString(KEY_COMPANY_LOGO, compantyLogo);
                        editor.putString(KEY_RESTROTYPE, restroType);
                        editor.putString(KEY_GST_NO, gstNo);
                        editor.putString(KEY_USER_TOKEN_NO, token_id);
                        editor.putString(KEY_USER_EMAIL_ID, email_id);
                        editor.putString(KEY_USER_GST_TYPE, gstType);
                        editor.putString(KEY_USER_GST_RATE, gstRate);
                        editor.putString(KEY_USER_STATE, state);
                        editor.putString(KEY_USER_CITY, city);
                        editor.putString(KEY_USER_GST_RATE, gstRate);
                        editor.putString(KEY_USER_OUTLET_ADDRESS_SECOND, outlet_address_second);
                        editor.putString(KEY_USER_OUTLET_ADDRESS_THIRD, outlet_address_third);
                        editor.putInt(KEY_USER_ID, user_id);
                        editor.putString(KEY_OUTLET_STATE, outlet_state);
                        editor.putString(KEY_OUTLET_CITY, outlet_city);
                        editor.putString(KEY_USER_OUTLET_ADDRESS, outlet_address);
                        editor.putString(KEY_USER_TYPE, "user");
                        editor.putBoolean(KEY_IS_LOGGED_IN, true);
                        editor.putString(KEY_LOGIN_DATE, new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime()));


                        editor.apply();

                        // 🔥 HERE — call API to fetch header/footer automatically after login
                        fetchHeaderFooterFromAPI(outlet_state, outlet_city);

                        // 🔥 HERE — call API to fetch header/footer automatically after login
                        fetchHeaderFooterForOutlet();

                        // ✅ Debug logs
                        Log.d("PREF_USER", "Cashier Name: " + cashierName);
                        Log.d("PREF_USER", "Address: " + address);
                        Log.d("PREF_USER", "Phone: " + phone);
                        Log.d("PREF_USER", "companyname: " + companyName);
                        Log.d("PREF_USER", "Restroname: " + restroType);
                        Log.d("PREF_USER", "gstNo: " + gstNo);
                        Log.d("PREF_USER", "COMPANYlOGO: " + compantyLogo);
                        Log.d("PREF_USER", "OutletId: " + outletId);
                        Log.d("PREF_USER", "parentId: " + parentId);
                        Log.d("PREF_USER", "token_id: " + token_id);
                        Log.d("PREF_USER", "GST_TYPE: " + gstType);
                        Log.d("PREF_USER", "GST_RATE: " + gstRate);
                        Log.d("PREF_USER", "USER_STATE: " + state);
                        Log.d("PREF_USER", "USER_CITY: " + city);
                        Log.d("PREF_USER", "USER_ID: " + user_id);
                        Log.d("PREF_USER", "EMAIL_ID: " + email_id);
                        Log.d("PREF_USER", "Outlet_Address: " + outlet_address);
                        Log.d("PREF_USER", "Outlet_STATE: " + outlet_state);
                        Log.d("PREF_USER", "Outlet_City: " + outlet_city);

                        String message = loginResponse.getMassage();
                        if (message != null && !message.trim().isEmpty()) {
                            Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                        }

                        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                        intent.putExtra("parent_id", parentId); // pass parentId
                        startActivity(intent);
                        finish();

                        //Payment method stored
                        cachePaymentOptionsOffline();

                        finish();
                    } else {
                        loginAsAdmin(username, password);
                    }
                } else {
                    loginAsAdmin(username, password);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable throwable) {
                progressBar.setVisibility(View.GONE);
                showLoginFailed();
            }
        });
    }



    private void loginAsAdmin(String username, String password) {
        RetrofitClient.getApiService().loginAdminData(username, password).enqueue(new Callback<LoginResponseAdmin>() {
            @Override
            public void onResponse(Call<LoginResponseAdmin> call, Response<LoginResponseAdmin> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponseAdmin loginResponse = response.body();
                    LoginResponseAdmin.User adminUser = loginResponse.getUser();
                    String profileImage = adminUser.getProfilePhotoUrl();
                    String compName = loginResponse.getUser().getCompanyName(); // ✅ Correct
                    String token  = loginResponse.getToken(); // ✅ Correct
                    String email  = loginResponse.getUser().getEmail(); // ✅ Correct
                    String date  = loginResponse.getUser().getMembershipExpiresAt(); // ✅ Correct
                    String name  = loginResponse.getUser().getName(); // ✅ Correct

                    // ✅ Log for checking admin info
                    if (adminUser != null) {
                        Log.d("PREF_ADMIN", "Admin ID: " + adminUser.getId());
                        Log.d("PREF_ADMIN", "Admin Name: " + name);
                        Log.d("PREF_ADMIN", "Parent ID: " + adminUser.getParentId());
                        Log.d("PREF_ADMIN", "profilePhoto: " + adminUser.getProfilePhotoUrl());
                        Log.d("PREF_ADMIN", "compName: " + adminUser.getCompanyName());
                        Log.d("PREF_ADMIN", "token: " + token);
                        Log.d("PREF_ADMIN", "EmailID: " + email);
                        Log.d("PREF_ADMIN", "Membership_expiry_date: " + date);
                        Log.d("PREF_ADMIN", "expiry_DATE: " + date);

                        // ✅ Save admin_id to SharedPreferences
                        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putString(KEY_ADMIN_ID, String.valueOf(adminUser.getId()));
                        editor.putString(KEY_ADMIN_PROFILE, String.valueOf(adminUser.getProfilePhotoUrl()));
                        editor.putString(KEY_ADMIN_COMPANY_NAME, String.valueOf(adminUser.getCompanyName()));
                        editor.putString(KEY_ADMIN_TOKEN_NO, token);
                        editor.putString(KEY_ADMIN_EMAILID, email);
                        editor.putString(KEY_MEMBERSHIP_EXPIRE_AT,date);
                        editor.putString(KEY_ADMIN_NAME, name);

                        editor.apply();
                    }

                    // ✅ Check if user is main admin (parentId == 1)
                    if (adminUser != null) {
                        storeLoginDetails(
                                "admin",
                                String.valueOf(adminUser.getName()),
                                adminUser.getAddress() != null ? String.valueOf(adminUser.getAddress()) : "N/A",
                                adminUser.getPhone() != null ? String.valueOf(adminUser.getPhone()) : "N/A"
                        );

                        String message = loginResponse.getMassage();
                        if (message != null && !message.trim().isEmpty()) {
                            Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this, "Admin login successful", Toast.LENGTH_SHORT).show();
                        }

                        startActivity(new Intent(MainActivity.this, AdminDashboardActivity.class));
                        finish();

                    } else {
                        showLoginFailed();
                    }
                } else {
                    showLoginFailed();
                }
            }

            @Override
            public void onFailure(Call<LoginResponseAdmin> call, Throwable throwable) {
                showLoginFailed();
                Log.e("PREF_ADMIN", "Login failed due to: " + throwable.getMessage());
            }
        });
    }



    private boolean shouldLogout() {

        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String storedDate = sharedPreferences.getString(KEY_LOGIN_DATE, null);
        if (storedDate == null) return false;
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());
        return !storedDate.equals(todayDate);
    }



    private void storeLoginDetails(String userType, String userName, String userAddress, String userPhoneNO) {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());

        editor.putString(KEY_LOGIN_DATE, currentDate);
        editor.putBoolean(KEY_IS_LOGGED_IN, true); // ✅ Set logged-in status
        editor.putString(KEY_USER_TYPE, userType); // ✅ Store user type (admin/user)
        editor.putString(KEY_USER_NAME, userName); // ✅ Store username
        editor.putString(KEY_USER_ADDRESS, userAddress); // ✅ Store username
        editor.putString(KEY_USER_PHONE_NO, userPhoneNO); // ✅ Store username
        editor.apply();
    }



    private void logoutUser() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        Toast.makeText(this, "You have been logged out automatically at 12 AM", Toast.LENGTH_LONG).show();
        startActivity(new Intent(MainActivity.this, MainActivity.class));
        finish();
    }



    private void showLoginFailed() {
        Toast.makeText(MainActivity.this, "Login Failed", Toast.LENGTH_SHORT).show();
    }



    @Override
    protected void onStart() {
        super.onStart();

        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
        String userType = sharedPreferences.getString(KEY_USER_TYPE, "");

        Log.d("LOGIN_CHECK", "isLoggedIn: " + isLoggedIn + ", UserType: " + userType);

        if (isLoggedIn) {
            if ("admin".equals(userType)) {
                startActivity(new Intent(MainActivity.this, AdminDashboardActivity.class));
                finish();
            } else if ("user".equals(userType)) {
                startActivity(new Intent(MainActivity.this, HomeActivity.class));
                finish();
            }
        }
    }

    private void printSavedProductData() {
        try {
            FileInputStream fis = openFileInput("product_data.json");
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }

            fis.close();

            // 👇 Pretty print JSON
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            JsonElement jsonElement = JsonParser.parseString(builder.toString());
            String prettyJson = gson.toJson(jsonElement);

            // Log.d("LOCAL_JSON_CONTENT", "📦 Saved Product JSON:\n" + prettyJson);
//            Log.d("LOCAL_JSON_CONTENT", "📦 Saved Product JSON:\n" + builder.toString());
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("LOCAL_JSON_CONTENT", "❌ Failed to read local product data: " + e.getMessage());
        }
    }


    public boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();

            boolean isConnected = activeNetworkInfo != null && activeNetworkInfo.isConnected();
            Log.d("NETWORK_CHECK", "🔌 Network connected: " + isConnected);
            return isConnected;
        }

        Log.d("NETWORK_CHECK", "⚠️ ConnectivityManager is null");
        return false;
    }


    private void cachePaymentOptionsOffline() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int adminId = prefs.getInt("admin_id", -1);

        RetrofitClient.getApiService().getPaymentData(0, "", adminId)
                .enqueue(new Callback<PaymentGetResponse>() {
                    @Override
                    public void onResponse(Call<PaymentGetResponse> call, Response<PaymentGetResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {

                            List<PaymentGetResponse.Datum> paymentList = response.body().getData();

                            // ✅ Save list to SharedPreferences as JSON
                            Gson gson = new Gson();
                            String json = gson.toJson(paymentList);

                            SharedPreferences sp = getSharedPreferences("OfflineData", MODE_PRIVATE);
                            sp.edit().putString("payment_options", json).apply();

                            for (PaymentGetResponse.Datum item : paymentList) {
                                Log.d("CACHE_PAYMENT", "💳 Name: " + item.getName() + ", ID: " + item.getId());
                            }
                            Log.d("CACHE_PAYMENT", "✅ Total payment options cached: " + paymentList.size());

                        }
                    }

                    @Override
                    public void onFailure(Call<PaymentGetResponse> call, Throwable t) {
                        Log.e("CACHE_PAYMENT", "❌ Failed to cache payment options: " + t.getMessage());
                    }
                });
    }


    private void saveLoginDetails(String userType, String userName) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Store login date
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());
        editor.putString("login_date", currentDate);
        editor.putBoolean("isLoggedIn", true);
        editor.putString("user_type", userType);
        editor.putString("user_name", userName);

        // Store user details as JSON (if needed)
        Gson gson = new Gson();
        LoginResponse.User user = new LoginResponse().new User();
        user.setName(userName);

        String json = gson.toJson(user);
        editor.putString("user_response", json);
        editor.apply();

        Log.d("SESSION_SAVE", "Data Saved: " + json);
    }


    //    private void downloadProductData(String parentId) {
//
//        lottieProgress.setVisibility(View.VISIBLE);
//        tvDownloadProgress.setVisibility(View.VISIBLE);
//        lottieProgress.playAnimation();
//        tvDownloadProgress.setText("Downloading 0%");
//
//        RetrofitClient.getApiService().categoryData(Integer.parseInt(parentId)).enqueue(new Callback<CategoriesResponse>() {
//            @Override
//            public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
//                if (response.isSuccessful() && response.body() != null) {
//                    CategoriesResponse fullResponse = response.body();
//
//                    // ✅ Save entire JSON locally
//                    Gson gson = new Gson();
//                    String json = gson.toJson(fullResponse);
//
//                    try {
//                        FileOutputStream fos = openFileOutput("product_data.json", MODE_PRIVATE);
//                        fos.write(json.getBytes());
//                        fos.close();
//
//                        Log.d("LOCAL_STORE", "✅ Full product data saved locally");
//                        Log.d("LOCAL_PATH", "Saved JSON path: " + getFilesDir() + "/product_data.json");
//
//                    } catch (IOException e) {
//                        e.printStackTrace();
//                        Log.e("LOCAL_STORE", "❌ Failed to save product data: " + e.getMessage());
//                    }
//
//                    // ✅ Count total images
//                    totalImagesToDownload = 0;
//                    imagesDownloaded = 0;
//
//                    List<CategoriesResponse.BestSaller> bestSeller = fullResponse.getBestSaller();
//                    if (bestSeller != null) {
//                        totalImagesToDownload += bestSeller.size();
//                    }
//
//                    List<CategoriesResponse.Datum> categories = fullResponse.getData();
//                    if (categories != null) {
//                        for (CategoriesResponse.Datum category : categories) {
//                            List<CategoriesResponse.Datum.Subcategory> subcategories = category.getSubcategories();
//                            if (subcategories != null) {
//                                for (CategoriesResponse.Datum.Subcategory subcategory : subcategories) {
//                                    if (subcategory.getProducts() != null) {
//                                        totalImagesToDownload += subcategory.getProducts().size();
//                                    }
//                                }
//                            }
//                        }
//                    }
//
//                    // ✅ Start image download after count
//                    if (bestSeller != null) {
//                        for (CategoriesResponse.BestSaller product : bestSeller) {
//                            downloadImage(product.getImage(), product.getId());
//                        }
//                    }
//
//                    if (categories != null) {
//                        for (CategoriesResponse.Datum category : categories) {
//                            List<CategoriesResponse.Datum.Subcategory> subcategories = category.getSubcategories();
//                            if (subcategories != null) {
//                                for (CategoriesResponse.Datum.Subcategory subcategory : subcategories) {
//                                    List<CategoriesResponse.Datum.Subcategory.Product> products = subcategory.getProducts();
//                                    if (products != null) {
//                                        for (CategoriesResponse.Datum.Subcategory.Product product : products) {
//                                            downloadImage(product.getImage(), product.getId());
//                                        }
//                                    }
//                                }
//                            }
//                        }
//                    }
//
//                } else {
//                    Log.e("LOCAL_STORE", "❌ API response invalid");
//                }
//            }
//
//            @Override
//            public void onFailure(Call<CategoriesResponse> call, Throwable t) {
//                Log.e("LOCAL_STORE", "❌ Product data fetch failed: " + t.getMessage());
//            }
//        });
//    }
//
//
//    // Now modify downloadImage():
//    private void downloadImage(String imageUrl, int productId) {
//        Glide.with(getApplicationContext())
//                .asBitmap()
//                .load(imageUrl)
//                .into(new CustomTarget<Bitmap>() {
//                    @Override
//                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
//                        new Thread(() -> {
//                            File directory = new File(getFilesDir(), "product_images");
//                            if (!directory.exists()) directory.mkdir();
//
//                            File file = new File(directory, productId + ".png");
//                            try (FileOutputStream out = new FileOutputStream(file)) {
//                                resource.compress(Bitmap.CompressFormat.PNG, 100, out);
//                            } catch (IOException e) {
//                                Log.e("IMG_DOWNLOAD", "❌ Failed to save image: " + e.getMessage());
//                            }
//
//                            runOnUiThread(() -> updateProgress());
//                        }).start();
//                    }
//
//                    @Override
//                    public void onLoadFailed(@Nullable Drawable errorDrawable) {
//                        runOnUiThread(() -> updateProgress());
//                    }
//
//                    @Override
//                    public void onLoadCleared(@Nullable Drawable placeholder) {}
//                });
//    }
//
//
//    // Progress updater:
//    private void updateProgress() {
//        imagesDownloaded++;
//        int percent = (int) ((imagesDownloaded * 100.0f) / totalImagesToDownload);
//        tvDownloadProgress.setText("Downloading " + percent + "%");
//
//        if (imagesDownloaded == totalImagesToDownload) {
//            lottieProgress.cancelAnimation();
//            lottieProgress.setVisibility(View.GONE);
//            tvDownloadProgress.setVisibility(View.GONE);
//            Toast.makeText(MainActivity.this, "✅ All product images downloaded", Toast.LENGTH_LONG).show();
//        }
//    }

    private void fetchHeaderFooterFromAPI(String state, String city) {

        Call<HeaderFooterResponse> call = RetrofitClient.getApiService().getHeaderFooter(state, city);

        call.enqueue(new Callback<HeaderFooterResponse>() {
            @Override
            public void onResponse(Call<HeaderFooterResponse> call, Response<HeaderFooterResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    HeaderFooterResponse data = response.body();

                    String headerText = "";
                    String footerText = "";

                    // ⭐ CHECK HEADER
                    if (data.getTotalHeaderTemplates() != null &&
                            data.getTotalHeaderTemplates() > 0 &&
                            data.getHeadertemplates() != null &&
                            data.getHeadertemplates().size() > 0 &&
                            data.getHeadertemplates().get(0).getHeader() != null &&
                            data.getHeadertemplates().get(0).getHeader().getContent() != null) {

                        headerText = data.getHeadertemplates().get(0).getHeader().getContent();
                    }

                    // ⭐ CHECK FOOTER
                    if (data.getTotalFooterTemplates() != null &&
                            data.getTotalFooterTemplates() > 0 &&
                            data.getFootertemplates() != null &&
                            data.getFootertemplates().size() > 0 &&
                            data.getFootertemplates().get(0).getFooter() != null &&
                            data.getFootertemplates().get(0).getFooter().getContent() != null) {

                        footerText = data.getFootertemplates().get(0).getFooter().getContent();
                    }

                    // ⭐ SAVE TO SHARED PREF
                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString(KEY_HEADER_TEXT, headerText);
                    editor.putString(KEY_FOOTER_TEXT, footerText);
                    editor.apply();

                    Log.d("HEADER_FOOTER_SAVE", "HEADER_FOOTER: Header=" + headerText + ", Footer=" + footerText);
                    Log.d("HEADER_FOOTER_SAVE", "Saved Header: " + headerText);
                    Log.d("HEADER_FOOTER_SAVE", "Saved Footer: " + footerText);

                } else {
                    Log.e("HEADER_FOOTER_API", "Invalid API response");
                }
            }

            @Override
            public void onFailure(Call<HeaderFooterResponse> call, Throwable t) {
                Log.e("HEADER_FOOTER_API", "Failed: " + t.getMessage());
            }
        });
    }

    private void fetchHeaderFooterForOutlet() {

        ApiInterface api = RetrofitClient.getClient().create(ApiInterface.class);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String outletId = prefs.getString(KEY_OUTLET_ID, "");

        Call<AdminHeaderFooter> call = api.getAdminHeaderFooter(outletId);

        call.enqueue(new Callback<AdminHeaderFooter>() {
            @Override
            public void onResponse(Call<AdminHeaderFooter> call, Response<AdminHeaderFooter> response) {

                if (response.isSuccessful() && response.body() != null) {

                    AdminHeaderFooter data = response.body();

                    // Multi-line strings
                    StringBuilder headerBuilder = new StringBuilder();
                    StringBuilder footerBuilder = new StringBuilder();

                    // ⭐ Save ALL Headers
                    if (data.getHeadertemplates() != null) {
                        for (AdminHeaderFooter.Headertemplate ht : data.getHeadertemplates()) {
                            if (ht != null && ht.getHeader() != null && ht.getHeader().getContent() != null) {

                                headerBuilder.append(ht.getHeader().getContent());

                                // Add line break between multiple headers
                                headerBuilder.append("\n");
                            }
                        }
                    }

                    // ⭐ Save ALL Footers
                    if (data.getFootertemplates() != null) {
                        for (AdminHeaderFooter.Footertemplate ft : data.getFootertemplates()) {
                            if (ft != null && ft.getFooteroutlets() != null && ft.getFooteroutlets().getContent() != null) {

                                footerBuilder.append(ft.getFooteroutlets().getContent());

                                // Add line break between multiple footers
                                footerBuilder.append("\n");
                            }
                        }
                    }

                    // Convert to final strings
                    String headerText = headerBuilder.toString().trim();
                    String footerText = footerBuilder.toString().trim();

                    // ⭐ Save in SharedPreferences
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString(KEY_HEADER_TEMPLATE_TEXT, headerText);
                    editor.putString(KEY_FOOTER_TEMPLATE_TEXT, footerText);
                    editor.apply();

                    Log.d("HEADER_FOOTER_SAVE_OUTLET", "🔥 Saved Header:\n" + headerText);
                    Log.d("HEADER_FOOTER_SAVE_OUTLET", "🔥 Saved Footer:\n" + footerText);

                } else {
                    Log.e("HEADER_FOOTER_API", "❌ Invalid Response");
                }
            }

            @Override
            public void onFailure(Call<AdminHeaderFooter> call, Throwable t) {
                Log.e("HEADER_FOOTER_API", "❌ API Failed: " + t.getMessage());
            }
        });
    }


}