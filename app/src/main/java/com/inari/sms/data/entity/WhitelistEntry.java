package com.inari.sms.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "whitelist_entries")
public class WhitelistEntry {
    @PrimaryKey
    @NonNull
    public String normalizedNumber;
    public String contactId;

    public WhitelistEntry(@NonNull String normalizedNumber, String contactId) {
        this.normalizedNumber = normalizedNumber;
        this.contactId = contactId;
    }
}
