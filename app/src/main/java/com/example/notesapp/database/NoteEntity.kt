package com.example.notesapp.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * NoteEntity: Representa la tabla 'notes' en la base de datos.
 *
 * Cada instancia de esta clase corresponde a una fila en la tabla.
 * Almacena la información principal de una nota o tarea.
 *
 * @Entity: Anotación que marca esta clase como una entidad de Room.
 * - tableName: Nombre de la tabla en SQLite (opcional, por defecto es el nombre de la clase).
 */
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val isTask: Boolean, // True if it's a task, False if it's a note
    val dueDate: Long? = null, // Timestamp for task due date
    val isCompleted: Boolean = false,
    val priority: Int = 1, // 0: Low, 1: Medium, 2: High
    val creationDate: Long = System.currentTimeMillis()
)
