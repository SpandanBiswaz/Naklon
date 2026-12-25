package com.spandan.naklon.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spandan.naklon.AppContainer
import com.spandan.naklon.data.local.Note
import com.spandan.naklon.ui.components.MarkdownLatexPreview
import com.spandan.naklon.ui.theme.NaklonBackground
import com.spandan.naklon.ui.theme.NaklonBorder
import com.spandan.naklon.ui.theme.NaklonSurface
import com.spandan.naklon.ui.theme.NaklonTextMuted
import com.spandan.naklon.ui.theme.NaklonTextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    noteId: String,
    container: AppContainer,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var note by remember { mutableStateOf<Note?>(null) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isPinned by remember { mutableStateOf(false) }
    var isPreviewMode by remember { mutableStateOf(false) }

    LaunchedEffect(noteId) {
        val loaded = container.database.noteDao().getById(noteId)
        note = loaded
        if (loaded != null) {
            title = loaded.title
            content = loaded.content
            isPinned = loaded.isPinned
        }
    }

    // Auto-save debounce to Room local DB
    LaunchedEffect(title, content, isPinned) {
        val current = note ?: return@LaunchedEffect
        delay(350)
        val updated = current.copy(
            title = title,
            content = content,
            isPinned = isPinned,
            updatedAt = System.currentTimeMillis()
        )
        container.database.noteDao().upsert(updated)
        note = updated
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                container.attachmentStore.importAndCompressImage(uri).onSuccess { file ->
                    content = if (content.isBlank()) {
                        "![attachment](assets/${file.name})"
                    } else {
                        "$content\n\n![attachment](assets/${file.name})"
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = NaklonBackground,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = NaklonTextPrimary
                        )
                    }
                },
                title = {
                    Text(
                        text = if (isPreviewMode) "Preview" else "Edit",
                        style = MaterialTheme.typography.titleMedium,
                        color = NaklonTextMuted
                    )
                },
                actions = {
                    IconButton(onClick = { isPreviewMode = !isPreviewMode }) {
                        Icon(
                            imageVector = if (isPreviewMode) Icons.Default.Edit else Icons.Default.Visibility,
                            contentDescription = "Toggle Markdown preview",
                            tint = NaklonTextPrimary
                        )
                    }
                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Pin note",
                            tint = if (isPinned) NaklonTextPrimary else NaklonTextMuted
                        )
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                container.database.noteDao().softDelete(noteId)
                                onBack()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete note",
                            tint = NaklonTextMuted
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NaklonBackground)
            )
        },
        bottomBar = {
            if (!isPreviewMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NaklonSurface)
                        .border(width = 1.dp, color = NaklonBorder)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = { content += "\n- [ ] " }) {
                        Icon(Icons.Default.CheckBox, contentDescription = "Insert checklist", tint = NaklonTextMuted)
                    }
                    IconButton(onClick = { content += "\n```kotlin\n\n```\n" }) {
                        Icon(Icons.Default.Code, contentDescription = "Insert code block", tint = NaklonTextMuted)
                    }
                    IconButton(onClick = { content += "\n$$\n\n$$\n" }) {
                        Icon(Icons.Default.Functions, contentDescription = "Insert LaTeX block", tint = NaklonTextMuted)
                    }
                    IconButton(onClick = { imagePicker.launch("image/*") }) {
                        Icon(Icons.Default.AttachFile, contentDescription = "Attach compressed WebP image", tint = NaklonTextMuted)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NaklonBackground)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                enabled = !isPreviewMode,
                textStyle = MaterialTheme.typography.headlineSmall.copy(color = NaklonTextPrimary),
                cursorBrush = SolidColor(NaklonTextPrimary),
                decorationBox = { inner ->
                    if (title.isEmpty()) {
                        Text(
                            text = "Note title",
                            style = MaterialTheme.typography.headlineSmall,
                            color = NaklonTextMuted
                        )
                    }
                    inner()
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = NaklonBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            if (isPreviewMode) {
                MarkdownLatexPreview(
                    markdown = content,
                    onToggleChecklist = { lineIndex, checked ->
                        val lines = content.lines().toMutableList()
                        val line = lines.getOrNull(lineIndex) ?: return@MarkdownLatexPreview
                        lines[lineIndex] = if (checked) {
                            line.replaceFirst("- [ ] ", "- [x] ")
                        } else {
                            line.replaceFirst(Regex("- \\[[xX]\\] "), "- [ ] ")
                        }
                        content = lines.joinToString("\n")
                    }
                )
            } else {
                BasicTextField(
                    value = content,
                    onValueChange = { content = it },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        color = NaklonTextPrimary
                    ),
                    cursorBrush = SolidColor(NaklonTextPrimary),
                    decorationBox = { inner ->
                        if (content.isEmpty()) {
                            Text(
                                text = "Write Markdown or LaTeX (\$E = mc^2\$)…",
                                style = MaterialTheme.typography.bodyLarge,
                                color = NaklonTextMuted
                            )
                        }
                        inner()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(520.dp)
                )
            }
        }
    }
}
