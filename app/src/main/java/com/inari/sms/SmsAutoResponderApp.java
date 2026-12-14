package com.inari.sms;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.room.Room;
import com.inari.sms.data.AppDatabase;
import com.inari.sms.detection.ActivityRecognitionHelper;
import com.inari.sms.util.crypto.EncryptedPrefs;

public class SmsAutoResponderApp extends Application {
    private static SmsAutoResponderApp instance;
    private AppDatabase db;
    private EncryptedPrefs prefs;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        db = Room.databaseBuilder(this, AppDatabase.class, "sms_autoresponder.db").build();
        prefs = new EncryptedPrefs(this);

        // Follow system light/dark theme automatically
        boolean followSystemTheme = prefs.getBoolean("follow_system_theme", true);
        if (followSystemTheme) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }

        // Initialize automatic driving detection if enabled
        if (prefs.getBoolean("driving_auto_detect", true)) {
            new ActivityRecognitionHelper(this).startAutoDetection();
        }
    }

    public static SmsAutoResponderApp get() { return instance; }
    public AppDatabase getDb() { return db; }
    public EncryptedPrefs getPrefs() { return prefs; }
}
