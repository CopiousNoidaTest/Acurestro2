package com.acural.acurestro.UI;


import static com.acural.acurestro.printerUtils.ESCUtil.printBitmap;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ComponentCaller;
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
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adapter.KOT_Adapter;
import com.acural.acurestro.adapter.RecentOrdersAdapter;
import com.acural.acurestro.adapter.ReciptAdapter;
import com.acural.acurestro.adminModel.CustomerSync;
import com.acural.acurestro.adminModel.OrderDetailSync;
import com.acural.acurestro.adminModel.OrderItemSync;
import com.acural.acurestro.adminUI.OrderRequest;
import com.acural.acurestro.model.AssignTableResponse;
import com.acural.acurestro.model.CategoriesResponse;
import com.acural.acurestro.model.CompleteTableResponse;
import com.acural.acurestro.model.HeaderFooterResponse;
import com.acural.acurestro.model.History;
import com.acural.acurestro.model.Order;
import com.acural.acurestro.model.Pending;
import com.acural.acurestro.model.ProductResponse;
import com.acural.acurestro.model.StockOutProduct;
import com.acural.acurestro.model.StockOutRequest;
import com.acural.acurestro.model.StockOutResponse;
import com.acural.acurestro.model.SubCategoriesResponse;
import com.acural.acurestro.printerCon.PrinterManager;
import com.acural.acurestro.printerUtils.BluetoothUtil;
import com.acural.acurestro.printerUtils.SunmiPrintHelper;
import com.acural.acurestro.utils.DatabaseHelper;
import com.acural.acurestro.utils.SessionManager;
import com.acural.acurestro.utils.SharedPreManager;
import com.acural.acurestro.utils.TableCartManager;
import com.bumptech.glide.Glide;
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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
//  Manish git test for
//fix
public class ReciptActivity extends AppCompatActivity {

    ReciptAdapter reciptAdapter;
    private boolean isFromTablePrint = false;
    TextView mobileNo, totalAmt, paymentWay, cashierName, totalAmtIncludeGST, roundedAmt, givenAmt, rupeesWord, header, footer, headerLine, footerLine,
            addSecond, addThird;
    LinearLayout scanQR, gstIN, orderNoC, BillNoC, TokenNoC, mobileNoo, settlement, footerHidden, footerHidderSecond;
    TextView tvOrderNo, tvBillNo, tvTokenNo, tvDate, baseAmt, cgst, sgst;
    TextView restroAd, restroPhoneNo, restroName, restroYpe, gstNo;

    // Add these fields to ReciptActivity class
    private static final String KEY_USER_TOKEN_NO = "USER_TOKEN_ID";
    public static TextView billNoKot, dateKot, attendantKot, resroCom;
    private static final String KEY_USER_OUTLET_ADDRESS_SECOND = "KEY_USER_OUTLET_ADDRESS_SECOND";
    private static final String KEY_USER_OUTLET_ADDRESS_THIRD = "KEY_USER_OUTLET_ADDRESS_THIRD";
    public static RecyclerView kitchenItem;
    public static List<String[]> selectedItems = new ArrayList<>();
    public static KOT_Adapter kotAdapter;
    FrameLayout checkFL;
    View printView;
    public static Bitmap qrBitmap;
    public ImageView qrCode, companyLogo;
    public static RecyclerView recitItem;
    public static EditText name;
    //step 5
    private SunmiPrintHelper sunmiPrintHelper;
    private SunmiPrintHelper sunmiPrinterService;
    private BluetoothUtil bluetoothUtil;
    Map<Integer, String[]> selectedProducts;
    private Map<Integer, String> categoryMap = new HashMap<>();
    private List<CategoriesResponse.Datum> allCategories = new ArrayList<>();
    private List<SubCategoriesResponse.Datum> allSubcategories = new ArrayList<>();
    private List<ProductResponse.Datum> allProductsList = new ArrayList<>();
    private Map<Integer, Integer> productIdToCategoryId = new HashMap<>();
    Button print, later;
    String totalPrice = "0";
    DatabaseHelper databaseHelper;
    private BluetoothDevice innerPrinterDevice;
    private final DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_ADDRESS = "userAddress";
    private static final String KEY_USER_OUTLET_ADDRESS = "USER_OUTLET_address";
    private static final String KEY_USER_PHONE_NO = "userPhoneNo";
    private static final String KEY_COMPANY_NAME = "companyName";
    private static final String KEY_OUTLET_ID = "outlet_id";
    private static final String KEY_PARENT_ID = "parentId";
    private static final String KEY_OUTLET_STATE = "KEY_OUTLET_STATE";
    private static final String KEY_OUTLET_CITY = "KEY_OUTLET_CITY";
    private static final String KEY_USER_STATE = "USER_STATE";
    private static final String KEY_USER_ID = "USER_ID";
    private static final String KEY_USER_CITY = "USER_CITY";
    private static final String PREF_NAME = "TicketPrefs";
    private static final String KEY_LAST_SERIAL = "LAST_SERIAL";
    private static final String KEY_LAST_DATE = "LAST_DATE";

    //PendingOrderAdapter adapter;
    private boolean isLargeScreen = false;

    private boolean isBluetoothConnected = false;
    private static final int REQUEST_ENABLE_BT = 1;
    private static final int REQUEST_BLUETOOTH_CONNECT_PERMISSION = 2;
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothDevice printerDevice;
    private BluetoothSocket bluetoothSocket;
    private OutputStream outputStream;
    private boolean isPrinterConnected = false;
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private boolean isQRChecked = false;
    private boolean isGSTChecked = false;
    private boolean isOrderChecked = false;
    private boolean isToeknChecked = false;
    private boolean isMobileNoChecked = false;
    private boolean isIncludingGSTChecked = false;
    private boolean isSettlementChecked = false;
    private boolean isCheckBoxKotPrint = false;
    private boolean isCheckItsKot = false;
    boolean isCheckBoxKot = false;
    private boolean isCheckBoxLogoPrint = false;
    private static final String TEMP_PREFS = "TempOrderPrefs";
    private static final String KEY_TEMP_CODE = "TEMP_ORDER_CODE";
    private static final String KEY_TEMP_USED = "TEMP_ORDER_USED";
    private static final String KEY_RESTROTYPE = "restroTYPE";
    private static final String KEY_USER_GST_TYPE = "USER_GST_TYPE";
    private static final String KEY_USER_GST_RATE = "USER_GST_RATE";
    private static final String KEY_HEADER_TEMPLATE_TEXT = "headerTemplate_text";
    private static final String KEY_FOOTER_TEMPLATE_TEXT = "footerTemplate_text";
    private static final String KEY_GST_NO = "gstNo";
    private static final String KEY_COMPANY_LOGO = "companyLogo";
    private static final String ACTION_USB_PERMISSION = "com.acural.acurestro.UI.USB_PERMISSION";
    private UsbManager usbManager;
    private UsbDevice usbDevice;
    private UsbEndpoint usbEndpoint;
    private UsbDeviceConnection usbConnection;
    private UsbInterface usbInterface;
    private IPrinterService printerService;
    private static final String KEY_SELECTED_TABLE_ID = "SELECTED_TABLE_ID";
    private static final String KEY_SELECTED_TABLE_NAME = "SELECTED_TABLE_NAME";
    private String selectedTableId = "";
    private String selectedTableName = "";
    String status, orId;
    String orderNo = "",billNo = "",tokenNo = "",date = "", qrData = "";
    List<History> savedHistoryList;
    String cashier;
    String userId;
    String parentId;
    private String finalOrderId;
    private boolean pendingHistoryStatus;
  //  private String pendingStatus;
    String printerType;
    String selectedSize;
    int tableId;
    String outletId;
    TableCartManager tableCartManager;
    private SharedPreManager sharedPer;

    private Map<Integer, Map<Integer, String[]>> tableProductMap = new HashMap<>();
    Set<Integer> selectedProductIds = new HashSet<>();
    // raw data store (tableId → productId → data[])
    Map<Integer, String[]> selectedProductMap = new HashMap<>();
    private List<String[]> selectedProductList = new ArrayList<>();

    private boolean tableStatus;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;
        double screenSizeInches = Math.sqrt(widthInches * widthInches + heightInches * heightInches);
        savedHistoryList = fetchHistoryList(this);
        Log.e("FETCHED_LIST", "Size = " + savedHistoryList.size());

        if (screenSizeInches >= 8.0) {
            isLargeScreen = true;
            setContentView(R.layout.large_recipt);
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_recipt);
        }
        FrameLayout mainContent1 = findViewById(R.id.main);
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

        sharedPer = new SharedPreManager(this);
        databaseHelper = new DatabaseHelper(this);
        pendingHistoryStatus = getIntent().getBooleanExtra("pendingHistoryStatus", false);
        finalOrderId = getIntent().getStringExtra("finalOrderId");
        status = getIntent().getStringExtra("pending");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.BLUETOOTH_CONNECT},
                        1001); // any request code

                return; // wait for user to grant permission
            }
        }
        tableStatus = getIntent().getBooleanExtra("tableStatus", false);
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        tableCartManager = new TableCartManager(this);
        attemptBluetoothConnection();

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
                SharedPreferences prefs = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("paired_printers", printerList.toString());
                editor.apply();

            } else {
                Log.d("PrinterInfo", "No paired devices found.");
            }
        } else {
            Log.d("PrinterInfo", "Bluetooth is disabled or not available.");
        }

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();

        for (UsbDevice device : deviceList.values()) {
            Log.d("USB_INFO", "Device Name: " + device.getDeviceName());
            Log.d("USB_INFO", "Vendor ID: " + device.getVendorId());
            Log.d("USB_INFO", "Product ID: " + device.getProductId());
        }


        // ✅ Declare and assign intent before using
        Intent intent = getIntent();

        boolean fromAddItemsFlow =
                intent.getBooleanExtra("FROM_ADD_ITEMS", false) ||
                        intent.getBooleanExtra("FROM_ADD_ITEMS_NEW_TABLE", false);

        String oldOrderNoPassed = intent.getStringExtra("OLD_ORDER_NO");



        qrCode= findViewById(R.id.imgQR);
        restroAd= findViewById(R.id.tvRestroAd);
        recitItem = findViewById(R.id.rvRecitItem);
        totalAmt = findViewById(R.id.tvTotalRecipt);
        paymentWay = findViewById(R.id.tvPaymentWay);
        print = findViewById(R.id.btnPrint);
        later = findViewById(R.id.btnLater);
        mobileNo = findViewById(R.id.tvMobileNo);
        totalAmtIncludeGST = findViewById(R.id.tvAmtIncludeGst);
        roundedAmt = findViewById(R.id.tvRoundedAmt);
        cashierName = findViewById(R.id.tvCashierName);
        givenAmt = findViewById(R.id.tvGivenTotalPayment);
        rupeesWord = findViewById(R.id.tvRupeesWord);
        printView= findViewById(R.id.activity_recipt);
        scanQR= findViewById(R.id.tvScanQR);
        restroPhoneNo= findViewById(R.id.tvRestroPhoneNo);
        gstIN= findViewById(R.id.llGSTIN);
        orderNoC= findViewById(R.id.llOrdeNo);
        TokenNoC= findViewById(R.id.llTokenNo);
        mobileNoo= findViewById(R.id.llMobile);
        restroName= findViewById(R.id.tvRestroCompany);
        restroYpe= findViewById(R.id.tvRestroType);
        settlement= findViewById(R.id.llSettlement);
        gstNo= findViewById(R.id.tvRestroGST);
        checkFL= findViewById(R.id.flKOT);
        companyLogo= findViewById(R.id.imgCompanyLogo);
        headerLine= findViewById(R.id.tvRestroHeaderTwo);
        footerLine= findViewById(R.id.tvFooterTwo);
        footerHidderSecond= findViewById(R.id.llFooterTwo);
        addSecond= findViewById(R.id.tvRestroAdSecond);
        addThird= findViewById(R.id.tvRestroAdThird);
        // Add this in onCreate() after initializing other views
        billNoKot = findViewById(R.id.tvBillNoo);
        dateKot = findViewById(R.id.tvDatee);
        kitchenItem = findViewById(R.id.rvRecitItemKot);
        resroCom = findViewById(R.id.tvRestroCompanyy);

        header= findViewById(R.id.tvRestroHeader);
        footer= findViewById(R.id.tvFooter);
        footerHidden= findViewById(R.id.llFooter);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        attemptBluetoothConnection();
        baseAmt= findViewById(R.id.tvGST);
        cgst= findViewById(R.id.tvCGST);
        sgst= findViewById(R.id.tvSGST);
//        name = findViewById(R.id.etName);

        tvOrderNo = findViewById(R.id.tvOrderNo);
        tvBillNo = findViewById(R.id.tvBillNo);
        tvTokenNo = findViewById(R.id.tvTokenNo);
        tvDate = findViewById(R.id.tvDate);

       // selectedProducts = (HashMap<Integer, String[]>) getIntent().getSerializableExtra("selectedProducts");

        HashMap<Integer, String[]> rawProducts = (HashMap<Integer, String[]>) getIntent().getSerializableExtra("selectedProducts");

//        if (!tableStatus){

        //selectedProducts = sanitizeSelectedProducts(rawProducts);
            reciptAdapter = new ReciptAdapter(selectedProducts);
            recitItem.setLayoutManager(new LinearLayoutManager(this));
            recitItem.setAdapter(reciptAdapter);
            reciptAdapter.notifyDataSetChanged();

       // }


        ProgressBar progressBar = findViewById(R.id.progressLoader);
        LinearLayout mainContent = findViewById(R.id.mainReciptLayout); // <- View use kar, LinearLayout nahi

        progressBar.setVisibility(View.VISIBLE);
        mainContent.setVisibility(View.GONE);

        SharedPreferences prefTable = getSharedPreferences("TableSelection", MODE_PRIVATE);

        selectedTableId = prefTable.getString("SELECTED_TABLE_ID", "");
        selectedTableName = prefTable.getString("SELECTED_TABLE_NAME", "");

        tableId = getIntent().getIntExtra("SELECTED_TABLE_ID", -1);
        sharedPer.setString("tableIdStore", String.valueOf(tableId));

        Log.d("RECIPT_TABLE_READ", "ID=" + selectedTableId + " NAME=" + selectedTableName);

//        if (!tableStatus){
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                reciptAdapter = new ReciptAdapter(selectedProducts);
                reciptAdapter.notifyDataSetChanged();
                recitItem.setAdapter(reciptAdapter);
                reciptAdapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);
                mainContent.setVisibility(View.VISIBLE);

            }, 400);
     //   }

        // Set click listeners
        tvOrderNo.setOnClickListener(v -> generateAndSetOrderNumbers());
        tvBillNo.setOnClickListener(v -> generateAndSetOrderNumbers());
        tvTokenNo.setOnClickListener(v -> generateAndSetOrderNumbers());


        // Inside setupLargeScreenCart() method:
        SharedPreferences sharedPreferencess = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        isQRChecked = sharedPreferencess.getBoolean("isqrsChecked", false); // ✅ class-level variable set ho gaya
        isIncludingGSTChecked = sharedPreferencess.getBoolean("isIncludingChecked", false); // default false
        isGSTChecked = sharedPreferencess.getBoolean("isGSTChecked", false);
        isOrderChecked = sharedPreferencess.getBoolean("isOrderChecked", false);
        isToeknChecked = sharedPreferencess.getBoolean("isTokenChecked", false);
        isMobileNoChecked = sharedPreferencess.getBoolean("isMobileNoChecked", false);
        isSettlementChecked = sharedPreferencess.getBoolean("isSettlementChecked", false);
        isCheckBoxKotPrint = sharedPreferencess.getBoolean("isCheckBoxKotPrint", false);
        isCheckBoxKot = sharedPreferencess.getBoolean("isCheckBoxKot", false);

        isCheckBoxLogoPrint = sharedPreferencess.getBoolean("isCheckBoxLogoPrint", false);

        if (isCheckBoxLogoPrint) {
            companyLogo.setVisibility(View.VISIBLE);
        } else {
            companyLogo.setVisibility(View.GONE);
        }

        if (isCheckBoxKotPrint || isCheckBoxKot) {
            checkFL.setVisibility(View.VISIBLE);
        } else {
            checkFL.setVisibility(View.GONE);
        }

        if (isSettlementChecked) {
            settlement.setVisibility(View.VISIBLE);
        } else {
            settlement.setVisibility(View.GONE);
        }

        if (isMobileNoChecked) {
            mobileNoo.setVisibility(View.VISIBLE);
        } else {
            mobileNoo.setVisibility(View.GONE);
        }

        if (isQRChecked) {
            qrCode.setVisibility(View.VISIBLE);
        } else {
            qrCode.setVisibility(View.GONE);
        }

        if (scanQR != null) {
            scanQR.setVisibility(isQRChecked ? View.VISIBLE : View.GONE);
        }

        if (isIncludingGSTChecked) {
            totalAmtIncludeGST.setVisibility(View.VISIBLE);
        } else {
            totalAmtIncludeGST.setVisibility(View.GONE);
        }

        if (isGSTChecked) {
            gstIN.setVisibility(View.VISIBLE);
        } else {
            gstIN.setVisibility(View.GONE);
        }

        if (isOrderChecked) {
            orderNoC.setVisibility(View.VISIBLE);
        } else {
            orderNoC.setVisibility(View.GONE);
        }

        if (isToeknChecked) {
            TokenNoC.setVisibility(View.VISIBLE);
        } else {
            TokenNoC.setVisibility(View.GONE);
        }

        databaseHelper = new DatabaseHelper(this);

        // Get KOT data from intent
        if (intent != null && intent.getSerializableExtra("selectedProducts") != null) {
            HashMap<Integer, String[]> map = (HashMap<Integer, String[]>) intent.getSerializableExtra("selectedProducts");
            selectedItems = new ArrayList<>(map.values());
        }

        // Set up KOT RecyclerView
        kitchenItem.setLayoutManager(new LinearLayoutManager(this));
        kotAdapter = new KOT_Adapter(selectedItems);
        kitchenItem.setAdapter(kotAdapter);

        recitItem.setLayoutManager(new LinearLayoutManager(this));
        recitItem.setNestedScrollingEnabled(false);
        recitItem.setHasFixedSize(false); // important if height varies
        recitItem.setAdapter(reciptAdapter);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        cashier = prefs.getString(KEY_USER_NAME, "N/A");
        String address = prefs.getString(KEY_USER_OUTLET_ADDRESS, "N/A");
        String addressSecond = prefs.getString(KEY_USER_OUTLET_ADDRESS_SECOND, "N/A");
        String addressThird = prefs.getString(KEY_USER_OUTLET_ADDRESS_THIRD, "N/A");
        String phone = prefs.getString(KEY_USER_PHONE_NO, "N/A");
        String RESTRONAME = prefs.getString(KEY_COMPANY_NAME, "N/A");
        String restroType = prefs.getString(KEY_RESTROTYPE, "N/A");
        String restroGstNo = prefs.getString(KEY_GST_NO, "N/A");
        String companyLogoRecipt = prefs.getString(KEY_COMPANY_LOGO, "N/A");
        parentId = prefs.getString(KEY_PARENT_ID, "N/A");
        String userCity = prefs.getString(KEY_USER_CITY, "N/A");
        String userState= prefs.getString(KEY_USER_STATE, "N/A");
        String headerLineTwo= prefs.getString(KEY_HEADER_TEMPLATE_TEXT, "N/A");
        String footerLineTwo= prefs.getString(KEY_FOOTER_TEMPLATE_TEXT, "N/A");
        String outlet_city= prefs.getString(KEY_OUTLET_CITY, "N/A");
        String outlet_state= prefs.getString(KEY_OUTLET_STATE, "N/A");

        Log.d("HEADER_FOOTER_API", "State: " + userState + " City: " + userCity);

        cashierName.setText(cashier);
        restroAd.setText(address);
        restroPhoneNo.setText(phone);
        restroName.setText(RESTRONAME);
        restroYpe.setText(restroType);
        gstNo.setText(restroGstNo);
        headerLine.setText(headerLineTwo);
        footerLine.setText(footerLineTwo);
        addSecond.setText(addressSecond);
        addThird.setText(addressThird);
        boolean fromAddItems = getIntent().getBooleanExtra("FROM_ADD_ITEMS", false);

        if (tableStatus){
           // loadCartFromTableItems(Integer.parseInt(String.valueOf(tableId)));
        }else {

        }

        // SECOND ADDRESS HANDLING
        if (addressSecond != null
                && !addressSecond.trim().isEmpty()
                && !addressSecond.equalsIgnoreCase("null")
                && !addressSecond.equalsIgnoreCase("N/A")) {

            addSecond.setVisibility(View.VISIBLE);
            addSecond.setText(addressSecond);

        } else {
            addSecond.setVisibility(View.GONE);
        }

        // THIRD ADDRESS HANDLING
        if (addressThird != null
                && !addressThird.trim().isEmpty()
                && !addressThird.equalsIgnoreCase("null")
                && !addressThird.equalsIgnoreCase("N/A")) {

            addThird.setVisibility(View.VISIBLE);
            addThird.setText(addressThird);

        } else {
            addThird.setVisibility(View.GONE);
        }


        // HEADER HIDE LOGIC
        String headerText = headerLine.getText() != null ? headerLine.getText().toString().trim() : "";
        if (headerText.isEmpty() || headerText.equals("N/A")) {
            headerLine.setVisibility(View.GONE);
        } else {
            headerLine.setVisibility(View.VISIBLE);
        }

        // FOOTER HIDE LOGIC
        String footerText = footerLine.getText() != null ? footerLine.getText().toString().trim() : "";
        if (footerText.isEmpty() || footerText.equals("N/A")) {
            footerLine.setVisibility(View.GONE);
            footerHidderSecond.setVisibility(View.GONE);
        } else {
            footerLine.setVisibility(View.VISIBLE);
            footerHidderSecond.setVisibility(View.VISIBLE);
        }

        // 🔥 Call API
        fetchHeaderFooter(outlet_state, outlet_city);


        Glide.with(this)
                .load(companyLogoRecipt)
                .placeholder(R.drawable.korea) // optional
                .error(R.drawable.acurestroimg) // optional
                .into(companyLogo);


        Log.d("PREF_DEBUGR", "Cashier Name: " + cashierName);
        Log.d("PREF_DEBUGR", "Address: " + restroAd);
        Log.d("PREF_DEBUGR", "Phone: " + restroPhoneNo);
        Log.d("PREF_DEBUGR", "Logo: " + companyLogo);
        Log.d("PREF_DEBUGR", "ParentID: " + parentId);

        if (Objects.equals(RecentOrdersAdapter.type, "Pending") || Objects.equals(status, "Pending")) {
            // 🔵 Pending Order → Use old saved numbers
            orderNo = RecentOrdersAdapter.orderNumberGloble;
            billNo = RecentOrdersAdapter.billNumberGloble;
            tokenNo = RecentOrdersAdapter.tokenNumberGloble;
            qrData = RecentOrdersAdapter.qrGloble;

            date = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
            ).format(new Date());

        } else {
            // 🔶 NORMAL COUNTER LOGIC (default)
            SharedPreferences tempPrefs = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
            boolean isUsed = tempPrefs.getBoolean(KEY_TEMP_USED, false);

            if (!isUsed && tempPrefs.contains(KEY_TEMP_CODE)) {

                String cached = tempPrefs.getString(KEY_TEMP_CODE, "");
                String formattedNo = cached.replaceAll("\\D+", "");

                orderNo = formattedNo;
                billNo = formattedNo;
                tokenNo = formattedNo;

            } else {

               /* String priouseTableId  = sharedPer.getString("tableIdStore");
                boolean tableOrderStatus = sharedPer.getBoolean("tableOrderStatus");
                if (tableOrderStatus) {
                    orderNo = RecentOrdersAdapter.orderNumberGloble;
                    billNo = RecentOrdersAdapter.billNumberGloble;
                    tokenNo = RecentOrdersAdapter.tokenNumberGloble;
                    qrData = RecentOrdersAdapter.qrGloble;

                    date = new SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            Locale.getDefault()
                    ).format(new Date());
                }else {*/
                     String tempCode = generateFormattedCode(true);
                   // String tempCode = generateFormattedCode();
                    String formattedNo = tempCode.replaceAll("\\D+", "");
                    orderNo = formattedNo;
                    billNo = formattedNo;
                    tokenNo = formattedNo;
                    sharedPer.setBoolean("tableOrderStatus", false);
                    tempPrefs.edit()
                            .putString(KEY_TEMP_CODE, formattedNo)
                            .putBoolean(KEY_TEMP_USED, false)
                            .apply();
               // }
            }

            date = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
            ).format(new Date());
        }


        SharedPreferences tablePrefs = getSharedPreferences("TableSelection", MODE_PRIVATE);
        boolean isFromTableFlow = tablePrefs.getBoolean("FROM_NEW_TABLE", false) ||
                tablePrefs.getBoolean("FROM_ADD_ITEMS_NEW_TABLE", false);

        Log.d("TABLE_FLOW_CHECK", "TABLE FLOW DETECTED: " + isFromTableFlow);

        // 🔥🔥 ADD ITEMS FLOW → ALWAYS USE OLD EXISTING ORDER_NO
        if (fromAddItemsFlow && oldOrderNoPassed != null && !oldOrderNoPassed.isEmpty()) {
            Log.d("RECIPT_FINAL_FIX", "✔ Using OLD ORDER NO for AddItems flow: " + oldOrderNoPassed);
            String formattedNo = oldOrderNoPassed.replaceAll("\\D+", "");

            orderNo = formattedNo;
            billNo = formattedNo;
            tokenNo = formattedNo;
            date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()).format(new Date());

        } else {
            Log.d("RECIPT_FINAL_FIX", "NOT AddItems flow → continue normal logic");
        }

        SharedPreferences tempPrefs1 = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
        String tableIdNoOrder = tempPrefs1.getString("TEMP_ORDER_CODE", "");

//        if (/*!"Pending".equals(status) &&*/ tableStatus && tableIdNoOrder != null && tableIdNoOrder.equals(orderNo)) {
//
//            //String tempCode = generateFormattedCode(false);
//            String tempCode = generateFormattedCode();
//            String formattedNo = tempCode.replaceAll("\\D+", "");
//
//            orderNo = formattedNo;
//            billNo = formattedNo;
//            tokenNo = formattedNo;
//
//            tvOrderNo.setText(orderNo);
//            tvBillNo.setText(billNo);
//            tvTokenNo.setText(tokenNo);
//        }



        // Set order details to TextViews
        tvOrderNo.setText(orderNo);
        tvBillNo.setText(billNo);
        tvTokenNo.setText(tokenNo);
        tvDate.setText(date);

        // ✅ Add this below to show same in KOT block
        billNoKot.setText(billNo);
        dateKot.setText(date);

        SessionManager sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();
        Log.d("USER_ID_CHECK", "Logged-in User ID: " + userId);

        Log.d("ORDER_NO_CHECK", "ORDER_NO: " + tvBillNo.getText().toString());



        later.setOnClickListener(v1 -> {

            // 👇 Get outletId from SharedPreferences
            SharedPreferences prefss = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String outletId = prefss.getString(KEY_OUTLET_ID, "");

            if (outletId.isEmpty()) {
                Log.e("PREFS_PRODUCT", "OUTLET_ID is empty or not found in SharedPreferences");
            } else {
                Log.d("PREFS_PRODUCT", "OUTLET_ID: " + outletId);
            }

            SharedPreferences tempPrefs = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
            SharedPreferences.Editor ed = tempPrefs.edit();
            ed.putBoolean(KEY_TEMP_USED, true); // ✅ Mark ID as used
            ed.apply();

            // ⚡ Check if order came from Pending or is new
            boolean isFromPending = Objects.equals(RecentOrdersAdapter.type, "Pending");

//            if (!isFromPending) {
//                // ✅ New Order → Generate new numbers
//              //  String finalConfirmedCode = generateFormattedCode(true);
//                String finalConfirmedCode = generateFormattedCode();
//                orderNo = finalConfirmedCode;
//                billNo = finalConfirmedCode;
//                tokenNo = finalConfirmedCode;
//
//                tvOrderNo.setText(orderNo);
//                tvBillNo.setText(billNo);
//                tvTokenNo.setText(tokenNo);
//            } else {
//                // ✅ Keep existing codes if from Pending
                Log.d("PENDING_FIX", "Keeping same OrderNo/BillNo/TokenNo for pending: " + orderNo);
//            }

            // 🧾 Customer Name
            String customerName = "N/A";
            try {
                if (CheckoutActivity.name != null && CheckoutActivity.name.getText() != null) {
                    customerName = CheckoutActivity.name.getText().toString().trim();
                    if (customerName.isEmpty()) {
                        customerName = "N/A";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                customerName = "N/A";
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

            // ✅ Safe IDs
            int safeUserId = 0;
            int safeParentId = 0;

            try {
                safeUserId = Integer.parseInt(userId);
            } catch (NumberFormatException e) {
                Log.e("SAFE_PARSE", "Invalid userId: " + userId);
                safeUserId = -1;
            }

            try {
                safeParentId = Integer.parseInt(parentId);
            } catch (NumberFormatException e) {
                Log.e("SAFE_PARSE", "Invalid parentId: " + parentId);
                safeParentId = -1;
            }

            // 🔥 FIX: Delete old Pending (if from pending)
            if (isFromPending) {
                DatabaseHelper dbHelper = new DatabaseHelper(this);
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                db.delete("AcuRestro", "order_no=? AND payment_status=?", new String[]{orderNo, "Pending"});
                db.close();
                Log.d("PENDING_FIX", "Deleted old pending items for orderNo: " + orderNo);
            }

            // ✅ Save updated Pending order (same method call)
            saveOrderToDatabase("Pending", orderNo, billNo, tokenNo, date, 0, customerName,customerAddress,customerEmail,
                    customerBirthDate, customerAnniversary, customerNotes, safeUserId, safeParentId, cashier, Integer.parseInt(outletId), selectedProducts);

            Log.d("PENDING_FIX", "Inserted/Updated order as Pending for orderNo: " + orderNo);

            // ✅ Navigate back
            Intent intentT = new Intent(ReciptActivity.this, StartOrderActivity.class);
            intentT.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            intentT.putExtra("CLEAR_CART", true);
            startActivity(intentT);
            finish();

            Log.d("NAV_CHECK", "Navigated to StartOrderActivity (Pending saved)");
        });

        // ✅ Check if coming from table print flow
        isFromTablePrint = getIntent().getBooleanExtra("FROM_TABLE_PRINT", false);

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);


        print.setOnClickListener( v1 -> {
            if (isCheckBoxKotPrint){
                dialogBoxProductDetails();
            }else {
                //for image display
//            try {
//                showImageOnPSFDisplay();
//            } catch (Exception e) {
//                Log.e("PSF_DISPLAY", "Error: " + e.getMessage());
//            }


                // ✅ Agar table print flow se aaye hain to direct print karo
                if (isFromTablePrint) {
                    printDirectlyForTable();
                    return;
                }

                SharedPreferences pref = getSharedPreferences("TableSelection", MODE_PRIVATE);
                boolean isFromNewTable = pref.getBoolean("FROM_NEW_TABLE", false);
                boolean isFromAddItemsNewTable = pref.getBoolean("FROM_ADD_ITEMS_NEW_TABLE", false);

                Log.d("TABLE_FLOW_CHECK",
                        "FROM_NEW_TABLE=" + isFromNewTable +
                                ", FROM_ADD_ITEMS_NEW_TABLE=" + isFromAddItemsNewTable +
                                ", selectedTableId=" + selectedTableId +
                                ", selectedTableName=" + selectedTableName);

                // ✅ TABLE FLOW - BOOK TABLE ONLY, NO PRINT
                if (isFromNewTable || isFromAddItemsNewTable) {

                    // ⭐ API CALL for table booking
                    if (!selectedTableId.isEmpty()) {
                        assignTableToServer(
                                selectedTableId,
                                roundedAmt.getText().toString().replace("₹", "").trim()
                        );
                    }

                    Toast.makeText(this, "Table booked successfully!", Toast.LENGTH_SHORT).show();

                    // 🔥 RESET FLAGS IMMEDIATELY
                    pref.edit()
                            .putBoolean("FROM_NEW_TABLE", false)
                            .putBoolean("FROM_ADD_ITEMS_NEW_TABLE", false)
                            .apply();

                    // ✅ SAVE TABLE INFO WITH NEW ORDER NO
                    saveSelectedTableInfo();

                    // ✅ NAVIGATE BACK (NO PRINT)
                    Intent inten = new Intent(ReciptActivity.this, StartOrderActivity.class);
                    inten.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    inten.putExtra("CLEAR_CART", true);
                    startActivity(inten);
                    finish();

                    Log.d("TABLE_BOOK", "✅ Table booked with Order No: " + orderNo);
                    return; // ✅ EXIT - NO PRINTING
                }

                // 👇 Get outletId from SharedPreferences
                SharedPreferences prefss = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                String outletId = prefss.getString(KEY_OUTLET_ID, "");

                if (!selectedTableId.isEmpty()) {
                    SharedPreferences prefsss = getSharedPreferences("TableSelection", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefsss.edit();
                    editor.putBoolean("TABLE_SELECTED_" + selectedTableId, true);
                    editor.putString("SELECTED_TABLE_ID", selectedTableId);
                    editor.putString("SELECTED_TABLE_NAME", selectedTableName);
                    editor.apply();
                    Log.d("TABLE_SELECTION_RECIPT", "Table booked on print: ID=" + selectedTableId + ", Name=" + selectedTableName);
                }

                if (outletId.isEmpty()) {
                    Log.e("PREFS_PRODUCT", "OUTLET_ID is empty or not found in SharedPreferences");
                } else {
                    Log.d("PREFS_PRODUCT", "OUTLET_ID: " + outletId);
                }

                print.setEnabled(false);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 102);
                        print.setEnabled(true);
                        return;
                    }
                }

                SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                String selectedSize = preferences.getString("printerSize", "2inch");
                String printerType = preferences.getString("printerType", "bluetooth");

                if (!Objects.equals(RecentOrdersAdapter.type, "Pending")
                        && !Objects.equals(status, "Pending")) {

                    SharedPreferences tempPrefs = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
                    tempPrefs.edit()
                            .putBoolean(KEY_TEMP_USED, true)
                            .apply();
                }



                //mukesh kumar
//                if (!Objects.equals(RecentOrdersAdapter.type, "Pending")) {
//                    if (Objects.equals(status, "Pending")) {
//
//                        Log.d("TAG", "onCreate: History");
//
//                    } else {
//
//                      //  String finalConfirmedCode = generateFormattedCode(true);
//                        String finalConfirmedCode = generateFormattedCode();
//
//                        String formattedNo = finalConfirmedCode.replaceAll("\\D+", "");
//
//                        orderNo = formattedNo;
//                        billNo = formattedNo;
//                        tokenNo = formattedNo;
//
//                        tvOrderNo.setText(orderNo);
//                        tvBillNo.setText(billNo);
//                        tvTokenNo.setText(tokenNo);
//
//                        SharedPreferences tempPrefs = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
//                        tempPrefs.edit()
//                                .putBoolean(KEY_TEMP_USED, true)
//                                .apply();
//                    }
//                }


                String customerName = "N/A";
                try {
                    if (CheckoutActivity.name != null && CheckoutActivity.name.getText() != null) {
                        customerName = CheckoutActivity.name.getText().toString().trim();
                        if (customerName.isEmpty()) customerName = "N/A";
                    }
                } catch (Exception e) {
                    e.printStackTrace();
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

                // ✅ Parse userId and parentId safely
                int safeUserId = 0;
                int safeParentId = 0;

                try {
                    safeUserId = Integer.parseInt(userId);
                } catch (NumberFormatException e) {
                    Log.e("SAFE_PARSE", "Invalid userId: " + userId);
                    safeUserId = -1;
                }

                try {
                    safeParentId = Integer.parseInt(parentId);
                } catch (NumberFormatException e) {
                    Log.e("SAFE_PARSE", "Invalid parentId: " + parentId);
                    safeParentId = -1;
                }

                // 🔥🔥 FIXED SECTION START — Pending → Paid Update 🔥🔥
                databaseHelper = new DatabaseHelper(this);
                SQLiteDatabase db = databaseHelper.getWritableDatabase();

                if (Objects.equals(RecentOrdersAdapter.type, "Pending")
                        || Objects.equals(status, "Pending")) {

                    // 🧹 Delete old Pending records for this order_no
                    if (Objects.equals(status, "Pending")) {

                        Log.d("TAG", "onCreate: this is Status Update in History in code");
                        databaseHelper.updateOrderStatus1(orderNo, "Paid");

                    } else {
                        db.delete(
                                "AcuRestro",
                                "order_no=? AND payment_status=?",
                                new String[]{orderNo, "Pending"}
                        );
                    }

                    Log.d("PENDING_FIX", "Deleted old pending rows for " + orderNo);

                    // 🔥 Save as PAID
                    saveOrderToDatabase(
                            "Paid",
                            orderNo,
                            billNo,
                            tokenNo,
                            date,
                            0,
                            customerName,
                            customerAddress,
                            customerEmail,
                            customerBirthDate,
                            customerAnniversary,
                            customerNotes,
                            safeUserId,
                            safeParentId,
                            cashier,
                            Integer.parseInt(outletId),
                            selectedProducts
                    );

                    Log.d("PENDING_FIX", "Inserted updated items as Paid for " + orderNo);

                    SharedPreferences tempPrefs = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
                    tempPrefs.edit()
                            .putBoolean(KEY_TEMP_USED, false)
                            .remove("TEMP_ORDER_NO")
                            .apply();

                    // 🔥 VERY IMPORTANT — memory reset
                    orderNo = "";
                    billNo = "";
                    tokenNo = "";
                    clearGlobalOrderData();

                } else {

                    // Normal order (not from pending)
                    saveOrderToDatabase(
                            "Paid",
                            orderNo,
                            billNo,
                            tokenNo,
                            date,
                            0,
                            customerName,
                            customerAddress,
                            customerEmail,
                            customerBirthDate,
                            customerAnniversary,
                            customerNotes,
                            safeUserId,
                            safeParentId,
                            cashier,
                            Integer.parseInt(outletId),
                            selectedProducts
                    );
                }

                db.close();
                // 🔥🔥 FIXED SECTION END 🔥🔥

                // ✅ Navigation back
                Intent intentT = new Intent(ReciptActivity.this, StartOrderActivity.class);
                intentT.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                intentT.putExtra("CLEAR_CART", true);
                startActivity(intentT);
                finish();
                Log.d("NAV_CHECK", "Going to StartOrderActivity directly (no dialog)");

                // 🔁 Print logic
                if (printerType.equals("bluetooth")) {
                    if (selectedSize.equals("2inch")) {
                        printTestReceipt();
                    } else if (selectedSize.equals("3inch")) {
                        printTestReceiptThreeInch();
                    } else {
                        Toast.makeText(this, "Please select a print size", Toast.LENGTH_SHORT).show();
                        print.setEnabled(true);
                        return;
                    }
                } else if (printerType.equals("usb")) {
                    findUsbPrinterAndRequestPermission();
                } else if (printerType.equals("sunmi")) {
                    printdata(reciptAdapter);
                } else {
                    Toast.makeText(this, "Please select printer type in settings", Toast.LENGTH_SHORT).show();
                    print.setEnabled(true);
                    return;
                }
                syncPaidOrdersDirectly();
                sendStockOutToServer(Integer.parseInt(userId));

                if (tableStatus){
                    selectedProductList.clear();
                    removeTable();
                    SharedPreferences prefs1 = getSharedPreferences("TableSelection", MODE_PRIVATE);
                    clearTableProducts(tableId, prefs1);  // Table 5 clear
                }else {
                    Log.d("TAG", "onCreate: this is remove table");
                }
            }
        });

        boolean isSaloonMode = getIntent().getBooleanExtra("isSaloonMode", false);


        if (isSaloonMode) {
            Log.d("RECEIPT", "Saloon Mode is ON");
        } else {
            Log.d("RECEIPT", "Saloon Mode is OFF");
        }


        String customerPhone = getIntent().getStringExtra("customerPhone");
        if (customerPhone != null) {
            mobileNo.setText(customerPhone);
        }

        if (getIntent().getSerializableExtra("selectedProducts") != null) {
            selectedProducts = (Map<Integer, String[]>) getIntent().getSerializableExtra("selectedProducts");
        } else {
            selectedProducts = new HashMap<>();
        }


       /* String receivedTotalPrice = getIntent().getStringExtra("checkoutTotal");
        totalPrice = (receivedTotalPrice != null) ? receivedTotalPrice.replace("₹", "").replace(",", "").trim() : calculateTotalAmount(selectedProducts);
        totalAmt.setText("₹" + currencyFormat.format(Double.parseDouble(totalPrice)));*/
        sharedPer.setBoolean("directTable", false);

        String receivedTotalPrice = getIntent().getStringExtra("checkoutTotal");

        if (receivedTotalPrice == null || receivedTotalPrice.trim().isEmpty()) {
            receivedTotalPrice = getIntent().getStringExtra("totalPrice");
        }

        if (receivedTotalPrice == null || receivedTotalPrice.trim().isEmpty()) {
            receivedTotalPrice = sharedPer.getString("totalAmount_" + tableId);
        }
// Step 1: Clean value
        String cleanTotal;

        if (receivedTotalPrice != null) {
            cleanTotal = receivedTotalPrice
                    .replace("₹", "")
                    .replace(",", "")
                    .trim();
        } else {
            cleanTotal = calculateTotalAmount(selectedProducts);
        }

// Step 2: Parse safely
        double totalAmount = 0.0;

        try {
            if (!cleanTotal.isEmpty() && !cleanTotal.equals("--")) {
                totalAmount = Double.parseDouble(cleanTotal);
            }
        } catch (NumberFormatException e) {
            Log.e("TOTAL_PARSE_ERROR", "Invalid totalPrice: " + cleanTotal);
            totalAmount = 0.0;
        }

        // Step 3: Display
        totalPrice = String.valueOf(totalAmount);
        totalAmt.setText("₹" + currencyFormat.format(totalAmount));


        double roundedTotal = roundOffAmount(Double.parseDouble(totalPrice));
        String roundedText = "₹" + currencyFormat.format(roundedTotal);
        roundedAmt.setText(roundedText);
        totalAmtIncludeGST.setText("₹" + currencyFormat.format(Double.parseDouble(totalPrice)));
        givenAmt.setText("₹" + currencyFormat.format(Double.parseDouble(totalPrice)));

        rupeesWord.setText(convertToWords(roundedText));

        String paymentMethod = getIntent().getStringExtra("paymentMethod");
        if (paymentMethod != null) {
            paymentWay.setText(paymentMethod);
        }

      /*  String receivedTotalPrice = sharedPer.getString("totalAmount_" + tableId);

        if (receivedTotalPrice != null) {
            totalPrice = receivedTotalPrice.replace("₹", "")
                    .replace(",", "")
                    .trim();
        } else {
            totalPrice = calculateTotalAmount(selectedProducts);
        }

        double totalValue = parseSafeDouble(totalPrice);
        totalAmt.setText("₹" + currencyFormat.format(totalValue));

        double roundedTotal = roundOffAmount(totalValue);
        String roundedText = "₹" + currencyFormat.format(roundedTotal);

        // roundedAmt.setText(roundedText);
        roundedAmt.setText(receivedTotalPrice);
        totalAmtIncludeGST.setText("₹" + currencyFormat.format(totalValue));
        givenAmt.setText("₹" + currencyFormat.format(totalValue));
        rupeesWord.setText(convertToWords(String.valueOf((int) roundedTotal)));

        String paymentMethod = getIntent().getStringExtra("paymentMethod");
        if (paymentMethod != null) {
            paymentWay.setText(paymentMethod);
        }*/

        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
            int productId = entry.getKey();
            String[] productData = entry.getValue();

            double totalPrice = 0;
            double qty = 0;

            try {
                totalPrice = Double.parseDouble(productData[1]);
            } catch (NumberFormatException e) {
                totalPrice = 0; // or handle default
            }

            try {
                qty = Double.parseDouble(productData[2]);
            } catch (NumberFormatException e) {
                qty = 0; // or handle default
            }

            double rate = 0.0;
            if (qty != 0) {
                rate = totalPrice / qty;
            }

            // safe handle base price
            String basePrice = (productData.length > 4) ? productData[4] : "0.00";

            Log.d("RECIPT_CHECK", "✅ Product_ID: " + productId +
                    " | Name: " + productData[0] +
                    " | Rate: " + String.format(Locale.US, "%.2f", rate) +
                    " | Qty: " + qty +
                    " | Total Price: " + totalPrice +
                    " | Base_Price: " + basePrice);
        }


//        if (Objects.equals(RecentOrdersAdapter.type, "Pending")) {
//            List<Pending> pendingList = databaseHelper.getOrdersByOrderNoInPendingStatus(PendingOrdersActivity.ORDER_ID);
//
//            Map<Integer, String[]> convertedMap = new HashMap<>();
//            int index = 0;
//            for (Pending pending : pendingList) {
//                String[] productDetails = new String[]{
//                        pending.getProduct(),                       // name
//                        String.valueOf(pending.getRate()),          // rate
//                        String.valueOf(pending.getQuantity())       // qty
//                };
//                convertedMap.put(index++, productDetails);
//            }
//
//            reciptAdapter = new ReciptAdapter(convertedMap); // ✅ properly set converted data
//            recitItem.setAdapter(reciptAdapter);             // ✅ bind to RecyclerView
//
//            if (recitItem.getAdapter() != null && recitItem.getAdapter().getItemCount() > 0) {
//                Log.d("RECIT_CHECK", "✅ recitItem contains " + recitItem.getAdapter().getItemCount() + " products.");
//            } else {
//                Log.d("RECIT_CHECK", "❌ recitItem is empty or adapter is null.");
//            }
//
//        } else {
//            reciptAdapter = new ReciptAdapter(selectedProducts);
//            recitItem.setAdapter(reciptAdapter);
//
//            if (reciptAdapter.getItemCount() > 0) {
//                Log.d("RECIT_CHECK", "✅ Normal adapter has " + reciptAdapter.getItemCount() + " items.");
//            } else {
//                Log.d("RECIT_CHECK", "❌ Normal adapter has no items.");
//            }
//        }

        //        later.setOnClickListener(v1 -> {
//
//            // 👇 Get outletId from SharedPreferences
//            SharedPreferences prefss = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
//            String outletId = prefss.getString(KEY_OUTLET_ID, "");
//
//            if (outletId.isEmpty()) {
//                Log.e("PREFS_PRODUCT", "OUTLET_ID is empty or not found in SharedPreferences");
//            } else {
//                Log.d("PREFS_PRODUCT", "OUTLET_ID: " + outletId);
//            }
//
//            SharedPreferences tempPrefs = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
//            SharedPreferences.Editor ed = tempPrefs.edit();
//            ed.putBoolean(KEY_TEMP_USED, true); // ✅ Mark ID as used
//            ed.apply();
//
//            // Generate and update real TicketPrefs (increment serial)
//            String finalConfirmedCode = generateFormattedCode(true);
//            orderNo = finalConfirmedCode;
//            billNo = finalConfirmedCode;
//            tokenNo = finalConfirmedCode;
//            tvOrderNo.setText(orderNo);
//            tvBillNo.setText(billNo);
//            tvTokenNo.setText(tokenNo);
//
//            String customerName = "N/A";
//            try {
//                if (CheckoutActivity.name != null && CheckoutActivity.name.getText() != null) {
//                    customerName = CheckoutActivity.name.getText().toString().trim();
//                    if (customerName.isEmpty()) {
//                        customerName = "N/A";
//                    }
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//                customerName = "N/A";
//            }
//
//
//
//            saveOrderToDatabase("Pending", orderNo, billNo, tokenNo, date, 0, customerName, Integer.parseInt(userId),
//                    Integer.parseInt(parentId), cashier, Integer.parseInt(outletId), selectedProducts);
//
//
//            // ✅ Direct navigation without dialog
//            Intent intentT = new Intent(ReciptActivity.this, StartOrderActivity.class);
//            intentT.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK); // clear stack
//            intentT.putExtra("CLEAR_CART", true); // flag to clear cart
//            startActivity(intentT);
//            finish();
//            Log.d("NAV_CHECK", "Going to StartOrderActivity directly (no dialog)");
//
////            showDialog("Your order stored as pending", true);
//        });

     /*   // 🔹 Try to get latest selectedProducts from Intent
        selectedProducts = (HashMap<Integer, String[]>) getIntent().getSerializableExtra("selectedProducts");

        if (selectedProducts == null || selectedProducts.isEmpty()) {

            if (Objects.equals(RecentOrdersAdapter.type, "Pending")) {

                List<Pending> pendingList = databaseHelper.getOrdersByOrderNoInPendingStatus(orderNo);

                selectedProducts = new HashMap<>();
               // int index = 0;

//                for (Pending p : pendingList) {
//                    selectedProducts.put(index++, new String[]{
//                            p.getProduct(),                     // name
//                            String.valueOf(p.getRate() * p.getQuantity()), // total
//                            String.valueOf(p.getQuantity()),    // qty
//                            String.valueOf(p.getRate())         // rate
//
//                    });
//                }

                for (Pending p : pendingList) {

                    double qty = p.getQuantity();
                    double totalBase = p.getTotalAmountWithoutGST();   // total base price (without gst)
                    double basePrice = qty != 0 ? totalBase / qty : 0.0;  // per unit base price

                    int realProductId = p.getProductID();  // Always use REAL ID

                    Log.d("PENDING_BASE_FIX",
                            "\n-------------------------------" +
                                    "\nREAL Product ID: " + realProductId +
                                    "\nProduct: " + p.getProduct() +
                                    "\nQty: " + qty +
                                    "\nDB_Total_Base: " + totalBase +
                                    "\nBasePrice: " + basePrice +
                                    "\nCalculated Base × Qty : " + (basePrice * qty) +
                                    "\n-------------------------------"
                    );

                    selectedProducts.put(realProductId, new String[]{
                            p.getProduct(),                           // name
                            String.valueOf(p.getRate() * qty),        // total
                            String.valueOf(qty),                      // qty
                            String.valueOf(p.getRate()),              // rate
                            String.valueOf(basePrice)                 // base price
                    });

                    Log.d("PENDING_MAP_ADD",
                            "ADDED → ID=" + realProductId +
                                    " Name=" + p.getProduct() +
                                    " Qty=" + qty +
                                    " BasePrice=" + basePrice +
                                    " Total_Base=" + (basePrice * qty));
                }




                Log.d("RECIPT_FIX", "Loaded selectedProducts from DB, size=" + selectedProducts.size());
            }
        }


        if (selectedProducts != null && !selectedProducts.isEmpty()) {
         *//*   // ✅ Always prefer latest cart data from StartOrderActivity
            reciptAdapter = new ReciptAdapter(selectedProducts);
            recitItem.setAdapter(reciptAdapter);*//*
            Log.d("RECIT_CHECK", "✅ Showing updated products from StartOrderActivity");
        } else */if (Objects.equals(RecentOrdersAdapter.type, "Pending")) {
            // ⚠️ Fallback: use database only if no new cart was passed
            List<Pending> pendingList = databaseHelper.getOrdersByOrderNoInPendingStatus(PendingOrdersActivity.ORDER_ID);

            Map<Integer, String[]> convertedMap = new HashMap<>();
            int index = 0;
            for (Pending pending : pendingList) {
                String[] productDetails = new String[]{
                        pending.getProduct(),                       // name
                        String.valueOf(pending.getRate()),          // rate
                        String.valueOf(pending.getQuantity())       // qty
                };
                convertedMap.put(index++, productDetails);
            }

            reciptAdapter = new ReciptAdapter(convertedMap);
            recitItem.setAdapter(reciptAdapter);
            Log.d("RECIT_CHECK", "⚠️ Showing old pending data from DB");
        }

        String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        Log.d("DEVICE_ID_LOG", "Device ID: " + deviceId);


        //step 6
        sunmiPrintHelper = SunmiPrintHelper.getInstance();
        sunmiPrinterService = SunmiPrintHelper.getInstance();
        sunmiPrintHelper.initSunmiPrinterService(this);
        sunmiPrintHelper.initPrinter();


        if (isQRChecked) {
            String qrDisplayText = "Bill No: " + billNo + "\n" +
                    "Date: " + date + "\n" +
                    "Total: ₹" + totalPrice + "\n" +
                    "Cashier: " + cashierName.getText().toString();
            showQrOnCustomerDisplay(qrDisplayText);
        }

        fetchCategoriesSimple();

        bindPrinterService(); // Call this once in onCreate()

//        int subcategoryId = getIntent().getIntExtra("subcategory_id", -1);
//
//        if (subcategoryId != -1) {
//            fetchProductSimple(subcategoryId);
//        }

    }

    private void removeTable() {
        SharedPreferences prefAuth = this.getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String token = prefAuth.getString("USER_TOKEN_ID", null);

        RetrofitClient.getApiService()
                .setTableFree("Bearer " + token, Integer.parseInt(String.valueOf(tableId)))
                .enqueue(new Callback<CompleteTableResponse>() {

                    @Override
                    public void onResponse(Call<CompleteTableResponse> call, Response<CompleteTableResponse> response) {
                        try {
                            if (response.isSuccessful() && response.body() != null){
                                String bod = String.valueOf(response.body());
                                tableCartManager.clearTable(tableId);

                            }else {
                                Log.d("TAG", "onResponse: not Remove Table in Successfuly");
                            }

                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }

                    @Override
                    public void onFailure(Call<CompleteTableResponse> call, Throwable t) {
                        Log.e("FREE_TABLE", "Failure: " + t.getMessage());
                    }
                });

    }

    private double parseSafeDouble(String value) {
        if (value == null || value.trim().isEmpty()) return 0.0;
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private void dialogBoxProductDetails() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm")
                .setMessage("Do you want to continue?")
                .setPositiveButton("Yes", (dialog, which) -> {
                  isCheckItsKot = true;
                  printiDetails();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void printiDetails() {
        //for image display
//            try {
//                showImageOnPSFDisplay();
//            } catch (Exception e) {
//                Log.e("PSF_DISPLAY", "Error: " + e.getMessage());
//            }


        // ✅ Agar table print flow se aaye hain to direct print karo
        if (isFromTablePrint) {
            printDirectlyForTable();
            return;
        }

        SharedPreferences pref = getSharedPreferences("TableSelection", MODE_PRIVATE);
        boolean isFromNewTable = pref.getBoolean("FROM_NEW_TABLE", false);
        boolean isFromAddItemsNewTable = pref.getBoolean("FROM_ADD_ITEMS_NEW_TABLE", false);

        Log.d("TABLE_FLOW_CHECK",
                "FROM_NEW_TABLE=" + isFromNewTable +
                        ", FROM_ADD_ITEMS_NEW_TABLE=" + isFromAddItemsNewTable +
                        ", selectedTableId=" + selectedTableId +
                        ", selectedTableName=" + selectedTableName);

        // ✅ TABLE FLOW - BOOK TABLE ONLY, NO PRINT
        if (isFromNewTable || isFromAddItemsNewTable) {

            // ⭐ API CALL for table booking
            if (!selectedTableId.isEmpty()) {
                assignTableToServer(
                        selectedTableId,
                        roundedAmt.getText().toString().replace("₹", "").trim()
                );
            }

            Toast.makeText(this, "Table booked successfully!", Toast.LENGTH_SHORT).show();

            // 🔥 RESET FLAGS IMMEDIATELY
            pref.edit()
                    .putBoolean("FROM_NEW_TABLE", false)
                    .putBoolean("FROM_ADD_ITEMS_NEW_TABLE", false)
                    .apply();

            // ✅ SAVE TABLE INFO WITH NEW ORDER NO
            saveSelectedTableInfo();

            // ✅ NAVIGATE BACK (NO PRINT)
            Intent inten = new Intent(ReciptActivity.this, StartOrderActivity.class);
            inten.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            inten.putExtra("CLEAR_CART", true);
            startActivity(inten);
            finish();

            Log.d("TABLE_BOOK", "✅ Table booked with Order No: " + orderNo);
            return; // ✅ EXIT - NO PRINTING
        }

        // 👇 Get outletId from SharedPreferences
        SharedPreferences prefss = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String outletId = prefss.getString(KEY_OUTLET_ID, "");

        if (!selectedTableId.isEmpty()) {
            SharedPreferences prefsss = getSharedPreferences("TableSelection", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefsss.edit();
            editor.putBoolean("TABLE_SELECTED_" + selectedTableId, true);
            editor.putString("SELECTED_TABLE_ID", selectedTableId);
            editor.putString("SELECTED_TABLE_NAME", selectedTableName);
            editor.apply();
            Log.d("TABLE_SELECTION_RECIPT", "Table booked on print: ID=" + selectedTableId + ", Name=" + selectedTableName);
        }

        if (outletId.isEmpty()) {
            Log.e("PREFS_PRODUCT", "OUTLET_ID is empty or not found in SharedPreferences");
        } else {
            Log.d("PREFS_PRODUCT", "OUTLET_ID: " + outletId);
        }

        print.setEnabled(false);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 102);
                print.setEnabled(true);
                return;
            }
        }

        SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        String selectedSize = preferences.getString("printerSize", "2inch");
        String printerType = preferences.getString("printerType", "bluetooth");

        if (printerType.equals("bluetooth") && (!isPrinterConnected || outputStream == null)) {
            connectToInnerPrinter();
            Toast.makeText(this, "Printer is initializing... Please try again in 2 seconds.", Toast.LENGTH_SHORT).show();
            print.setEnabled(true);
            return;
        }

        //mukesh kumar
        if (!Objects.equals(RecentOrdersAdapter.type, "Pending")) {

            if ("Pending".equals(status)) {
                Log.d("TAG", "onCreate: History");

            } else {
                String finalConfirmedCode = generateFormattedCode(true);
              //  String finalConfirmedCode = generateFormattedCode();
                orderNo = finalConfirmedCode;
                billNo = finalConfirmedCode;
                tokenNo = finalConfirmedCode;

                tvOrderNo.setText(orderNo);
                tvBillNo.setText(billNo);
                tvTokenNo.setText(tokenNo);

                SharedPreferences tempPrefs = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
                tempPrefs.edit()
                        .putBoolean(KEY_TEMP_USED, true)
                        .apply();
            }
        }

        String customerName = "N/A";
        try {
            if (CheckoutActivity.name != null && CheckoutActivity.name.getText() != null) {
                customerName = CheckoutActivity.name.getText().toString().trim();
                if (customerName.isEmpty()) customerName = "N/A";
            }
        } catch (Exception e) {
            e.printStackTrace();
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

        // ✅ Parse userId and parentId safely
        int safeUserId = 0;
        int safeParentId = 0;

        try {
            safeUserId = Integer.parseInt(userId);
        } catch (NumberFormatException e) {
            Log.e("SAFE_PARSE", "Invalid userId: " + userId);
            safeUserId = -1;
        }

        try {
            safeParentId = Integer.parseInt(parentId);
        } catch (NumberFormatException e) {
            Log.e("SAFE_PARSE", "Invalid parentId: " + parentId);
            safeParentId = -1;
        }

        // 🔥🔥 FIXED SECTION START — Pending → Paid Update 🔥🔥
        databaseHelper = new DatabaseHelper(this);
        SQLiteDatabase db = databaseHelper.getWritableDatabase();


        boolean isFromPendingType = Objects.equals(RecentOrdersAdapter.type, "Pending");
        boolean isPendingStatus   = Objects.equals(status, "Pending");

        if (isFromPendingType || isPendingStatus) {

            // 🧹 Handle old pending data
            if (isPendingStatus) {
                Log.d("TAG", "onCreate: Status update from History");
                databaseHelper.updateOrderStatus1(orderNo, "Paid");

            } else {
                db.delete(
                        "AcuRestro",
                        "order_no=? AND payment_status=?",
                        new String[]{orderNo, "Pending"}
                );
            }

            Log.d("PENDING_FIX", "Deleted old pending rows for " + orderNo);

            // 🔥 Save updated order as Paid
            saveOrderToDatabase(
                    "Paid",
                    orderNo,
                    billNo,
                    tokenNo,
                    date,
                    0, // sync status
                    customerName,
                    customerAddress,
                    customerEmail,
                    customerBirthDate,
                    customerAnniversary,
                    customerNotes,
                    safeUserId,
                    safeParentId,
                    cashier,
                    Integer.parseInt(outletId),
                    selectedProducts
            );

            Log.d("PENDING_FIX", "Inserted updated items as Paid for " + orderNo);

        } else {

            // 🟢 Normal order flow
            saveOrderToDatabase(
                    "Paid",
                    orderNo,
                    billNo,
                    tokenNo,
                    date,
                    0,
                    customerName,
                    customerAddress,
                    customerEmail,
                    customerBirthDate,
                    customerAnniversary,
                    customerNotes,
                    safeUserId,
                    safeParentId,
                    cashier,
                    Integer.parseInt(outletId),
                    selectedProducts
            );
        }


        db.close();
        // 🔥🔥 FIXED SECTION END 🔥🔥

        // ✅ Navigation back
        Intent intentT = new Intent(ReciptActivity.this, StartOrderActivity.class);
        intentT.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        intentT.putExtra("CLEAR_CART", true);
        startActivity(intentT);
        finish();
        Log.d("NAV_CHECK", "Going to StartOrderActivity directly (no dialog)");

        // 🔁 Print logic
        if (printerType.equals("bluetooth")) {
            if (selectedSize.equals("2inch")) {
                printTestReceipt();
            } else if (selectedSize.equals("3inch")) {
                printTestReceiptThreeInch();
            } else {
                Toast.makeText(this, "Please select a print size", Toast.LENGTH_SHORT).show();
                print.setEnabled(true);
                return;
            }
        } else if (printerType.equals("usb")) {
            findUsbPrinterAndRequestPermission();
        } else if (printerType.equals("sunmi")) {
            printdata(reciptAdapter);
        } else {
            Toast.makeText(this, "Please select printer type in settings", Toast.LENGTH_SHORT).show();
            print.setEnabled(true);
            return;
        }

        syncPaidOrdersDirectly();
        sendStockOutToServer(Integer.parseInt(userId));
    }


    private void fetchHeaderFooter(String state, String city) {

        ApiInterface api = RetrofitClient.getApiService();

        api.getHeaderFooter(state, city).enqueue(new Callback<HeaderFooterResponse>() {
            @Override
            public void onResponse(Call<HeaderFooterResponse> call, Response<HeaderFooterResponse> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    Log.e("HEADER_FOOTER", "API Response null");
                    header.setVisibility(View.GONE);
                    footerHidden.setVisibility(View.GONE);
                    return;
                }

                HeaderFooterResponse data = response.body();

                // ⭐ HEADER CHECK
                if (data.getHeadertemplates() != null && !data.getHeadertemplates().isEmpty()
                        && data.getHeadertemplates().get(0).getHeader() != null
                        && data.getHeadertemplates().get(0).getHeader().getContent() != null
                        && !data.getHeadertemplates().get(0).getHeader().getContent().trim().isEmpty()) {

                    String headerText = data.getHeadertemplates().get(0).getHeader().getContent();
                    header.setText(headerText);
                    header.setVisibility(View.VISIBLE);

                    Log.d("HEADER_FOOTER", "HEADER: " + headerText);

                } else {
                    header.setVisibility(View.GONE);
                    Log.d("HEADER_FOOTER", "HEADER: NULL → HIDDEN");
                }

                // ⭐ FOOTER CHECK
                if (data.getFootertemplates() != null && !data.getFootertemplates().isEmpty()
                        && data.getFootertemplates().get(0).getFooter() != null
                        && data.getFootertemplates().get(0).getFooter().getContent() != null
                        && !data.getFootertemplates().get(0).getFooter().getContent().trim().isEmpty()) {

                    String footerText = data.getFootertemplates().get(0).getFooter().getContent();
                    footer.setText(footerText);

                    footerHidden.setVisibility(View.VISIBLE);

                    Log.d("HEADER_FOOTER", "FOOTER: " + footerText);

                } else {
                    footerHidden.setVisibility(View.GONE);  // 🔥 FOOTER layout hide
                    Log.d("HEADER_FOOTER", "FOOTER: NULL → HIDDEN");
                }
            }

            @Override
            public void onFailure(Call<HeaderFooterResponse> call, Throwable t) {
                Log.e("HEADER_FOOTER", "API Failed: " + t.getMessage());
                header.setVisibility(View.GONE);
                footerHidden.setVisibility(View.GONE);
            }
        });
    }



    private void findUsbPrinterAndRequestPermission() {
        if (usbManager == null) return;

        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
        for (UsbDevice device : deviceList.values()) {
            Log.d("USB_DEVICE", "Vendor ID: " + device.getVendorId() + ", Product ID: " + device.getProductId());

            if (device.getInterfaceCount() > 0) {
                UsbInterface intf = device.getInterface(0);
                for (int j = 0; j < intf.getEndpointCount(); j++) {
                    UsbEndpoint ep = intf.getEndpoint(j);
                    if (ep.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK &&
                            ep.getDirection() == UsbConstants.USB_DIR_OUT) {

                        usbDevice = device; // ✅ store for later use
                        if (usbManager.hasPermission(device)) {
                            // ✅ delay actual setup, to avoid early interface issues
                            new Handler(Looper.getMainLooper()).postDelayed(() -> setupAndPrint(device), 500);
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



    private void setupAndPrint(UsbDevice device) {
        usbConnection = usbManager.openDevice(device);

        if (usbConnection == null) {
            Toast.makeText(this, "Failed to open USB connection", Toast.LENGTH_SHORT).show();
            return;
        }

        UsbInterface bestInterface = null;
        UsbEndpoint bestEndpoint = null;

        // ✅ Find BULK OUT endpoint (more reliable)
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

        // ✅ Claim interface
        if (!usbConnection.claimInterface(usbInterface, true)) {
            Toast.makeText(this, "❌ Failed to claim USB interface", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            byte[] receiptData = generateFullReceiptBytes();

            // ✅ Optional: slight delay if printer is slow to respond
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



    private byte[] generateFullReceiptBytes() throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        // ----------- LOGO PRINT (USB Safe) -----------
        if(isCheckBoxLogoPrint){
            Bitmap logoBitmap = getCompanyLogoBitmap();
            if (logoBitmap != null && !logoBitmap.isRecycled()) {
                Bitmap centeredLogo = getCenteredLogoBitmap(logoBitmap, 576); // 3-inch width
                byte[] logoBytes = printBitmap(centeredLogo);
                buffer.write(new byte[]{0x1B, 0x61, 0x01}); // center
                buffer.write(logoBytes);
                buffer.write("\n".getBytes());
                buffer.write(new byte[]{0x1B, 0x61, 0x00}); // left
            }
        }

        // ----------- KOT PRINT BLOCK (If Selected) -----------
        if(isCheckBoxKotPrint){
            buffer.write(new byte[]{0x1B, 0x40}); // init
            buffer.write(new byte[]{0x1B, 0x21, 0x20}); // double height
            buffer.write((centerText(resroCom.getText().toString().trim(), 48) + "\n").getBytes());
            buffer.write(new byte[]{0x1B, 0x21, 0x00});

            buffer.write(("Bill No   : " + billNoKot.getText().toString().trim() + "\n").getBytes());
            buffer.write(("Date      : " + dateKot.getText().toString().trim() + "\n").getBytes());
            buffer.write("----------------------------------------------\n".getBytes());
            buffer.write(String.format("%-6s %-22s %8s\n", "S.No", "Name", "QTY").getBytes());
            buffer.write("----------------------------------------------\n".getBytes());

            for (int i = 0; i < selectedItems.size(); i++) {
                String[] item = selectedItems.get(i);
                buffer.write(String.format("%-6d %-22s %8s\n", (i+1),
                        item[0].length()>22?item[0].substring(0,22):item[0],
                        item[2]).getBytes());
            }

            buffer.write("----------------------------------------------\n\n".getBytes());
        }

        // ----------- HEADER -----------
        buffer.write(new byte[]{0x1B, 0x21, 0x10}); // double width+height
        buffer.write(new byte[]{0x1B, 0x45, 0x01}); // bold
        buffer.write((centerText(restroName.getText().toString().trim(), 48) + "\n").getBytes());
        buffer.write(new byte[]{0x1B, 0x21, 0x00});
        buffer.write(new byte[]{0x1B, 0x45, 0x00});

        buffer.write((centerText(restroAd.getText().toString().trim(), 48) + "\n").getBytes());

        // ⭐ SAFE HEADER PRINT ⭐
        String headerText = (header.getText() != null) ? header.getText().toString().trim() : "";
        if (!headerText.isEmpty() && header.getVisibility() == View.VISIBLE) {
            buffer.write((centerText(headerText, 48) + "\n").getBytes());
        }

        // ⭐ SAFE HEADER PRINT ⭐
        String headerLineText = (headerLine.getText() != null) ? headerLine.getText().toString().trim() : "";
        if (!headerLineText.isEmpty() && headerLine.getVisibility() == View.VISIBLE) {
            buffer.write((centerText(headerLineText, 48) + "\n").getBytes());
        }

        if(isMobileNoChecked){
            buffer.write(("          Mobile    : " + restroPhoneNo.getText().toString().trim() + "\n").getBytes());
        }

        if(isGSTChecked)
            buffer.write(("          GSTIN     : " + gstNo.getText().toString().trim() + "\n").getBytes());

        if(isOrderChecked)
            buffer.write(("          Order No  : " + tvOrderNo.getText().toString().trim() + "\n").getBytes());

        buffer.write(("          Bill No   : " + tvBillNo.getText().toString().trim() + "\n").getBytes());

        if(isToeknChecked)
            buffer.write(("          Token No  : " + tvTokenNo.getText().toString().trim() + "\n").getBytes());

        buffer.write(("          Date      : " + tvDate.getText().toString().trim() + "\n").getBytes());

        buffer.write("----------------------------------------------\n".getBytes());
        buffer.write((centerText(restroYpe.getText().toString().trim(), 48) + "\n").getBytes());
        buffer.write("----------------------------------------------\n".getBytes());
        buffer.write("Description        Qty/kg    Rate      Amount\n".getBytes());
        buffer.write("----------------------------------------------\n".getBytes());

        // ----------- ITEM LIST SAFE PRINT (Handles int/float qty) -----------
        double grandTotal = 0;
        for (Map.Entry<Integer, String[]> entry : reciptAdapter.getSelectedProductsList()) {

            String[] p = entry.getValue();
            String name = p[0];
            double qty = parseDoubleSafe(p[2]);
            double rate = parseDoubleSafe(p[3]);
            double amt = qty * rate;
            grandTotal += amt;

            buffer.write(String.format("%-20s %6.2f %7.2f %9.2f\n",
                    name.length()>20?name.substring(0,20):name,
                    qty, rate, amt).getBytes());
        }

        buffer.write("----------------------------------------------\n".getBytes());
        buffer.write(String.format("Total:                               %.2f\n", grandTotal).getBytes());
        buffer.write("----------------------------------------------\n".getBytes());

        double roundAmt = parseDoubleSafe(roundedAmt.getText().toString().trim());
        buffer.write(new byte[]{0x1B, 0x45, 0x01});
        buffer.write(String.format("Rounded Amount:                      %.2f\n", roundAmt).getBytes());
        buffer.write(new byte[]{0x1B, 0x45, 0x00});

        if(isSettlementChecked){
            buffer.write("----------------------------------------------\n".getBytes());
            buffer.write("Settlement Details:\n".getBytes());
            buffer.write(String.format("%-35s %9.2f\n", paymentWay.getText().toString().trim(), roundAmt).getBytes());
        }

        buffer.write("----------------------------------------------\n".getBytes());
        buffer.write((rupeesWord.getText().toString().trim() + "\n").getBytes());
        buffer.write(("Cashier Name : " + cashierName.getText().toString().trim() + "\n").getBytes());
        buffer.write("----------------------------------------------\n".getBytes());

        if(isMobileNoChecked){
            buffer.write(("Mobile No.   : " + mobileNo.getText().toString().trim() + "\n").getBytes());
            buffer.write("----------------------------------------------\n".getBytes());
        }

        buffer.write((centerText("Price Inclusive of All Taxes", 48) + "\n").getBytes());
        buffer.write("----------------------------------------------\n".getBytes());
        buffer.write((centerText("THANKS FOR VISITING SHOP", 48) + "\n").getBytes());
        buffer.write((centerText("HAVE A NICE DAY", 48) + "\n").getBytes());
        buffer.write("----------------------------------------------\n".getBytes());

        // Add before the cut command
        if (isQRChecked) {
            buffer.write((centerText("Scan QR for bill details", 48) + "\n").getBytes());

            String qrData = generateQRData();
            Bitmap qrBitmap = generateQRCodeBitmap(qrData);
            if (qrBitmap != null) {
                byte[] qrBytes = printBitmap(qrBitmap);
                buffer.write(new byte[]{0x1B, 0x61, 0x01}); // center
                buffer.write(qrBytes);
                buffer.write("\n".getBytes());
                buffer.write(new byte[]{0x1B, 0x61, 0x00}); // left
            }

            buffer.write("----------------------------------------------\n".getBytes());
        }

        buffer.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n").getBytes());

        // ⭐ SAFE FOOTER PRINT ⭐
        String footerText = (footer.getText() != null) ? footer.getText().toString().trim() : "";
        if (!footerText.isEmpty() && footerHidden.getVisibility() == View.VISIBLE) {
            buffer.write("----------------------------------------------\n".getBytes());
            buffer.write((centerText(footerText, 48) + "\n").getBytes());
        }

        // ⭐ SAFE FOOTER PRINT ⭐
        String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
        if (!footerLineText.isEmpty() && footerHidderSecond.getVisibility() == View.VISIBLE) {
            buffer.write("----------------------------------------------\n\n\n".getBytes());
            buffer.write((centerText(footerLineText, 48) + "\n").getBytes());
        }


        buffer.write(new byte[]{0x1D, 0x56, 0x41, 0x10}); // CUT
        return buffer.toByteArray();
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


    private void fetchCategoriesSimple() {
        SessionManager sessionManager = new SessionManager(ReciptActivity.this);
        String parentId = sessionManager.getParentId();

        if (parentId == null) {
            Log.e("FETCH_CATEGORIES", "Parent ID is null, cannot fetch categories.");
            return;
        }

        RetrofitClient.getApiService().categoryData(Integer.parseInt(parentId)).enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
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
            }


            @Override
            public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                Log.e("API_ERROR", "Category fetch failed: " + t.getMessage());
            }
        });
    }


//    private void fetchSubcategories(int categoryId) {
//        RetrofitClient.getApiService().subCategoryData(categoryId).enqueue(new Callback<SubCategoriesResponse>() {
//            @Override
//            public void onResponse(Call<SubCategoriesResponse> call, Response<SubCategoriesResponse> response) {
//                if (response.isSuccessful() && response.body() != null) {
//                    List<SubCategoriesResponse.Datum> subList = response.body().getData();
//                    allSubcategories.addAll(subList);
//
//                    for (SubCategoriesResponse.Datum sub : subList) {
//                        fetchProductSimple(sub.getId()); // ✅ Yeh bhi fix ho gaya
//                    }
//                } else {
//                    Log.e("SUBCATEGORY_FETCH", "Subcategory fetch failed");
//                }
//            }
//
//            @Override
//            public void onFailure(Call<SubCategoriesResponse> call, Throwable t) {
//                Log.e("SUBCATEGORY_FETCH", "Failed: " + t.getMessage());
//            }
//        });
//    }
//
//
//    private void fetchProductSimple(int subcategoryId) {
//
//        // 👇 Get outletId from SharedPreferences
//        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
//        String outletId = prefs.getString(KEY_OUTLET_ID, "");
//
//
//        RetrofitClient.getApiService().productCategoryData(subcategoryId, outletId).enqueue(new Callback<ProductResponse>() {
//            @Override
//            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
//                if (response.isSuccessful() && response.body() != null) {
//                    List<ProductResponse.Datum> productList = response.body().getData();
//                    allProductsList.addAll(productList);
//
//                    for (ProductResponse.Datum product : productList) {
//                        productIdToCategoryId.put(product.getId(), product.getCategoryId());
//                    }
//
//                    Log.d("PRODUCT_FETCH", "Got " + productList.size() + " products for subcategory " + subcategoryId);
//                } else {
//                    Log.e("PRODUCT_FETCH", "Product fetch failed");
//                }
//            }
//
//            @Override
//            public void onFailure(Call<ProductResponse> call, Throwable t) {
//                Log.e("PRODUCT_FETCH", "Product fetch failed: " + t.getMessage());
//            }
//        });
//    }




    private void sendStockOutToServer(int userId) {
      /*  List<StockOutProduct> productList = new ArrayList<>();

        // Get name and address from intent
        String name = getIntent().getStringExtra("customerName");
        String address = getIntent().getStringExtra("customerAddress");

        // Convert empty strings to null
        name = (name != null && !name.isEmpty()) ? name : null;
        address = (address != null && !address.isEmpty()) ? address : null;

        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
            int productId = entry.getKey();
            String[] productData = entry.getValue();
            double qty = Double.parseDouble(productData[2]);
            String reason = "best";

            Log.d("STOCK_DEBUG", "Product ID: " + productId);
            Log.d("STOCK_DEBUG", "Quantity: " + qty);
            Log.d("STOCK_DEBUG", "Customer Name: " + name);
            Log.d("STOCK_DEBUG", "Customer Address: " + address);

            productList.add(new StockOutProduct(productId, qty, reason, name, address));
        }*/
        List<StockOutProduct> productList = new ArrayList<>();

        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {

            int productId = entry.getKey();
            String[] productData = entry.getValue();
            double qty = Double.parseDouble(productData[2]);

            productList.add(
                    new StockOutProduct(
                            productId,
                            qty,
                            "Best Product"
                    )
            );
        }
        StockOutRequest request =
                new StockOutRequest(userId, outletId, productList);

// DEBUG JSON
        Log.d("STOCK_REQUEST", new Gson().toJson(request));

        ApiInterface apiInterface = RetrofitClient.getApiService();
        Call<StockOutResponse> call = apiInterface.stockOutData(request);

        call.enqueue(new Callback<StockOutResponse>() {
            @Override
            public void onResponse(Call<StockOutResponse> call, Response<StockOutResponse> response) {
                if (response.isSuccessful()) {
                    Log.d("STOCK_API", "✅ Stock Updated on Server");
                    Log.d("STOCK_API", "Response: " + new Gson().toJson(response.body()));
                } else {
//                    Toast.makeText(ReciptActivity.this, "⚠️ Stock API failed", Toast.LENGTH_SHORT).show();
                    // Replace with Log
                    Log.e("STOCK_API", "⚠️ Stock API failed");
                }
            }

            @Override
            public void onFailure(Call<StockOutResponse> call, Throwable t) {
                Log.e("STOCK_API", "❌ Network Error: " + t.getMessage());
            }
        });
    }




    //fix
    private Bitmap getCompanyLogoBitmap() {
        try {
            Drawable drawable = companyLogo.getDrawable();

            if (drawable == null) {
                Log.e("LOGO_BITMAP", "❌ companyLogo.getDrawable() is null");
                return null;
            }

            if (drawable instanceof BitmapDrawable) {
                Bitmap bmp = ((BitmapDrawable) drawable).getBitmap();
                if (bmp != null && !bmp.isRecycled()) {
                    Log.d("LOGO_BITMAP", "✅ BitmapDrawable loaded, size: " + bmp.getWidth() + "x" + bmp.getHeight());
                    return bmp;
                } else {
                    Log.e("LOGO_BITMAP", "❌ BitmapDrawable is null or recycled");
                }
            } else {
                Log.d("LOGO_BITMAP", "🔄 Drawable is not BitmapDrawable, trying to draw manually...");

                if (companyLogo.getWidth() == 0 || companyLogo.getHeight() == 0) {
                    Log.w("LOGO_BITMAP", "⚠️ View not measured yet, forcing layout...");
                    companyLogo.measure(
                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                    );
                    companyLogo.layout(0, 0, companyLogo.getMeasuredWidth(), companyLogo.getMeasuredHeight());
                }

                Bitmap bitmap = Bitmap.createBitmap(
                        companyLogo.getWidth(),
                        companyLogo.getHeight(),
                        Bitmap.Config.ARGB_8888
                );
                Canvas canvas = new Canvas(bitmap);
                drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
                drawable.draw(canvas);

                Log.d("LOGO_BITMAP", "✅ Bitmap created manually, size: " + bitmap.getWidth() + "x" + bitmap.getHeight());
                return bitmap;
            }

        } catch (Exception e) {
            Log.e("LOGO_BITMAP", "❌ Exception while creating bitmap: " + e.getMessage(), e);
            Toast.makeText(this, "❌ Logo loading failed", Toast.LENGTH_SHORT).show();
        }

        return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888); // fallback
    }






    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onResume() {
        super.onResume();
        bindPrinterService();
    }


    @Override
    protected void onPause() {
        super.onPause();
        unbindPrinterService();
    }




    // Add this method to generate numbers only when needed
    private void generateAndSetOrderNumbers() {
        String formattedCode = generateFormattedCode(false); // ✅ FIXED
      //  String formattedCode = generateFormattedCode(); // ✅ FIXED
        orderNo = formattedCode;
        billNo = formattedCode;
        tokenNo = formattedCode;
        date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        tvOrderNo.setText(orderNo);
        tvBillNo.setText(billNo);
        tvTokenNo.setText(tokenNo);
        tvDate.setText(date);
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


    private void checkBluetoothConnectPermissionAndConnect() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, REQUEST_BLUETOOTH_CONNECT_PERMISSION);
        } else {
            if (isInnerPrinterAvailable()) {
                //connectToInnerPrinter();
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



    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults, int deviceId) {
        if (requestCode == REQUEST_BLUETOOTH_CONNECT_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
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
                if (isInnerPrinterAvailable()) {
                    connectToInnerPrinter();
                } else {
                    Toast.makeText(this, "Inner printer not available", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Bluetooth permission denied", Toast.LENGTH_SHORT).show();
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults, deviceId);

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
            Toast.makeText(this, "Failed to conneprinterct to ", Toast.LENGTH_SHORT).show();
        }
    }

 /*   @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void connectToInnerPrinter() {
        new Thread(() -> {
            final int MAX_RETRIES = 3;
            final int RETRY_DELAY_MS = 2000;  // 2 seconds

            try {
                // Check permissions upfront
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED ||
                            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                        runOnUiThread(() -> Toast.makeText(this, "Bluetooth permissions required. Please grant them in settings.", Toast.LENGTH_LONG).show());
                        return;
                    }
                }

                // Check for existing valid connection
                if (BluetoothUtil.globalConnected &&
                        BluetoothUtil.globalSocket != null &&
                        BluetoothUtil.globalSocket.isConnected() &&
                        BluetoothUtil.globalOut != null) {
                    bluetoothSocket = BluetoothUtil.globalSocket;
                    outputStream = BluetoothUtil.globalOut;
                    isPrinterConnected = true;
                   // runOnUiThread(() -> Toast.makeText(this, "Printer Already Connected", Toast.LENGTH_SHORT).show());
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
                    Log.w("BLUETOOTH_CONNECT", "Bluetooth adapter not available or disabled.");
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

                // Retry loop for connection
                for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
                    try {
                        Log.d("BLUETOOTH_CONNECT", "Attempting connection (attempt " + attempt + "/" + MAX_RETRIES + ") to " + mac);

                        bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID);

                        // Attempt connection (blocking call)
                        bluetoothSocket.connect();

                        // Verify connection
                        if (!bluetoothSocket.isConnected()) {
                            throw new IOException("Socket not connected after connect()");
                        }

                        outputStream = bluetoothSocket.getOutputStream();

                        // Save globally on success
                        BluetoothUtil.globalSocket = bluetoothSocket;
                        BluetoothUtil.globalOut = outputStream;
                        BluetoothUtil.globalConnected = true;
                        isPrinterConnected = true;

                        runOnUiThread(() -> Toast.makeText(this, "Printer Connected Successfully", Toast.LENGTH_SHORT).show());
                        Log.d("BLUETOOTH_CONNECT", "Connection established on attempt " + attempt);
                        return;  // Success, exit

                    } catch (IOException e) {
                        Log.e("BLUETOOTH_CONNECT", "Connection attempt " + attempt + " failed: " + e.getMessage(), e);

                        // Close socket on failure to free resources
                        if (bluetoothSocket != null) {
                            try {
                                bluetoothSocket.close();
                            } catch (IOException closeEx) {
                                Log.w("BLUETOOTH_CONNECT", "Failed to close socket: " + closeEx.getMessage());
                            }
                            bluetoothSocket = null;
                        }

                        // If not the last attempt, wait and retry
                        if (attempt < MAX_RETRIES) {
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
                                String errorMsg = "Failed to connect after " + MAX_RETRIES + " attempts. " +
                                        (e.getMessage().contains("timeout") ? "Check if printer is on and in range." : "Error: " + e.getMessage());
                              //  Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
                            });
                            Log.e("BLUETOOTH_CONNECT", "All connection attempts failed.");
                        }
                    }
                }

            } catch (Exception e) {
                // Catch-all for unexpected errors
                Log.e("BLUETOOTH_CONNECT", "Unexpected error: " + e.getMessage(), e);
                runOnUiThread(() -> Toast.makeText(this, "Unexpected connection error: " + e.getMessage(), Toast.LENGTH_LONG).show());

                // Hard reset on any failure
                BluetoothUtil.globalConnected = false;
                BluetoothUtil.globalSocket = null;
                BluetoothUtil.globalOut = null;
                isPrinterConnected = false;
            }
        }).start();
    }*/


    private void disconnectBluetooth() {
        if (!isPrinterConnected) return;

        isBluetoothConnected = false;
        if (outputStream != null) {
            try {
                outputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            outputStream = null;
        }
        if (bluetoothSocket != null) {
            try {
                bluetoothSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            bluetoothSocket = null;
        }
        innerPrinterDevice = null;

    }


    @Override
    protected void onDestroy() {
        super.onDestroy();

        unbindPrinterService();

        //disconnectBluetooth();
    }


    //3 inch fix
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


    private void printWrappedCenteredText(String text, int charsPerLine, OutputStream outputStream) throws IOException {
        if (text == null || text.isEmpty()) return;

        // Break manually by spaces to wrap nicely
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            // +1 for space
            if (currentLine.length() + word.length() + 1 > charsPerLine) {
                // Print the current line centered
                outputStream.write((centerText(currentLine.toString().trim(), charsPerLine) + "\n").getBytes());
                currentLine = new StringBuilder();
            }
            currentLine.append(word).append(" ");
        }

        // Print remaining line
        if (currentLine.length() > 0) {
            outputStream.write((centerText(currentLine.toString().trim(), charsPerLine) + "\n").getBytes());
        }
    }



/*    private void printTestReceipt() {
        try {
            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

            final int CHARS_PER_LINE = 32;
            final String DIVIDER = "--------------------------------\n";

            if (isCheckBoxKotPrint || isCheckBoxKot) {
                outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Double height & width
                outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold on
                outputStream.write((centerText(resroCom.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());
                outputStream.write(new byte[]{0x1B, 0x21, 0x00}); // Normal text
                outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off

                outputStream.write(("Bill No.  : " + billNoKot.getText().toString().trim() + "\n").getBytes());
                outputStream.write(("Date      : " + dateKot.getText().toString().trim() + "\n").getBytes());
                outputStream.write(DIVIDER.getBytes());

                outputStream.write(String.format("%-4s %-14s %8s\n", "S.No", "Name", "Qty").getBytes());
                outputStream.write(DIVIDER.getBytes());

                for (int i = 0; i < selectedItems.size(); i++) {
                    String[] item = selectedItems.get(i);
                    String name = item[0];
                    String qty = item[2];
                    int serial = i + 1;

                    if (name.length() > 14) {
                        name = name.substring(0, 14);
                    }

                    outputStream.write(String.format("%-4d %-14s %8s\n", serial, name, qty).getBytes());
                }
                outputStream.write(DIVIDER.getBytes());
                outputStream.write("\n\n".getBytes());
            }

            if (isCheckBoxLogoPrint) {
                Bitmap logoBitmap = getCompanyLogoBitmap();
                if (logoBitmap != null && !logoBitmap.isRecycled()) {
                    Bitmap centeredLogo = getCenteredLogoBitmap(logoBitmap, 384);
                    byte[] logoBytes = printBitmap(centeredLogo);
                    outputStream.write(new byte[]{0x1B, 0x61, 0x01});
                    outputStream.write(logoBytes);
                    outputStream.write(new byte[]{0x0A});
                    outputStream.write(new byte[]{0x1B, 0x61, 0x00});
                }
            }
            if (isCheckItsKot){
               // printCompanyDetails();
                // 3. Main Receipt Header
                outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Double height & width
                outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold on
                outputStream.write((centerText(restroName.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());
                outputStream.write(new byte[]{0x1B, 0x21, 0x00}); // Normal text
                outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off

//            outputStream.write((centerText(restroAd.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());

                // ✅ Smart address wrapping with centering
                String addressText = restroAd.getText().toString().trim();
                printWrappedCenteredText(addressText, CHARS_PER_LINE, outputStream);

                // Print Second Address only if visible
                if (addSecond.getVisibility() == View.VISIBLE) {
                    String addressSecondText = addSecond.getText().toString().trim();
                    if (!addressSecondText.isEmpty()) {
                        printWrappedCenteredText(addressSecondText, CHARS_PER_LINE, outputStream);
                    }
                }

                // Print Third Address only if visible
                if (addThird.getVisibility() == View.VISIBLE) {
                    String addressThirdText = addThird.getText().toString().trim();
                    if (!addressThirdText.isEmpty()) {
                        printWrappedCenteredText(addressThirdText, CHARS_PER_LINE, outputStream);
                    }
                }

//            outputStream.write((centerText(header.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());

                // ⭐ WRAPPED HEADER PRINT ⭐
                String headerText = (header.getText() != null) ? header.getText().toString().trim() : "";
                if (!headerText.isEmpty() && header.getVisibility() == View.VISIBLE) {
                    printWrappedCenteredText(headerText, CHARS_PER_LINE, outputStream);
                }

                // ⭐ WRAPPED HEADER LINE PRINT ⭐
                String headerLineText = (headerLine.getText() != null) ? headerLine.getText().toString().trim() : "";
                if (!headerLineText.isEmpty() && headerLine.getVisibility() == View.VISIBLE) {

                    String[] lines = headerLineText.split("\n");
                    for (String line : lines) {
                        outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                    }
                }


                if(isMobileNoChecked){
                    outputStream.write((centerText(restroPhoneNo.getText().toString().trim(), 32) + "\n").getBytes());
                }

                if (isGSTChecked) {
                    outputStream.write(("GSTIN     : " + gstNo.getText().toString().trim() + "\n").getBytes());
                }

                if (isOrderChecked) {
                    outputStream.write(("Order No  : " + tvOrderNo.getText().toString().trim() + "\n").getBytes());
                }

                outputStream.write(("Bill No   : " + tvBillNo.getText().toString().trim() + "\n").getBytes());

                if (isToeknChecked) {
                    outputStream.write(("Token No  : " + tvTokenNo.getText().toString().trim() + "\n").getBytes());
                }

                outputStream.write(("Date      : " + tvDate.getText().toString().trim() + "\n").getBytes());
                outputStream.write(DIVIDER.getBytes());

                outputStream.write((centerText(restroYpe.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());
                outputStream.write(DIVIDER.getBytes());

                outputStream.write("Desc        Qty/Kg  Rate  Amount\n".getBytes());
                outputStream.write(DIVIDER.getBytes());

                double grandTotal = 0;


            for (Map.Entry<Integer, String[]> entry : reciptAdapter.getSelectedProductsList()) {
                String[] productData = entry.getValue();
                String name = productData[0];

                double rate = (productData.length > 3)
                        ? parseDoubleSafe(productData[3])
                        : parseDoubleSafe(productData[1]);

                double qty = Double.parseDouble(productData[2]);
                double amount = rate * qty;
                grandTotal += amount;

                // Qty formatting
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

                formattedQty = String.format("%-6s", formattedQty);  // pad to 6 width

                int maxNameLength = 12;
                boolean firstLine = true;

                while (name.length() > 0) {
                    String linePart = name.length() > maxNameLength
                            ? name.substring(0, maxNameLength)
                            : name;

                    name = name.length() > maxNameLength
                            ? name.substring(maxNameLength)
                            : "";

                    if (firstLine) {

                        // ⭐ FIXED PERFECT ALIGNMENT ⭐
                        outputStream.write(String.format(
                                "%-12s %6s %6.2f %7.2f\n",
                                linePart,
                                formattedQty,
                                rate,
                                amount
                        ).getBytes());

                        firstLine = false;
                    } else {
                        outputStream.write(String.format("%-12s\n", linePart).getBytes());
                    }
                }
            }

                // Before printing products, ensure adapter is not null
                if (reciptAdapter != null && reciptAdapter.getSelectedProductsList() != null) {

                    for (Map.Entry<Integer, String[]> entry : reciptAdapter.getSelectedProductsList()) {
                        String[] productData = entry.getValue();
                        String name = productData[0];

                        double rate = (productData.length > 3)
                                ? parseDoubleSafe(productData[3])
                                : parseDoubleSafe(productData[1]);

                        double qty = Double.parseDouble(productData[2]);
                        double amount = rate * qty;
                        grandTotal += amount;

                        // Qty formatting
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

                        int maxNameLength = 12;
                        boolean firstLine = true;

                        while (name.length() > 0) {
                            String linePart = name.length() > maxNameLength
                                    ? name.substring(0, maxNameLength)
                                    : name;

                            name = name.length() > maxNameLength
                                    ? name.substring(maxNameLength)
                                    : "";

                            if (firstLine) {
                                outputStream.write(String.format(
                                        "%-12s %6s %6.2f %7.2f\n",
                                        linePart,
                                        formattedQty,
                                        rate,
                                        amount
                                ).getBytes());
                                firstLine = false;
                            } else {
                                outputStream.write(String.format("%-12s\n", linePart).getBytes());
                            }
                        }
                    }

                } else {
                    Toast.makeText(this, "Receipt adapter not initialized or no products selected!", Toast.LENGTH_SHORT).show();
                    return; // stop printing to avoid crash
                }


                outputStream.write(DIVIDER.getBytes());

                String totalLine = String.format("%-18s: %12.2f\n", "Total", grandTotal);
                outputStream.write(totalLine.getBytes());

                outputStream.write(DIVIDER.getBytes());

                double roundAmt = parseDoubleSafe(roundedAmt.getText().toString().replace(",", ""));
                String paymentMode = paymentWay.getText().toString().trim();
                String rupeeInwords = rupeesWord.getText().toString().trim();
                String cashiername = cashierName.getText().toString().trim();
                String mobileNumber = mobileNo.getText().toString().trim();

                outputStream.write(new byte[]{0x1B, 0x45, 0x01});
                String roundedLine = String.format("%-18s: %12.2f\n", "Rounded Amount", roundAmt);
                outputStream.write(roundedLine.getBytes());
                outputStream.write(new byte[]{0x1B, 0x45, 0x00});


                if (isSettlementChecked) {
                    outputStream.write(DIVIDER.getBytes());
                    outputStream.write("Settlement Details:\n".getBytes());
                    outputStream.write(String.format("%-20s %9.2f\n", paymentMode, roundAmt).getBytes());
                }

                outputStream.write(DIVIDER.getBytes());

                printLongText(rupeeInwords, CHARS_PER_LINE);

                outputStream.write(String.format("Cashier: %s\n", cashiername).getBytes());
                outputStream.write(DIVIDER.getBytes());

                if (isMobileNoChecked) {
                    outputStream.write(String.format("Mobile : %s\n", mobileNumber).getBytes());
                    outputStream.write(DIVIDER.getBytes());
                }

                outputStream.write((centerText("Inclusive of All Taxes", CHARS_PER_LINE) + "\n").getBytes());


                // ⭐ SAFE FOOTER PRINT ⭐
                String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
                if (!footerLineText.isEmpty() && footerHidderSecond.getVisibility() == View.VISIBLE) {

                    outputStream.write(DIVIDER.getBytes());

                    // Split by new lines
                    String[] lines = footerLineText.split("\n");

                    // Print each line centered
                    for (String line : lines) {
                        outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                    }
                }

                outputStream.write(DIVIDER.getBytes());
                if (isQRChecked) {
                    outputStream.write((centerText("Scan QR for bill details", CHARS_PER_LINE) + "\n").getBytes());

                    // Generate and print QR code
                    String qrData = generateQRData();
                    Bitmap qrBitmap = generateQRCodeBitmap(qrData);
                    if (qrBitmap != null) {
                        Bitmap centeredQr = getCenteredQrBitmap(qrBitmap);
                        byte[] qrBytes = printBitmap(centeredQr);

                        outputStream.write(qrBytes);
                    }

                    outputStream.write(DIVIDER.getBytes());
                }

                String upiUrl = generateUpiUrl(grandTotal, billNo);
                Log.d("DEBUG_QR_URL", "📤 QR URL: " + upiUrl);

                showQrOnFrontLed(upiUrl);

//            outputStream.write((centerText("Powered By COPIOUS INFOTECH", CHARS_PER_LINE) + "\n").getBytes());


//            outputStream.write(DIVIDER.getBytes());
//            outputStream.write((centerText(footer.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());

                // ⭐ SAFE FOOTER PRINT ⭐
                String footerText = (footer.getText() != null) ? footer.getText().toString().trim() : "";
                if (!footerText.isEmpty() && footerHidden.getVisibility() == View.VISIBLE) {
                    outputStream.write((centerText(footerText, CHARS_PER_LINE) + "\n").getBytes());
                }

                outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // Left align

                outputStream.write("\n\n".getBytes());
                outputStream.write(new byte[]{0x1D, 0x56, 0x41, 0x10}); // Cut paper
                outputStream.flush();

                Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();
            }else {
               // printCompanyDetails();

                // 3. Main Receipt Header
                outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Double height & width
                outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold on
                outputStream.write((centerText(restroName.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());
                outputStream.write(new byte[]{0x1B, 0x21, 0x00}); // Normal text
                outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off

//            outputStream.write((centerText(restroAd.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());

                // ✅ Smart address wrapping with centering
                String addressText = restroAd.getText().toString().trim();
                printWrappedCenteredText(addressText, CHARS_PER_LINE, outputStream);

                // Print Second Address only if visible
                if (addSecond.getVisibility() == View.VISIBLE) {
                    String addressSecondText = addSecond.getText().toString().trim();
                    if (!addressSecondText.isEmpty()) {
                        printWrappedCenteredText(addressSecondText, CHARS_PER_LINE, outputStream);
                    }
                }

                // Print Third Address only if visible
                if (addThird.getVisibility() == View.VISIBLE) {
                    String addressThirdText = addThird.getText().toString().trim();
                    if (!addressThirdText.isEmpty()) {
                        printWrappedCenteredText(addressThirdText, CHARS_PER_LINE, outputStream);
                    }
                }

//            outputStream.write((centerText(header.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());

                // ⭐ WRAPPED HEADER PRINT ⭐
                String headerText = (header.getText() != null) ? header.getText().toString().trim() : "";
                if (!headerText.isEmpty() && header.getVisibility() == View.VISIBLE) {
                    printWrappedCenteredText(headerText, CHARS_PER_LINE, outputStream);
                }

                // ⭐ WRAPPED HEADER LINE PRINT ⭐
                String headerLineText = (headerLine.getText() != null) ? headerLine.getText().toString().trim() : "";
                if (!headerLineText.isEmpty() && headerLine.getVisibility() == View.VISIBLE) {

                    String[] lines = headerLineText.split("\n");
                    for (String line : lines) {
                        outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                    }
                }


                if(isMobileNoChecked){
                    outputStream.write((centerText(restroPhoneNo.getText().toString().trim(), 32) + "\n").getBytes());
                }

                if (isGSTChecked) {
                    outputStream.write(("GSTIN     : " + gstNo.getText().toString().trim() + "\n").getBytes());
                }

                if (isOrderChecked) {
                    outputStream.write(("Order No  : " + tvOrderNo.getText().toString().trim() + "\n").getBytes());
                }

                outputStream.write(("Bill No   : " + tvBillNo.getText().toString().trim() + "\n").getBytes());

                if (isToeknChecked) {
                    outputStream.write(("Token No  : " + tvTokenNo.getText().toString().trim() + "\n").getBytes());
                }

                outputStream.write(("Date      : " + tvDate.getText().toString().trim() + "\n").getBytes());
                outputStream.write(DIVIDER.getBytes());

                outputStream.write((centerText(restroYpe.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());
                outputStream.write(DIVIDER.getBytes());

                outputStream.write("Desc        Qty/Kg  Rate  Amount\n".getBytes());
                outputStream.write(DIVIDER.getBytes());

                double grandTotal = 0;


            for (Map.Entry<Integer, String[]> entry : reciptAdapter.getSelectedProductsList()) {
                String[] productData = entry.getValue();
                String name = productData[0];

                double rate = (productData.length > 3)
                        ? parseDoubleSafe(productData[3])
                        : parseDoubleSafe(productData[1]);

                double qty = Double.parseDouble(productData[2]);
                double amount = rate * qty;
                grandTotal += amount;

                // Qty formatting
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

                formattedQty = String.format("%-6s", formattedQty);  // pad to 6 width

                int maxNameLength = 12;
                boolean firstLine = true;

                while (name.length() > 0) {
                    String linePart = name.length() > maxNameLength
                            ? name.substring(0, maxNameLength)
                            : name;

                    name = name.length() > maxNameLength
                            ? name.substring(maxNameLength)
                            : "";

                    if (firstLine) {

                        // ⭐ FIXED PERFECT ALIGNMENT ⭐
                        outputStream.write(String.format(
                                "%-12s %6s %6.2f %7.2f\n",
                                linePart,
                                formattedQty,
                                rate,
                                amount
                        ).getBytes());

                        firstLine = false;
                    } else {
                        outputStream.write(String.format("%-12s\n", linePart).getBytes());
                    }
                }
            }

                // Before printing products, ensure adapter is not null
                if (reciptAdapter != null && reciptAdapter.getSelectedProductsList() != null) {

                    for (Map.Entry<Integer, String[]> entry : reciptAdapter.getSelectedProductsList()) {
                        String[] productData = entry.getValue();
                        String name = productData[0];

                        double rate = (productData.length > 3)
                                ? parseDoubleSafe(productData[3])
                                : parseDoubleSafe(productData[1]);

                        double qty = Double.parseDouble(productData[2]);
                        double amount = rate * qty;
                        grandTotal += amount;

                        // Qty formatting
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

                        int maxNameLength = 12;
                        boolean firstLine = true;

                        while (name.length() > 0) {
                            String linePart = name.length() > maxNameLength
                                    ? name.substring(0, maxNameLength)
                                    : name;

                            name = name.length() > maxNameLength
                                    ? name.substring(maxNameLength)
                                    : "";

                            if (firstLine) {
                                outputStream.write(String.format(
                                        "%-12s %6s %6.2f %7.2f\n",
                                        linePart,
                                        formattedQty,
                                        rate,
                                        amount
                                ).getBytes());
                                firstLine = false;
                            } else {
                                outputStream.write(String.format("%-12s\n", linePart).getBytes());
                            }
                        }
                    }

                } else {
                    Toast.makeText(this, "Receipt adapter not initialized or no products selected!", Toast.LENGTH_SHORT).show();
                    return; // stop printing to avoid crash
                }


                outputStream.write(DIVIDER.getBytes());

                String totalLine = String.format("%-18s: %12.2f\n", "Total", grandTotal);
                outputStream.write(totalLine.getBytes());

                outputStream.write(DIVIDER.getBytes());

                double roundAmt = parseDoubleSafe(roundedAmt.getText().toString().replace(",", ""));
                String paymentMode = paymentWay.getText().toString().trim();
                String rupeeInwords = rupeesWord.getText().toString().trim();
                String cashiername = cashierName.getText().toString().trim();
                String mobileNumber = mobileNo.getText().toString().trim();

                outputStream.write(new byte[]{0x1B, 0x45, 0x01});
                String roundedLine = String.format("%-18s: %12.2f\n", "Rounded Amount", roundAmt);
                outputStream.write(roundedLine.getBytes());
                outputStream.write(new byte[]{0x1B, 0x45, 0x00});


                if (isSettlementChecked) {
                    outputStream.write(DIVIDER.getBytes());
                    outputStream.write("Settlement Details:\n".getBytes());
                    outputStream.write(String.format("%-20s %9.2f\n", paymentMode, roundAmt).getBytes());
                }

                outputStream.write(DIVIDER.getBytes());

                printLongText(rupeeInwords, CHARS_PER_LINE);

                outputStream.write(String.format("Cashier: %s\n", cashiername).getBytes());
                outputStream.write(DIVIDER.getBytes());

                if (isMobileNoChecked) {
                    outputStream.write(String.format("Mobile : %s\n", mobileNumber).getBytes());
                    outputStream.write(DIVIDER.getBytes());
                }

                outputStream.write((centerText("Inclusive of All Taxes", CHARS_PER_LINE) + "\n").getBytes());


                // ⭐ SAFE FOOTER PRINT ⭐
                String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
                if (!footerLineText.isEmpty() && footerHidderSecond.getVisibility() == View.VISIBLE) {

                    outputStream.write(DIVIDER.getBytes());

                    // Split by new lines
                    String[] lines = footerLineText.split("\n");

                    // Print each line centered
                    for (String line : lines) {
                        outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                    }
                }

                outputStream.write(DIVIDER.getBytes());
                if (isQRChecked) {
                    outputStream.write((centerText("Scan QR for bill details", CHARS_PER_LINE) + "\n").getBytes());

                    // Generate and print QR code
                    String qrData = generateQRData();
                    Bitmap qrBitmap = generateQRCodeBitmap(qrData);
                    if (qrBitmap != null) {
                        Bitmap centeredQr = getCenteredQrBitmap(qrBitmap);
                        byte[] qrBytes = printBitmap(centeredQr);

                        outputStream.write(qrBytes);
                    }

                    outputStream.write(DIVIDER.getBytes());
                }

                String upiUrl = generateUpiUrl(grandTotal, billNo);
                Log.d("DEBUG_QR_URL", "📤 QR URL: " + upiUrl);

                showQrOnFrontLed(upiUrl);

//            outputStream.write((centerText("Powered By COPIOUS INFOTECH", CHARS_PER_LINE) + "\n").getBytes());


//            outputStream.write(DIVIDER.getBytes());
//            outputStream.write((centerText(footer.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());

                // ⭐ SAFE FOOTER PRINT ⭐
                String footerText = (footer.getText() != null) ? footer.getText().toString().trim() : "";
                if (!footerText.isEmpty() && footerHidden.getVisibility() == View.VISIBLE) {
                    outputStream.write((centerText(footerText, CHARS_PER_LINE) + "\n").getBytes());
                }

                outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // Left align

                outputStream.write("\n\n".getBytes());
                outputStream.write(new byte[]{0x1D, 0x56, 0x41, 0x10}); // Cut paper
                outputStream.flush();

                Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();
            }

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
   }*/


    private void printTestReceipt() {
        final int MAX_RETRIES = 2;
        final int RETRY_DELAY_MS = 3000;  // 3 seconds

        // Get printer size from SharedPreferences (default to 2-inch)
        SharedPreferences prefs = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        String printerSize = prefs.getString("printerSize", "2inch");
        final int CHARS_PER_LINE = "3inch".equals(printerSize) ? 48 : 32;
        final String DIVIDER = "-".repeat(CHARS_PER_LINE) + "\n";

        for (int retry = 0; retry <= MAX_RETRIES; retry++) {
            try {
               /* if (outputStream == null) {
                    throw new IOException("Printer stream not ready");
                }*/
              /*  PrinterManager pm = PrinterManager.getInstance();
                if (!pm.isConnected()) {
                    Toast.makeText(this, "Printer not connected", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    outputStream = pm.getOutputStream();
                } catch (Exception e) {
                    Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                    return;
                }
*/
                outputStream = PrinterManager.getInstance().getOutputStream();
                // KOT Printing (if enabled)
                if (isCheckBoxKotPrint || isCheckBoxKot) {printKotSection(CHARS_PER_LINE, DIVIDER);
                }

                // Logo Printing (if enabled)
                if (isCheckBoxLogoPrint) {
                    printLogoSection();
                }

                // Main Receipt Printing
                printMainReceipt(CHARS_PER_LINE, DIVIDER);

                // Success: Flush and cut
                outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // Left align
                outputStream.write("\n\n".getBytes());
                outputStream.write(new byte[]{0x1D, 0x56, 0x41, 0x10}); // Cut paper
                outputStream.flush();

                Log.d("PRINT_SUCCESS", "Receipt printed successfully on attempt " + (retry + 1));
                return;  // Exit on success

            } catch (IOException e) {
                Log.e("PRINT_ERROR", "IOException during printing (attempt " + (retry + 1) + "): " + e.getMessage(), e);
                if (retry < MAX_RETRIES) {
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                } else {
                    throw new RuntimeException("Printing failed after " + MAX_RETRIES + " retries: " + e.getMessage(), e);
                }
            }
        }
    }

    // Helper: Print KOT Section
    private void printKotSection(int charsPerLine, String divider) throws IOException {
        outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Double height & width
        outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold on
        outputStream.write((centerText(resroCom.getText().toString().trim(), charsPerLine) + "\n").getBytes());
        outputStream.write(new byte[]{0x1B, 0x21, 0x00}); // Normal text
        outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off

        outputStream.write(("Bill No.  : " + billNoKot.getText().toString().trim() + "\n").getBytes());
        outputStream.write(("Date      : " + dateKot.getText().toString().trim() + "\n").getBytes());
        outputStream.write(divider.getBytes());

        outputStream.write(String.format("%-4s %-14s %8s\n", "S.No", "Name", "Qty").getBytes());
        outputStream.write(divider.getBytes());

        for (int i = 0; i < selectedItems.size(); i++) {
            String[] item = selectedItems.get(i);
            String name = item[0].length() > 14 ? item[0].substring(0, 14) : item[0];
            String qty = item[2];
            outputStream.write(String.format("%-4d %-14s %8s\n", i + 1, name, qty).getBytes());
        }
        outputStream.write(divider.getBytes());
        outputStream.write("\n\n".getBytes());
    }

    // Helper: Print Logo Section
    private void printLogoSection() throws IOException {
        Bitmap logoBitmap = getCompanyLogoBitmap();
        if (logoBitmap != null && !logoBitmap.isRecycled()) {
            Bitmap centeredLogo = getCenteredLogoBitmap(logoBitmap, 384); // Adjust for printer width
            byte[] logoBytes = printBitmap(centeredLogo);
            outputStream.write(new byte[]{0x1B, 0x61, 0x01}); // Center
            outputStream.write(logoBytes);
            outputStream.write(new byte[]{0x0A}); // Newline
            outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // Left align
        }
    }

    // Helper: Print Main Receipt
    private void printMainReceipt(int charsPerLine, String divider) throws IOException {
        // Header
        outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Double height & width
        outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold on
        outputStream.write((centerText(restroName.getText().toString().trim(), charsPerLine) + "\n").getBytes());
        outputStream.write(new byte[]{0x1B, 0x21, 0x00}); // Normal text
        outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off

        // Addresses (with wrapping)
        printWrappedCenteredText(restroAd.getText().toString().trim(), charsPerLine, outputStream);
        if (addSecond.getVisibility() == View.VISIBLE && !addSecond.getText().toString().trim().isEmpty()) {
            printWrappedCenteredText(addSecond.getText().toString().trim(), charsPerLine, outputStream);
        }
        if (addThird.getVisibility() == View.VISIBLE && !addThird.getText().toString().trim().isEmpty()) {
            printWrappedCenteredText(addThird.getText().toString().trim(), charsPerLine, outputStream);
        }

        // Headers and Details
        if (header.getVisibility() == View.VISIBLE && header.getText() != null && !header.getText().toString().trim().isEmpty()) {
            printWrappedCenteredText(header.getText().toString().trim(), charsPerLine, outputStream);
        }
        if (headerLine.getVisibility() == View.VISIBLE && headerLine.getText() != null && !headerLine.getText().toString().trim().isEmpty()) {
            for (String line : headerLine.getText().toString().trim().split("\n")) {

            }
        }

        if (isMobileNoChecked) outputStream.write((centerText(restroPhoneNo.getText().toString().trim(), charsPerLine) + "\n").getBytes());
        if (isGSTChecked) outputStream.write(("GSTIN     : " + gstNo.getText().toString().trim() + "\n").getBytes());
        if (isOrderChecked) outputStream.write(("Order No  : " + tvOrderNo.getText().toString().trim() + "\n").getBytes());
        outputStream.write(("Bill No   : " + tvBillNo.getText().toString().trim() + "\n").getBytes());
        if (isToeknChecked) outputStream.write(("Token No  : " + tvTokenNo.getText().toString().trim() + "\n").getBytes());
        outputStream.write(("Date      : " + tvDate.getText().toString().trim() + "\n").getBytes());
        outputStream.write(divider.getBytes());

        outputStream.write((centerText(restroYpe.getText().toString().trim(), charsPerLine) + "\n").getBytes());
        outputStream.write(divider.getBytes());
        outputStream.write("Desc        Qty/Kg  Rate  Amount\n".getBytes());
        outputStream.write(divider.getBytes());

        // Products (consolidated, no duplication)
        double grandTotal = printProducts(charsPerLine);

        outputStream.write(divider.getBytes());
        outputStream.write(String.format("%-18s: %12.2f\n", "Total", grandTotal).getBytes());
        outputStream.write(divider.getBytes());

        // ================= GST SECTION START =================
        if (isIncludingGSTChecked) {

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String gstRateStr = prefs.getString(KEY_USER_GST_RATE, "0");
            double gstPercent = parseDoubleSafe(gstRateStr);

            double baseAmountValue = grandTotal / (1 + gstPercent / 100);
            double gstAmount = grandTotal - baseAmountValue;
            double cgstValue = gstAmount / 2;
            double sgstValue = gstAmount / 2;

            // Divider
            outputStream.write(divider.getBytes());

            // Header (Base hata diya)
            outputStream.write(String.format("%-14s %-14s\n",
                    "CGST", "SGST").getBytes());

            // Data Line (Sirf CGST SGST)
            outputStream.write(String.format("%-14.2f %-14.2f\n",
                    cgstValue,
                    sgstValue).getBytes());

            outputStream.write(divider.getBytes());
        }else {

        }

// ================= GST SECTION END =================

        double roundAmt = parseDoubleSafe(roundedAmt.getText().toString().replace(",", ""));
        String paymentMode = paymentWay.getText().toString().trim();
        String rupeeInwords = rupeesWord.getText().toString().trim();
        String cashiername = cashierName.getText().toString().trim();
        String mobileNumber = mobileNo.getText().toString().trim();

        outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold
        outputStream.write(String.format("%-18s: %12.2f\n", "Rounded Amount", roundAmt).getBytes());
        outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Normal

        if (isSettlementChecked) {
            outputStream.write(divider.getBytes());
            outputStream.write("Settlement Details:\n".getBytes());
            outputStream.write(String.format("%-20s %9.2f\n", paymentMode, roundAmt).getBytes());
        }

        outputStream.write(divider.getBytes());
        printLongText(rupeeInwords, charsPerLine);
        outputStream.write(String.format("Cashier: %s\n", cashiername).getBytes());
        outputStream.write(divider.getBytes());

        if (isMobileNoChecked) {
            outputStream.write(String.format("Mobile : %s\n", mobileNumber).getBytes());
            outputStream.write(divider.getBytes());
        }

        outputStream.write((centerText("Inclusive of All Taxes", charsPerLine) + "\n").getBytes());

        // Footers
        if (footerLine.getVisibility() == View.VISIBLE && footerLine.getText() != null && !footerLine.getText().toString().trim().isEmpty()) {
            outputStream.write(divider.getBytes());
            for (String line : footerLine.getText().toString().trim().split("\n")) {
                outputStream.write((centerText(line.trim(), charsPerLine) + "\n").getBytes());
            }
        }

        if (isQRChecked) {
            outputStream.write((centerText("Scan QR for bill details", charsPerLine) + "\n").getBytes());
            String qrData = generateQRData();
            Bitmap qrBitmap = generateQRCodeBitmap(qrData);
            if (qrBitmap != null) {
                Bitmap centeredQr = getCenteredQrBitmap(qrBitmap);
                byte[] qrBytes = printBitmap(centeredQr);
                outputStream.write(qrBytes);
            }
            outputStream.write(divider.getBytes());
        }

        String upiUrl = generateUpiUrl(grandTotal, billNo);
        Log.d("DEBUG_QR_URL", "📤 QR URL: " + upiUrl);
        showQrOnFrontLed(upiUrl);  // Note: This may need UI thread handling if it updates views

        if (footer.getVisibility() == View.VISIBLE && footer.getText() != null && !footer.getText().toString().trim().isEmpty()) {
            outputStream.write((centerText(footer.getText().toString().trim(), charsPerLine) + "\n").getBytes());
        }

        outputStream.write("\n\n".getBytes());
        outputStream.write(new byte[]{0x1D, 0x56, 0x41, 0x10});

        outputStream.flush();

        Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();
    }

    // Consolidated Product Printing Helper
    private double printProducts(int charsPerLine) throws IOException {
        double grandTotal = 0;
        if (reciptAdapter == null || reciptAdapter.getSelectedProductsList() == null) {
            throw new IOException("Receipt adapter not initialized or no products selected");
        }

        for (Map.Entry<Integer, String[]> entry : reciptAdapter.getSelectedProductsList()) {
            String[] productData = entry.getValue();
            String name = productData[0];
            double rate = (productData.length > 3) ? parseDoubleSafe(productData[3]) : parseDoubleSafe(productData[1]);
            double qty = Double.parseDouble(productData[2]);
            double amount = rate * qty;
            grandTotal += amount;

            // Format qty
            String formattedQty = String.format("%.0f", qty);
            if ((qty * 10) % 1 == 0) formattedQty = String.format("%.1f", qty);
            else if ((qty * 100) % 1 == 0) formattedQty = String.format("%.2f", qty);
            else formattedQty = String.format("%.3f", qty);
            formattedQty = String.format("%-6s", formattedQty);

            // Print name with wrapping
            int maxNameLength = 12;
            boolean firstLine = true;
            while (name.length() > 0) {
                String linePart = name.length() > maxNameLength ? name.substring(0, maxNameLength) : name;
                name = name.length() > maxNameLength ? name.substring(maxNameLength) : "";
                if (firstLine) {
                    outputStream.write(String.format("%-12s %6s %6.2f %7.2f\n", linePart, formattedQty, rate, amount).getBytes());
                    firstLine = false;
                } else {
                    outputStream.write(String.format("%-12s\n", linePart).getBytes());
                }
            }
        }
        return grandTotal;
    }




    private void printTestReceiptThreeInch() {
        try {

            outputStream = PrinterManager.getInstance().getOutputStream();

            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

            final int CHARS_PER_LINE = 48;

            if(isCheckBoxKotPrint){
                // Bold restaurant name, centered
                outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Double height & width
                outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold on
                outputStream.write((centerText(resroCom.getText().toString().trim(), 48) + "\n").getBytes());
                outputStream.write(new byte[]{0x1B, 0x21, 0x00}); // Normal text
                outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off

                outputStream.write(("       Bill No.  : " + billNoKot.getText().toString().trim() + "\n").getBytes());
                outputStream.write(("       Date      : " + dateKot.getText().toString().trim() + "\n").getBytes());
                outputStream.write("------------------------------------------------\n".getBytes());
                outputStream.write(String.format("%-6s %-20s %10s\n", "S.No", "Name", "QTY").getBytes());
                outputStream.write("------------------------------------------------\n".getBytes());

                for (int i = 0; i < selectedItems.size(); i++) {
                    String[] item = selectedItems.get(i);
                    String name = item[0];
                    String qty = item[2];
                    int serial = i + 1;
                    outputStream.write(String.format("%-6s %-20s %10s\n",
                            serial,
                            name.length() > 20 ? name.substring(0, 20) : name,
                            qty).getBytes());
                }
                outputStream.write("------------------------------------------------\n".getBytes());
                outputStream.write("\n\n".getBytes()); // spacing after

            }

            if(isCheckBoxLogoPrint){
                Bitmap logoBitmap = getCompanyLogoBitmap();
                if (logoBitmap != null && !logoBitmap.isRecycled()) {
                    // For 3-inch printer (width ~576 pixels), resize to appropriate width
                    Bitmap centeredLogo = getCenteredLogoBitmap(logoBitmap, 576);
                    byte[] logoBytes = printBitmap(centeredLogo);
                    outputStream.write(new byte[]{0x1B, 0x61, 0x01}); // center align
                    outputStream.write(logoBytes);
                    outputStream.write(new byte[]{0x0A}); // newline
                    outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // left align
                    Log.d("BT_LOGO", "✅ Bluetooth logo printed, size: " + logoBytes.length);
                } else {
                    Log.e("BT_LOGO", "❌ Logo bitmap null or recycled");
                }
            }


            // Set bold and larger size for restaurant name
            outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Set double height and width
            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write((centerText(restroName.getText().toString().trim(), 48) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x21, 0x00});
            outputStream.write(new byte[]{0x1B, 0x45, 0x00});

            // Centered headers for 3-inch (48 chars)
            outputStream.write((centerText(restroAd.getText().toString().trim(), 48) + "\n").getBytes());

            // Print Second Address only if visible
            if (addSecond.getVisibility() == View.VISIBLE) {
                String second = addSecond.getText().toString().trim();
                if (!second.isEmpty()) {
                    outputStream.write((centerText(second, 48) + "\n").getBytes());
                }
            }

            if (addThird.getVisibility() == View.VISIBLE) {
                String third = addThird.getText().toString().trim();
                if (!third.isEmpty()) {
                    outputStream.write((centerText(third, 48) + "\n").getBytes());
                }
            }


            String headerText = (header.getText() != null) ? header.getText().toString().trim() : "";
            if (!headerText.isEmpty() && header.getVisibility() == View.VISIBLE) {
                outputStream.write((centerText(headerText, 48) + "\n").getBytes());
            }

            // ⭐ WRAPPED HEADER LINE PRINT ⭐
            String headerLineText = (headerLine.getText() != null) ? headerLine.getText().toString().trim() : "";
            if (!headerLineText.isEmpty() && headerLine.getVisibility() == View.VISIBLE) {

                String[] lines = headerLineText.split("\n");
                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

//            String headerLineText = (headerLine.getText() != null) ? headerLine.getText().toString().trim() : "";
//            if (!headerLineText.isEmpty() && headerLine.getVisibility() == View.VISIBLE) {
//                outputStream.write((centerText(headerLineText, 48) + "\n").getBytes());
//            }

            if(isMobileNoChecked){
                outputStream.write(("        Mobile No.    : " + restroPhoneNo.getText().toString().trim() + "\n").getBytes());
            }

            if (isGSTChecked) {
                outputStream.write(("        GSTIN.        : " + gstNo.getText().toString().trim() + "\n").getBytes());
            }

            if (isOrderChecked) {
                outputStream.write(("        Order No.     : " + tvOrderNo.getText().toString().trim() + "\n").getBytes());
            }

            // 👇 Center Bill No.
            outputStream.write(("        Bill No.      : " + tvBillNo.getText().toString().trim() + "\n").getBytes());

            if (isToeknChecked) {
                outputStream.write(("        Token No.     : " + tvTokenNo.getText().toString().trim() + "\n").getBytes());
            }

            // 👇 Center Date
            outputStream.write(("        Date          : " + tvDate.getText().toString().trim() + "\n").getBytes());


            outputStream.write("------------------------------------------------\n".getBytes());
            outputStream.write((centerText(restroYpe.getText().toString().trim(), 48) + "\n").getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());
            outputStream.write("Description         Qty/Kg    Rate      Amount\n".getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

            double grandTotal = 0;
            StringBuilder qrItemBuilder = new StringBuilder();
            List<Map.Entry<Integer, String[]>> items = reciptAdapter.getSelectedProductsList();
            for (Map.Entry<Integer, String[]> entry : items) {
                String[] productData = entry.getValue();
                String fullName = productData[0];

                // ✅ Rate safe parse (jaise 2-inch me hai)
                double rate = (productData.length > 3)
                        ? parseDoubleSafe(productData[3])
                        : parseDoubleSafe(productData[1]);

                double qty = Double.parseDouble(productData[2]);
                double amount = rate * qty;
                grandTotal += amount;

                // ✅ Smart quantity formatting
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

                // ✅ Fix: pad quantity to fixed width (6 chars)
                formattedQty = String.format("%-6s", formattedQty);

                int maxLength = 20;
                boolean firstLine = true;

                while (fullName.length() > 0) {
                    String part;
                    if (fullName.length() > maxLength) {
                        part = fullName.substring(0, maxLength);
                        fullName = fullName.substring(maxLength);
                    } else {
                        part = fullName;
                        fullName = "";
                    }

                    if (firstLine) {
                        // ✅ Qty, Rate, Amount aligned properly
                        String line = String.format(
                                "%-20s %6s %7.2f %9.2f\n",
                                part, formattedQty, rate, amount
                        );
                        outputStream.write(line.getBytes());
                        firstLine = false;
                    } else {
                        outputStream.write(String.format("%-20s\n", part).getBytes());
                    }
                }

                // ✅ QR me bhi actual qty dikhana
                qrItemBuilder.append(productData[0].length() > 10
                                ? productData[0].substring(0, 10)
                                : productData[0])
                        .append(" x").append(formattedQty.trim())
                        .append(", ");
            }


            outputStream.write("------------------------------------------------\n".getBytes());
            outputStream.write(String.format("Total                  :              %.2f\n", grandTotal).getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());


            // ================= GST SECTION START =================
            if (isIncludingGSTChecked) {

                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                String gstRateStr = prefs.getString(KEY_USER_GST_RATE, "0");
                double gstPercent = parseDoubleSafe(gstRateStr);

                double baseAmountValue = grandTotal / (1 + gstPercent / 100);
                double gstAmount = grandTotal - baseAmountValue;
                double cgstValue = gstAmount / 2;
                double sgstValue = gstAmount / 2;

                // Divider
                outputStream.write("------------------------------------------------\n".getBytes());

                // Header (Base hata diya)
                outputStream.write(String.format("%-14s %-14s\n",
                        "CGST", "SGST").getBytes());

                // Data Line (Sirf CGST SGST)
                outputStream.write(String.format("%-14.2f %-14.2f\n",
                        cgstValue,
                        sgstValue).getBytes());
                outputStream.write("------------------------------------------------\n".getBytes());
            }

// ================= GST SECTION END =================



            String roundAmtText = roundedAmt.getText().toString().trim().replace(",", "");
            double roundAmt = parseDoubleSafe(roundAmtText);
            String paymentMode = paymentWay.getText().toString().trim();
            String rupeeInwords = rupeesWord.getText().toString().trim();
            String cashiername = cashierName.getText().toString().trim();
            String mobileNumber = mobileNo.getText().toString().trim();
            // Enable bold for amount
            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write(String.format("Rounded Amount         :              %.2f\n", roundAmt).getBytes());
            outputStream.write(new byte[]{0x1B, 0x45, 0x00});


            if (isSettlementChecked) {
                outputStream.write("------------------------------------------------\n".getBytes());
                outputStream.write("Settlement Details:\n".getBytes());
                outputStream.write(String.format("%-35s %10.2f\n", paymentMode, roundAmt).getBytes());
            }

            outputStream.write("------------------------------------------------\n".getBytes());
            String wrappedRupeeWords = wrapText(rupeeInwords, 42); // 👈 assuming 32 chars per line
            outputStream.write(wrappedRupeeWords.getBytes());
            outputStream.write(String.format("Cashier Name:   %s\n", cashiername).getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

            if (isMobileNoChecked) {
                outputStream.write(String.format("Mobile No.      %s\n", mobileNumber).getBytes());
                outputStream.write("------------------------------------------------\n".getBytes());
            }

            outputStream.write((centerText("Price Inclusive of All Taxes", 48) + "\n").getBytes());

//            outputStream.write("------------------------------------------------\n".getBytes());
//            outputStream.write((centerText("THANKS FOR VISITING SHOP", 48) + "\n").getBytes());
//            outputStream.write((centerText("HAVE A NICE DAY", 48) + "\n").getBytes());
//            outputStream.write("------------------------------------------------\n".getBytes());

            // ⭐ SAFE FOOTER PRINT ⭐
//            String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
//            if (!footerLineText.isEmpty() && footerHidderSecond.getVisibility() == View.VISIBLE) {
//                outputStream.write("------------------------------------------------\n".getBytes());
//                outputStream.write((centerText(footerLineText, 48) + "\n").getBytes());
//            }

            // ⭐ SAFE FOOTER PRINT ⭐
            String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
            if (!footerLineText.isEmpty() && footerHidderSecond.getVisibility() == View.VISIBLE) {

                outputStream.write("------------------------------------------------\n".getBytes());

                // Split by new lines
                String[] lines = footerLineText.split("\n");

                // Print each line centered
                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

            if (isQRChecked) {
                outputStream.write((centerText("Scan QR for bill details", 48) + "\n").getBytes());

                // Generate and print QR code
                String qrData = generateQRData();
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

            // With this:
            String upiUrl = generateUpiUrl(grandTotal, billNo);

            Log.d("DEBUG_QR_URL", "📤 QR URL: " + upiUrl);

            // 📱 Step 2: Show QR always on LED
            showQrOnFrontLed(upiUrl);

//            outputStream.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n\n\n\n").getBytes());
//            outputStream.write("\n\n\n\n\n\n".getBytes());
//            outputStream.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n").getBytes());


            // ⭐ SAFE FOOTER PRINT ⭐
            String footerText = (footer.getText() != null) ? footer.getText().toString().trim() : "";
            if (!footerText.isEmpty() && footerHidden.getVisibility() == View.VISIBLE) {
                outputStream.write("------------------------------------------------\n".getBytes());
                outputStream.write((centerText(footerText, 48) + "\n").getBytes());
            }

            outputStream.write("\n\n".getBytes());
            outputStream.flush();

            Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }


    private void printLongText(String text, int maxCharsPerLine) throws IOException {
        while (text.length() > 0) {
            String line = text.length() > maxCharsPerLine ? text.substring(0, maxCharsPerLine) : text;
            outputStream.write((line + "\n").getBytes());
            text = text.length() > maxCharsPerLine ? text.substring(maxCharsPerLine) : "";
        }
    }



    //    step 7
    private void printdata(ReciptAdapter adapter) {

        // ✅ Step 1: Print Company Logo on Sunmi printer
        if (isCheckBoxLogoPrint) {
            Bitmap logoBitmap = getCompanyLogoBitmap();  // Your existing method
            if (logoBitmap != null && !logoBitmap.isRecycled()) {
                sunmiPrintHelper.setAlign(1); // center
                sunmiPrintHelper.printBitmap(logoBitmap, 360); // width: 360 for 3-inch
                sunmiPrintHelper.printText("\n", 22, false, false, null); // spacing after
            }
        }

        if(isCheckBoxKotPrint){
            sunmiPrintHelper.setAlign(1);
            sunmiPrintHelper.printText(resroCom.getText().toString().trim() + "\n", 30, true, false, null);

            sunmiPrintHelper.setAlign(0);
            sunmiPrintHelper.printText(String.format("Bill No.  : %s\n", billNoKot.getText().toString().trim()), 22, false, false, null);
            sunmiPrintHelper.printText(String.format("Date      : %s\n", dateKot.getText().toString().trim()), 22, false, false, null);

            sunmiPrintHelper.setAlign(1);
            sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

            sunmiPrintHelper.setAlign(0);
            sunmiPrintHelper.printText(String.format("%-4s %-14s %4s\n", "S.No", "Name", "Qty"), 22, true, false, null);
            sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

            List<String[]> items = selectedItems;
            for (int i = 0; i < items.size(); i++) {
                String[] product = items.get(i);
                String name = product[0];
                String qty = product[2];
                int serial = i + 1;

                String line = String.format("%-4d %-14s %4s\n",
                        serial,
                        name.length() > 14 ? name.substring(0, 14) : name,
                        qty);

                sunmiPrintHelper.printText(line, 22, false, false, null);
            }

            sunmiPrintHelper.printText("\n\n\n", 22, false, false, null);
        }


        sunmiPrintHelper.setAlign(0);
        String restroNum = restroPhoneNo.getText().toString().trim();
        String restroA = restroAd.getText().toString().trim();
        String restroN = restroName.getText().toString().trim();
        String restroType = restroYpe.getText().toString().trim();
        String orderNo = tvOrderNo.getText().toString().trim();
        String billNo = tvBillNo.getText().toString().trim();
        String tokenNo = tvTokenNo.getText().toString().trim();
        String date = tvDate.getText().toString().trim();
        String GSTnUMBER = gstNo.getText().toString().trim();
        String headerPrint = header.getText().toString().trim();
        String footerPrint = footer.getText().toString().trim();

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText(restroN+"\n", 30, true, false, null);

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText(restroA + "\n", 22, false, false, null); // 👈 Address in new line

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText(restroNum + "\n", 22, false, false, null); // 👈 Phone in new line

//        sunmiPrintHelper.setAlign(1);
//        sunmiPrintHelper.printText(headerPrint + "\n", 22, false, false, null); // 👈 Phone in new line

        // ⭐ SAFE HEADER PRINT ⭐
        if (header.getVisibility() == View.VISIBLE &&
                header.getText() != null &&
                !header.getText().toString().trim().isEmpty()) {

            sunmiPrintHelper.setAlign(1);
            sunmiPrintHelper.printText(header.getText().toString().trim() + "\n", 22, false, false, null);
        }


        if (isGSTChecked){
            sunmiPrintHelper.setAlign(1);
            sunmiPrintHelper.printText(String.format("GSTIN:     \n", GSTnUMBER), 22, false, false, null);
        }

        if(isOrderChecked){
            sunmiPrintHelper.printText(String.format("Order No. :  %s\n", orderNo), 22, false, false, null);
        }

        sunmiPrintHelper.setAlign(0);
        sunmiPrintHelper.printText(String.format("Bill No.  : %s\n", billNo), 22, false, false, null);

        if(isToeknChecked){
            sunmiPrintHelper.printText(String.format("Token No. :  %s\n", tokenNo), 22, false, false, null);
        }

        sunmiPrintHelper.setAlign(0);
        sunmiPrintHelper.printText(String.format("Date       :  %s\n", date), 22, false, false, null);

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText(restroType + "\n", 22, true, false, null); // 👈 Address in new line
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        sunmiPrintHelper.setAlign(0);

        String gstStr = baseAmt.getText().toString().trim();
        String cgsStr = cgst.getText().toString().trim();
        String sgsStr = sgst.getText().toString().trim();
        String amtIncludeGstStr = totalAmtIncludeGST.getText().toString().trim();
        String roundAmtStr = roundedAmt.getText().toString().trim();
        String paymentMode = paymentWay.getText().toString().trim();
        String finalPrice = givenAmt.getText().toString().trim();
        String rupeeInwords = rupeesWord.getText().toString().trim();
        String cashiername = cashierName.getText().toString().trim();
        String mobileNumber = mobileNo.getText().toString().trim();
//        String qrCOde = qrCode.getText().toString().trim();

        double gst = parseDoubleSafe(gstStr);
        double cgs = parseDoubleSafe(cgsStr);
        double sgs = parseDoubleSafe(sgsStr);
       double amtIncludeGst = parseDoubleSafe(amtIncludeGstStr);

        String roundAmtText = roundedAmt.getText().toString().trim().replace(",", "");
        double roundAmt = parseDoubleSafe(roundAmtText);


        sunmiPrintHelper.printText("Description  Qty   Rate   Amount\n", 22, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        double grandTotal = 0;
        List<Map.Entry<Integer, String[]>> itemss = adapter.getSelectedProductsList();
        StringBuilder qrItemBuilder = new StringBuilder(); // QR ke liye compact item list

        for (Map.Entry<Integer, String[]> entry : itemss) {
            String[] productData = entry.getValue();

            String description = productData[0];
            double rate = parseDoubleSafe(productData[1]);
            int qty = (int) Double.parseDouble(productData[2]);
            double amount = rate * qty;
            grandTotal += amount;

            String line = String.format("%-12s %3d %6.2f %7.2f\n",
                    description.length() > 12 ? description.substring(0, 12) : description,
                    qty,
                    rate,
                    amount);

            sunmiPrintHelper.printText(line, 22, false, false, null);
            // Add to QR item list in compact format
            qrItemBuilder.append(description.length() > 10 ? description.substring(0, 10) : description)
                    .append(" x").append(qty).append(", ");

        }

        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText(String.format("Total     :            %.2f\n", grandTotal), 24, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        // GST Section
        sunmiPrintHelper.printText("GST%(Base Amt.)    CGST      SGST\n", 22, false, false, null);
        sunmiPrintHelper.printText(String.format("5%%(%.2f)         %.1f      %.1f\n", gst, cgs, sgs), 22, false, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);


//        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText(String.format("Rounded Amount:           %.2f\n", roundAmt), 22, false, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);


        if(isSettlementChecked){
            sunmiPrintHelper.printText("Settlement Details:\n", 22, false, false, null);
            sunmiPrintHelper.printText(
                    String.format("%-25s %7.1f\n", paymentMode, roundAmt),
                    22, false, false, null
            );

            sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        }


        sunmiPrintHelper.printText(rupeeInwords + "\n", 22, false, false, null);

        sunmiPrintHelper.printText(String.format("Cashier Name:   %s\n", cashiername), 22, false, false, null);


        if(isMobileNoChecked){
            sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
            sunmiPrintHelper.printText(String.format("Mobile No.      %s\n", mobileNumber), 22, true, false, null);
        }


        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
//        sunmiPrintHelper.printText("* Any Reward earned in this Invoice\n", 20, false, false, null);
//        sunmiPrintHelper.printText("  will be credited within 24 hours\n", 20, false, false, null);
        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText("Inclusive of All Taxes\n", 30, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        sunmiPrintHelper.setAlign(1); // center align
        sunmiPrintHelper.printText("THANKS FOR VISITING SHOP\n", 22, true, false, null);
        sunmiPrintHelper.printText("HAVE A NICE DAY\n", 22, true, false, null);
        sunmiPrintHelper.setAlign(1); // center align

//        sunmiPrintHelper.setAlign(1);
//        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
//        sunmiPrintHelper.printText(footerPrint + "\n", 22, false, false, null); // 👈 Phone in new line

        // ⭐ SAFE FOOTER PRINT ⭐
        if (footerHidden.getVisibility() == View.VISIBLE &&
                footer.getText() != null &&
                !footer.getText().toString().trim().isEmpty()) {

            sunmiPrintHelper.setAlign(1);
            sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
            sunmiPrintHelper.printText(footer.getText().toString().trim() + "\n", 22, false, false, null);
        }


        if (isQRChecked) {
            sunmiPrintHelper.setAlign(1); // center align
            sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
            sunmiPrintHelper.printText("Scan below QR to get your bill info\n", 18, true, false, null);
            sunmiPrintHelper.printText("\n", 2, false, false, null);

            String qrData =
                    "Bill No: " + billNo + "\n" +
                            "Date: " + date + "\n" +
                            "Total: ₹" + grandTotal + "\n" +
                            "Payment: " + paymentMode + "\n" +
                            "Cashier: " + cashiername + "\n" +
                            "Mobile: " + mobileNumber + "\n" +
                            "Items: " + qrItemBuilder.toString();

            sunmiPrintHelper.printQr(qrData, 2, 2);
        }


        sunmiPrintHelper.setAlign(1); // center align
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText("Powered By COPIOUS INFOTECH\n", 18, true, false, null);
        sunmiPrintHelper.printText("\n\n\n", 22, false, false, null);
    }



    private String centerText(String text, int width) {
        if (text.length() >= width) return text;
        int leftPadding = (width - text.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < leftPadding; i++) sb.append(" ");
        sb.append(text);
        return sb.toString();
    }


    private void syncPaidOrdersDirectly() {

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SessionManager sessionManager = new SessionManager(this);
        String userId = sessionManager.getUserId();

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        outletId = prefs.getString(KEY_OUTLET_ID, "");
        String gstType = prefs.getString(KEY_USER_GST_TYPE, "none");  // "item_wise" | "overall" | "none"
        String gstRateStr = prefs.getString(KEY_USER_GST_RATE, "0.0");

        double gstRate = 0.0;
        try {
            gstRate = Double.parseDouble(gstRateStr);
        } catch (NumberFormatException e) {
            gstRate = 0.0;
        }

        Log.d("SYNC_ORDERS", "OUTLET_ID: " + outletId + " | GST_TYPE: " + gstType + " | GST_RATE: " + gstRate);

        List<Order> paidOrders = dbHelper.getPaidOrdersFromDatabase();
        Log.d("SYNC_ORDERS", "Total Paid Orders before sync: " + paidOrders.size());

        if (paidOrders.isEmpty()) {
            Log.e("SYNC_ERROR", "No paid orders found in the database!");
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
            String formattedNo = order.getOrderNo().replaceAll("\\D+", "");
            OrderDetailSync apiOrder = new OrderDetailSync(
                    formattedNo,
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
            double baseAmount = order.getTotalAmountWithoutGST(); // ✅ DB se lo, koi formula nahi

            // 🧾 Debug log: confirm what DB returned
            Log.d("DB_BASE_AMT_CHECK", "📦 Product: " + order.getProduct() +
                    " | ProductID: " + order.getProductID() +
                    " | Qty: " + order.getQuantity() +
                    " | Rate: ₹" + order.getRate() +
                    " | Base_Amount_From_DB: ₹" + baseAmount
            );

            // ✅ productFinalAmount by default = productTotalAmount
            double productFinalAmount = productTotalAmount;

            // ✅ GST type handling (affects ONLY finalAmt, not baseAmount)
            switch (gstType.toLowerCase()) {
                case "item_wise":
                    // item-wise GST → baseAmount as-is from DB ✅
                    Log.d("GST_TYPE_LOG", "🧾 ITEM_WISE GST: Base from DB | Product: " + order.getProduct());
                    break;

                case "overall":
                    // overall GST → add GST dynamically in productFinalAmount only ✅
                    double gstValue = (productTotalAmount * gstRate) / 100;
                    productFinalAmount = productTotalAmount + gstValue;
                    productFinalAmount = Math.round(productFinalAmount * 100.0) / 100.0;

                    Log.d("GST_TYPE_LOG", "🧾 OVERALL GST: Product=" + order.getProduct()
                            + " | Rate=" + order.getRate()
                            + " | Qty=" + order.getQuantity()
                            + " | GST%=" + gstRate
                            + " | Added GST ₹=" + gstValue
                            + " | Final Amt ₹=" + productFinalAmount);
                    break;

                case "none":
                default:
                    // none → behave like item_wise (base from DB, no GST calc)
                    Log.d("GST_TYPE_LOG", "🧾 NONE GST: Base from DB | Product: " + order.getProduct());
                    break;
            }

            // ✅ Log breakdown cleanly
            Log.d("SYNC_LOG", "\n==================== PRODUCT SYNC ====================");
            Log.d("SYNC_LOG", "Order No      : " + order.getOrderNo());
            Log.d("SYNC_LOG", "Product Name  : " + order.getProduct());
            Log.d("SYNC_LOG", "Rate (₹)      : " + order.getRate());
            Log.d("SYNC_LOG", "Quantity      : " + order.getQuantity());
            Log.d("SYNC_LOG", "Total (MRP)   : ₹" + productTotalAmount);
            Log.d("SYNC_LOG", "Base Amount ₹ : " + baseAmount);
            Log.d("SYNC_LOG", "Final Amount ₹: " + productFinalAmount);
            Log.d("SYNC_LOG", "GST Type      : " + gstType);
            Log.d("SYNC_LOG", "======================================================\n");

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

        Gson gsonPretty = new GsonBuilder().setPrettyPrinting().create();
        Log.d("SYNC_REQUEST_PRETTY", gsonPretty.toJson(orderRequest));

        // ✅ API Call
        ApiInterface apiInterface = RetrofitClient.getApiService();
        Call<ResponseBody> call = apiInterface.syncOrders(orderRequest);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                     Log.d("API_SUCCESS", "Orders synced successfully!");
                    for (Order order : paidOrders) {
                        dbHelper.updateOrderSyncStatus(order.getOrderNo());
                    }
                    List<Order> remainingOrders = dbHelper.getPaidOrdersFromDatabase();
                    Log.d("SYNC_ORDERS", "Remaining Paid Orders after sync: " + remainingOrders.size());
                } else {
                    try {
                        Log.e("API_ERROR_BODY", "Error Response: " + response.errorBody().string());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_ERROR", "Failed to sync orders: " + t.getMessage());
            }
        });
    }



    // ✅ Helper function
    private double parseDoubleSafe(String value) {
        try {
            value = value.replace("₹", "").trim(); // in case currency symbol ho
            return Double.parseDouble(value);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }



    private double roundOffAmount(double amount) {
        return Math.round(amount);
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
        String[] units = {
                "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
                "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
        };

        String[] tens = {
                "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
        };

        if (num < 20) {
            return units[num];
        } else if (num < 100) {
            return tens[num / 10] + (num % 10 == 0 ? "" : " " + units[num % 10]);
        } else if (num < 1000) {
            return units[num / 100] + " Hundred" + (num % 100 == 0 ? "" : " " + numberToWords(num % 100));
        } else if (num < 100000) {
            return numberToWords(num / 1000) + " Thousand" + (num % 1000 == 0 ? "" : " " + numberToWords(num % 1000));
        } else if (num < 10000000) {
            return numberToWords(num / 100000) + " Lakh" + (num % 100000 == 0 ? "" : " " + numberToWords(num % 100000));
        } else {
            return numberToWords(num / 10000000) + " Crore" + (num % 10000000 == 0 ? "" : " " + numberToWords(num % 10000000));
        }
    }



    private String calculateTotalAmount(Map<Integer, String[]> selectedProducts) {
        double sum = 0.0;

        for (String[] productDetails : selectedProducts.values()) {
            try {
                double qty = Double.parseDouble(productDetails[2]);

                double pricePerItem;
                if (productDetails.length > 3) {
                    // ✅ Prefer productData[3] (actual unit price from btnSave)
                    pricePerItem = Double.parseDouble(productDetails[3]);
                } else {
                    // Fallback to productData[1] if unit price is not available
                    pricePerItem = Double.parseDouble(productDetails[1]);
                }

                sum += pricePerItem * qty;

            } catch (NumberFormatException e) {
                Log.e("CALCULATION_ERROR", "Invalid product details: " + e.getMessage());
            }
        }

        return String.format(Locale.US, "%.2f", sum);
    }



    // 🔥 Instead of matching by productName
    private String getCategoryNameFromProductId(int productId) {
        Integer categoryId = productIdToCategoryId.get(productId);
        if (categoryId != null) {
            String categoryName = categoryMap.get(categoryId);
            if (categoryName != null) {
                Log.d("CATEGORY_MATCH", "ProductID: " + productId + " | Category: " + categoryName);
                return categoryName;
            } else {
                Log.e("CATEGORY_MATCH_FAIL", "CategoryId " + categoryId + " not found in categoryMap");
            }
        } else {
            Log.e("CATEGORY_MATCH_FAIL", "No categoryId found for productId: " + productId);
        }
        return "Unknown";
    }





    private void saveOrderToDatabase(String paymentStatus,
                                     String orderNo,
                                     String billNo,
                                     String tokenNo,
                                     String date,
                                     int syncStatus,
                                     String customerName,
                                     String address,
                                     String email,
                                     String birthday,
                                     String anniversary,
                                     String notes,
                                     int userId,
                                     int userParentId,
                                     String userName,
                                     int outletID,
                                     Map<Integer, String[]> selectedProducts) {

        boolean isSuccess = true;

        String mobile = mobileNo.getText().toString();
        String payment = paymentWay.getText().toString();
        double totalAmount = Double.parseDouble(totalPrice.replace("₹", "").replace(",", "").trim());
        String cashier = cashierName.getText().toString();
        String rupeeINWORDS = rupeesWord.getText().toString();
        double amtIncludGST = Double.parseDouble(totalAmtIncludeGST.getText().toString().replace("₹", "").replace(",", "").trim());
        double finalAmt = Double.parseDouble(roundedAmt.getText().toString().replace("₹", "").replace(",", "").trim());
        double settleAmt = Double.parseDouble(givenAmt.getText().toString().replace("₹", "").replace(",", "").trim());

        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
            int productId = entry.getKey();
            String[] productDetails = entry.getValue();

            try {
                String productName = productDetails[0];
                double totalPrice = Double.parseDouble(productDetails[1]);
                double qtyDouble = Double.parseDouble(productDetails[2]);
                double baseAmount = productDetails.length > 4 ? Double.parseDouble(productDetails[4]) : 0.0; // ✅ Base price from map

                double rate = 0.0;
                if (qtyDouble != 0) {
                    rate = totalPrice / qtyDouble;
                    rate = Math.round(rate * 100.0) / 100.0;
                }

                // ✅ Calculate base total (BaseAmount × Qty)
                double totalBaseAmount = baseAmount * qtyDouble;
                totalBaseAmount = Math.round(totalBaseAmount * 100.0) / 100.0;

                // ✅ Log details for verification
                Log.d("ORDER_INSERT_LOG",
                        "\n🧾 Saving Product Details:" +
                                "\n---------------------------------------------" +
                                "\nProduct ID           : " + productId +
                                "\nProduct Name         : " + productName +
                                "\nQuantity (Qty)       : " + qtyDouble +
                                "\nTotal Price (₹)      : " + String.format(Locale.US, "%.2f", totalPrice) +
                                "\nRate per Unit (₹)    : " + String.format(Locale.US, "%.2f", rate) +
                                "\nBase Amount (₹)      : " + String.format(Locale.US, "%.2f", baseAmount) +
                                "\nCalculated Base × Qty : " + String.format(Locale.US, "%.2f", totalBaseAmount) +
                                "\n---------------------------------------------");

                // ✅ Get category name dynamically
                String categoryName = getCategoryNameFromProductId(productId);

                // ✅ Insert into database
                boolean inserted = databaseHelper.insertOrder(
                        orderNo,
                        billNo,
                        tokenNo,
                        "INV" + System.currentTimeMillis(),
                        productName,
                        qtyDouble,
                        rate,
                        totalBaseAmount,  // 👈 base total amount ja rahi hai
                        mobile,
                        payment,
                        paymentStatus,
                        cashier,
                        rupeeINWORDS,
                        amtIncludGST,
                        finalAmt,
                        settleAmt,
                        syncStatus,
                        customerName,
                        userId,
                        userParentId,
                        userName,
                        categoryName,
                        outletID,
                        productId,
                        address,
                        email,
                        birthday,
                        anniversary,
                        notes

                );

                if (!inserted) {
                    isSuccess = false;
                    Log.e("DATABASE_ERROR", "❌ Insert failed for product: " + productName);
                }

            } catch (NumberFormatException e) {
                Log.e("DATABASE_ERROR", "❌ NumberFormatException while inserting product: " + e.getMessage());
                isSuccess = false;
            }
        }

        // ✅ Final status log
        if (!isSuccess) {
            Toast.makeText(this, "⚠️ Failed to store order! Check logs.", Toast.LENGTH_SHORT).show();
            Log.e("ORDER_INSERT_LOG", "❌ Some products failed to insert in database!");
        } else {
//            Toast.makeText(this, "✅ Order saved successfully!", Toast.LENGTH_SHORT).show();
            Log.d("ORDER_INSERT_LOG", "✅ All selected products inserted successfully into database!");
        }
    }



    // --- Modify generateFormattedCode method ---
    private synchronized String generateFormattedCode(boolean shouldCommit) {

        SharedPreferences preferences = getSharedPreferences("TicketPrefs", MODE_PRIVATE);
        int lastSerial = preferences.getInt("LAST_SERIAL", 0);

        SimpleDateFormat sdf = new SimpleDateFormat("yyMMdd", Locale.getDefault());
        String todayStr = sdf.format(new Date());

        String lastDate = preferences.getString("LAST_DATE", "");

        if (!todayStr.equals(lastDate)) {
            lastSerial = 0;
        }

        int newSerial = lastSerial + 1;
        String formattedSerial = String.format("%06d", newSerial);

        String deviceSerialNumber = getDeviceSerialNumber();
        if (deviceSerialNumber == null) {
            deviceSerialNumber = "000";
        }

        String devicePart = deviceSerialNumber.length() >= 3
                ? deviceSerialNumber.substring(deviceSerialNumber.length() - 3)
                : deviceSerialNumber;

        if (shouldCommit) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.putInt("LAST_SERIAL", newSerial);
            editor.putString("LAST_DATE", todayStr);
            editor.commit();   // commit better for serial system
        }

        return devicePart + todayStr + formattedSerial;
    }

    /*private synchronized String generateFormattedCode() {

        SharedPreferences preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // 🔹 Get today date
        String todayStr = new SimpleDateFormat("yyMMdd", Locale.getDefault())
                .format(new Date());

        String lastDate = preferences.getString(KEY_LAST_DATE, "");
        int lastSerial = preferences.getInt(KEY_LAST_SERIAL, 0);

        // 🔹 Reset serial if new day
        if (!todayStr.equals(lastDate)) {
            lastSerial = 0;
        }

        int newSerial = lastSerial + 1;

        // 🔹 Format serial to 6 digits
        String formattedSerial = String.format(Locale.getDefault(), "%06d", newSerial);

        // 🔹 Get device serial safely
        String deviceSerialNumber = getDeviceSerialNumber();
        if (deviceSerialNumber == null || deviceSerialNumber.isEmpty()) {
            deviceSerialNumber = "000";
        }

        String devicePart = deviceSerialNumber.length() >= 3
                ? deviceSerialNumber.substring(deviceSerialNumber.length() - 3)
                : String.format("%03d", Integer.parseInt(deviceSerialNumber));

        // 🔹 Save immediately (important for billing system)
        preferences.edit()
                .putInt(KEY_LAST_SERIAL, newSerial)
                .putString(KEY_LAST_DATE, todayStr)
                .commit();   // 🔥 commit used intentionally

        return devicePart + todayStr + formattedSerial;
    }*/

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



    private void showQrOnCustomerDisplay(String qrDataText) {
        if (printerService == null) {
            Log.d("PrinterService", "❌ Printer service not connected");
            return;
        }

        try {
            // Generate QR Code
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    qrDataText,
                    BarcodeFormat.QR_CODE,
                    240, 240, null);

            Bitmap bitmap = Bitmap.createBitmap(240, 240, Bitmap.Config.ARGB_8888);
            for (int x = 0; x < 240; x++) {
                for (int y = 0; y < 240; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }

            Log.d("QR_DEBUG", "Bitmap width: " + bitmap.getWidth() + ", height: " + bitmap.getHeight());

            int result = printerService.showLcdBitmap(bitmap);

            Log.e("QR_DEBUG", "ShowLcdBitmap result: " + result);

            if (result == 0) {
                Toast.makeText(this, "✅ QR shown on LCD", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "❌ Failed to show QR (code: " + result + ")", Toast.LENGTH_SHORT).show();
            }

        } catch (WriterException | RemoteException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error showing QR on LCD: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }



    //For showing QR on front LED
    private void showQrOnFrontLed(String qrContent) {
        // Create a local reference to avoid race conditions
        final IPrinterService localPrinterService = printerService;

        if (localPrinterService == null) {
            Log.e("PrinterService", "❌ Printer service not connected");
          /*  runOnUiThread(() -> Toast.makeText(ReciptActivity.this,
                    "Printer service not available", Toast.LENGTH_SHORT).show());
*/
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
                    runOnUiThread(() -> Toast.makeText(ReciptActivity.this,
                            "Printer service disconnected", Toast.LENGTH_SHORT).show());
                    return;
                }

                // 1. First initialize the LCD
                int initResult = localPrinterService.configLcd(0);
                Log.d("QR_DEBUG", "LCD initialization result: " + initResult);

                if (initResult != 0) {
                    Log.e("LCD_ERROR", "Failed to initialize LCD: " + initResult);
                    runOnUiThread(() ->     Log.e("LCD_ERROR", "Failed to initialize LCD: " + initResult));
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
                    runOnUiThread(() -> Toast.makeText(ReciptActivity.this,
                            "QR generation failed", Toast.LENGTH_SHORT).show());
                    return;
                }

                // 3. Display on LCD with final null check
                if (localPrinterService == null) {
                    Log.e("PRINTER_SERVICE", "Service became null before showLcdBitmap");
                    runOnUiThread(() -> Toast.makeText(ReciptActivity.this,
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
                        Toast.makeText(ReciptActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (RemoteException e) {
                Log.e("PRINTER_SERVICE", "RemoteException: Printer service communication failed", e);
                runOnUiThread(() -> {
                    printerService = null; // Reset service reference
                    Toast.makeText(ReciptActivity.this,
                            "Printer service disconnected during operation", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                Log.e("QR_DISPLAY", "Unexpected error: " + e.getMessage(), e);
                runOnUiThread(() -> Toast.makeText(ReciptActivity.this,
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


    private void saveSelectedTableInfo() {
        SharedPreferences prefs = getSharedPreferences("TableSelection", MODE_PRIVATE);
        String tableId = prefs.getString("SELECTED_TABLE_ID", "");
        String tableName = prefs.getString("SELECTED_TABLE_NAME", "");

        if (tableId != "") {
            SharedPreferences.Editor editor = prefs.edit();

            editor.putBoolean("TABLE_SELECTED_" + tableId, true);
            editor.putString("SELECTED_TABLE_ID", tableId);
            editor.putString("SELECTED_TABLE_NAME", tableName);
            editor.putString("TABLE_NAME_" + tableId, tableName);

            editor.putString("ORDER_NO_" + tableId, tvOrderNo.getText().toString().trim());
            editor.putString("ROUNDED_AMT_" + tableId, roundedAmt.getText().toString().trim());

            long startTimeMillis = System.currentTimeMillis();
            editor.putLong("TABLE_START_TIME_" + tableId, startTimeMillis);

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
                String baseKey = "TABLE_" + tableId + "_PRODUCT_" + productId;

                editor.putString(baseKey + "_NAME", productName);
                editor.putString(baseKey + "_PRICE", totalPrice); // total price
                editor.putString(baseKey + "_QTY", qty);
                editor.putString(baseKey + "_RATE", String.valueOf(rate)); // ✅ rate/unit save

                Log.d("TABLE_SELECTION_RECIPT",
                        "✅ Product saved for Table " + tableId +
                                ": ID=" + productId +
                                ", Name=" + productName +
                                ", Price=" + totalPrice +
                                ", Qty=" + qty +
                                ", Rate=" + rate);
            }

            editor.apply();
            Log.d("TABLE_SELECTION_RECIPT",
                    "Selected Table saved: ID=" + tableId +
                            ", Name=" + tableName +
                            ", OrderNo=" + tvOrderNo.getText().toString().trim() +
                            ", RoundedAmt=" + roundedAmt.getText().toString().trim() +
                            ", StartTime=" + startTimeMillis);
        } else {
            Log.d("TABLE_SELECTION_RECIPT", "No selected table found to save.");
        }
    }


    private void printDirectlyForTable() {
        print.setEnabled(false);

        // 👇 Get outletId from SharedPreferences
        SharedPreferences prefss = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String outletId = prefss.getString(KEY_OUTLET_ID, "");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 102);
                print.setEnabled(true);
                return;
            }
        }

        // Check printer type from saved settings
        SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        selectedSize = preferences.getString("printerSize", "2inch");
        printerType = preferences.getString("printerType", "bluetooth");

        if (printerType.equals("bluetooth") && (!isPrinterConnected || outputStream == null)) {
            connectToInnerPrinter();
            //Toast.makeText(this, "Printer is initializing... Please try again in 2 seconds.", Toast.LENGTH_SHORT).show();
            print.setEnabled(true);
            return;
        }

        // ✅ Generate final order numbers
        String finalConfirmedCode = generateFormattedCode(true);
       // String finalConfirmedCode = generateFormattedCode();
        orderNo = finalConfirmedCode;
        billNo = finalConfirmedCode;
        tokenNo = finalConfirmedCode;
        tvOrderNo.setText(orderNo);
        tvBillNo.setText(billNo);
        tvTokenNo.setText(tokenNo);

        // ✅ Update order no in table preferences
        int tableId = getIntent().getIntExtra("SELECTED_TABLE_ID", -1);
        if (tableId != -1) {
            SharedPreferences tablePrefs = getSharedPreferences("TableSelection", MODE_PRIVATE);
            tablePrefs.edit().putString("ORDER_NO_" + tableId, orderNo).apply();
        }




        // ✅ Save order to database as "Paid"
        String customerName = "N/A";
        try {
            if (CheckoutActivity.name != null && CheckoutActivity.name.getText() != null) {
                customerName = CheckoutActivity.name.getText().toString().trim();
                if (customerName.isEmpty()) customerName = "N/A";
            }
        } catch (Exception e) {
            e.printStackTrace();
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

        // ✅ Parse IDs safely
        SessionManager sessionManager = new SessionManager(this);
        String userId = sessionManager.getUserId();
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String parentId = prefs.getString(KEY_PARENT_ID, "");
        String cashier = prefs.getString(KEY_USER_NAME, "N/A");

        int safeUserId = 0;
        int safeParentId = 0;
        try {
            safeUserId = Integer.parseInt(userId);
            safeParentId = Integer.parseInt(parentId);
        } catch (NumberFormatException e) {
            Log.e("SAFE_PARSE", "Invalid IDs");
        }

        // ✅ Get selected products from intent
        Map<Integer, String[]> tableProducts = (Map<Integer, String[]>) getIntent().getSerializableExtra("selectedProducts");
        if (tableProducts != null) {
            saveOrderToDatabase("Paid", orderNo, billNo, tokenNo, date, 0, customerName, customerAddress,customerEmail,
                    customerBirthDate, customerAnniversary, customerNotes, safeUserId, safeParentId, cashier, Integer.parseInt(outletId), tableProducts);
        }

        // ✅ Print logic based on printer type
        if (printerType.equals("bluetooth")) {
            if (selectedSize.equals("2inch")) {
                printTestReceipt();
            } else if (selectedSize.equals("3inch")) {
                printTestReceiptThreeInch();
            }
        } else if (printerType.equals("usb")) {
            findUsbPrinterAndRequestPermission();
        } else if (printerType.equals("sunmi")) {
            printdata(reciptAdapter);
        }

        // ✅ Sync and cleanup
        syncPaidOrdersDirectly();
        sendStockOutToServer(safeUserId);

        // ✅ Navigate back
        Intent intentT = new Intent(ReciptActivity.this, StartOrderActivity.class);
        intentT.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        intentT.putExtra("CLEAR_CART", true);
        startActivity(intentT);
        finish();
        boolean tableStatus = getIntent().getBooleanExtra("tableStatus", false);
        if (tableStatus){
            removeTable();
            SharedPreferences prefs1 = getSharedPreferences("TableSelection", MODE_PRIVATE);
            clearTableProducts(tableId, prefs1);  // Table 5 clear
            selectedProducts.clear();
            reciptAdapter.notifyDataSetChanged();
            selectedProductList.clear();
            sharedPer.setBoolean("tableBookingFirst", false);

        }else {
            Log.d("TAG", "onCreate: this is remove table");
        }
//        Toast.makeText(this, "Table bill printed successfully!", Toast.LENGTH_SHORT).show();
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

    private String generateQRData() {
        StringBuilder qrData = new StringBuilder();

        // Basic bill information
        qrData.append("BILL DETAILS\n");
        qrData.append("Restaurant: ").append(restroName.getText().toString().trim()).append("\n");
        qrData.append("Bill No: ").append(tvBillNo.getText().toString().trim()).append("\n");
        qrData.append("Order No: ").append(tvOrderNo.getText().toString().trim()).append("\n");
        qrData.append("Date: ").append(tvDate.getText().toString().trim()).append("\n");
        qrData.append("Total Amount: ").append(totalAmt.getText().toString().trim()).append("\n");
        qrData.append("Payment Mode: ").append(paymentWay.getText().toString().trim()).append("\n");
        qrData.append("Cashier: ").append(cashierName.getText().toString().trim()).append("\n");

        // Add items
        qrData.append("\nITEMS:\n");
        for (Map.Entry<Integer, String[]> entry : reciptAdapter.getSelectedProductsList()) {
            String[] productData = entry.getValue();
            String name = productData[0];
            double qty = Double.parseDouble(productData[2]);
            double rate = (productData.length > 3) ? parseDoubleSafe(productData[3]) : parseDoubleSafe(productData[1]);
            double amount = rate * qty;

            qrData.append(String.format("%s x%.2f = ₹%.2f\n",
                    name.length() > 15 ? name.substring(0, 15) : name, qty, amount));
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

    private void showImageOnPSFDisplay() {
        if (printerService == null) {
            Log.e("PSF_DISPLAY", "Printer service not ready");
            return;
        }

        try {
            // Load original image
            Bitmap image = BitmapFactory.decodeResource(getResources(), R.drawable.acurestroimg);

            // LCD fixed size: 128x64
            Bitmap scaled = Bitmap.createScaledBitmap(image, 240, 220, false);

            // Convert to black/white (LCD requires BW)
            Bitmap bwImage = convertToBW(scaled);

            int result = printerService.showLcdBitmap(bwImage);

            Log.d("PSF_DISPLAY", "showLcdBitmap 128x64 RESULT = " + result);

        } catch (Exception e) {
            Log.e("PSF_DISPLAY", "Failed: " + e.getMessage());
        }
    }

    private Bitmap convertToBW(Bitmap bmp) {
        Bitmap bw = Bitmap.createBitmap(bmp.getWidth(), bmp.getHeight(), Bitmap.Config.ARGB_8888);

        for (int x = 0; x < bmp.getWidth(); x++) {
            for (int y = 0; y < bmp.getHeight(); y++) {
                int pixel = bmp.getPixel(x, y);
                int r = (pixel >> 16) & 0xFF;
                int g = (pixel >> 8) & 0xFF;
                int b = pixel & 0xFF;

                int gray = (r + g + b) / 3;
                int color = gray < 128 ? 0xFF000000 : 0xFFFFFFFF;

                bw.setPixel(x, y, color);
            }
        }
        return bw;
    }

    public List<History> fetchHistoryList(Context context) {

        SharedPreferences prefs = context.getSharedPreferences("MY_PREFS", MODE_PRIVATE);

        String json = prefs.getString("HISTORY_LIST", null);

        if (json == null) return new ArrayList<>();

        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<History>>() {}.getType();

        return gson.fromJson(json, type);
    }
    private Map<Integer, String[]> convertToMap(List<History> list) {
        Map<Integer, String[]> map = new HashMap<>();

        for (int i = 0; i < list.size(); i++) {
            History h = list.get(i);

            map.put(i, new String[]{
                    h.getHistoryProduct(),
                    String.valueOf(h.getHistoryQuantity()),
                    String.valueOf(h.getHistoryRate()),
                    String.valueOf(h.getHistoryTotalAmountWithoutGST())
            });
        }
        return map;
    }
/*    private HashMap<Integer, String[]> sanitizeSelectedProducts(
            HashMap<Integer, String[]> originalMap) {

        HashMap<Integer, String[]> cleanMap = new HashMap<>();

        for (Map.Entry<Integer, String[]> entry : originalMap.entrySet()) {

            String[] data = entry.getValue();

            if (data == null || data.length < 4) continue;

            String name0 = data[0];
            String name1 = data[1];

            // 🔑 अगर index 0 numeric है → index 1 को name मानो
            if (name0 == null || name0.trim().isEmpty() || name0.matches("\\d+")) {
                data[0] = name1;
            }

            cleanMap.put(entry.getKey(), data);
        }

        return cleanMap;
    }*/
    private HashMap<Integer, String[]> sanitizeSelectedProducts(
            HashMap<Integer, String[]> originalMap) {
        HashMap<Integer, String[]> cleanMap = new HashMap<>();
        for (Map.Entry<Integer, String[]> entry : originalMap.entrySet()) {

            int productId = entry.getKey();
            String[] data = entry.getValue();
            if (data == null || data.length < 4) continue;
            String name = data[0];

            // ❗ agar name numeric / empty hai to skip
            if (name == null || name.trim().isEmpty() || name.matches("\\d+")) {
                continue;
            }
            cleanMap.put(productId, data);}
        return cleanMap;
    }


    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private BluetoothSocket createSocket(BluetoothDevice device) throws Exception {

        try {
            return device.createRfcommSocketToServiceRecord(
                    UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
            );
        } catch (Exception e) {
            // fallback
            return (BluetoothSocket) device.getClass()
                    .getMethod("createRfcommSocket", int.class)
                    .invoke(device, 1);
        }
    }

    private void clearGlobalOrderData() {
        // Clear global adapter variables
        RecentOrdersAdapter.orderNumberGloble = "";
        RecentOrdersAdapter.billNumberGloble = "";
        RecentOrdersAdapter.tokenNumberGloble = "";
        RecentOrdersAdapter.qrGloble = "";
        RecentOrdersAdapter.type = "";

        // Clear intent status
        status = "";

        // Clear any pending flags
        pendingHistoryStatus = false;
        finalOrderId = "";

        // Reset temp prefs
        SharedPreferences tempPrefs = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
        SharedPreferences.Editor editor = tempPrefs.edit();
        editor.putBoolean(KEY_TEMP_USED, false);
        editor.remove(KEY_TEMP_CODE);
        editor.apply();

        Log.d("ORDER_CLEAR", "✅ Global order data cleared after pending completion");
    }


   /* private void printiDetails() {
        // Early exit for table print flow
        if (isFromTablePrint) {
            printDirectlyForTable();
            return;
        }

        try {
            // Handle table booking logic
            handleTableBooking();

            // Retrieve outlet ID with safety
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String outletId = prefs.getString(KEY_OUTLET_ID, "");
            if (outletId.isEmpty()) {
                Log.e("PREFS_PRODUCT", "OUTLET_ID is empty or not found in SharedPreferences");
                Toast.makeText(this, "Outlet ID not found. Please check settings.", Toast.LENGTH_SHORT).show();
                return;
            }
            Log.d("PREFS_PRODUCT", "OUTLET_ID: " + outletId);

            // Check permissions
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 102);
                    return;
                }
            }

            // Prepare printer settings
            SharedPreferences printerPrefs = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
            String selectedSize = printerPrefs.getString("printerSize", "2inch");
            String printerType = printerPrefs.getString("printerType", "bluetooth");

            // Handle Bluetooth connection
            if (printerType.equals("bluetooth") && (!isPrinterConnected || outputStream == null)) {
                connectToInnerPrinter();
                Toast.makeText(this, "Printer is initializing... Please try again in 2 seconds.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Generate codes if not pending
            if (!Objects.equals(RecentOrdersAdapter.type, "Pending")) {
                if (status.equals("Pending")) {
                    Log.d("TAG", "Handling pending order from history");
                } else {
                    String finalConfirmedCode = generateFormattedCode(true);
                    orderNo = finalConfirmedCode;
                    billNo = finalConfirmedCode;
                    tokenNo = finalConfirmedCode;
                    tvOrderNo.setText(orderNo);
                    tvBillNo.setText(billNo);
                    tvTokenNo.setText(tokenNo);

                    SharedPreferences tempPrefs = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
                    SharedPreferences.Editor ed = tempPrefs.edit();
                    ed.putBoolean(KEY_TEMP_USED, true);
                    ed.apply();
                }
            }

            // Extract customer details safely
            String customerName = extractCustomerDetail(() -> CheckoutActivity.name != null ? CheckoutActivity.name.getText().toString().trim() : null, "N/A");
            String customerAddress = extractCustomerDetail(() -> CheckoutActivity.addressBox != null ? CheckoutActivity.addressBox.getText().toString().trim() : null, "N/A");
            String customerEmail = extractCustomerDetail(() -> CheckoutActivity.email != null ? CheckoutActivity.email.getText().toString().trim() : null, "N/A");
            String customerBirthDate = extractCustomerDetail(() -> CheckoutActivity.birthDate != null ? CheckoutActivity.birthDate.getText().toString().trim() : null, "N/A");
            String customerNotes = extractCustomerDetail(() -> CheckoutActivity.note != null ? CheckoutActivity.note.getText().toString().trim() : null, "N/A");
            String customerAnniversary = extractCustomerDetail(() -> CheckoutActivity.anniversaryDate != null ? CheckoutActivity.anniversaryDate.getText().toString().trim() : null, "N/A");

            // Parse IDs safely
            int safeUserId = parseIdSafely(userId, "userId");
            int safeParentId = parseIdSafely(parentId, "parentId");

            // Save/update order data
            saveOrderData(orderNo, billNo, tokenNo, date, customerName, customerAddress, customerEmail, customerBirthDate, customerAnniversary, customerNotes, safeUserId, safeParentId, cashier, Integer.parseInt(outletId), (List<?>) selectedProducts);

            // Navigate back
            navigateToStartOrder();

            // Perform printing
            performPrinting(printerType, selectedSize);

            // Sync and send stock
            syncPaidOrdersDirectly();
            sendStockOutToServer(Integer.parseInt(userId));

        } catch (Exception e) {
            e.printStackTrace();
            Log.e("PRINT_DETAILS_ERROR", "Error in printiDetails: " + e.getMessage(), e);
            Toast.makeText(this, "An error occurred: " + e.getMessage() + ". Please try again.", Toast.LENGTH_LONG).show();
            // Optional: Reset UI state or prompt user
        }
    }*/

    // Helper method for table booking
    private void handleTableBooking() {
        SharedPreferences pref = getSharedPreferences("TableSelection", MODE_PRIVATE);
        boolean isFromNewTable = pref.getBoolean("FROM_NEW_TABLE", false);
        boolean isFromAddItemsNewTable = pref.getBoolean("FROM_ADD_ITEMS_NEW_TABLE", false);

        Log.d("TABLE_FLOW_CHECK", "FROM_NEW_TABLE=" + isFromNewTable + ", FROM_ADD_ITEMS_NEW_TABLE=" + isFromAddItemsNewTable + ", selectedTableId=" + selectedTableId + ", selectedTableName=" + selectedTableName);

        if (isFromNewTable || isFromAddItemsNewTable) {
            if (!selectedTableId.isEmpty()) {
                assignTableToServer(selectedTableId, roundedAmt.getText().toString().replace("₹", "").trim());
            }
            Toast.makeText(this, "Table booked successfully!", Toast.LENGTH_SHORT).show();

            // Reset flags
            pref.edit().putBoolean("FROM_NEW_TABLE", false).putBoolean("FROM_ADD_ITEMS_NEW_TABLE", false).apply();

            // Save table info
            saveSelectedTableInfo();

            // Navigate back
            Intent intent = new Intent(ReciptActivity.this, StartOrderActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.putExtra("CLEAR_CART", true);
            startActivity(intent);
            finish();

            Log.d("TABLE_BOOK", "Table booked with Order No: " + orderNo);
            return;
        }

        // Save table selection if applicable
        if (!selectedTableId.isEmpty()) {
            SharedPreferences prefTable = getSharedPreferences("TableSelection", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefTable.edit();
            editor.putBoolean("TABLE_SELECTED_" + selectedTableId, true);
            editor.putString("SELECTED_TABLE_ID", selectedTableId);
            editor.putString("SELECTED_TABLE_NAME", selectedTableName);
            editor.apply();
            Log.d("TABLE_SELECTION_RECIPT", "Table booked on print: ID=" + selectedTableId + ", Name=" + selectedTableName);
        }
    }

    // Helper method to extract customer details safely
    private String extractCustomerDetail(Supplier<String> supplier, String defaultValue) {
        try {
            String value = supplier.get();
            return (value != null && !value.isEmpty()) ? value : defaultValue;
        } catch (Exception e) {
            e.printStackTrace();
            return defaultValue;
        }
    }

    // Helper method to parse IDs safely
    private int parseIdSafely(String id, String label) {
        try {
            return Integer.parseInt(id);
        } catch (NumberFormatException e) {
            Log.e("SAFE_PARSE", "Invalid " + label + ": " + id);
            return -1;
        }
    }

    // Helper method for saving order data
    private void saveOrderData(String orderNo, String billNo, String tokenNo, String date, String customerName, String customerAddress, String customerEmail, String customerBirthDate, String customerAnniversary, String customerNotes, int safeUserId, int safeParentId, String cashier, int outletId, List<?> selectedProducts) {
        databaseHelper = new DatabaseHelper(this);
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        try {
            if (Objects.equals(RecentOrdersAdapter.type, "Pending") || status.equals("Pending")) {
                if (status.equals("Pending")) {
                    Log.d("TAG", "Updating status in history");
                    databaseHelper.updateOrderStatus1(orderNo, "Paid");
                } else {
                    db.delete("AcuRestro", "order_no=? AND payment_status=?", new String[]{orderNo, "Pending"});
                }
                Log.d("PENDING_FIX", "Deleted old pending rows for " + orderNo);
            }

            // Save order
            saveOrderToDatabase("Paid", orderNo, billNo, tokenNo, date, 0, customerName, customerAddress, customerEmail, customerBirthDate, customerAnniversary, customerNotes, safeUserId, safeParentId, cashier, outletId, (Map<Integer, String[]>) selectedProducts);
            Log.d("PENDING_FIX", "Order saved/updated for " + orderNo);

        } catch (Exception e) {
            Log.e("DB_SAVE_ERROR", "Error saving order: " + e.getMessage(), e);
            Toast.makeText(this, "Failed to save order data.", Toast.LENGTH_SHORT).show();
        } finally {
            db.close();
        }
    }

    // Helper method for navigation
    private void navigateToStartOrder() {
        Intent intentT = new Intent(ReciptActivity.this, StartOrderActivity.class);
        intentT.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        intentT.putExtra("CLEAR_CART", true);
        startActivity(intentT);
        finish();
        Log.d("NAV_CHECK", "Navigated to StartOrderActivity");
    }

    // Helper method for printing with error handling and retry
    private void performPrinting(String printerType, String selectedSize) {
        try {
            if (printerType.equals("bluetooth")) {
                // Additional check for socket connectivity (from previous fix)
                if (bluetoothSocket == null || !bluetoothSocket.isConnected()) {
                    Toast.makeText(this, "Printer not connected. Please reconnect.", Toast.LENGTH_LONG).show();
                    return;
                }

                if (selectedSize.equals("2inch")) {
                    printTestReceipt();  // Assumes this is the updated version with IOException handling
                } else if (selectedSize.equals("3inch")) {
                    printTestReceiptThreeInch();
                } else {
                    Toast.makeText(this, "Please select a print size", Toast.LENGTH_SHORT).show();
                }
            } else if (printerType.equals("usb")) {
                findUsbPrinterAndRequestPermission();
            } else if (printerType.equals("sunmi")) {
                printdata(reciptAdapter);
            } else {
                Toast.makeText(this, "Please select printer type in settings", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("PRINTING_ERROR", "Printing failed: " + e.getMessage(), e);
            Toast.makeText(this, "Printing failed. Please check printer connection.", Toast.LENGTH_LONG).show();
            // Optional: Retry logic
            // if (retryCount < 2) { retryCount++; new Handler().postDelayed(() -> performPrinting(printerType, selectedSize), 2000); }
        }
    }
    private void loadCartFromTableItems(int tableId) {

//        selectedProducts.clear();
        selectedProductList.clear();

        TableCartManager tableCartManager = new TableCartManager(this);
        tableProductMap = tableCartManager.loadTableProductMap();
        if (tableProductMap == null) tableProductMap = new HashMap<>();

        HashMap<Integer, String[]> tableItems =
                (HashMap<Integer, String[]>) tableProductMap.get(tableId);

        if (tableItems == null || tableItems.isEmpty()) {
            Log.d("TABLE_FLOW", "❌ No items for tableId=" + tableId);
            if (reciptAdapter != null) {
                reciptAdapter.updateList(new HashMap<>());
            }
            return;
        }

        double totalSum = 0.0;

        for (Map.Entry<Integer, String[]> entry : tableItems.entrySet()) {

            int productId = entry.getKey();
            String[] data = entry.getValue();
            if (data == null || data.length < 4) continue;

            double total = safeDouble(data[1]);
            totalSum += total;

            // Logic
            selectedProducts.put(productId, data);

            // UI (optional future use)
            selectedProductList.add(data);
        }

        // ✅ ONLY update list
        if (reciptAdapter != null) {
            reciptAdapter.updateList(selectedProducts);
            reciptAdapter = new ReciptAdapter(new HashMap<>());
            recitItem.setLayoutManager(new LinearLayoutManager(this));
            recitItem.setAdapter(reciptAdapter);
        }

        Log.d("TABLE_FLOW",
                "✅ Cart loaded | table=" + tableId +
                        " items=" + selectedProducts.size() +
                        " total=" + totalSum);
    }

    private void clearTableProducts(int tableId, SharedPreferences prefs) {

        SharedPreferences.Editor editor = prefs.edit();
        Map<String, ?> allPrefs = prefs.getAll();

        for (String key : allPrefs.keySet()) {
            if (key.startsWith("TABLE_" + tableId + "_PRODUCT_")) {
                editor.remove(key);
            }
        }

        editor.apply();
    }



    private double safeDouble(String value) {
        if (value == null || value.trim().isEmpty()) return 0.0;
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return 0.0;
        }
    }


}