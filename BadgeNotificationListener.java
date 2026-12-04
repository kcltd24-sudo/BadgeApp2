package com.kolitha.badgeapp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class BadgeNotificationListener extends NotificationListenerService {
    @Override public void onListenerConnected() {
        super.onListenerConnected();
        StatusBarNotification[] active = getActiveNotifications();
        if (active == null) return;
        for (StatusBarNotification sbn : active) handlePosted(sbn, true);
    }

    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        handlePosted(sbn, false);
    }

    private void handlePosted(StatusBarNotification sbn, boolean restoring) {
        String pkg = sbn.getPackageName();
        if (pkg == null || pkg.equals(getPackageName())) return;

        if (isMissedCall(sbn)) {
            String key = sbn.getKey();
            if (!BadgeStore.wasActive(this, BadgeStore.MISSED_CALLS, key)) {
                BadgeStore.add(this, BadgeStore.MISSED_CALLS, 1, "Missed-call notification");
            }
            BadgeStore.setActive(this, BadgeStore.MISSED_CALLS, key, true);
            return;
        }

        if (!BadgeStore.enabled(this, pkg)) return;
        String key = sbn.getKey();
        boolean wasActive = BadgeStore.wasActive(this, pkg, key);
        int supplied = Math.max(1, sbn.getNotification().number);

        if (!wasActive && !restoring) {
            BadgeStore.add(this, pkg, supplied, "Notification estimate");
        } else if (!wasActive && restoring && BadgeStore.count(this, pkg) == 0) {
            BadgeStore.add(this, pkg, supplied, "Existing active notification estimate");
        } else if (wasActive && sbn.getNotification().number > BadgeStore.count(this, pkg)) {
            BadgeStore.setCount(this, pkg, sbn.getNotification().number, "Count supplied by source app");
        }
        BadgeStore.setActive(this, pkg, key, true);
    }

    @Override public void onNotificationRemoved(StatusBarNotification sbn) {
        String pkg = sbn.getPackageName();
        if (pkg == null) return;
        if (isMissedCall(sbn)) {
            BadgeStore.setActive(this, BadgeStore.MISSED_CALLS, sbn.getKey(), false);
            // Dismissal is not proof the missed call was handled.
            return;
        }
        BadgeStore.setActive(this, pkg, sbn.getKey(), false);
        // Do not decrement the persisted unread estimate when the notification is swiped away.
    }

    private boolean isMissedCall(StatusBarNotification sbn) {
        Notification n = sbn.getNotification();
        if (Notification.CATEGORY_MISSED_CALL.equals(n.category)) return true;
        CharSequence title = n.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence text = n.extras.getCharSequence(Notification.EXTRA_TEXT);
        String value = ((title == null ? "" : title.toString()) + " " +
                (text == null ? "" : text.toString())).toLowerCase();
        return value.contains("missed call");
    }

    public static void refreshSummary(Context c) {
        NotificationManager nm = (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        String channel = "badge_notifications_summary";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(channel, "Badge summary", NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(true);
            nm.createNotificationChannel(ch);
        }
        int total = BadgeStore.total(c);
        if (total == 0) {
            nm.cancel(7101);
            return;
        }
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, channel) : new Notification.Builder(c);
        Notification n = b.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Badge Notifications")
                .setContentText(total + " tracked unread items")
                .setNumber(total).setOngoing(true).setAutoCancel(false).build();
        try { nm.notify(7101, n); } catch (SecurityException ignored) {}
    }
}
