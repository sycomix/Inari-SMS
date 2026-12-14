package com.inari.sms.core.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;

public class SmsReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx, Intent i) {
        Bundle b = i.getExtras();
        if (b == null) return;
        Object[] pdus = (Object[]) b.get("pdus");
        if (pdus == null) return;
        for (Object pdu : pdus) {
            SmsMessage msg = SmsMessage.createFromPdu((byte[]) pdu);
            String sender = msg.getOriginatingAddress();
            String body = msg.getMessageBody();
            long threadId = 0;
            // forward to orchestrator
            Intent svc = new Intent(ctx, com.inari.sms.core.service.ReplyOrchestratorService.class);
            svc.putExtra("sender", sender);
            svc.putExtra("body", body);
            svc.putExtra("threadId", threadId);
            ctx.startService(svc);
        }
    }
}


