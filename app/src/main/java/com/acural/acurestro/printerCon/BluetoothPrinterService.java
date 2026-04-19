package com.acural.acurestro.printerCon;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

import java.util.UUID;

public class BluetoothPrinterService extends Service {

    private final IBinder binder = new LocalBinder();

    private BluetoothSocket bluetoothSocket;
    private BluetoothDevice connectedDevice;
    private BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

    private static final UUID SPP_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    /* 🔹 Binder */
    public class LocalBinder extends Binder {
        public BluetoothPrinterService getService() {
            return BluetoothPrinterService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startForegroundServiceInternal();
    }

    /* 🔹 Foreground service */
    private void startForegroundServiceInternal() {

        String channelId = "printer_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Printer Connection",
                    NotificationManager.IMPORTANCE_LOW
            );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, channelId)
                        .setContentTitle("Printer Connected")
                        .setContentText("Printer connection running")
                        .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth);

        startForeground(1, builder.build());
    }

    /* 🔹 Connect printer */
    public void connect(BluetoothDevice device) {

        if (connectedDevice != null &&
                connectedDevice.getAddress().equals(device.getAddress()) &&
                bluetoothSocket != null &&
                bluetoothSocket.isConnected()) {
            return;
        }

        disconnect();

        new Thread(() -> {
            try {

                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                        checkSelfPermission(android.Manifest.permission.BLUETOOTH_SCAN)
                                == PackageManager.PERMISSION_GRANTED) {

                    if (bluetoothAdapter != null) {
                        bluetoothAdapter.cancelDiscovery();
                    }
                }

                BluetoothSocket socket =
                        device.createRfcommSocketToServiceRecord(SPP_UUID);
                socket.connect();

                bluetoothSocket = socket;
                connectedDevice = device;

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    /* 🔹 Print text */
    public void print(String text) {
        try {
            if (bluetoothSocket != null) {
                bluetoothSocket.getOutputStream().write(text.getBytes());
                bluetoothSocket.getOutputStream().flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* 🔹 Disconnect printer */
    public void disconnect() {
        try {
            if (bluetoothSocket != null) {
                bluetoothSocket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            bluetoothSocket = null;
            connectedDevice = null;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        disconnect();
    }
}
