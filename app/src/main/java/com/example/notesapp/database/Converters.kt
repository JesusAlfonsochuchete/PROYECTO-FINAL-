package com.example.notesapp.database

import androidx.room.TypeConverter

/**
 * Converters: Clase de utilidad para la conversión de tipos en Room.
 *
 * Room solo sabe guardar tipos primitivos (int, string, long, etc.).
 * Esta clase enseña a Room cómo guardar tipos complejos, como el Enum 'MultimediaType',
 * convirtiéndolos a String para guardar y viceversa al leer.
 *
 * @TypeConverter: Anota los métodos de conversión.
 */
class Converters {
    @TypeConverter
    fun fromMultimediaType(value: MultimediaType): String {
        return value.name
    }

    @TypeConverter
    fun toMultimediaType(value: String): MultimediaType {
        return MultimediaType.valueOf(value)
    }
}
