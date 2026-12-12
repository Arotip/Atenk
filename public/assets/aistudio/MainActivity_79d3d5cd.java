package com.arotip.iphoneservicetool;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(12, 18, 30);
    private final int PANEL = Color.rgb(24, 35, 53);
    private final int BLUE = Color.rgb(75, 145, 255);
    private final int WHITE = Color.WHITE;
    private TextView status;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        scroll.addView(root);

        TextView brand = text("AROTIP", 28, BLUE, true);
        root.addView(brand);
        root.addView(text("iPHONE SERVICE TOOL  •  ANDROID EDITION", 12, 0xFF9EACC2, true));
        root.addView(space(20));

        LinearLayout hero = panel();
        hero.addView(text("DEVICE SERVICE CONSOLE", 16, WHITE, true));
        hero.addView(text("Diagnostic utilities and official recovery guidance", 13, 0xFFB6C2D3, false));
        root.addView(hero);
        root.addView(space(14));

        addAction(root, "01  Device information", "Show Android host information", v -> showDeviceInfo());
        addAction(root, "02  USB device detection", "List USB devices visible to Android", v -> showUsbDevices());
        addAction(root, "03  Apple service connectivity", "Check access to Apple's public website", v -> checkApple());
        addAction(root, "04  Activation Lock guidance", "Open safe recovery checklist", v -> showActivationGuide());
        addAction(root, "05  iOS recovery guidance", "Steps for official update or restore", v -> showRecoveryGuide());

        root.addView(space(16));
        status = text("Ready. Connect a device or choose a diagnostic tool.", 13, 0xFFB6C2D3, false);
        status.setPadding(dp(14), dp(14), dp(14), dp(14));
        status.setBackground(round(PANEL, 14));
        root.addView(status);
        root.addView(space(16));
        TextView note = text("NOTICE: This app does not unlock, bypass, remove, or alter iCloud Activation Lock or MDM. It provides diagnostics and official recovery information only.", 12, 0xFFFFC77A, false);
        root.addView(note);
        setContentView(scroll);
    }

    private void addAction(LinearLayout root, String title, String subtitle, View.OnClickListener click) {
        LinearLayout card = panel();
        card.setClickable(true);
        card.setFocusable(true);
        card.addView(text(title, 15, WHITE, true));
        TextView sub = text(subtitle, 12, 0xFF9EACC2, false);
        card.addView(sub);
        card.setOnClickListener(click);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(10);
        root.addView(card, p);
    }

    private void showDeviceInfo() {
        String info = "ANDROID HOST DEVICE\n"
            + "Manufacturer: " + Build.MANUFACTURER + "\n"
            + "Model: " + Build.MODEL + "\n"
            + "Android version: " + Build.VERSION.RELEASE + "\n"
            + "SDK level: " + Build.VERSION.SDK_INT + "\n\n"
            + "This describes the Android phone running this app, not the connected iPhone.";
        dialog("Device information", info);
    }

    private void showUsbDevices() {
        UsbManager manager = (UsbManager) getSystemService(Context.USB_SERVICE);
        Map<String, UsbDevice> devices = manager.getDeviceList();
        if (devices == null || devices.isEmpty()) {
            dialog("USB detection", "No USB devices are currently visible to Android.\n\nUse a data-capable cable and an OTG adapter if supported. Some iPhone service interfaces are not exposed to Android.");
            return;
        }
        StringBuilder out = new StringBuilder("USB DEVICES VISIBLE TO ANDROID\n\n");
        for (UsbDevice d : devices.values()) {
            out.append("Name: ").append(d.getDeviceName()).append("\n")
               .append("Vendor ID: ").append(d.getVendorId()).append("\n")
               .append("Product ID: ").append(d.getProductId()).append("\n")
               .append("Interfaces: ").append(d.getInterfaceCount()).append("\n\n");
        }
        dialog("USB detection", out.toString());
    }

    private void checkApple() {
        status.setText("Checking connection to apple.com …");
        worker.execute(() -> {
            String result;
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL("https://www.apple.com/").openConnection();
                connection.setConnectTimeout(7000);
                connection.setReadTimeout(7000);
                connection.setRequestMethod("HEAD");
                int code = connection.getResponseCode();
                result = "Connection successful. apple.com returned HTTP " + code + ".\n\nThis checks basic website reachability only; it does not verify an iPhone's Activation Lock status.";
            } catch (Exception e) {
                result = "Could not reach apple.com. Check internet access and try again.\n\nTechnical detail: " + e.getClass().getSimpleName();
            } finally {
                if (connection != null) connection.disconnect();
            }
            final String message = result;
            runOnUiThread(() -> {
                status.setText(message);
                dialog("Apple connectivity", message);
            });
        });
    }

    private void showActivationGuide() {
        dialog("Activation Lock — official options",
            "If this is your iPhone:\n\n"
            + "1. Enter the Apple Account and password previously used on the device.\n"
            + "2. If you forgot the password, use Apple's account recovery at iforgot.apple.com.\n"
            + "3. If you bought it second-hand, ask the previous owner to remove the device from their account using Apple's official process.\n"
            + "4. If you have valid proof of purchase, contact Apple Support and ask about an Activation Lock support request.\n\n"
            + "Do not share your password or verification codes with a third party.");
    }

    private void showRecoveryGuide() {
        dialog("iOS recovery — official process",
            "For an iPhone you own or are authorized to service:\n\n"
            + "• Back up data first if the device is accessible.\n"
            + "• Use a Mac (Finder) or Windows PC (Apple Devices app) for supported update or recovery workflows.\n"
            + "• Choose Update when offered if you want to reinstall iOS while attempting to keep data.\n"
            + "• Restore erases the device and may still require the Apple Account associated with Activation Lock.\n\n"
            + "This Android app cannot install iOS, read private device data, or remove Activation Lock.");
    }

    private void dialog(String title, String message) {
        new android.app.AlertDialog.Builder(this)
            .setTitle(title).setMessage(message)
            .setPositiveButton("OK", (d, w) -> d.dismiss()).show();
    }

    private LinearLayout panel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(14), dp(16), dp(14));
        box.setBackground(round(PANEL, 16));
        return box;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, android.graphics.Typeface.BOLD);
        return t;
    }

    private View space(int h) { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(h))); return v; }
    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
    private android.graphics.drawable.GradientDrawable round(int color, int radius) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        worker.shutdownNow();
    }
}
