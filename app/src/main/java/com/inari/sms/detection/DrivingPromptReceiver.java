package com.inari.sms.detection;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import com.inari.sms.SmsAutoResponderApp;
import com.inari.sms.util.crypto.EncryptedPrefs;

public class DrivingPromptReceiver extends BroadcastReceiver {
    public static final String ACTION_SET_DRIVER = "com.inari.sms.ACTION_SET_DRIVER";
    public static final String ACTION_SET_PASSENGER = "com.inari.sms.ACTION_SET_PASSENGER";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();

        EncryptedPrefs prefs = SmsAutoResponderApp.get().getPrefs();
        DrivingNotificationHelper.cancelNotification(context);

        if (ACTION_SET_DRIVER.equals(action)) {
            prefs.putString("driving_role", "driver");
            Toast.makeText(context, "Driving Mode Active (Driver selected)", Toast.LENGTH_SHORT).show();
        } else if (ACTION_SET_PASSENGER.equals(action)) {
            prefs.putString("driving_role", "passenger");
            Toast.makeText(context, "Driving Mode Muted (Passenger selected)", Toast.LENGTH_SHORT).show();
        }
    }
}
