package com.kolitha.badgeapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private LinearLayout content;
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        render();
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 11);
        }
    }

    @Override protected void onResume() { super.onResume(); if (content != null) render(); }

    private TextView label(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(Color.rgb(35, 38, 45));
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0, dp(5), 0, dp(5));
        return t;
    }

    private Button action(String title, Runnable r) {
        Button b = new Button(this); b.setText(title); b.setAllCaps(false);
        b.setOnClickListener(v -> r.run()); return b;
    }

    private void render() {
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(20), dp(18), dp(28));
        content.setBackgroundColor(Color.rgb(245, 246, 250));
        scroll.addView(content); setContentView(scroll);

        content.addView(label("Badge Notifications", 28, true));
        content.addView(label("Unread tracking • Version 1.1", 15, false));

        TextView total = label(String.valueOf(BadgeStore.total(this)), 34, true);
        total.setGravity(Gravity.CENTER); total.setTextColor(Color.WHITE);
        total.setBackgroundColor(BadgeStore.color(this));
        LinearLayout.LayoutParams totalLp = new LinearLayout.LayoutParams(-1, dp(78));
        totalLp.setMargins(0, dp(14), 0, dp(4)); content.addView(total, totalLp);
        content.addView(label("TOTAL TRACKED UNREAD ITEMS", 12, true));

        content.addView(label("SETUP & PERMISSIONS", 17, true));
        content.addView(action(hasNotificationAccess() ? "✓ Notification access enabled" : "Grant notification access",
                () -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))));
        content.addView(action(hasAccessibilityAccess() ? "✓ Accessibility tracking enabled" : "Enable accessibility tracking",
                () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
        content.addView(label("Accessibility scanning is optional. It looks for explicit unread-count labels in the selected app's visible screen. Many apps do not expose a total, so exact counts are not guaranteed.", 13, false));

        content.addView(label("MESSAGING APPS", 17, true));
        List<ApplicationInfo> apps = new ArrayList<>();
        for (ApplicationInfo info : getPackageManager().getInstalledApplications(0)) {
            if (getPackageManager().getLaunchIntentForPackage(info.packageName) != null &&
                    !info.packageName.equals(getPackageName())) apps.add(info);
        }
        Collections.sort(apps, Comparator.comparing(a ->
                getPackageManager().getApplicationLabel(a).toString().toLowerCase()));
        for (ApplicationInfo info : apps) {
            String pkg = info.packageName;
            String name = getPackageManager().getApplicationLabel(info).toString();
            addAppRow(pkg, name);
        }

        content.addView(label("PHONE CALLS", 17, true));
        addAppRow(BadgeStore.MISSED_CALLS, "Missed calls");
        content.addView(label("Missed-call counts are captured from missed-call notifications received after access is enabled. Dismissing a missed-call notification does not clear the saved count.", 13, false));

        content.addView(label("BADGE APPEARANCE", 17, true));
        content.addView(action("Change badge colour", this::chooseColor));
        content.addView(action("Reset all tracked counts", () -> new AlertDialog.Builder(this)
                .setTitle("Reset counters?")
                .setMessage("This clears Badge Notifications' saved counters only.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", (d, w) -> {
                    for (String pkg : BadgeStore.enabledPackages(this)) BadgeStore.setCount(this, pkg, 0, "Manually reset");
                    BadgeStore.setCount(this, BadgeStore.MISSED_CALLS, 0, "Manually reset");
                    render();
                }).show()));
        content.addView(label("IMPORTANT: Android does not provide a public API to read WhatsApp, Messenger, Telegram or Gmail private unread databases. Counts are estimates unless an app exposes an explicit unread total to the accessibility scanner.", 13, false));
    }

    private void addAppRow(String pkg, String name) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(0, dp(7), 0, dp(7));
        LinearLayout details = new LinearLayout(this); details.setOrientation(LinearLayout.VERTICAL);
        TextView title = label(name, 15, true);
        TextView sub = label(BadgeStore.count(this, pkg) + " tracked • " + BadgeStore.source(this, pkg), 11, false);
        details.addView(title); details.addView(sub);
        row.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
        Switch toggle = new Switch(this);
        toggle.setChecked(BadgeStore.enabled(this, pkg));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            BadgeStore.setEnabled(this, pkg, checked);
            sub.setText(BadgeStore.count(this, pkg) + " tracked • " + BadgeStore.source(this, pkg));
        });
        row.addView(toggle); content.addView(row);
        View divider = new View(this); divider.setBackgroundColor(0xFFD9DCE2);
        content.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));
    }

    private void chooseColor() {
        String[] names = {"iPhone Red", "iOS Blue", "iOS Green", "Orange", "Purple", "Black"};
        int[] colors = {0xFFFF3B30, 0xFF007AFF, 0xFF34C759, 0xFFFF9500, 0xFFAF52DE, Color.BLACK};
        new AlertDialog.Builder(this).setTitle("Badge colour").setItems(names, (d, which) -> {
            BadgeStore.setColor(this, colors[which]); render();
        }).show();
    }

    private boolean hasNotificationAccess() {
        String value = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        return value != null && value.contains(getPackageName());
    }
    private boolean hasAccessibilityAccess() {
        String value = Settings.Secure.getString(getContentResolver(), "enabled_accessibility_services");
        return value != null && value.contains(getPackageName() + "/" + UnreadAccessibilityService.class.getName());
    }
}
