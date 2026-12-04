# Badge Notifications V1.0

A native Android notification-badge manager rebuilt as a complete source project from the supplied APK package name (`com.kolitha.badgeapp`). The uploaded ZIP contained only `app-debug.apk`, not the original source project; this is a clean V1 implementation rather than a byte-for-byte restoration of the demo.

## Features
- Android Notification Listener Service
- Select installed apps individually
- Per-app unread counts based on active notifications
- Combined unread count and configurable badge colour
- Clear counts and Android notification-access status
- Posts a summary notification so compatible launchers can show a badge/dot on the **Badge Notifications icon**
- No internet permission; counts are stored locally

## Important Android limitation
Android does not expose a standard public API for one app to set badge numbers on arbitrary other apps' launcher icons. Badge Notifications displays each app's count in its dashboard and exposes its combined count on its own launcher icon on launchers that support notification badges. Launcher and manufacturer behaviour varies.

## Build
Open this folder in Android Studio (Giraffe or newer), use JDK 17, allow Gradle sync, then Build > Build Bundle(s) / APK(s) > Build APK(s).

Or push the project to GitHub. The included workflow builds a debug APK automatically.

## First run
1. Install Badge Notifications.
2. Open it and tap **Grant notification access**.
3. Enable the apps you want to monitor.
4. Allow notification permission if Android asks.
5. Enable notification dots/badges for Badge Notifications in your launcher settings.

## Notes
- Counts represent currently active notifications, not guaranteed unread message counts. Individual apps decide when their notifications are posted, grouped, updated, or dismissed.
- Reboot persistence and vendor-specific background restrictions depend on Android/device settings.
- The app does not read notification text or store message contents.
