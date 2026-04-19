package com.acural.acurestro.UI;

import static com.acural.acurestro.printerUtils.ESCUtil.printBitmap;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ComponentCaller;
import android.app.Dialog;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.MainActivity;
import com.acural.acurestro.R;
import com.acural.acurestro.adapter.CartAdapterTab;
import com.acural.acurestro.adapter.CategoryAdapter;
import com.acural.acurestro.adapter.PaymentAdapter;
import com.acural.acurestro.adapter.ProductAdapter;
import com.acural.acurestro.adapter.ProductAdapterTab;
import com.acural.acurestro.adapter.SubcategoryAdapter;
import com.acural.acurestro.adapter.SubcategoryAdapterTab;
import com.acural.acurestro.adminModel.CustomerSync;
import com.acural.acurestro.adminModel.OrderDetailSync;
import com.acural.acurestro.adminModel.OrderItemSync;
import com.acural.acurestro.adminModel.PaymentGetResponse;
import com.acural.acurestro.adminUI.OrderRequest;
import com.acural.acurestro.model.AssignTableResponse;
import com.acural.acurestro.model.CategoriesResponse;
import com.acural.acurestro.model.Order;
import com.acural.acurestro.model.Pending;
import com.acural.acurestro.model.ProductResponse;
import com.acural.acurestro.model.SubCategoriesResponse;
import com.acural.acurestro.printerCon.PrinterManager;
import com.acural.acurestro.printerUtils.BluetoothUtil;
import com.acural.acurestro.utils.DatabaseHelper;
import com.acural.acurestro.utils.SessionManager;
import com.acural.acurestro.utils.SharedPreManager;
import com.acural.acurestro.utils.TableCartManager;
import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import net.nyx.printerservice.print.IPrinterService;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

//fix
public class StartOrderActivity extends AppCompatActivity {

    private boolean isFetching = false;
    private int fetchRetryCount = 0;
    private OutputStream outputStream;
    public static TextView billNoKot, dateKot, attendantKot, resroCom;
    public static List<String[]> selectedItems = new ArrayList<>();
    private final int MAX_RETRY = 1;
    private boolean isDataLoadedFromLocal = false;
    CardView cardBestSeller;
    private boolean isIncludingGSTChecked = false;
    private RecyclerView rvCategories, rvSubCategories, rvProductCategories;
    private TextView itemCountTextView, grandTotalTextView, confirmBtn, cartBadge, qtyTab, itemCountTab, tvBestSeller, table, search, oneTouchPos, cash, upi, card;
    private Button cart, backTab, payP, payPlusKot;
    private ProductAdapter productAdapter;
    ProgressBar loadingProgress;
    private LinearLayout emptyCartView, paymentOptions;
    LottieAnimationView cartAnime;
    private CategoryAdapter categoryAdapter;
    ProductAdapterTab productAdapterTab;
    private Map<Integer, String[]> selectedProducts = new HashMap<>();
    private Set<Integer> selectedProductIds = new HashSet<>();
    private int selectedItemCount = 0;
    private double totalAmount = 0.0;
    private double totalAmount1 = 0.0;
    private DatabaseHelper databaseHelper;
    // Large screen views
    RecyclerView cartBigScreen, productTab, subCategoryTab, categoryTab;
    DrawerLayout drawerLayout;
    ImageView navIcon, threeDot;
    NavigationView settingView;
    private List<ProductResponse.Datum> selectedProductList = new ArrayList<>();
    private CartAdapterTab cartAdapterTab;
    private boolean isLargeScreen = false;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_USER_NAME = "userName";
    private int currentViewType = 1;
    private static final int VIEW_TYPE_LIST = 0;
    private static final int VIEW_TYPE_GRID = 1;
    private static final int VIEW_TYPE_GRID_IMAGE = 2;
    private static final String VIEW_TYPE_PREF = "ViewTypePrefs";
    private static final String KEY_VIEW_TYPE = "view_type";
    private static final String KEY_OUTLET_ID = "outlet_id";
    private static final String KEY_PARENT_ID = "parentId";
    private static final String KEY_COMPANY_NAME = "companyName";
    private static final String KEY_USER_ADDRESS = "userAddress";
    private static final String KEY_USER_PHONE_NO = "userPhoneNo";
    private static final String KEY_RESTROTYPE = "restroTYPE";
    private static final String KEY_GST_NO = "gstNo";
    private static final String KEY_HEADER_TEXT = "header_text";
    private static final String KEY_FOOTER_TEXT = "footer_text";
    private static final String KEY_USER_TOKEN_NO = "USER_TOKEN_ID";
    private static final String KEY_USER_ID = "USER_ID";
    private static final int REQUEST_SELECT_TABLE = 1001;
    private String selectedTableId = "";
    private String selectedTableName = "";
    private boolean isPrinterConnected = false;
    private BluetoothDevice innerPrinterDevice;
    private BluetoothSocket bluetoothSocket;
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private BluetoothAdapter bluetoothAdapter;
    private static final int REQUEST_ENABLE_BT = 1;
    private static final int REQUEST_BLUETOOTH_CONNECT_PERMISSION = 2;
    private boolean isBluetoothConnected = false;
    private IPrinterService printerService;
    private UsbManager usbManager;
    private UsbDevice usbDevice;
    private UsbEndpoint usbEndpoint;
    private UsbDeviceConnection usbConnection;
    private UsbInterface usbInterface;
    private static final String ACTION_USB_PERMISSION = "com.acural.acurestro.UI.USB_PERMISSION";
    private boolean isCheckBoxLogoPrint = false;
    private boolean isCheckBoxKotPrint = false;
    private boolean isGSTChecked = false;
    private boolean isOrderChecked = false;
    private boolean isToeknChecked = false;
    private boolean isSettlementChecked = false;
    private boolean isMobileNoChecked = false;
    private boolean isQRChecked = false;
    public static final String KEY_COMPANY_LOGO = "companyLogo";
    private Bitmap companyLogoBitmap;
    private String selectedPaymentType = "Cash"; // Default
    private static final String KEY_USER_GST_TYPE = "USER_GST_TYPE";
    private static final String KEY_USER_GST_RATE = "USER_GST_RATE";
    private static final String KEY_HEADER_TEMPLATE_TEXT = "headerTemplate_text";
    private static final String KEY_FOOTER_TEMPLATE_TEXT = "footerTemplate_text";
    private Map<Integer, Integer> productIdToCategoryId = new HashMap<>();
    private Map<Integer, String> categoryMap = new HashMap<>();
    private List<CategoriesResponse.Datum> allCategories = new ArrayList<>();
    private boolean status;
    private SharedPreManager sharedPreManager;
    private String tableID;
    private AppCompatButton addTable;
    String mac1;
    private Map<Integer, Map<Integer, String[]>> tableProductMap = new HashMap<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);

        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;
        SharedPreferences prefTable = getSharedPreferences("TableSelection", MODE_PRIVATE);
        selectedTableId = prefTable.getString("SELECTED_TABLE_ID", "");
        selectedTableName = prefTable.getString("SELECTED_TABLE_NAME", "");

        Log.d("ScreenCheck", "Width (inches): " + widthInches + ", Height (inches): " + heightInches);

        if (widthInches >= 8.0) {
            isLargeScreen = true;
            setContentView(R.layout.activity_start_order_tab);
            Log.d("ScreenCheck", "Loaded Layout: activity_start_order_tab (Width >= 8 inch)");
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_start_order);
            Log.d("ScreenCheck", "Loaded Layout: activity_start_order (Width < 8 inch)");
        }
        sharedPreManager = new SharedPreManager(this);

        // ✅ Load full map
        //   tableProductMap = sharedPreManager.loadTableProductMap();
        Log.d("TAG", "onCreate: this is list size === " + tableProductMap);
        FrameLayout mainContent = findViewById(R.id.main);
        tableID = String.valueOf(getIntent().getIntExtra("SELECTED_TABLE_ID", 0)); // 0 is default if not found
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
        boolean fromTable = getIntent().getBooleanExtra("FROM_TABLE", false);
        String oldOrderNo = getIntent().getStringExtra("OLD_ORDER_NO");

        Log.d("ADD_ITEMS_FLOW_SO", "fromTable=" + fromTable
                + " | oldOrderNo=" + oldOrderNo
        );
        //addTable = findViewById(R.id.addTable);
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        SharedPreferences prefs12 = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        mac1 = prefs12.getString("selected_printer_mac", null);
        attemptBluetoothConnection(mac1);

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();

        for (UsbDevice device : deviceList.values()) {
            Log.d("USB_INFO", "Device Name: " + device.getDeviceName());
            Log.d("USB_INFO", "Vendor ID: " + device.getVendorId());
            Log.d("USB_INFO", "Product ID: " + device.getProductId());
        }

        // 👇 YAHI PE CALL KAR
        if (!isNetworkAvailable(this)) {
            Log.d("NETWORK_STATUS", "🚫 No Internet. Will load from local storage");
        } else {
            Log.d("NETWORK_STATUS", "✅ Internet is available. Fetching from API");
        }

        initViews();

        // ⏳ Small delay so UI settles before loading categories
        new Handler().postDelayed(() -> {
            fetchCategories();
        }, 300);

        if (isLargeScreen) {
            setupLargeScreenCart();
        } else {
            updateItemCount(); // ✅ Small screen ke liye yahi fix hai
        }


        View headerView = settingView.getHeaderView(0); // 0th index ka headerView uthao
        TextView tvUserName = headerView.findViewById(R.id.tvUserName);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String userName = prefs.getString(KEY_USER_NAME, "N/A");

        tvUserName.setText(userName); // Set naam to header


        // Load saved view type
        SharedPreferences viewPrefs = getSharedPreferences(VIEW_TYPE_PREF, MODE_PRIVATE);
        currentViewType = viewPrefs.getInt(KEY_VIEW_TYPE, VIEW_TYPE_GRID); // default to grid view

        debugProductJson();


        boolean fromAddItems = getIntent().getBooleanExtra("FROM_ADD_ITEMS", false);
        boolean fromNewTable = getIntent().getBooleanExtra("FROM_NEW_TABLE_CLEAR", false);

//        status = getIntent().getBooleanExtra("IS_PHONE_TABLE_FLOW", false);
//        confirmBtn.setText("Next");
//        if (status){
//            SharedPreferences prefs1 = this.getSharedPreferences("MY_PREFS", MODE_PRIVATE);
//            prefs1.edit().putBoolean("MODE_DARK", true).apply();
//            sharedPreManager.setBoolean("tableBookingFirst", true);
//            confirmBtn.setText("Book Table");
//        }else {
//            SharedPreferences prefs1 = this.getSharedPreferences("MY_PREFS", MODE_PRIVATE);
//            prefs1.edit().putBoolean("MODE_DARK", false).apply();
//            boolean isTableBooking = sharedPreManager.getBoolean("tableBookingFirst");
//            if (isTableBooking){
//                sharedPreManager.setBoolean("tableBookingFirst", true);
//                addTable.setVisibility(View.VISIBLE);
//            }else {
//                sharedPreManager.setBoolean("tableBookingFirst", false);
//            }
//           confirmBtn.setText("Next");
//        }

        sharedPreManager.setBoolean("directTable", false);

        status = getIntent().getBooleanExtra("IS_PHONE_TABLE_FLOW", false);

        if (confirmBtn != null) {
            confirmBtn.setText("Next");
        }

        if (status) {

            SharedPreferences prefs1 = getSharedPreferences("MY_PREFS", MODE_PRIVATE);
            prefs1.edit().putBoolean("MODE_DARK", true).apply();
            sharedPreManager.setBoolean("directTable", false);
            sharedPreManager.setBoolean("tableBookingFirst", true);

            if (confirmBtn != null) {
                confirmBtn.setText("Book Table");

            }

        } else {

            SharedPreferences prefs1 = getSharedPreferences("MY_PREFS", MODE_PRIVATE);
            prefs1.edit().putBoolean("MODE_DARK", false).apply();

            boolean isTableBooking = sharedPreManager.getBoolean("tableBookingFirst");

            if (isTableBooking) {
                sharedPreManager.setBoolean("tableBookingFirst", true);

                // 🔥 CRASH FIX
                if (addTable != null) {
                    addTable.setVisibility(View.VISIBLE);
                }

            } else {
                sharedPreManager.setBoolean("tableBookingFirst", false);
            }

            if (confirmBtn != null) {
                confirmBtn.setText("Next");
            }
        }

             /* if (fromAddItems) {
            // ✅ pehle clearCart
            clearCart();

            // fir naye items load kar
            ArrayList<Integer> productIds = getIntent().getIntegerArrayListExtra("PRODUCT_IDS");
            ArrayList<String> productNames = getIntent().getStringArrayListExtra("PRODUCT_NAMES");
            ArrayList<Double> productQtys = (ArrayList<Double>) getIntent().getSerializableExtra("PRODUCT_QTYS");
            ArrayList<Double> productPrice = (ArrayList<Double>) getIntent().getSerializableExtra("PRODUCT_PRICE");
            ArrayList<Double> productRate = (ArrayList<Double>) getIntent().getSerializableExtra("PRODUCT_RATE");


            if (productIds != null && productNames != null && productQtys != null
                    && productPrice != null && productRate != null) {

                Log.d("TABLE_FLOW", "✅ Received " + productIds.size() + " products from addItems");

                // 🧹 Clear cart first
                if (selectedProducts != null) selectedProducts.clear();
                if (selectedProductIds != null) selectedProductIds.clear();
                if (selectedProductList != null) selectedProductList.clear();

                double totalSum = 0.0;

                for (int i = 0; i < productIds.size(); i++) {
                    int id = productIds.get(i);
                    String name = productNames.get(i);
                    double qty = productQtys.get(i);
                    double price = productPrice.get(i);  // total (qty × rate)
                    double rate = productRate.get(i);    // per unit rate

                    totalSum += price;

                    selectedProducts.put(id, new String[]{
                            name,
                            String.valueOf(price),
                            String.valueOf(qty),
                            String.valueOf(rate)
                    });
                    selectedProductIds.add(id);

                    Log.d("TABLE_FLOW", "Added product: " + name +
                            ", Qty: " + qty +
                            ", Rate: " + rate +
                            ", Total Price: " + price);
                }

                // ✅ Grand total update
                if (grandTotalTextView != null) {
                    grandTotalTextView.setText("₹" + String.format(Locale.US, "%.2f", totalSum));
                }

                updateCartSummary(); // count/qty ke liye

                // ✅ Step: Populate selectedProductList and update cartBigScreen UI
                if (cartAdapterTab != null) {
                    selectedProductList.clear();

                    for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
                        int id = entry.getKey();
                        String[] data = entry.getValue();

                        // id, name, total, qty, rate
                        ProductResponse.Datum item = new ProductResponse.Datum();
                        item.setId(id);
                        item.setName(data[0]);

                        try {
                            double rate = Double.parseDouble(data[3]);
                            item.setOutlet_selling_price(rate);
                        } catch (Exception e) {
                            item.setOutlet_selling_price(0);
                        }
                        selectedProductList.add(item);
                    }


                    cartAdapterTab.setSelectedProducts(selectedProducts);
                    cartAdapterTab.setSelectedProductList(selectedProductList);
                    cartAdapterTab.notifyDataSetChanged();

                    // ✅ Hide animation & show cart if items exist
                    if (cartAnime != null) {
                        if (selectedProductList != null && !selectedProductList.isEmpty()) {
                            cartAnime.setVisibility(View.GONE); // hide Lottie
                            if (emptyCartView != null) emptyCartView.setVisibility(View.GONE);
                            cartBigScreen.setVisibility(View.VISIBLE);
                            Log.d("TABLE_FLOW", "🎯 Cart visible — animation hidden");
                        } else {
                            cartAnime.setVisibility(View.VISIBLE); // show only when empty
                            if (emptyCartView != null) emptyCartView.setVisibility(View.VISIBLE);
                            cartBigScreen.setVisibility(View.GONE);
                            Log.d("TABLE_FLOW", "⚠️ Cart empty — animation shown");
                        }
                    } else {
                        // fallback safety
                        cartBigScreen.setVisibility(View.VISIBLE);
                    }

                    Log.d("TABLE_FLOW", "🛒 Cart updated — " + selectedProductList.size() + " products showing on cartBigScreen");

                } else {
                    Log.e("TABLE_FLOW", "cartAdapterTab is NULL — not updating cartBigScreen");
                }

            }
        } else if (fromNewTable) {

            clearCart();

            Log.d("TABLE_FLOW", "Cart cleared after selecting new table.");
        }else {
            clearCart();
        }*/

        if (fromAddItems) {
            loadCartFromTableItems(Integer.parseInt(tableID));
        }
        //  updateCartSummary();

        if (addTable != null && isLargeScreen) {

            addTable.setOnClickListener(view -> {
                startActivity(
                        new Intent(this, NewTableActivity.class)
                                .putExtra("mukesh", totalAmount1)
                );
                sharedPreManager.setBoolean("tableBookingFirstAmount1", true);
                sharedPreManager.setString(
                        "totalAmount_1" + tableID,
                        String.valueOf(totalAmount1)
                );
                sharedPreManager.setBoolean("directTable", false);
                saveSelectedTableInfo();
            });
        }

        String Amt = getIntent().getStringExtra("directAmt");
        String directAmt12 = getIntent().getStringExtra("directAmt12");

        table.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StartOrderActivity.this, NewTableActivity.class);
                startActivityForResult(intent, REQUEST_SELECT_TABLE);
                sharedPreManager.setBoolean("tableBookingFirstAmount1", false);
                sharedPreManager.setBoolean("directTable", true);
                sharedPreManager.setString("Amt" + tableID, String.valueOf(Amt));
                sharedPreManager.setString("directAmt12" + tableID, String.valueOf(directAmt12));
            }
        });


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.BLUETOOTH_CONNECT},
                        1001); // any request code

                return; // wait for user to grant permission
            }
        }

        if (bluetoothAdapter != null && bluetoothAdapter.isEnabled()) {
            Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
            if (pairedDevices != null && !pairedDevices.isEmpty()) {

                JSONArray printerList = new JSONArray();

                for (BluetoothDevice device : pairedDevices) {
                    String name = device.getName();
                    String mac = device.getAddress();

                    Log.d("PrinterInfo", "Device Name: " + name + ", MAC: " + mac);

                    try {
                        JSONObject printerObject = new JSONObject();
                        printerObject.put("name", name);
                        printerObject.put("mac", mac);
                        printerList.put(printerObject);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                // ✅ Save to SharedPreferences
                SharedPreferences prefss = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefss.edit();
                editor.putString("paired_printers", printerList.toString());
                editor.apply();

            } else {
                Log.d("PrinterInfo", "No paired devices found.");
            }
        } else {
            Log.d("PrinterInfo", "Bluetooth is disabled or not available.");
        }


        SharedPreferences sharedPreferencess = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);

        isIncludingGSTChecked = sharedPreferencess.getBoolean("isIncludingChecked", false); // default false
        isCheckBoxLogoPrint = sharedPreferencess.getBoolean("isCheckBoxLogoPrint", false);
        isCheckBoxKotPrint = sharedPreferencess.getBoolean("isCheckBoxKotPrint", false);
        isGSTChecked = sharedPreferencess.getBoolean("isGSTChecked", false);
        isOrderChecked = sharedPreferencess.getBoolean("isOrderChecked", false);
        isToeknChecked = sharedPreferencess.getBoolean("isTokenChecked", false);
        isSettlementChecked = sharedPreferencess.getBoolean("isSettlementChecked", false);
        isMobileNoChecked = sharedPreferencess.getBoolean("isMobileNoChecked", false);
        isQRChecked = sharedPreferencess.getBoolean("isqrsChecked", false); // ✅ class-level variable set ho gaya

        loadCompanyLogo();

        // cash.performClick();
        checkPendingOrderData();

        // ✅ Fix: trigger total update only after pending data has loaded
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Log.d("GRAND_TOTAL_FIX", "🔁 Forcing total refresh after pending load");
            updateCartSummary(); // recalculates properly from selectedProducts
        }, 800);

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);

    }

    private void loadCartFromTableItems(int tableId) {
        TableCartManager tableCartManager = new TableCartManager(this);
        tableProductMap = tableCartManager.loadTableProductMap();
        if (tableProductMap == null) tableProductMap = new HashMap<>();

        Map<Integer, String[]> tableItems = tableProductMap.get(tableId);
        if (tableItems == null || tableItems.isEmpty()) {
            Log.d("TABLE_FLOW", "❌ No items found for tableId: " + tableId);
            clearCart();
            toggleCartUI();
            return;
        }

        clearCart();
        selectedProducts.clear();
        selectedProductIds.clear();
        selectedProductList.clear();

        double totalSum = 0.0;

        for (Map.Entry<Integer, String[]> entry : tableItems.entrySet()) {
            int productId = entry.getKey();
            String[] data = entry.getValue();

            String name = data[0];
            double total = safeDouble(data.length > 1 ? data[1] : null);
            double qty = safeDouble(data.length > 2 ? data[2] : null);
            double rate = safeDouble(data.length > 3 ? data[3] : null);

            totalSum += total;

            selectedProducts.put(productId, data);
            selectedProductIds.add(productId);

            ProductResponse.Datum item = new ProductResponse.Datum();
            item.setId(productId);
            item.setName(name);
            item.setOutlet_selling_price(rate);
            selectedProductList.add(item);
        }

        if (grandTotalTextView != null)
            grandTotalTextView.setText("₹" + String.format(Locale.US, "%.2f", totalSum));

        if (cartAdapterTab != null) {
            cartAdapterTab.setSelectedProducts(selectedProducts);
            cartAdapterTab.setSelectedProductList(selectedProductList);
            cartAdapterTab.notifyDataSetChanged();
        }
        toggleCartUI();
    }

    private void toggleCartUI() {
        if (selectedProductList != null && !selectedProductList.isEmpty()) {
            if (cartAnime != null) cartAnime.setVisibility(View.GONE);
            if (emptyCartView != null) emptyCartView.setVisibility(View.GONE);
            cartBigScreen.setVisibility(View.VISIBLE);
        } else {
            if (cartAnime != null) cartAnime.setVisibility(View.VISIBLE);
            if (emptyCartView != null) emptyCartView.setVisibility(View.VISIBLE);
            cartBigScreen.setVisibility(View.GONE);
        }
    }

    private double safeDouble(String value) {
        if (value == null || value.trim().isEmpty()) return 0.0;
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return 0.0;
        }
    }


    private void initViews() {
        cart = findViewById(R.id.btnCart);
        cartBadge = findViewById(R.id.tvCartBadge);
        itemCountTextView = findViewById(R.id.tvItemCount);
        grandTotalTextView = findViewById(R.id.tvGrandTotal);
        loadingProgress = findViewById(R.id.loadingProgress);

        cardBestSeller = findViewById(R.id.cardBestSeller);
        tvBestSeller = findViewById(R.id.tvBestSeller);
        cartAnime = findViewById(R.id.lottieCartAnime);
        confirmBtn = findViewById(R.id.tvConfirm);

        rvCategories = findViewById(R.id.rvCategories);
        rvSubCategories = findViewById(R.id.rvSubCategories);
        rvProductCategories = findViewById(R.id.rvProductCategories);
        search = findViewById(R.id.tvSearch);
        table = findViewById(R.id.tvTable);
        oneTouchPos = findViewById(R.id.tvOneTouchPrint);
        addTable = findViewById(R.id.addTable);

        // Modify your Best Seller click listener
        if (cardBestSeller != null) {
            cardBestSeller.setOnClickListener(v -> {
                // Clear subcategories
                if (isLargeScreen) {
                    if (subCategoryTab != null) subCategoryTab.setAdapter(null);
                } else {
                    if (rvSubCategories != null) rvSubCategories.setAdapter(null);
                }

                // Reset category selection
                if (categoryAdapter != null) {
                    categoryAdapter.resetSelection();
                }

                // UI update for Best Seller card
                cardBestSeller.setCardBackgroundColor(ContextCompat.getColor(StartOrderActivity.this, R.color.teal_700));
                if (tvBestSeller != null) {
                    tvBestSeller.setTextColor(Color.WHITE);
                    tvBestSeller.setTypeface(null, Typeface.BOLD);
                }

                fetchBestSellers();
            });
        }


        if (isLargeScreen) {
            categoryTab = findViewById(R.id.rvCategoriesTab);
            categoryTab.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        }

        if (rvCategories != null) {
            rvCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        }
        if (rvSubCategories != null) {
            rvSubCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        }
        if (rvProductCategories != null) {
            rvProductCategories.setLayoutManager(new GridLayoutManager(this, 2));
        }

        if (cart != null && !isLargeScreen) {
            cart.setOnClickListener(v -> openCartActivity());
        }

        if (itemCountTextView != null) itemCountTextView.setOnClickListener(v ->
                openCartActivity()
        );
        if (confirmBtn != null && !isLargeScreen) {
            table.setVisibility(View.VISIBLE);

            confirmBtn.setOnClickListener(v -> {
                openCartActivity();
            });
        }

        databaseHelper = new DatabaseHelper(this);

        drawerLayout = findViewById(R.id.drawer_layout_setting);
        settingView = findViewById(R.id.setting_view);
        ImageView navIcon = findViewById(R.id.nav_icon);

        // Open & Close Drawer
        navIcon.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        // Navigation item clicks
        settingView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.print_settings) {
                startActivity(new Intent(this, NavSettingActivity.class));
            } else if (id == R.id.recentOrder) {
                startActivity(new Intent(this, RecentOrderActivity.class));
            } else if (id == R.id.orderHistory) {
                startActivity(new Intent(this, OrderHistoryActivity.class));
            } else if (id == R.id.report) {
                startActivity(new Intent(this, ReportActivity.class));
            } else if (id == R.id.nav_logout) {
                performLogout();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

//        if (isLargeScreen) {
//            table.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    Intent intent= new Intent(StartOrderActivity.this, NewTableActivity.class);
//                    startActivityForResult(intent, REQUEST_SELECT_TABLE);
//                }
//            });
//        }

//        if (isLargeScreen) {
//            search.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    Intent intent= new Intent(StartOrderActivity.this, SearchProductActivity.class);
//                    startActivity(intent);
//                }
//            });
//        }

        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StartOrderActivity.this, SearchProductActivity.class);
                startActivity(intent);
            }
        });

    }

    private void setupLargeScreenCart() {
        cartBigScreen = findViewById(R.id.rvCartItemData);
//        cartBadge = findViewById(R.id.tvCartBadge);
        qtyTab = findViewById(R.id.tvItemQtyTab);
        backTab = findViewById(R.id.btnBackTab);
        threeDot = findViewById(R.id.imgThreeDot);
        productTab = findViewById(R.id.rvProductCategoriesTab);
        subCategoryTab = findViewById(R.id.rvSubCategoriesTab);
        categoryTab = findViewById(R.id.rvCategoriesTab);
        itemCountTab = findViewById(R.id.tvItemCount);
        payP = findViewById(R.id.tvPayBtn);
        cardBestSeller = findViewById(R.id.cardBestSeller);
        tvBestSeller = findViewById(R.id.tvBestSeller);
        payPlusKot = findViewById(R.id.tvPayPlusKOTBtn);
//        emptyCartView = findViewById(R.id.emptyCartView);
        paymentOptions = findViewById(R.id.payment_options);
        cash = findViewById(R.id.tvCash);
        upi = findViewById(R.id.tvUpi);
        card = findViewById(R.id.tvCard);


        cash.setOnClickListener(v -> {
            selectedPaymentType = "Cash";

            cash.setTextColor(Color.WHITE);

            upi.setTextColor(Color.BLACK);

            card.setTextColor(Color.BLACK);
        });

        upi.setOnClickListener(v -> {
            selectedPaymentType = "UPI";

            upi.setTextColor(Color.WHITE);

            cash.setTextColor(Color.BLACK);

            card.setTextColor(Color.BLACK);
        });

        card.setOnClickListener(v -> {
            selectedPaymentType = "Card";

            card.setTextColor(Color.WHITE);

            cash.setTextColor(Color.BLACK);

            upi.setTextColor(Color.BLACK);
        });


        // Check initial cart state
        if (selectedProductList.isEmpty()) {
            cartAnime.setVisibility(View.VISIBLE);
            cartAnime.playAnimation();
            if (cartBigScreen != null) {
                cartBigScreen.setVisibility(View.GONE);
            }
        } else {
            cartAnime.setVisibility(View.GONE);
            if (cartBigScreen != null) {
                cartBigScreen.setVisibility(View.VISIBLE);
            }
        }


        cardBestSeller.setOnClickListener(v -> {
            fetchBestSellers(); // 🔥 Jab click kare to Best Seller dikhao
        });


        SharedPreferences sharedPreferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        boolean isPayChecked = sharedPreferences.getBoolean("isPayChecked", false);
        boolean isCheckBoxKot = sharedPreferences.getBoolean("isCheckBoxKot", false);
        boolean isCheckBoxOneTouch = sharedPreferences.getBoolean("isCheckBoxOneTouch", false);

// Default hide sab
        payP.setVisibility(View.GONE);
        payPlusKot.setVisibility(View.GONE);
        confirmBtn.setVisibility(View.GONE);
        oneTouchPos.setVisibility(View.GONE);

// Logic
        if (isPayChecked) {
            payP.setVisibility(View.VISIBLE);
        } else if (isCheckBoxKot) {
            payPlusKot.setVisibility(View.VISIBLE);
        } else if (isCheckBoxOneTouch) {
            table.setVisibility(View.GONE);
            oneTouchPos.setVisibility(View.VISIBLE);
        } else {
            confirmBtn.setVisibility(View.VISIBLE);
        }

        if (oneTouchPos.getVisibility() == View.VISIBLE) {
            paymentOptions.setVisibility(View.VISIBLE);

        } else {
            paymentOptions.setVisibility(View.GONE);
        }


        //Add the click listene of oneTouchPos in the initViews() method
        oneTouchPos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleOneTouchPrint();

                syncPaidOrdersDirectly();
            }
        });


        cardBestSeller.setOnClickListener(v -> {
            // 🧹 Clear subcategories
            if (isLargeScreen) {
                if (subCategoryTab != null) {
                    subCategoryTab.setAdapter(null);
                }
            } else {
                if (rvSubCategories != null) {
                    rvSubCategories.setAdapter(null);
                }
            }

            // 🔥 UI update for Best Seller card
            cardBestSeller.setCardBackgroundColor(ContextCompat.getColor(StartOrderActivity.this, R.color.teal_700));
            tvBestSeller.setTextColor(Color.WHITE);
            tvBestSeller.setTypeface(null, Typeface.BOLD);

            // 🔥 Load Best Seller Products
            fetchBestSellers();
        });


        payPlusKot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedProducts == null || selectedProducts.isEmpty()) {
                    Toast.makeText(StartOrderActivity.this, "Please select products", Toast.LENGTH_SHORT).show();
                } else {
                    showPaymentDialog();
                }
            }


        });


        payP.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedProducts == null || selectedProducts.isEmpty()) {
                    Toast.makeText(StartOrderActivity.this, "Please select products", Toast.LENGTH_SHORT).show();
                } else {
                    showPaymentDialog();
                }
            }
        });


        LinearLayoutManager layoutManager = new LinearLayoutManager(StartOrderActivity.this, LinearLayoutManager.HORIZONTAL, false);
        categoryTab.setLayoutManager(layoutManager);
        // categoryTab.setHasFixedSize(true);
        categoryTab.setItemAnimator(null); // animations disable kro flickering avoid hoga


        if (rvProductCategories != null) {
            rvProductCategories.setLayoutManager(new GridLayoutManager(this, 3));
        }

        if (cartBigScreen != null) {
            cartBigScreen.setLayoutManager(new LinearLayoutManager(this));

            cartAdapterTab = new CartAdapterTab(
                    this,
                    selectedProductList,
                    selectedProducts,
                    selectedProductIds,
                    grandTotalTextView,
                    new CartAdapterTab.CartUpdateListener() {
                        @Override
                        public void onCartUpdated() {
                            updateItemCount();
                        }

                        @Override
                        public void onProductRemoved(int productId) {
                            // Yeh tab chale jab item delete ho — swipe, decrease=1, long press
                            productAdapterTab.notifyDataSetChanged(); // 👈 Text color reset etc.
                        }
                    }
            );

            cartBigScreen.setAdapter(cartAdapterTab);
            updateItemCount(); // to set initially
        }

        if (confirmBtn != null) {

            confirmBtn.setOnClickListener(v -> {

                if (selectedProductList.isEmpty()) {
                    Toast.makeText(this, "Cart is empty. Please add items first.", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (status) {
                    startActivity(new Intent(this, NewTableActivity.class)
                            // .putExtra("tatalAmount", totalAmount)
                    );
                    //   sharedPer.setString("tatalAmount", totalAmount);
                    sharedPreManager.setString("totalAmount_" + tableID, String.valueOf(totalAmount1));
                    boolean statusFirstTimeTableBooking = sharedPreManager.getBoolean("tableBooking");
                    if (status && statusFirstTimeTableBooking) {
                        addToTableMethods();
                        sharedPreManager.setBoolean("tableOrderStatus", true);
                    } else {
                        Log.d("TAG", "onCreate: this is not booking Table");
                    }
                } else {
                    Intent intent = new Intent(StartOrderActivity.this, CheckoutActivity.class);

                    boolean isFromTable = getIntent().getBooleanExtra("FROM_TABLE", false);
                    intent.putExtra("FROM_TABLE", isFromTable);

                    sharedPreManager.setBoolean("tableBookingFirstAmount", false);

                    Log.d("🛒 PRODUCT_ID_LOG", "======== Selected Products ========");

                    for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
                        int productId = entry.getKey();
                        String[] productData = entry.getValue();

                        // safe handle base price (avoid crash if array < 5)
                        String basePrice = (productData.length > 4) ? productData[4] : "0.00";

                        Log.d("PRODUCT_ID_LOG", "🟢 Product ID: " + productId +
                                " | Name: " + productData[0] +
                                " | Qty: " + productData[2] +
                                " | Rate: " + productData[1] +
                                " | Base_Price: " + basePrice);
                    }

                    Log.d("🛒 PRODUCT_ID_LOG", "===================================");
                    intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
                    intent.putExtra("totalPrice", grandTotalTextView.getText().toString());
                    startActivity(intent);

                    boolean statusFirstTimeTableBooking = sharedPreManager.getBoolean("tableBooking");
//                    if (status && statusFirstTimeTableBooking) {
//                        addToTableMethods();
//                    } else {
//                        Log.d("TAG", "onCreate: this is not booking Table");
//                    }


                    boolean isOrderCreated = sharedPreManager.getBoolean("ORDER_CREATED_" + tableID);

                    if (status && statusFirstTimeTableBooking && !isOrderCreated) {

                        addToTableMethods(); // 🔥 only first time

                        sharedPreManager.setBoolean("ORDER_CREATED_" + tableID, true);

                    } else {
                        Log.d("TABLE_FLOW", "Order already created, skipping generation");
                    }


               /* SharedPreferences sharedPreferences1 = StartOrderActivity.this.getSharedPreferences("OrderPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences1.edit();

                editor.remove("Status");   // Delete Status
                editor.remove("orderId");  // Delete orderId

                editor.apply();  // IMPORTANT*/
                }

            });
        }


        backTab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        threeDot.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(StartOrderActivity.this, threeDot);
            popupMenu.getMenuInflater().inflate(R.menu.view_mode_menu, popupMenu.getMenu());

            // ⭐️ Force show icons using reflection
            try {
                Field[] fields = popupMenu.getClass().getDeclaredFields();
                for (Field field : fields) {
                    if ("mPopup".equals(field.getName())) {
                        field.setAccessible(true);
                        Object menuPopupHelper = field.get(popupMenu);
                        Class<?> classPopupHelper = Class.forName(menuPopupHelper.getClass().getName());
                        Method setForceIcons = classPopupHelper.getMethod("setForceShowIcon", boolean.class);
                        setForceIcons.invoke(menuPopupHelper, true);
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                RecyclerView productsRecyclerView = isLargeScreen ? productTab : rvProductCategories;

                if (productsRecyclerView == null || productsRecyclerView.getAdapter() == null) {
                    Toast.makeText(this, "Products not available", Toast.LENGTH_SHORT).show();
                    return false;
                }

                ProductAdapterTab adapter = (ProductAdapterTab) productsRecyclerView.getAdapter();
                SharedPreferences.Editor editor = getSharedPreferences(VIEW_TYPE_PREF, MODE_PRIVATE).edit();

                if (itemId == R.id.action_list) {
                    currentViewType = VIEW_TYPE_LIST;
                    productsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
                    adapter.setViewType(currentViewType);
                    Toast.makeText(this, "List View", Toast.LENGTH_SHORT).show();
                } else if (itemId == R.id.action_grid) {
                    currentViewType = VIEW_TYPE_GRID;
                    productsRecyclerView.setLayoutManager(new GridLayoutManager(this, 3));
                    adapter.setViewType(currentViewType);
                    Toast.makeText(this, "Grid View", Toast.LENGTH_SHORT).show();
                } else if (itemId == R.id.action_grid_image) {
                    currentViewType = VIEW_TYPE_GRID_IMAGE;
                    productsRecyclerView.setLayoutManager(new GridLayoutManager(this, 4));
                    adapter.setViewType(currentViewType);
                    Toast.makeText(this, "Grid Image View", Toast.LENGTH_SHORT).show();
                }

                // Save the selection
                editor.putInt(KEY_VIEW_TYPE, currentViewType);
                editor.apply();

                adapter.notifyDataSetChanged();
                return true;
            });

            popupMenu.show();
        });

        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false; // We are not supporting move action
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                int productId = selectedProductList.get(position).getId(); // ✅ Exact visible product

                showRemoveConfirmationDialog(productId, position); // 👈 pass position too
                // Don't immediately reset, handle it in dialog 'No'
            }

        };

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);
        itemTouchHelper.attachToRecyclerView(cartBigScreen);

        // Default Best Seller selected look
        cardBestSeller.setCardBackgroundColor(ContextCompat.getColor(this, R.color.teal_700));
        tvBestSeller.setTextColor(Color.WHITE);
        tvBestSeller.setTypeface(null, Typeface.BOLD);

        bindPrinterService();

    }


    // StartOrderActivity.java  (handleOneTouchPrint)
    private void handleOneTouchPrint() {

        // 1) Snapshot banao (adapter se), taaki stale ya partially-cleared map na aaye
        Map<Integer, String[]> itemsToPrint = new LinkedHashMap<>();
        if (cartAdapterTab != null) {
            for (Map.Entry<Integer, String[]> e : cartAdapterTab.getSelectedProductsList()) {
                itemsToPrint.put(e.getKey(), e.getValue());
            }
        } else {
            // fallback
            itemsToPrint.putAll(selectedProducts);
        }

        if (itemsToPrint.isEmpty()) {
            Toast.makeText(this, "Please select products first", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedPaymentType == null || selectedPaymentType.trim().isEmpty()) {
            Toast.makeText(this, "Please select a payment type first", Toast.LENGTH_SHORT).show();
            return;
        }

        String orderNo = generateFormattedCode(true);
        String billNo = orderNo;
        String tokenNo = orderNo;
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String companyName = prefs.getString(KEY_COMPANY_NAME, "N/A");
        String address = prefs.getString(KEY_USER_ADDRESS, "N/A");
        String phone = prefs.getString(KEY_USER_PHONE_NO, "N/A");
        String cashier = prefs.getString(KEY_USER_NAME, "N/A");
        String restroType = prefs.getString(KEY_RESTROTYPE, "N/A");
        String gstNo = prefs.getString(KEY_GST_NO, "N/A");

        String headerText = prefs.getString(KEY_HEADER_TEXT, "");
        String footerText = prefs.getString(KEY_FOOTER_TEXT, "");
        String headerSecond = prefs.getString(KEY_HEADER_TEMPLATE_TEXT, "");
        String footerSecond = prefs.getString(KEY_FOOTER_TEMPLATE_TEXT, "");


        double grandTotal = 0.0;
        for (String[] data : itemsToPrint.values()) {
            try {
                grandTotal += Double.parseDouble(data[1]);
            } catch (Exception ignored) {
            }
        }
        double roundedAmt = Math.round(grandTotal);
        String rupeeInWords = convertToWords(String.valueOf(roundedAmt));

        // 2) Print – methods ko snapshot do (overloads add karo)
        printOneTouchReceipt(companyName, address, phone, cashier, restroType, gstNo,
                orderNo, billNo, tokenNo, date, grandTotal, roundedAmt, rupeeInWords, itemsToPrint, headerText, footerText, headerSecond, footerSecond);

        // 3) Save – saveOneTouchOrder ko bhi snapshot do (overload/add param)
        saveOneTouchOrder(orderNo, billNo, tokenNo, date, grandTotal, roundedAmt, cashier, rupeeInWords, 0, itemsToPrint);

        // 4) UI + memory clear (adapter + text totals)
        clearCart();
        if (cartAdapterTab != null) cartAdapterTab.clearCartData();
        updateCartSummary();
    }


    private void printOneTouchReceipt(String companyName, String address, String phone,
                                      String cashier, String restroType, String gstNo,
                                      String orderNo, String billNo, String tokenNo,
                                      String date, double grandTotal, double roundedAmt,
                                      String rupeeInWords, Map<Integer, String[]> itemsToPrint, String header, String footer,
                                      String headerS, String footerS) {

        SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        String printerType = preferences.getString("printerType", "bluetooth");
        String printerSize = preferences.getString("printerSize", "2inch");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 102);
                return;
            }
        }

       /* if (printerType.equals("bluetooth") && (!isPrinterConnected || outputStream == null)) {
            connectToInnerPrinter();
            Toast.makeText(this, "Printer is initializing... Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }*/


        if (printerType.equals("bluetooth")) {
            if (printerSize.equals("2inch")) {
                printOneTouchReceipt2Inch(companyName, address, phone, cashier, restroType, gstNo,
                        orderNo, billNo, tokenNo, date, grandTotal, roundedAmt, rupeeInWords, itemsToPrint, header, footer,
                        headerS, footerS);
            } else {
                printOneTouchReceipt3Inch(companyName, address, phone, cashier, restroType, gstNo,
                        orderNo, billNo, tokenNo, date, grandTotal, roundedAmt, rupeeInWords,
                        isGSTChecked, isOrderChecked, isToeknChecked, isSettlementChecked,
                        isQRChecked, isMobileNoChecked, isCheckBoxLogoPrint, isCheckBoxKotPrint,
                        itemsToPrint, header, footer, headerS, footerS);
            }
        } else if (printerType.equals("usb")) {
            printOneTouchUSB(
                    companyName, address, phone, cashier, restroType, gstNo,
                    orderNo, billNo, tokenNo, date, grandTotal, roundedAmt, rupeeInWords, itemsToPrint, header, footer, headerS, footerS
            );
        }
    }


    //FIX
    private void printOneTouchReceipt2Inch(
            String companyName, String address, String phone, String cashier,
            String restroType, String gstNo, String orderNo, String billNo,
            String tokenNo, String date, double grandTotal, double roundedAmt,
            String rupeeInWords, Map<Integer, String[]> itemsToPrint, String header, String footer,
            String headerS, String footerS
    ) {

        try {
            outputStream = PrinterManager.getInstance().getOutputStream();
            if (outputStream == null) {
                Toast.makeText(this, "Printer not connected", Toast.LENGTH_SHORT).show();
                return;
            }

            final int CHARS_PER_LINE = 32;
            final String DIVIDER = "--------------------------------\n";

            // 🔹 Header
            outputStream.write(new byte[]{0x1B, 0x21, 0x10});
            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write((centerText(companyName, CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x21, 0x00});
            outputStream.write(new byte[]{0x1B, 0x61, 0x00});

            // 🔹 Address
            printWrappedCenteredText(address, CHARS_PER_LINE, outputStream);

//            outputStream.write((centerText(header, CHARS_PER_LINE)+ "\n"). getBytes());

            // ✅ HEADER — PRINT ONLY IF NOT NULL OR EMPTY
            if (header != null && !header.trim().isEmpty()) {
                outputStream.write((centerText(header.trim(), CHARS_PER_LINE) + "\n").getBytes());
            }

            // ✅ HEADER — PRINT ONLY IF NOT NULL OR EMPTY
            if (headerS != null && !headerS.trim().isEmpty()) {

                String[] lines = headerS.split("\n");

                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

            // 🔹 Order Info
            outputStream.write(("Bill No  : " + billNo + "\n").getBytes());

            outputStream.write(("Date     : " + date + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());

            // 🔹 Table Header
            outputStream.write((centerText(restroType, CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write("Desc       Qty/kg  Rate   Amount\n".getBytes());
            outputStream.write(DIVIDER.getBytes());

            // 🔹 Products from RecyclerView (selectedProducts)
            double total = 0;
            for (Map.Entry<Integer, String[]> entry : itemsToPrint.entrySet()) {
                String[] p = entry.getValue();

                String name = p[0];
                double rate = Double.parseDouble(p[3]);
                double qty = Double.parseDouble(p[2]);
                double amount = rate * qty;
                total += amount;

                // Trim long product names
                int maxNameLength = 12;
                boolean firstLine = true;
                while (name.length() > 0) {
                    String linePart = name.length() > maxNameLength ? name.substring(0, maxNameLength) : name;
                    name = name.length() > maxNameLength ? name.substring(maxNameLength) : "";

                    if (firstLine) {
                        String line = String.format("%-12s %4.0f %6.2f %7.2f\n",
                                linePart, qty, rate, amount);
                        outputStream.write(line.getBytes());
                        firstLine = false;
                    } else {
                        outputStream.write(String.format("%-12s\n", linePart).getBytes());
                    }
                }
            }

            outputStream.write(DIVIDER.getBytes());

            // 🔹 Totals
            String totalLine = String.format("%-18s: %12.2f\n", "Total", total);
            outputStream.write(totalLine.getBytes());
            outputStream.write(DIVIDER.getBytes());

            // GST section start

            if (isIncludingGSTChecked) {

                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                String gstRateStr = prefs.getString(KEY_USER_GST_RATE, "0");
                double gstPercent = parseDoubleSafe(gstRateStr);

                // ✅ IMPORTANT: total use karo (jo abhi calculate hua hai)
                double baseAmount = total / (1 + gstPercent / 100.0);
                double gstAmount = total - baseAmount;

                double cgstValue = gstAmount / 2.0;
                double sgstValue = gstAmount / 2.0;

                outputStream.write(DIVIDER.getBytes());

                outputStream.write(String.format("%-14s %-14s\n",
                        "CGST", "SGST").getBytes());

                outputStream.write(String.format("%-14.2f %-14.2f\n",
                        cgstValue,
                        sgstValue).getBytes());

                outputStream.write(DIVIDER.getBytes());
            }
            //End Gst Section

            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write(String.format("%-18s: %12.2f\n", "Rounded", roundedAmt).getBytes());
            outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off
            outputStream.write(DIVIDER.getBytes());

            // 🔹 Footer Info
            outputStream.write(("Cashier : " + cashier + "\n").getBytes());
            outputStream.write((rupeeInWords + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());

            // 🔹 Center Footer Texts
            outputStream.write((centerText("Inclusive of All Taxes", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write((centerText("THANKS FOR VISITING", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write((centerText("HAVE A NICE DAY", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());

            if (isQRChecked) {
                outputStream.write((centerText("Scan QR for bill details", CHARS_PER_LINE) + "\n").getBytes());
                String qrData = generateQRData(
                        companyName,
                        billNo,
                        orderNo,
                        date,
                        String.valueOf(grandTotal),
                        selectedPaymentType,
                        cashier,
                        itemsToPrint
                );

                Bitmap qrBitmap = generateQRCodeBitmap(qrData);

                if (qrBitmap != null) {
                    Bitmap centeredQr = getCenteredQrBitmap(qrBitmap);
                    byte[] qrBytes = printBitmap(centeredQr);
                    outputStream.write(qrBytes);
                }

                outputStream.write(DIVIDER.getBytes());
            }


            outputStream.write((centerText("Powered By COPIOUS INFOTECH", CHARS_PER_LINE) + "\n").getBytes());

//            outputStream.write(DIVIDER.getBytes());
//            outputStream.write((centerText(footer, CHARS_PER_LINE)+ "\n"). getBytes());

            // ✅ FOOTER — PRINT ONLY IF NOT NULL OR EMPTY
            if (footer != null && !footer.trim().isEmpty()) {
                outputStream.write(DIVIDER.getBytes());
                outputStream.write((centerText(footer.trim(), CHARS_PER_LINE) + "\n").getBytes());
            }

            if (footerS != null && !footerS.trim().isEmpty()) {

                outputStream.write(DIVIDER.getBytes());

                String[] lines = footerS.split("\n");

                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

            outputStream.write(new byte[]{0x1B, 0x61, 0x00});

            String upiUrl = generateUpiUrl(grandTotal, billNo);
            Log.d("DEBUG_QR_URL", "📤 QR URL: " + upiUrl);

            showQrOnFrontLed(upiUrl);

            // 🔹 End of Receipt
            outputStream.write("\n\n\n".getBytes());
            outputStream.write(new byte[]{0x1D, 0x56, 0x41, 0x10});
            outputStream.flush();

            Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    private void printOneTouchReceipt3Inch(
            String companyName, String address, String phone, String cashier,
            String restroType, String gstNo, String orderNo, String billNo,
            String tokenNo, String date, double grandTotal, double roundedAmt,
            String rupeeInWords, boolean isGSTChecked, boolean isOrderChecked,
            boolean isToeknChecked, boolean isSettlementChecked, boolean isQRChecked,
            boolean isMobileNoChecked, boolean isCheckBoxLogoPrint, boolean isCheckBoxKotPrint, Map<Integer, String[]> itemsToPrint, String header, String footer,
            String headerSecondLine, String footerSecondLine
    ) {

        try {
            outputStream = PrinterManager.getInstance().getOutputStream();

            if (outputStream == null) {
                Toast.makeText(this, "Printer not connected", Toast.LENGTH_SHORT).show();
                return;
            }

            final int CHARS_PER_LINE = 48;
            final String DIVIDER = "------------------------------------------------\n";

            // ✅ 2. KOT Print (optional)
            if (isCheckBoxKotPrint) {
                outputStream.write(new byte[]{0x1B, 0x21, 0x10});
                outputStream.write(new byte[]{0x1B, 0x45, 0x01});
                outputStream.write((centerText(companyName, CHARS_PER_LINE) + "\n").getBytes());
                outputStream.write(new byte[]{0x1B, 0x21, 0x00});
                outputStream.write(new byte[]{0x1B, 0x45, 0x00});

                outputStream.write(("       Bill No.  : " + billNo + "\n").getBytes());
                outputStream.write(("       Date      : " + date + "\n").getBytes());
                outputStream.write(DIVIDER.getBytes());
                outputStream.write(String.format("%-6s %-20s %10s\n", "S.No", "Name", "QTY").getBytes());
                outputStream.write(DIVIDER.getBytes());

                int serial = 1;
                for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
                    String[] item = entry.getValue();
                    String name = item[0];
                    String qty = item[2];
                    outputStream.write(String.format("%-6d %-20s %10s\n",
                            serial++,
                            name.length() > 20 ? name.substring(0, 20) : name,
                            qty).getBytes());
                }
                outputStream.write(DIVIDER.getBytes());
                outputStream.write("\n\n".getBytes());
            }

            // ✅ 1. Print Logo if enabled
            if (isCheckBoxLogoPrint) {
                Bitmap logoBitmap = getCompanyLogoBitmap();
                if (logoBitmap != null && !logoBitmap.isRecycled()) {
                    Bitmap centeredLogo = getCenteredLogoBitmap(logoBitmap, 576);
                    byte[] logoBytes = printBitmap(centeredLogo);
                    outputStream.write(new byte[]{0x1B, 0x61, 0x01}); // center align
                    outputStream.write(logoBytes);
                    outputStream.write(new byte[]{0x0A}); // newline
                    outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // left align
                }
            }

            // ===== CENTER MODE ON =====
            outputStream.write(new byte[]{0x1B, 0x61, 0x01}); // CENTER

// ===== COMPANY NAME (BIG + BOLD + CENTER) =====
            outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // double height
            outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // bold
            outputStream.write((companyName + "\n").getBytes());

// RESET FONT
            outputStream.write(new byte[]{0x1B, 0x21, 0x00});
            outputStream.write(new byte[]{0x1B, 0x45, 0x00});

// ===== ADDRESS =====
            outputStream.write((address + "\n").getBytes());

// ===== HEADER =====
            if (header != null && !header.trim().isEmpty()) {
                outputStream.write((header.trim() + "\n").getBytes());
            }

            if (headerSecondLine != null && !headerSecondLine.trim().isEmpty()) {
                outputStream.write((headerSecondLine.trim() + "\n").getBytes());
            }

// ===== CENTER MODE OFF (BACK TO LEFT) =====
            outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // LEFT


//            if (isMobileNoChecked) {
//                outputStream.write((formatCenterLine("Phone", phone, CHARS_PER_LINE) + "\n").getBytes());
//            }
//
//            if (isGSTChecked) {
//                outputStream.write((formatCenterLine("GSTIN", gstNo, CHARS_PER_LINE) + "\n").getBytes());
//            }
//
//            if (isOrderChecked) {
//                outputStream.write((formatCenterLine("Order No", orderNo, CHARS_PER_LINE) + "\n").getBytes());
//            }
//
//            outputStream.write((formatCenterLine("Bill No", billNo, CHARS_PER_LINE) + "\n").getBytes());
//
//            if (isTokenChecked) {
//                outputStream.write((formatCenterLine("Token No", tokenNo, CHARS_PER_LINE) + "\n").getBytes());
//            }
//
//            outputStream.write((formatCenterLine("Date", date, CHARS_PER_LINE) + "\n").getBytes());

            if (isMobileNoChecked) {
                outputStream.write(("        Mobile No.    : " + phone.trim() + "\n").getBytes());
            }

            if (isGSTChecked) {
                outputStream.write(("        GSTIN.        : " + gstNo.trim() + "\n").getBytes());
            }

            if (isOrderChecked) {
                outputStream.write(("        Order No.     : " + orderNo.trim() + "\n").getBytes());
            }

            // 👇 Center Bill No.
            outputStream.write(("        Bill No.      : " + billNo.trim() + "\n").getBytes());

            if (isToeknChecked) {
                outputStream.write(("        Token No.     : " + tokenNo.trim() + "\n").getBytes());
            }

            // 👇 Center Date
            outputStream.write(("        Date          : " + date.trim() + "\n").getBytes());


            outputStream.write(DIVIDER.getBytes());
            outputStream.write(new byte[]{0x1B, 0x61, 0x01}); // CENTER ON
            outputStream.write((restroType + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // CENTER OFF
            outputStream.write(DIVIDER.getBytes());
            outputStream.write("Description         Qty/Kg    Rate      Amount\n".getBytes());
            outputStream.write(DIVIDER.getBytes());

            // ✅ 4. Product List
            double total = 0;
            StringBuilder qrItemBuilder = new StringBuilder();

            for (Map.Entry<Integer, String[]> entry : itemsToPrint.entrySet()) {

                String[] p = entry.getValue();
                String fullName = p[0];
                double rate = Double.parseDouble(p[3]);
                double qty = Double.parseDouble(p[2]);
                double amount = rate * qty;
                total += amount;

                String formattedQty;
                if (Math.floor(qty) == qty) {
                    formattedQty = String.format("%.0f", qty);
                } else if ((qty * 10) % 1 == 0) {
                    formattedQty = String.format("%.1f", qty);
                } else if ((qty * 100) % 1 == 0) {
                    formattedQty = String.format("%.2f", qty);
                } else {
                    formattedQty = String.format("%.3f", qty);
                }
                formattedQty = String.format("%-6s", formattedQty);

                boolean firstLine = true;
                while (fullName.length() > 0) {
                    String part = fullName.length() > 20 ? fullName.substring(0, 20) : fullName;
                    fullName = fullName.length() > 20 ? fullName.substring(20) : "";

                    if (firstLine) {
                        String line = String.format("%-20s %6s %7.2f %9.2f\n",
                                part, formattedQty, rate, amount);
                        outputStream.write(line.getBytes());
                        firstLine = false;
                    } else {
                        outputStream.write(String.format("%-20s\n", part).getBytes());
                    }
                }

                qrItemBuilder.append(p[0]).append(" x").append(formattedQty.trim()).append(", ");
            }

            // ✅ 5. Totals & Footer
            outputStream.write(DIVIDER.getBytes());
            outputStream.write(String.format("Total                 :               %.2f\n", total).getBytes());
            outputStream.write(DIVIDER.getBytes());


            // GST section start

            if (isIncludingGSTChecked) {

                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                String gstRateStr = prefs.getString(KEY_USER_GST_RATE, "0");
                double gstPercent = parseDoubleSafe(gstRateStr);

                // ✅ IMPORTANT: total use karo (jo abhi calculate hua hai)
                double baseAmount = total / (1 + gstPercent / 100.0);
                double gstAmount = total - baseAmount;

                double cgstValue = gstAmount / 2.0;
                double sgstValue = gstAmount / 2.0;

                outputStream.write(DIVIDER.getBytes());

                outputStream.write(String.format("%-14s %-14s\n",
                        "CGST", "SGST").getBytes());

                outputStream.write(String.format("%-14.2f %-14.2f\n",
                        cgstValue,
                        sgstValue).getBytes());

                outputStream.write(DIVIDER.getBytes());
            }
            //End Gst Section

            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write(String.format("Rounded Amount        :               %.2f\n", roundedAmt).getBytes());
            outputStream.write(new byte[]{0x1B, 0x45, 0x00});

            if (isSettlementChecked) {
                outputStream.write(DIVIDER.getBytes());
                outputStream.write("Settlement Details:\n".getBytes());
                outputStream.write(String.format("%-35s %10.2f\n", "Cash", roundedAmt).getBytes());
            }

            outputStream.write(DIVIDER.getBytes());
            outputStream.write(wrapText(rupeeInWords, 42).getBytes());
            outputStream.write(String.format("Cashier Name:   %s\n", cashier).getBytes());
            outputStream.write(DIVIDER.getBytes());

            if (isMobileNoChecked) {
                outputStream.write(String.format("Mobile No.      %s\n", phone).getBytes());
                outputStream.write(DIVIDER.getBytes());
            }

// ===== CENTER MODE ON =====
            outputStream.write(new byte[]{0x1B, 0x61, 0x01});

            outputStream.write(("Price Inclusive of All Taxes\n").getBytes());

            outputStream.write(DIVIDER.getBytes());

            outputStream.write(("THANKS FOR VISITING SHOP\n").getBytes());
            outputStream.write(("HAVE A NICE DAY\n").getBytes());

// ===== CENTER MODE OFF =====
            outputStream.write(new byte[]{0x1B, 0x61, 0x00});


            String upiUrl = generateUpiUrl(grandTotal, billNo);
            Log.d("DEBUG_QR_URL", "📤 QR URL: " + upiUrl);

            showQrOnFrontLed(upiUrl);

            if (isQRChecked) {
                outputStream.write((centerText("Scan QR for bill details", 48) + "\n").getBytes());

                // Generate and print QR code
                String qrData = generateQRData(
                        companyName,
                        billNo,
                        orderNo,
                        date,
                        String.valueOf(grandTotal),
                        selectedPaymentType,
                        cashier,
                        itemsToPrint
                );
                Bitmap qrBitmap = generateQRCodeBitmap(qrData);
                if (qrBitmap != null) {
                    byte[] qrBytes = printBitmap(qrBitmap);
                    outputStream.write(new byte[]{0x1B, 0x61, 0x01}); // center align
                    outputStream.write(qrBytes);
                    outputStream.write(new byte[]{0x0A}); // newline
                    outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // left align
                }

                outputStream.write("------------------------------------------------\n".getBytes());
            }

            outputStream.write((centerText("Powered By COPIOUS INFOTECH", CHARS_PER_LINE) + "\n").getBytes());

            outputStream.write(new byte[]{0x1B, 0x61, 0x01});
            // ⭐ FOOTER SAFE PRINT (only if not null & not empty)
            if (footer != null && !footer.trim().isEmpty()) {
                outputStream.write(DIVIDER.getBytes());
                outputStream.write((footer.trim() + "\n").getBytes());
            }

// ⭐ FOOTER SECOND LINE
            if (footerSecondLine != null && !footerSecondLine.trim().isEmpty()) {
                outputStream.write(DIVIDER.getBytes());
                outputStream.write((footerSecondLine.trim() + "\n\n\n").getBytes());
            }

            outputStream.write(new byte[]{0x1B, 0x61, 0x00});


            outputStream.flush();

            Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }


    private String centerText(String text, int width) {
        if (text.length() >= width) return text;
        int leftPadding = (width - text.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < leftPadding; i++) sb.append(" ");
        sb.append(text);
        return sb.toString();
    }

    private void printWrappedCenteredText(String text, int width, OutputStream outputStream) throws IOException {
        if (text == null || text.isEmpty()) return;
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();

        for (String word : words) {
            if (line.length() + word.length() + 1 > width) {
                outputStream.write((centerText(line.toString(), width) + "\n").getBytes());
                line = new StringBuilder();
            }
            if (line.length() > 0) line.append(" ");
            line.append(word);
        }
        if (line.length() > 0)
            outputStream.write((centerText(line.toString(), width) + "\n").getBytes());
    }

    private void saveOneTouchOrder(
            String orderNo, String billNo, String tokenNo, String date,
            double grandTotal, double roundedAmt, String cashier, String rupeeInWords, int syncStatus, Map<Integer, String[]> itemsToPrint
    ) {

        SessionManager sessionManager = new SessionManager(this);
        String userId = sessionManager.getUserId();
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String parentId = prefs.getString(KEY_PARENT_ID, "");
        String outletId = prefs.getString(KEY_OUTLET_ID, "");

        // ✅ Get dynamic payment type
        String paymentType = selectedPaymentType;
        if (paymentType.isEmpty()) paymentType = "Cash";

        Log.d("ONE_TOUCH_DEBUG", "🟢 Payment Type Selected: " + paymentType);

        for (Map.Entry<Integer, String[]> entry : itemsToPrint.entrySet()) {

            int productId = entry.getKey();
            String[] productDetails = entry.getValue();

            String productName = productDetails[0];
            double totalPrice = Double.parseDouble(productDetails[1]);
            double qty = Double.parseDouble(productDetails[2]);
            double rate = 0.0;
            if (qty != 0) {
                rate = totalPrice / qty;
                rate = Math.round(rate * 100.0) / 100.0;
            }

            // ✅ Get Base Price from productDetails
            double baseAmount = 0.0;
            if (productDetails.length > 4) {
                try {
                    baseAmount = Double.parseDouble(productDetails[4]);
                } catch (Exception e) {
                    baseAmount = 0.0;
                }
            }

            // 🧾 Customer Name
            String customerAddress = "N/A";
            try {
                if (CheckoutActivity.addressBox != null && CheckoutActivity.addressBox.getText() != null) {
                    customerAddress = CheckoutActivity.addressBox.getText().toString().trim();
                    if (customerAddress.isEmpty()) {
                        customerAddress = "N/A";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                customerAddress = "N/A";
            }

            // 🧾 Customer Name
            String customerEmail = "N/A";
            try {
                if (CheckoutActivity.email != null && CheckoutActivity.email.getText() != null) {
                    customerEmail = CheckoutActivity.email.getText().toString().trim();
                    if (customerEmail.isEmpty()) {
                        customerEmail = "N/A";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                customerEmail = "N/A";
            }


            String customerBirthDate = "N/A";
            try {
                if (CheckoutActivity.birthDate != null && CheckoutActivity.birthDate.getText() != null) {
                    customerBirthDate = CheckoutActivity.birthDate.getText().toString().trim();
                    if (customerBirthDate.isEmpty()) {
                        customerBirthDate = "N/A";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                customerBirthDate = "N/A";
            }

            String customerNotes = "N/A";
            try {
                if (CheckoutActivity.note != null && CheckoutActivity.note.getText() != null) {
                    customerNotes = CheckoutActivity.note.getText().toString().trim();
                    if (customerNotes.isEmpty()) {
                        customerNotes = "N/A";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                customerNotes = "N/A";
            }

            String customerAnniversary = "N/A";
            try {
                if (CheckoutActivity.anniversaryDate != null && CheckoutActivity.anniversaryDate.getText() != null) {
                    customerAnniversary = CheckoutActivity.anniversaryDate.getText().toString().trim();
                    if (customerAnniversary.isEmpty()) {
                        customerAnniversary = "N/A";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                customerAnniversary = "N/A";
            }

            // ✅ Calculate Base × Qty
            double totalBaseAmount = baseAmount * qty;
            totalBaseAmount = Math.round(totalBaseAmount * 100.0) / 100.0;

            // 🧠 Debug log for verification
            Log.d("ONE_TOUCH_DEBUG", "----------------------------------------");
            Log.d("ONE_TOUCH_DEBUG", "🛒 Product ID: " + productId);
            Log.d("ONE_TOUCH_DEBUG", "Name: " + productName);
            Log.d("ONE_TOUCH_DEBUG", "Qty: " + qty);
            Log.d("ONE_TOUCH_DEBUG", "Rate: " + rate);
            Log.d("ONE_TOUCH_DEBUG", "TotalPrice: " + totalPrice);
            Log.d("ONE_TOUCH_DEBUG", "BasePrice: " + baseAmount);
            Log.d("ONE_TOUCH_DEBUG", "Base×Qty: " + totalBaseAmount);
            Log.d("ONE_TOUCH_DEBUG", "----------------------------------------");

            // ✅ Get category name dynamically
            String categoryName = getCategoryNameFromProductId(productId);

            Log.d("Category_Debug", "Category_Name: " + categoryName);

            // ✅ Save base total amount instead of totalPrice
            databaseHelper.insertOrder(
                    orderNo,
                    billNo,
                    tokenNo,
                    "INV" + System.currentTimeMillis(),
                    productName,
                    qty,
                    rate,
                    totalBaseAmount,
                    "",
                    paymentType,
                    "Paid",
                    cashier,
                    rupeeInWords,
                    grandTotal,
                    roundedAmt,
                    roundedAmt,
                    syncStatus,
                    categoryName,
                    Integer.parseInt(userId),
                    Integer.parseInt(parentId),
                    cashier,
                    getCategoryNameFromProductId(productId),
                    Integer.parseInt(outletId),
                    productId,
                    customerAddress,
                    customerEmail,
                    customerBirthDate,
                    customerAnniversary,
                    customerNotes
            );
        }


        Log.d("ONE_TOUCH_DEBUG", "✅ All products inserted successfully.");

        // Clear cart after saving
        clearCart();
        updateCartSummary();

        Log.d("ONE_TOUCH_DEBUG", "🧹 Cart cleared and summary updated.");

    }


    private String getCategoryNameFromProductId(int productId) {
        Integer categoryId = productIdToCategoryId.get(productId);
        if (categoryId != null) {
            String categoryName = categoryMap.get(categoryId);
            if (categoryName != null) {
                Log.d("CATEGORY_DEBUG", "✅ Category_Name: " + categoryName + " | ProductID: " + productId);
                return categoryName;
            }
        }
        Log.d("CATEGORY_DEBUG", "❌ Category_Name: Unknown | ProductID: " + productId);
        return "Unknown";
    }


    private void syncPaidOrdersDirectly() {

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SessionManager sessionManager = new SessionManager(this);
        String userId = sessionManager.getUserId();

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String outletId = prefs.getString(KEY_OUTLET_ID, "");
        String gstType = prefs.getString(KEY_USER_GST_TYPE, "none");  // "item_wise" | "overall" | "none"
        String gstRateStr = prefs.getString(KEY_USER_GST_RATE, "0.0");

        double gstRate = 0.0;
        try {
            gstRate = Double.parseDouble(gstRateStr);
        } catch (NumberFormatException e) {
            gstRate = 0.0;
        }

        Log.d("SYNC_ORDERS_One_Touch", "OUTLET_ID: " + outletId + " | GST_TYPE: " + gstType + " | GST_RATE: " + gstRate);

        List<Order> paidOrders = dbHelper.getPaidOrdersFromDatabase();
        Log.d("SYNC_ORDERS_One_Touch", "Total Paid Orders before sync: " + paidOrders.size());

        if (paidOrders.isEmpty()) {
            Log.e("SYNC_ERROR_One_Touch", "No paid orders found in the database!");
            return;
        }

        List<OrderDetailSync> apiOrders = new ArrayList<>();

        for (Order order : paidOrders) {

            // 🔥 Create Customer Object
            CustomerSync customerSync = new CustomerSync(
                    order.getcustomerName(),
                    order.getCustomerEmail(),           // add email in Order model if not available
                    order.getCustomerMobileNo(),
                    order.getCustomerAddress(),         // add address in Order model
                    order.getCustomerNote(),            // notes
                    order.getCustomerBirthDate(),       // birth date
                    order.getCustomerAnniversary()      // anniversary
            );

            OrderDetailSync apiOrder = new OrderDetailSync(
                    order.getOrderNo(),
                    userId,
                    order.getBillNo(),
                    order.getTokenNo(),
                    order.getDate(),
                    order.getInvoiceNo(),
                    order.getcustomerName() == null ? "N/A" : order.getcustomerName(),
                    order.getCustomerMobileNo() == null ? "N/A" : order.getCustomerMobileNo(),
                    order.getPaymentMode(),
                    order.getPaymentStatus(),
                    order.getOrderCashierName(),
                    order.getRupeeInWords(),
                    order.getIncludeGST(),
                    order.getFinalAmt(),
                    new ArrayList<>(),
                    customerSync,        // 🔥 NEW CUSTOMER FIELD
                    outletId
            );

            // ✅ Each product's total (MRP * Qty)
            double productTotalAmount = order.getRate() * order.getQuantity();

            // ✅ Base amount (without GST) — direct from DB (item-wise)
            double baseAmount = order.getTotalAmountWithoutGST();

            // 🧾 Debug log: confirm what DB returned
            Log.d("DB_BASE_AMT_CHECK_One_Touch", "📦 Product: " + order.getProduct() +
                    " | ProductID: " + order.getProductID() +
                    " | Qty: " + order.getQuantity() +
                    " | Rate: ₹" + order.getRate() +
                    " | Base_Amount_From_DB: ₹" + baseAmount);

            // ✅ productFinalAmount by default = productTotalAmount
            double productFinalAmount = productTotalAmount;

            // ✅ GST type handling (affects ONLY finalAmt, not baseAmount)
            switch (gstType.toLowerCase()) {
                case "item_wise":
                    // item-wise GST → baseAmount as-is from DB ✅
                    Log.d("GST_TYPE_LOG_One_Touch", "🧾 ITEM_WISE GST: Base from DB | Product: " + order.getProduct());
                    break;

                case "overall":
                    // overall GST → add GST dynamically in productFinalAmount only ✅
                    double gstValue = (productTotalAmount * gstRate) / 100;
                    productFinalAmount = productTotalAmount + gstValue;
                    productFinalAmount = Math.round(productFinalAmount * 100.0) / 100.0;

                    Log.d("GST_TYPE_LOG_One_Touch", "🧾 OVERALL GST: Product=" + order.getProduct()
                            + " | Rate=" + order.getRate()
                            + " | Qty=" + order.getQuantity()
                            + " | GST%=" + gstRate
                            + " | Added GST ₹=" + gstValue
                            + " | Final Amt ₹=" + productFinalAmount);
                    break;

                case "none":
                default:
                    // none → behave like item_wise (base from DB, no GST calc)
                    Log.d("GST_TYPE_LOG_One_Touch", "🧾 NONE GST: Base from DB | Product: " + order.getProduct());
                    break;
            }

            // ✅ Log breakdown cleanly
            Log.d("SYNC_LOG_One_Touch", "\n==================== PRODUCT SYNC ====================");
            Log.d("SYNC_LOG_One_Touch", "Order No      : " + order.getOrderNo());
            Log.d("SYNC_LOG_One_Touch", "Product Name  : " + order.getProduct());
            Log.d("SYNC_LOG_One_Touch", "Rate (₹)      : " + order.getRate());
            Log.d("SYNC_LOG_One_Touch", "Quantity      : " + order.getQuantity());
            Log.d("SYNC_LOG_One_Touch", "Total (MRP)   : ₹" + productTotalAmount);
            Log.d("SYNC_LOG_One_Touch", "Base Amount ₹ : " + baseAmount);
            Log.d("SYNC_LOG_One_Touch", "Final Amount ₹: " + productFinalAmount);
            Log.d("SYNC_LOG_One_Touch", "GST Type      : " + gstType);
            Log.d("SYNC_LOG_One_Touch", "======================================================\n");

            // ✅ Send correct values to API
            OrderItemSync apiItem = new OrderItemSync(
                    order.getProduct(),          // product_name
                    order.getQuantity(),         // quantity
                    order.getProductID(),        // product_id
                    order.getRate(),             // product_price
                    productFinalAmount,          // total_amount_with_gst
                    baseAmount                   // total_amount_without_gst ✅ item-wise
            );

            apiOrder.getItems().add(apiItem);
            apiOrders.add(apiOrder);
        }


        // ✅ Prepare Request
        OrderRequest orderRequest = new OrderRequest(apiOrders);
        Gson gson = new Gson();
        Log.d("SYNC_REQUEST_One_Touch", "Order Request JSON: " + gson.toJson(orderRequest));

        // ✅ API Call
        ApiInterface apiInterface = RetrofitClient.getApiService();
        Call<ResponseBody> call = apiInterface.syncOrders(orderRequest);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Log.d("API_SUCCESS_One_Touch", "Orders synced successfully!");
                    for (Order order : paidOrders) {
                        dbHelper.updateOrderSyncStatus(order.getOrderNo());
                    }
                    List<Order> remainingOrders = dbHelper.getPaidOrdersFromDatabase();
                    Log.d("SYNC_ORDERS_One_Touch", "Remaining Paid Orders after sync: " + remainingOrders.size());
                } else {
                    try {
                        Log.e("API_ERROR_BODY_One_Touch", "Error Response: " + response.errorBody().string());
                    } catch (IOException e) {

                    }
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_ERROR_One_Touch", "Failed to sync orders: " + t.getMessage());
            }
        });
    }


    private String generateFormattedCode(boolean shouldCommit) {
        SharedPreferences preferences = getSharedPreferences("TicketPrefs", MODE_PRIVATE);
        int lastSerial = preferences.getInt("LAST_SERIAL", 0);

        SimpleDateFormat sdf = new SimpleDateFormat("yyMMdd", Locale.getDefault());
        String todayStr = sdf.format(new Date());

        String lastDate = preferences.getString("LAST_DATE", "");
        if (!lastDate.equals(todayStr)) {
            lastSerial = 0;
        }

        int newSerial = lastSerial + 1;
        String formattedSerial = String.format("%06d", newSerial);

        String deviceSerialNumber = getDeviceSerialNumber();
        String devicePart = deviceSerialNumber.length() >= 3
                ? deviceSerialNumber.substring(deviceSerialNumber.length() - 3)
                : deviceSerialNumber;

        if (shouldCommit) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putInt("LAST_SERIAL", newSerial);
            editor.putString("LAST_DATE", todayStr);
            editor.apply();
        }

        return devicePart + todayStr + formattedSerial;
    }

    private String getDeviceSerialNumber() {
        String serial = "NA";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                serial = Build.getSerial();
            } catch (SecurityException e) {
                serial = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
            }
        } else {
            serial = Build.SERIAL;
        }
        return serial != null ? serial : "NA";
    }

    private String convertToWords(String amount) {
        try {
            amount = amount.replace("₹", "").replace(",", "").trim();
            int num = (int) Math.round(Double.parseDouble(amount));

            if (num == 0) {
                return "Zero Rupees Only";
            }

            return numberToWords(num) + " Rupees Only";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error in conversion";
        }
    }

    private String numberToWords(int num) {
        String[] units = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
                "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen",
                "Eighteen", "Nineteen"};
        String[] tens = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};

        if (num < 20) return units[num];
        if (num < 100) return tens[num / 10] + (num % 10 == 0 ? "" : " " + units[num % 10]);
        if (num < 1000)
            return units[num / 100] + " Hundred" + (num % 100 == 0 ? "" : " " + numberToWords(num % 100));
        if (num < 100000)
            return numberToWords(num / 1000) + " Thousand" + (num % 1000 == 0 ? "" : " " + numberToWords(num % 1000));
        if (num < 10000000)
            return numberToWords(num / 100000) + " Lakh" + (num % 100000 == 0 ? "" : " " + numberToWords(num % 100000));
        return numberToWords(num / 10000000) + " Crore" + (num % 10000000 == 0 ? "" : " " + numberToWords(num % 10000000));
    }


    private void applySavedViewType(RecyclerView recyclerView, ProductAdapterTab adapter) {
        if (recyclerView == null || adapter == null) return;

        switch (currentViewType) {
            case VIEW_TYPE_LIST:
                recyclerView.setLayoutManager(new LinearLayoutManager(this));
                break;
            case VIEW_TYPE_GRID:
                recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
                break;
            case VIEW_TYPE_GRID_IMAGE:
                recyclerView.setLayoutManager(new GridLayoutManager(this, 4));
                break;
        }
        adapter.setViewType(currentViewType);
        adapter.notifyDataSetChanged();
    }

    private void performLogout() {
        SharedPreferences preferences = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        editor.clear(); // Poora SharedPreferences clear karna
        editor.apply();

        Log.d("LOGOUT_CHECK", "User logged out. isLoggedIn: " + preferences.getBoolean("isLoggedIn", false));

        Intent intent = new Intent(StartOrderActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }


    private void fetchBestSellers() {

        loadingProgress.setVisibility(View.VISIBLE);

        if (!isNetworkAvailable(this)) {
            Log.d("OFFLINE_MODE", "📴 Loading best sellers from local file");
            loadProductDataFromLocal();
            return;
        }


        SessionManager sessionManager = new SessionManager(StartOrderActivity.this);
        String parentId = sessionManager.getParentId();


        if (parentId == null) {
            Log.e("FETCH_BEST_SELLERS", "Parent ID is null");
            return;
        }

        RetrofitClient.getApiService().categoryData(Integer.parseInt(parentId))
                .enqueue(new Callback<CategoriesResponse>() {
                    @Override
                    public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {

                        loadingProgress.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            List<CategoriesResponse.BestSaller> bestSallerList = response.body().getBestSaller();
                            List<ProductResponse.Datum> productList = new ArrayList<>();

                            for (CategoriesResponse.BestSaller item : bestSallerList) {
                                ProductResponse.Datum data = new ProductResponse.Datum();
                                data.setId(item.getId());
                                data.setName(item.getName());
                                data.setMrp(item.getMrp());
                                data.setImage(item.getImage());

                                // ✅ product_unit_type bhi set karo
                                data.setProductUnitType(item.getProductUnitType());

                                // ✅ Add basePrice
                                if (item.getBasePrice() != null) {
                                    data.setBasePrice(String.valueOf(item.getBasePrice()));
                                } else {
                                    data.setBasePrice("0.0");
                                }

                                // 👇 Agar API se selling price mile to use set karo
                                if (item.getSellingPrice() != null) {
                                    try {
                                        double safeSellingPrice = Double.parseDouble(item.getSellingPrice().toString());
                                        data.setOutlet_selling_price(safeSellingPrice);
                                    } catch (Exception e) {
                                        data.setOutlet_selling_price(item.getMrp()); // fallback
                                    }
                                } else {
                                    data.setOutlet_selling_price(item.getMrp()); // fallback
                                }

                                // ✅ LOG for debugging
                                Log.d("BEST_SELLER_LOG",
                                        "ID: " + data.getId() +
                                                " | Name: " + data.getName() +
                                                " | MRP: " + data.getMrp() +
                                                " | BasePrice: " + data.getBasePrice() +
                                                " | gst_type:" + data.getGstType() +
                                                " | gst:" + data.getGst() +
                                                " | SellingPrice: " + data.getOutlet_selling_price() +
                                                " | UnitType: " + data.getProductUnitType()
                                );


                                productList.add(data);


                            }


                            // ✅ Adapter set based on screen size
                            if (isLargeScreen) {
                                productAdapterTab = new ProductAdapterTab(productList, StartOrderActivity.this::updateSelectedProducts, selectedProductIds);
                                productTab.setAdapter(productAdapterTab);
                                // After setting adapter
                                applySavedViewType(productTab, productAdapterTab);
                            } else {
                                productAdapter = new ProductAdapter(productList, StartOrderActivity.this::updateSelectedProducts, selectedProductIds);
                                rvProductCategories.setAdapter(productAdapter);
                            }
                        } else {
                            Log.e("FETCH_BEST_SELLERS", "API failed or empty");
                        }
                    }

                    @Override
                    public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                        Log.e("FETCH_BEST_SELLERS", "API ERROR: " + t.getMessage());
                    }
                });
    }


    private void showPaymentDialog() {
        Dialog dialog = new Dialog(StartOrderActivity.this);
        dialog.setContentView(R.layout.pay_dialog);
        dialog.setCancelable(true);

        ImageView close = dialog.findViewById(R.id.btnClose);
        RecyclerView recyclerView = dialog.findViewById(R.id.paymentRecyclerView);
        Button printPay = dialog.findViewById(R.id.btnPymentType);

        close.setOnClickListener(v -> dialog.dismiss());
        recyclerView.setLayoutManager(new GridLayoutManager(StartOrderActivity.this, 3));

        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        int adminId = prefs.getInt("admin_id", -1);

        if (isDataLoadedFromLocal || !isNetworkAvailable(this)) {
            // 📴 OFFLINE MODE
            SharedPreferences sp = getSharedPreferences("OfflineData", MODE_PRIVATE);
            String cachedJson = sp.getString("payment_options", null);

            if (cachedJson != null) {
                Gson gson = new Gson();
                Type type = new TypeToken<List<PaymentGetResponse.Datum>>() {
                }.getType();
                List<PaymentGetResponse.Datum> paymentList = gson.fromJson(cachedJson, type);

                if (paymentList != null && !paymentList.isEmpty()) {
                    PaymentAdapter adapter = new PaymentAdapter(StartOrderActivity.this, paymentList, p -> {
                    });
                    adapter.setSelectedPayment(paymentList.get(0));
                    recyclerView.setAdapter(adapter);

                    printPay.setOnClickListener(vv -> {
                        PaymentGetResponse.Datum selected = adapter.getSelectedPayment();
                        if (selected != null) {
                            Intent intent = new Intent(StartOrderActivity.this, ReciptActivity.class);
                            intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
                            intent.putExtra("totalPrice", grandTotalTextView.getText().toString());
                            intent.putExtra("paymentMethod", selected.getName());
                            intent.putExtra("payment_name", selected.getName());
                            startActivity(intent);
                            dialog.dismiss();
                        } else {
                            Toast.makeText(StartOrderActivity.this, "Please select a payment type!", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(this, "No offline payment options found.", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
            } else {
                Toast.makeText(this, "Offline data not found. Connect to internet once.", Toast.LENGTH_LONG).show();
                dialog.dismiss();
            }

        } else {
            // 🌐 ONLINE MODE
            ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);
            Call<PaymentGetResponse> call = apiInterface.getPaymentData(0, "", adminId);

            call.enqueue(new Callback<PaymentGetResponse>() {
                @Override
                public void onResponse(Call<PaymentGetResponse> call, Response<PaymentGetResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<PaymentGetResponse.Datum> paymentList = response.body().getData();

                        // ✅ Save to SharedPreferences for offline use
                        SharedPreferences sp = getSharedPreferences("OfflineData", MODE_PRIVATE);
                        String json = new Gson().toJson(paymentList);
                        sp.edit().putString("payment_options", json).apply();
                        Log.d("PAYMENT_CACHE", "✅ Payment list saved for offline use");

                        PaymentAdapter adapter = new PaymentAdapter(StartOrderActivity.this, paymentList, p -> {
                        });
                        if (!paymentList.isEmpty()) {
                            adapter.setSelectedPayment(paymentList.get(0));
                        }

                        recyclerView.setAdapter(adapter);

                        printPay.setOnClickListener(v -> {
                            PaymentGetResponse.Datum selected = adapter.getSelectedPayment();
                            if (selected != null) {
                                Intent intent = new Intent(StartOrderActivity.this, ReciptActivity.class);

                                intent.putExtra("FROM_ADD_ITEMS", getIntent().getBooleanExtra("FROM_ADD_ITEMS", false));
                                intent.putExtra("OLD_ORDER_NO", getIntent().getStringExtra("OLD_ORDER_NO"));

                                intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
                                intent.putExtra("totalPrice", grandTotalTextView.getText().toString());
                                intent.putExtra("paymentMethod", selected.getName());
                                intent.putExtra("payment_name", selected.getName());
                                startActivity(intent);
                                dialog.dismiss();
                            } else {
                                Toast.makeText(StartOrderActivity.this, "Please select a payment type!", Toast.LENGTH_SHORT).show();
                            }
                        });

                    } else {
                        Toast.makeText(StartOrderActivity.this, "Failed to load payments", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    }
                }

                @Override
                public void onFailure(Call<PaymentGetResponse> call, Throwable t) {
                    Toast.makeText(StartOrderActivity.this, "Payment API failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
            });
        }

        dialog.show();
    }


    private void showRemoveConfirmationDialog(int productId, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Item?")
                .setMessage("Are you sure you want to remove this item from the cart?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    selectedProducts.remove(productId);
                    selectedProductIds.remove(productId); // ✅ deselect

                    if (cartAdapterTab != null && cartAdapterTab.getListener() != null) {
                        cartAdapterTab.getListener().onCartUpdated(); // 👈 Badge, qtyTab, itemCountTab update
                    }


                    // remove from selectedProductList
                    selectedProductList.remove(position);

                    cartAdapterTab.notifyItemRemoved(position);
                    updateCartSummary();
                    cartAdapterTab.updateCartList(); // if needed to sync other views

                    Toast.makeText(StartOrderActivity.this, "Item removed from cart", Toast.LENGTH_SHORT).show();

                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("removedProductId", productId);
                    setResult(RESULT_OK, resultIntent);
                })
                .setNegativeButton("No", (dialog, which) -> {
                    cartAdapterTab.notifyItemChanged(position); // 👈 reset swipe if cancel
                    dialog.dismiss();
                })
                .setCancelable(false)
                .show();
    }


    /*public void updateCartSummary() {
        int uniqueItems = 0;
        double totalItems = 0.0;
        double totalAmount = 0.0;

        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {

            //            old code
            //            int quantity = Integer.parseInt(entry.getValue()[2]);

            //            new code
            double quantity = Double.parseDouble(entry.getValue()[2]); // ✅ FIXED to double

            // determine unitPrice safely
            double unitPrice = 0.0;
            String[] v = entry.getValue();
            if (v.length > 3) {
                try {
                    unitPrice = Double.parseDouble(v[3]);
                } catch (Exception e) {
                    unitPrice = Double.parseDouble(v[1]) / Math.max(1.0, quantity);
                }
            } else {
                unitPrice = Double.parseDouble(v[1]) / Math.max(1.0, quantity);
            }

            uniqueItems++;
            totalItems += quantity;
            totalAmount += unitPrice * quantity;

            if (totalAmount != 0) {
                totalAmount1 = totalAmount;
            }
        }

        Log.d("GRAND_TOTAL_DEBUG", "updateCartSummary -> uniqueItems=" + uniqueItems
                + " | totalItems=" + totalItems
                + " | totalAmount(raw)=" + totalAmount);

        if (itemCountTab != null) {
            itemCountTab.setText(String.valueOf(uniqueItems));
            Log.d("GRAND_TOTAL_DEBUG", "itemCountTab set -> " + uniqueItems);
        }

        if (qtyTab != null) {
            qtyTab.setText(String.format(Locale.US, "%.3f", totalItems));
            Log.d("GRAND_TOTAL_DEBUG", "qtyTab set -> " + totalItems);
        }

        grandTotalTextView.setText("₹" + String.format(Locale.US, "%.2f", totalAmount1));
        Log.d("GRAND_TOTAL_DEBUG", "grandTotalTextView set -> " + grandTotalTextView.getText().toString());
        sharedPreManager.setString("totalAmount_" + selectedTableId, String.valueOf(totalAmount1));
        // rest unchanged...
        if (cartAdapterTab != null) {
            cartAdapterTab.notifyDataSetChanged();
            Log.d("GRAND_TOTAL_DEBUG", "cartAdapterTab notified");
        }
        if (selectedProducts == null || selectedProducts.isEmpty()) {
            if (productAdapterTab != null) {
                productAdapterTab.notifyDataSetChanged();
                Log.d("GRAND_TOTAL_DEBUG", "productAdapterTab notified (empty cart)");
            }
        }

        if (emptyCartView != null && cartBigScreen != null) {
            if (selectedProductList.isEmpty()) {
                emptyCartView.setVisibility(View.VISIBLE);
                cartBigScreen.setVisibility(View.GONE);
                Log.d("GRAND_TOTAL_DEBUG", "emptyCartView VISIBLE, cartBigScreen GONE");
            } else {
                emptyCartView.setVisibility(View.GONE);
                cartBigScreen.setVisibility(View.VISIBLE);
                Log.d("GRAND_TOTAL_DEBUG", "emptyCartView GONE, cartBigScreen VISIBLE");
            }
        }

        if (isLargeScreen && cartAnime != null) {
            if (selectedProductList.isEmpty()) {
                cartAnime.setVisibility(View.VISIBLE);
                cartAnime.setAnimation("shoppinggcart.json");
                cartAnime.playAnimation();
                if (cartBigScreen != null) cartBigScreen.setVisibility(View.GONE);
                Log.d("GRAND_TOTAL_DEBUG", "LargeScreen -> Cart empty, animation playing");
            } else {
                cartAnime.setVisibility(View.GONE);
                cartAnime.cancelAnimation();
                if (cartBigScreen != null) cartBigScreen.setVisibility(View.VISIBLE);
                Log.d("GRAND_TOTAL_DEBUG", "LargeScreen -> Cart has items, animation hidden");
            }
        }
        //sharedPreManager.setString("totalAmount_" + selectedTableId, String.valueOf(totalAmount1));

    }*/


    //***************
    //**************/
    public void updateCartSummary() {

        if (selectedProducts == null || selectedProducts.isEmpty()) {
            resetCartUI();
            return;
        }

        int uniqueItems = 0;
        double totalItems = 0.0;
        double totalAmount = 0.0;

        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {

            String[] v = entry.getValue();
            if (v == null || v.length < 3) continue;

            double quantity = parseDoubleSafe(v[2], 0.0);
            if (quantity <= 0) continue;

            double unitPrice;

            // Priority: explicit unit price > derived price
            if (v.length > 3) {
                unitPrice = parseDoubleSafe(v[3], 0.0);
            } else {
                double itemTotal = parseDoubleSafe(v[1], 0.0);
                unitPrice = itemTotal / quantity;
            }

            uniqueItems++;
            totalItems += quantity;
            totalAmount += unitPrice * quantity;
        }

        // 🔹 Final assignment only once
        totalAmount1 = totalAmount;

        updateCartUI(uniqueItems, totalItems, totalAmount1);
        persistCartTotal();
        notifyAdapters();
    }

    private double parseDoubleSafe(String value, double fallback) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return fallback;
        }
    }

    private void updateCartUI(int uniqueItems, double totalItems, double totalAmount) {

        if (itemCountTab != null)
            itemCountTab.setText(String.valueOf(uniqueItems));

        if (qtyTab != null)
            qtyTab.setText(String.format(Locale.US, "%.2f", totalItems));

        if (grandTotalTextView != null)
            grandTotalTextView.setText("₹" + String.format(Locale.US, "%.2f", totalAmount));

        boolean isEmpty = selectedProductList.isEmpty();

        if (emptyCartView != null)
            emptyCartView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        if (cartBigScreen != null)
            cartBigScreen.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

        if (isLargeScreen && cartAnime != null) {
            if (isEmpty) {
                cartAnime.setVisibility(View.VISIBLE);
                cartAnime.setAnimation("shoppinggcart.json");
                cartAnime.playAnimation();
            } else {
                cartAnime.cancelAnimation();
                cartAnime.setVisibility(View.GONE);
            }
        }
    }

    private void persistCartTotal() {
        sharedPreManager.setString(
                "totalAmount_" + tableID,
                String.valueOf(totalAmount1)
        );
        sharedPreManager.setString(
                "totalAmount_1" + tableID,
                String.valueOf(totalAmount1)
        );
    }

    private void notifyAdapters() {
        if (cartAdapterTab != null)
            cartAdapterTab.notifyDataSetChanged();

        if (productAdapterTab != null)
            productAdapterTab.notifyDataSetChanged();
    }

    private void resetCartUI() {

        totalAmount1 = 0.0;

        if (itemCountTab != null)
            itemCountTab.setText("0");

        if (qtyTab != null)
            qtyTab.setText("00.0");

        if (grandTotalTextView != null)
            grandTotalTextView.setText("₹00.0");

        if (emptyCartView != null)
            emptyCartView.setVisibility(View.VISIBLE);

        if (cartBigScreen != null)
            cartBigScreen.setVisibility(View.GONE);

        if (isLargeScreen && cartAnime != null) {
            cartAnime.setVisibility(View.VISIBLE);
            cartAnime.setAnimation("shoppinggcart.json");
            cartAnime.playAnimation();
        }

        // Clear stored total
        sharedPreManager.setString(
                "totalAmount_" + tableID,
                "0.0"
        );

        // Notify adapters
        if (cartAdapterTab != null)
            cartAdapterTab.notifyDataSetChanged();

        if (productAdapterTab != null)
            productAdapterTab.notifyDataSetChanged();

        Log.d("GRAND_TOTAL_DEBUG", "Cart reset: UI & data cleared");
    }


    //***************
    //**************/

    public void updateItemCount() {
        double totalQty = 0.0;

        for (String[] data : selectedProducts.values()) {
            try {
                totalQty += Double.parseDouble(data[2]);  // ✅ direct double quantity add
            } catch (NumberFormatException e) {
                totalQty += 0.0;
            }
        }

        int uniqueItemCount = selectedProducts.size();
        int uniqueItemCountTab = selectedProducts.size();

        // ✅ Quantity set karo qtyTab pe
        if (qtyTab != null) {
            qtyTab.setText(String.format(Locale.US, "%.2f", totalQty)); // 3 decimal tak
        }

        // ✅ Quantity set karo cartBadge pe
        if (cartBadge != null) {
            if (totalQty > 0) {
                cartBadge.setText(String.format(Locale.US, "%.2f", totalQty));
                cartBadge.setVisibility(View.VISIBLE);
            } else {
                cartBadge.setVisibility(View.GONE);
            }
        }

        // ✅ itemCountTextView update properly
        if (itemCountTextView != null) {
            if (totalQty > 0) {
                itemCountTextView.setText(String.format(Locale.US, "%.2f", totalQty));
                itemCountTextView.setVisibility(View.VISIBLE);
            } else {
                itemCountTextView.setText("00.0");  // ✅ Empty cart case
                itemCountTextView.setVisibility(View.VISIBLE);
            }
        }

        // ✅ Unique item count set karo itemCountTab pe
        if (itemCountTab != null) {
            itemCountTab.setText(String.valueOf(uniqueItemCount));
        }

        Log.d("ITEM_COUNT_DEBUG", "updateItemCount -> totalQty=" + totalQty
                + " | uniqueItems=" + uniqueItemCount);
    }


    private void fetchProductCategories(int subcategoryId) {

        loadingProgress.setVisibility(View.VISIBLE); // Show before API call

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String outletId = prefs.getString(KEY_OUTLET_ID, "");

        RetrofitClient.getApiService().productCategoryData(subcategoryId, outletId)
                .enqueue(new Callback<ProductResponse>() {
                    @Override
                    public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {

                        loadingProgress.setVisibility(View.GONE); // Hide on success

                        if (response.isSuccessful() && response.body() != null) {

                            // ✅ Log full raw response (as JSON)
                            try {
                                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                                String json = gson.toJson(response.body());
                                Log.d("PRODUCT_API_JSON", json);
                            } catch (Exception e) {
                                Log.e("PRODUCT_API_JSON", "Failed to log JSON: " + e.getMessage());
                            }

                            List<ProductResponse.Datum> productList = response.body().getData();

                            // Normal logs
                            Log.d("PRODUCT_API", "Outlet ID used: " + outletId);
                            Log.d("PRODUCT_API", "Subcategory ID used: " + subcategoryId);
                            Log.d("PRODUCT_API", "Total products fetched: " + productList.size());


                            productAdapter = new ProductAdapter(productList, StartOrderActivity.this::updateSelectedProducts, selectedProductIds);
                            rvProductCategories.setAdapter(productAdapter);
                        } else {
                            Log.e("PRODUCT_API", "Response not successful ❌");
                        }
                    }

                    @Override
                    public void onFailure(Call<ProductResponse> call, Throwable t) {
                        Log.e("API_ERROR", "Product fetch failed: " + t.getMessage());
                    }
                });
    }


    private void fetchProductCategoriesTab(int subcategoryId) {

        // 👇 Get outletId from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String outletId = prefs.getString(KEY_OUTLET_ID, "");

        // 👇 Call API with subcategoryId and outletId
        RetrofitClient.getApiService().productCategoryData(subcategoryId, outletId)
                .enqueue(new Callback<ProductResponse>() {
                    @Override
                    public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<ProductResponse.Datum> productList = response.body().getData();

                            // 🔍 Debug log for unitType
                            for (ProductResponse.Datum p : productList) {
                                Log.d("API_DEBUG", "Product: " + p.getName() +
                                        " | categriId: " + p.getCategoryId() +
                                        " | gst_type: " + p.getGstType() +
                                        " | gst: " + p.getGst() +
                                        " | price=" + p.getOutlet_selling_price() +
                                        " | unitType=" + p.getProductUnitType());
                            }

                            productAdapterTab = new ProductAdapterTab(
                                    productList,
                                    StartOrderActivity.this::updateSelectedProducts,
                                    selectedProductIds
                            );
                            productTab.setAdapter(productAdapterTab);

                            // ✅ Apply saved view type (Grid/List)
                            applySavedViewType(productTab, productAdapterTab);
                        }
                    }


                    @Override
                    public void onFailure(Call<ProductResponse> call, Throwable t) {
                        Log.e("API_ERROR", "Product fetch failed: " + t.getMessage());
                    }
                });
    }


    private void updateSelectedProducts(int productId, String productName, double price) {
        boolean alreadyExists = selectedProducts.containsKey(productId);

        if (alreadyExists) {
            // Update quantity
            String[] data = selectedProducts.get(productId);

//            old code
//            int qty = Integer.parseInt(data[2]);

//            new code
//            int qty = (int) Double.parseDouble(data[2]); // ✅ FIXED: safe parse

            // --- NEW: read existing qty & unitPrice safely ---
            double existingQty = 0.0;
            double unitPrice = price; // fallback use passed price

            try {
                existingQty = Double.parseDouble(data[2]);
            } catch (Exception e) {
                existingQty = 1.0;
            }

            if (data.length > 3) {
                try {
                    unitPrice = Double.parseDouble(data[3]);
                } catch (Exception e) {
                    unitPrice = price;
                }
            } else {
                // older entries may have productData[1] as unit or total -> try to infer
                try {
                    double pField = Double.parseDouble(data[1]);
                    if (existingQty > 0) {
                        // assume pField might be totalPrice -> derive unit
                        unitPrice = pField / existingQty;
                    } else {
                        unitPrice = price;
                    }
                } catch (Exception e) {
                    unitPrice = price;
                }
            }

            double newQty = existingQty + 1.0;
            double newTotal = unitPrice * newQty;

            // store normalized 4-element array: {name, totalPrice, qty, unitPrice}
            selectedProducts.put(productId, new String[]{
                    productName,
                    String.format(Locale.US, "%.2f", newTotal),
                    String.format(Locale.US, "%.2f", newQty),
                    String.format(Locale.US, "%.2f", unitPrice)
            });

            Log.d("CART_DEBUG", "updateSelectedProducts -> updated existing: id=" + productId
                    + " | name=" + productName
                    + " | unitPrice=" + unitPrice
                    + " | newQty=" + newQty
                    + " | newTotal=" + newTotal);

        } else {
            // New product selection
            double unitPrice = price;
            double qty = 1.0;
            double total = unitPrice * qty;

            // store normalized 4-element array
            selectedProducts.put(productId, new String[]{
                    productName,
                    String.format(Locale.US, "%.2f", total),
                    String.format(Locale.US, "%.2f", qty),
                    String.format(Locale.US, "%.2f", unitPrice)
            });

            selectedProductIds.add(productId);

            Log.d("CART_DEBUG", "updateSelectedProducts -> added new: id=" + productId
                    + " | name=" + productName
                    + " | unitPrice=" + unitPrice
                    + " | qty=" + qty
                    + " | total=" + total);
        }

        // ✅ Always update or re-sync selectedProductList for large screen
        if (isLargeScreen) {
            boolean found = false;

            for (ProductResponse.Datum item : selectedProductList) {
                if (item.getId() == productId) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                ProductResponse.Datum selectedItem = new ProductResponse.Datum();
                selectedItem.setId(productId);
                selectedItem.setName(productName);
                selectedItem.setMrp(price);
                selectedProductList.add(selectedItem);
            }
        }

        updateTotalUI();
        updateCartSummary(); // ✅ this ensures animation & recyclerView update


    }


    private void updateTotalUI() {
        double totalAmountLocal = 0.0;

        for (String[] data : selectedProducts.values()) {

            // ❌ Old
//            int qty = (int) Double.parseDouble(data[2]);

            // ✅ New
            double qtyDouble = 0.0;
            try {
                qtyDouble = Double.parseDouble(data[2]);
            } catch (NumberFormatException e) {
                qtyDouble = 0.0;
            }
            int qty = (int) Math.round(qtyDouble);

            double price = Double.parseDouble(data[1]);
            totalAmountLocal += qty * price;
        }

        totalAmount = totalAmountLocal;
        String formattedTotal = "₹" + String.format("%.2f", totalAmount);

        Log.d("GRAND_TOTAL_DEBUG", "updateTotalUI -> Calculated=" + totalAmount
                + " | Formatted=" + formattedTotal);

        grandTotalTextView.setText(formattedTotal);

        Log.d("GRAND_TOTAL_DEBUG", "updateTotalUI -> grandTotalTextView now="
                + grandTotalTextView.getText().toString());

        if (productAdapter != null) productAdapter.notifyDataSetChanged();
        if (isLargeScreen && cartAdapterTab != null) cartAdapterTab.notifyDataSetChanged();

        updateItemCount();
    }


    private void openCartActivity() {

        Log.d("OPEN_CART", "🛒 openCartActivity() called");

        if (selectedProducts == null || selectedProducts.isEmpty()) {
            Toast.makeText(this, "Please select your products", Toast.LENGTH_SHORT).show();
            Log.d("OPEN_CART", "❌ selectedProducts is NULL or EMPTY");
            return;
        }

        Log.d("OPEN_CART", "=========================================");
        Log.d("OPEN_CART", "➡️  Products being passed to CartActivity");
        Log.d("OPEN_CART", "=========================================");

        int index = 1;

        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
            Integer productId = entry.getKey();
            String[] productDetails = entry.getValue();

            String name = productDetails.length > 0 ? productDetails[0] : "N/A";
            String totalPrice = productDetails.length > 1 ? productDetails[1] : "0.0";
            String qty = productDetails.length > 2 ? productDetails[2] : "0.0";
            String rate = productDetails.length > 3 ? productDetails[3] : "0.0";
            String basePrice = productDetails.length > 4 ? productDetails[4] : "0.0"; // ✅ Base Price add kiya

            Log.d("OPEN_CART", "🟢 Product #" + index++);
            Log.d("OPEN_CART", "   🧾 Product ID   : " + productId);
            Log.d("OPEN_CART", "   📦 Name         : " + name);
            Log.d("OPEN_CART", "   🔢 Quantity     : " + qty);
            Log.d("OPEN_CART", "   💰 Rate         : ₹" + rate);
            Log.d("OPEN_CART", "   💵 Total Price  : ₹" + totalPrice);
            Log.d("OPEN_CART", "   🧮 Base Price   : ₹" + basePrice);
            Log.d("OPEN_CART", "-----------------------------------------");
        }

        Log.d("OPEN_CART", "✅ Total Products: " + selectedProducts.size());
        Log.d("OPEN_CART", "=========================================");

        Intent intent = new Intent(StartOrderActivity.this, CartActivity.class);
        intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);

        Log.d("OPEN_CART", "➡️ Passing selectedProducts to CartActivity...");
        startActivityForResult(intent, 1);

        SharedPreferences sharedPreferences = StartOrderActivity.this.getSharedPreferences("OrderPrefs", MODE_PRIVATE);
        sharedPreferences.edit().clear().apply();
        sharedPreManager.setBoolean("tableBookingFirstAmount", false);

    }


    private void fetchCategories() {
        if (isFetching) {
            Log.d("FETCH_CATEGORIESs", "⏳ Already fetching, skipping...");
            return;
        }
        isFetching = true;
        loadingProgress.setVisibility(View.VISIBLE);

        SessionManager sessionManager = new SessionManager(StartOrderActivity.this);
        String parentId = sessionManager.getParentId();
        if (parentId == null) {
            isFetching = false;
            Log.e("FETCH_CATEGORIESs", "Parent ID is null, cannot fetch categories.");
            return;
        }

        RetrofitClient.getApiService().categoryData(Integer.parseInt(parentId))
                .enqueue(new Callback<CategoriesResponse>() {
                    @Override
                    public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {

                        isDataLoadedFromLocal = false; // ✅ API se aaya toh false
                        isFetching = false; // ✅ reset on response

                        if (response.code() == 429) {
                            if (fetchRetryCount < MAX_RETRY) {
                                long delay = (long) Math.pow(2, fetchRetryCount) * 1000; // 1s, 2s, 4s
                                fetchRetryCount++;
                                Log.e("FETCH_CATEGORIESs", "🚨 Too Many Requests! Retrying after " + delay + " ms...");
                                new Handler().postDelayed(() -> fetchCategories(), delay);
                            } else {
                                Log.e("FETCH_CATEGORIESs", "❌ Max retries reached. Showing cached data");
                                loadProductDataFromLocal();
                            }
                            return;
                        }

                        fetchRetryCount = 0; // reset on success
                        loadingProgress.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            CategoriesResponse categoriesResponse = response.body();

                            if (isLargeScreen) {
                                categoryAdapter = new CategoryAdapter(categoriesResponse, categoryId -> {
                                    fetchSubCategoriesTab(categoryId);
                                    resetBestSellerStyles();
                                });
                                categoryTab.setAdapter(categoryAdapter);
                            } else {
                                categoryAdapter = new CategoryAdapter(categoriesResponse, categoryId -> {
                                    fetchSubCategories(categoryId);
                                    resetBestSellerStyles();
                                });
                                rvCategories.setAdapter(categoryAdapter);
                            }

                            fetchBestSellers();
                        } else {
                            isDataLoadedFromLocal = true; // ✅ Failure par local load hoga
                            Log.e("FETCH_CATEGORIES_ERROR", "Response unsuccessful or body null");
                            loadProductDataFromLocal();
                        }

                        allCategories = response.body().getData();

                        for (CategoriesResponse.Datum category : allCategories) {
                            int categoryId = category.getId();
                            String categoryName = category.getName();
                            categoryMap.put(categoryId, categoryName);

                            for (CategoriesResponse.Datum.Subcategory sub : category.getSubcategories()) {
                                for (CategoriesResponse.Datum.Subcategory.Product product : sub.getProducts()) {
                                    productIdToCategoryId.put(product.getId(), categoryId);

                                    Log.d("CATEGORY_MAP_BUILDD",
                                            "ProductId: " + product.getId() +
                                                    " | ProductName: " + product.getName() +
                                                    " | CategoryId: " + categoryId +
                                                    " | CategoryName: " + categoryName);
                                }
                            }
                        }

                    }

                    @Override
                    public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                        isDataLoadedFromLocal = true; // ✅ Failure par local load hoga
                        isFetching = false; // ✅ reset on failure
                        Log.e("API_ERROR", "Failed to fetch categories: " + t.getMessage());
                        loadProductDataFromLocal();
                    }
                });
    }


    // Add this helper method to reset Best Seller styles
    private void resetBestSellerStyles() {
        cardBestSeller.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white));
        tvBestSeller.setTextColor(Color.BLACK);
        tvBestSeller.setTypeface(null, Typeface.NORMAL);
    }


    private void fetchSubCategories(int categoryId) {

        RetrofitClient.getApiService().subCategoryData(categoryId).enqueue(new Callback<SubCategoriesResponse>() {
            @Override
            public void onResponse(Call<SubCategoriesResponse> call, Response<SubCategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<SubCategoriesResponse.Datum> subcategories = response.body().getData();
                    if (isLargeScreen) {
                        SubcategoryAdapter subcategoryAdapter = new SubcategoryAdapter(response.body(), StartOrderActivity.this::fetchProductCategoriesTab);
                        subCategoryTab.setAdapter(subcategoryAdapter);

                        // ✅ Auto click first subcategory if exists
                        if (!subcategories.isEmpty()) {
                            fetchProductCategoriesTab(subcategories.get(0).getId());
                        }
                    } else {
                        SubcategoryAdapter subcategoryAdapter = new SubcategoryAdapter(response.body(), StartOrderActivity.this::fetchProductCategories);
                        rvSubCategories.setAdapter(subcategoryAdapter);

                        // ✅ Auto click first subcategory if exists
                        if (!subcategories.isEmpty()) {
                            fetchProductCategories(subcategories.get(0).getId());
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<SubCategoriesResponse> call, Throwable throwable) {
                Log.e("API_ERROR", "Failed to fetch subcategories: " + throwable.getMessage());
            }
        });
    }


    private void fetchSubCategoriesTab(int categoryId) {

        RetrofitClient.getApiService().subCategoryData(categoryId).enqueue(new Callback<SubCategoriesResponse>() {
            @Override
            public void onResponse(Call<SubCategoriesResponse> call, Response<SubCategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<SubCategoriesResponse.Datum> subcategories = response.body().getData();
                    SubcategoryAdapterTab subcategoryAdapterTab = new SubcategoryAdapterTab(response.body(), StartOrderActivity.this::fetchProductCategoriesTab);
                    subCategoryTab.setAdapter(subcategoryAdapterTab);

                    // ✅ Auto click first subcategory if exists
                    if (!subcategories.isEmpty()) {
                        fetchProductCategoriesTab(subcategories.get(0).getId());
                    }
                }
            }

            @Override
            public void onFailure(Call<SubCategoriesResponse> call, Throwable throwable) {
                Log.e("API_ERROR", "Failed to fetch subcategories: " + throwable.getMessage());
            }
        });
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent upIntent = new Intent(this, HomeActivity.class);
        upIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(upIntent);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }


    //fix
    private void checkPendingOrderData() {
        Log.d("CHECK_PENDING", "👉 checkPendingOrderData() called. isLargeScreen=" + isLargeScreen);

        SharedPreferences sharedPreferences = getSharedPreferences("OrderPrefs", MODE_PRIVATE);
        boolean isFromPending = sharedPreferences.getBoolean("FROM_PENDING", false);

        if (isFromPending) {
            String orderNo = sharedPreferences.getString("ORDER_NO", "");
            Log.d("CHECK_PENDING", "🔄 From Pending Order: " + orderNo);
            if (!orderNo.isEmpty()) {
                List<Pending> pendingList = databaseHelper.getOrdersByOrderNoInPendingStatus(orderNo);
                Log.d("CHECK_PENDING", "✅ Pending list size: " + pendingList.size());
                loadPendingProducts(pendingList);
            }
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("FROM_PENDING", false);
            editor.apply();
        }
    }


    // ✅ Final fixed loadPendingProducts method
    private void loadPendingProducts(List<Pending> pendingList) {
        if (pendingList == null || pendingList.isEmpty()) {
            Log.d("PENDING_LOAD", "⚠️ No pending items found to load.");
            return;
        }

        Log.d("PENDING_LOAD", "✅ Loading " + pendingList.size() + " pending products...");

        // Reset data
        selectedProducts.clear();
        selectedProductIds.clear();
        selectedProductList.clear();

        double totalSum = 0.0;

        for (Pending item : pendingList) {
            int id = item.getProductID();
            String name = item.getProduct();
            double qty = item.getQuantity();
            double rate = item.getRate();
            double total = qty * rate;

            selectedProducts.put(id, new String[]{
                    name,
                    String.valueOf(total),
                    String.valueOf(qty),
                    String.valueOf(rate)
            });
            selectedProductIds.add(id);

            ProductResponse.Datum datum = new ProductResponse.Datum();
            datum.setId(id);
            datum.setName(name);
            datum.setOutlet_selling_price(rate);
            selectedProductList.add(datum);

            totalSum += total;
        }

        grandTotalTextView.setText("₹" + String.format(Locale.US, "%.2f", totalSum));
        updateCartSummary();

        Log.d("PENDING_LOAD", "✅ Added " + pendingList.size() + " items to cart data");

        // 🔥 Now setup RecyclerView after data is ready
        if (isLargeScreen) {
            cartBigScreen.setVisibility(View.VISIBLE);
            cartAnime.setVisibility(View.GONE);

            if (cartBigScreen.getLayoutManager() == null) {
                cartBigScreen.setLayoutManager(new LinearLayoutManager(this));
            }

            if (cartAdapterTab == null) {
                Log.d("PENDING_UI", "🆕 Creating CartAdapterTab...");
                cartAdapterTab = new CartAdapterTab(
                        this,
                        selectedProductList,
                        selectedProducts,
                        selectedProductIds,
                        grandTotalTextView,
                        new CartAdapterTab.CartUpdateListener() {
                            @Override
                            public void onCartUpdated() {
                                updateItemCount();
                            }

                            @Override
                            public void onProductRemoved(int productId) {
                                updateItemCount();
                            }
                        }
                );
                cartBigScreen.setAdapter(cartAdapterTab);
            } else {
                Log.d("PENDING_UI", "♻️ Refreshing existing CartAdapterTab...");
                cartAdapterTab.notifyDataSetChanged();
            }

            cartBigScreen.scrollToPosition(selectedProductList.size() - 1);
        }

        updateItemCount();
        Log.d("PENDING_UI", "✅ Cart updated successfully. Items: " + selectedProductList.size());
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


    private double getSafePrice(double mrp, Object sellingPrice) {
        double safePrice = mrp;
        try {
            if (sellingPrice != null) {
                String spStr = sellingPrice.toString().trim();
                if (!spStr.isEmpty()) {
                    double sp = Double.parseDouble(spStr);
                    if (sp > 0) {
                        safePrice = sp;
                    }
                }
            }
        } catch (Exception e) {
            Log.e("OFFLINE_PRICE", "Error parsing selling price, fallback to MRP");
        }
        return safePrice;
    }


    private void loadProductDataFromLocal() {
        try {

            isDataLoadedFromLocal = true; // ✅ YAHAN SET KARO


            loadingProgress.setVisibility(View.VISIBLE); // ✅ Show loader at start

            FileInputStream fis = openFileInput("product_data.json");
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
            fis.close();

            Gson gson = new Gson();
            CategoriesResponse data = gson.fromJson(builder.toString(), CategoriesResponse.class);

            // ✅ Populate categories
            if (isLargeScreen) {
                categoryAdapter = new CategoryAdapter(data, categoryId -> {
                    loadSubcategoriesFromLocal(categoryId);
                    resetBestSellerStyles();
                });
                categoryTab.setAdapter(categoryAdapter);
            } else {
                categoryAdapter = new CategoryAdapter(data, categoryId -> {
                    loadSubcategoriesFromLocal(categoryId);
                    resetBestSellerStyles();
                });
                rvCategories.setAdapter(categoryAdapter);
            }

            // ✅ Populate best seller products - FIXED: Properly handle selling price like online version
            List<CategoriesResponse.BestSaller> bestSallerList = data.getBestSaller();
            List<ProductResponse.Datum> productList = new ArrayList<>();

            for (CategoriesResponse.BestSaller item : bestSallerList) {
                File f = new File(getFilesDir(), "product_images/" + item.getId() + ".png");

                ProductResponse.Datum product = new ProductResponse.Datum();
                product.setId(item.getId());
                product.setName(item.getName());
                product.setMrp(item.getMrp());
                product.setImage("file://" + getFilesDir() + "/product_images/" + item.getId() + ".png");

                // ✅ FIX: Handle selling price exactly like in fetchBestSellers()
                if (item.getSellingPrice() != null) {
                    try {
                        double safeSellingPrice = Double.parseDouble(item.getSellingPrice().toString());
                        product.setOutlet_selling_price(safeSellingPrice);
                    } catch (Exception e) {
                        product.setOutlet_selling_price(item.getMrp()); // fallback to MRP
                    }
                } else {
                    product.setOutlet_selling_price(item.getMrp()); // fallback to MRP
                }

                // ✅ UnitType bhi set karo (VERY IMPORTANT)
                if (item.getProductUnitType() != null) {
                    product.setProductUnitType(item.getProductUnitType());
                } else {
                    product.setProductUnitType("PIECE"); // fallback default
                }

                productList.add(product);
            }

            if (isLargeScreen) {
                productAdapterTab = new ProductAdapterTab(productList, StartOrderActivity.this::updateSelectedProducts, selectedProductIds);
                productTab.setAdapter(productAdapterTab);
            } else {
                productAdapter = new ProductAdapter(productList, StartOrderActivity.this::updateSelectedProducts, selectedProductIds);
                rvProductCategories.setAdapter(productAdapter);
            }

            Log.d("OFFLINE_MODE", "✅ Offline product data loaded successfully");
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("OFFLINE_MODE", "❌ Failed to load local product data: " + e.getMessage());
        } finally {
            loadingProgress.setVisibility(View.GONE); // ✅ Hide loader in all cases
        }
    }


    private void loadProductsFromLocal(int subcategoryId) {
        try {
            loadingProgress.setVisibility(View.VISIBLE); // ✅ Show loader at start

            FileInputStream fis = openFileInput("product_data.json");
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
            fis.close();

            Gson gson = new Gson();
            CategoriesResponse data = gson.fromJson(builder.toString(), CategoriesResponse.class);

            List<ProductResponse.Datum> productList = new ArrayList<>();

            for (CategoriesResponse.Datum category : data.getData()) {
                if (category.getSubcategories() != null) {
                    for (CategoriesResponse.Datum.Subcategory subcategory : category.getSubcategories()) {
                        if (subcategory.getId() == subcategoryId && subcategory.getProducts() != null) {
                            for (CategoriesResponse.Datum.Subcategory.Product product : subcategory.getProducts()) {
                                ProductResponse.Datum datum = new ProductResponse.Datum();
                                datum.setId(product.getId());
                                datum.setName(product.getName());
                                datum.setMrp(product.getMrp());

                                double safePrice = getSafePrice(product.getMrp(), product.getSellingPrice());
                                datum.setOutlet_selling_price(safePrice);

                                // ✅ unit type offline me bhi set karo
                                if (product.getProductUnitType() != null) {
                                    datum.setProductUnitType(product.getProductUnitType());
                                } else {
                                    datum.setProductUnitType("PIECE");
                                }


                                File imageFile = new File(getFilesDir(), "product_images/" + product.getId() + ".png");
                                if (imageFile.exists()) {
                                    datum.setImage("file://" + imageFile.getAbsolutePath());
                                } else {
                                    datum.setImage(product.getImage());
                                }

                                productList.add(datum);
                            }
                            break;
                        }
                    }
                }
            }

            if (isLargeScreen) {
                productAdapterTab = new ProductAdapterTab(productList, StartOrderActivity.this::updateSelectedProducts, selectedProductIds);
                productTab.setAdapter(productAdapterTab);
            } else {
                productAdapter = new ProductAdapter(productList, StartOrderActivity.this::updateSelectedProducts, selectedProductIds);
                rvProductCategories.setAdapter(productAdapter);
            }
        } catch (Exception e) {
            Log.e("OFFLINE_MODE", "❌ Failed to load products: " + e.getMessage());
        } finally {
            loadingProgress.setVisibility(View.GONE); // ✅ Always hide loader
        }
    }


    private void loadSubcategoriesFromLocal(int categoryId) {
        try {
            FileInputStream fis = openFileInput("product_data.json");
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
            fis.close();

            Gson gson = new Gson();
            CategoriesResponse data = gson.fromJson(builder.toString(), CategoriesResponse.class);

            // Find the selected category
            for (CategoriesResponse.Datum category : data.getData()) {
                if (category.getId() == categoryId) {
                    List<CategoriesResponse.Datum.Subcategory> subcategories = category.getSubcategories();

                    if (isLargeScreen) {
                        // Create a dummy SubCategoriesResponse for the adapter
                        SubCategoriesResponse response = new SubCategoriesResponse();
                        response.setData(new ArrayList<>());

                        for (CategoriesResponse.Datum.Subcategory subcat : subcategories) {
                            SubCategoriesResponse.Datum datum = new SubCategoriesResponse.Datum();
                            datum.setId(subcat.getId());
                            datum.setName(subcat.getName());
                            response.getData().add(datum);
                        }

                        SubcategoryAdapterTab subcategoryAdapterTab = new SubcategoryAdapterTab(
                                response,
                                subcategoryId -> loadProductsFromLocal(subcategoryId)
                        );
                        subCategoryTab.setAdapter(subcategoryAdapterTab);

                        // Auto-click first subcategory if exists
                        if (!subcategories.isEmpty()) {
                            loadProductsFromLocal(subcategories.get(0).getId());
                        }
                    } else {
                        // Similar logic for small screen
                        SubCategoriesResponse response = new SubCategoriesResponse();
                        response.setData(new ArrayList<>());

                        for (CategoriesResponse.Datum.Subcategory subcat : subcategories) {
                            SubCategoriesResponse.Datum datum = new SubCategoriesResponse.Datum();
                            datum.setId(subcat.getId());
                            datum.setName(subcat.getName());
                            response.getData().add(datum);
                        }

                        SubcategoryAdapter subcategoryAdapter = new SubcategoryAdapter(
                                response,
                                subcategoryId -> loadProductsFromLocal(subcategoryId)
                        );
                        rvSubCategories.setAdapter(subcategoryAdapter);

                        // Auto-click first subcategory if exists
                        if (!subcategories.isEmpty()) {
                            loadProductsFromLocal(subcategories.get(0).getId());
                        }
                    }
                    break;
                }
            }
        } catch (Exception e) {
            Log.e("OFFLINE_MODE", "❌ Failed to load subcategories: " + e.getMessage());
        }
    }


    private void debugProductJson() {
        try {
            FileInputStream fis = openFileInput("product_data.json");
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
            fis.close();

            Log.d("DEBUG_JSON", builder.toString()); // 👈 pura JSON logcat me aa jayega

        } catch (Exception e) {
            Log.e("DEBUG_JSON", "Error reading product_data.json", e);
        }
    }


    public HashMap<Integer, String[]> getSelectedProducts() {
        return (HashMap<Integer, String[]>) selectedProducts;
    }

    // getter for cartAdapterTab
    public CartAdapterTab getCartAdapterTab() {
        return cartAdapterTab;
    }

    public Set<Integer> getSelectedProductIds() {
        return selectedProductIds;
    }

    public List<ProductResponse.Datum> getSelectedProductList() {
        return selectedProductList;
    }

    private void showKotDialog() {
        Dialog dialog = new Dialog(StartOrderActivity.this);
        dialog.setContentView(R.layout.pay_dialog);
        dialog.setCancelable(true);

        ImageView close = dialog.findViewById(R.id.btnClose);
        RecyclerView recyclerView = dialog.findViewById(R.id.paymentRecyclerView);
        Button printPay = dialog.findViewById(R.id.btnPymentType);

        close.setOnClickListener(v -> dialog.dismiss());
        recyclerView.setLayoutManager(new GridLayoutManager(StartOrderActivity.this, 3));

        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        int adminId = prefs.getInt("admin_id", -1);

        ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);
        Call<PaymentGetResponse> call = apiInterface.getPaymentData(0, "", adminId);

        call.enqueue(new Callback<PaymentGetResponse>() {
            @Override
            public void onResponse(Call<PaymentGetResponse> call, Response<PaymentGetResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<PaymentGetResponse.Datum> paymentList = response.body().getData();

                    PaymentAdapter adapter = new PaymentAdapter(StartOrderActivity.this, paymentList, payment -> {
                    });

                    if (!paymentList.isEmpty()) {
                        adapter.setSelectedPayment(paymentList.get(0));
                    }

                    recyclerView.setAdapter(adapter);

                    printPay.setOnClickListener(v -> {
                        PaymentGetResponse.Datum selected = adapter.getSelectedPayment();
                        if (selected != null) {
                            Intent intent = new Intent(StartOrderActivity.this, KOT_ReciptActivity.class);
                            intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
                            intent.putExtra("totalPrice", grandTotalTextView.getText().toString());

                            // Generate Bill No
                            String billNo = "KOT-" + System.currentTimeMillis();
                            intent.putExtra("billNo", billNo);

                            // Generate Date
                            String currentDate = new SimpleDateFormat("dd-MM-yyyy hh:mm a", Locale.getDefault()).format(new Date());
                            intent.putExtra("date", currentDate);

                            startActivity(intent);
                            dialog.dismiss();
                        } else {
                            Toast.makeText(StartOrderActivity.this, "Please select a payment type!", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<PaymentGetResponse> call, Throwable t) {
                Toast.makeText(StartOrderActivity.this, "Failed to load payments", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }


    private void fetchCategoriesTab() {
        // ✅ Parent ID ko retrieve karein
        SessionManager sessionManager = new SessionManager(StartOrderActivity.this);
        String parentId = sessionManager.getParentId();

        if (parentId == null) {
            Log.e("FETCH_CATEGORIESTab", "Parent ID is null, cannot fetch categories.");
            return;  // Parent ID na ho to API call na kare
        }

        // ✅ Parent ID ko API me pass karein
        RetrofitClient.getApiService().categoryData(Integer.parseInt(parentId)).enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CategoryAdapter categoryAdapter = new CategoryAdapter(response.body(), StartOrderActivity.this::fetchSubCategoriesTab);
                    rvCategories.setAdapter(categoryAdapter);
                    Log.d("FETCH_CATEGORIESTab", "Categories fetched successfully for Parent ID: " + parentId);
                }
            }

            @Override
            public void onFailure(Call<CategoriesResponse> call, Throwable throwable) {
                Log.e("API_ERROR", "Failed to fetch categories: " + throwable.getMessage());
            }
        });
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // ✅ Handle Product Updates
        if (resultCode == RESULT_OK && data != null && data.hasExtra("updatedProducts")) {
            selectedProducts = (HashMap<Integer, String[]>) data.getSerializableExtra("updatedProducts");

            // Clear everything
            selectedProductIds.clear();
            selectedProductList.clear();
            selectedItemCount = 0;
            totalAmount = 0.0;

            for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
                int productId = entry.getKey();
                String[] productDetails = entry.getValue();

                // Safety check
                if (productDetails.length < 3) {
                    productDetails = new String[]{productDetails[0], productDetails[1], "1.000"};
                    selectedProducts.put(productId, productDetails);
                }

                double qtyDouble = 0.0;
                try {
                    qtyDouble = Double.parseDouble(productDetails[2]);  // ✅ "1.000" handled
                } catch (NumberFormatException e) {
                    qtyDouble = 0.0;
                }

                int quantity = (int) Math.round(qtyDouble);  // ✅ agar integer chahiye
                double price = 0.0;
                try {
                    price = Double.parseDouble(productDetails[1]);
                } catch (NumberFormatException e) {
                    price = 0.0;
                }

                selectedItemCount += quantity;
                selectedProductIds.add(productId);

                if (isLargeScreen) {
                    ProductResponse.Datum item = new ProductResponse.Datum();
                    item.setId(productId);
                    item.setName(productDetails[0]);
                    item.setMrp(price);
                    selectedProductList.add(item);
                }
            }


            updateTotalUI();

            if (productAdapter != null) productAdapter.notifyDataSetChanged();
            if (productAdapterTab != null) productAdapterTab.notifyDataSetChanged();
            if (cartAdapterTab != null) cartAdapterTab.notifyDataSetChanged();
        }

        // ✅ Handle Table Selection (REQUEST_SELECT_TABLE)
        if (requestCode == REQUEST_SELECT_TABLE && resultCode == RESULT_OK && data != null) {
            selectedTableId = data.getStringExtra("SELECTED_TABLE_ID");
            selectedTableName = data.getStringExtra("SELECTED_TABLE_NAME");

            table.setText("Table");
            table.setVisibility(View.VISIBLE);

            saveSelectedTable(); // ✅ Save table in SharedPreferences after selection
        }

        updateCartSummary(); // 🔥 Always update cart summary at the end
    }

    // ✅ Save selected table to SharedPreferences
    private void saveSelectedTable() {
        SharedPreferences prefs = getSharedPreferences("TablePrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("SELECTED_TABLE_ID", selectedTableId);
        editor.putString("SELECTED_TABLE_NAME", selectedTableName);
        editor.apply();
    }

    // ✅ Load selected table from SharedPreferences
    private void loadSelectedTable() {
        SharedPreferences prefs = getSharedPreferences("TablePrefs", MODE_PRIVATE);
        selectedTableId = prefs.getString("SELECTED_TABLE_ID", "");
        selectedTableName = prefs.getString("SELECTED_TABLE_NAME", "");

        if (!selectedTableName.isEmpty()) {
            table.setText("Selected Table: " + selectedTableName);
            table.setVisibility(View.VISIBLE);
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data, @NonNull ComponentCaller caller) {
        super.onActivityResult(requestCode, resultCode, data, caller);
        if (requestCode == REQUEST_ENABLE_BT) {
            if (resultCode == RESULT_OK) {
                checkBluetoothConnectPermissionAndConnect(mac1);
            } else {
                Toast.makeText(this, "Bluetooth enabling was cancelled", Toast.LENGTH_SHORT).show();
            }
        }
    }


    private void checkBluetoothConnectPermissionAndConnect(String mac) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, REQUEST_BLUETOOTH_CONNECT_PERMISSION);
        } else {
            if (isInnerPrinterAvailable()) {
                //connectToInnerPrinter();
                //  connectSelectedPrinter(mac);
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


   /* // Constants for configuration
    private static final int MAX_CONNECTION_RETRIES = 3;
    private static final int RETRY_DELAY_MS = 2000;  // 2 seconds
    private static final int SOCKET_TIMEOUT_MS = 10000;  // 10 seconds for reads

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void connectToInnerPrinter() {
        new Thread(() -> {
            for (int attempt = 1; attempt <= MAX_CONNECTION_RETRIES; attempt++) {
                try {
                    // Check permissions upfront
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED ||
                                ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                            runOnUiThread(() -> Toast.makeText(this, "Bluetooth permissions required. Please grant them.", Toast.LENGTH_LONG).show());
                            return;
                        }
                    }

                    // If global connection exists and is valid, reuse it
                    if (BluetoothUtil.globalConnected &&
                            BluetoothUtil.globalSocket != null &&
                            BluetoothUtil.globalSocket.isConnected() &&
                            BluetoothUtil.globalOut != null) {
                        bluetoothSocket = BluetoothUtil.globalSocket;
                        outputStream = BluetoothUtil.globalOut;
                        isPrinterConnected = true;
                        runOnUiThread(() -> Toast.makeText(this, "Printer Already Connected", Toast.LENGTH_SHORT).show());
                        Log.d("BLUETOOTH_CONNECT", "Reusing existing connection.");
                        return;
                    }

                    // Reset globals if no valid connection
                    BluetoothUtil.globalConnected = false;
                    BluetoothUtil.globalSocket = null;
                    BluetoothUtil.globalOut = null;
                    isPrinterConnected = false;

                    // Retrieve MAC address
                    SharedPreferences prefs = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                    String mac = prefs.getString("selected_printer_mac", "");
                    if (mac == null || mac.isEmpty()) {
                        runOnUiThread(() -> Toast.makeText(this, "Please select a printer in settings.", Toast.LENGTH_SHORT).show());
                        Log.w("BLUETOOTH_CONNECT", "No MAC address found.");
                        return;
                    }

                    BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
                    if (adapter == null || !adapter.isEnabled()) {
                        runOnUiThread(() -> Toast.makeText(this, "Bluetooth is not enabled.", Toast.LENGTH_SHORT).show());
                        Log.w("BLUETOOTH_CONNECT", "Bluetooth adapter not available.");
                        return;
                    }

                    BluetoothDevice device = adapter.getRemoteDevice(mac);
                    if (device.getBondState() != BluetoothDevice.BOND_BONDED) {
                        runOnUiThread(() -> Toast.makeText(this, "Printer not paired. Please pair it first.", Toast.LENGTH_SHORT).show());
                        Log.w("BLUETOOTH_CONNECT", "Device not bonded: " + mac);
                        return;
                    }

                    if (adapter.isDiscovering()) {
                        adapter.cancelDiscovery();
                    }

                    Log.d("BLUETOOTH_CONNECT", "Attempting connection (attempt " + attempt + "/" + MAX_CONNECTION_RETRIES + ") to " + mac);

                    bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID);

                    // Set socket timeout to prevent indefinite hangs
                    bluetoothSocket.connect();  // Blocking call

                    // Verify connection and set read timeout
                    if (!bluetoothSocket.isConnected()) {
                        throw new IOException("Socket not connected after connect()");
                    }
                    bluetoothSocket.getInputStream().available();  // Test read (helps detect closure)
                  //  bluetoothSocket.setSoTimeout(SOCKET_TIMEOUT_MS);  // Prevent read timeouts

                    outputStream = bluetoothSocket.getOutputStream();

                    // Save globally on success
                    BluetoothUtil.globalSocket = bluetoothSocket;
                    BluetoothUtil.globalOut = outputStream;
                    BluetoothUtil.globalConnected = true;
                    isPrinterConnected = true;

                    runOnUiThread(() -> Toast.makeText(this, "Printer Connected Successfully", Toast.LENGTH_SHORT).show());
                    Log.d("BLUETOOTH_CONNECT", "Connection established on attempt " + attempt);
                    return;  // Success, exit retry loop

                } catch (IOException e) {
                    Log.e("BLUETOOTH_CONNECT", "Connection attempt " + attempt + " failed: " + e.getMessage(), e);

                    // Reset socket on failure
                    if (bluetoothSocket != null) {
                        try {
                            bluetoothSocket.close();
                        } catch (IOException closeEx) {
                            Log.w("BLUETOOTH_CONNECT", "Failed to close socket: " + closeEx.getMessage());
                        }
                        bluetoothSocket = null;
                    }

                    // If not the last attempt, wait and retry
                    if (attempt < MAX_CONNECTION_RETRIES) {
                        try {
                            Thread.sleep(RETRY_DELAY_MS);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            Log.w("BLUETOOTH_CONNECT", "Retry interrupted.");
                            return;
                        }
                    } else {
                        // Final failure
                        runOnUiThread(() -> {
                            String errorMsg = "Failed to connect after " + MAX_CONNECTION_RETRIES + " attempts. " +
                                    (e.getMessage().contains("timeout") ? "Check if printer is on and in range." : "Error: " + e.getMessage());
                            Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
                        });
                        Log.e("BLUETOOTH_CONNECT", "All connection attempts failed.");
                    }
                } catch (Exception e) {
                    Log.e("BLUETOOTH_CONNECT", "Unexpected error: " + e.getMessage(), e);
                    runOnUiThread(() -> Toast.makeText(this, "Unexpected connection error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                    return;
                }
            }
        }).start();
    }*/

    private void disconnectBluetooth() {
        if (!isPrinterConnected) return;

        isPrinterConnected = false;
        BluetoothUtil.globalConnected = false;

        if (outputStream != null) {
            try {
                outputStream.close();
            } catch (IOException e) {
                Log.e("BLUETOOTH_DISCONNECT", "Error closing output stream: " + e.getMessage(), e);
            }
            outputStream = null;
            BluetoothUtil.globalOut = null;
        }

        if (bluetoothSocket != null) {
            try {
                bluetoothSocket.close();
            } catch (IOException e) {
                Log.e("BLUETOOTH_DISCONNECT", "Error closing socket: " + e.getMessage(), e);
            }
            bluetoothSocket = null;
            BluetoothUtil.globalSocket = null;
        }

        innerPrinterDevice = null;
        Log.d("BLUETOOTH_DISCONNECT", "Bluetooth disconnected.");
    }

    // In onDestroy(), call disconnectBluetooth() as before
    @Override
    protected void onDestroy() {
        super.onDestroy();
        unbindPrinterService();
        // disconnectBluetooth();
    }


    private void unbindPrinterService() {
        try {
            if (printerService != null) {
                unbindService(printerServiceConnection);
                printerService = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    //For showing QR on front LED
    private void showQrOnFrontLed(String qrContent) {
        // Create a local reference to avoid race conditions
        final IPrinterService localPrinterService = printerService;

        if (localPrinterService == null) {
            Log.e("PrinterService", "❌ Printer service not connected");
            runOnUiThread(() -> Toast.makeText(StartOrderActivity.this,
                    "Printer service not available", Toast.LENGTH_SHORT).show());

            // Attempt to reconnect
            bindPrinterService();
            return;
        }

        new Thread(() -> {
            try {
                Log.d("QR_DEBUG", "Attempting to show QR on LED: " + qrContent.substring(0, Math.min(50, qrContent.length())) + "...");

                // Double-check with local reference
                if (localPrinterService == null) {
                    Log.e("PRINTER_SERVICE", "Service became null after thread start");
                    runOnUiThread(() -> Toast.makeText(StartOrderActivity.this,
                            "Printer service disconnected", Toast.LENGTH_SHORT).show());
                    return;
                }

                // 1. First initialize the LCD
                int initResult = localPrinterService.configLcd(0);
                Log.d("QR_DEBUG", "LCD initialization result: " + initResult);

                if (initResult != 0) {
                    Log.e("LCD_ERROR", "Failed to initialize LCD: " + initResult);
                    runOnUiThread(() -> Log.e("LCD_ERROR", "Failed to initialize LCD: " + initResult));
                    return;
                }

                // 2. Generate QR code bitmap
                Bitmap bitmap;
                try {
                    BitMatrix bitMatrix = new MultiFormatWriter().encode(
                            qrContent,
                            BarcodeFormat.QR_CODE,
                            240, 240, null);

                    bitmap = Bitmap.createBitmap(240, 240, Bitmap.Config.ARGB_8888);
                    for (int x = 0; x < 240; x++) {
                        for (int y = 0; y < 240; y++) {
                            bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                        }
                    }
                    Log.d("QR_DEBUG", "QR bitmap generated successfully");
                } catch (WriterException e) {
                    Log.e("QR_GENERATION", "Failed to generate QR code: " + e.getMessage());
                    runOnUiThread(() -> Toast.makeText(StartOrderActivity.this,
                            "QR generation failed", Toast.LENGTH_SHORT).show());
                    return;
                }

                // 3. Display on LCD with final null check
                if (localPrinterService == null) {
                    Log.e("PRINTER_SERVICE", "Service became null before showLcdBitmap");
                    runOnUiThread(() -> Toast.makeText(StartOrderActivity.this,
                            "Printer service disconnected before display", Toast.LENGTH_SHORT).show());
                    return;
                }

                int result = localPrinterService.showLcdBitmap(bitmap);
                Log.d("QR_DEBUG", "LCD display result: " + result);

                runOnUiThread(() -> {
                    if (result == 0) {
                        Log.d("LCD_SUCCESS", "QR displayed successfully");
//                        Toast.makeText(ReciptActivity.this, "QR displayed on LED", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e("LCD_ERROR", "Failed to show QR: " + result);
                        String errorMessage = "Display failed: " + result;
                        if (result == -1100) {
                            errorMessage = "LCD not ready. Check printer connection.";
                        }
                        Toast.makeText(StartOrderActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (RemoteException e) {
                Log.e("PRINTER_SERVICE", "RemoteException: Printer service communication failed", e);
                runOnUiThread(() -> {
                    printerService = null; // Reset service reference
                    Toast.makeText(StartOrderActivity.this,
                            "Printer service disconnected during operation", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                Log.e("QR_DISPLAY", "Unexpected error: " + e.getMessage(), e);
                runOnUiThread(() -> Toast.makeText(StartOrderActivity.this,
                        "Display error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }


    // Simplify your ServiceConnection to just one implementation
    private ServiceConnection printerServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            Log.d("PRINTER_SERVICE", "✅ Printer service connected");
            printerService = IPrinterService.Stub.asInterface(service);

            // Test the connection immediately
            try {
                if (printerService != null) {
                    int testResult = printerService.configLcd(0);
                    Log.d("PRINTER_SERVICE", "Connection test result: " + testResult);
                }
            } catch (RemoteException e) {
                Log.e("PRINTER_SERVICE", "Connection test failed", e);
                printerService = null;
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            Log.e("PRINTER_SERVICE", "❌ Printer service disconnected");
            printerService = null;

            // Attempt to reconnect after delay
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Log.d("PRINTER_SERVICE", "Attempting to reconnect...");
                bindPrinterService();
            }, 3000);
        }
    };

    // Update your bind/unbind methods to use the single connection
    private void bindPrinterService() {
        try {
            Intent intent = new Intent();
            intent.setPackage("net.nyx.printerservice");
            intent.setAction("net.nyx.printerservice.IPrinterService");
            bindService(intent, printerServiceConnection, Context.BIND_AUTO_CREATE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String generateUpiUrl(double grandTotal, String billNo) {
        String upiId = "paytm.s11orey@pty";
        String name = "Shri Krishan Dairy";
        String transactionNote = "Bill No: " + billNo;
        String currency = "INR";

        return "upi://pay?" +
                "pa=" + upiId +
                "&pn=" + name +
                "&tn=" + transactionNote +
                "&am=" + grandTotal +
                "&cu=" + currency;
    }


    private void attemptBluetoothConnection(String mac) {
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
            checkBluetoothConnectPermissionAndConnect(mac);
        }
    }


    private void printOneTouchUSB(String companyName, String address, String phone,
                                  String cashier, String restroType, String gstNo,
                                  String orderNo, String billNo, String tokenNo,
                                  String date, double grandTotal, double roundedAmt,
                                  String rupeeInWords, Map<Integer, String[]> itemsToPrint, String header, String footer, String headerSecond, String footerSecond) {

        if (usbManager == null) {
            Toast.makeText(this, "USB Manager not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
        for (UsbDevice device : deviceList.values()) {
            Log.d("USB_DEVICE", "Vendor ID: " + device.getVendorId() + ", Product ID: " + device.getProductId());

            if (device.getInterfaceCount() > 0) {
                UsbInterface intf = device.getInterface(0);
                for (int j = 0; j < intf.getEndpointCount(); j++) {
                    UsbEndpoint ep = intf.getEndpoint(j);
                    if (ep.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK &&
                            ep.getDirection() == UsbConstants.USB_DIR_OUT) {

                        usbDevice = device;
                        if (usbManager.hasPermission(device)) {
                            UsbPrintData printData = new UsbPrintData(
                                    companyName, address, phone, cashier,
                                    restroType, gstNo, orderNo, billNo,
                                    tokenNo, date, grandTotal, roundedAmt, rupeeInWords, itemsToPrint, header, footer, headerSecond, footerSecond
                            );
                            new Handler(Looper.getMainLooper()).postDelayed(() -> setupAndPrint(device, printData), 500);
                        } else {
                            PendingIntent permissionIntent = PendingIntent.getBroadcast(
                                    this, 0, new Intent(ACTION_USB_PERMISSION), PendingIntent.FLAG_IMMUTABLE
                            );
                            usbManager.requestPermission(device, permissionIntent);
                        }
                        return;
                    }
                }
            }
        }

        Toast.makeText(this, "No compatible USB printer found", Toast.LENGTH_SHORT).show();
    }


    private void setupAndPrint(UsbDevice device, UsbPrintData printData) {
        usbConnection = usbManager.openDevice(device);

        if (usbConnection == null) {
            Toast.makeText(this, "Failed to open USB connection", Toast.LENGTH_SHORT).show();
            return;
        }

        UsbInterface bestInterface = null;
        UsbEndpoint bestEndpoint = null;

        for (int i = 0; i < device.getInterfaceCount(); i++) {
            UsbInterface intf = device.getInterface(i);
            for (int j = 0; j < intf.getEndpointCount(); j++) {
                UsbEndpoint ep = intf.getEndpoint(j);
                Log.d("USB_DEBUG", "Interface " + i + ", Endpoint " + j + ": Type=" + ep.getType() + ", Dir=" + ep.getDirection());
                if (ep.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK &&
                        ep.getDirection() == UsbConstants.USB_DIR_OUT) {
                    bestInterface = intf;
                    bestEndpoint = ep;
                    break;
                }
            }
            if (bestInterface != null && bestEndpoint != null) break;
        }

        if (bestInterface == null || bestEndpoint == null) {
            Toast.makeText(this, "❌ No BULK OUT endpoint found", Toast.LENGTH_SHORT).show();
            return;
        }

        usbInterface = bestInterface;
        usbEndpoint = bestEndpoint;

        if (!usbConnection.claimInterface(usbInterface, true)) {
            Toast.makeText(this, "❌ Failed to claim USB interface", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // ✅ Pass all arguments properly here
            byte[] receiptData = generateFullReceiptBytes(
                    printData.companyName, printData.address, printData.phone,
                    printData.cashier, printData.restroType, printData.gstNo,
                    printData.orderNo, printData.billNo, printData.tokenNo,
                    printData.date, printData.grandTotal, printData.roundedAmt, printData.rupeeInWords, printData.itemsToPrint, printData.header,
                    printData.footer, printData.headerSecond, printData.footerSecond
            );

            Thread.sleep(200);
            int result = usbConnection.bulkTransfer(usbEndpoint, receiptData, receiptData.length, 5000);

            if (result > 0) {
                Toast.makeText(this, "✅ USB receipt printed", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "❌ Print failed (bulkTransfer = " + result + ")", Toast.LENGTH_SHORT).show();
            }

        } catch (IOException | InterruptedException e) {
            Toast.makeText(this, "USB printing error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    // ✅ Data holder for all 13 arguments
    private static class UsbPrintData {
        String companyName, address, phone, cashier, restroType, gstNo, orderNo, billNo, tokenNo, date, rupeeInWords, header, footer, headerSecond, footerSecond;
        double grandTotal, roundedAmt;
        Map<Integer, String[]> itemsToPrint; // ✅ ADD THIS

        UsbPrintData(String companyName, String address, String phone, String cashier,
                     String restroType, String gstNo, String orderNo, String billNo,
                     String tokenNo, String date, double grandTotal, double roundedAmt,
                     String rupeeInWords, Map<Integer, String[]> itemsToPrint, String header, String footer, String headerSecond, String footerSecond) {   // ✅ PARAM ADD

            this.companyName = companyName;
            this.address = address;
            this.phone = phone;
            this.cashier = cashier;
            this.restroType = restroType;
            this.gstNo = gstNo;
            this.orderNo = orderNo;
            this.billNo = billNo;
            this.tokenNo = tokenNo;
            this.date = date;
            this.grandTotal = grandTotal;
            this.roundedAmt = roundedAmt;
            this.rupeeInWords = rupeeInWords;
            this.itemsToPrint = itemsToPrint;   // ✅ STORE IT
            this.header = header;   // ✅ STORE IT
            this.footer = footer;   // ✅ STORE IT
            this.headerSecond = headerSecond;   // ✅ STORE IT
            this.footerSecond = footerSecond;   // ✅ STORE IT
        }
    }


    private byte[] generateFullReceiptBytes(
            String companyName, String address, String phone, String cashier, String restroType,
            String gstNo, String orderNo, String billNo, String tokenNo, String date, double grandTotal,
            double roundedAmt, String rupeeInWords, Map<Integer, String[]> itemsToPrint, String header, String footer, String headerSecond, String footerSecond
    ) throws IOException {

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        final int CHARS_PER_LINE = 48;
        final String DIVIDER = "------------------------------------------------\n";

        // ✅ LOGO PRINT
        if (isCheckBoxLogoPrint) {
            Bitmap logoBitmap = getCompanyLogoBitmap();
            if (logoBitmap != null && !logoBitmap.isRecycled()) {
                Bitmap centeredLogo = getCenteredLogoBitmap(logoBitmap, 576);
                byte[] logoBytes = printBitmap(centeredLogo);
                buffer.write(new byte[]{0x1B, 0x61, 0x01}); // center align
                buffer.write(logoBytes);
                buffer.write("\n".getBytes());
                buffer.write(new byte[]{0x1B, 0x61, 0x00}); // left align
            }
        }

        // ✅ HEADER (CENTERED)
        buffer.write(new byte[]{0x1B, 0x21, 0x10}); // double height+width
        buffer.write(new byte[]{0x1B, 0x45, 0x01}); // bold
        buffer.write((centerText(companyName, CHARS_PER_LINE) + "\n").getBytes());
        buffer.write(new byte[]{0x1B, 0x21, 0x00});
        buffer.write(new byte[]{0x1B, 0x45, 0x00});
        printWrappedCenteredText(address, CHARS_PER_LINE, buffer);

//        buffer.write((centerText(header, CHARS_PER_LINE) + "\n").getBytes());

        // ⭐ SAFE HEADER PRINT
        if (header != null && !header.trim().isEmpty()) {
            buffer.write((centerText(header.trim(), CHARS_PER_LINE) + "\n").getBytes());
        }

        // ⭐ SAFE HEADER PRINT
        if (headerSecond != null && !headerSecond.trim().isEmpty()) {
            buffer.write((centerText(headerSecond.trim(), CHARS_PER_LINE) + "\n").getBytes());
        }

//        if(isGSTChecked){
//            buffer.write((centerKeyValue("GSTIN", gstNo, CHARS_PER_LINE) + "\n").getBytes());
//        }
//
//        // ✅ ORDER DETAILS (CENTERED)
//        if(isOrderChecked){
//            buffer.write((centerKeyValue("Order No", orderNo, CHARS_PER_LINE) + "\n").getBytes());
//        }
//
//        buffer.write((centerKeyValue("Bill No", billNo, CHARS_PER_LINE) + "\n").getBytes());
//
//        if(isToeknChecked){
//            buffer.write((centerKeyValue("Token No", tokenNo, CHARS_PER_LINE) + "\n").getBytes());
//        }
//
//        buffer.write((centerKeyValue("Date", date, CHARS_PER_LINE) + "\n").getBytes());

        if (isMobileNoChecked) {
            buffer.write(("          Mobile    : " + phone + CHARS_PER_LINE + "\n").getBytes());
        }

        if (isGSTChecked)
            buffer.write(("          GSTIN     : " + gstNo + CHARS_PER_LINE + "\n").getBytes());

        if (isOrderChecked)
            buffer.write(("          Order No  : " + orderNo + CHARS_PER_LINE + "\n").getBytes());

        buffer.write(("          Bill No   : " + billNo + CHARS_PER_LINE + "\n").getBytes());

        if (isToeknChecked)
            buffer.write(("          Token No  : " + tokenNo + CHARS_PER_LINE + "\n").getBytes());

        buffer.write(("          Date      : " + date + CHARS_PER_LINE + "\n").getBytes());

        buffer.write(DIVIDER.getBytes());
        buffer.write((centerText(restroType, CHARS_PER_LINE) + "\n").getBytes());
        buffer.write(DIVIDER.getBytes());

        // ✅ TABLE HEADER
        buffer.write("Description         Qty/Kg      Rate      Amount\n".getBytes());
        buffer.write(DIVIDER.getBytes());

        // ✅ MOST IMPORTANT FIX — Convert cartAdapterTab list → selectedProducts
//        if (cartAdapterTab != null) {
//            selectedProducts = new HashMap<>();
//            for (Map.Entry<Integer, String[]> entry : cartAdapterTab.getSelectedProductsList()) {
//                selectedProducts.put(entry.getKey(), entry.getValue());
//            }
//        }

        // ✅ PRODUCT LISTING (USB SAFE PRINT)
        double total = 0;

        Map<Integer, String[]> productMap = new LinkedHashMap<>(itemsToPrint);
        for (Map.Entry<Integer, String[]> entry : productMap.entrySet()) {


            String[] item = entry.getValue();

            String name = item[0];                // Product Name
            double qty = Double.parseDouble(item[2]); // Quantity
            double rate = Double.parseDouble(item[3]); // Rate
            double amount = qty * rate;
            total += amount;

            // ✅ Product Name Wrap (More than 20 chars)
            while (name.length() > 20) {
                buffer.write((name.substring(0, 20) + "\n").getBytes());
                name = name.substring(20);
            }

            // ✅ Print Single Line Entry
            String line = String.format("%-20s %6s %7.2f %9.2f\n",
                    name,
                    (qty == (int) qty ? String.format("%d", (int) qty) : String.format("%.2f", qty)),
                    rate,
                    amount
            );

            buffer.write(line.getBytes()); // ✅ IMPORTANT: Add to buffer (not outputStream)
        }


        // ----------- ITEM LIST SAFE PRINT (Handles int/float qty) /-----------
//        double total = 0;
//        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
//
//            String[] p = entry.getValue();
//            String name = p[0];
//            double qty = parseDoubleSafe(p[2]);
//            double rate = parseDoubleSafe(p[3]);
//            double amt = qty * rate;
//            total += amt;
//
//            buffer.write(String.format("%-20s %6.2f %7.2f %9.2f\n",
//                    name.length()>20 ? name.substring(0,20) : name,
//                    qty, rate, amt).getBytes());
//        }


        // ✅ TOTALS (CENTERED)
        buffer.write(DIVIDER.getBytes());
        buffer.write((String.format("%-18s: %12.2f\n", "Total", total)).getBytes());

        buffer.write(DIVIDER.getBytes());
        buffer.write(new byte[]{0x1B, 0x45, 0x01});
        buffer.write((String.format("%-18s: %12.2f\n", "Rounded Amount", roundedAmt)).getBytes());
        buffer.write(new byte[]{0x1B, 0x45, 0x00});
        buffer.write(DIVIDER.getBytes());

        // ✅ FOOTER (CENTERED)
        buffer.write((centerText("Cashier : " + cashier, CHARS_PER_LINE) + "\n").getBytes());
        buffer.write((centerText(rupeeInWords, CHARS_PER_LINE) + "\n").getBytes());
        buffer.write(DIVIDER.getBytes());
        buffer.write((centerText("Price Inclusive of All Taxes", CHARS_PER_LINE) + "\n").getBytes());
        buffer.write(DIVIDER.getBytes());
        buffer.write((centerText("THANKS FOR VISITING", CHARS_PER_LINE) + "\n").getBytes());
        buffer.write((centerText("HAVE A NICE DAY", CHARS_PER_LINE) + "\n").getBytes());
        buffer.write(DIVIDER.getBytes());
        buffer.write((centerText("Powered By COPIOUS INFOTECH", CHARS_PER_LINE) + "\n").getBytes());


//        buffer.write(DIVIDER.getBytes());
//        buffer.write((centerText(footer, CHARS_PER_LINE) + "\n").getBytes());

        // ⭐ SAFE FOOTER PRINT
        if (footer != null && !footer.trim().isEmpty()) {
            buffer.write(DIVIDER.getBytes());
            buffer.write((centerText(footer.trim(), CHARS_PER_LINE) + "\n").getBytes());
        }

        // ⭐ SAFE FOOTER PRINT
        if (footerSecond != null && !footerSecond.trim().isEmpty()) {
            buffer.write(DIVIDER.getBytes());
            buffer.write((centerText(footerSecond.trim(), CHARS_PER_LINE) + "\n").getBytes());
        }

        buffer.write("\n".getBytes());

        buffer.write(new byte[]{0x1D, 0x56, 0x41, 0x10}); // CUT

        return buffer.toByteArray();
    }


    private String centerKeyValue(String label, String value, int width) {
        String line = String.format("%-12s : %s", label, value);
        return centerText(line, width);
    }


    private double parseDoubleSafe(String value) {
        try {
            value = value.replace("₹", "").trim(); // in case currency symbol ho
            return Double.parseDouble(value);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    private Bitmap getCompanyLogoBitmap() {
        if (companyLogoBitmap == null) {
            loadCompanyLogo();
        }
        return companyLogoBitmap;
    }


    private void loadCompanyLogo() {
        SharedPreferences prefs = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        String logoBase64 = prefs.getString(KEY_COMPANY_LOGO, null);

        if (logoBase64 != null) {
            try {
                byte[] decodedBytes = Base64.decode(logoBase64, Base64.DEFAULT);
                companyLogoBitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                Log.d("LOGO_LOAD", "✅ Company logo loaded successfully");
            } catch (Exception e) {
                companyLogoBitmap = null;
                Log.e("LOGO_LOAD", "❌ Failed to decode logo: " + e.getMessage());
            }
        } else {
            Log.w("LOGO_LOAD", "⚠️ No company logo found in preferences");
            companyLogoBitmap = null;
        }
    }


    private Bitmap getCenteredLogoBitmap(Bitmap original, int paperWidthPx) {
        // Step 1: Set logo width based on printer size
        int targetWidth;
        if (paperWidthPx <= 384) { // 2-inch printer
            targetWidth = 180;
        } else { // 3-inch or wider printer
            targetWidth = 240;
        }

        // Step 2: Maintain aspect ratio
        float aspectRatio = (float) original.getHeight() / original.getWidth();
        int targetHeight = (int) (targetWidth * aspectRatio);

        // Step 3: Resize logo
        Bitmap resizedLogo = Bitmap.createScaledBitmap(original, targetWidth, targetHeight, true);

        // Step 4: Create canvas
        Bitmap output = Bitmap.createBitmap(paperWidthPx, targetHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        canvas.drawColor(Color.WHITE); // white background

        // Step 5: Calculate left position
        int left;
        if (paperWidthPx > 384) {
            // 3-inch: slight left shift (no change)
            left = ((paperWidthPx - targetWidth) / 2) - 35;
            if (left < 0) left = 0;
        } else {
            // 2-inch: center - 100px left shiftf
            left = ((paperWidthPx - targetWidth) / 2) - 100;
            if (left < 0) left = 0; // prevent overflow
        }

        // Step 6: Draw bitmap
        canvas.drawBitmap(resizedLogo, left, 0, null);

        return output;
    }

    private String wrapText(String text, int lineWidth) {
        StringBuilder wrappedText = new StringBuilder();
        int index = 0;

        while (index < text.length()) {
            int end = Math.min(index + lineWidth, text.length());
            wrappedText.append(text, index, end).append("\n");
            index = end;
        }

        return wrappedText.toString();
    }


    private String formatCenterLine(String label, String value, int totalWidth) {
        // Fixed column for colon position (e.g., after 18 chars)
        int colonPos = 18;

        String formatted = String.format("%-" + colonPos + "s: %s", label, value);

        return centerText(formatted, totalWidth);
    }


    private Bitmap generateQRCodeBitmap(String data) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    data,
                    BarcodeFormat.QR_CODE,
                    200, // size for printing
                    200,
                    null
            );

            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            return bitmap;
        } catch (WriterException e) {
            e.printStackTrace();
            Log.e("QR_GENERATION", "Failed to generate QR code: " + e.getMessage());
            return null;
        }
    }

    private String generateQRData(
            String restroNameP,
            String billNoP,
            String orderNoP,
            String dateP,
            String totalAmtP,
            String paymentModeP,
            String cashierNameP,
            Map<Integer, String[]> itemsToPrint
    ) {

        StringBuilder qrData = new StringBuilder();

        qrData.append("BILL DETAILS\n");
        qrData.append("Restaurant: ").append(restroNameP).append("\n");
        qrData.append("Bill No: ").append(billNoP).append("\n");
        qrData.append("Order No: ").append(orderNoP).append("\n");
        qrData.append("Date: ").append(dateP).append("\n");
        qrData.append("Total Amount: ").append(totalAmtP).append("\n");
        qrData.append("Payment Mode: ").append(paymentModeP).append("\n");
        qrData.append("Cashier: ").append(cashierNameP).append("\n");

        qrData.append("\nITEMS:\n");

        for (Map.Entry<Integer, String[]> entry : itemsToPrint.entrySet()) {

            String[] productData = entry.getValue();
            String name = productData[0];
            double qty = Double.parseDouble(productData[2]);
            double rate = Double.parseDouble(productData[3]);
            double amount = qty * rate;

            qrData.append(String.format("%s x%.2f = %.2f\n",
                    name.length() > 15 ? name.substring(0, 15) : name,
                    qty,
                    amount
            ));
        }

        qrData.append("\nThank You!");
        return qrData.toString();
    }


    private Bitmap getCenteredQrBitmap(Bitmap qr) {
        int paperWidth = 384;     // 2-inch printer pixel width
        int qrWidth = qr.getWidth();
        int height = qr.getHeight();

        Bitmap newBitmap = Bitmap.createBitmap(paperWidth, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(newBitmap);

        int left = (paperWidth - qrWidth) / 2; // exact center shift

        canvas.drawColor(Color.WHITE);
        canvas.drawBitmap(qr, left, 0, null);

        return newBitmap;
    }

    private void clearCart() {
        if (selectedProducts != null) selectedProducts.clear();
        if (selectedProductIds != null) selectedProductIds.clear();
        if (selectedProductList != null) selectedProductList.clear();

        if (grandTotalTextView != null) {
            grandTotalTextView.setText("₹0.00");
        }

        // 🧹 Reset payment type also
        selectedPaymentType = "Cash"; // or "Cash" if you want default

        // 🧠 Also reset UI colors
        if (cash != null && upi != null && card != null) {
            cash.setTextColor(Color.WHITE);
            upi.setTextColor(Color.BLACK);
            card.setTextColor(Color.BLACK);
        }

        updateCartSummary();
        Log.d("TABLE_FLOW", "Cart cleared successfully.");
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onResume() {
        super.onResume();

        // ----------------- ProductPrefs se data check -----------------
        SharedPreferences prefs = getSharedPreferences("ProductPrefs", MODE_PRIVATE);
        String productIdStr = prefs.getString("id", "N/A");
        String productName = prefs.getString("name", "No Name");
        float productPrice = prefs.getFloat("price", 0f);

        Log.d("SelectedProduct", "ID: " + productIdStr + " | Name: " + productName + " | Price: ₹" + productPrice);

        if (!productIdStr.equals("N/A")) {
            try {
                int productId = Integer.parseInt(productIdStr);

                // ✅ Call the same method used by click
                updateSelectedProducts(productId, productName, productPrice);

                // ✅ Clear the preferences so it doesn't add again on next resume
                SharedPreferences.Editor editor = prefs.edit();
                editor.clear();
                editor.apply();

                Log.d("SelectedProduct", "✅ Added to cart from SharedPreferences");
            } catch (NumberFormatException e) {
                Log.e("SelectedProduct", "Invalid Product ID in SharedPreferences");
            }
        }

        // ----------------- CLEAR_CART check -----------------
        Intent intent = getIntent();
        if (intent != null && intent.getBooleanExtra("CLEAR_CART", false)) {
            if (selectedProducts != null) selectedProducts.clear();
            if (selectedProductIds != null) selectedProductIds.clear();
            if (selectedProductList != null) selectedProductList.clear();
            selectedItemCount = 0;
            totalAmount = 0.0;

            if (cartAdapterTab != null) cartAdapterTab.notifyDataSetChanged();
            updateTotalUI();

            Log.d("CLEAR_CART", "✅ Cart cleared via intent from ReciptActivity");

            // Extra debug logs
            if (isLargeScreen) {
                Log.d("RV_DEBUG", "fetchCategories() triggered after CLEAR_CART for Large Screen");
            } else {
                Log.d("RV_DEBUG", "fetchCategories() triggered after CLEAR_CART for Small Screen");
            }

            // ✅ FIX: Reset the flag so it doesn’t trigger again
            intent.removeExtra("CLEAR_CART");
        }

        bindPrinterService();
        SharedPreferences prefs12 = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        mac1 = prefs12.getString("selected_printer_mac", null);
        // attemptBluetoothConnection(mac1);
    }

    @Override
    protected void onPause() {
        super.onPause();

        unbindPrinterService();

    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private BluetoothSocket createBluetoothSocket(BluetoothDevice device) {
        try {
            return device.createRfcommSocketToServiceRecord(SPP_UUID);
        } catch (Exception ignore) {
        }

        try {
            return (BluetoothSocket) device.getClass()
                    .getMethod("createRfcommSocket", int.class)
                    .invoke(device, 1);   // ⭐ channel 1 (stable)
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void addToTableMethods() {
        SharedPreferences pref = getSharedPreferences("TableSelection", MODE_PRIVATE);
        boolean isFromNewTable = pref.getBoolean("FROM_NEW_TABLE", false);
        boolean isFromAddItemsNewTable = pref.getBoolean("FROM_ADD_ITEMS_NEW_TABLE", false);

        Log.d("TABLE_FLOW_CHECK",
                "FROM_NEW_TABLE=" + isFromNewTable +
                        ", FROM_ADD_ITEMS_NEW_TABLE=" + isFromAddItemsNewTable +
                        ", selectedTableId=" + selectedTableId +
                        ", selectedTableName=" + selectedTableName);

        // ⭐ API CALL for table booking
        if (!selectedTableId.isEmpty()) {
            assignTableToServer(tableID, String.valueOf(totalAmount1));
        }

        Toast.makeText(this, "Table booked successfully!", Toast.LENGTH_SHORT).show();

        // 🔥 RESET FLAGS IMMEDIATELY
        pref.edit()
                .putBoolean("FROM_NEW_TABLE", false)
                .putBoolean("FROM_ADD_ITEMS_NEW_TABLE", false)
                .apply();

        // ✅ SAVE TABLE INFO WITH NEW ORDER NO
        saveSelectedTableInfo();
    }

    private void assignTableToServer(String tableId, String roundedAmt) {

        Log.d("ASSIGN_TABLE_DEBUG", "Sending Request:");
        Log.d("ASSIGN_TABLE_DEBUG", "tableId = " + tableId);
        Log.d("ASSIGN_TABLE_DEBUG", "roundedAmt = " + roundedAmt);

        SharedPreferences pref = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String token = pref.getString(KEY_USER_TOKEN_NO, "");
        int outletUserId = pref.getInt(KEY_USER_ID, -1);

        Log.d("ASSIGN_TABLE_DEBUG", "token=" + token);
        Log.d("ASSIGN_TABLE_DEBUG", "outletId=" + outletUserId);

        String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        Log.d("ASSIGN_TABLE_DEBUG", "currentTime=" + currentTime);

        ApiInterface api = RetrofitClient.getApiService();

        Call<AssignTableResponse> call = api.assignTableData(
                "Bearer " + token,
                tableId,
                "ongoing",
                null,
                String.valueOf(outletUserId),
                currentTime,
                null,
                "0",
                roundedAmt,
                null,
                null
        );

        call.enqueue(new Callback<AssignTableResponse>() {
            @Override
            public void onResponse(Call<AssignTableResponse> call, Response<AssignTableResponse> response) {
                if (response.isSuccessful()) {
                    Log.d("ASSIGN_TABLE_SUCCESS", new Gson().toJson(response.body()));
                    sharedPreManager.setBoolean("tableBooking", false);
                } else {
                    try {
                        Log.e("ASSIGN_TABLE_FAIL", response.errorBody().string());
                    } catch (Exception e) {
                        Log.e("ASSIGN_TABLE_FAIL", "ErrorBody read fail");
                    }
                }
            }

            @Override
            public void onFailure(Call<AssignTableResponse> call, Throwable t) {
                Log.e("ASSIGN_TABLE_ERROR", t.getMessage());
            }
        });
    }

    private void saveSelectedTableInfo() {
        SharedPreferences prefs = getSharedPreferences("TableSelection", MODE_PRIVATE);
        // String tableId = prefs.getString("SELECTED_TABLE_ID", "");
        String tableName = prefs.getString("SELECTED_TABLE_NAME", "");

        if (tableID != "") {
            SharedPreferences.Editor editor = prefs.edit();

            editor.putBoolean("TABLE_SELECTED_" + tableID, true);
            editor.putString("SELECTED_TABLE_ID", tableID);
            editor.putString("SELECTED_TABLE_NAME", tableName);
            editor.putString("TABLE_NAME_" + tableID, tableName);

            editor.putString("ORDER_NO_" + tableID, "");
            editor.putString("ROUNDED_AMT_" + tableID, "");

            long startTimeMillis = System.currentTimeMillis();
            editor.putLong("TABLE_START_TIME_" + tableID, startTimeMillis);

            // ✅ Save all selected products for this table
            for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
                int productId = entry.getKey();
                String[] productData = entry.getValue();
                String productName = productData[0];
                String totalPrice = productData[1]; // total price
                String qty = productData[2];

                double rate = 0.0;
                try {
                    double tPrice = Double.parseDouble(totalPrice);
                    double q = Double.parseDouble(qty);
                    if (q != 0) rate = tPrice / q;
                } catch (Exception e) {
                    rate = 0.0;
                }

                // unique key per table
                String baseKey = "TABLE_" + tableID + "_PRODUCT_" + productId;

                editor.putString(baseKey + "_NAME", productName);
                editor.putString(baseKey + "_PRICE", totalPrice); // total price
                editor.putString(baseKey + "_QTY", qty);
                editor.putString(baseKey + "_RATE", String.valueOf(rate)); // ✅ rate/unit save

                Log.d("TABLE_SELECTION_RECIPT",
                        "✅ Product saved for Table " + tableID +
                                ": ID=" + productId +
                                ", Name=" + productName +
                                ", Price=" + totalPrice +
                                ", Qty=" + qty +
                                ", Rate=" + rate);
            }

            editor.apply();
            Log.d("TABLE_SELECTION_RECIPT",
                    "Selected Table saved: ID=" + tableID +
                            ", Name=" + tableName +
                            ", OrderNo=" + "" +
                            ", RoundedAmt=" + "roundedAmt" +
                            ", StartTime=" + startTimeMillis);
        } else {
            Log.d("TABLE_SELECTION_RECIPT", "No selected table found to save.");
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void connectSelectedPrinter(String macAddress) {

        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter == null) {
            Toast.makeText(this, "Bluetooth not supported", Toast.LENGTH_SHORT).show();
            return;
        }

        BluetoothDevice device = null;
        for (BluetoothDevice d : adapter.getBondedDevices()) {
            if (d.getAddress().equals(macAddress)) {
                device = d;
                break;
            }
        }

        if (device == null) {
            Toast.makeText(this, "Selected printer not paired", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            BluetoothSocket socket =
                    device.createRfcommSocketToServiceRecord(SPP_UUID);

            socket.connect();

            // ⭐ STORE IN PrinterManager
            // PrinterManager.getInstance().setSocket(socket);

            Log.d("PRINTER", "Connected to " + device.getName());

            Toast.makeText(this,
                    "Connected to " + device.getName(),
                    Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printer connection failed", Toast.LENGTH_SHORT).show();
        }
    }
}
