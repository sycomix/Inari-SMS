package com.inari.sms.util;

import com.inari.sms.SmsAutoResponderApp;
import com.inari.sms.data.entity.DeferredEntry;

public class DeferredManager {
    public boolean isDeferred(long threadId, String number) {
        DeferredEntry e1 = SmsAutoResponderApp.get().getDb().deferredDao().findByThread(threadId);
        if (e1 != null) return true;
        DeferredEntry e2 = SmsAutoResponderApp.get().getDb().deferredDao().findByNumber(WhitelistManager.normalize(number));
        return e2 != null;
    }
    public void addThread(long threadId) {
        SmsAutoResponderApp.get().getDb().deferredDao().insert(new DeferredEntry(threadId, "", 0));
    }
    public void addContact(String number) {
        SmsAutoResponderApp.get().getDb().deferredDao().insert(new DeferredEntry(0, WhitelistManager.normalize(number), 1));
    }
}


