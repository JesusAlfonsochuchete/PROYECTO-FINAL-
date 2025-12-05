package com.example.notesapp.repository

import com.example.notesapp.model.NoteWithDetails
import com.example.notesapp.database.*
import kotlinx.coroutines.flow.Flow

/**
 * NoteRepository: Repositorio que actúa como intermediario entre la Base de Datos y el ViewModel.
 *
 * Su función es abstraer el origen de los datos. El ViewModel no necesita saber si los datos vienen
 * de Room, de una API o de un archivo; solo le pide datos al repositorio.
 */
class NoteRepository(private val noteDao: NoteDao) {

    // --- CÓMO SE MUESTRAN LOS DATOS ---
    // Usamos 'Flow' para observar los datos.
    // Un Flow es como una tubería: cuando la base de datos cambia (se inserta/borra algo),
    // Room envía automáticamente la nueva lista de notas a través de este Flow hasta la UI.
    val allNotes: Flow<List<NoteWithDetails>> = noteDao.getAllNotes()
    val allTasks: Flow<List<NoteWithDetails>> = noteDao.getAllTasks()

    fun searchNotes(query: String): Flow<List<NoteWithDetails>> {
        return noteDao.searchNotes(query)
    }

    suspend fun getNoteById(id: Long): NoteWithDetails? {
        return noteDao.getNoteById(id)
    }

    // --- CÓMO SE GUARDAN LOS DATOS ---
    // Usamos funciones 'suspend' (suspendidas) para operaciones de escritura.
    // Estas operaciones pueden tardar un poco, por lo que se ejecutan en segundo plano (Corrutinas)
    // para no congelar la pantalla de la aplicación.
    suspend fun insertNote(note: NoteEntity): Long {
        return noteDao.insertNote(note)
    }

    suspend fun updateNote(note: NoteEntity) {
        noteDao.updateNote(note)
    }

    suspend fun deleteNote(note: NoteEntity) {
        noteDao.deleteNote(note)
    }

    suspend fun insertMultimedia(multimedia: MultimediaEntity) {
        noteDao.insertMultimedia(multimedia)
    }

    suspend fun deleteMultimedia(multimedia: MultimediaEntity) {
        noteDao.deleteMultimedia(multimedia)
    }

    suspend fun insertReminder(reminder: ReminderEntity): Long {
        return noteDao.insertReminder(reminder)
    }

    suspend fun insertReminders(reminders: List<ReminderEntity>) {
        noteDao.insertReminders(reminders)
    }

    suspend fun deleteReminder(reminder: ReminderEntity) {
        noteDao.deleteReminder(reminder)
    }

    suspend fun deleteRemindersByNoteId(noteId: Long) {
        noteDao.deleteRemindersByNoteId(noteId)
    }

    suspend fun getAllReminders(): List<ReminderEntity> {
        return noteDao.getAllReminders()
    }
}
