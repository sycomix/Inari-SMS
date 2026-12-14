package com.inari.sms.ui;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import androidx.core.app.NotificationCompat;
import com.inari.sms.core.service.ReplyOrchestratorService;

public class PreviewNotifier {
    private static final String CH = "sms_preview";
    public static void show(Context ctx, String sender, String reply) {
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(CH, "SMS Preview", NotificationManager.IMPORTANCE_HIGH));
        }
        Intent send = new Intent(ctx, ReplyOrchestratorService.class);
        send.putExtra("send_now", true);
        PendingIntent pi = PendingIntent.getService(ctx, 0, send, PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, CH)
                .setContentTitle("Reply to " + sender)
                .setContentText(reply)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .addAction(android.R.drawable.ic_menu_send, "Send", pi);
        nm.notify(sender.hashCode(), b.build());
    }
}


