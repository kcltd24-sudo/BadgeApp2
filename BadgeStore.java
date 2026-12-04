package com.kolitha.badgeapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.util.HashSet;
import java.util.Set;

public final class BadgeStore {
    private static final String PREFS = "badge_notifications_v11";
    public static final String MISSED_CALLS = "__missed_calls__";
    private BadgeStore() {}

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
    public static boolean enabled(Context c, String pkg) {
        return p(c).getStringSet("enabled", new HashSet<>()).contains(pkg);
    }
    public static Set<String> enabledPackages(Context c) {
        return new HashSet<>(p(c).getStringSet("enabled", new HashSet<>()));
    }
    public static void setEnabled(Context c, String pkg, boolean value) {
        Set<String> s = enabledPackages(c);
        if (value) s.add(pkg); else s.remove(pkg);
        p(c).edit().putStringSet("enabled", s).apply();
        if (!value) setCount(c, pkg, 0, "Disabled");
    }
    public static int count(Context c, String pkg) {
        return p(c).getInt("count:" + pkg, 0);
    }
    public static String source(Context c, String pkg) {
        return p(c).getString("source:" + pkg, "Not yet detected");
    }
    public static void setCount(Context c, String pkg, int value, String source) {
        p(c).edit().putInt("count:" + pkg, Math.max(0, value))
                .putString("source:" + pkg, source).apply();
        BadgeNotificationListener.refreshSummary(c);
    }
    public static void add(Context c, String pkg, int amount, String source) {
        setCount(c, pkg, count(c, pkg) + Math.max(1, amount), source);
    }
    private static String token(String key) {
        return Base64.encodeToString(key.getBytes(), Base64.NO_WRAP | Base64.URL_SAFE);
    }
    public static boolean wasActive(Context c, String pkg, String key) {
        return p(c).getBoolean("active:" + pkg + ":" + token(key), false);
    }
    public static void setActive(Context c, String pkg, String key, boolean value) {
        p(c).edit().putBoolean("active:" + pkg + ":" + token(key), value).apply();
    }
    public static int total(Context c) {
        int total = count(c, MISSED_CALLS);
        for (String pkg : enabledPackages(c)) total += count(c, pkg);
        return total;
    }
    public static int color(Context c) {
        return p(c).getInt("color", 0xFFFF3B30);
    }
    public static void setColor(Context c, int color) {
        p(c).edit().putInt("color", color).apply();
    }
}
