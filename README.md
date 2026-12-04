# Badge Notifications V1.1

Package/application ID retained: `com.kolitha.badgeapp`  
App label retained: `Badge Notifications`

This is a clean V1.1 source implementation based on the supplied APK package identity. The original ZIP supplied earlier contained only an APK, not the original Android Studio source code.

## V1.1 features
- Persistent per-app notification estimates. Dismissing a notification does **not** automatically decrement or erase the saved count.
- Notification listener supports selected apps and restores counts from currently active notifications when it reconnects.
- Optional Accessibility Service scans the currently visible interface of selected apps for explicit unread-count labels. It saves only the numeric count, not message text or contact names.
- App list includes WhatsApp, WhatsApp Business, Messenger, Telegram, Gmail, Google Messages, other installed apps.
- Missed-call notification counter that remains after dismissing the missed-call notification.
- Combined count notification for launchers that show badges on Badge Notifications.
- Local-only storage; no internet permission.

## Important accuracy limitations
Android's `NotificationListenerService` can access notifications that are currently outstanding; it cannot query another app's private unread-message database. Dismissing a notification is not evidence that its message was read. See Android's API documentation: https://developer.android.com/reference/android/service/notification/NotificationListenerService

The accessibility scanner is a best-effort fallback. It only updates the saved count when the selected app exposes an explicit text or content-description label such as "5 unread messages". Some app versions show only unlabeled numeric dots or do not expose an unread total. In those cases Badge Notifications retains its notification estimate; it cannot promise a true unread count.

Missed-call tracking uses call notifications, not the private system call-log database. It can retain missed-call notifications seen after notification access is enabled, but cannot recover old missed calls whose notifications were already dismissed. Reading the system call log requires restricted permissions and distribution-policy handling, so this version does not request READ_CALL_LOG.

## Permissions
1. Notification access: needed to receive notification posted/removed events.
2. Accessibility access (optional): needed to inspect visible app UI for explicit unread-count labels. The user enables it manually in Android Settings.
3. POST_NOTIFICATIONS: needed on Android 13+ to publish Badge Notifications' own combined badge notification.

## Build
- Android Studio with JDK 17.
- Android Gradle Plugin 8.7.3, Gradle 8.9, Kotlin 2.0.21.
- Open the project root, sync Gradle, then build the debug APK.
- Or upload all project files to GitHub. GitHub Actions workflow: `.github/workflows/build-apk.yml`.
- Download the `Badge-Notifications-v1.1-debug` artifact from the successful Actions run.

## First-run test
1. Install the APK over the previous Badge Notifications build (same application ID and signing key are required for an in-place update; otherwise uninstall the old APK first).
2. Grant Notification Access.
3. Enable the apps you want to track.
4. Optionally enable Accessibility tracking in Android Settings.
5. Open WhatsApp / Messenger / Telegram / Gmail and check whether the visible UI exposes an explicit unread-count label.
6. Dismiss a notification and verify that the saved count remains.

## Privacy
The accessibility service reads the visible UI tree only while a selected app is foregrounded. It extracts a number only and does not persist screen text, message bodies, contact names, or phone numbers. No internet permission is declared.
