package com.kolitha.badgeapp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class MainActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "badge_channel";
    private static final String PREFS_NAME = "BadgePrefs";
    private static final String KEY_COLOR = "badge_color";
    private static final String KEY_COUNT = "badge_count";

    // iPhone red by default
    private static final int DEFAULT_COLOR = Color.parseColor("#FF3B30");

    private int badgeCount = 0;
    private int currentBadgeColor;
    private TextView tvCount;
    private View badgePreview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        currentBadgeColor = prefs.getInt(KEY_COLOR, DEFAULT_COLOR);
        badgeCount = prefs.getInt(KEY_COUNT, 0);

        tvCount = findViewById(R.id.tvBadgeCount);
        badgePreview = findViewById(R.id.badgePreview);
        Button btnAddMessage = findViewById(R.id.btnAddMessage);
        Button btnClearAll = findViewById(R.id.btnClearAll);
        Button btnColorRed = findViewById(R.id.btnColorRed);
        Button btnColorBlue = findViewById(R.id.btnColorBlue);
        Button btnColorGreen = findViewById(R.id.btnColorGreen);
        Button btnColorOrange = findViewById(R.id.btnColorOrange);
        Button btnColorPurple = findViewById(R.id.btnColorPurple);
        Button btnColorBlack = findViewById(R.id.btnColorBlack);

        createNotificationChannel();
        requestNotificationPermission();

        updateBadgeUI();

        btnAddMessage.setOnClickListener(v -> {
            badgeCount++;
            saveCount();
            updateBadgeUI();
            sendNotification("New Message", "You have " + badgeCount + " unread message(s).");
        });

        btnClearAll.setOnClickListener(v -> {
            badgeCount = 0;
            saveCount();
            updateBadgeUI();
            NotificationManagerCompat.from(this).cancelAll();
            Toast.makeText(this, "All cleared!", Toast.LENGTH_SHORT).show();
        });

        btnColorRed.setOnClickListener(v -> setColor(Color.parseColor("#FF3B30"), "iPhone Red"));
        btnColorBlue.setOnClickListener(v -> setColor(Color.parseColor("#007AFF"), "iOS Blue"));
        btnColorGreen.setOnClickListener(v -> setColor(Color.parseColor("#34C759"), "iOS Green"));
        btnColorOrange.setOnClickListener(v -> setColor(Color.parseColor("#FF9500"), "iOS Orange"));
        btnColorPurple.setOnClickListener(v -> setColor(Color.parseColor("#AF52DE"), "iOS Purple"));
        btnColorBlack.setOnClickListener(v -> setColor(Color.BLACK, "Black"));
    }

    private void setColor(int color, String name) {
        currentBadgeColor = color;
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        editor.putInt(KEY_COLOR, color);
        editor.apply();
        updateBadgeUI();
        Toast.makeText(this, "Badge color: " + name, Toast.LENGTH_SHORT).show();
    }

    private void saveCount() {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        editor.putInt(KEY_COUNT, badgeCount);
        editor.apply();
    }

    private void updateBadgeUI() {
        badgePreview.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(currentBadgeColor));
        if (badgeCount > 0) {
            badgePreview.setVisibility(View.VISIBLE);
            tvCount.setText(badgeCount > 99 ? "99+" : String.valueOf(badgeCount));
        } else {
            badgePreview.setVisibility(View.GONE);
        }
    }

    private void sendNotification(String title, String body) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_email)
                .setContentTitle(title)
                .setContentText(body)
                .setNumber(badgeCount)
                .setAutoCancel(false)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setColor(currentBadgeColor);

        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        manager.notify(1, builder.build());
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Message Badges",
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription("Shows unread message count badges");
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }
    }
}
