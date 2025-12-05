package com.example.notesapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.notesapp.ui.components.NoteCard
import com.example.notesapp.ui.components.TopBar
import com.example.notesapp.viewmodel.NoteViewModel
import androidx.compose.ui.res.stringResource
import com.example.notesapp.R

/**
 * HomeScreen: Pantalla principal de la aplicación.
 *
 * Muestra la lista de notas y tareas. Permite navegar a los detalles, crear nuevas notas
 * y buscar entre las existentes.
 */
@Composable
fun HomeScreen(
    viewModel: NoteViewModel,
    onNoteClick: (Long) -> Unit,
    onAddNoteClick: () -> Unit,
    isDarkTheme: Boolean,
    onThemeChange: () -> Unit,
    onSearchQueryChanged: (String) -> Unit
) {
    // collectAsState: Convierte los flujos de datos (StateFlow) del ViewModel en estados de Compose.
    // Esto hace que la UI se actualice automáticamente cuando los datos cambian en la base de datos.
    val allNotes by viewModel.allNotes.collectAsState()
    val allTasks by viewModel.allTasks.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf(stringResource(R.string.notes), stringResource(R.string.tasks))

    Scaffold(
        topBar = { 
            TopBar(
                title = stringResource(R.string.app_name),
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange
            ) 
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddNoteClick) {
                Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.new_note))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { onSearchQueryChanged(it) },
                label = { Text(stringResource(R.string.search_notes)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )

            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                val items = if (selectedTabIndex == 0) allNotes else allTasks
                items(items) { noteWithDetails ->
                    NoteCard(
                        noteWithDetails = noteWithDetails,
                        onClick = { onNoteClick(noteWithDetails.note.id) },
                        onTaskCompleted = { viewModel.deleteNote(noteWithDetails.note) }
                    )
                }
            }
        }
    }
}
