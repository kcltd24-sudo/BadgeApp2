# Badge Notifications V1.1

- App label: **Badge Notifications** (unchanged)
- Application ID: `com.kolitha.badgeapp` (unchanged)
- Version: `1.1` / versionCode `2`
- Source language: Java
- Build: Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17

## What changed from the demo

The old demo-only `MainActivity` and its simulate-message / clear-all controls have been replaced by a tracking dashboard.

V1.1 includes:
- Per-app enable switches for installed apps.
- Notification Listener access setup.
- Persistent notification-based estimates: swiping a notification away does not automatically decrement the saved count.
- Optional Accessibility Service scanner. It updates a count only if the selected app's visible UI exposes a clear numeric unread label (for example, "5 unread messages").
- Missed-call notification tracking with a separate counter.
- Badge colour selection and combined count notification for supported launchers.

## Accuracy and Android limitations

This is not able to read private unread-message databases from WhatsApp, Messenger, Telegram, Gmail or other apps. Android's public NotificationListenerService API exposes notifications, not another app's internal unread state. Notification estimates are retained after dismissal, but they are not guaranteed to equal the true number of unread chats or messages.

The accessibility scanner is best-effort. It examines visible UI text/content descriptions while a selected app is on screen and only updates when it finds a numeric unread-count label. Many apps do not expose a total unread count in their accessibility tree; in those cases the previous estimate remains.

Missed calls are counted from missed-call notifications received after notification access is enabled. This cannot reconstruct old missed calls whose notifications were already dismissed. This project does not request call-log permission.

## Permissions

1. **Notification access** — receive notification events.
2. **Accessibility access (optional)** — inspect visible UI for explicit unread-count labels. Enable manually in Android Settings.
3. **Post notifications** — Android 13+ permission to publish the combined Badge Notifications count.
4. **Query all packages** — show installed apps in this sideloaded app picker. Google Play distribution would require a package-visibility policy review.

## Build using GitHub

Upload the contents of this project to the root of your GitHub repository, replacing the old files. There is exactly one workflow: `.github/workflows/build-apk.yml`.

On push to `main`, GitHub Actions runs `:app:assembleDebug` and uploads:
`Badge-Notifications-v1.1-debug`

Download the artifact ZIP from the successful workflow run and extract `app-debug.apk`.

## Installation

The app ID is unchanged, so Android can update an existing install only if the APK is signed with the same signing key as the installed app. If Android reports a signature conflict, uninstall the old app first (this may erase its local demo preferences), then install the new APK.

## First run

1. Open Badge Notifications.
2. Grant Notification Access.
3. Enable the apps to monitor.
4. Optionally enable Accessibility tracking in Android Settings.
5. Open each selected app. If its interface exposes an explicit unread total, the accessibility scanner can detect it.
6. Test by dismissing a notification. The saved notification estimate should remain.

## Privacy

No internet permission is declared. The accessibility scanner reads the visible UI tree to find numeric unread labels; it does not save message bodies, contact names, or phone numbers.
