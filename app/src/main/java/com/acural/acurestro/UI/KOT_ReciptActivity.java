package com.acural.acurestro.UI;

import android.Manifest;
import android.app.ComponentCaller;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.Button;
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

import com.acural.acurestro.R;
import com.acural.acurestro.adapter.KOT_Adapter;
import com.acural.acurestro.printerUtils.SunmiPrintHelper;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class  KOT_ReciptActivity extends AppCompatActivity {

    public static TextView billNoKot, dateKot, attendantKot, resroCom;
    Button kotPrint;
    public static RecyclerView kitchenItem;
    public static List<String[]> selectedItems = new ArrayList<>();
    private SunmiPrintHelper sunmiPrintHelper;
    private SunmiPrintHelper sunmiPrinterService;
    public static KOT_Adapter kotAdapter;
    private BluetoothDevice innerPrinterDevice;
    private boolean isBluetoothConnected = false;
    private static final int REQUEST_ENABLE_BT = 1;
    private static final int REQUEST_BLUETOOTH_CONNECT_PERMISSION = 2;
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothDevice printerDevice;
    private BluetoothSocket bluetoothSocket;
    private OutputStream outputStream;
    private boolean isPrinterConnected = false;
    private static final String PRINTER_NAME = "InnerPrinter";
    private static final String PRINTER_MAC = "00:11:22:33:44:55";
    private static final String PRINTER_FRIENDLY_NAME = "InnerPrinter"; // Replace with real name
    private static final String PRINTER_MAC_ADDRESS = "00:11:22:33:44:55"; // Replace with real MAC
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private boolean isLargeScreen = false;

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
            setContentView(R.layout.activity_kot_recipt);
        } else {
            isLargeScreen = false;
            setContentView(R.layout.activity_kot_recipt);
        }

        billNoKot = findViewById(R.id.tvBillNoo);
        dateKot = findViewById(R.id.tvDatee);
        attendantKot = findViewById(R.id.tvCashierName);
        kitchenItem = findViewById(R.id.rvRecitItemKot);
        kotPrint= findViewById(R.id.btnPrint);
        resroCom= findViewById(R.id.tvRestroCompanyy);
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        attemptBluetoothConnection();

        kotPrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // ✅ Disable the print button immediately
                kotPrint.setEnabled(false);

                // 🔐 Bluetooth permission check
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (ContextCompat.checkSelfPermission(KOT_ReciptActivity.this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(KOT_ReciptActivity.this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 102);
                        kotPrint.setEnabled(true); // ❗ Re-enable in case of permission block
                        return;
                    }
                }

                if (!isPrinterConnected || outputStream == null) {
                    connectToInnerPrinter();
                    Toast.makeText(KOT_ReciptActivity.this, "Printer is initializing... Please try again in 2 seconds.", Toast.LENGTH_SHORT).show();
                    kotPrint.setEnabled(true); // ❗ Re-enable in case of printer not ready
                    return;
                }


                SharedPreferences preferences = getSharedPreferences("PrinterPrefs", MODE_PRIVATE);
                String selectedSize = preferences.getString("printerSize", "2inch");

                if (selectedSize.equals("2inch")) {
                    if (isLargeScreen) {
                        printTestReceiptTwoInch();
                    } else {
                        printdata(kotAdapter);
                    }
                } else if (selectedSize.equals("3inch")) {
                    printTestReceiptThreeInchKot();
                } else {
                    Toast.makeText(KOT_ReciptActivity.this, "Please select a print size", Toast.LENGTH_SHORT).show();
                    kotPrint.setEnabled(true); // ❗ Re-enable if selection is invalid
                    return;
                }

                showDialog("Your Kitchen Order Done", true);
            }
        });

        // Get data from intent
        Intent intent = getIntent();
        if (intent != null && intent.getSerializableExtra("selectedProducts") != null) {
            HashMap<Integer, String[]> map = (HashMap<Integer, String[]>) intent.getSerializableExtra("selectedProducts");
            selectedItems = new ArrayList<>(map.values());
        }

        String bill = intent.getStringExtra("billNo");
        String dateStr = intent.getStringExtra("date");

        billNoKot.setText(bill);
        dateKot.setText(dateStr);

        kitchenItem.setLayoutManager(new LinearLayoutManager(this));
        kitchenItem.setAdapter(new KOT_Adapter(selectedItems));
    }


    private void showDialog(String message, boolean goToHome) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(message);
        builder.setCancelable(false);
        builder.setPositiveButton("OK", (dialog, which) -> {
            dialog.dismiss();

            //FOR CLEAR
            if (goToHome) {
                Intent intent = new Intent(KOT_ReciptActivity.this, StartOrderActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK); // clear stack
                intent.putExtra("CLEAR_CART", true); // flag to clear cart
                startActivity(intent);
                finish();
                Log.d("NAV_CHECK", "Going to StartOrderActivity instead of Home");

            }

        });
        builder.show();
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
        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        for (BluetoothDevice device : pairedDevices) {
            if (device.getName().equals(PRINTER_FRIENDLY_NAME) || device.getAddress().equals(PRINTER_MAC_ADDRESS)) {
                innerPrinterDevice = device;
                return true;
            }
        }
        return false;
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

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        for (BluetoothDevice device : pairedDevices) {
            if (device.getName().equals(PRINTER_NAME) || device.getAddress().equals(PRINTER_MAC)) {
                printerDevice = device;
                break;
            }
        }

        if (printerDevice == null) {
            Toast.makeText(this, "Printer not found", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            bluetoothSocket = printerDevice.createRfcommSocketToServiceRecord(SPP_UUID);
            bluetoothSocket.connect();
            outputStream = bluetoothSocket.getOutputStream();  // ✅ Add this line
            isPrinterConnected = true;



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
        disconnectBluetooth();
    }


    // --- FIXED printTestReceiptThreeInchKot() METHOD ---

    private void printTestReceiptThreeInchKot() {
        try {
            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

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

            outputStream.write("\n\n\n".getBytes()); // spacing after

            Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // --- UPDATED printTestReceiptTwoInch() METHOD ---

    private void printTestReceiptTwoInch() {
        try {
            if (outputStream == null) {
                Toast.makeText(this, "Printer stream not ready", Toast.LENGTH_SHORT).show();
                return;
            }

            // Bold restaurant name, centered
            outputStream.write(new byte[]{0x1B, 0x21, 0x10}); // Double height & width
            outputStream.write(new byte[]{0x1B, 0x45, 0x01}); // Bold on
            outputStream.write((centerText(resroCom.getText().toString().trim(), 32) + "\n").getBytes());
            outputStream.write(new byte[]{0x1B, 0x21, 0x00}); // Normal text
            outputStream.write(new byte[]{0x1B, 0x45, 0x00}); // Bold off

            outputStream.write(("Bill No.  :  " + billNoKot.getText().toString().trim() + "\n").getBytes());
            outputStream.write(("Date      :  " + dateKot.getText().toString().trim() + "\n").getBytes());
            outputStream.write("--------------------------------\n".getBytes());
            outputStream.write(String.format("%-4s %-14s %8s\n", "S.No", "Name", "Qty").getBytes());
            outputStream.write("--------------------------------\n".getBytes());

            for (int i = 0; i < selectedItems.size(); i++) {
                String[] item = selectedItems.get(i);
                String name = item[0];
                String qty = item[2];
                int serial = i + 1;

                outputStream.write(String.format("%-4d %-14s %8s\n",
                        serial,
                        name.length() > 14 ? name.substring(0, 14) : name,
                        qty).getBytes());
            }

            outputStream.write("\n\n\n".getBytes()); // spacing after

            Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Printing failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

// --- FIXED printdata() METHOD ---

    private void printdata(KOT_Adapter adapter) {
        if (sunmiPrintHelper == null || resroCom == null || billNoKot == null || dateKot == null) {
            Toast.makeText(this, "Printing helper or data missing", Toast.LENGTH_SHORT).show();
            return;
        }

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

        Toast.makeText(this, "Receipt printed successfully", Toast.LENGTH_SHORT).show();
    }


    private String centerText(String text, int width) {
        if (text.length() >= width) return text;
        int leftPadding = (width - text.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < leftPadding; i++) sb.append(" ");
        sb.append(text);
        return sb.toString();
    }

}