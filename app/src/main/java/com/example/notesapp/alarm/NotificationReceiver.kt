package com.example.notesapp.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.notesapp.R

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        try {
            val noteId = intent.getLongExtra("noteId", -1)
            val title = intent.getStringExtra("title") ?: "Task Reminder"
            val message = intent.getStringExtra("message") ?: "You have a task due!"

            android.widget.Toast.makeText(context, "Alarm Received! $title", android.widget.Toast.LENGTH_LONG).show()

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    "task_channel",
                    "Task Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                )
                notificationManager.createNotificationChannel(channel)
            }

            // Intent para cuando el usuario toca la notificación.
            // Apunta a MainActivity, que es el punto de entrada de la UI.
            val tapIntent = Intent(context, com.example.notesapp.MainActivity::class.java).apply {
                // FLAG_ACTIVITY_CLEAR_TASK y NEW_TASK aseguran que si la app ya estaba abierta,
                // se limpie la pila de actividades para empezar "fresco" desde la nota.
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                
                // Pasamos el ID de la nota como un "extra".
                // MainActivity leerá este ID para saber a qué pantalla navegar.
                putExtra("noteId", noteId)
            }
            val pendingIntent = android.app.PendingIntent.getActivity(
                context,
                noteId.toInt(),
                tapIntent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, "task_channel")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            notificationManager.notify(noteId.toInt(), notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
