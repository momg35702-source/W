package com.example.dualsplash;

import android.app.Activity;
import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 77);
        }
        showHome();
    }

    private void showHome() {
        LinearLayout root = Ui.column(this, "#F3F5FA");
        root.setPadding(24, 32, 24, 24);
        TextView title = Ui.text(this, "Package-aware Calculator", 26, "#172033");
        TextView subtitle = Ui.text(this,
                "Detects when com.vvtool.vitremote is in the foreground, then sends a notification you can tap to open the calculator.",
                15, "#687386");
        root.addView(title);
        root.addView(subtitle);
        root.addView(Ui.space(this, 18));

        status = Ui.text(this, "", 14, "#243047");
        root.addView(status);
        refreshStatus();

        Button access = Ui.button(this, "1. Grant Usage Access");
        access.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        root.addView(access);

        Button start = Ui.button(this, "2. Enable package detection");
        start.setOnClickListener(v -> {
            if (!hasUsageAccess()) {
                status.setText("Usage Access is not enabled yet. Enable it in Android Settings, then return here.");
                startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
                return;
            }
            Intent service = new Intent(this, PackageMonitorService.class);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service);
            else startService(service);
            status.setText("Detection is enabled. A notification will appear when the target app is detected.");
        });
        root.addView(start);

        Button stop = Ui.button(this, "Stop package detection");
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, PackageMonitorService.class));
            status.setText("Package detection stopped.");
        });
        root.addView(stop);

        Button calculator = Ui.button(this, "Open calculator now");
        calculator.setOnClickListener(v -> startActivity(new Intent(this, CalculatorSplashActivity.class)));
        root.addView(calculator);

        Button original = Ui.button(this, "Open demo home page");
        original.setOnClickListener(v -> startActivity(new Intent(this, OriginalPageActivity.class)));
        root.addView(original);

        TextView note = Ui.text(this,
                "Android does not allow an ordinary background app to silently place a full-screen calculator over another app. This build uses a visible notification instead. No floating window or overlay is used.",
                13, "#687386");
        note.setPadding(0, 22, 0, 0);
        root.addView(note);
        setContentView(root);
    }

    private void refreshStatus() {
        if (status != null) status.setText(hasUsageAccess()
                ? "Usage Access: enabled"
                : "Usage Access: not enabled");
    }

    private boolean hasUsageAccess() {
        try {
            AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
            int mode;
            if (Build.VERSION.SDK_INT >= 29) {
                mode = appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                        android.os.Process.myUid(), getPackageName());
            } else {
                mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                        android.os.Process.myUid(), getPackageName());
            }
            return mode == AppOpsManager.MODE_ALLOWED;
        } catch (Exception e) {
            return false;
        }
    }

    @Override protected void onResume() {
        super.onResume();
        refreshStatus();
    }
}
