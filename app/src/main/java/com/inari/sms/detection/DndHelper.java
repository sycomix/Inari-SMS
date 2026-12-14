package com.inari.sms.detection;

import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import com.inari.sms.SmsAutoResponderApp;
import com.inari.sms.util.crypto.EncryptedPrefs;

public class DndHelper {
    private final Context ctx;
    private final EncryptedPrefs prefs;

    public DndHelper(Context ctx) {
        this.ctx = ctx;
        this.prefs = SmsAutoResponderApp.get().getPrefs();
    }

    /**
     * Checks if Do Not Disturb (DND) is active automatically on the system.
     * Respects user setting "dnd_auto_detect" (default: true).
     */
    public boolean isActive() {
        boolean autoDetect = prefs.getBoolean("dnd_auto_detect", true);
        if (!autoDetect && !prefs.getBoolean("dnd_mode", false)) {
            return false;
        }
        return isSystemDndActive();
    }

    /**
     * Automatically queries system NotificationManager to check current DND state.
     */
    public boolean isSystemDndActive() {
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            int filter = nm.getCurrentInterruptionFilter();
            return filter == NotificationManager.INTERRUPTION_FILTER_NONE
                    || filter == NotificationManager.INTERRUPTION_FILTER_PRIORITY
                    || filter == NotificationManager.INTERRUPTION_FILTER_ALARMS;
        }
        return false;
    }

    /**
     * Checks whether Notification Policy Access (DND permission) is granted on API 23+.
     */
    public boolean isNotificationPolicyAccessGranted() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            return nm != null && nm.isNotificationPolicyAccessGranted();
        }
        return true;
    }

    /**
     * Intent to open system DND permission settings screen.
     */
    public static Intent getNotificationPolicyAccessIntent() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
        }
        return null;
    }
}
