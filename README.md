# Sentence Alarm (Android Studio project)

An offline-first native Android alarm project. It stores the alarm settings locally and has no network dependency.

## Features
- One daily alarm time, scheduled with Android's AlarmManager alarm-clock API.
- Full-screen alarm notification/activity, including while the screen is locked (subject to Android/Realme permission and battery settings).
- Type the saved sentence the selected number of times to stop.
- Fixed 5-minute snooze.
- Vibration toggle.
- Pick an audio file from the phone; selected file access is persisted when Android permits it.
- Re-schedules after reboot.

## Build and install
1. Open this folder in Android Studio (Hedgehog or newer; Android Gradle Plugin 8.7.3).
2. Let Android Studio install the Android SDK 35 and sync Gradle.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the generated APK on your Android phone.

## Important device setup
- Allow notifications and exact alarms when prompted.
- Allow full-screen notifications for Sentence Alarm if Android offers that setting.
- On Realme, allow background activity / auto-launch and set battery usage to unrestricted for reliable delivery.
- Test it once with a near-future alarm before relying on it.

Android manufacturers can still restrict alarms or background services. No third-party app can guarantee delivery if the phone is powered off, force-stopped, or aggressively restricted by the system. The app works without internet once installed.
