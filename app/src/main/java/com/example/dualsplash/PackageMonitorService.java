package com.example.dualsplash;

import android.app.AppOpsManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

public class PackageMonitorService extends Service {
    private static final String TARGET_PACKAGE = "com.vvtool.vitremote";
    private static final String CHANNEL_ID = "package_monitor";
    private static final int SERVICE_NOTIFICATION_ID = 4101;
    private static final int CALCULATOR_NOTIFICATION_ID = 4102;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean targetWasForeground = false;

    private final Runnable monitorTask = new Runnable() {
        @Override public void run() {
            if (!hasUsageAccess()) {
                stopSelf();
                return;
            }
            boolean foreground = isTargetForeground();
            if (foreground && !targetWasForeground) {
                postCalculatorNotification();
            }
            targetWasForeground = foreground;
            handler.postDelayed(this, 2500);
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        createChannel();
        startForeground(SERVICE_NOTIFICATION_ID, buildServiceNotification());
        handler.post(monitorTask);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    private boolean isTargetForeground() {
        UsageStatsManager manager = (UsageStatsManager) getSystemService(USAGE_STATS_SERVICE);
        if (manager == null) return false;
        long now = System.currentTimeMillis();
        UsageEvents events = manager.queryEvents(now - 24L * 60L * 60L * 1000L, now);
        if (events == null) return false;

        UsageEvents.Event event = new UsageEvents.Event();
        String foregroundPackage = null;
        long latest = 0;
        while (events.hasNextEvent()) {
            events.getNextEvent(event);
            int type = event.getEventType();
            boolean resumed = type == UsageEvents.Event.MOVE_TO_FOREGROUND;
            if (Build.VERSION.SDK_INT >= 29) {
                resumed = resumed || type == UsageEvents.Event.ACTIVITY_RESUMED;
            }
            if (resumed && event.getTimeStamp() >= latest) {
                latest = event.getTimeStamp();
                foregroundPackage = event.getPackageName();
            }
        }
        return TARGET_PACKAGE.equals(foregroundPackage);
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

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Package detection", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Shows when the selected app is detected.");
            nm.createNotificationChannel(channel);
        }
    }

    private Notification buildServiceNotification() {
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(this, 1, open,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID) : new Notification.Builder(this);
        return builder.setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentTitle("Package detection is active")
                .setContentText("Watching for com.vvtool.vitremote")
                .setContentIntent(pending)
                .setOngoing(true)
                .build();
    }

    private void postCalculatorNotification() {
        Intent open = new Intent(this, CalculatorSplashActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pending = PendingIntent.getActivity(this, 2, open,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID) : new Notification.Builder(this);
        Notification notification = builder.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Calculator is ready")
                .setContentText("Tap to open the calculator.")
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build();
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.notify(CALCULATOR_NOTIFICATION_ID, notification);
    }

    @Override public void onDestroy() {
        handler.removeCallbacks(monitorTask);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
