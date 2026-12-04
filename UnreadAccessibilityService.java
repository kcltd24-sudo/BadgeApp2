package com.kolitha.badgeapp;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UnreadAccessibilityService extends AccessibilityService {
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();
        if (pkg.equals(getPackageName()) || !BadgeStore.enabled(this, pkg)) return;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        ArrayList<String> labels = new ArrayList<>();
        collect(root, labels, 0);
        String text = android.text.TextUtils.join(" ", labels).toLowerCase(Locale.ROOT);

        // Only update when the app itself exposes a clear numeric unread label.
        Pattern[] patterns = new Pattern[] {
            Pattern.compile("\\b(\\d{1,4})\\s+(?:unread|new)\\s+(?:messages?|chats?|conversations?|emails?)\\b"),
            Pattern.compile("\\b(?:unread|new)\\s+(\\d{1,4})\\s+(?:messages?|chats?|conversations?|emails?)\\b"),
            Pattern.compile("\\b(\\d{1,4})\\s+unread\\b")
        };
        for (Pattern pattern : patterns) {
            Matcher m = pattern.matcher(text);
            if (m.find()) {
                try {
                    BadgeStore.setCount(this, pkg, Integer.parseInt(m.group(1)), "Unread label detected on screen");
                    return;
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    private void collect(AccessibilityNodeInfo node, ArrayList<String> out, int depth) {
        if (node == null || depth > 30 || out.size() > 1000) return;
        CharSequence t = node.getText();
        CharSequence d = node.getContentDescription();
        if (t != null) out.add(t.toString());
        if (d != null) out.add(d.toString());
        for (int i = 0; i < node.getChildCount(); i++) collect(node.getChild(i), out, depth + 1);
    }

    @Override public void onInterrupt() {}
}
