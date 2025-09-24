package com.teddykavooh.t_uniprinter;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;

public class MainActivity extends AppCompatActivity {
//    private static final String ACTION_USB_PERMISSION = "com.example.USB_PERMISSION";
    private static final String ACTION_USB_PERMISSION = "com.teddykavooh.t_uniprinter.USB_PERMISSION";

    private EditText inputText;
    private TextView logView;
    private UsbManager usbManager;
    private PendingIntent permissionIntent;

    private UsbDeviceConnection conn;
    private UsbEndpoint epOut;

    private final BroadcastReceiver usbReceiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            log("usbReceiver got intent: " + intent.getAction());
            if (ACTION_USB_PERMISSION.equals(action)) {
                synchronized (this) {
                    UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                    if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                        if (device != null) {
                            log("Permission granted for device " + device.getDeviceName());
                            connectToPrinter(device);
                        }
                    } else {
                        log("Permission denied for device " + device);
                    }
                }
            } else if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)) {
                UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                log("Device attached: " + device);
                requestPermission(device);
            } else if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
                UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                log("Device detached: " + device);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputText = findViewById(R.id.inputText);
        Button printBtn = findViewById(R.id.printBtn);
        printBtn.setEnabled(false);
        logView = findViewById(R.id.logView);

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        permissionIntent = PendingIntent.getBroadcast(this, 0,
                new Intent(ACTION_USB_PERMISSION), PendingIntent.FLAG_IMMUTABLE);

        // Register USB broadcast receiver
        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_USB_PERMISSION);
        filter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        filter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);
        registerReceiver(usbReceiver, filter);

        // On launch, check existing devices
        discoverPrinters();
    }

    private void discoverPrinters() {
//        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
//        if (deviceList.isEmpty()) {
//            log("No USB devices found");
//            return;
//        }
//        for (UsbDevice device : deviceList.values()) {
//            log("Found USB device: VID=" + device.getVendorId() +
//                    " PID=" + device.getProductId() +
//                    " Class=" + device.getDeviceClass());
//            requestPermission(device);
//        }
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
        log("Device count: " + deviceList.size());
        for (UsbDevice device : deviceList.values()) {
            log("Found device: " + device.getDeviceName() +
                    " VID=" + device.getVendorId() +
                    " PID=" + device.getProductId() +
                    " Class=" + device.getDeviceClass());
        }
    }

    private void requestPermission(UsbDevice device) {
        log("Requesting permission for device: " + device.getDeviceName());
        usbManager.requestPermission(device, permissionIntent);
    }

    private void connectToPrinter(UsbDevice device) {
        UsbInterface intf = device.getInterface(0);
//        epOut = null;
        for (int i = 0; i < intf.getEndpointCount(); i++) {
            UsbEndpoint ep = intf.getEndpoint(i);
            if (ep.getDirection() == UsbConstants.USB_DIR_OUT) {
                epOut = ep;
            }
        }

        if (epOut == null) {
            log("No OUT endpoint found on device");
            return;
        }

        conn = usbManager.openDevice(device);
        if (conn == null) {
            log("Failed to open device");
            return;
        }

        conn.claimInterface(intf, true);
        log("Printer connected! Ready to send data.");

        runOnUiThread(() -> {
            Button printBtn = findViewById(R.id.printBtn);
            printBtn.setEnabled(true);
        });
    }

    public void printText(View v) {
        if (conn == null || epOut == null) {
            log("Printer not connected. Please attach printer and allow permission first.");
            return;
        }

        String msg = inputText.getText().toString() + "\n";
        byte[] bytes = msg.getBytes();

        int res = conn.bulkTransfer(epOut, bytes, bytes.length, 2000);
        if (res >= 0) {
            log("Sent " + res + " bytes to printer.");
        } else {
            log("Failed to send data.");
        }
    }

    private void log(String msg) {
        Log.d("USB_PRINTER", msg);
        runOnUiThread(() -> logView.append(msg + "\n"));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(usbReceiver);
    }
}
