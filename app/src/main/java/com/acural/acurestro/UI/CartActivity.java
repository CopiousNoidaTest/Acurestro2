package com.acural.acurestro.UI;

import static com.acural.acurestro.UI.StartOrderActivity.KEY_COMPANY_LOGO;
import static com.acural.acurestro.printerUtils.ESCUtil.printBitmap;

import android.Manifest;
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
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.CartManager;
import com.acural.acurestro.R;
import com.acural.acurestro.adapter.CartAdapter;
import com.acural.acurestro.adapter.PaymentAdapter;
import com.acural.acurestro.adminModel.PaymentGetResponse;
import com.acural.acurestro.printerCon.PrinterManager;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import net.nyx.printerservice.print.IPrinterService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends AppCompatActivity {

    private static RecyclerView cartItem;
    private CartAdapter cartAdapter;
    private TextView itemTotal, totalPrice, totalQuantity;
    private Button back, checkOut;
    private ProgressBar progressBar;
    private TextView cash, upi, card;
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_COMPANY_NAME = "companyName";
    private static final String KEY_USER_ADDRESS = "userAddress";
    private static final String KEY_USER_PHONE_NO = "userPhoneNo";
    private static final String KEY_RESTROTYPE = "restroTYPE";
    private static final String KEY_GST_NO = "gstNo";
    private static final String KEY_FOOTER_TEXT = "footer_text";
    private static final String KEY_HEADER_TEXT = "header_text";
    private static final String KEY_FOOTER_TEMPLATE_TEXT = "footerTemplate_text";
    private static final String KEY_HEADER_TEMPLATE_TEXT = "headerTemplate_text";
    private boolean isCheckBoxLogoPrint = false;
    private boolean isCheckBoxKotPrint = false;
    private boolean isGSTChecked = false;
    private boolean isOrderChecked = false;
    private boolean isToeknChecked = false;
    private boolean isSettlementChecked = false;
    private boolean isMobileNoChecked = false;
    private boolean isQRChecked = false;
    private String selectedPaymentType = "Cash"; // Default
    private OutputStream outputStream;
    private BluetoothAdapter bluetoothAdapter;

    private BluetoothDevice innerPrinterDevice;
    private boolean isPrinterConnected = false;

    private BluetoothSocket bluetoothSocket;
    private static final int REQUEST_ENABLE_BT = 1;
    private static final int REQUEST_BLUETOOTH_CONNECT_PERMISSION = 2;
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private Map<Integer, String[]> selectedProducts = new HashMap<>();
    private IPrinterService printerService;
    private LinearLayout emptyCartView, paymentOptions;
    private UsbManager usbManager;
    private UsbDevice usbDevice;

    private UsbEndpoint usbEndpoint;
    private UsbDeviceConnection usbConnection;
    private UsbInterface usbInterface;
    private Bitmap companyLogoBitmap;
    String mac1;
    private boolean isDataLoadedFromLocal = false;


    private static final String ACTION_USB_PERMISSION = "com.acural.acurestro.UI.USB_PERMISSION";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        LinearLayout mainContent = findViewById(R.id.main);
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


        totalQuantity = findViewById(R.id.tvTotalQuantity);
        itemTotal = findViewById(R.id.tvItemTotal);
        totalPrice = findViewById(R.id.tvTotalPrice);
        checkOut = findViewById(R.id.btncheckout);
        cartItem = findViewById(R.id.rvCartItem);
        back = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        paymentOptions= findViewById(R.id.payment_options);
        cash= findViewById(R.id.tvCash);
        upi= findViewById(R.id.tvUpi);
        card= findViewById(R.id.tvCard);



        SharedPreferences sharedPreferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        boolean isPayChecked = sharedPreferences.getBoolean("isPayChecked", false);
        boolean isCheckBoxKot = sharedPreferences.getBoolean("isCheckBoxKot", false);
        boolean isCheckBoxOneTouch = sharedPreferences.getBoolean("isCheckBoxOneTouch", false);

        SharedPreferences sharedPreferencess = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        isCheckBoxLogoPrint = sharedPreferencess.getBoolean("isCheckBoxLogoPrint", false);
        isCheckBoxKotPrint = sharedPreferencess.getBoolean("isCheckBoxKotPrint", false);
        isGSTChecked = sharedPreferencess.getBoolean("isGSTChecked", false);
        isOrderChecked = sharedPreferencess.getBoolean("isOrderChecked", false);
        isToeknChecked = sharedPreferencess.getBoolean("isTokenChecked", false);
        isSettlementChecked = sharedPreferencess.getBoolean("isSettlementChecked", false);
        isMobileNoChecked = sharedPreferencess.getBoolean("isMobileNoChecked", false);
        isQRChecked = sharedPreferencess.getBoolean("isqrsChecked", false); // ✅ class-level variable set ho gaya

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if (isCheckBoxOneTouch){

            LinearLayout payment_options = findViewById(R.id.payment_options);
            payment_options.setVisibility(View.VISIBLE);
            checkOut.setText("Print");
            checkOut.setOnClickListener(view -> {
                handleOneTouchPrint();
            });
        }else if (isPayChecked){
            checkOut.setText("Pay");
            checkOut.setOnClickListener(view -> {
                showPaymentDialog();
            });
        }else {
            checkOut.setOnClickListener(v -> {
                // Read Pay Option Status
                boolean isPayOptionCheck = getSharedPreferences("PrinterPrefs", MODE_PRIVATE)
                        .getBoolean("isPayOptionCheck", false);

                Log.d("CHECKOUT_FLOW", "Pay Option Status: " + isPayOptionCheck);

                Log.d("CHECKOUT_FLOW", "🛍️ Proceeding to CheckoutActivity...");
                Log.d("CHECKOUT_FLOW", "=========================================");
                Log.d("CHECKOUT_FLOW", "➡️  Products being passed to CheckoutActivity");
                Log.d("CHECKOUT_FLOW", "=========================================");

                if (selectedProducts == null || selectedProducts.isEmpty()) {
                    Toast.makeText(this, "Cart is empty!", Toast.LENGTH_SHORT).show();
                    Log.d("CHECKOUT_FLOW", "❌ selectedProducts is NULL or EMPTY");
                    return;
                }

                int index = 1;
                double grandTotal = 0.0;

                for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
                    Integer productId = entry.getKey();
                    String[] productDetails = entry.getValue();

                    String name = productDetails.length > 0 ? productDetails[0] : "N/A";
                    String totalPrice = productDetails.length > 1 ? productDetails[1] : "0.0";
                    String qty = productDetails.length > 2 ? productDetails[2] : "0.0";
                    String rate = productDetails.length > 3 ? productDetails[3] : "0.0";
                    String basePrice = productDetails.length > 4 ? productDetails[4] : "0.0";

                    try {
                        grandTotal += Double.parseDouble(totalPrice);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    Log.d("CHECKOUT_FLOW", "🟢 Product #" + index++);
                    Log.d("CHECKOUT_FLOW", "   🧾 Product ID   : " + productId);
                    Log.d("CHECKOUT_FLOW", "   📦 Name         : " + name);
                    Log.d("CHECKOUT_FLOW", "   🔢 Quantity     : " + qty);
                    Log.d("CHECKOUT_FLOW", "   💰 Rate         : ₹" + rate);
                    Log.d("CHECKOUT_FLOW", "   💵 Total Price  : ₹" + totalPrice);
                    Log.d("CHECKOUT_FLOW", "   🧮 Base Price   : ₹" + basePrice);
                    Log.d("CHECKOUT_FLOW", "-----------------------------------------");
                }

                Log.d("CHECKOUT_FLOW", "✅ Total Products: " + selectedProducts.size());
                Log.d("CHECKOUT_FLOW", "💰 Grand Total   : ₹" + String.format("%.2f", grandTotal));
                Log.d("CHECKOUT_FLOW", "=========================================");

                // If Pay Option is enabled → go to Receipt Activity directly
                if (isPayOptionCheck) {
                    Intent intent = new Intent(CartActivity.this, ReciptActivity.class);
                    intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
                    intent.putExtra("totalPrice", totalPrice.getText().toString());
                    startActivity(intent);
                    return;
                }

                Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
                intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
                intent.putExtra("totalPrice", totalPrice.getText().toString());

                Log.d("CHECKOUT_FLOW", "➡️ Passing selectedProducts & totalPrice ("
                        + totalPrice.getText().toString() + ") to CheckoutActivity...");
                startActivity(intent);
            });
        }
        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        SharedPreferences prefs12 = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        mac1 = prefs12.getString("selected_printer_mac", null);
        attemptBluetoothConnection(mac1);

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
        back.setOnClickListener(v -> finish());



        cartItem.setLayoutManager(new LinearLayoutManager(this));

        if (getIntent().getSerializableExtra("selectedProducts") != null) {
            selectedProducts = (Map<Integer, String[]>) getIntent().getSerializableExtra("selectedProducts");
        }

        // Ensure all products have a quantity (default to 1 if missing)
        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
            String[] productDetails = entry.getValue();
            if (productDetails.length < 3) {
                // If quantity is missing, default it to 1
                selectedProducts.put(entry.getKey(), new String[]{productDetails[0], productDetails[1], "1"});
            }
        }


        cartAdapter = new CartAdapter(selectedProducts, new CartAdapter.OnCartUpdatedListener() {
            @Override
            public void onQuantityChanged(int productId, double newQuantity) {
                handleQuantityUpdate(productId, newQuantity);
            }

            @Override
            public void onItemLongPressed(int productId) {
                showRemoveConfirmationDialog(productId);
            }
        });


        cartItem.setAdapter(cartAdapter);



        //swipe pe delete krne ka function
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false; // We are not supporting move action
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                int productId = new ArrayList<>(selectedProducts.keySet()).get(position);

                // Reuse the same method used for long press
                showRemoveConfirmationDialog(productId);

                // Reset the swiped item to prevent auto-removal from RecyclerView
                cartAdapter.notifyItemChanged(position);
            }


        };

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);
        itemTouchHelper.attachToRecyclerView(cartItem);


        updateCartSummary();
    }

    private void handleQuantityUpdate(int productId, double newQuantity) {
        if (newQuantity == 0) {
            showRemoveConfirmationDialog(productId);
        } else {
            selectedProducts.get(productId)[2] = String.format("%.3f", newQuantity);
            updateCartSummary();

            Intent resultIntent = new Intent();
            resultIntent.putExtra("updatedProducts", new HashMap<>(selectedProducts));
            setResult(RESULT_OK, resultIntent);
        }
    }



    private void showRemoveConfirmationDialog(int productId) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Item?")
                .setMessage("Are you sure you want to remove this item from the cart?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    selectedProducts.remove(productId);
                    updateCartSummary();
                    cartAdapter.updateCartList();

                    Toast.makeText(CartActivity.this, "Item removed from cart", Toast.LENGTH_SHORT).show();

                    // ✅ Send back full updated product list
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("updatedProducts", new HashMap<>(selectedProducts));
                    setResult(RESULT_OK, resultIntent);
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .setCancelable(false)
                .show();
    }


    public void updateCartSummary() {
        if (selectedProducts.isEmpty()) {
            Intent resultIntent = new Intent();
            resultIntent.putExtra("updatedProducts", new HashMap<Integer, String[]>());
            setResult(RESULT_OK, resultIntent);
            Log.d("CART_SUMMARY", "Cart is empty. TotalPrice = 0.0");
            finish();
            return;
        }

        int uniqueItems = selectedProducts.size(); // ✅ Unique items count fix
        double totalItems = 0.0; // ✅ Change to double for accurate quantity
        double totalAmount = 0.0;

        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
            double quantity = 0.0;
            try {
                quantity = Double.parseDouble(entry.getValue()[2]); // ✅ Direct double use
            } catch (NumberFormatException e) {
                quantity = 0.0;
            }

            totalItems += quantity; // ✅ Add actual quantity (0.200 + 0.083 = 0.283)

            double price = 0.0;
            try {
                price = Double.parseDouble(entry.getValue()[3]);
            } catch (NumberFormatException e) {
                price = 0.0;
            }

            double productTotal = price * quantity; // ✅ Direct calculation
            totalAmount += productTotal;

            Log.d("CART_SUMMARY", "ProductID=" + entry.getKey() +
                    ", Name=" + entry.getValue()[0] +
                    ", Qty=" + quantity +
                    ", UnitPrice=" + price +
                    ", ProductTotal=" + productTotal +
                    ", RunningTotal=" + totalAmount);
        }

        itemTotal.setText(String.valueOf(uniqueItems));
        totalQuantity.setText(String.format("%.3f", totalItems)); // ✅ Show decimal quantities
        totalPrice.setText("₹" + String.format("%.2f", totalAmount));

        Log.d("CART_SUMMARY", "Final - UniqueItems=" + uniqueItems +
                ", TotalQty=" + totalItems +
                ", TotalAmount=" + totalAmount +
                ", TextView=" + totalPrice.getText());

        cartAdapter.notifyDataSetChanged();
        CartManager.selectedProducts = selectedProducts;
    }

    private void handleOneTouchPrint() {

        // 1) Snapshot banao (adapter se), taaki stale ya partially-cleared map na aaye
        Map<Integer, String[]> itemsToPrint = new LinkedHashMap<>();
        if (cartAdapter != null) {
            for (Map.Entry<Integer, String[]> e : cartAdapter.getSelectedProductsList()) {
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
        String address     = prefs.getString(KEY_USER_ADDRESS, "N/A");
        String phone       = prefs.getString(KEY_USER_PHONE_NO, "N/A");
        String cashier     = prefs.getString(KEY_USER_NAME, "N/A");
        String restroType  = prefs.getString(KEY_RESTROTYPE, "N/A");
        String gstNo       = prefs.getString(KEY_GST_NO, "N/A");
        String headerText = prefs.getString(KEY_HEADER_TEXT, "");
        String footerText = prefs.getString(KEY_FOOTER_TEXT, "");
        String headerSecond = prefs.getString(KEY_HEADER_TEMPLATE_TEXT, "");
        String footerSecond = prefs.getString(KEY_FOOTER_TEMPLATE_TEXT, "");



        double grandTotal = 0.0;
        for (String[] data : itemsToPrint.values()) {
            try { grandTotal += Double.parseDouble(data[1]); } catch (Exception ignored) {}
        }
        double roundedAmt = Math.round(grandTotal);
        String rupeeInWords = convertToWords(String.valueOf(roundedAmt));

        // 2) Print – methods ko snapshot do (overloads add karo)
        printOneTouchReceipt(companyName, address, phone, cashier, restroType, gstNo,
                orderNo, billNo, tokenNo, date, grandTotal, roundedAmt, rupeeInWords, itemsToPrint, headerText, footerText, headerSecond, footerSecond);

        // 3) Save – saveOneTouchOrder ko bhi snapshot do (overload/add param)
        //saveOneTouchOrder(orderNo, billNo, tokenNo, date, grandTotal, roundedAmt, cashier, rupeeInWords, 0, itemsToPrint);
    }



    private void printOneTouchReceipt(String companyName, String address, String phone,
                                      String cashier, String restroType, String gstNo,
                                      String orderNo, String billNo, String tokenNo,
                                      String date, double grandTotal, double roundedAmt,
                                      String rupeeInWords, Map<Integer,String[]> itemsToPrint, String header, String footer,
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

        if (printerType.equals("bluetooth")) {
            if (printerSize.equals("2inch")) {
                printOneTouchReceipt2Inch(companyName, address, phone, cashier, restroType, gstNo,
                        orderNo, billNo, tokenNo, date, grandTotal, roundedAmt, rupeeInWords, header, footer,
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


    private void printOneTouchReceipt2Inch(
            String companyName, String address, String phone, String cashier,
            String restroType, String gstNo, String orderNo, String billNo,
            String tokenNo, String date, double grandTotal, double roundedAmt,
            String rupeeInWords, String header, String footer,
            String headerS, String footerS
    ) {

        try {
           /* if (outputStream == null) {
                Toast.makeText(this, "Printer not connected", Toast.LENGTH_SHORT).show();
                return;
            }
            */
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
            }*/
            outputStream = PrinterManager.getInstance().getOutputStream();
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
           // outputStream.write(new byte[]{0x1B, 0x61, 0x00});
            // ✅ HEADER — PRINT ONLY IF NOT NULL OR EMPTY
            if (header != null && !header.trim().isEmpty()) {
                outputStream.write((centerText(header.trim(), CHARS_PER_LINE) + "\n").getBytes());
            }
           // outputStream.write(new byte[]{0x1B, 0x61, 0x01});
            // ✅ HEADER — PRINT ONLY IF NOT NULL OR EMPTY
//            if (headerS != null && !headerS.trim().isEmpty()) {
//                outputStream.write((centerText(headerS.trim(), CHARS_PER_LINE) + "\n").getBytes());
//            }

            if (headerS != null && !headerS.trim().isEmpty()) {

                String[] lines = headerS.split("\n");

                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

            //  outputStream.write(new byte[]{0x1B, 0x61, 0x00});


//
//            if (header != null && !header.trim().isEmpty()) {
//                outputStream.write(new byte[]{0x1B, 0x61, 0x00}); //left
//                outputStream.write((header.trim() + "\n").getBytes());
//                //outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // left
//            }
//
//            if (headerS != null && !headerS.trim().isEmpty()) {
//                outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // Left
//                outputStream.write((headerS.trim() + "\n").getBytes());
//                //outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // left
//            }


            // 🔹 Order Info
            outputStream.write(("Bill No  : " + billNo + "\n").getBytes());

            outputStream.write(("Date     : " + date + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());

            // 🔹 Table Header
            outputStream.write((centerText(restroType, CHARS_PER_LINE)+ "\n"). getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write("Desc       Qty/kg  Rate   Amount\n".getBytes());
            outputStream.write(DIVIDER.getBytes());

            // 🔹 Products from RecyclerView (selectedProducts)
            double total = 0;
            for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {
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
                        selectedProducts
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
//
//            // ✅ FOOTER — PRINT ONLY IF NOT NULL OR EMPTY
            // Center align ON
           // outputStream.write(new byte[]{0x1B, 0x61, 0x01});

            if (footerS != null && !footerS.trim().isEmpty()) {

                outputStream.write(DIVIDER.getBytes());

                String[] lines = footerS.split("\n");

                for (String line : lines) {
                    outputStream.write((centerText(line.trim(), CHARS_PER_LINE) + "\n").getBytes());
                }
            }

// Back to left
            outputStream.write(new byte[]{0x1B, 0x61, 0x00});


            String upiUrl = generateUpiUrl(grandTotal, billNo);
            Log.d("DEBUG_QR_URL", "📤 QR URL: " + upiUrl);

            showQrOnFrontLed(upiUrl);

            // 🔹 End of Receipt
            outputStream.write("\n\n\n".getBytes());
            outputStream.write(new byte[]{0x1D, 0x56, 0x41, 0x10});
            outputStream.flush();

            Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, StartOrderActivity.class));
            selectedProducts.clear();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }



    private void printOneTouchUSB(String companyName, String address, String phone,
                                  String cashier, String restroType, String gstNo,
                                  String orderNo, String billNo, String tokenNo,
                                  String date, double grandTotal, double roundedAmt,
                                  String rupeeInWords, Map<Integer,String[]> itemsToPrint, String header, String footer, String headerSecond, String footerSecond) {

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


    private String generateQRData(
            String restroNameP,
            String billNoP,
            String orderNoP,
            String dateP,
            String totalAmtP,
            String paymentModeP,
            String cashierNameP,
            Map<Integer,String[]> itemsToPrint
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

        for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {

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

    private void printOneTouchReceipt3Inch(
            String companyName, String address, String phone, String cashier,
            String restroType, String gstNo, String orderNo, String billNo,
            String tokenNo, String date, double grandTotal, double roundedAmt,
            String rupeeInWords, boolean isGSTChecked, boolean isOrderChecked,
            boolean isToeknChecked, boolean isSettlementChecked, boolean isQRChecked,
            boolean isMobileNoChecked, boolean isCheckBoxLogoPrint, boolean isCheckBoxKotPrint,  Map<Integer,String[]> itemsToPrint, String header, String footer,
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

            // ✅ 3. Main Header
            outputStream.write(new byte[]{0x1B, 0x21, 0x10});
            outputStream.write(new byte[]{0x1B, 0x45, 0x01});
            outputStream.write((centerText(companyName, CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x21, 0x00});
            outputStream.write(new byte[]{0x1B, 0x45, 0x00});

            outputStream.write((centerText(address, CHARS_PER_LINE) + "\n").getBytes());

//            outputStream.write((centerText(header, CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x61, 0x01});
            // ⭐ HEADER SAFE PRINT (only if not null & not empty)
            if (header != null && !header.trim().isEmpty()) {
                outputStream.write((centerText(header.trim(), CHARS_PER_LINE) + "\n").getBytes());
            }

            // ⭐ HEADER SAFE PRINT (only if not null & not empty)
            if (headerSecondLine != null && !headerSecondLine.trim().isEmpty()) {
                outputStream.write((centerText(headerSecondLine.trim(), CHARS_PER_LINE) + "\n").getBytes());
            }
            outputStream.write(new byte[]{0x1B, 0x61, 0x00});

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

            if(isMobileNoChecked){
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
            outputStream.write((centerText(restroType, CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write("Description         Qty/Kg    Rate      Amount\n".getBytes());
            outputStream.write(DIVIDER.getBytes());

            // ✅ 4. Product List
            double total = 0;
            StringBuilder qrItemBuilder = new StringBuilder();

            for (Map.Entry<Integer, String[]> entry : selectedProducts.entrySet()) {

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

            outputStream.write((centerText("Price Inclusive of All Taxes", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write((centerText("THANKS FOR VISITING SHOP", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write((centerText("HAVE A NICE DAY", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());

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

//            outputStream.write(DIVIDER.getBytes());
//            outputStream.write((centerText(footer, CHARS_PER_LINE) + "\n\n\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x61, 0x01});
            // ⭐ FOOTER SAFE PRINT (only if not null & not empty)
            if (footer != null && !footer.trim().isEmpty()) {
                outputStream.write(DIVIDER.getBytes());
                outputStream.write((centerText(footer.trim(), CHARS_PER_LINE) + "\n").getBytes());
            }

            // ⭐ FOOTER SAFE PRINT (only if not null & not empty)
            if (footerSecondLine != null && !footerSecondLine.trim().isEmpty()) {
                outputStream.write(DIVIDER.getBytes());
                outputStream.write((centerText(footerSecondLine.trim(), CHARS_PER_LINE) + "\n\n\n").getBytes());
            }

            outputStream.write("\n\n\n".getBytes());
            outputStream.write(new byte[]{0x1D, 0x56, 0x41, 0x10});

            outputStream.flush();

            Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, StartOrderActivity.class));
            selectedProducts.clear();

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

    private void showQrOnFrontLed(String qrContent) {
        // Create a local reference to avoid race conditions
        final IPrinterService localPrinterService = printerService;

        if (localPrinterService == null) {
            Log.e("PrinterService", "❌ Printer service not connected");
            runOnUiThread(() -> Toast.makeText(CartActivity.this,
                    "Printer Led service  not available", Toast.LENGTH_SHORT).show());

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
                    runOnUiThread(() -> Toast.makeText(CartActivity.this,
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
                    runOnUiThread(() -> Toast.makeText(CartActivity.this,
                            "QR generation failed", Toast.LENGTH_SHORT).show());
                    return;
                }

                // 3. Display on LCD with final null check
                if (localPrinterService == null) {
                    Log.e("PRINTER_SERVICE", "Service became null before showLcdBitmap");
                    runOnUiThread(() -> Toast.makeText(CartActivity.this,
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
                        Toast.makeText(CartActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (RemoteException e) {
                Log.e("PRINTER_SERVICE", "RemoteException: Printer service communication failed", e);
                runOnUiThread(() -> {
                    printerService = null; // Reset service reference
                    Toast.makeText(CartActivity.this,
                            "Printer service disconnected during operation", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                Log.e("QR_DISPLAY", "Unexpected error: " + e.getMessage(), e);
                runOnUiThread(() -> Toast.makeText(CartActivity.this,
                        "Display error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
















    private String centerText(String text, int width) {
        if (text == null) return "";
        if (text.length() >= width) return text;

        int totalPadding = width - text.length();
        int leftPadding = totalPadding / 2;
        int rightPadding = totalPadding - leftPadding;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < leftPadding; i++) sb.append(" ");
        sb.append(text);
        for (int i = 0; i < rightPadding; i++) sb.append(" ");

        return sb.toString();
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
        if (num < 1000) return units[num / 100] + " Hundred" + (num % 100 == 0 ? "" : " " + numberToWords(num % 100));
        if (num < 100000) return numberToWords(num / 1000) + " Thousand" + (num % 1000 == 0 ? "" : " " + numberToWords(num % 1000));
        if (num < 10000000) return numberToWords(num / 100000) + " Lakh" + (num % 100000 == 0 ? "" : " " + numberToWords(num % 100000));
        return numberToWords(num / 10000000) + " Crore" + (num % 10000000 == 0 ? "" : " " + numberToWords(num % 10000000));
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
    private void checkBluetoothConnectPermissionAndConnect(String mac) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, REQUEST_BLUETOOTH_CONNECT_PERMISSION);
        } else {
            if (isInnerPrinterAvailable()) {
                //connectToInnerPrinter();
                //connectSelectedPrinter(mac);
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
    // ✅ Data holder for all 13 arguments
    private static class UsbPrintData {
        String companyName, address, phone, cashier, restroType, gstNo, orderNo, billNo, tokenNo, date, rupeeInWords, header, footer, headerSecond, footerSecond;
        double grandTotal, roundedAmt;
        Map<Integer,String[]> itemsToPrint; // ✅ ADD THIS

        UsbPrintData(String companyName, String address, String phone, String cashier,
                     String restroType, String gstNo, String orderNo, String billNo,
                     String tokenNo, String date, double grandTotal, double roundedAmt,
                     String rupeeInWords, Map<Integer,String[]> itemsToPrint, String header, String footer, String headerSecond, String footerSecond) {   // ✅ PARAM ADD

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
                    printData.date, printData.grandTotal, printData.roundedAmt, printData.rupeeInWords,printData.itemsToPrint, printData.header,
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
    private byte[] generateFullReceiptBytes(
            String companyName, String address, String phone, String cashier, String restroType,
            String gstNo, String orderNo, String billNo, String tokenNo, String date, double grandTotal,
            double roundedAmt, String rupeeInWords,   Map<Integer,String[]> itemsToPrint, String header, String footer, String headerSecond, String footerSecond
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

        if(isMobileNoChecked){
            buffer.write(("          Mobile    : " + phone + CHARS_PER_LINE + "\n").getBytes());
        }

        if(isGSTChecked)
            buffer.write(("          GSTIN     : " + gstNo + CHARS_PER_LINE+ "\n").getBytes());

        if(isOrderChecked)
            buffer.write(("          Order No  : " + orderNo + CHARS_PER_LINE+ "\n").getBytes());

        buffer.write(("          Bill No   : " + billNo +  CHARS_PER_LINE+ "\n").getBytes());

        if(isToeknChecked)
            buffer.write(("          Token No  : " + tokenNo + CHARS_PER_LINE + "\n").getBytes());

        buffer.write(("          Date      : " + date+ CHARS_PER_LINE + "\n").getBytes());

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

        Map<Integer,String[]> productMap = new LinkedHashMap<>(itemsToPrint);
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
    private Bitmap getCompanyLogoBitmap() {
        if (companyLogoBitmap == null) {
            loadCompanyLogo();
        }
        return companyLogoBitmap;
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

    private void showPaymentDialog() {
        Dialog dialog = new Dialog(CartActivity.this);
        dialog.setContentView(R.layout.pay_dialog);
        dialog.setCancelable(true);

        ImageView close = dialog.findViewById(R.id.btnClose);
        RecyclerView recyclerView = dialog.findViewById(R.id.paymentRecyclerView);
        Button printPay = dialog.findViewById(R.id.btnPymentType);

        close.setOnClickListener(v -> dialog.dismiss());
        recyclerView.setLayoutManager(new GridLayoutManager(CartActivity.this, 3));

        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        int adminId = prefs.getInt("admin_id", -1);

        if (isDataLoadedFromLocal || !isNetworkAvailable(this)) {
            // 📴 OFFLINE MODE
            SharedPreferences sp = getSharedPreferences("OfflineData", MODE_PRIVATE);
            String cachedJson = sp.getString("payment_options", null);

            if (cachedJson != null) {
                Gson gson = new Gson();
                Type type = new TypeToken<List<PaymentGetResponse.Datum>>() {}.getType();
                List<PaymentGetResponse.Datum> paymentList = gson.fromJson(cachedJson, type);

                if (paymentList != null && !paymentList.isEmpty()) {
                    PaymentAdapter adapter = new PaymentAdapter(CartActivity.this, paymentList, p -> {});
                    adapter.setSelectedPayment(paymentList.get(0));
                    recyclerView.setAdapter(adapter);

                    printPay.setOnClickListener(vv -> {
                        PaymentGetResponse.Datum selected = adapter.getSelectedPayment();
                        if (selected != null) {
                            Intent intent = new Intent(CartActivity.this, ReciptActivity.class);
                            intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
                            intent.putExtra("totalPrice", totalPrice.getText().toString());
                            intent.putExtra("paymentMethod", selected.getName());
                            intent.putExtra("payment_name", selected.getName());
                            startActivity(intent);
                            dialog.dismiss();
                        } else {
                            Toast.makeText(CartActivity.this, "Please select a payment type!", Toast.LENGTH_SHORT).show();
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

                        PaymentAdapter adapter = new PaymentAdapter(CartActivity.this, paymentList, p -> {});
                        if (!paymentList.isEmpty()) {
                            adapter.setSelectedPayment(paymentList.get(0));
                        }

                        recyclerView.setAdapter(adapter);

                        printPay.setOnClickListener(v -> {
                            PaymentGetResponse.Datum selected = adapter.getSelectedPayment();
                            if (selected != null) {
                                Intent intent = new Intent(CartActivity.this, ReciptActivity.class);

                                intent.putExtra("FROM_ADD_ITEMS", getIntent().getBooleanExtra("FROM_ADD_ITEMS", false));
                                intent.putExtra("OLD_ORDER_NO", getIntent().getStringExtra("OLD_ORDER_NO"));

                                intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
                                intent.putExtra("totalPrice", totalPrice.getText().toString());
                                intent.putExtra("paymentMethod", selected.getName());
                                intent.putExtra("payment_name", selected.getName());
                                startActivity(intent);
                                dialog.dismiss();
                            } else {
                                Toast.makeText(CartActivity.this, "Please select a payment type!", Toast.LENGTH_SHORT).show();
                            }
                        });

                    } else {
                        Toast.makeText(CartActivity.this, "Failed to load payments", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    }
                }

                @Override
                public void onFailure(Call<PaymentGetResponse> call, Throwable t) {
                    Toast.makeText(CartActivity.this, "Payment API failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
            });
        }

        dialog.show();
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
         //   PrinterManager.getInstance().setSocket(socket);

            Log.d("PRINTER", "Connected to " + device.getName());

            Toast.makeText(this,
                    "Connected to " + device.getName(),
                    Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printer connection failed", Toast.LENGTH_SHORT).show();
        }
    }

   /*@RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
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

               PrinterManager.getInstance().setSocket(socket);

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
*/
}