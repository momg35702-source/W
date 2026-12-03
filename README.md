# DualSplashCalculator — package detection build

This project is a separate Android app. It monitors the foreground app package
`com.vvtool.vitremote` after the user explicitly enables Usage Access and starts
monitoring. When that package becomes foreground, the app posts a notification.
Tapping the notification opens the calculator's own splash screen and then the
full-screen native calculator Activity.

## Important Android behavior
- No floating calculator, overlay window, Accessibility Service, or hidden screen is used.
- Android restricts background apps from silently launching activities over other apps.
  The notification is the supported user-controlled handoff.
- The monitoring service has a persistent notification while active.
- The user can stop monitoring from the app.

## Build
Open the project in Android Studio or push it to GitHub. The workflow at
`.github/workflows/android.yml` builds `app-debug.apk` and uploads it as an artifact.

## Setup on the phone
1. Install the APK and open it.
2. Tap **Grant Usage Access**.
3. Find this app in Android's Usage Access settings and enable permission.
4. Return to the app and tap **Enable package detection**.
5. Open `com.vvtool.vitremote`. When detected, a **Calculator is ready** notification appears.
6. Tap the notification to see the calculator splash screen and calculator.

If Android 13+ asks for notification permission, allow it so the calculator prompt can be shown.
