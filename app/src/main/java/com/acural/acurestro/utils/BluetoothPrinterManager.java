package com.acural.acurestro.utils;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.RequiresPermission;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;

public class BluetoothPrinterManager {

    private BluetoothSocket bluetoothSocket;
    private OutputStream outputStream;
    private BluetoothDevice printerDevice;
    private boolean isConnected = false;

    private final Context context;

    private static final UUID SPP_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    public BluetoothPrinterManager(Context context) {
        this.context = context;
    }

    // ================= FIND PRINTER =================
    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private BluetoothDevice findPrinter() {

        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter == null || !adapter.isEnabled()) {
            toast("Bluetooth is OFF");
            return null;
        }

        Set<BluetoothDevice> devices = adapter.getBondedDevices();
        for (BluetoothDevice device : devices) {
            // 🔹 Change name if required
            if (device.getName().toLowerCase().contains("printer")) {
                return device;
            }
        }
        return null;
    }

    // ================= CONNECT =================
    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private synchronized boolean connect() {

        try {
            if (bluetoothSocket != null &&
                    bluetoothSocket.isConnected() &&
                    outputStream != null) {
                return true;
            }

            close(); // reset old socket

            printerDevice = findPrinter();
            if (printerDevice == null) {
                toast("Printer not paired");
                return false;
            }

            BluetoothAdapter.getDefaultAdapter().cancelDiscovery();

            bluetoothSocket =
                    printerDevice.createRfcommSocketToServiceRecord(SPP_UUID);
            bluetoothSocket.connect();

            outputStream = bluetoothSocket.getOutputStream();
            isConnected = true;

            Log.d("PRINTER", "Connected");
            return true;

        } catch (IOException e) {
            e.printStackTrace();
            close();
            return false;
        }
    }

    // ================= PRINT SAFE =================
    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)

    public void print(final String data) {

        new Thread(() -> {
            try {
                if (!connect()) {
                    toast("Printer not connected");
                    return;
                }

                outputStream.write(data.getBytes());
                outputStream.flush();

            } catch (IOException e) {

                // 🔥 HANDLE read ret:-1 HERE
                if (e.getMessage() != null &&
                        e.getMessage().contains("read failed")) {

                    Log.e("PRINTER", "Socket timeout, reconnecting...");
                    close();
                    retryPrint(data);

                } else {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    // ================= RETRY ONCE =================
    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void retryPrint(String data) {
        try {
            Thread.sleep(700);

            if (connect()) {
                outputStream.write(data.getBytes());
                outputStream.flush();
            } else {
                toast("Printer offline");
            }

        } catch (Exception e) {
            e.printStackTrace();
            toast("Print failed");
        }
    }

    // ================= CLOSE =================

    public void close() {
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
        isConnected = false;
    }

    // ================= TOAST =================
    private void toast(String msg) {
        android.os.Handler handler =
                new android.os.Handler(context.getMainLooper());
        handler.post(() ->
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        );
    }
}

