# NETVISION — Android learning project

This starter project is based on the NETVISION assignment brief. It is an initial native Android/Kotlin learning build, not yet the complete Flutter + Kotlin production scope.

## Build online without Android Studio

The project includes a GitHub Actions workflow at:

`.github/workflows/build-apk.yml`

### Upload the project
1. Download and extract this ZIP.
2. Open your GitHub repository.
3. Choose **Add file → Upload files**.
4. Upload the *contents* of the extracted `NETVISION-Android` folder (not the outer folder itself).
5. Ensure `.github/workflows/build-apk.yml` is included. If GitHub's file picker hides `.github`, create the workflow file directly on GitHub using the exact path above.
6. Commit the files to the repository's **default branch** (usually `main`).

### Run the build
1. Open the repository's **Actions** tab.
2. If prompted, enable GitHub Actions.
3. In the left workflow list, select **Build NETVISION APK**.
4. Click **Run workflow**. If the workflow is not listed, confirm the YAML is committed under `.github/workflows/` on the default branch and that Actions are enabled.
5. Wait for the run to finish successfully.
6. Open the completed run and download the `NETVISION-debug-APK` artifact.
7. Extract the downloaded artifact ZIP. It contains `app-debug.apk`.
8. Transfer `app-debug.apk` to your Android phone and install it. Android may ask you to allow installs from that file manager/browser.

No Android Studio, Android SDK, Java, Gradle, or Flutter installation is required on your own computer. GitHub's hosted runner performs the build.

## What this starter currently implements
- Dashboard with active connection type, Wi-Fi SSID when permitted, local IP and gateway.
- Wi-Fi scan request and nearby scan-result display using Android `WifiManager`.
- Signal strength, signal-quality label, frequency, approximate channel, and advertised security capabilities.
- Conservative local-network reachability check over a limited sample of addresses on the connected Wi-Fi subnet.
- Device-wide upload/download byte counters.
- Clear disclosure that Android does not universally expose personal hotspot client lists to third-party apps.

## Known limitations
- This is not yet the full Flutter application described in the assignment.
- It does not yet include Riverpod, GoRouter, Drift/SQLite history, notifications, persistent analytics, full test coverage, or a complete hotspot-client implementation.
- Android may throttle Wi-Fi scans and may return cached scan results.
- SSID and scan visibility depend on Android version, permissions, location settings, and device manufacturer.
- Hotspot client enumeration is not universally available to ordinary apps.
- Local reachability checks can miss devices due to firewalls, client isolation, and device power states.

## Local build (optional)
With Android SDK and Gradle installed, run:

```bash
gradle assembleDebug
```

The debug APK is generated at:

`app/build/outputs/apk/debug/app-debug.apk`
