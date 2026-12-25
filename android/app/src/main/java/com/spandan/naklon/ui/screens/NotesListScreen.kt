package com.spandan.naklon.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.spandan.naklon.AppContainer
import com.spandan.naklon.data.local.Note
import com.spandan.naklon.data.local.NoteWithTags
import com.spandan.naklon.ui.theme.NaklonBackground
import com.spandan.naklon.ui.theme.NaklonBorder
import com.spandan.naklon.ui.theme.NaklonSurface
import com.spandan.naklon.ui.theme.NaklonSurfaceElevated
import com.spandan.naklon.ui.theme.NaklonTextMuted
import com.spandan.naklon.ui.theme.NaklonTextPrimary
import com.spandan.naklon.util.FuzzySearch
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListScreen(
    container: AppContainer,
    onOpenNote: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val notebooks by container.database.notebookDao().observeAll().collectAsState(initial = emptyList())
    val allNotes by container.database.noteDao().observeAllWithTags().collectAsState(initial = emptyList())

    var selectedNotebookId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredNotes = remember(allNotes, selectedNotebookId, searchQuery) {
        allNotes
            .filter { selectedNotebookId == null || it.note.notebookId == selectedNotebookId }
            .mapNotNull { item ->
                if (searchQuery.isBlank()) {
                    item to 1
                } else {
                    val best = maxOf(
                        FuzzySearch.score(searchQuery, item.note.title),
                        FuzzySearch.score(searchQuery, item.note.content),
                        item.tags.maxOfOrNull { FuzzySearch.score(searchQuery, it.name) } ?: 0
                    )
                    if (best > 0) item to best else null
                }
            }
            .sortedWith(
                compareByDescending<Pair<NoteWithTags, Int>> { it.first.note.isPinned }
                    .thenByDescending { if (searchQuery.isBlank()) it.first.note.updatedAt else it.second.toLong() }
            )
            .map { it.first }
    }

    val pinned = filteredNotes.filter { it.note.isPinned }
    val others = filteredNotes.filterNot { it.note.isPinned }

    Scaffold(
        containerColor = NaklonBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Naklon",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NaklonTextPrimary
                    )
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = NaklonTextMuted
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NaklonBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    scope.launch {
                        val newNote = Note(
                            title = "",
                            content = "",
                            notebookId = selectedNotebookId ?: notebooks.firstOrNull()?.id
                        )
                        container.database.noteDao().upsert(newNote)
                        onOpenNote(newNote.id)
                    }
                },
                containerColor = NaklonTextPrimary,
                contentColor = NaklonBackground,
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "New note")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NaklonBackground)
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Instant fuzzy search input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Fuzzy search notes, formulas, tags…", color = NaklonTextMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = NaklonTextMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(6.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = NaklonSurface,
                    unfocusedContainerColor = NaklonSurface,
                    focusedBorderColor = NaklonTextMuted,
                    unfocusedBorderColor = NaklonBorder,
                    focusedTextColor = NaklonTextPrimary,
                    unfocusedTextColor = NaklonTextPrimary,
                    cursorColor = NaklonTextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Subject notebook filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedNotebookId == null,
                    onClick = { selectedNotebookId = null },
                    label = { Text("All") },
                    shape = RoundedCornerShape(6.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = NaklonSurface,
                        selectedContainerColor = NaklonTextPrimary,
                        labelColor = NaklonTextMuted,
                        selectedLabelColor = NaklonBackground
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedNotebookId == null,
                        borderColor = NaklonBorder,
                        selectedBorderColor = NaklonTextPrimary
                    )
                )
                notebooks.forEach { notebook ->
                    val selected = selectedNotebookId == notebook.id
                    FilterChip(
                        selected = selected,
                        onClick = { selectedNotebookId = if (selected) null else notebook.id },
                        label = { Text(notebook.name) },
                        shape = RoundedCornerShape(6.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = NaklonSurface,
                            selectedContainerColor = NaklonTextPrimary,
                            labelColor = NaklonTextMuted,
                            selectedLabelColor = NaklonBackground
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = NaklonBorder,
                            selectedBorderColor = NaklonTextPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredNotes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) "No notes yet. Tap + to start writing." else "No matching notes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NaklonTextMuted
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    if (pinned.isNotEmpty()) {
                        item {
                            Text(
                                text = "PINNED",
                                style = MaterialTheme.typography.labelMedium,
                                color = NaklonTextMuted,
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                            )
                        }
                        items(pinned, key = { it.note.id }) { item ->
                            NoteCard(
                                item = item,
                                notebookName = notebooks.find { it.id == item.note.notebookId }?.name,
                                onClick = { onOpenNote(item.note.id) }
                            )
                        }
                    }

                    if (others.isNotEmpty()) {
                        if (pinned.isNotEmpty()) {
                            item {
                                Text(
                                    text = "NOTES",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NaklonTextMuted,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                                )
                            }
                        }
                        items(others, key = { it.note.id }) { item ->
                            NoteCard(
                                item = item,
                                notebookName = notebooks.find { it.id == item.note.notebookId }?.name,
                                onClick = { onOpenNote(item.note.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteCard(
    item: NoteWithTags,
    notebookName: String?,
    onClick: () -> Unit
) {
    val note = item.note
    val dateLabel = remember(note.updatedAt) {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(note.updatedAt))
    }

    Surface(
        color = NaklonSurface,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, NaklonBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = note.title.ifBlank { "Untitled note" },
                    style = MaterialTheme.typography.titleMedium,
                    color = NaklonTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (note.isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pinned",
                        tint = NaklonTextMuted,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(16.dp)
                    )
                }
            }

            if (note.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = note.content.replace("\n", " "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NaklonTextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (notebookName != null) {
                    Surface(
                        color = NaklonSurfaceElevated,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, NaklonBorder)
                    ) {
                        Text(
                            text = notebookName,
                            style = MaterialTheme.typography.labelMedium,
                            color = NaklonTextMuted,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = NaklonTextMuted
                )
            }
        }
    }
}
