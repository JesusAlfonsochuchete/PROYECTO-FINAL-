package com.example.notesapp.model

import androidx.room.Embedded
import androidx.room.Relation
import com.example.notesapp.database.MultimediaEntity
import com.example.notesapp.database.NoteEntity
import com.example.notesapp.database.ReminderEntity

data class NoteWithDetails(
    @Embedded val note: NoteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "noteId"
    )
    val multimedia: List<MultimediaEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "noteId"
    )
    val reminders: List<ReminderEntity>
)
