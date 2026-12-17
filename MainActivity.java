package com.relapse.quest;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.BatteryManager;
import android.content.Context;
import android.content.IntentFilter;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Environment;
import android.provider.Settings;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import java.io.File;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Locale;

public class MainActivity extends Activity {
    WebView web;
    boolean stayAwake = true;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new DeviceBridge(), "QuestDevice");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    public class DeviceBridge {
        @JavascriptInterface public String openAndroidSettings() {
            try {
                Intent i = new Intent(Settings.ACTION_SETTINGS);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                return "Opened Android Settings.";
            } catch (Exception e) {
                return "Could not open Android Settings: " + e.getMessage();
            }
        }
        @JavascriptInterface public String openDeveloperOptions() {
            // Try Android's Developer Options screen first. Some Quest builds
            // restrict this activity, so fall back to the main Meta Settings app.
            try {
                Intent dev = new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS);
                dev.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(dev);
                return "Opened Developer Options. If the page is unavailable on this Quest build, use Settings → System → Developer Options.";
            } catch (Exception first) {
                try {
                    Intent settings = new Intent(Settings.ACTION_SETTINGS);
                    settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(settings);
                    return "Opened Meta Quest Android Settings. Navigate to System → Developer Options. Direct Developer Options launch was restricted on this build.";
                } catch (Exception second) {
                    return "Could not open Android Settings: " + second.getMessage();
                }
            }
        }

        @JavascriptInterface public String openWirelessDebuggingSettings() {
            try {
                Intent i = new Intent("android.settings.WIRELESS_DEBUGGING_SETTINGS");
                if (i.resolveActivity(getPackageManager()) != null) {
                    startActivity(i);
                    return "Opened Wireless debugging settings. Enable it and choose Pair device with pairing code. Complete adb pair on a separate trusted ADB host.";
                }
                startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
                return "Opened Developer Options. Find and enable Wireless debugging, then choose Pair device with pairing code.";
            } catch (Exception e) {
                try { startActivity(new Intent(Settings.ACTION_SETTINGS)); } catch (Exception ignored) {}
                return "Could not open Wireless debugging directly. Open Settings → System → Developer Options → Wireless debugging manually. " + e.getMessage();
            }
        }

        @JavascriptInterface public String openProtonVPN() {
            try {
                Intent launch = getPackageManager().getLaunchIntentForPackage("ch.protonvpn.android");
                if (launch != null) { launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(launch); return "Opened Proton VPN. Choose a server and connect in the Proton app."; }
                Intent store = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://protonvpn.com/download-android"));
                startActivity(store);
                return "Proton VPN app was not found. Opened its official Android download page.";
            } catch (Exception e) { return "Could not open Proton VPN: " + e.getMessage(); }
        }

        @JavascriptInterface public String vpnStatus() {
            ConnectivityManager cm = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null || cm.getActiveNetwork() == null) return "Android VPN status: no active network";
            NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
            if (nc == null) return "Android VPN status: unavailable";
            boolean active = nc.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
            return active ? "Android reports an active VPN transport. This does not confirm the provider is Proton VPN." : "Android does not report an active VPN transport.";
        }

        @JavascriptInterface public String openPrivateDnsSettings() {
            try {
                Intent i = new Intent("android.settings.PRIVATE_DNS_SETTINGS");
                if (i.resolveActivity(getPackageManager()) != null) { startActivity(i); return "Opened Android Private DNS settings. Choose a trusted provider and follow its official hostname instructions."; }
                startActivity(new Intent(Settings.ACTION_SETTINGS));
                return "Opened Android Settings. Search for Private DNS and follow your DNS provider's official setup instructions.";
            } catch (Exception e) { return "Could not open DNS settings: " + e.getMessage(); }
        }

        @JavascriptInterface public String snapshot() {
            return "Model: " + Build.MODEL + "\nManufacturer: " + Build.MANUFACTURER
                + "\nAndroid: " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")"
                + "\nDevice: " + Build.DEVICE + "\nLocale: " + Locale.getDefault();
        }

        @JavascriptInterface public String storage() {
            File f = Environment.getDataDirectory();
            return "Data partition total: " + (f.getTotalSpace()/1048576) + " MB\n"
                + "Available: " + (f.getUsableSpace()/1048576) + " MB";
        }

        @JavascriptInterface public String network() {
            ConnectivityManager cm = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null || cm.getActiveNetwork() == null) return "No active network";
            NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
            if (nc == null) return "Network details unavailable";
            return "Connected: yes\nWi-Fi: " + nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                + "\nEthernet: " + nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
        }

        @JavascriptInterface public String dnsLookup(String host) {
            try {
                InetAddress[] addresses = InetAddress.getAllByName(host);
                StringBuilder result = new StringBuilder("DNS results for " + host + ":\n");
                for (InetAddress address : addresses) result.append(address.getHostAddress()).append("\n");
                return result.toString();
            } catch (Exception e) { return "DNS lookup failed: " + e.getMessage(); }
        }

        @JavascriptInterface public String tcpTest(String host, int port) {
            long start = System.currentTimeMillis();
            try (Socket socket = new Socket()) {
                socket.connect(new java.net.InetSocketAddress(host, port), 4000);
                return "TCP connection successful\nHost: " + host + "\nPort: " + port
                    + "\nTime: " + (System.currentTimeMillis() - start) + " ms";
            } catch (Exception e) { return "Connection test failed: " + e.getMessage(); }
        }

        @JavascriptInterface public String battery() {
            Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (i == null) return "Battery unavailable";
            int l = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int s = i.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            return "Battery: " + (l >= 0 && s > 0 ? (l * 100 / s) + "%" : "unavailable");
        }

        @JavascriptInterface public String rootStatus() {
            String[] paths = {"/system/bin/su", "/system/xbin/su", "/sbin/su"};
            for (String path : paths) if (new File(path).exists())
                return "Possible root indicator found at " + path + ". This is not proof of root access.";
            return "No common su binary detected. This does not prove the device is unrooted.";
        }

        @JavascriptInterface public String shellStatus() {
            return "No embedded ADB shell. Shell diagnostics require a separately authorised ADB host and USB/Wi-Fi debugging approval on the headset.";
        }

        @JavascriptInterface public String logcatStatus() {
            return "This ordinary APK cannot read system-wide logcat. Capture logs through an authorised external ADB session.";
        }

        @JavascriptInterface public void setStayAwake(boolean enabled) {
            runOnUiThread(() -> {
                stayAwake = enabled;
                if (enabled) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            });
        }
    }
}
