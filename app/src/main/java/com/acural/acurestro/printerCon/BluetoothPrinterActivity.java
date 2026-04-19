package com.acural.acurestro.printerCon;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class BluetoothPrinterActivity extends AppCompatActivity {

    private BluetoothPrinterService printerService;
    private boolean isBound = false;

    private RecyclerView rvPrinters;
    private TextView tvStatus;

    private static final int BT_PERMISSION_REQUEST = 101;

    private BluetoothDevice connectedDevice;
    private BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    private List<BluetoothDevice> printerList = new ArrayList<>();
    private BluetoothSocket bluetoothSocket;

    private final UUID SPP_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth_printer);

        rvPrinters = findViewById(R.id.rvPrinters);
        tvStatus = findViewById(R.id.tvStatus);

        if (!checkBluetoothPermission()) return;

        if (bluetoothAdapter == null) {
            tvStatus.setText("Bluetooth not supported");
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            startActivity(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE));
        }

        rvPrinters.setLayoutManager(new LinearLayoutManager(this));
        loadPairedPrinters();
    }

    /* 🔹 Connect printer using Service */
    private void connectPrinter(BluetoothDevice device) {

        if (!isBound || printerService == null) {
            Toast.makeText(this, "Printer service not ready", Toast.LENGTH_SHORT).show();
            return;
        }

        tvStatus.setText("Connecting to " + device.getName() + "...");
        printerService.connect(device);

        tvStatus.postDelayed(() ->
                tvStatus.setText("Connected to " + device.getName()), 800);
    }

    /* 🔹 Print text directly (optional if service handles printing) */
    private void printText(String text) {
        try {
            if (bluetoothSocket != null) {
                bluetoothSocket.getOutputStream().write(text.getBytes());
                bluetoothSocket.getOutputStream().flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (bluetoothSocket != null) {
                bluetoothSocket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* 🔹 Permission result */
    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == BT_PERMISSION_REQUEST) {
            boolean granted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    granted = false;
                    break;
                }
            }

            if (granted) {
                loadPairedPrinters();
            } else {
                Toast.makeText(
                        this,
                        "Bluetooth permission required to connect printer",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    /* 🔹 Permission check */
    private boolean checkBluetoothPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.BLUETOOTH_SCAN
            ) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                            this,
                            android.Manifest.permission.BLUETOOTH_CONNECT
                    ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                android.Manifest.permission.BLUETOOTH_SCAN,
                                android.Manifest.permission.BLUETOOTH_CONNECT
                        },
                        BT_PERMISSION_REQUEST
                );
                return false;
            }
        }
        return true;
    }

    /* 🔹 Load paired printers */
    private void loadPairedPrinters() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED) {
                tvStatus.setText("Bluetooth permission not granted");
                return;
            }
        }

        printerList.clear();

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();

        if (pairedDevices == null || pairedDevices.isEmpty()) {
            tvStatus.setText("No Paired Printers Found");
            return;
        }

        printerList.addAll(pairedDevices);
        tvStatus.setText("Select Printer");

        rvPrinters.setAdapter(new PrinterAdapter(printerList, this::connectPrinter));
    }

    /* 🔹 Disconnect printer */
    private void disconnectPrinter() {
        try {
            if (bluetoothSocket != null && bluetoothSocket.isConnected()) {
                bluetoothSocket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            bluetoothSocket = null;
            connectedDevice = null;
            runOnUiThread(() -> tvStatus.setText("Printer Disconnected"));
        }
    }

    /* 🔹 Bind Service */
    @Override
    protected void onStart() {
        super.onStart();

        Intent intent = new Intent(this, BluetoothPrinterService.class);
        startForegroundService(intent);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            printerService =
                    ((BluetoothPrinterService.LocalBinder) service).getService();
            isBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            printerService = null;
            isBound = false;
        }
    };
}
