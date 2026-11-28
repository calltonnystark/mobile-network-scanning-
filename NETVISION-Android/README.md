# NETVISION Android learning build

This is an initial native Android/Kotlin implementation based on the supplied NETVISION assignment brief.

## Implemented in this starter
- Dashboard: active transport, Wi-Fi SSID (when permitted), local IP and gateway.
- Nearby Wi-Fi scan request and result display using Android `WifiManager`.
- Signal quality, frequency, approximate channel and advertised security capabilities.
- Conservative local-subnet reachability check (32 sampled addresses, no port sweep).
- Device-wide upload/download byte counters.
- Explicit disclosure when Android does not expose hotspot client information.

## Important limitations
This is a learning starter, not the full production scope in the assignment. It does not yet include Flutter, Riverpod, Drift/SQLite history, notifications, full device discovery, persistent analytics, automated tests, or manufacturer-specific hotspot integrations. Android may throttle Wi-Fi scans and may return cached results. Location/nearby permissions and device settings affect SSID and scan visibility. Hotspot client enumeration is not universally available to ordinary apps.

## Build a debug APK
1. Install Android Studio and the Android SDK (API 35 recommended).
2. Open this folder in Android Studio.
3. Allow Gradle sync and install any prompted SDK components.
4. Connect an Android phone with USB debugging enabled, or use an emulator.
5. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. Android Studio will show the generated APK location, usually `app/build/outputs/apk/debug/app-debug.apk`.

Or, from a terminal with Android SDK and Gradle configured:
```bash
gradle assembleDebug
```

## Install
Copy `app/build/outputs/apk/debug/app-debug.apk` to the phone and open it. You may need to allow installation from that file manager.

## Privacy
All discovery is initiated by the user and limited to the local Wi-Fi subnet. The app does not send network data to a server.
