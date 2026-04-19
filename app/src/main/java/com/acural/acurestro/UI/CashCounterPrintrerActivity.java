package com.acural.acurestro.UI;
/*


import android.Manifest;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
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
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.acurestro.R;
import com.example.acurestro.adapter.ReciptAdapter;
import com.example.acurestro.printerUtils.SunmiPrintHelper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CashCounterPrintrerActivity extends AppCompatActivity {


    public  static RadioButton bluetooth, usb, sunmi;
    LinearLayout visibleBluetooth, visibleUSB;
    TextView navBluetooth, navUSB;
    public static CheckBox twoInch, threeInch;
    ImageView back;
    Button printTest, exit;
    private boolean isLargeScreen = false;
    List<String> printerNames = new ArrayList<>();
    List<String> printerMacs = new ArrayList<>();
    List<String> usbPrinterNames = new ArrayList<>();
    List<Integer> usbVendorIds = new ArrayList<>();
    private boolean isBluetoothConnected = false;
    private static final int REQUEST_ENABLE_BT = 1;
    private static final int REQUEST_BLUETOOTH_CONNECT_PERMISSION = 2;
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothDevice printerDevice;
    private BluetoothSocket bluetoothSocket;
    private OutputStream outputStream;
    private boolean isPrinterConnected = false;
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private BluetoothDevice innerPrinterDevice;
    private SunmiPrintHelper sunmiPrintHelper;
    private SunmiPrintHelper sunmiPrinterService;
    private UsbManager usbManager;
    private UsbDevice usbDevice;
    private static final String ACTION_USB_PERMISSION = "com.example.acurestro.UI.USB_PERMISSION";
    private UsbDeviceConnection usbConnection;
    private UsbInterface usbInterface;
    private UsbEndpoint usbEndpoint;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        requestBtPermissions();

        // Detect screen size
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;
        double screenSizeInches = Math.sqrt(widthInches * widthInches + heightInches * heightInches);

        isLargeScreen = screenSizeInches >= 8.0;
        setContentView(isLargeScreen ? R.layout.activity_cash_counter_printrer_large : R.layout.activity_cash_counter_printrer);

        bluetooth = findViewById(R.id.rbBluetooth);
        usb = findViewById(R.id.rbUSB);
        visibleBluetooth = findViewById(R.id.llBluetoothPrinter);
        visibleUSB = findViewById(R.id.llUsbPrinter);
        navBluetooth = findViewById(R.id.etMacAddress);
        navUSB = findViewById(R.id.etUsbMacAddress);
        back= findViewById(R.id.imgBackCash);
        twoInch= findViewById(R.id.checkBox2Inch);
        threeInch= findViewById(R.id.checkBox3Inch);
        printTest= findViewById(R.id.btnTestPrinter);
        exit= findViewById(R.id.btnExit);
        sunmi= findViewById(R.id.rbSunmi);

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();

        for (UsbDevice device : deviceList.values()) {
            Log.d("USB_INFO", "Device Name: " + device.getDeviceName());
            Log.d("USB_INFO", "Vendor ID: " + device.getVendorId());
            Log.d("USB_INFO", "Product ID: " + device.getProductId());
        }

        exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        retrieveUsbDevicesFromPrefs(this);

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

                prefs = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("paired_printers", printerList.toString());
                editor.apply();

            } else {
                Log.d("PrinterInfo", "No paired devices found.");
            }
        } else {
            Log.d("PrinterInfo", "Bluetooth is disabled or not available.");
        }


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        bluetooth.setOnClickListener(v -> {
            bluetooth.setChecked(true);
            usb.setChecked(false);
            sunmi.setChecked(false);

            navBluetooth.setVisibility(View.VISIBLE);  // ✅ show Bluetooth printer name
            navUSB.setVisibility(View.GONE);// ❌ hide USB text view

        });

        usb.setOnClickListener(v -> {
            bluetooth.setChecked(false);
            usb.setChecked(true);
            sunmi.setChecked(false);

            navBluetooth.setVisibility(View.GONE);     // ❌ hide Bluetooth printer
            navUSB.setVisibility(View.VISIBLE);        // ✅ show USB printer name

        });

        prefs = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);

        String printerType = prefs.getString("printerType", "bluetooth");
        String selectedSize = prefs.getString("printerSize", "2inch"); // default 2inch

        String json = prefs.getString("paired_printers", null);
        SharedPreferences.Editor editor = prefs.edit();

        //usb id retreive from recipt activity
        String deviceName = prefs.getString("device_name", "Not Found");
        int vendorId = prefs.getInt("vendor_id", -1);

        Log.d("USB_RETRIEVE", "Device: " + deviceName + ", Vendor ID: " + vendorId);

        if (json != null) {
            try {
                JSONArray printerArray = new JSONArray(json);
                for (int i = 0; i < printerArray.length(); i++) {
                    JSONObject obj = printerArray.getJSONObject(i);
                    printerNames.add(obj.getString("name"));
                    printerMacs.add(obj.getString("mac"));
                }

                if (!printerNames.isEmpty()) {
                    String defaultText = printerNames.get(0) + " (" + printerMacs.get(0) + ")";
                    navBluetooth.setText(defaultText);

                    prefs.edit()
                            .putString("selected_printer_name", printerNames.get(0))
                            .putString("selected_printer_mac", printerMacs.get(0))
                            .apply();
                } else {
                    navBluetooth.setText("No printer available");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            navBluetooth.setText("No paired printers");
        }

        // On click of Bluetooth printer text
//        navBluetooth.setOnClickListener(v -> {
//            if (printerNames.isEmpty()) {
//                navBluetooth.setText("No printers found");
//                return;
//            }
//
//            AlertDialog.Builder builder = new AlertDialog.Builder(this);
//            builder.setTitle("Select Bluetooth Printer");
//            builder.setItems(printerNames.toArray(new String[0]), (dialog, which) -> {
//                String name = printerNames.get(which);
//                String mac = printerMacs.get(which);
//                navBluetooth.setText(name + " (" + mac + ")");
//
//                prefs.edit()
//                        .putString("selected_printer_name", name)
//                        .putString("selected_printer_mac", mac)
//                        .apply();
//            });
//            builder.show();
//        });

        navBluetooth.setOnClickListener(v -> {
            if (printerNames.isEmpty()) {
                navBluetooth.setText("No printers found");
                return;
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Select Bluetooth Printer");

            builder.setItems(printerNames.toArray(new String[0]), (dialog, which) -> {

                String name = printerNames.get(which);
                String mac = printerMacs.get(which);

                navBluetooth.setText(name + " (" + mac + ")");

                // 🔥 Save Selected Printer
                prefs.edit()
                        .putString("selected_printer_name", name)
                        .putString("selected_printer_mac", mac)
                        .apply();

                // 🔥 Now connect immediately
                Toast.makeText(this, "Connecting to " + name + "...", Toast.LENGTH_SHORT).show();

                connectToInnerPrinter();  // <<==== DIRECT CONNECT
            });

            builder.show();
        });


        navUSB.setOnClickListener(v -> {
            if (usbPrinterNames.isEmpty()) {
                navUSB.setText("No USB printers found");
                return;
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Select USB Printer");
            builder.setItems(usbPrinterNames.toArray(new String[0]), (dialog, which) -> {
                String name = usbPrinterNames.get(which);
                int vendor = usbVendorIds.get(which);
                navUSB.setText(name + " (Vendor ID: " + vendor + ")");

                prefs = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                prefs.edit()
                        .putString("selected_usb_device", name)
                        .putInt("selected_usb_vendor", vendor)
                        .apply();
            });
            builder.show();
        });

        sunmi.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                bluetooth.setChecked(false);
                usb.setChecked(false);
                editor.putString("printerType", "sunmi");
                editor.apply(); // ✅ Save sunmi selection
            }
        });


        // Set checkbox according to saved value
        if (selectedSize.equals("2inch")) {
            twoInch.setChecked(true);
            threeInch.setChecked(false);
        } else {
            threeInch.setChecked(true);
            twoInch.setChecked(false);
        }

        if (printerType.equals("bluetooth")) {
            bluetooth.setChecked(true);
            usb.setChecked(false);
            sunmi.setChecked(false);

            navBluetooth.setVisibility(View.VISIBLE);
            navUSB.setVisibility(View.GONE);
        } else if (printerType.equals("usb")) {
            usb.setChecked(true);
            bluetooth.setChecked(false);
            sunmi.setChecked(false);

            navUSB.setVisibility(View.VISIBLE);
            navBluetooth.setVisibility(View.GONE);
        } else if (printerType.equals("sunmi")) {
            sunmi.setChecked(true);
            bluetooth.setChecked(false);
            usb.setChecked(false);

            navBluetooth.setVisibility(View.GONE);
            navUSB.setVisibility(View.GONE);
        }



        // Set listener
        twoInch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                threeInch.setChecked(false);
                editor.putString("printerSize", "2inch");
                editor.apply(); // Save selection
            }
        });

        threeInch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                twoInch.setChecked(false);
                editor.putString("printerSize", "3inch");
                editor.apply(); // Save selection
            }
        });

        bluetooth.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                usb.setChecked(false);
                editor.putString("printerType", "bluetooth");
                editor.apply(); // Save selection
            }
        });

        usb.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                bluetooth.setChecked(false);
                editor.putString("printerType", "usb");
                editor.apply(); // Save selection
            }
        });

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);

        printTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                String selectedSize = preferences.getString("printerSize", "2inch");
                String printerType = preferences.getString("printerType", "bluetooth");

                if (printerType.equals("bluetooth")) {

                    if (selectedSize.equals("2inch")) {
                        printTestReceiptTest(); // ✅ 2 inch BT test print
                    }
                    else if (selectedSize.equals("3inch")) {
                        printTestReceiptTest_3Inch(); // ✅ 3 inch BT test print
                    }
                    else {
                        Toast.makeText(CashCounterPrintrerActivity.this, "Please select print size", Toast.LENGTH_SHORT).show();
                    }
                }

                else if (printerType.equals("usb")) {
                    findUsbPrinterAndRequestPermission(); // ✅ Now USB will print!!
                }

                else if (printerType.equals("sunmi")) {
                    printdataSunmi(); // ✅ Sunmi print test
                }

                else {
                    Toast.makeText(CashCounterPrintrerActivity.this, "Please select a printer type", Toast.LENGTH_SHORT).show();
                }
            }
        });



        //step 6
        sunmiPrintHelper = SunmiPrintHelper.getInstance();
        sunmiPrinterService = SunmiPrintHelper.getInstance();
        sunmiPrintHelper.initSunmiPrinterService(this);
        sunmiPrintHelper.initPrinter();

    }

    //    step 7
    private void printdataSunmi() {

        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText("Inclusive of All Taxes\n", 30, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        sunmiPrintHelper.setAlign(1); // center align
        sunmiPrintHelper.printText("THANKS FOR VISITING SHOP\n", 22, true, false, null);
        sunmiPrintHelper.printText("HAVE A NICE DAY\n", 22, true, false, null);
        sunmiPrintHelper.setAlign(1); // center align

    }

    private void retrieveUsbDevicesFromPrefs(Context context) {
      prefs = context.getSharedPreferences("PrinterPrefs", Context.MODE_PRIVATE);
        String json = prefs.getString("usb_device_list", null);

        usbPrinterNames.clear();
        usbVendorIds.clear();

        if (json != null) {
            try {
                JSONArray array = new JSONArray(json);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    String deviceName = obj.getString("device_name");
                    int vendorId = obj.getInt("vendor_id");

                    usbPrinterNames.add(deviceName);
                    usbVendorIds.add(vendorId);

                    Log.d("USB_RETRIEVE", "📦 Device: " + deviceName + ", Vendor ID: " + vendorId);
                }

                if (!usbPrinterNames.isEmpty()) {
                    String first = usbPrinterNames.get(0) + " (Vendor ID: " + usbVendorIds.get(0) + ")";
                    navUSB.setText(first);

                    prefs.edit()
                            .putString("selected_usb_device", usbPrinterNames.get(0))
                            .putInt("selected_usb_vendor", usbVendorIds.get(0))
                            .apply();
                } else {
                    navUSB.setText("No USB printer found");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            navUSB.setText("No USB printers saved");
            Log.d("USB_RETRIEVE", "❌ No USB devices saved");
        }
    }

    private void printTestReceiptTest() {
        try {
            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

            final int CHARS_PER_LINE = 32; // For 2-inch printer
            final String DIVIDER = "--------------------------------\n";

            // Items header
            outputStream.write("Desc         Qty  Rate  Amount\n".getBytes());
            outputStream.write(DIVIDER.getBytes());

            outputStream.write((centerText("Inclusive of All Taxes", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write((centerText("THANKS FOR VISITING", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write((centerText("HAVE A NICE DAY", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write((centerText("Powered By COPIOUS", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // Left align

            outputStream.write("\n\n\n".getBytes());

            Toast.makeText(this, "Printer Tested Successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void printTestReceiptTest_3Inch() {
        try {
            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

            final int CHARS_PER_LINE = 48; // For 3-inch printer
            final String DIVIDER = "------------------------------------------------\n";

            // Header
            outputStream.write("Description           Qty   Rate    Amount\n".getBytes("UTF-8"));
            outputStream.write(DIVIDER.getBytes("UTF-8"));

            // ✅ Hardcoded sample items
            outputStream.write(String.format("%-20s %4s %7s %9s\n", "Burger", "2", "50.00", "100.00").getBytes("UTF-8"));
            outputStream.write(String.format("%-20s %4s %7s %9s\n", "French Fries", "1", "80.00", "80.00").getBytes("UTF-8"));
            outputStream.write(String.format("%-20s %4s %7s %9s\n", "Coke", "3", "30.00", "90.00").getBytes("UTF-8"));

            outputStream.write(DIVIDER.getBytes("UTF-8"));

            // Totals and footer
            outputStream.write(String.format("%-20s %25s %.2f\n", "Total", "", 270.00).getBytes("UTF-8"));
            outputStream.write(DIVIDER.getBytes("UTF-8"));
            outputStream.write((centerText("Inclusive of All Taxes", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));
            outputStream.write(DIVIDER.getBytes("UTF-8"));
            outputStream.write((centerText("THANKS FOR VISITING", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));
            outputStream.write((centerText("HAVE A NICE DAY", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));
            outputStream.write(DIVIDER.getBytes("UTF-8"));
            outputStream.write((centerText("Powered By COPIOUS", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));

// Extra paper feed for visibility
            outputStream.write("\n\n\n".getBytes()); // 6 blank lines


            Toast.makeText(this, "3-inch Printer Tested Successfully", Toast.LENGTH_SHORT).show();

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


    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private boolean isInnerPrinterAvailable() {
        innerPrinterDevice = findPrinterDevice();
        return innerPrinterDevice != null;
    }


//    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
//    private void connectToInnerPrinter() {
//        if (isPrinterConnected || outputStream != null) return;
//
//        innerPrinterDevice = findPrinterDevice();
//        if (innerPrinterDevice == null) {
//            Toast.makeText(this, "No paired printer found", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        try {
//            bluetoothSocket = innerPrinterDevice.createRfcommSocketToServiceRecord(SPP_UUID);
//            bluetoothSocket.connect();
//            outputStream = bluetoothSocket.getOutputStream();
//            isPrinterConnected = true;
//
//            // Log successful connection
//            Log.d("PRINTER_CONNECTED", "Connected to: " + innerPrinterDevice.getName() +
//                    " MAC: " + innerPrinterDevice.getAddress());
//
//        } catch (IOException e) {
//            e.printStackTrace();
//            Toast.makeText(this, "Failed to connect to printer", Toast.LENGTH_SHORT).show();
//        }
//    }


    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void connectToInnerPrinter() {
        // if already connected
        if (isPrinterConnected && outputStream != null) return;

        // get selected printer mac from prefs (if user selected one)
       prefs = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        String selectedMac = prefs.getString("selected_printer_mac", "");

        // permission check
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.BLUETOOTH_CONNECT}, REQUEST_BLUETOOTH_CONNECT_PERMISSION);
                return;
            }
        }

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            Log.e("PRINTER_CONN", "Bluetooth not supported");
            Toast.makeText(this, "Bluetooth not supported on device", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            Toast.makeText(this, "Please enable Bluetooth first", Toast.LENGTH_SHORT).show();
            return;
        }

        // run connection off main thread
        new Thread(() -> {
            try {
                // cancel discovery (very important, discovery blocks connections)
                if (bluetoothAdapter.isDiscovering()) {
                    bluetoothAdapter.cancelDiscovery();
                    Log.d("PRINTER_CONN", "Cancelled discovery before connect");
                }

                // find device: prefer MAC if available
                BluetoothDevice device = null;
                if (selectedMac != null && !selectedMac.isEmpty()) {
                    try {
                        device = bluetoothAdapter.getRemoteDevice(selectedMac);
                        Log.d("PRINTER_CONN", "Using selected MAC from prefs: " + selectedMac);
                    } catch (IllegalArgumentException iae) {
                        Log.w("PRINTER_CONN", "selected MAC invalid: " + selectedMac, iae);
                    }
                }

                // if no device via MAC, fallback to findPrinterDevice()
                if (device == null) {
                    Set<BluetoothDevice> paired = bluetoothAdapter.getBondedDevices();
                    if (paired == null || paired.isEmpty()) {
                        Log.e("PRINTER_CONN", "No paired devices");
                        runOnUiThread(() -> Toast.makeText(this, "No paired printer found", Toast.LENGTH_SHORT).show());
                        return;
                    }
                    // try to find named printers first
                    for (BluetoothDevice d : paired) {
                        String name = d.getName() == null ? "" : d.getName().toLowerCase();
                        if (name.contains("printer") || name.contains("pos") || name.contains("print")) {
                            device = d;
                            break;
                        }
                    }
                    if (device == null) {
                        device = paired.iterator().next(); // fallback to first paired
                        Log.d("PRINTER_CONN", "Fallback to first paired: " + device.getName() + " " + device.getAddress());
                    }
                }

                if (device == null) {
                    runOnUiThread(() -> Toast.makeText(this, "No printer device found", Toast.LENGTH_SHORT).show());
                    return;
                }

                innerPrinterDevice = device;

                // LOG available UUIDs (helps debugging)
                try {
                    if (device.getUuids() != null) {
                        for (android.os.ParcelUuid pu : device.getUuids()) {
                            Log.d("PRINTER_CONN", "Device UUID: " + pu.getUuid());
                        }
                    } else {
                        Log.d("PRINTER_CONN", "Device.getUuids() returned null");
                    }
                } catch (Exception e) {
                    Log.w("PRINTER_CONN", "Error reading UUIDs", e);
                }

                // Try standard SPP first
                boolean connected = false;
                BluetoothSocket socket = null;
                try {
                    socket = device.createRfcommSocketToServiceRecord(SPP_UUID);
                    socket.connect();
                    connected = true;
                    Log.d("PRINTER_CONN", "Connected using createRfcommSocketToServiceRecord");
                } catch (Exception e1) {
                    Log.w("PRINTER_CONN", "Standard RFCOMM connect failed, trying fallback...", e1);
                    // fallback reflection method
                    try {
                        java.lang.reflect.Method m = device.getClass().getMethod("createRfcommSocket", int.class);
                        socket = (BluetoothSocket) m.invoke(device, 1);
                        socket.connect();
                        connected = true;
                        Log.d("PRINTER_CONN", "Connected using reflection fallback");
                    } catch (Exception e2) {
                        Log.e("PRINTER_CONN", "Both connection methods failed", e2);
                    }
                }

                if (!connected || socket == null) {
                    runOnUiThread(() -> Toast.makeText(this, "Failed to connect to printer", Toast.LENGTH_SHORT).show());
                    return;
                }

                // success — set streams on main thread
                final BluetoothSocket finalSocket = socket;
                runOnUiThread(() -> {
                    try {
                        bluetoothSocket = finalSocket;
                        outputStream = bluetoothSocket.getOutputStream();
                        isPrinterConnected = true;
                       // Log.d("PRINTER_CONN", "Printer connected: " + device.getName() + " " + device.getAddress());
                        Toast.makeText(this, "Printer connected: ", Toast.LENGTH_SHORT).show();
                    } catch (IOException ioe) {
                        Log.e("PRINTER_CONN", "getOutputStream failed", ioe);
                        Toast.makeText(this, "Failed to get printer stream", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception ex) {
                Log.e("PRINTER_CONN", "Unexpected error connecting to printer", ex);
                runOnUiThread(() -> Toast.makeText(this, "Printer connection error: " + ex.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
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

        // ❗ ESC/POS Reset Printer
        buffer.write(new byte[]{0x1B, 0x40});

        // ---- Header ----
        buffer.write(centerText("** TEST PRINT **", 48).getBytes());
        buffer.write("\n".getBytes());
        buffer.write(centerText("--------------------------------", 48).getBytes());
        buffer.write("\n".getBytes());

        // ---- Body ----
        buffer.write(centerText("Demo USB Receipt Print", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("Restaurant Name: Demo Cafe", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("Date: 01/01/2025", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("--------------------------------", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("ITEM        QTY     AMOUNT", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("Burger       2      ₹100.00", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("Coke         1      ₹30.00", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("--------------------------------", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("TOTAL        ₹130.00", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("--------------------------------", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("Thank You! Visit Again :)", 48).getBytes());
        buffer.write("\n\n\n".getBytes());

        // ✅ Cut Command (If printer supports auto cutter)
        buffer.write(new byte[]{0x1D, 0x56, 0x41, 0x10});

        return buffer.toByteArray();
    }

    private void requestBtPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.BLUETOOTH_SCAN,
                            Manifest.permission.BLUETOOTH_CONNECT
                    },
                    101
            );
        }
    }


}*/


import android.Manifest;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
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
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.acural.acurestro.R;
import com.acural.acurestro.printerCon.PrinterManager;
import com.acural.acurestro.printerCon.PrinterType;
import com.acural.acurestro.printerUtils.SunmiPrintHelper;
import com.acural.acurestro.utils.BluetoothPrinterManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class CashCounterPrintrerActivity extends AppCompatActivity {


    public  static RadioButton bluetooth, usb, sunmi;
    LinearLayout visibleBluetooth, visibleUSB;
    TextView navBluetooth, navUSB;
    public static CheckBox twoInch, threeInch;
    ImageView back;
    Button printTest, exit;
    private boolean isLargeScreen = false;
    List<String> printerNames = new ArrayList<>();
    List<String> printerMacs = new ArrayList<>();
    List<String> usbPrinterNames = new ArrayList<>();
    List<Integer> usbVendorIds = new ArrayList<>();
    private boolean isBluetoothConnected = false;
    private static final int REQUEST_ENABLE_BT = 1;
    private static final int REQUEST_BLUETOOTH_CONNECT_PERMISSION = 2;
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothDevice printerDevice;
    private BluetoothSocket bluetoothSocket;
    private OutputStream outputStream;
    private boolean isPrinterConnected = false;
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private BluetoothDevice innerPrinterDevice;
    private SunmiPrintHelper sunmiPrintHelper;
    private SunmiPrintHelper sunmiPrinterService;
    private UsbManager usbManager;
    private UsbDevice usbDevice;
    private static final String ACTION_USB_PERMISSION = "com.acural.acurestro.UI.USB_PERMISSION";
    private UsbDeviceConnection usbConnection;
    private UsbInterface usbInterface;
    private UsbEndpoint usbEndpoint;
    private SharedPreferences prefs1;
    private static final int BT_PERMISSION_REQ = 1001;
    private BluetoothPrinterManager printer;
    private String mac1;
    private PrinterType selectedPrinterType = PrinterType.INNER;
    private String selectedExternalMac = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Detect screen size
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        float widthInches = metrics.widthPixels / metrics.xdpi;
        float heightInches = metrics.heightPixels / metrics.ydpi;
        double screenSizeInches = Math.sqrt(widthInches * widthInches + heightInches * heightInches);

        isLargeScreen = screenSizeInches >= 8.0;
        setContentView(isLargeScreen ? R.layout.activity_cash_counter_printrer_large : R.layout.activity_cash_counter_printrer);

        RelativeLayout mainContent = findViewById(R.id.main);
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


        bluetooth = findViewById(R.id.rbBluetooth);
        usb = findViewById(R.id.rbUSB);
        visibleBluetooth = findViewById(R.id.llBluetoothPrinter);
        visibleUSB = findViewById(R.id.llUsbPrinter);
        navBluetooth = findViewById(R.id.etMacAddress);
        navUSB = findViewById(R.id.etUsbMacAddress);
        back= findViewById(R.id.imgBackCash);
        twoInch= findViewById(R.id.checkBox2Inch);
        threeInch= findViewById(R.id.checkBox3Inch);
        printTest= findViewById(R.id.btnTestPrinter);
        exit= findViewById(R.id.btnExit);
        sunmi= findViewById(R.id.rbSunmi);

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();

        for (UsbDevice device : deviceList.values()) {
            Log.d("USB_INFO", "Device Name: " + device.getDeviceName());
            Log.d("USB_INFO", "Vendor ID: " + device.getVendorId());
            Log.d("USB_INFO", "Product ID: " + device.getProductId());
        }

        exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        retrieveUsbDevicesFromPrefs(this);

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
        prefs1 = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
        mac1 = prefs1.getString("selected_printer_mac", null);
        if (mac1 != null && !mac1.isEmpty( )){
            attemptBluetoothConnection(mac1);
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
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        bluetooth.setOnClickListener(v -> {
            bluetooth.setChecked(true);
            usb.setChecked(false);
            sunmi.setChecked(false);

            navBluetooth.setVisibility(View.VISIBLE);  // ✅ show Bluetooth printer name
            navUSB.setVisibility(View.GONE);// ❌ hide USB text view

        });

        usb.setOnClickListener(v -> {
            bluetooth.setChecked(false);
            usb.setChecked(true);
            sunmi.setChecked(false);

            navBluetooth.setVisibility(View.GONE);     // ❌ hide Bluetooth printer
            navUSB.setVisibility(View.VISIBLE);        // ✅ show USB printer name

        });

        SharedPreferences prefs = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);

        String printerType = prefs.getString("printerType", "bluetooth");
        String selectedSize = prefs.getString("printerSize", "2inch"); // default 2inch

        String json = prefs.getString("paired_printers", null);
        SharedPreferences.Editor editor = prefs.edit();

        //usb id retreive from recipt activity
        String deviceName = prefs.getString("device_name", "Not Found");
        int vendorId = prefs.getInt("vendor_id", -1);

        Log.d("USB_RETRIEVE", "Device: " + deviceName + ", Vendor ID: " + vendorId);

        if (json != null) {
            try {
                JSONArray printerArray = new JSONArray(json);
                for (int i = 0; i < printerArray.length(); i++) {
                    JSONObject obj = printerArray.getJSONObject(i);
                    printerNames.add(obj.getString("name"));
                    printerMacs.add(obj.getString("mac"));
                }

                if (!printerNames.isEmpty()) {
                    String defaultText = printerNames.get(0) + " (" + printerMacs.get(0) + ")";
                    navBluetooth.setText(defaultText);
                    prefs.edit()
                            .putString("selected_printer_name", printerNames.get(0))
                            .putString("selected_printer_mac", printerMacs.get(0))
                            .apply();

                } else {
                    navBluetooth.setText("No printer available");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            navBluetooth.setText("No paired printers");
        }

       /* // On click of Bluetooth printer text
        navBluetooth.setOnClickListener(v -> {
            if (printerNames.isEmpty()) {
                navBluetooth.setText("No printers found");
                return;
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Select Bluetooth Printer");
            builder.setItems(printerNames.toArray(new String[0]), (dialog, which) -> {
                String name = printerNames.get(which);
                String mac = printerMacs.get(which);
                navBluetooth.setText(name + " (" + mac + ")");
                closePrinterConnection();
                prefs.edit()
                        .putString("selected_printer_name", name)
                        .putString("selected_printer_mac", mac)
                        .apply();
                attemptBluetoothConnection();
            });
            builder.show();
        });*/

        navBluetooth.setOnClickListener(v -> {

            if (printerNames.isEmpty()) {
                navBluetooth.setText("No printers found");
                return;
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Select Bluetooth Printer");

            builder.setItems(printerNames.toArray(new String[0]), (dialog, which) -> {

                String name = printerNames.get(which);
                String mac = printerMacs.get(which);

                navBluetooth.setText(name + " (" + mac + ")");

                // 🔌 Step 1: Disconnect old printer safely
                PrinterManager.getInstance().disconnect();

               /* prefs.edit() .remove("selected_printer_name")
                        .remove("selected_printer_mac")
                        .apply();*/
            // ⏳ Small delay for Bluetooth stack stability
                new Handler(Looper.getMainLooper()).postDelayed(() -> {

                    // 💾 Step 2: Save selected printer (overwrite old automatically)
                    prefs.edit()
                            .putString("selected_printer_name", name)
                            .putString("selected_printer_mac", mac)
                            .apply();

                    // 🔄 Step 3: Connect selected printer BY MAC
                    connectSelectedPrinter(mac);
                   // attemptBluetoothConnection(mac);

                }, 300);

            });

            builder.show();
        });


        navUSB.setOnClickListener(v -> {
            if (usbPrinterNames.isEmpty()) {
                navUSB.setText("No USB printers found");
                return;
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Select USB Printer");
            builder.setItems(usbPrinterNames.toArray(new String[0]), (dialog, which) -> {
                String name = usbPrinterNames.get(which);
                int vendor = usbVendorIds.get(which);
                navUSB.setText(name + " (Vendor ID: " + vendor + ")");

                SharedPreferences prefss = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                prefss.edit()
                        .putString("selected_usb_device", name)
                        .putInt("selected_usb_vendor", vendor)
                        .apply();
            });
            builder.show();
        });

        sunmi.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                bluetooth.setChecked(false);
                usb.setChecked(false);
                editor.putString("printerType", "sunmi");
                editor.apply(); // ✅ Save sunmi selection
            }
        });


        // Set checkbox according to saved value
        if (selectedSize.equals("2inch")) {
            twoInch.setChecked(true);
            threeInch.setChecked(false);
        } else {
            threeInch.setChecked(true);
            twoInch.setChecked(false);
        }

        if (printerType.equals("bluetooth")) {
            bluetooth.setChecked(true);
            usb.setChecked(false);
            sunmi.setChecked(false);

            navBluetooth.setVisibility(View.VISIBLE);
            navUSB.setVisibility(View.GONE);
        } else if (printerType.equals("usb")) {
            usb.setChecked(true);
            bluetooth.setChecked(false);
            sunmi.setChecked(false);

            navUSB.setVisibility(View.VISIBLE);
            navBluetooth.setVisibility(View.GONE);
        } else if (printerType.equals("sunmi")) {
            sunmi.setChecked(true);
            bluetooth.setChecked(false);
            usb.setChecked(false);

            navBluetooth.setVisibility(View.GONE);
            navUSB.setVisibility(View.GONE);
        }



        // Set listener
        twoInch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                threeInch.setChecked(false);
                editor.putString("printerSize", "2inch");
                editor.apply(); // Save selection
            }
        });

        threeInch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                twoInch.setChecked(false);
                editor.putString("printerSize", "3inch");
                editor.apply(); // Save selection
            }
        });

        bluetooth.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                usb.setChecked(false);
                editor.putString("printerType", "bluetooth");
                editor.apply(); // Save selection
            }
        });

        usb.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                bluetooth.setChecked(false);
                editor.putString("printerType", "usb");
                editor.apply(); // Save selection
            }
        });

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);

        printTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                String selectedSize = preferences.getString("printerSize", "2inch");
                String printerType = preferences.getString("printerType", "bluetooth");

                if (printerType.equals("bluetooth")) {

                    if (selectedSize.equals("2inch")) {
                        printTestReceiptTest(); // ✅ 2 inch BT test print
                    }
                    else if (selectedSize.equals("3inch")) {
                        printTestReceiptTest_3Inch(); // ✅ 3 inch BT test print
                    }
                    else {
                        Toast.makeText(CashCounterPrintrerActivity.this, "Please select print size", Toast.LENGTH_SHORT).show();
                    }
                }

                else if (printerType.equals("usb")) {
                    findUsbPrinterAndRequestPermission(); // ✅ Now USB will print!!
                }

                else if (printerType.equals("sunmi")) {
                    printdataSunmi(); // ✅ Sunmi print test
                }

                else {
                    Toast.makeText(CashCounterPrintrerActivity.this, "Please select a printer type", Toast.LENGTH_SHORT).show();
                }
            }
        });



        //step 6
        sunmiPrintHelper = SunmiPrintHelper.getInstance();
        sunmiPrinterService = SunmiPrintHelper.getInstance();
        sunmiPrintHelper.initSunmiPrinterService(this);
        sunmiPrintHelper.initPrinter();

    }

    //    step 7
    private void printdataSunmi() {

        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);
        sunmiPrintHelper.setAlign(1);
        sunmiPrintHelper.printText("Inclusive of All Taxes\n", 30, true, false, null);
        sunmiPrintHelper.printText("--------------------------------\n", 22, false, false, null);

        sunmiPrintHelper.setAlign(1); // center align
        sunmiPrintHelper.printText("THANKS FOR VISITING SHOP\n", 22, true, false, null);
        sunmiPrintHelper.printText("HAVE A NICE DAY\n", 22, true, false, null);
        sunmiPrintHelper.setAlign(1); // center align

    }

    private void retrieveUsbDevicesFromPrefs(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("PrinterPrefs", Context.MODE_PRIVATE);
        String json = prefs.getString("usb_device_list", null);

        usbPrinterNames.clear();
        usbVendorIds.clear();

        if (json != null) {
            try {
                JSONArray array = new JSONArray(json);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    String deviceName = obj.getString("device_name");
                    int vendorId = obj.getInt("vendor_id");

                    usbPrinterNames.add(deviceName);
                    usbVendorIds.add(vendorId);

                    Log.d("USB_RETRIEVE", "📦 Device: " + deviceName + ", Vendor ID: " + vendorId);
                }

                if (!usbPrinterNames.isEmpty()) {
                    String first = usbPrinterNames.get(0) + " (Vendor ID: " + usbVendorIds.get(0) + ")";
                    navUSB.setText(first);

                    prefs.edit()
                            .putString("selected_usb_device", usbPrinterNames.get(0))
                            .putInt("selected_usb_vendor", usbVendorIds.get(0))
                            .apply();
                } else {
                    navUSB.setText("No USB printer found");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            navUSB.setText("No USB printers saved");
            Log.d("USB_RETRIEVE", "❌ No USB devices saved");
        }
    }

    private void printTestReceiptTest() {
        try {
           /* if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }*/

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

            // Items header
            outputStream.write("Desc         Qty  Rate  Amount\n".getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write((centerText("Inclusive of All Taxes", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write((centerText("THANKS FOR VISITING", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write((centerText("HAVE A NICE DAY", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(DIVIDER.getBytes());
            outputStream.write((centerText("Powered By COPIOUS", CHARS_PER_LINE) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x61, 0x00}); // Left align

            outputStream.write("\n\n\n".getBytes());

            Toast.makeText(this, "Printer Tested Successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

//    private void printTestReceiptTest_3Inch() {
//        try {
//            if (outputStream == null) {
//                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
//                return;
//            }
//
//            final int CHARS_PER_LINE = 48; // For 3-inch printer
//            final String DIVIDER = "------------------------------------------------\n";
//
//            // Header
//            outputStream.write("Description           Qty   Rate    Amount\n".getBytes("UTF-8"));
//            outputStream.write(DIVIDER.getBytes("UTF-8"));
//
//            // ✅ Hardcoded sample items
//            outputStream.write(String.format("%-20s %4s %7s %9s\n", "Burger", "2", "50.00", "100.00").getBytes("UTF-8"));
//            outputStream.write(String.format("%-20s %4s %7s %9s\n", "French Fries", "1", "80.00", "80.00").getBytes("UTF-8"));
//            outputStream.write(String.format("%-20s %4s %7s %9s\n", "Coke", "3", "30.00", "90.00").getBytes("UTF-8"));
//
//            outputStream.write(DIVIDER.getBytes("UTF-8"));
//
//            // Totals and footer
//            outputStream.write(String.format("%-20s %25s %.2f\n", "Total", "", 270.00).getBytes("UTF-8"));
//            outputStream.write(DIVIDER.getBytes("UTF-8"));
//            outputStream.write((centerText("Inclusive of All Taxes", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));
//            outputStream.write(DIVIDER.getBytes("UTF-8"));
//            outputStream.write((centerText("THANKS FOR VISITING", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));
//            outputStream.write((centerText("HAVE A NICE DAY", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));
//            outputStream.write(DIVIDER.getBytes("UTF-8"));
//            outputStream.write((centerText("Powered By COPIOUS", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));
//
//            // Extra paper feed for visibility
//            outputStream.write("\n\n\n".getBytes()); // 6 blank lines
//
//
//            Toast.makeText(this, "3-inch Printer Tested Successfully", Toast.LENGTH_SHORT).show();
//
//        } catch (IOException e) {
//            e.printStackTrace();
//            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
//        }
//    }


    private void printTestReceiptTest_3Inch() {
        try {
            outputStream = PrinterManager.getInstance().getOutputStream();

            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

            final int CHARS_PER_LINE = 48; // 3-inch printer
            final String DIVIDER = "------------------------------------------------\n";

            outputStream.write("Description           Qty   Rate    Amount\n".getBytes("UTF-8"));
            outputStream.write(DIVIDER.getBytes("UTF-8"));

            outputStream.write(String.format("%-20s %4s %7s %9s\n",
                    "Burger", "2", "50.00", "100.00").getBytes("UTF-8"));

            outputStream.write(String.format("%-20s %4s %7s %9s\n",
                    "French Fries", "1", "80.00", "80.00").getBytes("UTF-8"));

            outputStream.write(String.format("%-20s %4s %7s %9s\n",
                    "Coke", "3", "30.00", "90.00").getBytes("UTF-8"));

            outputStream.write(DIVIDER.getBytes("UTF-8"));
            outputStream.write(String.format("%-20s %25s %.2f\n",
                    "Total", "", 270.00).getBytes("UTF-8"));

            outputStream.write(DIVIDER.getBytes("UTF-8"));
            outputStream.write((centerText("Inclusive of All Taxes", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));
            outputStream.write((centerText("THANKS FOR VISITING", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));
            outputStream.write((centerText("HAVE A NICE DAY", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));
            outputStream.write((centerText("Powered By COPIOUS", CHARS_PER_LINE) + "\n").getBytes("UTF-8"));

            outputStream.write("\n\n\n".getBytes());

            Toast.makeText(this, "3-inch Printer Tested Successfully", Toast.LENGTH_SHORT).show();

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
    private boolean isInnerPrinterAvailable() {
        innerPrinterDevice = findPrinterDevice();
        return innerPrinterDevice != null;
    }


   /* @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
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
    }*/

    ///  m**************************************

   /* @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void connectToInnerPrinter() {

        new Thread(() -> {

            try {
                // ✅ If already connected and socket is valid → reuse
                if (bluetoothSocket != null &&
                        bluetoothSocket.isConnected() &&
                        outputStream != null) {

                    Log.d("PRINTER", "Already connected");
                    return;
                }

                // ❗ Close old socket if exists
                closePrinterConnection();

                innerPrinterDevice = findPrinterDevice();
                if (innerPrinterDevice == null) {
                    runOnUiThread(() ->
                            Toast.makeText(this,
                                    "No paired printer found",
                                    Toast.LENGTH_SHORT).show()
                    );
                    return;
                }

                bluetoothSocket =
                        innerPrinterDevice.createRfcommSocketToServiceRecord(SPP_UUID);

                // ❗ VERY IMPORTANT
           //     BluetoothAdapter.getDefaultAdapter().cancelDiscovery();

                bluetoothSocket.connect(); // ⏳ blocking call

                outputStream = bluetoothSocket.getOutputStream();
                isPrinterConnected = true;

                Log.d("PRINTER_CONNECTED",
                        "Connected to: " + innerPrinterDevice.getName());

            } catch (IOException e) {

                isPrinterConnected = false;
                e.printStackTrace();

                runOnUiThread(() ->
                        Toast.makeText(this,
                                "Printer connection failed",
                                Toast.LENGTH_SHORT).show()
                );
            }

        }).start();
    }
*/

  /*  private void checkBluetoothConnectPermissionAndConnect(String mac) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, REQUEST_BLUETOOTH_CONNECT_PERMISSION);
        } else {
            if (isInnerPrinterAvailable()) {
                if (selectedPrinterType == PrinterType.INNER) {
                    connectToInnerPrinter();
                } else if (selectedPrinterType == PrinterType.EXTERNAL
                        && selectedExternalMac != null) {
                    connectSelectedPrinter(selectedExternalMac);
                }
            } else {
                Toast.makeText(this, "Inner printer not available", Toast.LENGTH_SHORT).show();
            }
        }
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
    }*/



    /// #########################
    private void requestBluetoothPermissions() {
        ActivityCompat.requestPermissions(
                this,
                new String[]{
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN
                },
                BT_PERMISSION_REQ
        );
    }
    private boolean hasBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
                    &&
                    ContextCompat.checkSelfPermission(this,
                            Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }
    private void attemptBluetoothConnection(String mac) {

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            Toast.makeText(this,
                    "Bluetooth not supported",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            Intent enableBtIntent =
                    new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
            return;
        }

        if (!hasBluetoothPermissions()) {
            requestBluetoothPermissions();
            return;
        }

        connectBasedOnPrinterType(mac);
    }
    private void connectBasedOnPrinterType(String mac) {

        if (selectedPrinterType == PrinterType.INNER) {
            connectToInnerPrinter();

        } else if (selectedPrinterType == PrinterType.EXTERNAL
                && mac != null) {
            connectSelectedPrinter(mac);
        }
    }



    ///************************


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

        // ❗ ESC/POS Reset Printer
        buffer.write(new byte[]{0x1B, 0x40});

        // ---- Header ----
        buffer.write(centerText("** TEST PRINT **", 48).getBytes());
        buffer.write("\n".getBytes());
        buffer.write(centerText("--------------------------------", 48).getBytes());
        buffer.write("\n".getBytes());

        // ---- Body ----
        buffer.write(centerText("Demo USB Receipt Print", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("Restaurant Name: Demo Cafe", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("Date: 01/01/2025", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("--------------------------------", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("ITEM        QTY     AMOUNT", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("Burger       2      ₹100.00", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("Coke         1      ₹30.00", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("--------------------------------", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("TOTAL        ₹130.00", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("--------------------------------", 48).getBytes());
        buffer.write("\n".getBytes());

        buffer.write(centerText("Thank You! Visit Again :)", 48).getBytes());
        buffer.write("\n\n\n".getBytes());

        // ✅ Cut Command (If printer supports auto cutter)
        buffer.write(new byte[]{0x1D, 0x56, 0x41, 0x10});

        return buffer.toByteArray();
    }
    private void closePrinterConnection() {
        try {
            if (outputStream != null) {
                outputStream.close();
                outputStream = null;
            }
            if (bluetoothSocket != null) {
                bluetoothSocket.close();
                bluetoothSocket = null;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        isPrinterConnected = false;
    }

   /* @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == BT_PERMISSION_REQ) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                if (selectedPrinterType == PrinterType.INNER) {
                    connectToInnerPrinter();
                } else if (selectedPrinterType == PrinterType.EXTERNAL
                        && selectedExternalMac != null) {
                    connectSelectedPrinter(mac1);
                }
            } else {
                Toast.makeText(this,
                        "Bluetooth permission required",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }*/

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == BT_PERMISSION_REQ) {

            boolean granted = true;
            for (int res : grantResults) {
                if (res != PackageManager.PERMISSION_GRANTED) {
                    granted = false;
                    break;
                }
            }

            if (granted) {
                connectBasedOnPrinterType(selectedExternalMac);
            } else {
                Toast.makeText(this,
                        "Bluetooth permission required",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void requestBtPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{Manifest.permission.BLUETOOTH_CONNECT},
                        101
                );
            }
        }
    }


  /*  @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void connectSelectedPrinter(String macAddress) {

        new Thread(() -> {
            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
            if (adapter == null) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Bluetooth not supported", Toast.LENGTH_SHORT).show()
                );
                return;
            }

            BluetoothDevice device = adapter.getBondedDevices().stream().filter(d -> d.getAddress().equals(macAddress)).findFirst().orElse(null);

            if (device == null) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Selected printer not paired", Toast.LENGTH_SHORT).show()
                );
                return;
            }

            try {
                // 🔑 Disconnect old printer inside PrinterManager
                BluetoothSocket socket = device.createRfcommSocketToServiceRecord(SPP_UUID);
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
                adapter.cancelDiscovery();
                socket.connect();

                // 🔑 Save new socket in PrinterManager
                PrinterManager.getInstance().setSocket(socket);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Connected to " + device.getName(), Toast.LENGTH_SHORT).show();
                });

            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Printer connection failed", Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }*/


    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void connectToInnerPrinter() {

        BluetoothDevice innerPrinter = findPrinterDevice();
        if (innerPrinter == null) {
            Toast.makeText(this, "No inner printer found", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                BluetoothSocket socket =
                        innerPrinter.createRfcommSocketToServiceRecord(SPP_UUID);

                BluetoothAdapter.getDefaultAdapter().cancelDiscovery();
                socket.connect();

                PrinterManager.getInstance().connect(
                        socket,
                        innerPrinter.getAddress()
                );

                runOnUiThread(() ->
                        Toast.makeText(this,
                                "Inner printer connected",
                                Toast.LENGTH_SHORT).show()
                );

            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this,
                                "Inner printer connection failed",
                                Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }
    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void connectSelectedPrinter(String macAddress) {

        new Thread(() -> {
            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
            if (adapter == null) {
                runOnUiThread(() ->
                        Toast.makeText(this,
                                "Bluetooth not supported",
                                Toast.LENGTH_SHORT).show());
                return;
            }

            BluetoothDevice device = adapter.getBondedDevices().stream().filter(d -> d.getAddress().equals(macAddress)).findFirst().orElse(null);

            if (device == null) {
                runOnUiThread(() ->
                        Toast.makeText(this,
                                "Printer not paired",
                                Toast.LENGTH_SHORT).show());
                return;
            }

            try {
                adapter.cancelDiscovery();

                BluetoothSocket socket =
                        device.createRfcommSocketToServiceRecord(SPP_UUID);

                socket.connect();

                PrinterManager.getInstance().connect(
                        socket,
                        device.getAddress()
                );

                runOnUiThread(() ->
                        Toast.makeText(this,
                                "Connected to " + device.getName(),
                                Toast.LENGTH_SHORT).show());

            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this,
                                "Printer connection failed",
                                Toast.LENGTH_SHORT).show());
            }
        }).start();
    }



}
