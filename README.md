# Dual Splash Calculator (Android example)

A single-install Android app demonstrating:
- Main application splash screen.
- Main home UI and a second original-app page.
- A calculator entry point launched with an explicit Android `Intent`.
- A separate calculator splash screen.
- A native Android calculator Activity (addition, subtraction, multiplication, division, percent, sign toggle, decimal, clear, backspace).
- A GitHub Actions workflow that builds and uploads a debug APK.

## Build with GitHub Actions
1. Create a GitHub repository and upload the contents of this folder.
2. Push to `main` (or `master`), or use **Actions → Build Android APK → Run workflow**.
3. Open the completed workflow run and download the `dual-splash-calculator-debug` artifact.
4. Extract the artifact to get `app-debug.apk`.

## Build locally
Requires JDK 17 and Gradle 8.9:
```bash
gradle :app:assembleDebug
```
APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Important design note
The calculator is an Activity packaged in the same APK, not a separately installed application. The main app launches `CalculatorSplashActivity` with an explicit Intent; that Activity shows its own branded screen and then launches `CalculatorActivity`.

This is a starter example, not a copy of any third-party app. Replace the sample home page, colors, icon and branding with assets you own or are authorized to use. The workflow builds a debug APK; production distribution should use a securely configured release signing setup.

## Floating calculator
The main screen includes a setup page for a user-started, movable calculator overlay. It requires Android's display-over-other-apps permission and shows an ongoing notification. The optional package label is not used for foreground-app monitoring. See `FLOATING_CALCULATOR.md`.
