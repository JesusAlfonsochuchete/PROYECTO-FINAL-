package com.example.notesapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.notesapp.database.AppDatabase
import com.example.notesapp.repository.NoteRepository
import com.example.notesapp.ui.screens.CreateEditScreen
import com.example.notesapp.ui.screens.HomeScreen
import com.example.notesapp.ui.screens.NoteDetailScreen
import com.example.notesapp.ui.theme.NotesAppTheme
import com.example.notesapp.viewmodel.NoteViewModel
import com.example.notesapp.viewmodel.NoteViewModelFactory

class MainActivity : AppCompatActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            android.widget.Toast.makeText(this, "Permission Granted", android.widget.Toast.LENGTH_SHORT).show()
        } else {
            android.widget.Toast.makeText(this, "Permission Denied", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            // Inicialización de la Base de Datos (Singleton).
            val database = AppDatabase.getDatabase(this)
            
            // Inicialización del Repositorio (Capa de Datos).
            val repository = NoteRepository(database.noteDao())
            
            // Inicialización del Scheduler de Alarmas (Capa de Servicio).
            val alarmScheduler = com.example.notesapp.alarm.AlarmScheduler(this)
            
            // Configuración del ViewModel con Factory.
            val viewModelFactory = NoteViewModelFactory(repository, alarmScheduler)
            val viewModel = ViewModelProvider(this, viewModelFactory)[NoteViewModel::class.java]

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != 
                    android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            
            createNotificationChannel()

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                try {
                    val alarmManager = getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
                    if (!alarmManager.canScheduleExactAlarms()) {
                        val intent = android.content.Intent(
                            android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            android.net.Uri.parse("package:$packageName")
                        )
                        startActivity(intent)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            setContent {
                // Estado del Tema:
                // 'isSystemInDarkTheme()' detecta la preferencia del sistema al inicio.
                // 'remember { mutableStateOf(...) }' mantiene el estado del tema mientras la app corre.
                val systemDarkTheme = isSystemInDarkTheme()
                var isDarkTheme by remember { mutableStateOf(systemDarkTheme) }

                // NotesAppTheme: Aplica los colores y estilos a toda la aplicación.
                // Le pasamos 'isDarkTheme' para que sepa qué paleta de colores usar.
                NotesAppTheme(darkTheme = isDarkTheme) {
                    NotesAppNavigation(
                        viewModel = viewModel,
                        isDarkTheme = isDarkTheme,
                        // onThemeChange: Esta lambda se pasa a las pantallas hijas.
                        // Cuando el Switch se activa, esta función se ejecuta e invierte el valor (!isDarkTheme).
                        onThemeChange = { isDarkTheme = !isDarkTheme }
                    )
                }
            }
        } catch (e: Throwable) {
            e.printStackTrace()

            setContent {
                androidx.compose.material3.MaterialTheme {
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        androidx.compose.material3.Text("An error occurred: ${e.message}")
                    }
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val name = "Task Reminders"
            val descriptionText = "Channel for task reminders"
            val importance = android.app.NotificationManager.IMPORTANCE_HIGH
            val channel = android.app.NotificationChannel("task_channel", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: android.app.NotificationManager =
                getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}

@Composable
fun NotesAppNavigation(
    viewModel: NoteViewModel,
    isDarkTheme: Boolean,
    onThemeChange: () -> Unit
) {
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? android.app.Activity
    
    // LaunchedEffect(Unit): Se ejecuta una sola vez cuando este Composable entra en pantalla.
    // Aquí verificamos si la Activity fue lanzada por una notificación.
    LaunchedEffect(Unit) {
        val intent = activity?.intent
        // Intentamos obtener el "noteId" que pusimos en el NotificationReceiver.
        val noteId = intent?.getLongExtra("noteId", -1L) ?: -1L
        
        if (noteId != -1L) {
            // Si existe un ID válido, navegamos directamente a la pantalla de detalle.
            navController.navigate("detail/$noteId")
            // Limpiamos el extra para evitar que al rotar la pantalla se vuelva a navegar.
            intent?.removeExtra("noteId")
        }
    }

    NavHost(navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel,
                onNoteClick = { noteId -> navController.navigate("detail/$noteId") },
                onAddNoteClick = { navController.navigate("create_edit/-1") },
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange,
                onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) }
            )
        }
        composable(
            "detail/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: -1L
            NoteDetailScreen(
                viewModel = viewModel,
                noteId = noteId,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate("create_edit/$id") },
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange,
                onDeleteClick = { note -> viewModel.deleteNote(note) }
            )
        }
        composable(
            "create_edit/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: -1L
            CreateEditScreen(
                viewModel = viewModel,
                noteId = noteId,
                onNavigateBack = { navController.popBackStack() },
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange
            )
        }
    }
}
