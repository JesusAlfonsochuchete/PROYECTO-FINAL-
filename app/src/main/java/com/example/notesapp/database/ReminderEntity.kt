package com.example.notesapp.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * ReminderEntity: Representa la tabla 'reminders' en la base de datos.
 *
 * Almacena los recordatorios individuales asociados a una nota.
 * Permite tener múltiples alarmas para una sola nota.
 *
 * @Entity:
 * - foreignKeys: Relación con NoteEntity (CASCADE delete).
 * - indices: Índice en 'noteId' para consultas rápidas.
 */
@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["noteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["noteId"])]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val reminderId: Long = 0,
    val noteId: Long,
    val reminderTime: Long, // Timestamp for the alarm
    val title: String,
    val message: String,
    val isFired: Boolean = false
)
