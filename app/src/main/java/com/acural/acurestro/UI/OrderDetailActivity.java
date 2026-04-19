package com.acural.acurestro.UI;

import static com.acural.acurestro.printerUtils.ESCUtil.printBitmap;

import android.Manifest;
import android.app.AlertDialog;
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
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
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
import android.view.LayoutInflater;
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

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.NumberToWordsConverter;
import com.acural.acurestro.R;
import com.acural.acurestro.adapter.CancelItemAdapter;
import com.acural.acurestro.adapter.OrderDetailAdapter;
import com.acural.acurestro.adminModel.CustomerSync;
import com.acural.acurestro.adminModel.OrderDetailSync;
import com.acural.acurestro.adminModel.OrderItemSync;
import com.acural.acurestro.adminUI.OrderRequest;
import com.acural.acurestro.model.CancelItemRequest;
import com.acural.acurestro.model.CancelItemResponse;
import com.acural.acurestro.model.CancelOrderRequest;
import com.acural.acurestro.model.CancelOrderResponse;
import com.acural.acurestro.model.Order;
import com.acural.acurestro.printerUtils.SunmiPrintHelper;
import com.acural.acurestro.utils.DatabaseHelper;
import com.acural.acurestro.utils.SessionManager;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderDetailActivity extends AppCompatActivity {

    TextView billNo, tokenNo, orderNo, date, totalOrderAmt, orderPaymentMode, orderMobileNo, orderCashierName, orderRupeesWord,
            orderIncludingGST, ORDERfINALaMT, orderSettlement, header, footer, headerLine, footerLine;
    Button rePrintBill, cancelBill;
    TextView detailAd, detailPhoneNo, restroNameDetail, restroGSTdETAIL, restroTypeDetail, detailAdSecond, detailAdThird;
    RecyclerView orderItemRecycler;
    ImageView qrOrderDetail, korea;
    LinearLayout textScan, gstDetail, detailOrder, detailToken, detailMobileNo, settlementHide, hideFooter, hideFooterLine;
    DatabaseHelper databaseHelper;
    OrderDetailAdapter adapter;
    String orderId; // Order ID store karne ke liye
    private boolean isLargeScreen = false;
    private BluetoothAdapter bluetoothAdapter;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_USER_ADDRESS = "userAddress";
    private static final String KEY_USER_OUTLET_ADDRESS = "USER_OUTLET_address";
    private static final String KEY_USER_PHONE_NO = "userPhoneNo";
    private static final String KEY_OUTLET_ID = "outlet_id";
    private SunmiPrintHelper sunmiPrintHelper;
    private static final int REQUEST_ENABLE_BT = 1;
    private boolean isBluetoothConnected = false;
    private static final int REQUEST_BLUETOOTH_CONNECT_PERMISSION = 2;
    private SunmiPrintHelper sunmiPrinterService;
    private OutputStream outputStream;
    private boolean isPrinterConnected = false;
    private BluetoothSocket bluetoothSocket;
    private BluetoothDevice printerDevice;
    private BluetoothDevice innerPrinterDevice;
    List<String> printerNames = new ArrayList<>();
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private boolean isQRChecked = false;
    private boolean isGSTChecked = false;
    private boolean isOrderChecked = false;
    private boolean isToeknChecked = false;
    private boolean isMobileNoChecked = false;
    private boolean isCheckBoxLogoPrint = false;
    private boolean isSettlementChecked = false;
    private static final String KEY_RESTROTYPE = "restroTYPE";
    private static final String KEY_COMPANY_NAME = "companyName";
    private static final String KEY_GST_NO = "gstNo";
    private static final String KEY_COMPANY_LOGO = "companyLogo";
    private static final String KEY_HEADER_TEXT = "header_text";
    private static final String KEY_FOOTER_TEXT = "footer_text";
    private static final String KEY_HEADER_TEMPLATE_TEXT = "headerTemplate_text";
    private static final String KEY_FOOTER_TEMPLATE_TEXT = "footerTemplate_text";
    private static final String KEY_USER_OUTLET_ADDRESS_SECOND = "KEY_USER_OUTLET_ADDRESS_SECOND";
    private static final String KEY_USER_OUTLET_ADDRESS_THIRD = "KEY_USER_OUTLET_ADDRESS_THIRD";
    private static final String ACTION_USB_PERMISSION = "com.acural.acurestro.UI.USB_PERMISSION";
    private UsbManager usbManager;
    private UsbDevice usbDevice;
    private UsbEndpoint usbEndpoint;
    private UsbDeviceConnection usbConnection;
    private UsbInterface usbInterface;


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
            setContentView(R.layout.large_order_detail);
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_order_detail);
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

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();

        for (UsbDevice device : deviceList.values()) {
            Log.d("USB_INFO", "Device Name: " + device.getDeviceName());
            Log.d("USB_INFO", "Vendor ID: " + device.getVendorId());
            Log.d("USB_INFO", "Product ID: " + device.getProductId());
        }

        billNo = findViewById(R.id.txtBillNo);
        tokenNo = findViewById(R.id.txtTokenNo);
        orderNo = findViewById(R.id.txtOrderNo);
        date = findViewById(R.id.txtDate);
        totalOrderAmt = findViewById(R.id.txtTotalRecipt);
        orderPaymentMode = findViewById(R.id.txtPaymentWay);
        orderMobileNo = findViewById(R.id.txtMobileNo);
        orderCashierName = findViewById(R.id.txtorderCashierName);
        orderItemRecycler = findViewById(R.id.rvOrderItem);
        orderRupeesWord = findViewById(R.id.txtOrderRupeesWord);
        orderIncludingGST = findViewById(R.id.txtAmtIncludeGst);
        ORDERfINALaMT = findViewById(R.id.txtRoundedAmt);
        orderSettlement = findViewById(R.id.txtGivenTotalPayment);
        textScan= findViewById(R.id.llScanQR);
        qrOrderDetail = findViewById(R.id.imgQR);
        detailAd= findViewById(R.id.tvRestroDetailAd);
        detailPhoneNo= findViewById(R.id.tvDetailPhoneNo);
        gstDetail= findViewById(R.id.llDetailGstIn);
        detailOrder= findViewById(R.id.llDetailOrder);
        detailToken= findViewById(R.id.detailTokenNo);
        detailMobileNo= findViewById(R.id.llDetailMobile);
        restroNameDetail= findViewById(R.id.tvRestroName);
        restroGSTdETAIL= findViewById(R.id.tvRestroGST);
        restroTypeDetail= findViewById(R.id.tvRestroTypeDetail);
        settlementHide= findViewById(R.id.llSettlementHide);
        korea= findViewById(R.id.imgKorea);
        header= findViewById(R.id.tvRestroDetailHeader);
        footer= findViewById(R.id.tvFooter);
        hideFooter= findViewById(R.id.llFooterHid);
        footerLine= findViewById(R.id.tvFooterHidden);
        headerLine= findViewById(R.id.tvRestroDetailHeaderLine);
        hideFooterLine= findViewById(R.id.llFooterHidden);
        detailAdSecond= findViewById(R.id.tvRestroDetailAdSecond);
        detailAdThird= findViewById(R.id.tvRestroDetailAdThird);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.BLUETOOTH_CONNECT},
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


//        gst= findViewById(R.id.tvGST);
//        ccgst= findViewById(R.id.tvCGST);
//        sgstt= findViewById(R.id.tvSGST);

        rePrintBill = findViewById(R.id.btnPrint);
        cancelBill = findViewById(R.id.btnCancelBill);

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);

        SharedPreferences sharedPreferencess = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        isQRChecked = sharedPreferencess.getBoolean("isqrsChecked", false); // ✅ class-level variable set ho gaya
        boolean isIncludingGSTChecked = sharedPreferencess.getBoolean("isIncludingChecked", false); // default false
        isGSTChecked = sharedPreferencess.getBoolean("isGSTChecked", false);
        isOrderChecked = sharedPreferencess.getBoolean("isOrderChecked", false);
        isToeknChecked = sharedPreferencess.getBoolean("isTokenChecked", false);
        isMobileNoChecked = sharedPreferencess.getBoolean("isMobileNoChecked", false);
        isOrderChecked = sharedPreferencess.getBoolean("isOrderChecked", false);
        isToeknChecked = sharedPreferencess.getBoolean("isTokenChecked", false);
        isCheckBoxLogoPrint = sharedPreferencess.getBoolean("isCheckBoxLogoPrint", false);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String address = prefs.getString(KEY_USER_OUTLET_ADDRESS, "N/A");
        String phone = prefs.getString(KEY_USER_PHONE_NO, "N/A");
        String restroGstNo = prefs.getString(KEY_GST_NO, "N/A");
        String comLogo = prefs.getString(KEY_COMPANY_LOGO, "N/A");
        String headerView = prefs.getString(KEY_HEADER_TEXT, "N/A");
        String footerView = prefs.getString(KEY_FOOTER_TEXT, "N/A");
        String headerLineTwo= prefs.getString(KEY_HEADER_TEMPLATE_TEXT, "N/A");
        String footerLineTwo= prefs.getString(KEY_FOOTER_TEMPLATE_TEXT, "N/A");
        String addressSecond = prefs.getString(KEY_USER_OUTLET_ADDRESS_SECOND, "N/A");
        String addressThird = prefs.getString(KEY_USER_OUTLET_ADDRESS_THIRD, "N/A");

        detailAd.setText(address);
        detailPhoneNo.setText(phone);
        restroGSTdETAIL.setText(restroGstNo);
        header.setText(headerView);
        footer.setText(footerView);
        headerLine.setText(headerLineTwo);
        footerLine.setText(footerLineTwo);
        detailAdSecond.setText(addressSecond);
        detailAdThird.setText(addressThird);

        // SECOND ADDRESS HANDLING
        if (addressSecond != null
                && !addressSecond.trim().isEmpty()
                && !addressSecond.equalsIgnoreCase("null")
                && !addressSecond.equalsIgnoreCase("N/A")) {

            detailAdSecond.setVisibility(View.VISIBLE);
            detailAdSecond.setText(addressSecond);

        } else {
            detailAdSecond.setVisibility(View.GONE);
        }

        // THIRD ADDRESS HANDLING
        if (addressThird != null
                && !addressThird.trim().isEmpty()
                && !addressThird.equalsIgnoreCase("null")
                && !addressThird.equalsIgnoreCase("N/A")) {

            detailAdThird.setVisibility(View.VISIBLE);
            detailAdThird.setText(addressThird);

        } else {
            detailAdThird.setVisibility(View.GONE);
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
            hideFooterLine.setVisibility(View.GONE);
        } else {
            footerLine.setVisibility(View.VISIBLE);
            hideFooterLine.setVisibility(View.VISIBLE);
        }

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

        if (isOrderChecked) {
            detailOrder.setVisibility(View.VISIBLE);
        } else {
            detailOrder.setVisibility(View.GONE);
        }

        if (isToeknChecked) {
            detailToken.setVisibility(View.VISIBLE);
        } else {
            detailToken.setVisibility(View.GONE);
        }

        if (isMobileNoChecked) {
            detailMobileNo.setVisibility(View.VISIBLE);
        } else {
            detailMobileNo.setVisibility(View.GONE);
        }

        if (isQRChecked) {
            qrOrderDetail.setVisibility(View.VISIBLE);
        } else {
            qrOrderDetail.setVisibility(View.GONE);
        }

        if (textScan != null) {
            textScan.setVisibility(isQRChecked ? View.VISIBLE : View.GONE);
        }

        if (isIncludingGSTChecked) {
            orderIncludingGST.setVisibility(View.VISIBLE);
        } else {
            orderIncludingGST.setVisibility(View.GONE);
        }

        if (isGSTChecked) {
            gstDetail.setVisibility(View.VISIBLE);
        } else {
            gstDetail.setVisibility(View.GONE);
        }

        if (isGSTChecked) {
            detailOrder.setVisibility(View.VISIBLE);
        } else {
            detailOrder.setVisibility(View.GONE);
        }

        if (isGSTChecked) {
            detailToken.setVisibility(View.VISIBLE);
        } else {
            detailToken.setVisibility(View.GONE);
        }

        if (isSettlementChecked) {
            settlementHide.setVisibility(View.VISIBLE);
        } else {
            settlementHide.setVisibility(View.GONE);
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
            hideFooter.setVisibility(View.GONE);
        } else {
            footer.setVisibility(View.VISIBLE);
            hideFooter.setVisibility(View.VISIBLE);
        }

        databaseHelper = new DatabaseHelper(this);
        orderId = getIntent().getStringExtra("ORDER_ID");

        if (ReciptActivity.qrBitmap != null) {
            qrOrderDetail.setImageBitmap(ReciptActivity.qrBitmap);
        }

        if (orderId != null) {
            List<Order> orderList = databaseHelper.getOrdersByOrderNo(orderId);
            if (!orderList.isEmpty()) {
                Order order = orderList.get(0);

                billNo.setText(order.getBillNo());
                tokenNo.setText(order.getTokenNo());
                orderNo.setText(order.getOrderNo());
                date.setText(order.getDate()); // Order ka date aur time TextView me set kiya
                totalOrderAmt.setText(String.valueOf(order.getTotalAmountWithoutGST()));
                orderPaymentMode.setText(order.getPaymentMode());
                orderMobileNo.setText(order.getCustomerMobileNo());
                orderCashierName.setText(order.getOrderCashierName());
                orderRupeesWord.setText(order.getRupeeInWords());
                orderIncludingGST.setText(String.valueOf(order.getIncludeGST()));
                ORDERfINALaMT.setText(String.valueOf(order.getFinalAmt()));
                orderSettlement.setText(String.valueOf(order.getSettleAmt()));

                adapter = new OrderDetailAdapter(this, orderList);
                orderItemRecycler.setLayoutManager(new LinearLayoutManager(this));
                orderItemRecycler.setNestedScrollingEnabled(false);
                orderItemRecycler.setHasFixedSize(false); // important if height varies
                orderItemRecycler.setAdapter(adapter);

            }
        }

        cancelBill.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(OrderDetailActivity.this);
            LayoutInflater inflater = getLayoutInflater();
            View dialogView = inflater.inflate(R.layout.cancel_option_dialog, null);
            builder.setView(dialogView);

            AlertDialog dialog = builder.create();

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            dialog.setCancelable(false); // Optional
            dialog.show();

            // ✅ Views
            TextView tvCancelItems = dialogView.findViewById(R.id.tvCancelItems);
            TextView tvCancelWholeBill = dialogView.findViewById(R.id.tvCancelWholeBill);
            ImageView btnClose = dialogView.findViewById(R.id.btnItemClose);

            tvCancelItems.setOnClickListener(view -> {
                String orderTime = date.getText().toString().trim();
                if (isWithinOneHour(orderTime)) {
                    dialog.dismiss();
                    showItemCancelDialog();
                } else {
                    Toast.makeText(OrderDetailActivity.this, "⏳ Time out! Can't cancel items.", Toast.LENGTH_SHORT).show();
                }
            });

            tvCancelWholeBill.setOnClickListener(view -> {
                dialog.dismiss();
                cancelWholeBill();
            });

            btnClose.setOnClickListener(view -> dialog.dismiss());
        });


//        cancelBill.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Toast.makeText(OrderDetailActivity.this, "Can't cancel order, contact admin", Toast.LENGTH_SHORT).show();
//            }
//        });


        rePrintBill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                String selectedSize = preferences.getString("printerSize", "2inch");
                String printerType = preferences.getString("printerType", "bluetooth"); // bluetooth or usb


                showDialog("Your order is done. Congratulations!", true);

//
//                if (selectedSize.equals("2inch")) {
//                    if (isLargeScreen) {
//                        printTestReceiptCompleted();
//                    } else {
//                        printdata(adapter);
//                    }
//                } else if (selectedSize.equals("3inch")) {
//                    printTestReceiptThreeInchCompleted();
//                } else {
//                    Toast.makeText(OrderDetailActivity.this, "Please select a print size", Toast.LENGTH_SHORT).show();
//                    return;
//                }



                // 🔁 Print logic based on saved printerType and printerSize
//                if (printerType.equals("bluetooth")) {
//                    if (selectedSize.equals("2inch")) {
//                        if (isLargeScreen) {
//                            printTestReceiptCompleted(); // For 2-inch, large screen
//                        } else {
//                            printdata(adapter); // For 2-inch, normal
//                        }
//                    } else if (selectedSize.equals("3inch")) {
//                        printTestReceiptThreeInchCompleted(); // For 3-inch Bluetooth
//                    } else {
//                        Toast.makeText(OrderDetailActivity.this, "Please select a print size", Toast.LENGTH_SHORT).show();
//                        rePrintBill.setEnabled(true);
//                        return;
//                    }
//                } else if (printerType.equals("usb")) {
//                    findUsbPrinterAndRequestPermission(); // USB print call
//                } else {
//                    Toast.makeText(OrderDetailActivity.this, "Please select printer type in settings", Toast.LENGTH_SHORT).show();
//                    rePrintBill.setEnabled(true);
//                    return;
//                }

                // 🔁 Unified Print logic based on saved printerType and printerSize
                if (printerType.equals("bluetooth")) {
                    if (selectedSize.equals("2inch")) {
                        printTestReceiptCompleted(); // ✅ Always call for 2-inch
                    } else if (selectedSize.equals("3inch")) {
                        printTestReceiptThreeInchCompleted(); // ✅ 3-inch Bluetooth
                    } else {
                        Toast.makeText(OrderDetailActivity.this, "Please select a print size", Toast.LENGTH_SHORT).show();
                        rePrintBill.setEnabled(true);
                        return;
                    }
                } else if (printerType.equals("usb")) {
                    findUsbPrinterAndRequestPermission(); // ✅ USB print
                } else if (printerType.equals("sunmi")) {
                    printdata(adapter); // ✅ Sunmi print call
                } else {
                    Toast.makeText(OrderDetailActivity.this, "Please select printer type in settings", Toast.LENGTH_SHORT).show();
                    rePrintBill.setEnabled(true);
                    return;
                }


                syncOrderToServer(); // 👈 Yeh line add karo

            }
        });


        SharedPreferences prefss = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String restroName = prefss.getString(KEY_COMPANY_NAME, "N/A");
        String restroGstNDo = prefs.getString(KEY_GST_NO, "N/A");
        String restroType = prefs.getString(KEY_RESTROTYPE, "N/A");

        restroNameDetail.setText(restroName);
        restroGSTdETAIL.setText(restroGstNDo);
        restroTypeDetail.setText(restroType);

        loadOrderItemsFromDatabase();   // reload from DB
        recalculateTotals();            // update UI
        adapter.notifyDataSetChanged(); // reflect red items

        sunmiPrintHelper = SunmiPrintHelper.getInstance();
        sunmiPrinterService = SunmiPrintHelper.getInstance();
        sunmiPrintHelper.initSunmiPrinterService(this);
        sunmiPrintHelper.initPrinter();

    }


    private void syncOrderToServer() {
        List<Order> orderList = adapter.getOrderList();
        if (orderList == null || orderList.isEmpty()) return;

        List<OrderItemSync> itemList = new ArrayList<>();
        double finalAmount = 0.0;
        double includingGST = 0.0;

        Order baseOrder = null; // will hold first non-cancelled order

        for (Order order : orderList) {
            if (order.isMarkedCancelled()) continue;

            if (baseOrder == null) baseOrder = order; // first valid order

            double productTotalAmount = order.getRate() * order.getQuantity();
            double gstPercent = 5.0;
            double baseAmount = productTotalAmount / (1 + gstPercent / 100);
            baseAmount = Math.round(baseAmount * 100.0) / 100.0;

            finalAmount += productTotalAmount;
            includingGST += productTotalAmount;

            OrderItemSync item = new OrderItemSync(
                    order.getProduct(),         // ✅ product_name
                    order.getQuantity(),        // ✅ quantity
                    order.getProductID(),       // ✅ 🔁 move productID to 3rd
                    order.getRate(),            // ✅ product_price
                    productTotalAmount,         // ✅ total_amount_with_gst
                    baseAmount
            );

            itemList.add(item);
        }

        if (baseOrder == null) {
            Log.e("SYNC_ERROR", "No valid order items to sync");
            return;
        }

        finalAmount = Math.round(finalAmount * 100.0) / 100.0;
        includingGST = Math.round(includingGST * 100.0) / 100.0;

        // collect all fields from baseOrder dynamically
        String orderNoStr = baseOrder.getOrderNo();
        String billNoStr = baseOrder.getBillNo();
        String tokenNoStr = baseOrder.getTokenNo();
        String invoiceNoStr = baseOrder.getInvoiceNo();
        String customerNameStr = baseOrder.getcustomerName();
        String customerPhoneStr = baseOrder.getCustomerMobileNo();
        String cashierNameStr = baseOrder.getOrderCashierName();
        String rupeesInWordsStr = baseOrder.getRupeeInWords();
        String paymentModeStr = baseOrder.getPaymentMode();
        String paymentStatusStr = baseOrder.getPaymentStatus();
        String orderDateStr = baseOrder.getDate();

        SessionManager sessionManager = new SessionManager(this);
        String userId = sessionManager.getUserId();

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String outletId = prefs.getString(KEY_OUTLET_ID, "");  // "" fallback

        if (userId == null || userId.isEmpty()) {
            userId = "1";
            Log.w("SYNC_FIX", "⚠️ userId was empty, setting default: 1");
        }

        // 🔥 NEW CUSTOMER OBJECT — BASE ORDER SE VALUES
        CustomerSync customerSync = new CustomerSync(
                baseOrder.getcustomerName(),
                baseOrder.getCustomerEmail(),
                baseOrder.getCustomerMobileNo(),
                baseOrder.getCustomerAddress(),
                baseOrder.getCustomerNote(),
                baseOrder.getCustomerBirthDate(),
                baseOrder.getCustomerAnniversary()
        );

        OrderDetailSync orderDetail = new OrderDetailSync(
                orderNoStr,
                userId,
                billNoStr,
                tokenNoStr,
                orderDateStr,
                invoiceNoStr,
                customerNameStr == null ? "N/A" : customerNameStr,
                customerPhoneStr == null || customerPhoneStr.isEmpty() ? "N/A" : customerPhoneStr,
                paymentModeStr,
                paymentStatusStr,
                cashierNameStr,
                rupeesInWordsStr,
                includingGST,
                finalAmount,
                itemList,
                customerSync,        // 🔥 NEW CUSTOMER FIELD
                outletId
        );

        List<OrderDetailSync> orders = new ArrayList<>();
        orders.add(orderDetail);

        OrderRequest request = new OrderRequest(orders);


        ApiInterface apiService = RetrofitClient.getApiService();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Log.d("FINAL_JSON", gson.toJson(request));

        Call<ResponseBody> call = apiService.syncOrders(request);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Log.d("SYNCC", "✅ Order synced successfully");
                } else {
                    Log.e("SYNCC", "❌ Failed with code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e("SYNCC", "❌ Sync error: " + t.getMessage());
            }
        });
    }


    //fix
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


    private void showDialog(String message, boolean goToHome) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setMessage(message);
        builder.setCancelable(false);
        builder.setPositiveButton("OK", (dialog, which) -> {
            dialog.dismiss();

            //FOR CLEAR
            if (goToHome) {
                Intent intent = new Intent(OrderDetailActivity.this, StartOrderActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK); // clear stack
                intent.putExtra("CLEAR_CART", true); // flag to clear cart
                startActivity(intent);
                finish();
                Log.d("NAV_CHECK", "Going to StartOrderActivity instead of Home");
            }

        });
        builder.show();
    }


    private void cancelWholeBill() {
        String orderTime = date.getText().toString().trim();
        if (isWithinOneHour(orderTime)) {

            // Cancel order via API first
            callCancelOrderAPI(orderNo.getText().toString().trim());
        } else {
            Toast.makeText(this, "Time out! Can't cancel this order.", Toast.LENGTH_SHORT).show();
        }
    }


    private void callCancelOrderAPI(String orderId) {

        Log.d("APIOrder", "Sending order_no: " + orderId);

        ApiInterface api = RetrofitClient.getClient().create(ApiInterface.class);
        CancelOrderRequest request = new CancelOrderRequest(orderId);

        Call<CancelOrderResponse> call = api.cancelOrder(orderId);

        Log.d("APIOrder", "Calling cancelOrder API with order_no = " + orderId);

        call.enqueue(new Callback<CancelOrderResponse>() {
            @Override
            public void onResponse(Call<CancelOrderResponse> call, Response<CancelOrderResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    Log.d("APIOrder", "Order cancelled successfully");

                    databaseHelper.updateOrderStatus(orderId, "Cancelled");
                    Intent intent = new Intent(OrderDetailActivity.this, RecentOrderActivity.class);
                    intent.putExtra("REFRESH_TAB", "Cancelled");
                    startActivity(intent);
                    finish();
                } else {
                    Log.e("APIOrder", "Error code: " + response.code());
                    try {
                        if (response.errorBody() != null) {
                            Log.e("APIOrder", "Error body: " + response.errorBody().string());
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    Toast.makeText(OrderDetailActivity.this, "Failed to cancel order!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<CancelOrderResponse> call, Throwable t) {
                Toast.makeText(OrderDetailActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("APIOrder", "Order cancellation error: " + t.getMessage());
            }
        });
    }


    private void showItemCancelDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_cancel_items, null);
        RecyclerView itemRecycler = dialogView.findViewById(R.id.cancelItemRecycler);
        Button btnDone = dialogView.findViewById(R.id.btnCancelDone);
        ImageView closeDialog= dialogView.findViewById(R.id.btnItmClose);

        List<Order> orderList = adapter.getOrderList();  // 👈 existing items
        CancelItemAdapter cancelAdapter = new CancelItemAdapter(this, orderList);
        itemRecycler.setLayoutManager(new LinearLayoutManager(this));
        itemRecycler.setAdapter(cancelAdapter);

        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        dialog.show();

        closeDialog.setOnClickListener(v -> dialog.dismiss());

        btnDone.setOnClickListener(v -> {

            List<Order> selectedItems = cancelAdapter.getSelectedItems();

            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "Please select at least one item", Toast.LENGTH_SHORT).show();
                return; // stop execution
            }

            for (Order item : selectedItems) {

                databaseHelper.markItemCancelled(orderId, item.getProduct());
                databaseHelper.updateItemStatus(orderId, item.getProduct(), "Cancelled");


                // ✅ Server pe bhi cancel
                callCancelItemAPI(orderId, item.getProduct());
            }

            loadOrderItemsFromDatabase(); // 🧠 re-fetch full list from DB with new cancel_flag
            recalculateTotals();          // 🧠 update all amounts
            adapter.notifyDataSetChanged();

            dialog.dismiss();
        });

    }



    private void callCancelItemAPI(String orderId, String productName) {
        ApiInterface api = RetrofitClient.getClient().create(ApiInterface.class);

        // 1 item ka list banana hai
        List<CancelItemRequest.Item> items = new ArrayList<>();
        items.add(new CancelItemRequest.Item(productName));

        // request model create
        CancelItemRequest request = new CancelItemRequest(orderId, items);

        Call<CancelItemResponse> call = api.cancelItemOrders(request);

        call.enqueue(new Callback<CancelItemResponse>() {
            @Override
            public void onResponse(Call<CancelItemResponse> call, Response<CancelItemResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d("API_CANCEL", "✅ Server response: " + response.body().getMessage());
                    Log.d("API_CANCEL", "✅ Cancelled on server: " + productName);
                    // ✅ Update cancel_flag = "1" in DB
                    databaseHelper.updateCancelFlagToSynced(orderId, productName);
                    showSuccessDialog();
                } else {
                    Log.e("API", "❌ Server error");
                }
            }

            @Override
            public void onFailure(Call<CancelItemResponse> call, Throwable t) {
                Log.e("API", "❌ Failed: " + t.getMessage());
            }
        });
    }


    private void showSuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_item_deleted, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();
        dialog.setCancelable(false); // prevent accidental dismiss
        dialog.show();

        Button btnReprint = view.findViewById(R.id.btnReprint);
        Button btnGoHome = view.findViewById(R.id.btnGoHome);
        ImageView closeDialog= view.findViewById(R.id.btnItmsClose);

        closeDialog.setOnClickListener(v -> dialog.dismiss());

        btnReprint.setOnClickListener(v -> {
            dialog.dismiss();
            rePrintBill.callOnClick(); // same as clicking rePrintBill button
        });

        btnGoHome.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(OrderDetailActivity.this, StartOrderActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.putExtra("CLEAR_CART", true);
            startActivity(intent);
            finish();
        });
    }


    private void loadOrderItemsFromDatabase() {
        List<Order> orderList = databaseHelper.getOrdersByOrderNo(orderId); // ✅ Use DB helper
        adapter.setOrderList(orderList); // ✅ Show in adapter
        recalculateTotals(); // ✅ Update totals after reload
        adapter.notifyDataSetChanged(); // ✅ Refresh UI
    }




    private void recalculateTotals() {
        double total = 0;
        List<Order> currentItems = adapter.getOrderList();

        for (Order item : currentItems) {
            if (!item.isMarkedCancelled()) {
                total += item.getQuantity() * item.getRate();
            }
        }

        double roundedTotal = Math.round(total);
        String totalInWords = NumberToWordsConverter.convert((int) roundedTotal) + " Only";

        totalOrderAmt.setText(String.format("%.2f", total));
        ORDERfINALaMT.setText(String.format("%.2f", roundedTotal));
        orderSettlement.setText(String.format("%.2f", roundedTotal));
        orderRupeesWord.setText(totalInWords);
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
        disconnectBluetooth();
    }



    private void printTestReceiptThreeInchCompleted() {
        try {
            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

            final int CHARS_PER_LINE = 48;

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

            outputStream.write((centerText("|REPRINT BILL|", 48) + "\n").getBytes());

            outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Set double height and width
            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write((centerText(restroNameDetail.getText().toString().trim(), 48) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x21, 0x00});
            outputStream.write(new byte[]{0x1B, 0x45, 0x00});

            outputStream.write((centerText(detailAd.getText().toString().trim(), 48) + "\n").getBytes());

            // Print Second Address only if visible
            if (detailAdSecond.getVisibility() == View.VISIBLE) {
                String second = detailAdSecond.getText().toString().trim();
                if (!second.isEmpty()) {
                    outputStream.write((centerText(second, 48) + "\n").getBytes());
                }
            }

            // Print Third Address only if visible
            if (detailAdThird.getVisibility() == View.VISIBLE) {
                String third = detailAdThird.getText().toString().trim();
                if (!third.isEmpty()) {
                    outputStream.write((centerText(third, 48) + "\n").getBytes());
                }
            }



            // ⭐ SAFE HEADER PRINT ⭐
            String headerText = (header.getText() != null) ? header.getText().toString().trim() : "";
            if (!headerText.isEmpty() && header.getVisibility() == View.VISIBLE) {
                outputStream.write((centerText(headerText, 48) + "\n").getBytes());
            }

            // ⭐ WRAPPED HEADER LINE PRINT ⭐
            String headerLineText = (headerLine.getText() != null) ? headerLine.getText().toString().trim() : "";
            if (!headerLineText.isEmpty() && headerLine.getVisibility() == View.VISIBLE) {

                String[] lines = headerLineText.split("\n");
                // Print each line centered
                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

            if(isMobileNoChecked){
                outputStream.write((centerText(detailPhoneNo.getText().toString().trim(), 48) + "\n").getBytes());
            }

            if (isGSTChecked) {
                outputStream.write(("      GSTIN     :  " + restroGSTdETAIL.getText().toString().trim() + "\n").getBytes());
            }

            if (isOrderChecked) {
                outputStream.write(("      Order No  :  " + orderNo.getText().toString().trim() + "\n").getBytes());
            }

            outputStream.write(("      Bill No   :  " + billNo.getText().toString().trim() + "\n").getBytes());

            if (isToeknChecked) {
                outputStream.write(("      Token No  :  " + tokenNo.getText().toString().trim() + "\n").getBytes());
            }

            outputStream.write(("      Date      :  " + date.getText().toString().trim() + "\n").getBytes());

            outputStream.write("------------------------------------------------\n".getBytes());

            outputStream.write((centerText(restroTypeDetail.getText().toString().trim(), 48) + "\n").getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

            outputStream.write("Description             Qty   Rate     Amount\n".getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

            double grandTotal = 0;
            StringBuilder qrItemBuilder = new StringBuilder();
            List<Order> items = adapter.getOrderList();

            for (Order order : items) {
                // ❌ Skip cancelled/red items
                if (order.isMarkedCancelled()) continue;

                String description = order.getProduct();
                double rate = order.getRate();
                double  qty = order.getQuantity();
                double amount = rate * qty;
                grandTotal += amount;

                // ✅ Print only non-cancelled
                String line = String.format("%-20s %7.3f %7.2f %9.2f\n",
                        description.length() > 20 ? description.substring(0, 20) : description,
                        qty, rate, amount);
                outputStream.write(line.getBytes());

                qrItemBuilder.append(description.length() > 10 ? description.substring(0, 10) : description)
                        .append(" x").append(qty).append(", ");
            }


            outputStream.write("------------------------------------------------\n".getBytes());
            outputStream.write(String.format("Total:                                %.2f\n", grandTotal).getBytes());
            outputStream.write("------------------------------------------------\n".getBytes());

//            double roundAmt = parseDoubleSafe(ORDERfINALaMT.getText().toString().trim());
            String roundAmtText = ORDERfINALaMT.getText().toString().trim().replace(",", "");
            double roundAmt = parseDoubleSafe(roundAmtText);
            String paymentMode = orderPaymentMode.getText().toString().trim();
            String rupeeInwords = orderRupeesWord.getText().toString().trim();
            String cashiername = orderCashierName.getText().toString().trim();
            String mobileNumber = orderMobileNo.getText().toString().trim();

            // Bold
            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write(String.format("Rounded Amount:                       %.2f\n", roundAmt).getBytes());
            outputStream.write(new byte[]{0x1B, 0x45, 0x00});
            outputStream.write("------------------------------------------------\n".getBytes());

            if(isSettlementChecked){
                outputStream.write("Settlement Details:\n".getBytes());
                outputStream.write(String.format("%-35s %9.2f\n", paymentMode, roundAmt).getBytes());
                outputStream.write("------------------------------------------------\n".getBytes());
            }

            outputStream.write((rupeeInwords + "\n").getBytes());
            outputStream.write(String.format("Cashier Name : %s\n", cashiername).getBytes());

            outputStream.write("------------------------------------------------\n".getBytes());

            if (isMobileNoChecked) {
                outputStream.write(String.format("Mobile No.    : %s\n", mobileNumber).getBytes());
                outputStream.write("------------------------------------------------\n".getBytes());
            }

            outputStream.write((centerText("Price Inclusive Of All Taxes", 48) + "\n").getBytes());

            String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
            if (!footerLineText.isEmpty() && hideFooterLine.getVisibility() == View.VISIBLE) {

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

//            outputStream.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n\n\n\n\n").getBytes());
//            outputStream.write("\n\n\n\n\n".getBytes());

//            outputStream.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n").getBytes());

            // ⭐ SAFE FOOTER PRINT ⭐
            String footerText = (footer.getText() != null) ? footer.getText().toString().trim() : "";
            if (!footerText.isEmpty() && hideFooter.getVisibility() == View.VISIBLE) {
                outputStream.write("------------------------------------------------\n".getBytes());
                outputStream.write((centerText(footerText, 48) + "\n").getBytes());
            }


            outputStream.write("\n\n".getBytes());
            outputStream.flush();

            Toast.makeText(this, "Printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }


    private void printTestReceiptCompleted() {
        try {
            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

            final int CHARS_PER_LINE = 32;
            final String DIVIDER = "--------------------------------\n";


            if (isCheckBoxLogoPrint) {
                Bitmap logoBitmap = getCompanyLogoBitmap();
                if (logoBitmap != null && !logoBitmap.isRecycled()) {

                    // ✅ Create padded bitmap for manual centering
                    Bitmap centeredBitmap = getCenteredLogoBitmap(logoBitmap, 384);
                    byte[] logoBytes = printBitmap(centeredBitmap); // your existing ESC/POS raster print method

                    outputStream.write(logoBytes);
                    outputStream.write(new byte[]{0x0A});
                }
            }

            outputStream.write((centerText("|REPRINT BILL|", 32) + "\n").getBytes());

            outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Set double height and width
            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write((centerText(restroNameDetail.getText().toString().trim(), 32) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x21, 0x00});
            outputStream.write(new byte[]{0x1B, 0x45, 0x00});

            String addressText = detailAd.getText().toString().trim();
            printWrappedCenteredText(addressText, CHARS_PER_LINE, outputStream);

            // Print Second Address only if visible
            if (detailAdSecond.getVisibility() == View.VISIBLE) {
                String addressSecondText = detailAdSecond.getText().toString().trim();
                if (!addressSecondText.isEmpty()) {
                    printWrappedCenteredText(addressSecondText, CHARS_PER_LINE, outputStream);
                }
            }

            // Print Third Address only if visible
            if (detailAdThird.getVisibility() == View.VISIBLE) {
                String addressThirdText = detailAdThird.getText().toString().trim();
                if (!addressThirdText.isEmpty()) {
                    printWrappedCenteredText(addressThirdText, CHARS_PER_LINE, outputStream);
                }
            }


            // ⭐ SAFE HEADER PRINT ⭐
            String headerText = (header.getText() != null) ? header.getText().toString().trim() : "";
            if (!headerText.isEmpty() && header.getVisibility() == View.VISIBLE) {
                outputStream.write((centerText(header.getText().toString().trim(), 32) + "\n").getBytes());
            }


            // ⭐ WRAPPED HEADER LINE PRINT ⭐
            String headerLineText = (headerLine.getText() != null) ? headerLine.getText().toString().trim() : "";
            if (!headerLineText.isEmpty() && headerLine.getVisibility() == View.VISIBLE) {

                String[] lines = headerLineText.split("\n");
                // Print each line centered
                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

//            // ⭐ SAFE HEADER PRINT ⭐
//            String headerLineText = (headerLine.getText() != null) ? headerLine.getText().toString().trim() : "";
//            if (!headerLineText.isEmpty() && headerLine.getVisibility() == View.VISIBLE) {
//                outputStream.write((centerText(headerLine.getText().toString().trim(), 32) + "\n").getBytes());
//            }

            if(isMobileNoChecked){
                outputStream.write((centerText(detailPhoneNo.getText().toString().trim(), 32) + "\n").getBytes());
            }


            if ((isGSTChecked)){
                outputStream.write(("GSTIN.    :  " + restroGSTdETAIL.getText().toString().trim() + "\n").getBytes());
            }

            // Order Info

            if(isOrderChecked){
                outputStream.write(("Order No. :  " + orderNo.getText().toString().trim() + "\n").getBytes());
            }

            outputStream.write(("Bill No.  :  " + billNo.getText().toString().trim() + "\n").getBytes());

            if(isToeknChecked){
                outputStream.write(("Token No. :  " + tokenNo.getText().toString().trim() + "\n").getBytes());
            }

            outputStream.write(("Date      :  " + date.getText().toString().trim() + "\n").getBytes());

            outputStream.write("--------------------------------\n".getBytes());

            outputStream.write((centerText(restroTypeDetail.getText().toString().trim(), 32) + "\n").getBytes());

            outputStream.write("--------------------------------\n".getBytes());
            outputStream.write("Item        Qty/kg   Rate   Amount\n".getBytes());
            outputStream.write("--------------------------------\n".getBytes());

            double grandTotal = 0;
            StringBuilder qrItemBuilder = new StringBuilder();
            List<Order> items = adapter.getOrderList();

            for (Order order : items) {
                // ❌ Skip if item is marked cancelled
                if (order.isMarkedCancelled()) continue;

                String description = order.getProduct();
                double rate = order.getRate();
                double  qty = order.getQuantity();
                double amount = rate * qty;
                grandTotal += amount;

                String line = String.format("%-12s %6.3f %6.2f %7.2f\n",
                        description.length() > 12 ? description.substring(0, 12) : description,
                        qty, rate, amount);

                outputStream.write(line.getBytes());

                qrItemBuilder.append(description.length() > 10 ? description.substring(0, 10) : description)
                        .append(" x").append(qty).append(", ");
            }


            outputStream.write("--------------------------------\n".getBytes());
            outputStream.write(String.format("Total:                   %.2f\n", grandTotal).getBytes());
            outputStream.write("--------------------------------\n".getBytes());

            double amtIncludeGst = parseDoubleSafe(orderIncludingGST.getText().toString().trim());
            String roundAmtText = ORDERfINALaMT.getText().toString().trim().replace(",", "");
            double roundAmt = parseDoubleSafe(roundAmtText);
            String paymentMode = orderPaymentMode.getText().toString().trim();
            String rupeeInwords = orderRupeesWord.getText().toString().trim();
            String cashiername = orderCashierName.getText().toString().trim();
            String mobileNumber = orderMobileNo.getText().toString().trim();
//
//            outputStream.write(String.format("Amount Including All GST:   %.2f\n", amtIncludeGst).getBytes());
//            outputStream.write("--------------------------------\n".getBytes());


            // Enable bold
            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write(String.format("Rounded Amount:          %.2f\n", roundAmt).getBytes());
            // Disable bold after
            outputStream.write(new byte[]{0x1B, 0x45, 0x00});
            outputStream.write("--------------------------------\n".getBytes());

            if(isSettlementChecked){
                outputStream.write("Settlement Details:\n".getBytes());
                outputStream.write(String.format("%-23s %7.2f\n", paymentMode, roundAmt).getBytes());
                outputStream.write("--------------------------------\n".getBytes());
            }

            printLongText(rupeeInwords, CHARS_PER_LINE);
            outputStream.write(String.format("Cashier Name:   %s\n", cashiername).getBytes());
            outputStream.write("--------------------------------\n".getBytes());


            if(isMobileNoChecked){
                outputStream.write(String.format("Mobile No.      %s\n", mobileNumber).getBytes());
                outputStream.write("--------------------------------\n".getBytes());
            }


            outputStream.write((centerText("Price Inclusive Of All Taxes", 32) + "\n").getBytes());

//            outputStream.write("--------------------------------\n".getBytes());
//            outputStream.write("* Any Reward earned in this Invoice\n".getBytes());
//            outputStream.write("  will be credited within 24 hours\n".getBytes());
//            outputStream.write("--------------------------------\n".getBytes());

            // ⭐ SAFE FOOTER PRINT ⭐
            String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
            if (!footerLineText.isEmpty() && hideFooterLine.getVisibility() == View.VISIBLE) {

                outputStream.write(DIVIDER.getBytes());

                // Split by new lines
                String[] lines = footerLineText.split("\n");

                // Print each line centered
                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

//            outputStream.write("--------------------------------\n".getBytes());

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

//            outputStream.write((centerText("Powered By COPIOUS INFOTECH",32) + "\n\n\n\n\n").getBytes());
//            outputStream.write("\n\n\n\n\n".getBytes());
//            outputStream.write((centerText("Powered By COPIOUS INFOTECH",32) + "\n").getBytes());

            // ⭐ SAFE FOOTER PRINT ⭐
            String footerText = (footer.getText() != null) ? footer.getText().toString().trim() : "";
            if (!footerText.isEmpty() && hideFooter.getVisibility() == View.VISIBLE) {
                outputStream.write("--------------------------------\n".getBytes());
                outputStream.write((centerText(footerText, CHARS_PER_LINE) + "\n").getBytes());
            }

//            // ⭐ SAFE FOOTER PRINT ⭐
//            String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
//            if (!footerLineText.isEmpty() && hideFooterLine.getVisibility() == View.VISIBLE) {
//                outputStream.write("--------------------------------\n".getBytes());
//                outputStream.write((centerText(footerLineText, CHARS_PER_LINE) + "\n\n\n").getBytes());
//            }

            outputStream.write("\n\n".getBytes());
            outputStream.flush();

            Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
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

    private void printLongText(String text, int maxCharsPerLine) throws IOException {
        while (text.length() > 0) {
            String line = text.length() > maxCharsPerLine ? text.substring(0, maxCharsPerLine) : text;
            outputStream.write((line + "\n").getBytes());
            text = text.length() > maxCharsPerLine ? text.substring(maxCharsPerLine) : "";
        }
    }

    private void printdata(OrderDetailAdapter adapter) {

        String detailRestroNum = detailPhoneNo.getText().toString().trim();
        String detailRestroA = detailAd.getText().toString().trim();
        String restroN = restroNameDetail.getText().toString().trim();
        String orderNoComplete = orderNo.getText().toString().trim();
        String billNoComplete = billNo.getText().toString().trim();
        String tokenNoComplete = tokenNo.getText().toString().trim();
        String dateComplete = date.getText().toString().trim();
        String gstNo = restroGSTdETAIL.getText().toString().trim();
        String restroType = restroTypeDetail.getText().toString().trim();

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText("|REPRINT BILL|\n", 24, true, false, null);

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText(restroN+"\n", 30, true, false, null);

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText(detailRestroA + "\n", 22, false, false, null); // 👈 Address in new line

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText(detailRestroNum + "\n", 22, false, false, null); // 👈 Phone in new line

        if (isGSTChecked){
            sunmiPrintHelper.setAlign(1);
            sunmiPrintHelper.printText(String.format("GSTIN:     \n", gstNo), 22, false, false, null);
        }


        if(isOrderChecked){
            sunmiPrintHelper.printText(String.format("Order No. :  %s\n", orderNoComplete), 22, false, false, null);
        }

        sunmiPrintHelper.setAlign(0);
        sunmiPrintHelper.printText(String.format("Bill No.  :  %s\n", billNoComplete), 22, false, false, null);

        if(isToeknChecked){
            sunmiPrintHelper.printText(String.format("Token No. :  %s\n", tokenNoComplete), 22, false, false, null);
        }

        sunmiPrintHelper.setAlign(0);
        sunmiPrintHelper.printText(String.format("Date      :  %s\n", dateComplete), 22, false, false, null);

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText(restroType + "\n", 22, true, false, null); // 👈 Address in new line

        sunmiPrintHelper.setAlign(0);
//        String gstStrComplete = gst.getText().toString().trim();
//        String cgsStrComplete = ccgst.getText().toString().trim();
//        String sgsStrComplete = sgstt.getText().toString().trim();
        String amtIncludeGstStrComplete = orderIncludingGST.getText().toString().trim();
        String roundAmtStrComplete = ORDERfINALaMT.getText().toString().trim();
        String paymentMode = orderPaymentMode.getText().toString().trim();
        String finalPrice = orderSettlement.getText().toString().trim();
        String rupeeInwords = orderRupeesWord.getText().toString().trim();
        String cashiername = orderCashierName.getText().toString().trim();
        String mobileNumber = orderMobileNo.getText().toString().trim();

//        double gst = parseDoubleSafe(gstStrComplete);
//        double cgs = parseDoubleSafe(cgsStrComplete);
//        double sgs = parseDoubleSafe(sgsStrComplete);
        double amtIncludeGst = parseDoubleSafe(amtIncludeGstStrComplete);
        double roundAmt = parseDoubleSafe(roundAmtStrComplete);



        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.printText("Description  Qty   Rate   Amount\n", 22, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        double grandTotal = 0;
        StringBuilder qrItemBuilder = new StringBuilder();

        // ✅ Adapter ke list se data lo
        List<Order> items = adapter.getOrderList();  // 👈 Yeh method banani padegi adapter me

        for (Order order : items) {
            String description = order.getProduct();
            double  qty = order.getQuantity();
            double rate = order.getRate();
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
        sunmiPrintHelper.printText(String.format("Total     :            %.2f\n", grandTotal), 24, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

//        sunmiPrintHelper.printText("GST%(Base Amt.)    CGST      SGST\n", 22, false, false, null);
//        sunmiPrintHelper.printText(String.format("5%%(%.2f)         %.1f      %.1f\n", gst, cgs, sgs), 22, false, false, null);
//        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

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

        if(isMobileNoChecked){
            sunmiPrintHelper.printText(String.format("Mobile No.      %s\n", mobileNumber), 22, true, false, null);
            sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        }


        sunmiPrintHelper.printText("Price Inclusive of All Taxes\n", 26, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

//        sunmiPrintHelper.printText("* Any Reward earned in this Invoice\n", 20, false, false, null);
//        sunmiPrintHelper.printText("  will be credited within 24 hours\n", 20, false, false, null);
//
//        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText("THANKS FOR VISITING SHOP\n", 22, true, false, null);
        sunmiPrintHelper.printText("HAVE A NICE DAY\n", 22, true, false, null);



        if (isQRChecked) {
            sunmiPrintHelper.setAlign(1);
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


    // 🚀 Time Check Function (Order time aur Current time ka difference)
    private boolean isWithinOneHour(String orderTime) {
        if (orderTime == null || orderTime.isEmpty()) return false;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        try {
            Date orderDate = sdf.parse(orderTime);
            Date currentDate = new Date();

            long timeDifference = currentDate.getTime() - orderDate.getTime();
            long differenceInMinutes = timeDifference / (60 * 1000);

            return differenceInMinutes < 60;
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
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

        // 1) Logo
        if (isCheckBoxLogoPrint) {
            Bitmap logoBitmap = getCompanyLogoBitmap();
            if (logoBitmap != null && !logoBitmap.isRecycled()) {
                byte[] logoBytes = printBitmap(logoBitmap);
                buffer.write(new byte[]{0x1B, 0x61, 0x01}); // center
                if (logoBytes != null && logoBytes.length > 0) {
                    buffer.write(logoBytes);
                    buffer.write(new byte[]{0x0A}); // \n
                }
                buffer.write(new byte[]{0x1B, 0x61, 0x00}); // left
            }
        }

        // 2) Header
        buffer.write((centerText("|REPRINT BILL|", 48) + "\n").getBytes());
        buffer.write(new byte[]{0x1B, 0x21, 0x10}); // dbl h/w
        buffer.write(new byte[]{0x1B, 0x45, 0x01}); // bold on
        buffer.write((centerText(restroNameDetail.getText().toString().trim(), 48) + "\n").getBytes());
        buffer.write(new byte[]{0x1B, 0x21, 0x00}); // normal
        buffer.write(new byte[]{0x1B, 0x45, 0x00}); // bold off

        buffer.write((centerText(detailAd.getText().toString().trim(), 48) + "\n").getBytes());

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

        if (isMobileNoChecked) {
            buffer.write((centerText(detailPhoneNo.getText().toString().trim(), 48) + "\n").getBytes());
        }

        if (isGSTChecked)   buffer.write(("      GSTIN     :  " + restroGSTdETAIL.getText().toString().trim() + "\n").getBytes());
        if (isOrderChecked) buffer.write(("      Order No  :  " + orderNo.getText().toString().trim() + "\n").getBytes());
        buffer.write(("      Bill No   :  " + billNo.getText().toString().trim() + "\n").getBytes());
        if (isToeknChecked) buffer.write(("      Token No  :  " + tokenNo.getText().toString().trim() + "\n").getBytes());
        buffer.write(("      Date      :  " + date.getText().toString().trim() + "\n").getBytes());

        buffer.write("------------------------------------------------\n".getBytes());
        buffer.write((centerText(restroTypeDetail.getText().toString().trim(), 48) + "\n").getBytes());
        buffer.write("------------------------------------------------\n".getBytes());

        buffer.write("Description             Qty   Rate     Amount\n".getBytes());
        buffer.write("------------------------------------------------\n".getBytes());

        // 3) Items (with guards)
        double grandTotal = 0;
        StringBuilder qrItemBuilder = new StringBuilder();

        List<Order> items = (adapter != null) ? adapter.getOrderList() : null;
        if (items == null || items.isEmpty()) {
            buffer.write((centerText("No items to print", 48) + "\n").getBytes());
        } else {
            for (Order o : items) {
                if (o.isMarkedCancelled()) continue; // skip cancelled

                String description = o.getProduct();
                double rate = o.getRate();
                double qty  = o.getQuantity();
                double amount = rate * qty;
                grandTotal += amount;

                // ❌ "%4d" (int) ki jagah ✅ "%7.3f" (double)
                String line = String.format("%-20s %7.3f %7.2f %9.2f\n",
                        description.length() > 20 ? description.substring(0, 20) : description,
                        qty, rate, amount);
                buffer.write(line.getBytes());

                qrItemBuilder
                        .append(description.length() > 10 ? description.substring(0, 10) : description)
                        .append(" x").append(qty).append(", ");
            }
        }

        buffer.write("------------------------------------------------\n".getBytes());
        buffer.write(String.format("Total:                                %.2f\n", grandTotal).getBytes());
        buffer.write("------------------------------------------------\n".getBytes());

        String roundAmtText = ORDERfINALaMT.getText().toString().trim().replace(",", "");
        double roundAmt = parseDoubleSafe(roundAmtText);
        String paymentMode = orderPaymentMode.getText().toString().trim();
        String rupeeInwords = orderRupeesWord.getText().toString().trim();
        String cashiername = orderCashierName.getText().toString().trim();
        String mobileNumber = orderMobileNo.getText().toString().trim();

        buffer.write(new byte[]{0x1B, 0x45, 0x01}); // bold on
        buffer.write(String.format("Rounded Amount:                       %.2f\n", roundAmt).getBytes());
        buffer.write(new byte[]{0x1B, 0x45, 0x00}); // bold off
        buffer.write("------------------------------------------------\n".getBytes());

        if (isSettlementChecked) {
            buffer.write("Settlement Details:\n".getBytes());
            buffer.write(String.format("%-35s %9.2f\n", paymentMode, roundAmt).getBytes());
            buffer.write("------------------------------------------------\n".getBytes());
        }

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

        if (isQRChecked) {
            // (optional) ESC/POS QR yahan add kar sakte ho
        }

//        buffer.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n").getBytes());
//        buffer.write("\n\n\n".getBytes());

        buffer.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n").getBytes());

        // ⭐ SAFE FOOTER PRINT ⭐
        String footerText = (footer.getText() != null) ? footer.getText().toString().trim() : "";
        if (!footerText.isEmpty() && hideFooter.getVisibility() == View.VISIBLE) {
            buffer.write("----------------------------------------------\n\n\n".getBytes());
            buffer.write((centerText(footerText, 48) + "\n").getBytes());
        }

        // ⭐ SAFE FOOTER PRINT ⭐
        String footerLineText = (footerLine.getText() != null) ? footerLine.getText().toString().trim() : "";
        if (!footerLineText.isEmpty() && hideFooterLine.getVisibility() == View.VISIBLE) {
            buffer.write("----------------------------------------------\n\n\n".getBytes());
            buffer.write((centerText(footerLineText, 48) + "\n").getBytes());
        }

        buffer.write("\n".getBytes());

        // Cut
        buffer.write(new byte[]{0x1D, 0x56, 0x41, 0x10});

        return buffer.toByteArray();
    }

    private String generateQRData() {
        StringBuilder qrData = new StringBuilder();

        qrData.append("BILL DETAILS\n");
        qrData.append("Restaurant: ").append(restroNameDetail.getText().toString().trim()).append("\n");
        qrData.append("Bill No: ").append(billNo.getText().toString().trim()).append("\n");
        qrData.append("Order No: ").append(orderNo.getText().toString().trim()).append("\n");
        qrData.append("Date: ").append(date.getText().toString().trim()).append("\n");
        qrData.append("Total Amount: ").append(totalOrderAmt.getText().toString().trim()).append("\n");
        qrData.append("Payment Mode: ").append(orderPaymentMode.getText().toString().trim()).append("\n");
        qrData.append("Cashier: ").append(orderCashierName.getText().toString().trim()).append("\n");

        // ⭐ Replace reciptAdapter with adapter
        qrData.append("\nITEMS:\n");

        List<Order> items = adapter.getOrderList();
        for (Order order : items) {

            if (order.isMarkedCancelled()) continue; // skip cancelled

            String name = order.getProduct();
            double qty = order.getQuantity();
            double rate = order.getRate();
            double amount = qty * rate;

            qrData.append(
                    String.format(
                            "%s x%.2f = ₹%.2f\n",
                            name.length() > 15 ? name.substring(0, 15) : name,
                            qty,
                            amount
                    )
            );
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
}