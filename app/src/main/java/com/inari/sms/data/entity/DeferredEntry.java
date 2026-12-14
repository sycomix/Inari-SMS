package com.inari.sms.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "deferred_entries")
public class DeferredEntry {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long threadId;
    public String number;
    public int type; // 0 thread, 1 contact

    public DeferredEntry(long threadId, String number, int type) {
        this.threadId = threadId;
        this.number = number;
        this.type = type;
    }
}


