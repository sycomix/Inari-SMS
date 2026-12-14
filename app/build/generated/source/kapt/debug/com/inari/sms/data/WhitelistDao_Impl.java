package com.inari.sms.data;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.inari.sms.data.entity.WhitelistEntry;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation"})
public final class WhitelistDao_Impl implements WhitelistDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<WhitelistEntry> __insertionAdapterOfWhitelistEntry;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByNumber;

  public WhitelistDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfWhitelistEntry = new EntityInsertionAdapter<WhitelistEntry>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `whitelist_entries` (`normalizedNumber`,`contactId`) VALUES (?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final WhitelistEntry entity) {
        if (entity.normalizedNumber == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.normalizedNumber);
        }
        if (entity.contactId == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.contactId);
        }
      }
    };
    this.__preparedStmtOfDeleteByNumber = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM whitelist_entries WHERE normalizedNumber = ?";
        return _query;
      }
    };
  }

  @Override
  public void insert(final WhitelistEntry e) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfWhitelistEntry.insert(e);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteByNumber(final String number) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByNumber.acquire();
    int _argIndex = 1;
    if (number == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, number);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteByNumber.release(_stmt);
    }
  }

  @Override
  public WhitelistEntry findByNumber(final String number) {
    final String _sql = "SELECT * FROM whitelist_entries WHERE normalizedNumber = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (number == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, number);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfNormalizedNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "normalizedNumber");
      final int _cursorIndexOfContactId = CursorUtil.getColumnIndexOrThrow(_cursor, "contactId");
      final WhitelistEntry _result;
      if (_cursor.moveToFirst()) {
        final String _tmpNormalizedNumber;
        if (_cursor.isNull(_cursorIndexOfNormalizedNumber)) {
          _tmpNormalizedNumber = null;
        } else {
          _tmpNormalizedNumber = _cursor.getString(_cursorIndexOfNormalizedNumber);
        }
        final String _tmpContactId;
        if (_cursor.isNull(_cursorIndexOfContactId)) {
          _tmpContactId = null;
        } else {
          _tmpContactId = _cursor.getString(_cursorIndexOfContactId);
        }
        _result = new WhitelistEntry(_tmpNormalizedNumber,_tmpContactId);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
