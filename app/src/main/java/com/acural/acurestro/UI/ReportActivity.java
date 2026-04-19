package com.acural.acurestro.UI;

import android.Manifest;
import android.app.ComponentCaller;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.acural.acurestro.R;
import com.acural.acurestro.printerCon.PrinterManager;
import com.acural.acurestro.printerUtils.SunmiPrintHelper;
import com.acural.acurestro.utils.DatabaseHelper;
import com.acural.acurestro.utils.SessionManager;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class ReportActivity extends AppCompatActivity {

    private EditText etFromDate, etToDate;
    private TextView totalTicket, totalAmount, baseAmount, sgst, cgst, upi, card, cash;
    private Button search, printReport;
    //step1
    private SunmiPrintHelper sunmiPrintHelper;
    private SunmiPrintHelper sunmiPrinterService;
    private boolean isLargeScreen = false;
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

    private static final String KEY_USER_GST_RATE = "USER_GST_RATE";
    private static final String PREFS_NAME = "AppPrefs";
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
            setContentView(R.layout.activity_report_large);
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_report);
        }

        LinearLayout mainContent1 = findViewById(R.id.main);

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

        etFromDate = findViewById(R.id.etFromDate);
        etToDate = findViewById(R.id.etToDate);
        search = findViewById(R.id.btnSearch);
        printReport = findViewById(R.id.btnPrintReport);
        totalTicket = findViewById(R.id.tvTotalTicket);
        totalAmount = findViewById(R.id.tvTotalAmount);
        baseAmount = findViewById(R.id.tvBaseAmount);
        sgst = findViewById(R.id.tvSGST);
        cgst = findViewById(R.id.tvCGST);
        upi = findViewById(R.id.tvUPI);
        card = findViewById(R.id.tvCard);
        cash = findViewById(R.id.tvCash);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

// Back icon set karo
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back); // apna drawable icon lagao

// Back icon pe click ka listener
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed(); // ya finish(); bhi kar sakte ho
            }
        });


        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
       // attemptBluetoothConnection();

        sunmiPrintHelper = SunmiPrintHelper.getInstance();
        sunmiPrinterService = SunmiPrintHelper.getInstance();
        sunmiPrintHelper.initSunmiPrinterService(this);
        sunmiPrintHelper.initPrinter();

        // ✅ Set default date to today
        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Calendar.getInstance().getTime());
        etFromDate.setText(today);
        etToDate.setText(today);

        // 🔁 Automatically load data when activity starts
        fetchOrdersDataViaDate(today, today);

        // ✅ Add listener to update UI on date change
        etFromDate.setOnClickListener(v -> showDatePickerDialog(etFromDate));
        etToDate.setOnClickListener(v -> showDatePickerDialog(etToDate));

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);

        printReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                printdata();

                SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                String selectedSize = preferences.getString("printerSize", "2inch");
                String printerType = preferences.getString("printerType", "bluetooth"); // bluetooth or usb

                // 🔁 Unified Print logic based on saved printerType and printerSize
                if (printerType.equals("bluetooth")) {
                    if (selectedSize.equals("2inch")) {
                        printTestReceiptReport(); // ✅ Always call for 2-inch
                    } else if (selectedSize.equals("3inch")) {
                        printTestReceiptThreeInchReports(); // ✅ 3-inch Bluetooth
                    } else {
                        Toast.makeText(ReportActivity.this, "Please select a print size", Toast.LENGTH_SHORT).show();
                        printReport.setEnabled(true);
                        return;
                    }
                } else if (printerType.equals("usb")) {
                    findUsbPrinterAndRequestPermission(); // ✅ USB print
                } else if (printerType.equals("sunmi")) {
                    printdata(); // ✅ Sunmi print call
                } else {
                    Toast.makeText(ReportActivity.this, "Please select printer type in settings", Toast.LENGTH_SHORT).show();
                    printReport.setEnabled(true);
                    return;
                }

            }
        });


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
    }
*/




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
       // disconnectBluetooth();
    }



    private void printTestReceiptThreeInchReports() {
        try {
            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🔹 Fetch values
            String fromDatePrint = etFromDate.getText().toString().trim();
            String toDatePrint = etToDate.getText().toString().trim();

            String totalOrderPrint = totalTicket.getText().toString().trim();
            String totalAmountPrint = totalAmount.getText().toString().trim();
            String baseAmountPrint = baseAmount.getText().toString().trim();
            String sgstPrint = sgst.getText().toString().trim();
            String cgstPrint = cgst.getText().toString().trim();
            String upiPrint = upi.getText().toString().trim();
            String cardPrint = card.getText().toString().trim();
            String cashPrint = cash.getText().toString().trim();

            // 🔹 Header
            outputStream.write((centerText("|Report Summary|", 48) + "\n").getBytes());
            outputStream.write((centerText("------------------------------------------------", 48) + "\n").getBytes());

            // 🔹 Date Range
            outputStream.write((centerText("From Date : " + fromDatePrint, 48) + "\n").getBytes());
            outputStream.write((centerText("To Date   : " + toDatePrint, 48) + "\n").getBytes());
            outputStream.write((centerText("------------------------------------------------", 48) + "\n").getBytes());

            // 🔹 Order Summary
            outputStream.write((centerText("Total Orders : " + totalOrderPrint, 48) + "\n").getBytes());
            outputStream.write((centerText("Total Amount : ₹" + totalAmountPrint, 48) + "\n").getBytes());
            outputStream.write((centerText("Base Amount  : ₹" + baseAmountPrint, 48) + "\n").getBytes());
            outputStream.write((centerText("SGST (2.5%)  : ₹" + sgstPrint, 48) + "\n").getBytes());
            outputStream.write((centerText("CGST (2.5%)  : ₹" + cgstPrint, 48) + "\n").getBytes());
            outputStream.write((centerText("------------------------------------------------", 48) + "\n").getBytes());

            // 🔹 Payment Type Summary
            outputStream.write((centerText("Payment Mode Summary", 48) + "\n").getBytes());
            outputStream.write((centerText("UPI   : ₹" + upiPrint, 48) + "\n").getBytes());
            outputStream.write((centerText("Card  : ₹" + cardPrint, 48) + "\n").getBytes());
            outputStream.write((centerText("Cash  : ₹" + cashPrint, 48) + "\n").getBytes());
            outputStream.write((centerText("------------------------------------------------", 48) + "\n").getBytes());

            // 🔹 Uploading Tickets (Bold)
            outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold ON
            outputStream.write((centerText("Uploading Tickets : 0", 48) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold OFF
//            outputStream.write((centerText("------------------------------------------------", 48) + "\n\n\n\n\n").getBytes());
            outputStream.write((centerText("------------------------------------------------", 48) + "\n").getBytes());
            // 🔹 Footer
            outputStream.write("\n\n\n".getBytes());
            outputStream.flush();

            Toast.makeText(this, "Printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }



    private void printTestReceiptReport() {
        try {
           /* if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }*/

            PrinterManager pm = PrinterManager.getInstance();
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


            // 🔹 Fetch values from fields
            String fromDatePrint = etFromDate.getText().toString().trim();
            String toDatePrint = etToDate.getText().toString().trim();

            String totalOrderPrint = totalTicket.getText().toString().trim();
            String totalAmountPrint = totalAmount.getText().toString().trim();
            String baseAmountPrint = baseAmount.getText().toString().trim();
            String sgstPrint = sgst.getText().toString().trim();
            String cgstPrint = cgst.getText().toString().trim();
            String upiPrint = upi.getText().toString().trim();
            String cardPrint = card.getText().toString().trim();
            String cashPrint = cash.getText().toString().trim();

            // 🔹 Header
            outputStream.write(centerText("|Report Summary|", 32).getBytes());
            outputStream.write("\n".getBytes());

            // 🔹 Data
            outputStream.write(String.format("From Date     : %s\n", fromDatePrint).getBytes());
            outputStream.write(String.format("To Date       : %s\n", toDatePrint).getBytes());
            outputStream.write("--------------------------------\n".getBytes());

            outputStream.write(String.format("Total Orders  : %s\n", totalOrderPrint).getBytes());
            outputStream.write(String.format("Total Amount  : %s\n", totalAmountPrint).getBytes());
            outputStream.write(String.format("Base Amount   : %s\n", baseAmountPrint).getBytes());
            outputStream.write(String.format("SGST          : %s\n", sgstPrint).getBytes());
            outputStream.write(String.format("CGST          : %s\n", cgstPrint).getBytes());
            outputStream.write(String.format("UPI           : %s\n", upiPrint).getBytes());
            outputStream.write(String.format("Card          : %s\n", cardPrint).getBytes());
            outputStream.write(String.format("Cash          : %s\n", cashPrint).getBytes());

            outputStream.write("--------------------------------\n".getBytes());

            // 🔹 Highlighted Line (Uploading Tickets)
            outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold ON
            outputStream.write("Uploading Tickets : 0\n".getBytes());
            outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold OFF

//            outputStream.write("--------------------------------\n\n\n\n\n\n\n".getBytes());
            outputStream.write("--------------------------------\n\n".getBytes());

            // 🔹 Feed paper
            outputStream.write("\n\n\n".getBytes());
            outputStream.flush();

            Toast.makeText(this, "Report printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }



    //step 3
    private void printdata() {
        sunmiPrintHelper.setAlign(1); // center align
        sunmiPrintHelper.printText("Report Summary\n", 25f, true, false, "DEFAULT");

        sunmiPrintHelper.setAlign(1); // left align

        String fromDatePrint = etFromDate.getText().toString().trim();
        String toDatePrint = etToDate.getText().toString().trim();

        String totalOrderPrint = totalTicket.getText().toString().trim();
        String totalAmountPrint = totalAmount.getText().toString().trim();
        String baseAmountPrint = baseAmount.getText().toString().trim();
        String sgstPrint = sgst.getText().toString().trim();
        String cgstPrint = cgst.getText().toString().trim();
        String upiPrint = upi.getText().toString().trim();
        String cardPrint = card.getText().toString().trim();
        String cashPrint = cash.getText().toString().trim();

        sunmiPrintHelper.printText("From Date     : " + fromDatePrint + "\n", 20f, false, false, "DEFAULT");
        sunmiPrintHelper.printText("To Date       : " + toDatePrint + "\n", 20f, false, false, "DEFAULT");
        sunmiPrintHelper.printText("--------------------------------\n", 20f, false, false, "DEFAULT");

        sunmiPrintHelper.printText("Total Orders  : " + totalOrderPrint + "\n", 20f, false, false, "DEFAULT");
        sunmiPrintHelper.printText("Total Amount  : " + totalAmountPrint + "\n", 20f, false, false, "DEFAULT");
        sunmiPrintHelper.printText("Base Amount   : " + baseAmountPrint + "\n", 20f, false, false, "DEFAULT");
        sunmiPrintHelper.printText("SGST          : " + sgstPrint + "\n", 20f, false, false, "DEFAULT");
        sunmiPrintHelper.printText("CGST          : " + cgstPrint + "\n", 20f, false, false, "DEFAULT");
        sunmiPrintHelper.printText("UPI           : " + upiPrint + "\n", 20f, false, false, "DEFAULT");
        sunmiPrintHelper.printText("Card          : " + cardPrint + "\n", 20f, false, false, "DEFAULT");
        sunmiPrintHelper.printText("Cash          : " + cashPrint + "\n", 20f, false, false, "DEFAULT");

        sunmiPrintHelper.printText("--------------------------------\n", 20f, false, false, "DEFAULT");
        sunmiPrintHelper.printText("Uploading Tickets : 0\n", 20f, true, false, "DEFAULT");

        sunmiPrintHelper.feedPaper(); // Feed paper to give gap at end
    }



    private void showDatePickerDialog(EditText editText) {

        Calendar calendar = Calendar.getInstance();
        DatePickerDialog picker = new DatePickerDialog(this,
                (view, y, m, d) -> {
                    String sel = String.format(Locale.getDefault(), "%02d/%02d/%04d", d, (m + 1), y);
                    editText.setText(sel);

                    String fromStr = etFromDate.getText().toString().trim();
                    String toStr   = etToDate.getText().toString().trim();

                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                        Date from = fromStr.isEmpty() ? null : sdf.parse(fromStr);
                        Date to   = toStr.isEmpty() ? null : sdf.parse(toStr);
                        Date selDate = sdf.parse(sel);

                        // 🟢 If setting FROM date
                        if (editText == etFromDate && to != null && from != null && to.before(from)) {
                            etToDate.setText(sel);     // auto-adjust To date
                        }

                        // 🟢 Fetch data when both filled
                        if (!fromStr.isEmpty() && !toStr.isEmpty()) {
                            fetchOrdersDataViaDate(fromStr, toStr);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },

                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // 🛑 Lock To-Date picker to not allow earlier dates
        if (editText == etToDate && !etFromDate.getText().toString().isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                Date from = sdf.parse(etFromDate.getText().toString());
                if (from != null) picker.getDatePicker().setMinDate(from.getTime());
            } catch (Exception e) { e.printStackTrace(); }
        }

        picker.show();
    }




    private String centerText(String text, int width) {
        if (text.length() >= width) return text;
        int leftPadding = (width - text.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < leftPadding; i++) sb.append(" ");
        sb.append(text);
        return sb.toString();
    }



    private void fetchPaidOrdersData() {
        SQLiteDatabase db = new DatabaseHelper(this).getReadableDatabase();

        String query = "SELECT order_no, SUM(including_gst) as total_price, SUM(total_amount_without_gst) as base_price, payment_mode " +
                "FROM AcuRestro WHERE payment_status='Paid' GROUP BY order_no, payment_mode";
        Cursor cursor = db.rawQuery(query, null);

        int totalPaidOrders = 0;
        double totalPaidAmount = 0;
        double totalBaseAmount = 0;
        double upiTotal = 0, cardTotal = 0, cashTotal = 0;
        Set<String> uniqueOrders = new HashSet<>();

        if (cursor.moveToFirst()) {
            do {
                String orderNo = cursor.getString(cursor.getColumnIndexOrThrow("order_no"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("total_price"));
                double basePrice = cursor.getDouble(cursor.getColumnIndexOrThrow("base_price"));
                String paymentMode = cursor.getString(cursor.getColumnIndexOrThrow("payment_mode"));

                if (uniqueOrders.add(orderNo)) {
                    totalPaidOrders++;
                }

                totalPaidAmount += price;
                totalBaseAmount += basePrice;

                switch (paymentMode) {
                    case "UPI":
                        upiTotal += price;
                        break;
                    case "Card":
                        cardTotal += price;
                        break;
                    case "Cash":
                        cashTotal += price;
                        break;
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        // UI update
        totalTicket.setText(String.valueOf(totalPaidOrders));
        totalAmount.setText(String.format(Locale.getDefault(), "%.2f", totalPaidAmount));
        baseAmount.setText(String.format(Locale.getDefault(), "%.2f", totalBaseAmount));
        upi.setText(String.format(Locale.getDefault(), "%.2f", upiTotal));
        card.setText(String.format(Locale.getDefault(), "%.2f", cardTotal));
        cash.setText(String.format(Locale.getDefault(), "%.2f", cashTotal));
    }



    private void fetchOrdersDataViaDate(String fromDate, String toDate) {

        SessionManager sessionManager = new SessionManager(this);
        String userId = sessionManager.getUserId();
        Log.d("USER_ID", "Logged-in userId: " + userId);

        SQLiteDatabase db = new DatabaseHelper(this).getReadableDatabase();

        try {
            String formattedFromDate = convertDateFormat(fromDate, true);  // 00:00:00
            String formattedToDate = convertDateFormat(toDate, false);     // 23:59:59

            Log.d("DB_DEBUG", "Formatted From Date: " + formattedFromDate);
            Log.d("DB_DEBUG", "Formatted To Date: " + formattedToDate);

            String query =
                    "SELECT " +
                            "   COUNT(DISTINCT order_no) AS order_count, " +
                            "   SUM(final_amount) AS total_amount, " +  // ✅ Direct final_amount sum (was already correct)
                            "   SUM(order_base) AS base_amount, " +
                            "   SUM(CASE WHEN payment_mode = 'UPI' THEN final_amount ELSE 0 END) AS upi_total, " +
                            "   SUM(CASE WHEN payment_mode = 'Card' THEN final_amount ELSE 0 END) AS card_total, " +
                            "   SUM(CASE WHEN payment_mode = 'Cash' THEN final_amount ELSE 0 END) AS cash_total " +
                            "FROM ( " +
                            "   SELECT " +
                            "       order_no, " +
                            "       MAX(payment_mode) AS payment_mode, " +
                            "       SUM(total_amount_without_gst) AS order_base, " +  // ✅ Base fixed per order
                            "       MAX(final_amount) AS final_amount " +              // ✅ One final amount per order
                            "   FROM AcuRestro " +
                            "   WHERE payment_status = 'Paid' " +
                            "     AND order_date BETWEEN ? AND ? " +
                            "     AND user_id = ? " +
                            "   GROUP BY order_no " +
                            ") AS order_summary";



            Cursor cursor = db.rawQuery(query, new String[]{formattedFromDate, formattedToDate, userId});


            if (cursor.moveToFirst()) {

                int totalPaidOrders = cursor.getInt(cursor.getColumnIndexOrThrow("order_count"));
                double totalPaidAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount"));

                double upiTotal = cursor.getDouble(cursor.getColumnIndexOrThrow("upi_total"));
                double cardTotal = cursor.getDouble(cursor.getColumnIndexOrThrow("card_total"));
                double cashTotal = cursor.getDouble(cursor.getColumnIndexOrThrow("cash_total"));

                // 🔥 GST Rate nikaal
                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                String gstRateStr = prefs.getString(KEY_USER_GST_RATE, "0");
                double gstPercent = parseDoubleSafe(gstRateStr);

                // 🔥 Base Amount Calculate
                double baseAmountValue = 0;
                double gstValue = 0;
                double sgstAmount = 0;
                double cgstAmount = 0;

                if (gstPercent > 0) {
                    baseAmountValue = totalPaidAmount / (1 + gstPercent / 100);
                    gstValue = totalPaidAmount - baseAmountValue;
                    sgstAmount = gstValue / 2.0;
                    cgstAmount = gstValue / 2.0;
                }

                // ✅ Rounding
                totalPaidAmount = Math.round(totalPaidAmount * 100.0) / 100.0;
                baseAmountValue = Math.round(baseAmountValue * 100.0) / 100.0;
                gstValue = Math.round(gstValue * 100.0) / 100.0;
                sgstAmount = Math.round(sgstAmount * 100.0) / 100.0;
                cgstAmount = Math.round(cgstAmount * 100.0) / 100.0;

                // ✅ UI Set
                totalTicket.setText(String.valueOf(totalPaidOrders));
                totalAmount.setText(String.format(Locale.getDefault(), "%.2f", totalPaidAmount));
                baseAmount.setText(String.format(Locale.getDefault(), "%.2f", baseAmountValue));
                sgst.setText(String.format(Locale.getDefault(), "%.2f", sgstAmount));
                cgst.setText(String.format(Locale.getDefault(), "%.2f", cgstAmount));
                upi.setText(String.format(Locale.getDefault(), "%.2f", upiTotal));
                card.setText(String.format(Locale.getDefault(), "%.2f", cardTotal));
                cash.setText(String.format(Locale.getDefault(), "%.2f", cashTotal));
            }
//            if (cursor.moveToFirst()) {
//                int totalPaidOrders = cursor.getInt(cursor.getColumnIndexOrThrow("order_count"));
//                double totalPaidAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount")); // final_amount
//                double baseAmountValue = cursor.getDouble(cursor.getColumnIndexOrThrow("base_amount"));  // total_amount_without_gst
//                double upiTotal = cursor.getDouble(cursor.getColumnIndexOrThrow("upi_total"));
//                double cardTotal = cursor.getDouble(cursor.getColumnIndexOrThrow("card_total"));
//                double cashTotal = cursor.getDouble(cursor.getColumnIndexOrThrow("cash_total"));
//
//                // ✅ GST Calculation (difference)
//                double gstValue = totalPaidAmount - baseAmountValue;
//                double sgstAmount = gstValue / 2.0;
//                double cgstAmount = gstValue / 2.0;
//
//                // ✅ Rounding
//                totalPaidAmount = Math.round(totalPaidAmount * 100.0) / 100.0;
//                baseAmountValue = Math.round(baseAmountValue * 100.0) / 100.0;
//                gstValue = Math.round(gstValue * 100.0) / 100.0;
//                sgstAmount = Math.round(sgstAmount * 100.0) / 100.0;
//                cgstAmount = Math.round(cgstAmount * 100.0) / 100.0;
//
//                // ✅ Set values on UI
//                totalTicket.setText(String.valueOf(totalPaidOrders));
//                totalAmount.setText(String.format(Locale.getDefault(), "%.2f", totalPaidAmount)); // SUM(final_amount)
//                baseAmount.setText(String.format(Locale.getDefault(), "%.2f", baseAmountValue));  // SUM(total_amount_without_gst)
//                sgst.setText(String.format(Locale.getDefault(), "%.2f", sgstAmount));
//                cgst.setText(String.format(Locale.getDefault(), "%.2f", cgstAmount));
//                upi.setText(String.format(Locale.getDefault(), "%.2f", upiTotal));
//                card.setText(String.format(Locale.getDefault(), "%.2f", cardTotal));
//                cash.setText(String.format(Locale.getDefault(), "%.2f", cashTotal));
//
//                Toast.makeText(this, "✅ " + totalPaidOrders + " Orders Found!", Toast.LENGTH_SHORT).show();
//
//                Log.d("REPORT_DEBUG", "🧾 Total: " + totalPaidAmount +
//                        " | Base: " + baseAmountValue +
//                        " | GST: " + gstValue +
//                        " | SGST: " + sgstAmount +
//                        " | CGST: " + cgstAmount
//                );
//
          //   }
        else {
                Toast.makeText(this, "No records found", Toast.LENGTH_SHORT).show();

                totalTicket.setText("0");
                totalAmount.setText("0.00");
                baseAmount.setText("0.00");
                sgst.setText("0.00");
                cgst.setText("0.00");
                upi.setText("0.00");
                card.setText("0.00");
                cash.setText("0.00");
            }

            cursor.close();
            db.close();

        } catch (ParseException e) {
            Log.e("DB_DEBUG", "❌ Date parsing error: " + e.getMessage());
        }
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


    private String convertDateFormat(String inputDate, boolean isFromDate) throws ParseException {
        SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH); // Input from DatePicker
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH); // SQLite format

        Date date = inputFormat.parse(inputDate);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        // Set time for correct range filtering
        if (isFromDate) {
            calendar.set(Calendar.HOUR_OF_DAY, 0);  // Start of day 00:00:00
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
        } else {
            calendar.set(Calendar.HOUR_OF_DAY, 23); // End of day 23:59:59
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
        }

        return outputFormat.format(calendar.getTime()); // Convert to required format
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

        // 🔹 Fetch values
        String fromDatePrint = etFromDate.getText().toString().trim();
        String toDatePrint = etToDate.getText().toString().trim();

        String totalOrderPrint = totalTicket.getText().toString().trim();
        String totalAmountPrint = totalAmount.getText().toString().trim();
        String baseAmountPrint = baseAmount.getText().toString().trim();
        String sgstPrint = sgst.getText().toString().trim();
        String cgstPrint = cgst.getText().toString().trim();
        String upiPrint = upi.getText().toString().trim();
        String cardPrint = card.getText().toString().trim();
        String cashPrint = cash.getText().toString().trim();

        // ✅ Rupee symbol replace → Rs.
        String r = "Rs. ";

        // 🔹 Header
        buffer.write((centerText("|Report Summary|", 48) + "\n").getBytes());
        buffer.write((centerText("------------------------------------------------", 48) + "\n").getBytes());

        // 🔹 Date Range
        buffer.write((centerText("From Date : " + fromDatePrint, 48) + "\n").getBytes());
        buffer.write((centerText("To Date   : " + toDatePrint, 48) + "\n").getBytes());
        buffer.write((centerText("------------------------------------------------", 48) + "\n").getBytes());

        // 🔹 Order Summary
        buffer.write((centerText("Total Orders : " + totalOrderPrint, 48) + "\n").getBytes());
        buffer.write((centerText("Total Amount : " + r + totalAmountPrint, 48) + "\n").getBytes());
        buffer.write((centerText("Base Amount  : " + r + baseAmountPrint, 48) + "\n").getBytes());
        buffer.write((centerText("SGST (2.5%)  : " + r + sgstPrint, 48) + "\n").getBytes());
        buffer.write((centerText("CGST (2.5%)  : " + r + cgstPrint, 48) + "\n").getBytes());
        buffer.write((centerText("------------------------------------------------", 48) + "\n").getBytes());

        // 🔹 Payment Type Summary
        buffer.write((centerText("Payment Mode Summary", 48) + "\n").getBytes());
        buffer.write((centerText("UPI   : " + r + upiPrint, 48) + "\n").getBytes());
        buffer.write((centerText("Card  : " + r + cardPrint, 48) + "\n").getBytes());
        buffer.write((centerText("Cash  : " + r + cashPrint, 48) + "\n").getBytes());
        buffer.write((centerText("------------------------------------------------", 48) + "\n").getBytes());

        // 🔹 Uploading Tickets (Bold)
        buffer.write(new byte[]{0x1B, 0x45, 0x01}); // Bold ON
        buffer.write((centerText("Uploading Tickets : 0", 48) + "\n").getBytes());
        buffer.write(new byte[]{0x1B, 0x45, 0x00}); // Bold OFF
        buffer.write((centerText("------------------------------------------------", 48) + "\n").getBytes());

        buffer.write((centerText("Powered By COPIOUS INFOTECH", 48) + "\n").getBytes());
        buffer.write("\n\n\n".getBytes()); // Paper feed
        buffer.flush();

        // Optional: Cut command
        buffer.write(new byte[]{0x1D, 0x56, 0x41, 0x10});

        return buffer.toByteArray();
    }



}
