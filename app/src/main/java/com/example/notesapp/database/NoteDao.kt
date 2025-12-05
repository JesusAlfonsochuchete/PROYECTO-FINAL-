package com.example.notesapp.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.notesapp.model.NoteWithDetails
import kotlinx.coroutines.flow.Flow

/**
 * NoteDao: Data Access Object (Objeto de Acceso a Datos) para la entidad NoteEntity y relacionadas.
 *
 * Esta interfaz define los métodos que Room utiliza para interactuar con la tabla 'notes', 'multimedia' y 'reminders'.
 * Contiene métodos para insertar, actualizar, eliminar y consultar datos.
 *
 * @Dao: Anotación que marca esta interfaz como un DAO de Room.
 */
@Dao
interface NoteDao {

    // --- Notes ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Transaction
    @Query("SELECT * FROM notes ORDER BY creationDate DESC")
    fun getAllNotes(): Flow<List<NoteWithDetails>>

    @Transaction
    @Query("SELECT * FROM notes WHERE isTask = 1 ORDER BY dueDate ASC")
    fun getAllTasks(): Flow<List<NoteWithDetails>>

    @Transaction
    @Query("SELECT * FROM notes WHERE id = :noteId")
    suspend fun getNoteById(noteId: Long): NoteWithDetails?

    @Transaction
    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY creationDate DESC")
    fun searchNotes(query: String): Flow<List<NoteWithDetails>>

    // --- Multimedia ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMultimedia(multimedia: MultimediaEntity)

    @Delete
    suspend fun deleteMultimedia(multimedia: MultimediaEntity)

    @Query("DELETE FROM multimedia WHERE noteId = :noteId")
    suspend fun deleteMultimediaByNoteId(noteId: Long)

    // --- Reminders ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<ReminderEntity>)

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE noteId = :noteId")
    suspend fun deleteRemindersByNoteId(noteId: Long)

    @Query("SELECT * FROM reminders")
    suspend fun     getAllReminders(): List<ReminderEntity>
}
