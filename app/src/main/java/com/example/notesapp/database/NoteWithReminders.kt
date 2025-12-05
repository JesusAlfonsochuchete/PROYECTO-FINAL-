package com.example.notesapp.database

import androidx.room.Embedded
import androidx.room.Relation

/**
 * NoteWithReminders: Clase de relación (POJO) para consultas de 1 a N.
 *
 * Esta clase no es una tabla en la base de datos, sino un contenedor para el resultado
 * de una consulta que une una Nota con sus múltiples Recordatorios.
 *
 * @Embedded: Incrusta los campos de NoteEntity directamente en esta clase.
 * @Relation: Define cómo Room debe buscar los ReminderEntity relacionados (usando noteId).
 */
data class NoteWithReminders(
    @Embedded val note: NoteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "noteId"
    )
    val reminders: List<ReminderEntity>
)
