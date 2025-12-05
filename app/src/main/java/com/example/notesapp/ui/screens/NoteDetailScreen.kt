package com.example.notesapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.notesapp.model.NoteWithDetails
import com.example.notesapp.ui.components.MultimediaItem
import com.example.notesapp.ui.components.TopBar
import com.example.notesapp.viewmodel.NoteViewModel
import androidx.compose.ui.res.stringResource
import com.example.notesapp.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * NoteDetailScreen: Pantalla de detalle de una nota.
 *
 * Muestra toda la información de una nota específica, incluyendo sus archivos adjuntos.
 * Permite editar o eliminar la nota.
 */
@Composable
fun NoteDetailScreen(
    viewModel: NoteViewModel,
    noteId: Long,
    onNavigateBack: () -> Unit,
    onEditClick: (Long) -> Unit,
    isDarkTheme: Boolean,
    onThemeChange: () -> Unit,
    onDeleteClick: (com.example.notesapp.database.NoteEntity) -> Unit
) {
    var noteWithDetails by remember { mutableStateOf<NoteWithDetails?>(null) }

    // LaunchedEffect: Efecto secundario que se ejecuta cuando se inicia la pantalla (o cambia noteId).
    // Se usa aquí para cargar los datos de la nota desde la base de datos de forma asíncrona.
    LaunchedEffect(noteId) {
        noteWithDetails = viewModel.getNoteById(noteId)
    }

    Scaffold(
        topBar = {
            TopBar(
                title = stringResource(R.string.note_details),
                onBackClick = onNavigateBack,
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange,
                actions = {
                    IconButton(onClick = { onEditClick(noteId) }) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = stringResource(R.string.edit))
                    }
                    IconButton(onClick = {
                        noteWithDetails?.note?.let {
                            onDeleteClick(it)
                            onNavigateBack()
                        }
                    }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = stringResource(R.string.delete))
                    }
                }
            )
        }
    ) { paddingValues ->
        noteWithDetails?.let { details ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = details.note.title,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = details.note.description,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                val priorityString = when (details.note.priority) {
                    0 -> stringResource(R.string.low)
                    1 -> stringResource(R.string.medium)
                    2 -> stringResource(R.string.high)
                    else -> stringResource(R.string.medium)
                }
                Text(
                    text = "${stringResource(R.string.priority)}: $priorityString",
                    style = MaterialTheme.typography.labelMedium
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                if (details.note.isTask && details.note.dueDate != null) {
                    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    Text(
                        text = stringResource(R.string.due_date, dateFormat.format(Date(details.note.dueDate))),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (details.multimedia.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.attachments),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow {
                        items(details.multimedia) { item ->
                            MultimediaItem(
                                multimedia = item,
                                modifier = Modifier.padding(end = 8.dp),
                                onDeleteClick = {
                                    viewModel.deleteMultimedia(item)
                                    noteWithDetails = noteWithDetails?.copy(
                                        multimedia = noteWithDetails!!.multimedia.filter { it.id != item.id }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
