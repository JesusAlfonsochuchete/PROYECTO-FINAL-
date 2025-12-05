package com.example.notesapp.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.notesapp.database.NoteEntity
import com.example.notesapp.ui.components.TopBar
import com.example.notesapp.viewmodel.NoteViewModel
import com.example.notesapp.R
import androidx.compose.ui.res.stringResource

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.toMutableStateList
import com.example.notesapp.database.MultimediaEntity
import com.example.notesapp.database.MultimediaType
import com.example.notesapp.ui.components.MultimediaItem

import java.util.Calendar
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import android.media.MediaRecorder
import androidx.compose.runtime.DisposableEffect

import androidx.compose.material3.MaterialTheme

/**
 * CreateEditScreen: Pantalla para crear una nueva nota o editar una existente.
 *
 * Maneja la entrada de texto, selección de prioridad, fechas y archivos multimedia.
 * También gestiona los permisos de cámara y micrófono.
 */
@Composable
fun CreateEditScreen(
    viewModel: NoteViewModel,
    noteId: Long?,
    onNavigateBack: () -> Unit,
    isDarkTheme: Boolean,
    onThemeChange: () -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isTask by remember { mutableStateOf(false) }
    var dueDate by remember { mutableStateOf<Long?>(null) }
    var priority by remember { mutableStateOf(1) } // Default Medium

    val multimediaItems = remember { mutableStateListOf<MultimediaEntity>() }
    
    var currentPhotoPath by remember { mutableStateOf("") }
    var showAudioDialog by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    val audioRecorder = remember { AudioRecorder(context) }
    
    DisposableEffect(Unit) {
        onDispose {
            audioRecorder.stopRecording()
        }
    }

    var showPermissionSettingsButton by remember { mutableStateOf(false) }

    // rememberLauncherForActivityResult: Registra un callback para obtener resultados de otras actividades.
    // En este caso, para obtener la foto tomada por la cámara.
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            multimediaItems.add(
                MultimediaEntity(
                    noteId = 0,
                    uri = currentPhotoPath,
                    type = MultimediaType.IMAGE,
                    description = ""
                )
            )
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showPermissionSettingsButton = false
        } else {
            showPermissionSettingsButton = true
        }
    }
    
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showAudioDialog = true
            showPermissionSettingsButton = false
        } else {
            showPermissionSettingsButton = true
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
            try {
                context.contentResolver.takePersistableUriPermission(uri, flag)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val type = context.contentResolver.getType(uri)
            val multimediaType = when {
                type?.startsWith("image/") == true -> MultimediaType.IMAGE
                type?.startsWith("video/") == true -> MultimediaType.VIDEO
                type?.startsWith("audio/") == true -> MultimediaType.AUDIO
                else -> MultimediaType.FILE
            }

            multimediaItems.add(
                MultimediaEntity(
                    noteId = 0,
                    uri = uri.toString(),
                    type = multimediaType,
                    description = ""
                )
            )
        }
    }

    // Observamos el StateFlow 'currentReminders' del ViewModel.
    // 'collectAsState()' convierte el flujo reactivo en un Estado de Compose.
    // Esto significa que cada vez que la lista cambie en el ViewModel, la UI se recompondrá automáticamente.
    val currentReminders by viewModel.currentReminders.collectAsState()
    var showReminderDialog by remember { mutableStateOf(false) }

    // LaunchedEffect se ejecuta cuando la composición entra en escena o cuando 'noteId' cambia.
    // Es el lugar correcto para efectos secundarios como cargar datos iniciales.
    LaunchedEffect(noteId) {
        if (noteId != null && noteId != -1L) {
            val noteWithDetails = viewModel.getNoteById(noteId)
            noteWithDetails?.let {
                title = it.note.title
                description = it.note.description
                isTask = it.note.isTask
                dueDate = it.note.dueDate
                priority = it.note.priority
                multimediaItems.clear()
                multimediaItems.addAll(it.multimedia)
                // Cargamos los recordatorios existentes en el estado temporal del ViewModel.
                // Esto permite editarlos en memoria sin afectar la BD hasta que se guarde.
                viewModel.loadReminders(it.reminders)
            }
        } else {
            // Si es una nota nueva, limpiamos el estado temporal.
            viewModel.loadReminders(emptyList())
        }
    }

    Scaffold(
        topBar = {
            TopBar(
                title = if (noteId == null || noteId == -1L) stringResource(R.string.new_note) else stringResource(R.string.edit_note),
                onBackClick = onNavigateBack,
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            androidx.compose.material3.OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.title)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            androidx.compose.material3.OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.description)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            // Selector de Prioridad (RadioButtons):
            // Permite al usuario elegir entre Baja (0), Media (1) o Alta (2).
            Text(stringResource(R.string.priority), style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Opción: Baja
                RadioButton(
                    selected = priority == 0, // Se marca si la prioridad actual es 0
                    onClick = { priority = 0 } // Al hacer clic, actualizamos el estado a 0
                )
                Text(stringResource(R.string.low), modifier = Modifier.padding(end = 8.dp))
                
                // Opción: Media
                RadioButton(
                    selected = priority == 1,
                    onClick = { priority = 1 }
                )
                Text(stringResource(R.string.medium), modifier = Modifier.padding(end = 8.dp))
                
                // Opción: Alta
                RadioButton(
                    selected = priority == 2,
                    onClick = { priority = 2 }
                )
                Text(stringResource(R.string.high))
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isTask, onCheckedChange = { isTask = it })
                Text(stringResource(R.string.is_task))
            }
            if (isTask) {
                Button(onClick = { showReminderDialog = true }) {
                    Text(text = stringResource(R.string.manage_reminders, currentReminders.size))
                }
                
                // Display list of reminders with delete option
                currentReminders.forEach { reminder ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = " - ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(reminder.reminderTime))}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                            IconButton(onClick = { viewModel.removeTemporaryReminder(reminder) }) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete_reminder),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(stringResource(R.string.multimedia), style = MaterialTheme.typography.titleMedium)
            LazyRow {
                items(multimediaItems) { item ->
                    MultimediaItem(
                        multimedia = item,
                        modifier = Modifier.padding(end = 8.dp),
                        // onDeleteClick: Callback que se ejecuta al pulsar el icono de borrar en un item multimedia.
                        onDeleteClick = {
                            // 1. Borramos el item de la base de datos usando el ViewModel.
                            viewModel.deleteMultimedia(item)
                            // 2. Lo eliminamos de la lista local 'multimediaItems' para que desaparezca de la UI inmediatamente.
                            multimediaItems.remove(item)
                        }
                    )
                }
            }

            IconButton(onClick = { launcher.launch(arrayOf("*/*")) }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_multimedia))
            }
            // Botón de Cámara:
            IconButton(onClick = {
                val permission = Manifest.permission.CAMERA
                // 1. Verificamos si tenemos permiso de cámara.
                if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                    // 2. Si hay permiso, creamos un archivo temporal para la foto.
                    val uri = createImageFile(context) { path ->
                        currentPhotoPath = path
                    }
                    // 3. Lanzamos la cámara del sistema pasándole la URI donde guardar la foto.
                    if (uri != null) {
                        cameraLauncher.launch(uri)
                    }
                } else {
                    // 4. Si no hay permiso, lo solicitamos al usuario.
                    permissionLauncher.launch(permission)
                }
                }
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = stringResource(R.string.take_photo))
            }
            // Botón de Micrófono:
            IconButton(onClick = {
                 val permission = Manifest.permission.RECORD_AUDIO
                 // 1. Verificamos permiso de grabación de audio.
                 if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                     // 2. Si hay permiso, mostramos el diálogo de grabación.
                     showAudioDialog = true
                 } else {
                     // 3. Si no, solicitamos el permiso.
                     audioPermissionLauncher.launch(permission)
                 }
                }
            ) {
                Icon(Icons.Default.Mic, contentDescription = stringResource(R.string.record_audio))
            }
            
            if (showPermissionSettingsButton) {
                Button(onClick = { 
                    val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    context.startActivity(intent)
                }) {
                    Text(stringResource(R.string.open_settings))
                }
            }

            if (showAudioDialog) {
                AlertDialog(
                    onDismissRequest = { 
                        if (isRecording) {
                            audioRecorder.stopRecording()
                            isRecording = false
                        }
                        showAudioDialog = false 
                    },
                    title = { Text(stringResource(R.string.record_audio)) },
                    text = {
                        Column {
                            Text(if (isRecording) stringResource(R.string.recording) else stringResource(R.string.press_to_start))
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (isRecording) {
                                val file = audioRecorder.stopRecording()
                                isRecording = false
                                if (file != null) {
                                    multimediaItems.add(
                                        MultimediaEntity(
                                            noteId = 0,
                                            uri = "file://" + file.absolutePath,
                                            type = MultimediaType.AUDIO,
                                            description = ""
                                        )
                                    )
                                }
                                showAudioDialog = false
                            } else {
                                val file = File.createTempFile("audio_", ".m4a", context.cacheDir)
                                if (audioRecorder.startRecording(file)) {
                                    isRecording = true
                                } else {
                                    // Handle error, maybe show a toast or snackbar
                                    isRecording = false
                                }
                            }
                        }) {
                            Text(if (isRecording) stringResource(R.string.stop_and_save) else stringResource(R.string.start))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            if (isRecording) {
                                audioRecorder.stopRecording()
                                isRecording = false
                            }
                            showAudioDialog = false
                            showAudioDialog = false
                        }) {
                            Text(stringResource(R.string.cancel))
                        }
                    }
                )
            }

            if (showReminderDialog) {

                showDateTimePicker(context) { time ->
                    viewModel.addTemporaryReminder(
                        com.example.notesapp.database.ReminderEntity(
                            noteId = 0, // Will be set on save
                            reminderTime = time,
                            title = title,
                            message = description
                        )
                    )
                    showReminderDialog = false
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val note = NoteEntity(
                        id = if (noteId == null || noteId == -1L) 0 else noteId,
                        title = title,
                        description = description,
                        isTask = isTask,
                        dueDate = dueDate,
                        priority = priority
                    )
                    
                    viewModel.saveNote(note) { savedId ->
                        // Multimedia handling
                        multimediaItems.forEach { item ->
                            if (item.id == 0L) {
                                viewModel.insertMultimedia(item.copy(noteId = savedId))
                            }
                        }
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.save))
            }
        }
    }
}

fun showDateTimePicker(context: Context, onDateTimeSelected: (Long) -> Unit) {
    val calendar = Calendar.getInstance()
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            TimePickerDialog(
                context,
                { _, hourOfDay, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                    onDateTimeSelected(calendar.timeInMillis)
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}

/**
 * createImageFile: Crea un archivo temporal para guardar la foto tomada por la cámara.
 *
 * Utiliza FileProvider para compartir el archivo de forma segura con la aplicación de cámara.
 * Intenta usar el almacenamiento externo primero, y si falla, usa la caché interna (fallback).
 */
fun createImageFile(context: Context, onPathReady: (String) -> Unit): Uri? {
    val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    // Try external files dir first, fallback to cache dir (internal) which is always available
    val storageDir: File? = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.cacheDir
    
    return try {
        // Ensure directory exists
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs()
        }
        
        val file = File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )
        onPathReady("file://" + file.absolutePath)
        FileProvider.getUriForFile(
            context,
            "com.example.notesapp.fileprovider",
            file
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

/**
 * AudioRecorder: Clase auxiliar para manejar la grabación de audio.
 *
 * Utiliza MediaRecorder para grabar audio del micrófono y guardarlo en un archivo.
 * Maneja las diferencias entre versiones de Android (S+ vs anteriores).
 */
class AudioRecorder(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null

    fun startRecording(outputFile: File): Boolean {
        this.outputFile = outputFile
        mediaRecorder = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(128000)
            setAudioSamplingRate(44100)
            setOutputFile(outputFile.absolutePath)
            try {
                prepare()
                start()
            } catch (e: Exception) {
                e.printStackTrace()
                return false
            }
        }
        return true
    }

    fun stopRecording(): File? {
        return try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
            mediaRecorder = null
            outputFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            mediaRecorder?.release()
            mediaRecorder = null
        }
    }
}
