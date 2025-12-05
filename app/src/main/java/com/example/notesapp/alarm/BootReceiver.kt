package com.example.notesapp.alarm

import com.example.notesapp.database.ReminderEntity
import com.example.notesapp.repository.NoteRepository
import com.example.notesapp.database.AppDatabase
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
                val pendingResult = goAsync()
                
                // Use ApplicationContext to avoid leaking the Receiver context
                val appContext = context.applicationContext
                
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val database = AppDatabase.getDatabase(appContext)
                        val repository = NoteRepository(database.noteDao())
                        val alarmScheduler = AlarmScheduler(appContext)

                        // Recuperamos TODOS los recordatorios de la base de datos.
                        val reminders: List<ReminderEntity> = repository.getAllReminders()
                        
                        // Filtramos solo los recordatorios que aún no han ocurrido (futuro).
                        val futureReminders: List<ReminderEntity> = reminders.filter { it.reminderTime > System.currentTimeMillis() }
                        
                        if (futureReminders.isNotEmpty()) {
                            // Reprogramamos las alarmas en lote.
                            // AlarmScheduler.schedule espera List<ReminderEntity>, así que pasamos la lista filtrada.
                            alarmScheduler.schedule(futureReminders)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
