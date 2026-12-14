package com.inari.sms.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile WhitelistDao _whitelistDao;

  private volatile DeferredDao _deferredDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `whitelist_entries` (`normalizedNumber` TEXT NOT NULL, `contactId` TEXT, PRIMARY KEY(`normalizedNumber`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `deferred_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `threadId` INTEGER NOT NULL, `number` TEXT, `type` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '7c296c6622dfa458b19dfe39c56a1a92')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `whitelist_entries`");
        db.execSQL("DROP TABLE IF EXISTS `deferred_entries`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsWhitelistEntries = new HashMap<String, TableInfo.Column>(2);
        _columnsWhitelistEntries.put("normalizedNumber", new TableInfo.Column("normalizedNumber", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWhitelistEntries.put("contactId", new TableInfo.Column("contactId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysWhitelistEntries = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesWhitelistEntries = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoWhitelistEntries = new TableInfo("whitelist_entries", _columnsWhitelistEntries, _foreignKeysWhitelistEntries, _indicesWhitelistEntries);
        final TableInfo _existingWhitelistEntries = TableInfo.read(db, "whitelist_entries");
        if (!_infoWhitelistEntries.equals(_existingWhitelistEntries)) {
          return new RoomOpenHelper.ValidationResult(false, "whitelist_entries(com.inari.sms.data.entity.WhitelistEntry).\n"
                  + " Expected:\n" + _infoWhitelistEntries + "\n"
                  + " Found:\n" + _existingWhitelistEntries);
        }
        final HashMap<String, TableInfo.Column> _columnsDeferredEntries = new HashMap<String, TableInfo.Column>(4);
        _columnsDeferredEntries.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeferredEntries.put("threadId", new TableInfo.Column("threadId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeferredEntries.put("number", new TableInfo.Column("number", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeferredEntries.put("type", new TableInfo.Column("type", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDeferredEntries = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDeferredEntries = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDeferredEntries = new TableInfo("deferred_entries", _columnsDeferredEntries, _foreignKeysDeferredEntries, _indicesDeferredEntries);
        final TableInfo _existingDeferredEntries = TableInfo.read(db, "deferred_entries");
        if (!_infoDeferredEntries.equals(_existingDeferredEntries)) {
          return new RoomOpenHelper.ValidationResult(false, "deferred_entries(com.inari.sms.data.entity.DeferredEntry).\n"
                  + " Expected:\n" + _infoDeferredEntries + "\n"
                  + " Found:\n" + _existingDeferredEntries);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "7c296c6622dfa458b19dfe39c56a1a92", "527a3ad1b47b9ed6e6ca7ac593d0d643");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "whitelist_entries","deferred_entries");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `whitelist_entries`");
      _db.execSQL("DELETE FROM `deferred_entries`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(WhitelistDao.class, WhitelistDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DeferredDao.class, DeferredDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public WhitelistDao whitelistDao() {
    if (_whitelistDao != null) {
      return _whitelistDao;
    } else {
      synchronized(this) {
        if(_whitelistDao == null) {
          _whitelistDao = new WhitelistDao_Impl(this);
        }
        return _whitelistDao;
      }
    }
  }

  @Override
  public DeferredDao deferredDao() {
    if (_deferredDao != null) {
      return _deferredDao;
    } else {
      synchronized(this) {
        if(_deferredDao == null) {
          _deferredDao = new DeferredDao_Impl(this);
        }
        return _deferredDao;
      }
    }
  }
}
