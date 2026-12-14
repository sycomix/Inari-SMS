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
import com.inari.sms.data.entity.DeferredEntry;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation"})
public final class DeferredDao_Impl implements DeferredDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DeferredEntry> __insertionAdapterOfDeferredEntry;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  public DeferredDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDeferredEntry = new EntityInsertionAdapter<DeferredEntry>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `deferred_entries` (`id`,`threadId`,`number`,`type`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final DeferredEntry entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.threadId);
        if (entity.number == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.number);
        }
        statement.bindLong(4, entity.type);
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM deferred_entries WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final DeferredEntry e) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfDeferredEntry.insertAndReturnId(e);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteById(final long id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteById.release(_stmt);
    }
  }

  @Override
  public DeferredEntry findByThread(final long threadId) {
    final String _sql = "SELECT * FROM deferred_entries WHERE threadId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, threadId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfThreadId = CursorUtil.getColumnIndexOrThrow(_cursor, "threadId");
      final int _cursorIndexOfNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "number");
      final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
      final DeferredEntry _result;
      if (_cursor.moveToFirst()) {
        final long _tmpThreadId;
        _tmpThreadId = _cursor.getLong(_cursorIndexOfThreadId);
        final String _tmpNumber;
        if (_cursor.isNull(_cursorIndexOfNumber)) {
          _tmpNumber = null;
        } else {
          _tmpNumber = _cursor.getString(_cursorIndexOfNumber);
        }
        final int _tmpType;
        _tmpType = _cursor.getInt(_cursorIndexOfType);
        _result = new DeferredEntry(_tmpThreadId,_tmpNumber,_tmpType);
        _result.id = _cursor.getLong(_cursorIndexOfId);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public DeferredEntry findByNumber(final String number) {
    final String _sql = "SELECT * FROM deferred_entries WHERE number = ? LIMIT 1";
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
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfThreadId = CursorUtil.getColumnIndexOrThrow(_cursor, "threadId");
      final int _cursorIndexOfNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "number");
      final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
      final DeferredEntry _result;
      if (_cursor.moveToFirst()) {
        final long _tmpThreadId;
        _tmpThreadId = _cursor.getLong(_cursorIndexOfThreadId);
        final String _tmpNumber;
        if (_cursor.isNull(_cursorIndexOfNumber)) {
          _tmpNumber = null;
        } else {
          _tmpNumber = _cursor.getString(_cursorIndexOfNumber);
        }
        final int _tmpType;
        _tmpType = _cursor.getInt(_cursorIndexOfType);
        _result = new DeferredEntry(_tmpThreadId,_tmpNumber,_tmpType);
        _result.id = _cursor.getLong(_cursorIndexOfId);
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
