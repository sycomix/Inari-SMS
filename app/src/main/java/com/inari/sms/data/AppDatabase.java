package com.inari.sms.data;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import com.inari.sms.data.entity.DeferredEntry;
import com.inari.sms.data.entity.WhitelistEntry;

@Database(entities = {WhitelistEntry.class, DeferredEntry.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract WhitelistDao whitelistDao();
    public abstract DeferredDao deferredDao();
}


