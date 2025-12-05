package com.example.notesapp.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.notesapp.database.ReminderEntity

class AlarmScheduler(context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val context = context.applicationContext

    // Función para programar múltiples recordatorios.
    // Recibe una lista de entidades de recordatorio.
    fun schedule(reminders: List<ReminderEntity>) {
        reminders.forEach { reminder ->
            // Creamos un Intent explícito que apunta a nuestro BroadcastReceiver (NotificationReceiver).
            // Este Intent llevará los datos necesarios para mostrar la notificación cuando suene la alarma.
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                putExtra("noteId", reminder.noteId)
                putExtra("title", reminder.title)
                putExtra("message", reminder.message)
            }

            // Feedback visual para confirmar que se programó (útil para depuración y confirmación al usuario)
            android.widget.Toast.makeText(context, "Alarma programada para: ${java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(reminder.reminderTime))}", android.widget.Toast.LENGTH_SHORT).show()

            // Creamos un PendingIntent único para cada recordatorio
            // Si usáramos un valor constante, cada nueva alarma sobrescribiría a la anterior.
            // Al usar el ID único de la BD, garantizamos que cada recordatorio sea independiente.
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reminder.reminderId.toInt(),
                intent,
                // FLAG_UPDATE_CURRENT: Si ya existe un PendingIntent con este ID, actualiza sus extras (datos).
                // FLAG_IMMUTABLE: Requerido por seguridad en Android 12+ (S).
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Programación de la alarma exacta.
            try {
                // STABILITY FIX: Use set() (inexact) by default to avoid SecurityExceptions on some devices.
                // This is less precise but guarantees the app won't crash due to missing exact alarm permissions.
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    reminder.reminderTime,
                    pendingIntent
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun cancel(reminder: ReminderEntity) {
        cancel(reminder.reminderId.toInt())
    }

    fun cancel(reminderId: Int) {
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
