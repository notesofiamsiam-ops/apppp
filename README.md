# RingZone Android APK Project

This project was generated with your configured Home Wi-Fi SSIDs, GPS geofence coordinates, quiet hours, and volume levels baked into `ConfigDefaults.kt`.

## Option 1: Build APK Automatically in GitHub (No Android Studio Needed)
1. Create a new GitHub repository and upload the contents of this folder (including `.github/workflows/build-apk.yml`).
2. Open the **Actions** tab in GitHub and run **Build Android APK**.
3. Download the `ringzone-debug-apk` artifact containing `app-debug.apk`, transfer it to your phone, and install it.

## Option 2: Build Locally in Android Studio
1. Open this folder in **Android Studio**.
2. Wait for Gradle sync to finish.
3. Click **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Install `app/build/outputs/apk/debug/app-debug.apk` onto your Android phone via USB/ADB (`adb install app-debug.apk`).

## Required Phone Permissions After Installing
1. **Location ("Allow all the time")**: Required by Android 10+ to read Wi-Fi SSID names in the background and trigger GPS geofences.
2. **Do Not Disturb / Notification Policy Access**: Required by Android to switch between Normal, Vibrate, and Silent ringer modes automatically.
3. **Battery Optimization -> Unrestricted**: Prevents Android from pausing the background Wi-Fi monitor service.
