package com.example.notesapp.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * MultimediaEntity: Representa la tabla 'multimedia' en la base de datos.
 *
 * Almacena la información de los archivos adjuntos (imágenes, videos, audios).
 * Tiene una relación de clave foránea (ForeignKey) con NoteEntity, lo que significa que
 * cada elemento multimedia pertenece a una nota específica.
 *
 * @Entity:
 * - foreignKeys: Define la relación con NoteEntity. Si se borra la nota, se borran sus multimedia (CASCADE).
 * - indices: Crea un índice en 'noteId' para optimizar las consultas.
 */
@Entity(
    tableName = "multimedia",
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

data class MultimediaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val noteId: Long,
    val uri: String,
    val type: MultimediaType, // IMAGE, VIDEO, AUDIO
    val description: String = ""
)

enum class MultimediaType {
    IMAGE, VIDEO, AUDIO, FILE
}
