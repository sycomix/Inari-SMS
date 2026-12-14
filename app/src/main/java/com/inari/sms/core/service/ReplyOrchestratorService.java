package com.inari.sms.core.service;

import android.app.IntentService;
import android.content.Intent;
import android.telephony.SmsManager;
import com.inari.sms.SmsAutoResponderApp;
import com.inari.sms.ai.AiClient;
import com.inari.sms.detection.DndHelper;
import com.inari.sms.detection.DrivingHelper;
import com.inari.sms.util.DeferredManager;
import com.inari.sms.util.WhitelistManager;
import com.inari.sms.util.crypto.EncryptedPrefs;

public class ReplyOrchestratorService extends IntentService {
    public ReplyOrchestratorService() { super("ReplyOrchestrator"); }

    @Override protected void onHandleIntent(Intent i) {
        String sender = i.getStringExtra("sender");
        String body = i.getStringExtra("body");
        long threadId = i.getLongExtra("threadId", 0);

        EncryptedPrefs prefs = SmsAutoResponderApp.get().getPrefs();
        if (!prefs.getBoolean("core_deferred_mode", true)) return;

        WhitelistManager wm = new WhitelistManager();
        if (wm.isWhitelisted(sender)) return;

        DrivingHelper dh = new DrivingHelper(this);
        DndHelper dnd = new DndHelper(this);
        boolean shouldReply = false;
        if (dh.isActive()) shouldReply = true;
        else if (dnd.isActive()) shouldReply = true;
        else {
            DeferredManager dm = new DeferredManager();
            if (dm.isDeferred(threadId, sender)) shouldReply = true;
        }
        if (!shouldReply) return;

        try {
            AiClient ai = new AiClient(this);
            String reply = ai.generateReply(sender, body);
            SmsManager sms = SmsManager.getDefault();
            sms.sendTextMessage(sender, null, reply, null, null);
        } catch (Exception e) { /* log */ }
    }
}


