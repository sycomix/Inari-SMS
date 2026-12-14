package com.inari.sms.util;

import android.content.Context;
import com.inari.sms.SmsAutoResponderApp;
import com.inari.sms.data.entity.WhitelistEntry;
import java.util.regex.Pattern;

public class WhitelistManager {
    private static final Pattern NON_DIGIT = Pattern.compile("[^0-9+]");
    public static String normalize(String number) {
        if (number == null) return "";
        String n = NON_DIGIT.matcher(number).replaceAll("");
        if (!n.startsWith("+")) n = "+" + n;
        return n;
    }
    public boolean isWhitelisted(String number) {
        String norm = normalize(number);
        WhitelistEntry e = SmsAutoResponderApp.get().getDb().whitelistDao().findByNumber(norm);
        return e != null;
    }
    public void add(String number) {
        String norm = normalize(number);
        SmsAutoResponderApp.get().getDb().whitelistDao().insert(new WhitelistEntry(norm, null));
    }
    public void remove(String number) {
        SmsAutoResponderApp.get().getDb().whitelistDao().deleteByNumber(normalize(number));
    }
}


