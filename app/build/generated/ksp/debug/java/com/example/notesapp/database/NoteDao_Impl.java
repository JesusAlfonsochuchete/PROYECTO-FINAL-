package com.example.notesapp.database;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.notesapp.model.NoteWithDetails;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class NoteDao_Impl implements NoteDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<NoteEntity> __insertionAdapterOfNoteEntity;

  private final EntityInsertionAdapter<MultimediaEntity> __insertionAdapterOfMultimediaEntity;

  private final Converters __converters = new Converters();

  private final EntityInsertionAdapter<ReminderEntity> __insertionAdapterOfReminderEntity;

  private final EntityDeletionOrUpdateAdapter<NoteEntity> __deletionAdapterOfNoteEntity;

  private final EntityDeletionOrUpdateAdapter<MultimediaEntity> __deletionAdapterOfMultimediaEntity;

  private final EntityDeletionOrUpdateAdapter<ReminderEntity> __deletionAdapterOfReminderEntity;

  private final EntityDeletionOrUpdateAdapter<NoteEntity> __updateAdapterOfNoteEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteMultimediaByNoteId;

  private final SharedSQLiteStatement __preparedStmtOfDeleteRemindersByNoteId;

  public NoteDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfNoteEntity = new EntityInsertionAdapter<NoteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `notes` (`id`,`title`,`description`,`isTask`,`dueDate`,`isCompleted`,`priority`,`creationDate`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final NoteEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getDescription());
        final int _tmp = entity.isTask() ? 1 : 0;
        statement.bindLong(4, _tmp);
        if (entity.getDueDate() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getDueDate());
        }
        final int _tmp_1 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(6, _tmp_1);
        statement.bindLong(7, entity.getPriority());
        statement.bindLong(8, entity.getCreationDate());
      }
    };
    this.__insertionAdapterOfMultimediaEntity = new EntityInsertionAdapter<MultimediaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `multimedia` (`id`,`noteId`,`uri`,`type`,`description`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MultimediaEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getNoteId());
        statement.bindString(3, entity.getUri());
        final String _tmp = __converters.fromMultimediaType(entity.getType());
        statement.bindString(4, _tmp);
        statement.bindString(5, entity.getDescription());
      }
    };
    this.__insertionAdapterOfReminderEntity = new EntityInsertionAdapter<ReminderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `reminders` (`reminderId`,`noteId`,`reminderTime`,`title`,`message`,`isFired`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReminderEntity entity) {
        statement.bindLong(1, entity.getReminderId());
        statement.bindLong(2, entity.getNoteId());
        statement.bindLong(3, entity.getReminderTime());
        statement.bindString(4, entity.getTitle());
        statement.bindString(5, entity.getMessage());
        final int _tmp = entity.isFired() ? 1 : 0;
        statement.bindLong(6, _tmp);
      }
    };
    this.__deletionAdapterOfNoteEntity = new EntityDeletionOrUpdateAdapter<NoteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `notes` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final NoteEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__deletionAdapterOfMultimediaEntity = new EntityDeletionOrUpdateAdapter<MultimediaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `multimedia` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MultimediaEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__deletionAdapterOfReminderEntity = new EntityDeletionOrUpdateAdapter<ReminderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `reminders` WHERE `reminderId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReminderEntity entity) {
        statement.bindLong(1, entity.getReminderId());
      }
    };
    this.__updateAdapterOfNoteEntity = new EntityDeletionOrUpdateAdapter<NoteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `notes` SET `id` = ?,`title` = ?,`description` = ?,`isTask` = ?,`dueDate` = ?,`isCompleted` = ?,`priority` = ?,`creationDate` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final NoteEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getDescription());
        final int _tmp = entity.isTask() ? 1 : 0;
        statement.bindLong(4, _tmp);
        if (entity.getDueDate() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getDueDate());
        }
        final int _tmp_1 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(6, _tmp_1);
        statement.bindLong(7, entity.getPriority());
        statement.bindLong(8, entity.getCreationDate());
        statement.bindLong(9, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteMultimediaByNoteId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM multimedia WHERE noteId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteRemindersByNoteId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM reminders WHERE noteId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertNote(final NoteEntity note, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfNoteEntity.insertAndReturnId(note);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertMultimedia(final MultimediaEntity multimedia,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfMultimediaEntity.insert(multimedia);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertReminder(final ReminderEntity reminder,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfReminderEntity.insertAndReturnId(reminder);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertReminders(final List<ReminderEntity> reminders,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfReminderEntity.insert(reminders);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteNote(final NoteEntity note, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfNoteEntity.handle(note);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteMultimedia(final MultimediaEntity multimedia,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfMultimediaEntity.handle(multimedia);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteReminder(final ReminderEntity reminder,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfReminderEntity.handle(reminder);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateNote(final NoteEntity note, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfNoteEntity.handle(note);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteMultimediaByNoteId(final long noteId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteMultimediaByNoteId.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, noteId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteMultimediaByNoteId.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteRemindersByNoteId(final long noteId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteRemindersByNoteId.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, noteId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteRemindersByNoteId.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<NoteWithDetails>> getAllNotes() {
    final String _sql = "SELECT * FROM notes ORDER BY creationDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"multimedia", "reminders",
        "notes"}, new Callable<List<NoteWithDetails>>() {
      @Override
      @NonNull
      public List<NoteWithDetails> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
            final int _cursorIndexOfIsTask = CursorUtil.getColumnIndexOrThrow(_cursor, "isTask");
            final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
            final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
            final int _cursorIndexOfCreationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "creationDate");
            final LongSparseArray<ArrayList<MultimediaEntity>> _collectionMultimedia = new LongSparseArray<ArrayList<MultimediaEntity>>();
            final LongSparseArray<ArrayList<ReminderEntity>> _collectionReminders = new LongSparseArray<ArrayList<ReminderEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionMultimedia.containsKey(_tmpKey)) {
                _collectionMultimedia.put(_tmpKey, new ArrayList<MultimediaEntity>());
              }
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionReminders.containsKey(_tmpKey_1)) {
                _collectionReminders.put(_tmpKey_1, new ArrayList<ReminderEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipmultimediaAscomExampleNotesappDatabaseMultimediaEntity(_collectionMultimedia);
            __fetchRelationshipremindersAscomExampleNotesappDatabaseReminderEntity(_collectionReminders);
            final List<NoteWithDetails> _result = new ArrayList<NoteWithDetails>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final NoteWithDetails _item;
              final NoteEntity _tmpNote;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpDescription;
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
              final boolean _tmpIsTask;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsTask);
              _tmpIsTask = _tmp != 0;
              final Long _tmpDueDate;
              if (_cursor.isNull(_cursorIndexOfDueDate)) {
                _tmpDueDate = null;
              } else {
                _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
              }
              final boolean _tmpIsCompleted;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
              _tmpIsCompleted = _tmp_1 != 0;
              final int _tmpPriority;
              _tmpPriority = _cursor.getInt(_cursorIndexOfPriority);
              final long _tmpCreationDate;
              _tmpCreationDate = _cursor.getLong(_cursorIndexOfCreationDate);
              _tmpNote = new NoteEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpIsTask,_tmpDueDate,_tmpIsCompleted,_tmpPriority,_tmpCreationDate);
              final ArrayList<MultimediaEntity> _tmpMultimediaCollection;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfId);
              _tmpMultimediaCollection = _collectionMultimedia.get(_tmpKey_2);
              final ArrayList<ReminderEntity> _tmpRemindersCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpRemindersCollection = _collectionReminders.get(_tmpKey_3);
              _item = new NoteWithDetails(_tmpNote,_tmpMultimediaCollection,_tmpRemindersCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<NoteWithDetails>> getAllTasks() {
    final String _sql = "SELECT * FROM notes WHERE isTask = 1 ORDER BY dueDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"multimedia", "reminders",
        "notes"}, new Callable<List<NoteWithDetails>>() {
      @Override
      @NonNull
      public List<NoteWithDetails> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
            final int _cursorIndexOfIsTask = CursorUtil.getColumnIndexOrThrow(_cursor, "isTask");
            final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
            final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
            final int _cursorIndexOfCreationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "creationDate");
            final LongSparseArray<ArrayList<MultimediaEntity>> _collectionMultimedia = new LongSparseArray<ArrayList<MultimediaEntity>>();
            final LongSparseArray<ArrayList<ReminderEntity>> _collectionReminders = new LongSparseArray<ArrayList<ReminderEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionMultimedia.containsKey(_tmpKey)) {
                _collectionMultimedia.put(_tmpKey, new ArrayList<MultimediaEntity>());
              }
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionReminders.containsKey(_tmpKey_1)) {
                _collectionReminders.put(_tmpKey_1, new ArrayList<ReminderEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipmultimediaAscomExampleNotesappDatabaseMultimediaEntity(_collectionMultimedia);
            __fetchRelationshipremindersAscomExampleNotesappDatabaseReminderEntity(_collectionReminders);
            final List<NoteWithDetails> _result = new ArrayList<NoteWithDetails>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final NoteWithDetails _item;
              final NoteEntity _tmpNote;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpDescription;
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
              final boolean _tmpIsTask;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsTask);
              _tmpIsTask = _tmp != 0;
              final Long _tmpDueDate;
              if (_cursor.isNull(_cursorIndexOfDueDate)) {
                _tmpDueDate = null;
              } else {
                _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
              }
              final boolean _tmpIsCompleted;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
              _tmpIsCompleted = _tmp_1 != 0;
              final int _tmpPriority;
              _tmpPriority = _cursor.getInt(_cursorIndexOfPriority);
              final long _tmpCreationDate;
              _tmpCreationDate = _cursor.getLong(_cursorIndexOfCreationDate);
              _tmpNote = new NoteEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpIsTask,_tmpDueDate,_tmpIsCompleted,_tmpPriority,_tmpCreationDate);
              final ArrayList<MultimediaEntity> _tmpMultimediaCollection;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfId);
              _tmpMultimediaCollection = _collectionMultimedia.get(_tmpKey_2);
              final ArrayList<ReminderEntity> _tmpRemindersCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpRemindersCollection = _collectionReminders.get(_tmpKey_3);
              _item = new NoteWithDetails(_tmpNote,_tmpMultimediaCollection,_tmpRemindersCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getNoteById(final long noteId,
      final Continuation<? super NoteWithDetails> $completion) {
    final String _sql = "SELECT * FROM notes WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, noteId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<NoteWithDetails>() {
      @Override
      @Nullable
      public NoteWithDetails call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
            final int _cursorIndexOfIsTask = CursorUtil.getColumnIndexOrThrow(_cursor, "isTask");
            final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
            final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
            final int _cursorIndexOfCreationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "creationDate");
            final LongSparseArray<ArrayList<MultimediaEntity>> _collectionMultimedia = new LongSparseArray<ArrayList<MultimediaEntity>>();
            final LongSparseArray<ArrayList<ReminderEntity>> _collectionReminders = new LongSparseArray<ArrayList<ReminderEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionMultimedia.containsKey(_tmpKey)) {
                _collectionMultimedia.put(_tmpKey, new ArrayList<MultimediaEntity>());
              }
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionReminders.containsKey(_tmpKey_1)) {
                _collectionReminders.put(_tmpKey_1, new ArrayList<ReminderEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipmultimediaAscomExampleNotesappDatabaseMultimediaEntity(_collectionMultimedia);
            __fetchRelationshipremindersAscomExampleNotesappDatabaseReminderEntity(_collectionReminders);
            final NoteWithDetails _result;
            if (_cursor.moveToFirst()) {
              final NoteEntity _tmpNote;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpDescription;
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
              final boolean _tmpIsTask;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsTask);
              _tmpIsTask = _tmp != 0;
              final Long _tmpDueDate;
              if (_cursor.isNull(_cursorIndexOfDueDate)) {
                _tmpDueDate = null;
              } else {
                _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
              }
              final boolean _tmpIsCompleted;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
              _tmpIsCompleted = _tmp_1 != 0;
              final int _tmpPriority;
              _tmpPriority = _cursor.getInt(_cursorIndexOfPriority);
              final long _tmpCreationDate;
              _tmpCreationDate = _cursor.getLong(_cursorIndexOfCreationDate);
              _tmpNote = new NoteEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpIsTask,_tmpDueDate,_tmpIsCompleted,_tmpPriority,_tmpCreationDate);
              final ArrayList<MultimediaEntity> _tmpMultimediaCollection;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfId);
              _tmpMultimediaCollection = _collectionMultimedia.get(_tmpKey_2);
              final ArrayList<ReminderEntity> _tmpRemindersCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpRemindersCollection = _collectionReminders.get(_tmpKey_3);
              _result = new NoteWithDetails(_tmpNote,_tmpMultimediaCollection,_tmpRemindersCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<NoteWithDetails>> searchNotes(final String query) {
    final String _sql = "SELECT * FROM notes WHERE title LIKE '%' || ? || '%' OR description LIKE '%' || ? || '%' ORDER BY creationDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"multimedia", "reminders",
        "notes"}, new Callable<List<NoteWithDetails>>() {
      @Override
      @NonNull
      public List<NoteWithDetails> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
            final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
            final int _cursorIndexOfIsTask = CursorUtil.getColumnIndexOrThrow(_cursor, "isTask");
            final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
            final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
            final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
            final int _cursorIndexOfCreationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "creationDate");
            final LongSparseArray<ArrayList<MultimediaEntity>> _collectionMultimedia = new LongSparseArray<ArrayList<MultimediaEntity>>();
            final LongSparseArray<ArrayList<ReminderEntity>> _collectionReminders = new LongSparseArray<ArrayList<ReminderEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionMultimedia.containsKey(_tmpKey)) {
                _collectionMultimedia.put(_tmpKey, new ArrayList<MultimediaEntity>());
              }
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionReminders.containsKey(_tmpKey_1)) {
                _collectionReminders.put(_tmpKey_1, new ArrayList<ReminderEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipmultimediaAscomExampleNotesappDatabaseMultimediaEntity(_collectionMultimedia);
            __fetchRelationshipremindersAscomExampleNotesappDatabaseReminderEntity(_collectionReminders);
            final List<NoteWithDetails> _result = new ArrayList<NoteWithDetails>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final NoteWithDetails _item;
              final NoteEntity _tmpNote;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpTitle;
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
              final String _tmpDescription;
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
              final boolean _tmpIsTask;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsTask);
              _tmpIsTask = _tmp != 0;
              final Long _tmpDueDate;
              if (_cursor.isNull(_cursorIndexOfDueDate)) {
                _tmpDueDate = null;
              } else {
                _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
              }
              final boolean _tmpIsCompleted;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompleted);
              _tmpIsCompleted = _tmp_1 != 0;
              final int _tmpPriority;
              _tmpPriority = _cursor.getInt(_cursorIndexOfPriority);
              final long _tmpCreationDate;
              _tmpCreationDate = _cursor.getLong(_cursorIndexOfCreationDate);
              _tmpNote = new NoteEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpIsTask,_tmpDueDate,_tmpIsCompleted,_tmpPriority,_tmpCreationDate);
              final ArrayList<MultimediaEntity> _tmpMultimediaCollection;
              final long _tmpKey_2;
              _tmpKey_2 = _cursor.getLong(_cursorIndexOfId);
              _tmpMultimediaCollection = _collectionMultimedia.get(_tmpKey_2);
              final ArrayList<ReminderEntity> _tmpRemindersCollection;
              final long _tmpKey_3;
              _tmpKey_3 = _cursor.getLong(_cursorIndexOfId);
              _tmpRemindersCollection = _collectionReminders.get(_tmpKey_3);
              _item = new NoteWithDetails(_tmpNote,_tmpMultimediaCollection,_tmpRemindersCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllReminders(final Continuation<? super List<ReminderEntity>> $completion) {
    final String _sql = "SELECT * FROM reminders";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ReminderEntity>>() {
      @Override
      @NonNull
      public List<ReminderEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfReminderId = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderId");
          final int _cursorIndexOfNoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "noteId");
          final int _cursorIndexOfReminderTime = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderTime");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "message");
          final int _cursorIndexOfIsFired = CursorUtil.getColumnIndexOrThrow(_cursor, "isFired");
          final List<ReminderEntity> _result = new ArrayList<ReminderEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ReminderEntity _item;
            final long _tmpReminderId;
            _tmpReminderId = _cursor.getLong(_cursorIndexOfReminderId);
            final long _tmpNoteId;
            _tmpNoteId = _cursor.getLong(_cursorIndexOfNoteId);
            final long _tmpReminderTime;
            _tmpReminderTime = _cursor.getLong(_cursorIndexOfReminderTime);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpMessage;
            _tmpMessage = _cursor.getString(_cursorIndexOfMessage);
            final boolean _tmpIsFired;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFired);
            _tmpIsFired = _tmp != 0;
            _item = new ReminderEntity(_tmpReminderId,_tmpNoteId,_tmpReminderTime,_tmpTitle,_tmpMessage,_tmpIsFired);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private void __fetchRelationshipmultimediaAscomExampleNotesappDatabaseMultimediaEntity(
      @NonNull final LongSparseArray<ArrayList<MultimediaEntity>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipmultimediaAscomExampleNotesappDatabaseMultimediaEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`noteId`,`uri`,`type`,`description` FROM `multimedia` WHERE `noteId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "noteId");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfNoteId = 1;
      final int _cursorIndexOfUri = 2;
      final int _cursorIndexOfType = 3;
      final int _cursorIndexOfDescription = 4;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<MultimediaEntity> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final MultimediaEntity _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final long _tmpNoteId;
          _tmpNoteId = _cursor.getLong(_cursorIndexOfNoteId);
          final String _tmpUri;
          _tmpUri = _cursor.getString(_cursorIndexOfUri);
          final MultimediaType _tmpType;
          final String _tmp;
          _tmp = _cursor.getString(_cursorIndexOfType);
          _tmpType = __converters.toMultimediaType(_tmp);
          final String _tmpDescription;
          _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
          _item_1 = new MultimediaEntity(_tmpId,_tmpNoteId,_tmpUri,_tmpType,_tmpDescription);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }

  private void __fetchRelationshipremindersAscomExampleNotesappDatabaseReminderEntity(
      @NonNull final LongSparseArray<ArrayList<ReminderEntity>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipremindersAscomExampleNotesappDatabaseReminderEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `reminderId`,`noteId`,`reminderTime`,`title`,`message`,`isFired` FROM `reminders` WHERE `noteId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "noteId");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfReminderId = 0;
      final int _cursorIndexOfNoteId = 1;
      final int _cursorIndexOfReminderTime = 2;
      final int _cursorIndexOfTitle = 3;
      final int _cursorIndexOfMessage = 4;
      final int _cursorIndexOfIsFired = 5;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<ReminderEntity> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final ReminderEntity _item_1;
          final long _tmpReminderId;
          _tmpReminderId = _cursor.getLong(_cursorIndexOfReminderId);
          final long _tmpNoteId;
          _tmpNoteId = _cursor.getLong(_cursorIndexOfNoteId);
          final long _tmpReminderTime;
          _tmpReminderTime = _cursor.getLong(_cursorIndexOfReminderTime);
          final String _tmpTitle;
          _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
          final String _tmpMessage;
          _tmpMessage = _cursor.getString(_cursorIndexOfMessage);
          final boolean _tmpIsFired;
          final int _tmp;
          _tmp = _cursor.getInt(_cursorIndexOfIsFired);
          _tmpIsFired = _tmp != 0;
          _item_1 = new ReminderEntity(_tmpReminderId,_tmpNoteId,_tmpReminderTime,_tmpTitle,_tmpMessage,_tmpIsFired);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
