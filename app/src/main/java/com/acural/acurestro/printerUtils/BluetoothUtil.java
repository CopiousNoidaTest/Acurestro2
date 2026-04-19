package com.acural.acurestro.printerUtils;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.widget.Toast;

import java.io.IOException;
import java.io.OutputStream;
import java.util.UUID;

/**
 *  Simple package for connecting a sunmi printer via Bluetooth
 *//*
public class BluetoothUtil {

    private static final UUID PRINTER_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private static final String Innerprinter_Address = "00:11:22:33:44:55";

    public static boolean isBlueToothPrinter = false;

    private static BluetoothSocket bluetoothSocket;

    private static BluetoothAdapter getBTAdapter() {
        return BluetoothAdapter.getDefaultAdapter();
    }

    private static BluetoothDevice getDevice(BluetoothAdapter bluetoothAdapter) {
        BluetoothDevice innerprinter_device = null;
        Set<BluetoothDevice> devices = bluetoothAdapter.getBondedDevices();
        for (BluetoothDevice device : devices) {
            if (device.getAddress().equals(Innerprinter_Address)) {
                innerprinter_device = device;
                break;
            }
        }
        return innerprinter_device;
    }

    private static BluetoothSocket getSocket(BluetoothDevice device) throws IOException {
        BluetoothSocket socket;
        socket = device.createRfcommSocketToServiceRecord(PRINTER_UUID);
        socket.connect();
        return  socket;
    }

    *//**
     * connect bluetooth
     *//*
    public static boolean connectBlueTooth(Context context) {
        if (bluetoothSocket == null) {
            if (getBTAdapter() == null) {
                Toast.makeText(context,  R.string.toast_3, Toast.LENGTH_SHORT).show();
                return false;
            }
            if (!getBTAdapter().isEnabled()) {
                Toast.makeText(context, R.string.toast_4, Toast.LENGTH_SHORT).show();
                return false;
            }
            BluetoothDevice device;
            if ((device = getDevice(getBTAdapter())) == null) {
                Toast.makeText(context, R.string.toast_5, Toast.LENGTH_SHORT).show();
                return false;
            }

            try {
                bluetoothSocket = getSocket(device);
            } catch (IOException e) {
                Toast.makeText(context, R.string.toast_6, Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        return true;
    }

    *//**
     * disconnect bluethooth
     *//*
    public static void disconnectBlueTooth(Context context) {
        if (bluetoothSocket != null) {
            try {
                OutputStream out = bluetoothSocket.getOutputStream();
                out.close();
                bluetoothSocket.close();
                bluetoothSocket = null;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    *//**
     *  send esc cmd
     *//*
    public static void sendData(byte[] bytes) {
        if (bluetoothSocket != null) {
            OutputStream out = null;
            try {
                out = bluetoothSocket.getOutputStream();
                out.write(bytes, 0, bytes.length);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }else{
            //TODO handle disconnect event
        }
    }
}*/

public class BluetoothUtil {

    private static final UUID SPP_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private static final String InnerPrinterMAC = "00:11:22:33:44:55";

    public static BluetoothSocket globalSocket = null;
    public static OutputStream globalOut = null;
    public static boolean globalConnected = false;

    public static void reset() {
        globalConnected = false;
        globalSocket = null;
        globalOut = null;
    }

    public static void clear() {
        try {
            if (globalOut != null) globalOut.close();
            if (globalSocket != null) globalSocket.close();
        } catch (Exception ignored) {}

        reset();
    }

    private static BluetoothAdapter getAdapter() {
        return BluetoothAdapter.getDefaultAdapter();
    }

    private static BluetoothDevice getInnerPrinter() {
        BluetoothAdapter adapter = getAdapter();
        if (adapter == null) return null;

        for (BluetoothDevice d : adapter.getBondedDevices()) {
            if (d.getAddress().equals(InnerPrinterMAC)) {
                return d;
            }
        }
        return null;
    }

    private static BluetoothSocket createSocket(BluetoothDevice device) throws Exception {
        try {
            return device.createRfcommSocketToServiceRecord(SPP_UUID);
        } catch (Exception ignored) {}

        return (BluetoothSocket) device.getClass()
                .getMethod("createRfcommSocket", int.class)
                .invoke(device, 1);
    }

    public static boolean connectBlueTooth(Context context) {

        try {
            BluetoothAdapter adapter = getAdapter();
            if (adapter == null || !adapter.isEnabled()) return false;

            BluetoothDevice device = getInnerPrinter();
            if (device == null) return false;

            if (adapter.isDiscovering()) adapter.cancelDiscovery();

            BluetoothSocket socket = createSocket(device);
            socket.connect();

            globalSocket = socket;
            globalOut = socket.getOutputStream();   // ✅ ONLY OUTPUT
            globalConnected = true;

            Toast.makeText(context, "Printer Connected", Toast.LENGTH_SHORT).show();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            reset();
            Toast.makeText(context, "Printer connect failed", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    public static void disconnectBlueTooth(Context context) {
        clear();
        Toast.makeText(context, "Printer Disconnected", Toast.LENGTH_SHORT).show();
    }

    public static boolean sendData(byte[] data) {
        if (!globalConnected || globalOut == null) return false;

        try {
            globalOut.write(data);
            globalOut.flush();
            return true;
        } catch (IOException e) {
            reset();
            return false;
        }
    }
}
