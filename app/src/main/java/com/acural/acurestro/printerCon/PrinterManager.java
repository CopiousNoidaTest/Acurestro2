package com.acural.acurestro.printerCon;

import android.bluetooth.BluetoothSocket;

import java.io.IOException;
import java.io.OutputStream;

public class PrinterManager {

    private static volatile PrinterManager instance;

    private BluetoothSocket bluetoothSocket;
    private String connectedMac;

    /* 🔒 Private constructor */
    private PrinterManager() {
    }

    /* ✅ Thread-safe Singleton */
    public static PrinterManager getInstance() {
        if (instance == null) {
            synchronized (PrinterManager.class) {
                if (instance == null) {
                    instance = new PrinterManager();
                }
            }
        }
        return instance;
    }

    /* 🔹 Check connection */
    public boolean isConnected() {
        return bluetoothSocket != null && bluetoothSocket.isConnected();
    }

    /* 🔹 Save socket */
    public void connect(BluetoothSocket socket, String mac) {
        disconnect();
        bluetoothSocket = socket;
        connectedMac = mac;
    }

    /* 🔹 Output stream */
    public OutputStream getOutputStream() throws IOException {
        if (!isConnected()) {
            throw new IOException("Printer not connected");
        }
        return bluetoothSocket.getOutputStream();
    }

    /* 🔹 Disconnect */
    public void disconnect() {
        try {
            if (bluetoothSocket != null) {
                bluetoothSocket.close();
            }
        } catch (Exception ignored) {
        }
        bluetoothSocket = null;
        connectedMac = null;
    }

    /* 🔹 Get MAC */
    public String getConnectedMac() {
        return connectedMac;
    }
}

//import android.bluetooth.BluetoothSocket;
//
//public class PrinterManager {
//
//    private static PrinterManager instance;
//    private BluetoothSocket socket;
//
//    private PrinterManager() {}
//
//    public static PrinterManager getInstance() {
//        if (instance == null) {
//            instance = new PrinterManager();
//        }
//        return instance;
//    }
//
//    public void setSocket(BluetoothSocket socket) {
//        this.socket = socket;
//    }
//
//    public BluetoothSocket getSocket() {
//        return socket;
//    }
//
//    public boolean isConnected() {
//        return socket != null && socket.isConnected();
//    }
//}
