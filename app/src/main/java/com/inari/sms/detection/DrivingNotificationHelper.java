package com.inari.sms.detection;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class DrivingNotificationHelper {
    public static final String CHANNEL_ID = "driving_detection_channel";
    public static final int NOTIFICATION_ID = 4001;

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Driving Detection Prompts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Prompts to confirm if you are driving or a passenger");
            NotificationManager nm = context.getSystemService(NotificationManager.class);
            if (nm != null) {
                nm.createNotificationChannel(channel);
            }
        }
    }

    public static void showDrivingPromptNotification(Context context) {
        createNotificationChannel(context);

        Intent driverIntent = new Intent(context, DrivingPromptReceiver.class);
        driverIntent.setAction(DrivingPromptReceiver.ACTION_SET_DRIVER);
        PendingIntent driverPi = PendingIntent.getBroadcast(
                context, 1, driverIntent,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0
        );

        Intent passengerIntent = new Intent(context, DrivingPromptReceiver.class);
        passengerIntent.setAction(DrivingPromptReceiver.ACTION_SET_PASSENGER);
        PendingIntent passengerPi = PendingIntent.getBroadcast(
                context, 2, passengerIntent,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Driving State Detected")
                .setContentText("Are you the driver or a passenger?")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .addAction(android.R.drawable.checkbox_on_background, "Driver", driverPi)
                .addAction(android.R.drawable.checkbox_off_background, "Passenger", passengerPi);

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.notify(NOTIFICATION_ID, builder.build());
        }
    }

    public static void cancelNotification(Context context) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.cancel(NOTIFICATION_ID);
        }
    }
}
