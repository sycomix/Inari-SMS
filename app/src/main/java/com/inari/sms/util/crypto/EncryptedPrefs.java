package com.inari.sms.util.crypto;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class EncryptedPrefs {
    private final SharedPreferences prefs;
    public EncryptedPrefs(Context ctx) {
        SharedPreferences tempPrefs;
        try {
            MasterKey masterKey = new MasterKey.Builder(ctx, MasterKey.DEFAULT_MASTER_KEY_ALIAS)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            tempPrefs = EncryptedSharedPreferences.create(ctx,
                    "sms_autoresponder_prefs",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (Exception e) {
            // fallback to plain
            tempPrefs = ctx.getSharedPreferences("sms_autoresponder_prefs", Context.MODE_PRIVATE);
        }
        this.prefs = tempPrefs;
    }
    public String getString(String key, String def) { return prefs.getString(key, def); }
    public void putString(String key, String val) { prefs.edit().putString(key, val).apply(); }
    public boolean getBoolean(String key, boolean def) { return prefs.getBoolean(key, def); }
    public void putBoolean(String key, boolean val) { prefs.edit().putBoolean(key, val).apply(); }
}
