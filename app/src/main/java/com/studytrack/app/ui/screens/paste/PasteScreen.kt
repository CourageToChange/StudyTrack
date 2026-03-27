package com.studytrack.app.ui.screens.paste

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.studytrack.app.domain.model.ParsedDay
import java.time.format.DateTimeFormatter

private val dayDateFormat = DateTimeFormatter.ofPattern("EEE d MMM")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasteScreen(
    navController: NavController,
    viewModel: PasteViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val inputText by viewModel.inputText.collectAsState()

    LaunchedEffect(state) {
        if (state is PasteState.Saved) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (state) {
                            is PasteState.Preview -> "Review & Edit"
                            else -> "Paste Weekly Plan"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        when (state) {
                            is PasteState.Preview -> viewModel.backToEdit()
                            else -> navController.popBackStack()
                        }
                    }) {
                        Icon(
                            imageVector = if (state is PasteState.Preview)
                                Icons.Filled.ArrowBack else Icons.Filled.Close,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        when (val s = state) {
            is PasteState.Idle, is PasteState.Error, is PasteState.Parsing -> {
                InputView(
                    inputText = inputText,
                    onTextChange = { viewModel.onInputChange(it) },
                    onParse = { viewModel.parse() },
                    isLoading = s is PasteState.Parsing,
                    error = (s as? PasteState.Error)?.message,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is PasteState.Preview -> {
                PreviewView(
                    parsed = s.parsed,
                    onUpdateTask = { di, ti, text -> viewModel.updateParsedTaskTitle(di, ti, text) },
                    onRemoveTask = { di, ti -> viewModel.removeTask(di, ti) },
                    onAddTask = { di, title -> viewModel.addTaskToDay(di, title) },
                    onSave = { viewModel.save() },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is PasteState.Saving -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(16.dp))
                        Text("Saving your plan…")
                    }
                }
            }

            is PasteState.Saved -> {
                // Navigation handled via LaunchedEffect
                Box(Modifier.fillMaxSize().padding(innerPadding))
            }
        }
    }
}

@Composable
private fun InputView(
    inputText: String,
    onTextChange: (String) -> Unit,
    onParse: () -> Unit,
    isLoading: Boolean,
    error: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Paste your weekly plan below",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Works with ChatGPT and Claude plans. Day names are auto-detected.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = inputText,
            onValueChange = onTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            placeholder = {
                Text(
                    "Friday\n- Pick AAT Level 2 provider\n- Study bookkeeping basics\n\nSaturday\n- Update CV\n- Save 10 jobs",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge,
            isError = error != null
        )

        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onParse,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && inputText.isNotBlank()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(8.dp))
            }
            Text("Convert to Checklist")
        }
    }
}

@Composable
private fun PreviewView(
    parsed: com.studytrack.app.domain.model.ParsedWeekPlan,
    onUpdateTask: (Int, Int, String) -> Unit,
    onRemoveTask: (Int, Int) -> Unit,
    onAddTask: (Int, String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalTasks = parsed.days.sumOf { it.tasks.size }

    Column(modifier = modifier.fillMaxSize()) {
        // Summary row
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${parsed.days.size} days · $totalTasks tasks",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Long-press a task to edit or remove it",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = onSave) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            parsed.days.forEachIndexed { dayIndex, day ->
                item(key = "header_$dayIndex") {
                    DayPreviewHeader(day = day)
                }
                itemsIndexed(
                    items = day.tasks,
                    key = { taskIndex, _ -> "task_${dayIndex}_${taskIndex}" }
                ) { taskIndex, task ->
                    EditableTaskRow(
                        title = task,
                        onRemove = { onRemoveTask(dayIndex, taskIndex) }
                    )
                }
                item(key = "add_$dayIndex") {
                    AddInlineTaskRow(onAdd = { title -> onAddTask(dayIndex, title) })
                }
            }
        }
    }
}

@Composable
private fun DayPreviewHeader(day: ParsedDay) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = day.dayName, style = MaterialTheme.typography.titleMedium)
            Text(
                text = day.date.format(dayDateFormat),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "${day.tasks.size} tasks",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
}

@Composable
private fun EditableTaskRow(title: String, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.DragHandle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Filled.Close,
                contentDescription = "Remove task",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun AddInlineTaskRow(onAdd: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    var showField by remember { mutableStateOf(false) }

    if (showField) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Add a task…") },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = {
                if (text.isNotBlank()) {
                    onAdd(text)
                    text = ""
                    showField = false
                }
            }) { Text("Add") }
            TextButton(onClick = { showField = false; text = "" }) { Text("Cancel") }
        }
    } else {
        TextButton(
            onClick = { showField = true },
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add task", style = MaterialTheme.typography.labelLarge)
        }
    }
    Spacer(Modifier.height(4.dp))
}
