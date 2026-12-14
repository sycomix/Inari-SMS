package com.inari.sms.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.inari.sms.data.entity.DeferredEntry;

@Dao
public interface DeferredDao {
    @Insert
    long insert(DeferredEntry e);

    @Query("SELECT * FROM deferred_entries WHERE threadId = :threadId LIMIT 1")
    DeferredEntry findByThread(long threadId);

    @Query("SELECT * FROM deferred_entries WHERE number = :number LIMIT 1")
    DeferredEntry findByNumber(String number);

    @Query("DELETE FROM deferred_entries WHERE id = :id")
    void deleteById(long id);
}


