package com.example.notesapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.notesapp.database.MultimediaEntity
import com.example.notesapp.database.NoteEntity
import com.example.notesapp.repository.NoteRepository
import com.example.notesapp.database.ReminderEntity
import com.example.notesapp.model.NoteWithDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.notesapp.alarm.AlarmScheduler

class NoteViewModel(
    private val repository: NoteRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Combined flow for Notes and Tasks based on search query
    val allNotes: StateFlow<List<NoteWithDetails>> = _searchQuery
        .combine(repository.allNotes) { query, notes ->
            if (query.isBlank()) {
                notes
            } else {
                notes.filter {
                    it.note.title.contains(query, ignoreCase = true) ||
                            it.note.description.contains(query, ignoreCase = true)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTasks: StateFlow<List<NoteWithDetails>> = _searchQuery
        .combine(repository.allTasks) { query, tasks ->
            if (query.isBlank()) {
                tasks
            } else {
                tasks.filter {
                    it.note.title.contains(query, ignoreCase = true) ||
                            it.note.description.contains(query, ignoreCase = true)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Temporary state for reminders in the UI
    private val _currentReminders = MutableStateFlow<List<ReminderEntity>>(emptyList())
    val currentReminders: StateFlow<List<ReminderEntity>> = _currentReminders.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    // deleteNote: Elimina una nota y limpia todo lo asociado.
    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            // 1. Cancelar Alarmas:
            // Antes de borrar la nota de la BD, debemos cancelar las alarmas pendientes en el sistema Android.
            // Si no lo hacemos, la alarma sonará aunque la nota ya no exista.
            val noteWithDetails = repository.getNoteById(note.id)
            noteWithDetails?.reminders?.forEach { reminder ->
                try {
                    alarmScheduler.cancel(reminder)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            // 2. Borrar de BD:
            // Al borrar la nota, Room borrará automáticamente los recordatorios y multimedia
            // gracias a la configuración "onDelete = ForeignKey.CASCADE" en las entidades.
            repository.deleteNote(note)
        }
    }

    fun loadReminders(reminders: List<ReminderEntity>) {
        _currentReminders.value = reminders
    }

    fun addTemporaryReminder(reminder: ReminderEntity) {
        _currentReminders.value = _currentReminders.value + reminder
    }

    fun removeTemporaryReminder(reminder: ReminderEntity) {
        _currentReminders.value = _currentReminders.value - reminder
    }

    fun saveNote(note: NoteEntity, onResult: (Long) -> Unit) {
        viewModelScope.launch {
            // 1. Guardar/Actualizar la Nota:
            // Primero guardamos la nota para asegurarnos de tener un ID válido.
            val noteId = if (note.id == 0L) {
                repository.insertNote(note)
            } else {
                repository.updateNote(note)
                note.id
            }

            // 2. Limpieza de Recordatorios Antiguos:
            // Para simplificar la lógica de actualización, borramos TODOS los recordatorios
            // asociados a esta nota y luego insertamos los nuevos.
            repository.deleteRemindersByNoteId(noteId)
            
            // 3. Preparación de Nuevos Recordatorios:
            // Asignamos el ID de la nota a cada recordatorio de la lista temporal.
            val remindersToSave = _currentReminders.value.map { it.copy(noteId = noteId) }
            repository.insertReminders(remindersToSave)

            // 4. Filtrado y Reprogramación (Lógica de Negocio):
            // Recuperamos los recordatorios recién guardados (para obtener sus nuevos IDs autogenerados por Room).
            val savedReminders = repository.getAllReminders().filter { it.noteId == noteId }
            
            // Filtramos para obtener SOLO los recordatorios futuros.
            val futureReminders = savedReminders.filter { it.reminderTime > System.currentTimeMillis() }
            
            // Programamos las alarmas solo para los eventos futuros.
            // El AlarmScheduler se encarga de configurar el AlarmManager del sistema.
            try {
                alarmScheduler.schedule(futureReminders)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            onResult(noteId)
        }
    }

    fun insertMultimedia(multimedia: MultimediaEntity) {
        viewModelScope.launch {
            repository.insertMultimedia(multimedia)
        }
    }

    // deleteMultimedia: Elimina un archivo adjunto de la base de datos.
    // Se ejecuta en una corrutina (viewModelScope.launch) para no bloquear el hilo principal.
    fun deleteMultimedia(multimedia: MultimediaEntity) {
        viewModelScope.launch {
            // Llamamos al repositorio para que borre la entrada de la tabla 'multimedia'.
            // Nota: Por estabilidad, actualmente solo borramos la referencia en la BD,
            // no el archivo físico del almacenamiento (para evitar crashes si el archivo no existe).
            repository.deleteMultimedia(multimedia)
        }
    }

    suspend fun getNoteById(id: Long): NoteWithDetails? {
        return repository.getNoteById(id)
    }
}

class NoteViewModelFactory(
    private val repository: NoteRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NoteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NoteViewModel(repository, alarmScheduler) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
