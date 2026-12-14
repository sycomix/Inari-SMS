package com.inari.sms.detection;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import com.google.android.gms.location.ActivityRecognition;
import com.google.android.gms.location.ActivityRecognitionClient;

public class ActivityRecognitionHelper {
    private final Context context;
    private final ActivityRecognitionClient client;

    public ActivityRecognitionHelper(Context context) {
        this.context = context.getApplicationContext();
        this.client = ActivityRecognition.getClient(this.context);
    }

    private PendingIntent getPendingIntent() {
        Intent intent = new Intent(context, DrivingStateReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            flags |= PendingIntent.FLAG_MUTABLE;
        }
        return PendingIntent.getBroadcast(context, 0, intent, flags);
    }

    @SuppressLint("MissingPermission")
    public void startAutoDetection() {
        try {
            client.requestActivityUpdates(30000L, getPendingIntent());
        } catch (Exception e) {
            // Permission or Google Play Services missing
        }
    }

    @SuppressLint("MissingPermission")
    public void stopAutoDetection() {
        try {
            client.removeActivityUpdates(getPendingIntent());
        } catch (Exception e) {
            // Ignore
        }
    }
}
