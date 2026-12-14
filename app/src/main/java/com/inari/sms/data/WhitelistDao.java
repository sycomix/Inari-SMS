package com.inari.sms.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.inari.sms.data.entity.WhitelistEntry;

@Dao
public interface WhitelistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(WhitelistEntry e);

    @Query("SELECT * FROM whitelist_entries WHERE normalizedNumber = :number LIMIT 1")
    WhitelistEntry findByNumber(String number);

    @Query("DELETE FROM whitelist_entries WHERE normalizedNumber = :number")
    void deleteByNumber(String number);
}


