package com.example.notesapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * AppDatabase: La clase principal de la base de datos Room.
 *
 * Esta clase abstracta sirve como el punto de acceso principal a la base de datos SQLite persistente de la aplicación.
 * Define la configuración de la base de datos y permite el acceso a los DAOs (Data Access Objects).
 *
 * @Database: Anotación que marca esta clase como una base de datos Room.
 * - entities: Lista de todas las entidades (tablas) que componen la base de datos.
 * - version: Número de versión de la base de datos. Debe incrementarse si se cambia el esquema.
 * - exportSchema: Si es true, exporta el esquema a un archivo JSON (útil para control de versiones).
 */
@Database(
    entities = [NoteEntity::class, MultimediaEntity::class, ReminderEntity::class],
    version = 6,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    // Método abstracto para obtener el DAO de notas. Room implementará esto automáticamente.
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "notes_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
