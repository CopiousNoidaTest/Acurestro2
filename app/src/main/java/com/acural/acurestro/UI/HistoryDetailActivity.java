package com.acural.acurestro.UI;

import static com.acural.acurestro.printerUtils.ESCUtil.printBitmap;

import android.Manifest;
import android.app.ComponentCaller;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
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
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adapter.HistoryDetailAdapter;
import com.acural.acurestro.adapter.RecentOrdersAdapter;
import com.acural.acurestro.model.History;
import com.acural.acurestro.printerCon.PrinterManager;
import com.acural.acurestro.printerUtils.SunmiPrintHelper;
import com.acural.acurestro.utils.DatabaseHelper;
import com.acural.acurestro.utils.SharedPreManager;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class HistoryDetailActivity extends AppCompatActivity {

    TextView historyOrdNo, historyBillNo, historyTokenNo, historyDate, historyOrderTotalAmt, historyPaymentMode, historyMobileNo, historyCashierName,
            historyRupeesWord, historyIncludingGST, historyFinalAmt, historySettlement, header, footer, headerLine, footerLine;
    RecyclerView historyItemRecycler;
    LinearLayout settlement, footerHidden, footerHiddenLine;
    TextView add, addSecond, addThird,phoneNo, resroNameHistory, restroGSThISTROY, restroTypeHistroy;
    DatabaseHelper databaseHelper;
    ImageView historyQR, korea;
    Button historyPrint;
    LinearLayout hisGST, hisOrder, hisToken, hisScan, hisMobileNo;
    HistoryDetailAdapter adapter;
    private SunmiPrintHelper sunmiPrintHelper;
    private SunmiPrintHelper sunmiPrinterService;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_USER_ADDRESS = "userAddress";
    private static final String KEY_USER_OUTLET_ADDRESS = "USER_OUTLET_address";
    private static final String KEY_USER_PHONE_NO = "userPhoneNo";
    private static final String KEY_COMPANY_NAME = "companyName";
    private static final String KEY_GST_NO = "gstNo";
    private static final String KEY_RESTROTYPE = "restroTYPE";
    private static final String KEY_COMPANY_LOGO = "companyLogo";
    private static final String KEY_USER_OUTLET_ADDRESS_SECOND = "KEY_USER_OUTLET_ADDRESS_SECOND";
    private static final String KEY_USER_OUTLET_ADDRESS_THIRD = "KEY_USER_OUTLET_ADDRESS_THIRD";
    private static final String KEY_HEADER_TEXT = "header_text";
    private static final String KEY_FOOTER_TEXT = "footer_text";
    private static final String KEY_HEADER_TEMPLATE_TEXT = "headerTemplate_text";
    private static final String KEY_FOOTER_TEMPLATE_TEXT = "footerTemplate_text";
    private boolean isLargeScreen = false;
    private boolean isQRChecked = false;
    private boolean isGSTChecked = false;
    private boolean isOrderChecked = false;
    private boolean isToeknChecked = false;
    private boolean isMobileNoChecked = false;
    private boolean isCheckBoxLogoPrint = false;
    private BluetoothAdapter bluetoothAdapter;
    private static final int REQUEST_ENABLE_BT = 1;
    private boolean isBluetoothConnected = false;
    private static final int REQUEST_BLUETOOTH_CONNECT_PERMISSION = 2;
    private OutputStream outputStream;
    private boolean isPrinterConnected = false;
    private BluetoothSocket bluetoothSocket;
    private BluetoothDevice printerDevice;
    private BluetoothDevice innerPrinterDevice;
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final String ACTION_USB_PERMISSION = "com.acural.acurestro.UI.USB_PERMISSION";
    private UsbManager usbManager;
    private UsbDevice usbDevice;
    private UsbEndpoint usbEndpoint;
    private UsbDeviceConnection usbConnection;
    private UsbInterface usbInterface;
    private boolean isSettlementChecked = false;
    String orderId;
    List<History> historyList;     // ← Global variable
    private SharedPreManager sharedPreManager;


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
            setContentView(R.layout.large_history_detail);
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_history_detail);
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
        sharedPreManager = new SharedPreManager(this);

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();

        for (UsbDevice device : deviceList.values()) {
            Log.d("USB_INFO", "Device Name: " + device.getDeviceName());
            Log.d("USB_INFO", "Vendor ID: " + device.getVendorId());
            Log.d("USB_INFO", "Product ID: " + device.getProductId());
        }

        // ✅ Initializing Views
        historyOrdNo = findViewById(R.id.txtHistoryOrderNo);
        historyBillNo = findViewById(R.id.txtHistoryBillNo);
        historyTokenNo = findViewById(R.id.txtHistoryTokenNo);
        historyDate = findViewById(R.id.txtHistoryDate);
        historyOrderTotalAmt = findViewById(R.id.txtHistoryTotalRecipt);
        historyPaymentMode = findViewById(R.id.txtHistoryPaymentWay);
        historyMobileNo = findViewById(R.id.txtHistoryMobileNo);
        historyCashierName = findViewById(R.id.txtHistoryorderCashierName);
        historyRupeesWord = findViewById(R.id.txtHistoryOrderRupeesWord);
        historyIncludingGST = findViewById(R.id.txtHistoryAmtIncludeGst);
        historyFinalAmt = findViewById(R.id.txtHistoryRoundedAmt);
        historySettlement = findViewById(R.id.txtHistoryGivenTotalPayment);
        historyItemRecycler = findViewById(R.id.rvHistoryOrderItem);
        historyQR= findViewById(R.id.imgHistoryQR);


        String orderStatus = getIntent().getStringExtra("ORDER_STATUS");
        orderId = getIntent().getStringExtra("ORDER_IDHistory");

        historyPrint= findViewById(R.id.btnHistoryPrint);

        add= findViewById(R.id.tvHistoryRestroAd);
        addSecond= findViewById(R.id.tvHistoryRestroAdSecond);
        addThird= findViewById(R.id.tvHistoryRestroAdThird);
        phoneNo= findViewById(R.id.tvHistoryRestroPhoneNo);
        hisGST= findViewById(R.id.llHistoryGST);
        hisOrder= findViewById(R.id.llHistoryOrder);
        hisToken= findViewById(R.id.llHistoryToken);
        hisScan= findViewById(R.id.llHistoryScanQR);
        resroNameHistory= findViewById(R.id.tvHistoryRestroName);
        restroGSThISTROY= findViewById(R.id.tvHistoryRestroGST);
        restroTypeHistroy= findViewById(R.id.tvRestroTypeHistory);
        hisMobileNo= findViewById(R.id.llRestroNoHistory);
        korea= findViewById(R.id.imgKorea);
        settlement= findViewById(R.id.llSettlement);
        header= findViewById(R.id.tvHistoryRestroHeader);
        footer= findViewById(R.id.tvFooter);
        footerHidden= findViewById(R.id.llHistoryFooterHide);
        headerLine= findViewById(R.id.tvHistoryRestroHeaderLineTwo);
        footerLine= findViewById(R.id.tvFooterLineTwo);
        footerHiddenLine= findViewById(R.id.llHistoryFooter);
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        attemptBluetoothConnection();

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);

//
//        if (orderStatus != null && orderStatus.equalsIgnoreCase("Pending")) {
//            historyPrint.setText("Make Payment");
//            historyPrint.setBackgroundTintList(
//                    ContextCompat.getColorStateList(this, R.color.sky_blue)
//            );
//
//            // ⭐ Change text color
//            historyPrint.setTextColor(
//                    ContextCompat.getColor(this, R.color.white)
//            );
//        }




//        gst= findViewById(R.id.tvHistoryGST);
//        cgst= findViewById(R.id.tvHistoryCGST);
//        sgst= findViewById(R.id.tvHistorySGST);

        // Inside setupLargeScreenCart() method:
        SharedPreferences sharedPreferencess = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        isQRChecked = sharedPreferencess.getBoolean("isqrsChecked", false); // ✅ class-level variable set ho gaya
        boolean isIncludingGSTChecked = sharedPreferencess.getBoolean("isIncludingChecked", false); // default false
        isGSTChecked = sharedPreferencess.getBoolean("isGSTChecked", false);
        isOrderChecked = sharedPreferencess.getBoolean("isOrderChecked", false);
        isToeknChecked = sharedPreferencess.getBoolean("isTokenChecked", false);
        isMobileNoChecked = sharedPreferencess.getBoolean("isMobileNoChecked", false);
        isCheckBoxLogoPrint = sharedPreferencess.getBoolean("isCheckBoxLogoPrint", false);

        if (isMobileNoChecked) {
            hisMobileNo.setVisibility(View.VISIBLE);
        } else {
            hisMobileNo.setVisibility(View.GONE);
        }

        if (isQRChecked) {
            historyQR.setVisibility(View.VISIBLE);
        } else {
            historyQR.setVisibility(View.GONE);
        }

        if (hisScan != null) {
            hisScan.setVisibility(isQRChecked ? View.VISIBLE : View.GONE);
        }

        if (isIncludingGSTChecked) {
            historyIncludingGST.setVisibility(View.VISIBLE);
        } else {
            historyIncludingGST.setVisibility(View.GONE);
        }

        if (isGSTChecked) {
            hisGST.setVisibility(View.VISIBLE);
        } else {
            hisGST.setVisibility(View.GONE);
        }


        if (isOrderChecked) {
            hisOrder.setVisibility(View.VISIBLE);
        } else {
            hisOrder.setVisibility(View.GONE);
        }

        if (isToeknChecked) {
            hisToken.setVisibility(View.VISIBLE);
        } else {
            hisToken.setVisibility(View.GONE);
        }

        if (isSettlementChecked) {
            settlement.setVisibility(View.VISIBLE);
        } else {
            settlement.setVisibility(View.GONE);
        }


        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String address = prefs.getString(KEY_USER_OUTLET_ADDRESS, "N/A");
        String phone = prefs.getString(KEY_USER_PHONE_NO, "N/A");
        String comName = prefs.getString(KEY_COMPANY_NAME, "N/A");
        String gstNo = prefs.getString(KEY_GST_NO, "N/A");
        String restroType = prefs.getString(KEY_RESTROTYPE, "N/A");
        String headerView = prefs.getString(KEY_HEADER_TEXT, "N/A");
        String footerView = prefs.getString(KEY_FOOTER_TEXT, "N/A");
        String headerLineTwo= prefs.getString(KEY_HEADER_TEMPLATE_TEXT, "N/A");
        String footerLineTwo= prefs.getString(KEY_FOOTER_TEMPLATE_TEXT, "N/A");
        String comLogo = prefs.getString(KEY_COMPANY_LOGO, "N/A");
        String addressSecond = prefs.getString(KEY_USER_OUTLET_ADDRESS_SECOND, "N/A");
        String addressThird = prefs.getString(KEY_USER_OUTLET_ADDRESS_THIRD, "N/A");

        Glide.with(this)
                .load(comLogo)
                .placeholder(R.drawable.korea) // optional
                .error(R.drawable.acurestroimg) // optional
                .into(korea);

        if (isCheckBoxLogoPrint) {
            korea.setVisibility(View.VISIBLE);
        } else {
            korea.setVisibility(View.GONE);
        }


        add.setText(address);
        phoneNo.setText(phone);
        resroNameHistory.setText(comName);
        restroGSThISTROY.setText(gstNo);
        restroTypeHistroy.setText(restroType);
        header.setText(headerView);
        footer.setText(footerView);
        headerLine.setText(headerLineTwo);
        footerLine.setText(footerLineTwo);
        addSecond.setText(addressSecond);
        addThird.setText(addressThird);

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
        String headerLineText = headerLine.getText() != null ? headerLine.getText().toString().trim() : "";
        if (headerLineText.isEmpty() || headerLineText.equals("N/A")) {
            headerLine.setVisibility(View.GONE);
        } else {
            headerLine.setVisibility(View.VISIBLE);
        }

        // FOOTER HIDE LOGIC
        String footerLineText = footerLine.getText() != null ? footerLine.getText().toString().trim() : "";
        if (footerLineText.isEmpty() || footerLineText.equals("N/A")) {
            footerLine.setVisibility(View.GONE);
            footerHiddenLine.setVisibility(View.GONE);
        } else {
            footerLine.setVisibility(View.VISIBLE);
            footerHiddenLine.setVisibility(View.VISIBLE);
        }


        // HEADER HIDE LOGIC
        String headerText = header.getText() != null ? header.getText().toString().trim() : "";
        if (headerText.isEmpty() || headerText.equals("N/A")) {
            header.setVisibility(View.GONE);
        } else {
            header.setVisibility(View.VISIBLE);
        }

        // FOOTER HIDE LOGIC
        String footerText = footer.getText() != null ? footer.getText().toString().trim() : "";
        if (footerText.isEmpty() || footerText.equals("N/A")) {
            footer.setVisibility(View.GONE);
            footerHidden.setVisibility(View.GONE);
        } else {
            footer.setVisibility(View.VISIBLE);
            footerHidden.setVisibility(View.VISIBLE);
        }


        // ✅ Database Helper
        databaseHelper = new DatabaseHelper(this);

        if (ReciptActivity.qrBitmap != null) {
            historyQR.setImageBitmap(ReciptActivity.qrBitmap);
        }

        if (orderId != null) {
             historyList = databaseHelper.getOrdersByOrderNoInOrderHistory(orderId);
            if (!historyList.isEmpty()) {
                History history = historyList.get(0);
                String formattedNo = history.getHistoryOrderNo().replaceAll("\\D+", "");
                // ✅ Setting Values
                historyOrdNo.setText(formattedNo);
                historyBillNo.setText(history.getHistoryBillNo());
                historyTokenNo.setText(history.getHistoryTokenNo());
                historyDate.setText(history.getHistoryDate());
                historyOrderTotalAmt.setText(String.valueOf(history.getHistoryFinalAmt()));
                historyPaymentMode.setText(history.getHistoryPaymentMode());
                historyMobileNo.setText(history.getHistoryCustomerMobileNo());
                historyCashierName.setText(history.getHistoryOrderCashierName());
                historyRupeesWord.setText(history.getHistoryRupeeInWords());
                historyIncludingGST.setText(String.valueOf(history.getHistoryInvludeGST()));
                historyFinalAmt.setText(String.valueOf(history.getHistoryFinalAmt()));
                historySettlement.setText(String.valueOf(history.getHistorySettleAmt()));

                // ✅ Setup RecyclerView
                adapter = new HistoryDetailAdapter(this, historyList);

                historyItemRecycler.setLayoutManager(new LinearLayoutManager(this));
                historyItemRecycler.setNestedScrollingEnabled(false);
                historyItemRecycler.setHasFixedSize(false); // important if height varies
                historyItemRecycler.setAdapter(adapter);

            } else {
                // ✅ Handling Empty Data Case
                historyBillNo.setText("No Data Found");
                historyTokenNo.setText("No Data Found");
                historyOrdNo.setText("No Data Found");
                historyDate.setText("No Data Found");
            }
        }

        historyPrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sharedPreManager.remove("Status");
                sharedPreManager.remove("orderId");
                String status = orderStatus;
                sharedPreManager.setString("Status", status);
             //   sharedPreManager.setInt("orderId", Integer.parseInt(orderId));



 //                🔥 If STATUS = Pending → Make Payment Logic
//                if (status.equalsIgnoreCase("Pending")) {
//
//                    editor.putString("TOTAL_AMOUNT", historyFinalAmt.getText().toString());
//
//                    RecentOrdersAdapter.orderNumberGloble = historyOrdNo.getText().toString();
//                    RecentOrdersAdapter.billNumberGloble = historyBillNo.getText().toString();
//                    RecentOrdersAdapter.tokenNumberGloble = historyTokenNo.getText().toString();
//
//                    editor.putBoolean("FROM_PENDING", true);
//                    editor.apply();
//
//                    // 🔥 Send History List to CheckoutActivity
//                    Intent intent = new Intent(HistoryDetailActivity.this, CheckoutActivity.class);
//                    //intent.putParcelableArrayListExtra("PENDING_LIST", (ArrayList<? extends Parcelable>) new ArrayList<History>(historyList));
//
//                    saveHistoryList(historyList);
//
//                    startActivity(intent);
//
//                    return;
//                }




                if (status.equalsIgnoreCase("Pending")) {

                    SharedPreferences sharedPreferences = getSharedPreferences("OrderPrefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    // Save amount
                    editor.putString("TOTAL_AMOUNT", historyFinalAmt.getText().toString());

                    RecentOrdersAdapter.orderNumberGloble = historyOrdNo.getText().toString();
                    RecentOrdersAdapter.billNumberGloble = historyBillNo.getText().toString();
                    RecentOrdersAdapter.tokenNumberGloble = historyTokenNo.getText().toString();

                    editor.putBoolean("FROM_PENDING", true);
                    editor.apply();

                    // ⭐ Directly send SAME History list (NO CONVERSION)
                    Intent intent = new Intent(HistoryDetailActivity.this, PendingOrdersActivity.class);
                    intent.putExtra("orderIdHistory", historyOrdNo.getText().toString());
                    intent.putParcelableArrayListExtra("HISTORY_LIST",
                            new ArrayList<>(historyList));

                    startActivity(intent);
                    finish();
                    return;
                }








//                if (status.equalsIgnoreCase("Pending")) {
//
//                    // 1) Pending History List ko SharedPreferences me store karna
//                    SharedPreferences prefs = getSharedPreferences("PENDING_DATA", MODE_PRIVATE);
//                    SharedPreferences.Editor editor1 = prefs.edit();
//
//                    Gson gson = new Gson();
//                    String json = gson.toJson(historyList);   // ← History List to JSON
//
//                    editor1.putString("HISTORY_PENDING_LIST", json);
//
//                    editor1.apply();
//
//                    // 2) ReciptActivity open kare
//                    Intent intent = new Intent(HistoryDetailActivity.this, ReciptActivity.class);
//                    intent.putExtra("IS_HISTORY_PENDING", true);
//                    intent.putExtra("HISTORY_LIST", json);
//                    intent.putExtra("BILL_NO", historyBillNo.getText().toString());
//                    intent.putExtra("ORDER_NO", historyOrdNo.getText().toString());
//                    intent.putExtra("TOKEN_NO", historyTokenNo.getText().toString());
//                    intent.putExtra("TOTAL_AMOUNT", historyFinalAmt.getText().toString());
//
//                    // ⭐ MOST IMPORTANT
//                    intent.putExtra("Status", "Pending");    // clear send
//                    startActivity(intent);
//
//                    return;  // MOST IMPORTANT
//                }



                SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                String selectedSize = preferences.getString("printerSize", "2inch");
                String printerType = preferences.getString("printerType", "bluetooth"); // bluetooth or usb

              //   🔁 Print logic based on saved printerType and printerSize
                if (printerType.equals("bluetooth")) {
                    if (selectedSize.equals("2inch")) {
                        printTestReceiptHistoryDetail(); // ✅ Always call for 2-inch Bluetooth
                    } else if (selectedSize.equals("3inch")) {
                        printTestReceiptThreeInchHistory(); // ✅ 3-inch Bluetooth
                    } else {
                        Toast.makeText(HistoryDetailActivity.this, "Please select a print size", Toast.LENGTH_SHORT).show();
                        historyPrint.setEnabled(true);
                        return;
                    }
                } else if (printerType.equals("usb")) {
                    findUsbPrinterAndRequestPermission(); // ✅ USB print call
                } else if (printerType.equals("sunmi")) {
                    printdata(adapter); // ✅ Sunmi print call (same as receipt)
                } else {
                    Toast.makeText(HistoryDetailActivity.this, "Please select printer type in settings", Toast.LENGTH_SHORT).show();
                    historyPrint.setEnabled(true);
                    return;
                }

            }
        });





        sunmiPrintHelper = SunmiPrintHelper.getInstance();
        sunmiPrinterService = SunmiPrintHelper.getInstance();
        sunmiPrintHelper.initSunmiPrinterService(this);
        sunmiPrintHelper.initPrinter();

    }
    private void saveHistoryList(List<History> historyList) {
        SharedPreferences prefs = getSharedPreferences("MY_PREFS", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        Gson gson = new Gson();

        // Convert List → JSON
        String json = gson.toJson(historyList);

        editor.putString("HISTORY_LIST", json);
        editor.apply();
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
               // connectToInnerPrinter();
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
                   // connectToInnerPrinter();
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
      //  disconnectBluetooth();
    }


    private void printTestReceiptThreeInchHistory() {
        try {
            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }
            final int CHARS_PER_LINE = 48;
            outputStream.write((centerText("|REPRINT BILL|", 48) + "\n").getBytes());

            // Set bold and larger size for restaurant name
            outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Set double height and width
            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write((centerText(resroNameHistory.getText().toString().trim(), 48) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x21, 0x00});
            outputStream.write(new byte[]{0x1B, 0x45, 0x00});

            outputStream.write((centerText(add.getText().toString().trim(), 48) + "\n").getBytes());

            // Print Second Address only if visible
            if (addSecond.getVisibility() == View.VISIBLE) {
                String second = addSecond.getText().toString().trim();
                if (!second.isEmpty()) {
                    outputStream.write((centerText(second, 48) + "\n").getBytes());
                }
            }

            // Print Third Address only if visible
            if (addThird.getVisibility() == View.VISIBLE) {
                String third = addThird.getText().toString().trim();
                if (!third.isEmpty()) {
                    outputStream.write((centerText(third, 48) + "\n").getBytes());
                }
            }


            // ⭐ SAFE HEADER PRINT ⭐
            String headerText = (header.getText() != null) ? header.getText().toString().trim() : "";
            if (!headerText.isEmpty() && header.getVisibility() == View.VISIBLE) {
                outputStream.write((centerText(headerText, 48) + "\n").getBytes());
            }

            String headerLineText = (headerLine.getText() != null) ? headerLine.getText().toString().trim() : "";
            if (!headerLineText.isEmpty() && headerLine.getVisibility() == View.VISIBLE) {

                String[] lines = headerLineText.split("\n");
                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

            // ⭐ SAFE HEADER PRINT ⭐
//            String headerLineText = (headerLine.getText() != null) ? headerLine.getText().toString().trim() : "";
//            if (!headerLineText.isEmpty() && headerLine.getVisibility() == View.VISIBLE) {
//                outputStream.write((centerText(headerLineText, 48) + "\n").getBytes());
//            }

            if(isMobileNoChecked){
                outputStream.write((centerText(phoneNo.getText().toString().trim(), 48) + "\n").getBytes());
            }

            if (isGSTChecked) {
                outputStream.write(("      GSTIN     :  " + restroGSThISTROY.getText().toString().trim() + "\n").getBytes());
            }
            if (isOrderChecked) {
                outputStream.write(("      Order No  :  " + historyOrdNo.getText().toString().trim() + "\n").getBytes());
            }

            outputStream.write(("      Bill No   :  " + historyBillNo.getText().toString().trim() + "\n").getBytes());

            if (isToeknChecked) {
                outputStream.write(("      Token No  :  " + historyTokenNo.getText().toString().trim() + "\n").getBytes());
            }

            outputStream.write(("      Date      :  " + historyDate.getText().toString().trim() + "\n").getBytes());

            outputStream.write("------------------------------------------------\n".getBytes());
            outputStream.write((centerText(restroTypeHistroy.getText().toString().trim(), 48) + "\n").getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

            outputStream.write("Description           Qty/kg   Rate     Amount\n".getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

            double grandTotal = 0;
            StringBuilder qrItemBuilder = new StringBuilder();
            List<History> items = adapter.getHistoryList();

            for (History order : items) {
                String description = order.getHistoryProduct();
                double rate = order.getHistoryRate();
                double qty = order.getHistoryQuantity();
                double amount = rate * qty;
                grandTotal += amount;

                String line = String.format("%-20s %7.3f %7.2f %9.2f\n",
                        description.length() > 20 ? description.substring(0, 20) : description,
                        qty, rate, amount);
                outputStream.write(line.getBytes());

                qrItemBuilder.append(description.length() > 10 ? description.substring(0, 10) : description)
                        .append(" x").append(qty).append(", ");
            }

            outputStream.write("------------------------------------------------\n".getBytes());
            outputStream.write(String.format("Total:                               %.2f\n", grandTotal).getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

            double roundAmt = parseDoubleSafe(historyFinalAmt.getText().toString().trim());
            String paymentMode = historyPaymentMode.getText().toString().trim();
            String rupeeInwords = historyRupeesWord.getText().toString().trim();
            String cashiername = historyCashierName.getText().toString().trim();
            String mobileNumber = historyMobileNo.getText().toString().trim();

            outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold on
            outputStream.write(String.format("Rounded Amount:                      %.2f\n", roundAmt).getBytes());
            outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off

            if(isSettlementChecked){
                outputStream.write("------------------------------------------------\n".getBytes());
                outputStream.write("Settlement Details:\n".getBytes());
                outputStream.write(String.format("%-35s %9.2f\n", paymentMode, roundAmt).getBytes());

            }
            outputStream.write("------------------------------------------------\n".getBytes());

            outputStream.write((rupeeInwords + "\n").getBytes());
            outputStream.write(String.format("Cashier Name : %s\n", cashiername).getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

            if (isMobileNoChecked) {
                outputStream.write(String.format("Mobile No.    : %s\n", mobileNumber).getBytes());
                outputStream.write("------------------------------------------------\n".getBytes());
            }

            outputStream.write((centerText("Price Inclusive Of All Taxes", 48) + "\n").getBytes());

//            outputStream.write("------------------------------------------------\n".getBytes());
//            outputStream.write((centerText("THANKS FOR VISITING SHOP", 48) + "\n").getBytes());
//            outputStream.write((centerText("HAVE A NICE DAY", 48) + "\n").getBytes());
//            outputStream.write("------------------------------------------------\n".getBytes());

            // ⭐ SAFE FOOTER PRINT ⭐
//            String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
//            if (!footerLineText.isEmpty() && footerHiddenLine.getVisibility() == View.VISIBLE) {
//                outputStream.write("------------------------------------------------\n".getBytes());
//                outputStream.write((centerText(footerLineText, 48) + "\n\n\n").getBytes());
//            }

            String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
            if (!footerLineText.isEmpty() && footerHiddenLine.getVisibility() == View.VISIBLE) {

                outputStream.write("------------------------------------------------\n".getBytes());

                // Split by new lines
                String[] lines = footerLineText.split("\n");

                // Print each line centered
                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

            if (isQRChecked) {
                String qrData =
                        "Bill No: " + historyBillNo.getText().toString().trim() + "\n" +
                                "Date: " + historyDate.getText().toString().trim() + "\n" +
                                "Total: ₹" + grandTotal + "\n" +
                                "Payment: " + paymentMode + "\n" +
                                "Cashier: " + cashiername + "\n" +
                                "Mobile: " + mobileNumber + "\n" +
                                "Items: " + qrItemBuilder.toString();
                // Add QR printing here if needed
            }

//            outputStream.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n\n\n\n\n").getBytes());
//            outputStream.write("\n\n\n\n\n".getBytes());

//            outputStream.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n").getBytes());


            // ⭐ SAFE FOOTER PRINT ⭐
            String footerText = (footer.getText() != null) ? footer.getText().toString().trim() : "";
            if (!footerText.isEmpty() && footerHidden.getVisibility() == View.VISIBLE) {
                outputStream.write("------------------------------------------------\n".getBytes());
                outputStream.write((centerText(footerText, 48) + "\n").getBytes());
            }

            outputStream.write("\n\n".getBytes());
            outputStream.flush();

            Toast.makeText(this, "printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }


    private void printTestReceiptHistoryDetail() {
        try {
           /* if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }
            */

           /* PrinterManager pm = PrinterManager.getInstance();
            if (!pm.isConnected()) {
                Toast.makeText(this, "Printer not connected", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                outputStream = pm.getOutputStream();
            } catch (Exception e) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }*/
            outputStream = PrinterManager.getInstance().getOutputStream();

            final int CHARS_PER_LINE = 32; // For 2-inch printer
            final String DIVIDER = "--------------------------------\n";

            // Header
            outputStream.write((centerText("|REPRINT BILL|", 32) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Double height & width
            outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold ON
            outputStream.write((centerText(resroNameHistory.getText().toString().trim(), 32) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x21, 0x00}); // Normal
            outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold OFF

            // ✅ Smart address wrapping with centering
            String addressText = add.getText().toString().trim();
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

            // ⭐ SAFE HEADER PRINT ⭐
            String headerText = (header.getText() != null) ? header.getText().toString().trim() : "";
            if (!headerText.isEmpty() && header.getVisibility() == View.VISIBLE) {
                outputStream.write((centerText(header.getText().toString().trim(), 32) + "\n").getBytes());
            }


            String headerLineText = (headerLine.getText() != null) ? headerLine.getText().toString().trim() : "";
            if (!headerLineText.isEmpty() && headerLine.getVisibility() == View.VISIBLE) {

                String[] lines = headerLineText.split("\n");
                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

            if(isMobileNoChecked){
                outputStream.write((centerText(phoneNo.getText().toString().trim(), 32) + "\n").getBytes());
            }

            // GST & Order Info
            if (isGSTChecked) {
                outputStream.write(("GSTIN     : " + restroGSThISTROY.getText().toString().trim() + "\n").getBytes());
            }
            if (isOrderChecked) {
                outputStream.write(("Order No  : " + historyOrdNo.getText().toString().trim() + "\n").getBytes());
            }
            outputStream.write(("Bill No   : " + historyBillNo.getText().toString().trim() + "\n").getBytes());

            if (isToeknChecked) {
                outputStream.write(("Token No  : " + historyTokenNo.getText().toString().trim() + "\n").getBytes());
            }
            outputStream.write(("Date      : " + historyDate.getText().toString().trim() + "\n").getBytes());

            outputStream.write("--------------------------------\n".getBytes());
            outputStream.write((centerText(restroTypeHistroy.getText().toString().trim(), 32) + "\n").getBytes());

            // Order Table Header
            outputStream.write("--------------------------------\n".getBytes());
            outputStream.write("Item         Qty/kg  Rate  Amount\n".getBytes());
            outputStream.write("--------------------------------\n".getBytes());

            // Items
            double grandTotal = 0;
            StringBuilder qrItemBuilder = new StringBuilder();
            List<History> items = adapter.getHistoryList();

            for (History order : items) {
                String description = order.getHistoryProduct();
                double rate = order.getHistoryRate();
                double qty = order.getHistoryQuantity();
                double amount = rate * qty;
                grandTotal += amount;

                String line = String.format("%-12s %6.3f %6.2f %7.2f\n",
                        description.length() > 12 ? description.substring(0, 12) : description,
                        qty, rate, amount);
                outputStream.write(line.getBytes());

                qrItemBuilder.append(description.length() > 10 ? description.substring(0, 10) : description)
                        .append(" x").append(qty).append(", ");
            }

            // Totals
            outputStream.write("--------------------------------\n".getBytes());
            outputStream.write(String.format("%-14s : %14.2f\n", "Total", grandTotal).getBytes());
            outputStream.write("--------------------------------\n".getBytes());

            double amtIncludeGst = parseDoubleSafe(historyIncludingGST.getText().toString().trim());
            double roundAmt = parseDoubleSafe(historyFinalAmt.getText().toString().trim());
            String paymentMode = historyPaymentMode.getText().toString().trim();
            String rupeeInwords = historyRupeesWord.getText().toString().trim();
            String cashiername = historyCashierName.getText().toString().trim();
            String mobileNumber = historyMobileNo.getText().toString().trim();

            // Rounded Amount in BOLD
            outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold ON
            outputStream.write(String.format("%-14s : %14.2f\n", "Rounded Amount", roundAmt).getBytes());
            outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold OFF


            if (isSettlementChecked) {
                outputStream.write("--------------------------------\n".getBytes());
                outputStream.write("Settlement Details:\n".getBytes());
                outputStream.write(String.format("%-20s %9.2f\n", paymentMode, roundAmt).getBytes());
            }
            outputStream.write("--------------------------------\n".getBytes());
            printLongText(rupeeInwords, CHARS_PER_LINE);
            outputStream.write(String.format("Cashier Name: %s\n", cashiername).getBytes());
            outputStream.write("--------------------------------\n".getBytes());

            if (isMobileNoChecked) {
                outputStream.write(String.format("Mobile No.   %s\n", mobileNumber).getBytes());
                outputStream.write("--------------------------------\n".getBytes());
            }

            // Footer
            outputStream.write((centerText("Price Inclusive of All Taxes", 32) + "\n").getBytes());

            // ⭐ SAFE FOOTER PRINT ⭐
//            String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
//            if (!footerLineText.isEmpty() && footerHiddenLine.getVisibility() == View.VISIBLE) {
//                outputStream.write("--------------------------------\n".getBytes());
//                outputStream.write((centerText(footerLineText, CHARS_PER_LINE) + "\n\n\n").getBytes());
//            }

            String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
            if (!footerLineText.isEmpty() && footerHiddenLine.getVisibility() == View.VISIBLE) {

                outputStream.write(DIVIDER.getBytes());

                // Split by new lines
                String[] lines = footerLineText.split("\n");

                // Print each line centered
                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

            if (isQRChecked) {
                String qrData =
                        "Bill No: " + historyBillNo + "\n" +
                                "Date: " + historyDate + "\n" +
                                "Total: ₹" + grandTotal + "\n" +
                                "Payment: " + paymentMode + "\n" +
                                "Cashier: " + cashiername + "\n" +
                                "Mobile: " + mobileNumber + "\n" +
                                "Items: " + qrItemBuilder.toString();
            }

//            outputStream.write((centerText("Powered By COPIOUS INFOTECH", 32) + "\n\n\n\n\n").getBytes());
//            outputStream.write("\n\n\n\n\n".getBytes());
//            outputStream.write((centerText("Powered By COPIOUS INFOTECH", 32) + "\n").getBytes());

//            outputStream.write((centerText(footer.getText().toString().trim(), 32) + "\n\n\n").getBytes());


            // ⭐ SAFE FOOTER PRINT ⭐
            String footerText = (footer.getText() != null) ? footer.getText().toString().trim() : "";
            if (!footerText.isEmpty() && footerHidden.getVisibility() == View.VISIBLE) {
                outputStream.write("--------------------------------\n".getBytes());
                outputStream.write((centerText(footerText, CHARS_PER_LINE) + "\n").getBytes());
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

    private void printdata(HistoryDetailAdapter adapter) {

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText("|REPRINT BILL|\n", 24, true, false, null);

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText("MITHAI SHOP/ SHOWROOM\n", 24, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        sunmiPrintHelper.setAlign(0);
        String orderNoCompleteHistory = historyOrdNo.getText().toString().trim();
        String billNoCompleteHistory = historyBillNo.getText().toString().trim();
        String tokenNoCompleteHistory = historyTokenNo.getText().toString().trim();
        String dateCompleteHistory = historyDate.getText().toString().trim();
//        String gstStrCompleteHistory = gst.getText().toString().trim();
//        String cgsStrCompleteHistory = cgst.getText().toString().trim();
//        String sgsStrCompleteHistory = sgst.getText().toString().trim();
        String amtIncludeGstStrCompleteHistory = historyIncludingGST.getText().toString().trim();
        String roundAmtStrCompleteHistory = historyFinalAmt.getText().toString().trim();
        String paymentMode = historyPaymentMode.getText().toString().trim();
        String finalPrice = historySettlement.getText().toString().trim();
        String rupeeInwords = historyRupeesWord.getText().toString().trim();
        String cashiername = historyCashierName.getText().toString().trim();
        String mobileNumber = historyMobileNo.getText().toString().trim();

//        double gst = parseDoubleSafe(gstStrCompleteHistory);
//        double cgs = parseDoubleSafe(cgsStrCompleteHistory);
//        double sgs = parseDoubleSafe(sgsStrCompleteHistory);
        double amtIncludeGst = parseDoubleSafe(amtIncludeGstStrCompleteHistory);
        double roundAmt = parseDoubleSafe(roundAmtStrCompleteHistory);

        sunmiPrintHelper.printText(String.format("Order No. :  %s\n", orderNoCompleteHistory), 22, false, false, null);
        sunmiPrintHelper.printText(String.format("Bill No.  :  %s\n", billNoCompleteHistory), 22, false, false, null);
        sunmiPrintHelper.printText(String.format("Token No. :  %s\n", tokenNoCompleteHistory), 22, false, false, null);
        sunmiPrintHelper.printText(String.format("Date      :  %s\n", dateCompleteHistory), 22, false, false, null);

        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText("Description  Qty   Rate   Amount\n", 22, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        double grandTotal = 0;
        StringBuilder qrItemBuilder = new StringBuilder();

        // ✅ Adapter ke list se data lo
        List<History> items = adapter.getHistoryList();  // 👈 Yeh method banani padegi adapter me

        for (History history : items) {
            String description = history.getHistoryProduct();
            double qty = history.getHistoryQuantity();
            double rate = history.getHistoryRate();
            double amount = qty * rate;
            grandTotal += amount;

            String line = String.format("%-12s %6.2f %6.2f %7.2f\n",
                    description.length() > 12 ? description.substring(0, 12) : description,
                    qty,
                    rate,
                    amount);

            sunmiPrintHelper.printText(line, 22, false, false, null);

            qrItemBuilder.append(description.length() > 10 ? description.substring(0, 10) : description)
                    .append(" x").append(qty).append(", ");
        }

        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText(String.format("Total     :          %.2f\n", grandTotal), 24, true, false, null);
//        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
//
//        sunmiPrintHelper.printText("GST%(Base Amt.)    CGST      SGST\n", 22, false, false, null);
//        sunmiPrintHelper.printText(String.format("5%%(%.2f)         %.1f      %.1f\n", gst, cgs, sgs), 22, false, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText(String.format("Amount Including GST:     %.2f\n", amtIncludeGst), 22, false, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText(String.format("Rounded Amount:            %.2f\n", roundAmt), 22, false, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        sunmiPrintHelper.printText("Settlement Details:\n", 22, false, false, null);
        sunmiPrintHelper.printText(
                String.format("%-25s %7.1f\n", paymentMode, roundAmt),
                22, false, false, null
        );

        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText(rupeeInwords + "\n", 22, false, false, null);
        sunmiPrintHelper.printText(String.format("Cashier Name:   %s\n", cashiername), 22, false, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText(String.format("Mobile No.      %s\n", mobileNumber), 22, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText("* Any Reward earned in this Invoice\n", 20, false, false, null);
        sunmiPrintHelper.printText("  will be credited within 24 hours\n", 20, false, false, null);

        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText("THANKS FOR VISITING SHOP\n", 22, true, false, null);
        sunmiPrintHelper.printText("HAVE A NICE DAY\n", 22, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText("Scan below QR to get your bill info\n", 18, true, false, null);
        sunmiPrintHelper.printText("\n", 2, false, false, null);

        String qrData =
                "Bill No: " + historyBillNo + "\n" +
                        "Date: " + historyDate + "\n" +
                        "Total: ₹" + grandTotal + "\n" +
                        "Payment: " + paymentMode + "\n" +
                        "Cashier: " + cashiername + "\n" +
                        "Mobile: " + mobileNumber + "\n" +
                        "Items: " + qrItemBuilder.toString();

        sunmiPrintHelper.printQr(qrData, 2, 2); // Chhoti size ka QR

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText("Powered By COPIOUS INFOTECH\n", 18, true, false, null);
    }

    private String centerText(String text, int width) {
        if (text.length() >= width) return text;
        int leftPadding = (width - text.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < leftPadding; i++) sb.append(" ");
        sb.append(text);
        return sb.toString();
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
        try {
            Drawable drawable = korea.getDrawable();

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

                if (korea.getWidth() == 0 || korea.getHeight() == 0) {
                    Log.w("LOGO_BITMAP", "⚠️ View not measured yet, forcing layout...");
                    korea.measure(
                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                    );
                    korea.layout(0, 0, korea.getMeasuredWidth(), korea.getMeasuredHeight());
                }

                Bitmap bitmap = Bitmap.createBitmap(
                        korea.getWidth(),
                        korea.getHeight(),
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

        // ESC/POS Reset
        buffer.write(new byte[]{0x1B, 0x40});

        // ✅ Print Logo (if enabled)
        if (isCheckBoxLogoPrint) {
            Bitmap logoBitmap = getCompanyLogoBitmap();
            if (logoBitmap != null && !logoBitmap.isRecycled()) {
                byte[] logoBytes = printBitmap(logoBitmap);
                buffer.write(new byte[]{0x1B, 0x61, 0x01}); // center
                buffer.write(logoBytes);
                buffer.write("\n".getBytes());
                buffer.write(new byte[]{0x1B, 0x61, 0x00}); // left
            }
        }

        // Title
        buffer.write((centerText("|REPRINT BILL|", 48) + "\n").getBytes());

        // Restaurant Name Bold + Big
        buffer.write(new byte[]{0x1B, 0x21, 0x10}); // Double Size
        buffer.write(new byte[]{0x1B, 0x45, 0x01}); // Bold ON
        buffer.write((centerText(resroNameHistory.getText().toString().trim(), 48) + "\n").getBytes());
        buffer.write(new byte[]{0x1B, 0x21, 0x00}); // Normal
        buffer.write(new byte[]{0x1B, 0x45, 0x00}); // Bold OFF

        buffer.write((centerText(add.getText().toString().trim(), 48) + "\n").getBytes());

        // ⭐ SAFE HEADER PRINT ⭐
        String headerText = (header.getText() != null) ? header.getText().toString().trim() : "";
        if (!headerText.isEmpty() && header.getVisibility() == View.VISIBLE) {
            buffer.write((centerText(headerText, 48) + "\n").getBytes());
        }

        if(isMobileNoChecked){
            buffer.write((centerText(phoneNo.getText().toString().trim(), 48) + "\n").getBytes());
        }

        if (isGSTChecked) {
            buffer.write(("      GSTIN     :  " + restroGSThISTROY.getText().toString().trim() + "\n").getBytes());
        }
        if (isOrderChecked) {
            buffer.write(("      Order No  :  " + historyOrdNo.getText().toString().trim() + "\n").getBytes());
        }
        if(isMobileNoChecked){
            buffer.write(("      Bill No   :  " + historyBillNo.getText().toString().trim() + "\n").getBytes());
        }

        if (isToeknChecked) {
            buffer.write(("      Token No  :  " + historyTokenNo.getText().toString().trim() + "\n").getBytes());
        }

        buffer.write(("      Date      :  " + historyDate.getText().toString().trim() + "\n").getBytes());

        buffer.write("------------------------------------------------\n".getBytes());
        buffer.write((centerText(restroTypeHistroy.getText().toString().trim(), 48) + "\n").getBytes());
        buffer.write("------------------------------------------------\n".getBytes());

        buffer.write("Description           Qty/kg   Rate     Amount\n".getBytes());
        buffer.write("------------------------------------------------\n".getBytes());


        double grandTotal = 0;
        StringBuilder qrItemBuilder = new StringBuilder();
        List<History> items = adapter.getHistoryList();

        for (History order : items) {
            String description = order.getHistoryProduct();
            double rate = order.getHistoryRate();
            double qty = order.getHistoryQuantity();  // ✅ qty is double here
            double amount = rate * qty;
            grandTotal += amount;

            // ✅ Perfect alignment (SAME AS BLUETOOTH)
            String line = String.format("%-20s %7.3f %7.2f %9.2f\n",
                    (description.length() > 20 ? description.substring(0, 20) : description),
                    qty, rate, amount);
            buffer.write(line.getBytes());

            qrItemBuilder.append(description.length() > 10 ? description.substring(0, 10) : description)
                    .append(" x").append(qty).append(", ");
        }

        buffer.write("------------------------------------------------\n".getBytes());
        buffer.write(String.format("Total:                               %.2f\n", grandTotal).getBytes());
        buffer.write("------------------------------------------------\n".getBytes());

        double roundAmt = parseDoubleSafe(historyFinalAmt.getText().toString().trim());
        String paymentMode = historyPaymentMode.getText().toString().trim();
        String rupeeInwords = historyRupeesWord.getText().toString().trim();
        String cashiername = historyCashierName.getText().toString().trim();
        String mobileNumber = historyMobileNo.getText().toString().trim();

        buffer.write(new byte[]{0x1B, 0x45, 0x01}); // Bold ON
        buffer.write(String.format("Rounded Amount:                      %.2f\n", roundAmt).getBytes());
        buffer.write(new byte[]{0x1B, 0x45, 0x00}); // Bold OFF

        if (isSettlementChecked) {
            buffer.write("------------------------------------------------\n".getBytes());
            buffer.write("Settlement Details:\n".getBytes());
            buffer.write(String.format("%-35s %9.2f\n", paymentMode, roundAmt).getBytes());
        }
        buffer.write("------------------------------------------------\n".getBytes());

        buffer.write((rupeeInwords + "\n").getBytes());
        buffer.write(String.format("Cashier Name : %s\n", cashiername).getBytes());
        buffer.write("------------------------------------------------\n".getBytes());

        if (isMobileNoChecked) {
            buffer.write(String.format("Mobile No.    : %s\n", mobileNumber).getBytes());
            buffer.write("------------------------------------------------\n".getBytes());
        }

        buffer.write((centerText("Price Inclusive Of All Taxes", 48) + "\n").getBytes());
        buffer.write("------------------------------------------------\n".getBytes());
        buffer.write((centerText("THANKS FOR VISITING SHOP", 48) + "\n").getBytes());
        buffer.write((centerText("HAVE A NICE DAY", 48) + "\n").getBytes());
        buffer.write("------------------------------------------------\n".getBytes());

//        buffer.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n").getBytes());
//        buffer.write("\n\n\n".getBytes());

        buffer.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n").getBytes());

        // ⭐ SAFE FOOTER PRINT ⭐
        String footerText = (footer.getText() != null) ? footer.getText().toString().trim() : "";
        if (!footerText.isEmpty() && footerHidden.getVisibility() == View.VISIBLE) {
            buffer.write("----------------------------------------------\n\n\n".getBytes());
            buffer.write((centerText(footerText, 48) + "\n").getBytes());
        }

        buffer.write("\n".getBytes());

        buffer.write(new byte[]{0x1D, 0x56, 0x41, 0x10}); // Cut

        return buffer.toByteArray();
    }

    private String formatOrderWith834(String value) {
        if (value == null) return "";

        // Extract digits only
        String digits = value.replaceAll("\\D+", "");

        // If already starts with 834, return as-is
        if (digits.startsWith("834")) {
            return digits;
        }

        // Otherwise prepend 834
        return "834" + digits;
    }


}
