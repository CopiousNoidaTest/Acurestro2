package com.example.acurestro.UI;


import static com.example.acurestro.printerUtils.ESCUtil.printBitmap;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ComponentCaller;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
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
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.acurestro.Api.ApiInterface;
import com.example.acurestro.Api.RetrofitClient;
import com.example.acurestro.adapter.CategoryAdapter;
import com.example.acurestro.adapter.KOT_Adapter;
import com.example.acurestro.adapter.ProductAdapter;
import com.example.acurestro.adapter.ProductAdapterTab;
import com.example.acurestro.model.CategoriesResponse;
import com.example.acurestro.model.ProductResponse;
import com.example.acurestro.model.StockOutProduct;
import com.example.acurestro.model.StockOutRequest;
import com.example.acurestro.model.StockOutResponse;
import com.example.acurestro.model.SubCategoriesResponse;
import com.example.acurestro.utils.DatabaseHelper;
import com.example.acurestro.R;
import com.example.acurestro.utils.SessionManager;
import com.example.acurestro.adapter.PendingOrderAdapter;
import com.example.acurestro.adapter.RecentOrdersAdapter;
import com.example.acurestro.adapter.ReciptAdapter;
import com.example.acurestro.adminModel.OrderDetailSync;
import com.example.acurestro.adminModel.OrderItemSync;
import com.example.acurestro.adminUI.OrderRequest;
import com.example.acurestro.model.Order;
import com.example.acurestro.model.Pending;
import com.example.acurestro.printerUtils.SunmiPrintHelper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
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
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

//fix
public class ReciptActivity extends AppCompatActivity {

    TextView mobileNo, totalAmt, paymentWay, cashierName, totalAmtIncludeGST, roundedAmt, givenAmt, rupeesWord;
    LinearLayout scanQR, gstIN, orderNoC, BillNoC, TokenNoC, mobileNoo, settlement;
    TextView tvOrderNo, tvBillNo, tvTokenNo, tvDate, baseAmt, cgst, sgst;
    TextView restroAd, restroPhoneNo, restroName, restroYpe, gstNo;

    // Add these fields to ReciptActivity class
    public static TextView billNoKot, dateKot, attendantKot, resroCom;
    public static RecyclerView kitchenItem;
    public static List<String[]> selectedItems = new ArrayList<>();
    public static KOT_Adapter kotAdapter;
    FrameLayout checkFL;
    View printView;
    public static Bitmap qrBitmap;
    public ImageView qrCode, companyLogo;
    public static RecyclerView recitItem;
    public static EditText name;
    ReciptAdapter reciptAdapter;
    //step 5
    private SunmiPrintHelper sunmiPrintHelper;
    private SunmiPrintHelper sunmiPrinterService;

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
    private static final String KEY_USER_PHONE_NO = "userPhoneNo";
    private static final String KEY_COMPANY_NAME = "companyName";
    private static final String KEY_OUTLET_ID = "outlet_id";
    private static final String KEY_PARENT_ID = "parentId";
    String orderNo,billNo,tokenNo,date, qrData;
    PendingOrderAdapter adapter;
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
    private boolean isCheckBoxLogoPrint = false;
    private static final String TEMP_PREFS = "TempOrderPrefs";
    private static final String KEY_TEMP_CODE = "TEMP_ORDER_CODE";
    private static final String KEY_TEMP_USED = "TEMP_ORDER_USED";
    private static final String KEY_RESTROTYPE = "restroTYPE";
    private static final String KEY_GST_NO = "gstNo";
    private static final String KEY_COMPANY_LOGO = "companyLogo";
    private static final String ACTION_USB_PERMISSION = "com.example.acurestro.UI.USB_PERMISSION";
    private UsbManager usbManager;
    private UsbDevice usbDevice;
    private UsbEndpoint usbEndpoint;
    private UsbDeviceConnection usbConnection;
    private UsbInterface usbInterface;
    private IPrinterService printerService;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;
        double screenSizeInches = Math.sqrt(widthInches * widthInches + heightInches * heightInches);

        if (screenSizeInches >= 8.0) {
            isLargeScreen = true;
            setContentView(R.layout.large_recipt);
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_recipt);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.BLUETOOTH_CONNECT},
                        1001); // any request code

                return; // wait for user to grant permission
            }
        }

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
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

        // Add this in onCreate() after initializing other views
        billNoKot = findViewById(R.id.tvBillNoo);
        dateKot = findViewById(R.id.tvDatee);
        kitchenItem = findViewById(R.id.rvRecitItemKot);
        resroCom = findViewById(R.id.tvRestroCompanyy);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        attemptBluetoothConnection();
//        baseAmt= findViewById(R.id.tvGST);
//        cgst= findViewById(R.id.tvCGST);
//        sgst= findViewById(R.id.tvSGST)
//        name = findViewById(R.id.etName);

        tvOrderNo = findViewById(R.id.tvOrderNo);
        tvBillNo = findViewById(R.id.tvBillNo);
        tvTokenNo = findViewById(R.id.tvTokenNo);
        tvDate = findViewById(R.id.tvDate);


        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);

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
        isCheckBoxLogoPrint = sharedPreferencess.getBoolean("isCheckBoxLogoPrint", false);

        if (isCheckBoxLogoPrint) {
            companyLogo.setVisibility(View.VISIBLE);
        } else {
            companyLogo.setVisibility(View.GONE);
        }

        if (isCheckBoxKotPrint) {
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
        String cashier = prefs.getString(KEY_USER_NAME, "N/A");
        String address = prefs.getString(KEY_USER_ADDRESS, "N/A");
        String phone = prefs.getString(KEY_USER_PHONE_NO, "N/A");
        String RESTRONAME = prefs.getString(KEY_COMPANY_NAME, "N/A");
        String restroType = prefs.getString(KEY_RESTROTYPE, "N/A");
        String restroGstNo = prefs.getString(KEY_GST_NO, "N/A");
        String companyLogoRecipt = prefs.getString(KEY_COMPANY_LOGO, "N/A");
        String parentId = prefs.getString(KEY_PARENT_ID, "N/A");

        cashierName.setText(cashier);
        restroAd.setText(address);
        restroPhoneNo.setText(phone);
        restroName.setText(RESTRONAME);
        restroYpe.setText(restroType);
        gstNo.setText(restroGstNo);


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


        // --- Replace this block in onCreate() ---
        if(Objects.equals(RecentOrdersAdapter.type, "Pending")){
            orderNo = RecentOrdersAdapter.orderNumberGloble;
            billNo =  RecentOrdersAdapter.billNumberGloble;
            tokenNo =  RecentOrdersAdapter.tokenNumberGloble;
            date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            qrData= RecentOrdersAdapter.qrGloble;
        } else {
            SharedPreferences tempPrefs = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
            boolean isUsed = tempPrefs.getBoolean(KEY_TEMP_USED, false);

            if (!isUsed && tempPrefs.contains(KEY_TEMP_CODE)) {
                String cached = tempPrefs.getString(KEY_TEMP_CODE, "");
                orderNo = cached;
                billNo = cached;
                tokenNo = cached;
            } else {
                String tempCode = generateFormattedCode(false); // Don't update SharedPrefs inside it
                orderNo = tempCode;
                billNo = tempCode;
                tokenNo = tempCode;

                SharedPreferences.Editor ed = tempPrefs.edit();
                ed.putString(KEY_TEMP_CODE, tempCode);
                ed.putBoolean(KEY_TEMP_USED, false);
                ed.apply();
            }

            date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        }


        // Set order details to TextViews
        tvOrderNo.setText(orderNo);
        tvBillNo.setText(billNo);
        tvTokenNo.setText(tokenNo);
        tvDate.setText(date);

        // ✅ Add this below to show same in KOT block
        billNoKot.setText(billNo);
        dateKot.setText(date);

        SessionManager sessionManager = new SessionManager(this);
        String userId = sessionManager.getUserId();
        Log.d("USER_ID_CHECK", "Logged-in User ID: " + userId);


        later.setOnClickListener(v1 -> {

            SharedPreferences tempPrefs = getSharedPreferences(TEMP_PREFS, MODE_PRIVATE);
            SharedPreferences.Editor ed = tempPrefs.edit();
            ed.putBoolean(KEY_TEMP_USED, true); // ✅ Mark ID as used
            ed.apply();

            // Generate and update real TicketPrefs (increment serial)
            String finalConfirmedCode = generateFormattedCode(true);
            orderNo = finalConfirmedCode;
            billNo = finalConfirmedCode;
            tokenNo = finalConfirmedCode;
            tvOrderNo.setText(orderNo);
            tvBillNo.setText(billNo);
            tvTokenNo.setText(tokenNo);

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



            saveOrderToDatabase("Pending", orderNo, billNo, tokenNo, date, 0, customerName, Integer.parseInt(userId), Integer.parseInt(parentId), cashier);
            showDialog("Your order stored as pending", true);
        });


        print.setOnClickListener(v1 -> {
            print.setEnabled(false);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 102);
                    print.setEnabled(true);
                    return;
                }
            }

            // Check printer type from saved settings
            SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
            String selectedSize = preferences.getString("printerSize", "2inch"); // 2inch or 3inch
            String printerType = preferences.getString("printerType", "bluetooth"); // bluetooth or usb

            if (printerType.equals("bluetooth") && (!isPrinterConnected || outputStream == null)) {
                connectToInnerPrinter();
                Toast.makeText(this, "Printer is initializing... Please try again in 2 seconds.", Toast.LENGTH_SHORT).show();
                print.setEnabled(true);
                return;
            }

            if (!Objects.equals(RecentOrdersAdapter.type, "Pending")) {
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

            String customerName = "N/A";
            try {
                if (CheckoutActivity.name != null) {
                    customerName = CheckoutActivity.name.getText().toString().trim();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (Objects.equals(RecentOrdersAdapter.type, "Pending")) {
                new DatabaseHelper(this).updateOrderStatus(orderNo, "Paid");
            } else {
                saveOrderToDatabase("Paid", orderNo, billNo, tokenNo, date, 0, customerName, Integer.parseInt(userId), Integer.parseInt(parentId), cashier);
            }

            showDialog("Your order is done. Congratulations!", true);

            // 🔁 Print logic based on saved printerType and printerSize
            if (printerType.equals("bluetooth")) {
                if (selectedSize.equals("2inch")) {
                    if (isLargeScreen) {
                        printTestReceipt(); // For 2-inch, large screen
                    } else {
                        printdata(reciptAdapter); // For 2-inch, normal
                    }
                } else if (selectedSize.equals("3inch")) {
                    printTestReceiptThreeInch(); // For 3-inch Bluetooth
                } else {
                    Toast.makeText(this, "Please select a print size", Toast.LENGTH_SHORT).show();
                    print.setEnabled(true);
                    return;
                }
            } else if (printerType.equals("usb")) {
                findUsbPrinterAndRequestPermission(); // USB print call
            } else {
                Toast.makeText(this, "Please select printer type in settings", Toast.LENGTH_SHORT).show();
                print.setEnabled(true);
                return;
            }

            syncPaidOrdersDirectly();

            sendStockOutToServer(Integer.parseInt(userId));

            // print.setEnabled(true); // Uncomment if re-enable needed after print
        });

        boolean isSaloonMode = getIntent().getBooleanExtra("isSaloonMode", false);

        if (isSaloonMode) {
            // Saloon layout/print logic yaha likh
            Log.d("RECEIPT", "Saloon Mode is ON");
        } else {
            // Normal layout/logic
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


        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
            int productId = entry.getKey();
            String[] productData = entry.getValue();

            Log.d("RECIPT_CHECK", "✅ From Intent - ID: " + productId +
                    ", Name: " + productData[0] +
                    ", Qty: " + productData[2]);
        }

        String receivedTotalPrice = getIntent().getStringExtra("checkoutTotal");
        totalPrice = (receivedTotalPrice != null) ? receivedTotalPrice.replace("₹", "").replace(",", "").trim() : calculateTotalAmount(selectedProducts);
        totalAmt.setText("₹" + currencyFormat.format(Double.parseDouble(totalPrice)));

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


        if (Objects.equals(RecentOrdersAdapter.type, "Pending")) {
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

            reciptAdapter = new ReciptAdapter(convertedMap); // ✅ properly set converted data
            recitItem.setAdapter(reciptAdapter);             // ✅ bind to RecyclerView

            if (recitItem.getAdapter() != null && recitItem.getAdapter().getItemCount() > 0) {
                Log.d("RECIT_CHECK", "✅ recitItem contains " + recitItem.getAdapter().getItemCount() + " products.");
            } else {
                Log.d("RECIT_CHECK", "❌ recitItem is empty or adapter is null.");
            }

        } else {
            reciptAdapter = new ReciptAdapter(selectedProducts);
            recitItem.setAdapter(reciptAdapter);

            if (reciptAdapter.getItemCount() > 0) {
                Log.d("RECIT_CHECK", "✅ Normal adapter has " + reciptAdapter.getItemCount() + " items.");
            } else {
                Log.d("RECIT_CHECK", "❌ Normal adapter has no items.");
            }
        }


        String deviceId = android.provider.Settings.Secure.getString(getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);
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

        int subcategoryId = getIntent().getIntExtra("subcategory_id", -1);

        if (subcategoryId != -1) {
            fetchProductSimple(subcategoryId);
        }


    }


    private BluetoothDevice findPrinterDevice() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.BLUETOOTH_CONNECT},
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

                    // ✅ FULL LOG of response
                    Log.d("FETCH_CATEGORIES", "Full response: " + new Gson().toJson(response.body()));

                    allCategories = response.body().getData();

                    // ✅ Pretty JSON log using GsonBuilder
                    Gson gson = new GsonBuilder().setPrettyPrinting().create();
                    String prettyJson = gson.toJson(response.body());
                    Log.d("FETCH_CATEGORIES", "Full category response:\n" + prettyJson);

                    // 🛡️ NULL + EMPTY check
                    if (allCategories == null || allCategories.isEmpty()) {
                        Log.e("FETCH_CATEGORIES", "No categories found in 'data'. Check API response.");
                        return;
                    }

                    for (CategoriesResponse.Datum category : allCategories) {
                        if (category != null) {
                            Log.d("CATEGORY_MAP_BUILD", "Mapped: " + category.getId() + " → " + category.getName());
                            categoryMap.put(category.getId(), category.getName());
                            fetchSubcategories(category.getId());
                        } else {
                            Log.w("CATEGORY_MAP_BUILD", "Null category found in list.");
                        }
                    }

                } else {
                    Log.e("FETCH_CATEGORIES_ERROR", "Response unsuccessful or body is null");
                }
            }

            @Override
            public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                Log.e("API_ERROR", "Category fetch failed: " + t.getMessage());
            }
        });
    }


    private void fetchSubcategories(int categoryId) {
        RetrofitClient.getApiService().subCategoryData(categoryId).enqueue(new Callback<SubCategoriesResponse>() {
            @Override
            public void onResponse(Call<SubCategoriesResponse> call, Response<SubCategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<SubCategoriesResponse.Datum> subList = response.body().getData();
                    allSubcategories.addAll(subList);

                    for (SubCategoriesResponse.Datum sub : subList) {
                        fetchProductSimple(sub.getId()); // ✅ Yeh bhi fix ho gaya
                    }
                } else {
                    Log.e("SUBCATEGORY_FETCH", "Subcategory fetch failed");
                }
            }

            @Override
            public void onFailure(Call<SubCategoriesResponse> call, Throwable t) {
                Log.e("SUBCATEGORY_FETCH", "Failed: " + t.getMessage());
            }
        });
    }

    private void fetchProductSimple(int subcategoryId) {
        RetrofitClient.getApiService().productCategoryData(subcategoryId).enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ProductResponse.Datum> productList = response.body().getData();
                    allProductsList.addAll(productList);

                    for (ProductResponse.Datum product : productList) {
                        productIdToCategoryId.put(product.getId(), product.getCategoryId());
                    }

                    Log.d("PRODUCT_FETCH", "Got " + productList.size() + " products for subcategory " + subcategoryId);
                } else {
                    Log.e("PRODUCT_FETCH", "Product fetch failed");
                }
            }

            @Override
            public void onFailure(Call<ProductResponse> call, Throwable t) {
                Log.e("PRODUCT_FETCH", "Product fetch failed: " + t.getMessage());
            }
        });
    }




    private void sendStockOutToServer(int userId) {
        List<StockOutProduct> productList = new ArrayList<>();

        // Get name and address from intent
        String name = getIntent().getStringExtra("customerName");
        String address = getIntent().getStringExtra("customerAddress");

        // Convert empty strings to null
        name = (name != null && !name.isEmpty()) ? name : null;
        address = (address != null && !address.isEmpty()) ? address : null;

        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
            int productId = entry.getKey();
            String[] productData = entry.getValue();
            int qty = Integer.parseInt(productData[2]);
            String reason = "best";

            Log.d("STOCK_DEBUG", "Product ID: " + productId);
            Log.d("STOCK_DEBUG", "Quantity: " + qty);
            Log.d("STOCK_DEBUG", "Customer Name: " + name);
            Log.d("STOCK_DEBUG", "Customer Address: " + address);

            productList.add(new StockOutProduct(productId, qty, reason, name, address));
        }

        StockOutRequest request = new StockOutRequest(userId, productList);
        ApiInterface apiInterface = RetrofitClient.getApiService();
        Call<StockOutResponse> call = apiInterface.stockOutData(request);

        call.enqueue(new Callback<StockOutResponse>() {
            @Override
            public void onResponse(Call<StockOutResponse> call, Response<StockOutResponse> response) {
                if (response.isSuccessful()) {
                    Log.d("STOCK_API", "✅ Stock Updated on Server");
                    Log.d("STOCK_API", "Response: " + new Gson().toJson(response.body()));
                } else {
                    Toast.makeText(ReciptActivity.this, "⚠️ Stock API failed", Toast.LENGTH_SHORT).show();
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



    private final BroadcastReceiver usbReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (ACTION_USB_PERMISSION.equals(intent.getAction())) {
                UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                    if (device != null) {
                        new Handler(Looper.getMainLooper()).postDelayed(() -> setupAndPrint(device), 500);
                    }
                } else {
                    Toast.makeText(context, "USB Permission denied", Toast.LENGTH_SHORT).show();
                }
            }
        }
    };



    private byte[] generateFullReceiptBytes() throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        if(isCheckBoxLogoPrint){
            // ✅ 1. Add logo at the top (just like in Bluetooth)
            Bitmap logoBitmap = getCompanyLogoBitmap();
            if (logoBitmap != null && !logoBitmap.isRecycled()) {
                byte[] logoBytes = printBitmap(logoBitmap);
                Log.d("USB_LOGO", "✅ Logo bytes length: " + (logoBytes != null ? logoBytes.length : 0));

                buffer.write(new byte[]{0x1B, 0x61, 0x01}); // center align
                if (logoBytes != null && logoBytes.length > 0) {
                    buffer.write(logoBytes);
                    buffer.write(new byte[]{0x0A}); // line feed
                } else {
                    Log.e("USB_LOGO", "❌ Logo bytes empty");
                }
                buffer.write(new byte[]{0x1B, 0x61, 0x00}); // left align
            } else {
                Log.e("USB_LOGO", "❌ Logo bitmap is null or recycled");
            }
        }



        if(isCheckBoxKotPrint){
            // With this:
            buffer.write(new byte[]{0x1B, 0x40}); // Initialize printer
            buffer.write(new byte[]{0x1B, 0x61, 0x01}); // Center alignment
            buffer.write(new byte[]{0x1B, 0x21, 0x20}); // Double height text
            buffer.write((resroCom.getText().toString().trim() + "\n").getBytes());
            buffer.write(new byte[]{0x1B, 0x21, 0x00}); // Cancel double height
            buffer.write(new byte[]{0x1B, 0x61, 0x00}); // Left alignment (default)

            buffer.write(("       Bill No.  : " + billNoKot.getText().toString().trim() + "\n").getBytes());
            buffer.write(("       Date      : " + dateKot.getText().toString().trim() + "\n").getBytes());
            buffer.write("------------------------------------------------\n".getBytes());
            buffer.write(String.format("%-6s %-20s %10s\n", "S.No", "Name", "QTY").getBytes());
            buffer.write("------------------------------------------------\n".getBytes());

            for (int i = 0; i < selectedItems.size(); i++) {
                String[] item = selectedItems.get(i);
                String name = item[0];
                String qty = item[2];
                int serial = i + 1;
                buffer.write(String.format("%-6s %-20s %10s\n",
                        serial,
                        name.length() > 20 ? name.substring(0, 20) : name,
                        qty).getBytes());
            }

            buffer.write("------------------------------------------------\n".getBytes());
            buffer.write("\n\n".getBytes());

            //CUT PAPER
            // CUT PAPER here
            buffer.write(new byte[]{0x1D, 0x56, 0x41, 0x10});  // Partial/full cut
        }



        // Header
        buffer.write(new byte[]{0x1B, 0x21, 0x10});
        buffer.write(new byte[]{0x1B, 0x45, 0x01});
        buffer.write((centerText(restroName.getText().toString().trim(), 48) + "\n").getBytes());
        buffer.write(new byte[]{0x1B, 0x21, 0x00});
        buffer.write(new byte[]{0x1B, 0x45, 0x00});

        buffer.write((centerText(restroAd.getText().toString().trim(), 48) + "\n").getBytes());

        if (isGSTChecked) {
            buffer.write(("       GSTIN.    : " + gstNo.getText().toString().trim() + "\n").getBytes());
        }

        if (isOrderChecked) {
            buffer.write((centerText("Order No. :  " + tvOrderNo.getText().toString().trim(), 48) + "\n").getBytes());
        }

        buffer.write(("       Bill No.  : " + tvBillNo.getText().toString().trim() + "\n").getBytes());

        if (isToeknChecked) {
            buffer.write((centerText("Token No. :  " + tvTokenNo.getText().toString().trim(), 48) + "\n").getBytes());
        }

        buffer.write(("       Date      : " + tvDate.getText().toString().trim() + "\n").getBytes());
        buffer.write("------------------------------------------------\n".getBytes());
        buffer.write((centerText(restroYpe.getText().toString().trim(), 48) + "\n").getBytes());
        buffer.write("------------------------------------------------\n".getBytes());
        buffer.write("Description          Qty    Rate      Amount\n".getBytes());
        buffer.write("------------------------------------------------\n".getBytes());

        double grandTotal = 0;
        StringBuilder qrItemBuilder = new StringBuilder();
        List<Map.Entry<Integer, String[]>> items = reciptAdapter.getSelectedProductsList();

        for (Map.Entry<Integer, String[]> entry : items) {
            String[] productData = entry.getValue();
            String description = productData[0];
            double rate = parseDoubleSafe(productData[1]);
            int qty = Integer.parseInt(productData[2]);
            double amount = rate * qty;
            grandTotal += amount;

            String line = String.format("%-20s %4d %7.2f %9.2f\n",
                    description.length() > 20 ? description.substring(0, 20) : description,
                    qty, rate, amount);
            buffer.write(line.getBytes());

            qrItemBuilder.append(description.length() > 10 ? description.substring(0, 10) : description)
                    .append(" x").append(qty).append(", ");
        }

        buffer.write("------------------------------------------------\n".getBytes());
        buffer.write(String.format("Total:                                %.2f\n", grandTotal).getBytes());
        buffer.write("------------------------------------------------\n".getBytes());

        double roundAmt = parseDoubleSafe(roundedAmt.getText().toString().trim());
        String paymentMode = paymentWay.getText().toString().trim();
        String rupeeInwords = rupeesWord.getText().toString().trim();
        String cashiername = cashierName.getText().toString().trim();
        String mobileNumber = mobileNo.getText().toString().trim();

        buffer.write(new byte[]{0x1B, 0x45, 0x01});
        buffer.write(String.format("Rounded Amount:                       %.2f\n", roundAmt).getBytes());
        buffer.write(new byte[]{0x1B, 0x45, 0x00});

        if (isSettlementChecked) {
            buffer.write("------------------------------------------------\n".getBytes());
            buffer.write("Settlement Details:\n".getBytes());
            buffer.write(String.format("%-35s %10.2f\n", paymentMode, roundAmt).getBytes());
        }

        buffer.write("------------------------------------------------\n".getBytes());
        buffer.write((rupeeInwords + "\n").getBytes());
        buffer.write(String.format("Cashier Name:   %s\n", cashiername).getBytes());
        buffer.write("------------------------------------------------\n".getBytes());

        if (isMobileNoChecked) {
            buffer.write(String.format("Mobile No.      %s\n", mobileNumber).getBytes());
            buffer.write("------------------------------------------------\n".getBytes());
        }

        buffer.write((centerText("Price Inclusive of All Taxes", 48) + "\n").getBytes());
        buffer.write("------------------------------------------------\n".getBytes());
        buffer.write((centerText("THANKS FOR VISITING SHOP", 48) + "\n").getBytes());
        buffer.write((centerText("HAVE A NICE DAY", 48) + "\n").getBytes());
        buffer.write("------------------------------------------------\n".getBytes());

        buffer.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n").getBytes());
        buffer.write(new byte[]{0x0A, 0x0A}); // Spacing

        // Optional: Cut
        buffer.write(new byte[]{0x1D, 0x56, 0x41, 0x10});

        return buffer.toByteArray();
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



    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onResume() {
        super.onResume();

        bindPrinterService();

        IntentFilter filter = new IntentFilter(ACTION_USB_PERMISSION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(usbReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(usbReceiver, filter);
        }
    }



    @Override
    protected void onPause() {
        super.onPause();

        unbindPrinterService();

        try {
            unregisterReceiver(usbReceiver);
        } catch (Exception ignored) {}
    }



    // Add this method to generate numbers only when needed
    private void generateAndSetOrderNumbers() {
        String formattedCode = generateFormattedCode(false); // ✅ FIXED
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
                connectToInnerPrinter();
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
            Toast.makeText(this, "Failed to connect to printer", Toast.LENGTH_SHORT).show();
        }
    }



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

        disconnectBluetooth();
    }



    private void printTestReceiptThreeInch() {
        try {
            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

            if(isCheckBoxLogoPrint){
                Bitmap logoBitmap = getCompanyLogoBitmap();
                if (logoBitmap != null && !logoBitmap.isRecycled()) {
                    byte[] logoBytes = printBitmap(logoBitmap); // convert bitmap to ESC/POS bytes
                    outputStream.write(new byte[]{0x1B, 0x61, 0x01}); // center align
                    outputStream.write(logoBytes); // ✅ send logo
                    outputStream.write(new byte[]{0x0A}); // newline
                    outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // left align
                    Log.d("BT_LOGO", "✅ Bluetooth logo printed, size: " + logoBytes.length);
                } else {
                    Log.e("BT_LOGO", "❌ Logo bitmap null or recycled");
                }
            }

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
                outputStream.write("\n\n\n".getBytes()); // spacing after

            }



            // Set bold and larger size for restaurant name
            outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Set double height and width
            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write((centerText(restroName.getText().toString().trim(), 48) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x21, 0x00});
            outputStream.write(new byte[]{0x1B, 0x45, 0x00});

// Centered headers for 3-inch (48 chars)
            outputStream.write((centerText(restroAd.getText().toString().trim(), 48) + "\n").getBytes());
//            outputStream.write((centerText(restroPhoneNo.getText().toString().trim(), 48) + "\n").getBytes());

            if (isGSTChecked) {
                outputStream.write(("       GSTIN.    : " + gstNo.getText().toString().trim() + "\n").getBytes());
            }

            if (isOrderChecked) {
                outputStream.write((centerText("Order No. :  " + tvOrderNo.getText().toString().trim(), 48)+ "\n").getBytes());
            }

// 👇 Center Bill No.
            outputStream.write(("       Bill No.  : " + tvBillNo.getText().toString().trim() + "\n").getBytes());

            if (isToeknChecked) {
                outputStream.write((centerText("Token No. :  " + tvTokenNo.getText().toString().trim(), 48)+ "\n").getBytes());
            }

// 👇 Center Date
            outputStream.write(("       Date      : " + tvDate.getText().toString().trim() + "\n").getBytes());


            outputStream.write("------------------------------------------------\n".getBytes());
            outputStream.write((centerText(restroYpe.getText().toString().trim(), 48) + "\n").getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());
            outputStream.write("Description          Qty    Rate      Amount\n".getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

            double grandTotal = 0;
            StringBuilder qrItemBuilder = new StringBuilder();
            List<Map.Entry<Integer, String[]>> items = reciptAdapter.getSelectedProductsList();

            for (Map.Entry<Integer, String[]> entry : items) {
                String[] productData = entry.getValue();
                String fullName = productData[0];
                double rate = parseDoubleSafe(productData[1]);
                int qty = Integer.parseInt(productData[2]);
                double amount = rate * qty;
                grandTotal += amount;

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

                    String line;
                    if (firstLine) {
                        line = String.format("%-20s %4d %7.2f %9.2f\n", part, qty, rate, amount);
                        firstLine = false;
                    } else {
                        line = String.format("%-20s\n", part);
                    }

                    outputStream.write(line.getBytes());
                }

                qrItemBuilder.append(productData[0].length() > 10 ? productData[0].substring(0, 10) : productData[0])
                        .append(" x").append(qty).append(", ");
            }


            outputStream.write("------------------------------------------------\n".getBytes());
            outputStream.write(String.format("Total:                                %.2f\n", grandTotal).getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

            String roundAmtText = roundedAmt.getText().toString().trim().replace(",", "");
            double roundAmt = parseDoubleSafe(roundAmtText);
            String paymentMode = paymentWay.getText().toString().trim();
            String rupeeInwords = rupeesWord.getText().toString().trim();
            String cashiername = cashierName.getText().toString().trim();
            String mobileNumber = mobileNo.getText().toString().trim();

            // Enable bold for amount
            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write(String.format("Rounded Amount:                       %.2f\n", roundAmt).getBytes());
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
            outputStream.write("------------------------------------------------\n".getBytes());
            outputStream.write((centerText("THANKS FOR VISITING SHOP", 48) + "\n").getBytes());
            outputStream.write((centerText("HAVE A NICE DAY", 48) + "\n").getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

            if (isQRChecked) {
                String qrData = "Bill No: " + billNo + "\n" +
                        "Date: " + date + "\n" +
                        "Total: ₹" + grandTotal + "\n" +
                        "Payment: " + paymentMode + "\n" +
                        "Cashier: " + cashiername + "\n" +
                        "Mobile: " + mobileNumber + "\n" +
                        "Items: " + qrItemBuilder.toString();
                // You can add ESC/POS QR print command here if needed
            }

            // With this:
            String upiUrl = generateUpiUrl(grandTotal, billNo);

            Log.d("DEBUG_QR_URL", "📤 QR URL: " + upiUrl);


            // 📱 Step 2: Show QR always on LED
            showQrOnFrontLed(upiUrl);

            outputStream.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n\n").getBytes());
            outputStream.write("\n\n\n".getBytes());
            outputStream.flush();

            Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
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



    private void printTestReceipt() {
        try {
            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

            final int CHARS_PER_LINE = 32; // For 2-inch printer
            final String DIVIDER = "--------------------------------\n";

            // 1. Print Logo (if enabled)
            if (isCheckBoxLogoPrint) {
                Bitmap logoBitmap = getCompanyLogoBitmap();
                if (logoBitmap != null && !logoBitmap.isRecycled()) {
                    // Create centered bitmap specifically for 2-inch (384px width)
                    Bitmap centeredLogo = getCenteredLogoBitmap(logoBitmap, 384);
                    byte[] logoBytes = printBitmap(centeredLogo);
                    outputStream.write(new byte[]{0x1B, 0x61, 0x01}); // center align
                    outputStream.write(logoBytes);
                    outputStream.write(new byte[]{0x0A}); // newline
                    outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // left align
                }
            }

            // 2. Print KOT (if enabled)
            if(isCheckBoxKotPrint){
                // Restaurant name (centered and bold)
                outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Double height & width
                outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold on
                outputStream.write((centerText(resroCom.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());
                outputStream.write(new byte[]{0x1B, 0x21, 0x00}); // Normal text
                outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off

                // Bill details
                outputStream.write(("Bill No.  : " + billNoKot.getText().toString().trim() + "\n").getBytes());
                outputStream.write(("Date      : " + dateKot.getText().toString().trim() + "\n").getBytes());
                outputStream.write(DIVIDER.getBytes());

                // Table header
                outputStream.write(String.format("%-4s %-14s %8s\n", "S.No", "Name", "Qty").getBytes());
                outputStream.write(DIVIDER.getBytes());

                // Items
                for (int i = 0; i < selectedItems.size(); i++) {
                    String[] item = selectedItems.get(i);
                    String name = item[0];
                    String qty = item[2];
                    int serial = i + 1;

                    // Truncate name if too long
                    if (name.length() > 14) {
                        name = name.substring(0, 14);
                    }

                    outputStream.write(String.format("%-4d %-14s %8s\n",
                            serial, name, qty).getBytes());
                }
                outputStream.write(DIVIDER.getBytes());
                outputStream.write("\n\n\n".getBytes()); // spacing after KOT
            }

            // 3. Main Receipt Header
            // Restaurant name (centered and bold)
            outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Double height & width
            outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold on
            outputStream.write((centerText(restroName.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x21, 0x00}); // Normal text
            outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off

            // Address and other details
            outputStream.write((centerText(restroAd.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());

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

            // Restaurant type (centered)
            outputStream.write((centerText(restroYpe.getText().toString().trim(), CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());

            // Items header
            outputStream.write("Desc         Qty  Rate  Amount\n".getBytes());
            outputStream.write(DIVIDER.getBytes());

            // 4. Print Items
            double grandTotal = 0;
            for (Map.Entry<Integer, String[]> entry : reciptAdapter.getSelectedProductsList()) {
                String[] productData = entry.getValue();
                String name = productData[0];
                double rate = parseDoubleSafe(productData[1]);
                int qty = Integer.parseInt(productData[2]);
                double amount = rate * qty;
                grandTotal += amount;

                // Handle multi-line names
                int maxNameLength = 12; // Adjusted for 2-inch
                boolean firstLine = true;
                while (name.length() > 0) {
                    String linePart = name.length() > maxNameLength ?
                            name.substring(0, maxNameLength) : name;
                    name = name.length() > maxNameLength ?
                            name.substring(maxNameLength) : "";

                    if (firstLine) {
                        outputStream.write(String.format("%-12s %3d %5.2f %7.2f\n",
                                linePart, qty, rate, amount).getBytes());
                        firstLine = false;
                    } else {
                        outputStream.write(String.format("%-12s\n", linePart).getBytes());
                    }
                }
            }

            // 5. Print Totals and Footer
            outputStream.write(DIVIDER.getBytes());
            outputStream.write(String.format("Total            : %9.2f\n", grandTotal).getBytes());
            outputStream.write(DIVIDER.getBytes());

            double roundAmt = parseDoubleSafe(roundedAmt.getText().toString().replace(",", ""));
            String paymentMode = paymentWay.getText().toString().trim();
            String rupeeInwords = rupeesWord.getText().toString().trim();
            String cashiername = cashierName.getText().toString().trim();
            String mobileNumber = mobileNo.getText().toString().trim();

            // Rounded amount (bold)
            outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold on
            outputStream.write(String.format("Rounded Amount   : %9.2f\n", roundAmt).getBytes());
            outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off

            if (isSettlementChecked) {
                outputStream.write(DIVIDER.getBytes());
                outputStream.write("Settlement Details:\n".getBytes());
                outputStream.write(String.format("%-20s %9.2f\n",
                        paymentMode, roundAmt).getBytes());
            }

            outputStream.write(DIVIDER.getBytes());
            outputStream.write((rupeeInwords + "\n").getBytes());
            outputStream.write(String.format("Cashier: %s\n", cashiername).getBytes());
            outputStream.write(DIVIDER.getBytes());

            if (isMobileNoChecked) {
                outputStream.write(String.format("Mobile : %s\n", mobileNumber).getBytes());
                outputStream.write(DIVIDER.getBytes());
            }

            outputStream.write((centerText("Inclusive of All Taxes", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write((centerText("THANKS FOR VISITING", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write((centerText("HAVE A NICE DAY", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write((centerText("Powered By COPIOUS", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // Left align

            // Feed and cut
            outputStream.write("\n\n\n".getBytes());
            outputStream.write(new byte[]{0x1D, 0x56, 0x41, 0x10}); // Cut paper
            outputStream.flush();

            Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }



    private Bitmap getCenteredLogoBitmap(Bitmap original, int paperWidthPx) {
        // Resize the logo to smaller width if needed (e.g. 240px)
        int targetWidth = 180;
        float aspectRatio = (float) original.getHeight() / original.getWidth();
        int targetHeight = (int) (targetWidth * aspectRatio);
        Bitmap resizedLogo = Bitmap.createScaledBitmap(original, targetWidth, targetHeight, true);

        // Create new bitmap with full paper width (e.g. 384px) and center the logo in it
        Bitmap output = Bitmap.createBitmap(paperWidthPx, targetHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        canvas.drawColor(Color.WHITE); // background white
        int left = (paperWidthPx - targetWidth) / 2;
        canvas.drawBitmap(resizedLogo, left, 0, null);

        return output;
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

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText(restroN+"\n", 30, true, false, null);

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText(restroA + "\n", 22, false, false, null); // 👈 Address in new line

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText(restroNum + "\n", 22, false, false, null); // 👈 Phone in new line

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

//        String gstStr = baseAmt.getText().toString().trim();
//        String cgsStr = cgst.getText().toString().trim();
//        String sgsStr = sgst.getText().toString().trim();
        String amtIncludeGstStr = totalAmtIncludeGST.getText().toString().trim();
        String roundAmtStr = roundedAmt.getText().toString().trim();
        String paymentMode = paymentWay.getText().toString().trim();
        String finalPrice = givenAmt.getText().toString().trim();
        String rupeeInwords = rupeesWord.getText().toString().trim();
        String cashiername = cashierName.getText().toString().trim();
        String mobileNumber = mobileNo.getText().toString().trim();
//        String qrCOde = qrCode.getText().toString().trim();

//        double gst = parseDoubleSafe(gstStr);
//        double cgs = parseDoubleSafe(cgsStr);
//        double sgs = parseDoubleSafe(sgsStr);
//        double amtIncludeGst = parseDoubleSafe(amtIncludeGstStr);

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
            int qty = Integer.parseInt(productData[2]);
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
//        sunmiPrintHelper.printText("GST%(Base Amt.)    CGST      SGST\n", 22, false, false, null);
//        sunmiPrintHelper.printText(String.format("5%%(%.2f)         %.1f      %.1f\n", gst, cgs, sgs), 22, false, false, null);
//        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);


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



    // Yeh method direct API call karega
    private void syncPaidOrdersDirectly() {

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SessionManager sessionManager = new SessionManager(this);
        String userId = sessionManager.getUserId(); // Dynamic user ID

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String outletId = prefs.getString(KEY_OUTLET_ID, "");  // "" fallback


        List<Order> paidOrders = dbHelper.getPaidOrdersFromDatabase();
        Log.d("SYNC_ORDERS", "Total Paid Orders before sync: " + paidOrders.size());

        if (paidOrders.isEmpty()) {
            Log.e("SYNC_ERROR", "No paid orders found in the database!");
            return;
        }

        List<OrderDetailSync> apiOrders = new ArrayList<>();
        for (Order order : paidOrders) {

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
                    outletId
            );

            // ✅ Correct total amount = rate * quantity
            double productTotalAmount = order.getRate() * order.getQuantity();

            // ✅ Get GST percent, validate and sanitize it
            double gstPercent = order.getIncludeGST();

            // ❗ Sanity check: GST should be in a logical range (0–100)
            if (gstPercent < 0 || gstPercent > 100) {
                Log.w("GST_WARNING", "Invalid GST detected (" + gstPercent + "%) for product: " + order.getProduct()
                        + ". Resetting to 5% default.");
                gstPercent = 5.0; // fallback GST if value is unrealistic
            }

            // ✅ Base price nikalna (without GST)
            double baseAmount = productTotalAmount / 1.05;
            baseAmount = Math.round(baseAmount * 100.0) / 100.0; // Round to 2 decimal

            // ✅ Round off to 2 decimal places
            baseAmount = Math.round(baseAmount * 100.0) / 100.0;

            Log.d("SYNC_LOG", "\n==================== PRODUCT SYNC ====================");
            Log.d("SYNC_LOG", "Order No      : " + order.getOrderNo());
            Log.d("SYNC_LOG", "Product Name  : " + order.getProduct());
            Log.d("SYNC_LOG", "Rate (₹)      : " + order.getRate());
            Log.d("SYNC_LOG", "Quantity      : " + order.getQuantity());
            Log.d("SYNC_LOG", "Total (MRP)   : ₹" + productTotalAmount);
            Log.d("SYNC_LOG", "Total Amount With GST       : " + gstPercent);
            Log.d("SYNC_LOG", "Base Amount ₹ : " + baseAmount);
            Log.d("SYNC_LOG", "======================================================\n");


            OrderItemSync apiItem = new OrderItemSync(
                    order.getProduct(),
                    order.getQuantity(),
                    order.getRate(),
                    productTotalAmount,  // ✅ MRP total (rate * qty)
                    baseAmount           // ✅ Base price without GST
            );

            apiOrder.getItems().add(apiItem);
            apiOrders.add(apiOrder);
        }

        OrderRequest orderRequest = new OrderRequest(apiOrders);
        Gson gson = new Gson();
        Log.d("SYNC_REQUEST", "Order Request JSON: " + gson.toJson(orderRequest));

        ApiInterface apiInterface = RetrofitClient.getApiService();
        Call<ResponseBody> call = apiInterface.syncOrders(orderRequest);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Log.d("API_SUCCESS", "Orders synced successfully!");

                    // ✅ Mark all synced orders
                    for (Order order : paidOrders) {
                        dbHelper.updateOrderSyncStatus(order.getOrderNo());
                    }
                } else {
                    int statusCode = response.code();
                    Log.e("API_ERROR", "Failed to sync orders - HTTP Code: " + statusCode);
                    try {
                        String errorBody = response.errorBody().string();
                        Log.e("API_ERROR_BODY", "Error Response: " + errorBody);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("API_ERROR", "Failed to sync orders: " + t.getMessage());
                t.printStackTrace();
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



    private void showDialog(String message, boolean goToHome) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(message);
        builder.setCancelable(false);
        builder.setPositiveButton("OK", (dialog, which) -> {
            dialog.dismiss();

            //FOR CLEAR
            if (goToHome) {
                Intent intent = new Intent(ReciptActivity.this, StartOrderActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK); // clear stack
                intent.putExtra("CLEAR_CART", true); // flag to clear cart
                startActivity(intent);
                finish();
                Log.d("NAV_CHECK", "Going to StartOrderActivity instead of Home");

            }

        });
        builder.show();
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
        double sum = 0;
        for (String[] productDetails : selectedProducts.values()) {
            try {
                double price = Double.parseDouble(productDetails[1]);
                int quantity = Integer.parseInt(productDetails[2]);
                sum += (price * quantity);
            } catch (NumberFormatException e) {
                Log.e("CALCULATION_ERROR", "Invalid product details: " + e.getMessage());
            }
        }
        return String.format("%.2f", sum);
    }


    private String getCategoryNameFromProduct(String productName) {
        for (ProductResponse.Datum product : allProductsList) {
            if (product.getName().trim().equalsIgnoreCase(productName.trim())) {
                Integer categoryId = product.getCategoryId();

                String resolvedCategory = categoryMap.get(categoryId);
                Log.d("CATEGORY_MATCH", "Product: " + productName + " | categoryId: " + categoryId + " | Resolved Category: " + resolvedCategory);

                return resolvedCategory != null ? resolvedCategory : "Unknown";
            }
        }
        Log.e("CATEGORY_MATCH_FAIL", "Category not found for product: " + productName);
        return "Unknown";
    }





    private void saveOrderToDatabase(String paymentStatus, String orderNo, String billNo, String tokenNo, String date, int syncStatus, String customerName, int userId, int userParentId, String userName) {

        boolean isSuccess = true;

        String mobile = mobileNo.getText().toString();
        String payment = paymentWay.getText().toString();
        double totalAmount = Double.parseDouble(totalPrice.replace("₹", "").replace(",", "").trim());
        String cashier = cashierName.getText().toString();
        String rupeeINWORDS = rupeesWord.getText().toString();
        double amtIncludGST = Double.parseDouble(totalAmtIncludeGST.getText().toString().replace("₹", "").replace(",", "").trim());
        double finalAmt = Double.parseDouble(roundedAmt.getText().toString().replace("₹", "").replace(",", "").trim());
        double settleAmt = Double.parseDouble(givenAmt.getText().toString().replace("₹", "").replace(",", "").trim());

        for (String[] productDetails : selectedProducts.values()) {
            try {
                String productName = productDetails[0];
                double price = Double.parseDouble(productDetails[1]);
                int quantity = Integer.parseInt(productDetails[2]);

                // ✅ Get category name dynamically
                String categoryName = getCategoryNameFromProduct(productName);

                // ✅ Log it
                Log.d("CATEGORY_DB_INSERT", "Product: " + productName + " | Category: " + categoryName + " | Qty: " + quantity + " | Price: ₹" + price);


                if (!databaseHelper.insertOrder(orderNo, billNo, tokenNo, "INV" + System.currentTimeMillis(),
                        productName, quantity, price, totalAmount, mobile, payment,
                        paymentStatus, cashier, rupeeINWORDS, amtIncludGST, finalAmt,
                        settleAmt, syncStatus, customerName, userId, userParentId,
                        userName, categoryName)) {
                    isSuccess = false;
                }
            } catch (NumberFormatException e) {
                Log.e("DATABASE_ERROR", "Error inserting product: " + e.getMessage());
                isSuccess = false;
            }
        }


        if (!isSuccess) {
            Toast.makeText(this, "Failed to store order! Check logs.", Toast.LENGTH_SHORT).show();
        }
    }



    // --- Modify generateFormattedCode method ---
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



    private void showQrOnCustomerDisplay(String qrDataText) {
        if (printerService == null) {
            Log.e("PrinterService", "❌ Printer service not connected");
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

            Log.e("POSIFLOW_LCD", "ShowLcdBitmap result: " + result);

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
    // Replace your current showQrOnFrontLed method with this improved version
    private void showQrOnFrontLed(String qrContent) {
        if (printerService == null) {
            Log.e("PrinterService", "❌ Printer service not connected");
            bindPrinterService(); // Attempt to reconnect
            return;
        }

        new Thread(() -> {
            try {
                // 1. First initialize the LCD
                int initResult = printerService.configLcd(0); // Initialize LCD
                if (initResult != 0) {
                    Log.e("LCD_ERROR", "Failed to initialize LCD: " + initResult);
                    return;
                }

                // 2. Generate QR code bitmap
                BitMatrix bitMatrix = new MultiFormatWriter().encode(
                        qrContent,
                        BarcodeFormat.QR_CODE,
                        240, 240, null);

                Bitmap bitmap = Bitmap.createBitmap(240, 240, Bitmap.Config.ARGB_8888);
                for (int x = 0; x < 240; x++) {
                    for (int y = 0; y < 240; y++) {
                        bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                    }
                }

                // 3. Display on LCD
                int result = printerService.showLcdBitmap(bitmap);

                runOnUiThread(() -> {
                    if (result == 0) {
                        Log.d("LCD_SUCCESS", "QR displayed successfully");
                    } else {
                        Log.e("LCD_ERROR", "Failed to show QR: " + result);
                        // Handle specific error codes
                        if (result == -1100) {
                            Toast.makeText(ReciptActivity.this,
                                    "LCD display not ready. Please check printer connection.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(ReciptActivity.this,
                        "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }


    // Simplify your ServiceConnection to just one implementation
    private ServiceConnection printerServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            printerService = IPrinterService.Stub.asInterface(service);
            // Initialize printer when service connects
            try {
                printerService.configLcd(0); // Initialize LCD
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            printerService = null;
            // Attempt to reconnect after delay
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                bindPrinterService();
            }, 5000);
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





    //    private void generateQRCode(String data) {
//        try {
//            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
//            BitMatrix bitMatrix = new QRCodeWriter().encode(data, BarcodeFormat.QR_CODE, 400, 400);
//            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);
//            qrCode.setImageBitmap(bitmap); // QR Code ko ImageView pe set karna
//
//            // **Static variable me store karna**
//            qrBitmap = bitmap;
//
//        } catch (WriterException e) {
//            e.printStackTrace();
//        }
//    }

    private void setRecyclerPendingData() {

        List<Pending> pendingList = databaseHelper.getOrdersByOrderNoInPendingStatus(PendingOrdersActivity.ORDER_ID);
        adapter = new PendingOrderAdapter(this, pendingList);
        recitItem.setLayoutManager(new LinearLayoutManager(this));
        recitItem.setAdapter(adapter);
    }

    private byte[] bitmapToEscPos(Bitmap bitmap) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            // Convert bitmap to ESC/POS format (simplified example)
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();

            // ESC * command - select bitmap mode
            buffer.write(new byte[]{0x1B, 0x2A, 0x21, (byte)(width & 0xFF), (byte)((width >> 8) & 0xFF)});

            // Bitmap data
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int pixel = bitmap.getPixel(x, y);
                    // Convert pixel to monochrome (simplified)
                    int luminance = (int)(0.299 * Color.red(pixel) + 0.587 * Color.green(pixel) + 0.114 * Color.blue(pixel));
                    buffer.write(luminance < 128 ? 1 : 0);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return buffer.toByteArray();
    }


    public Bitmap generateQrCode(String content) {
        try {
            int size = 300; // QR size in pixels
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    size,
                    size,
                    null
            );

            Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    bmp.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            return bmp;

        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }
}















2025-08-01 10:03:09.040  6496-6496  USB_INFO                com.example.acurestro                D  Device Name: /dev/bus/usb/001/005
2025-08-01 10:03:09.040  6496-6496  USB_INFO                com.example.acurestro                D  Vendor ID: 11388
2025-08-01 10:03:09.040  6496-6496  USB_INFO                com.example.acurestro                D  Product ID: 2305
2025-08-01 10:03:09.040  6496-6496  USB_INFO                com.example.acurestro                D  Device Name: /dev/bus/usb/001/004
2025-08-01 10:03:09.040  6496-6496  USB_INFO                com.example.acurestro                D  Vendor ID: 2965
2025-08-01 10:03:09.040  6496-6496  USB_INFO                com.example.acurestro                D  Product ID: 6032








bhaiii mujhe bs ye bta ki jo usb se print nikal rha h uska device name aur vender id kya h jara bata