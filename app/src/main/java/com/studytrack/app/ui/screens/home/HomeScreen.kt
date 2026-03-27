package com.studytrack.app.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.studytrack.app.ui.components.DaySection
import com.studytrack.app.ui.components.ProgressCard
import com.studytrack.app.ui.navigation.Screen
import java.time.format.DateTimeFormatter

private val weekTitleFormat = DateTimeFormatter.ofPattern("d MMM")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var addTaskTitle by remember { mutableStateOf("") }
    var addTaskNotes by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val plan = uiState.weekPlan
                    if (plan != null) {
                        val end = plan.weekStartDate.plusDays(6)
                        Text("${plan.weekStartDate.format(weekTitleFormat)} – ${end.format(weekTitleFormat)}")
                    } else {
                        Text("This Week")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                if (uiState.weekPlan != null) {
                    SmallFloatingActionButton(
                        onClick = {
                            val plan = uiState.weekPlan!!
                            val firstDay = plan.days.firstOrNull()
                            if (firstDay != null) {
                                viewModel.showAddTaskDialog(firstDay.id, plan.id)
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add task")
                    }
                    Spacer(Modifier.height(8.dp))
                }
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.Paste.route) }
                ) {
                    Icon(Icons.Filled.ContentPaste, contentDescription = "Paste weekly plan")
                }
            }
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            }

            uiState.weekPlan == null -> {
                EmptyWeekState(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    onPastePlan = { navController.navigate(Screen.Paste.route) }
                )
            }

            else -> {
                val plan = uiState.weekPlan!!
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    item {
                        ProgressCard(
                            title = "Weekly Progress",
                            completed = plan.completedTasks,
                            total = plan.totalTasks,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    items(plan.days, key = { it.id }) { day ->
                        DaySection(
                            dayPlan = day,
                            onTaskToggle = { task, completed -> viewModel.toggleTask(task, completed) },
                            onTaskLongClick = { task -> viewModel.showTaskOptions(task) },
                            initiallyExpanded = true
                        )
                    }
                }
            }
        }
    }

    // Task options bottom sheet
    uiState.taskDialogTask?.let { task ->
        TaskOptionsDialog(
            task = task,
            onDismiss = { viewModel.dismissTaskOptions() },
            onDelete = { viewModel.deleteTask(task) },
            onToggle = { viewModel.toggleTask(task, !task.isCompleted) }
        )
    }

    // Add task dialog
    if (uiState.showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.dismissAddTaskDialog()
                addTaskTitle = ""
                addTaskNotes = ""
            },
            title = { Text("Add Task") },
            text = {
                Column {
                    OutlinedTextField(
                        value = addTaskTitle,
                        onValueChange = { addTaskTitle = it },
                        label = { Text("Task title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = addTaskNotes,
                        onValueChange = { addTaskNotes = it },
                        label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (addTaskTitle.isNotBlank()) {
                            viewModel.addTask(addTaskTitle.trim(), addTaskNotes.trim())
                            addTaskTitle = ""
                            addTaskNotes = ""
                        }
                    },
                    enabled = addTaskTitle.isNotBlank()
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.dismissAddTaskDialog()
                    addTaskTitle = ""
                    addTaskNotes = ""
                }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun EmptyWeekState(
    modifier: Modifier = Modifier,
    onPastePlan: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No plan this week",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Paste your weekly plan to get started",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onPastePlan) {
            Icon(Icons.Filled.ContentPaste, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Paste Weekly Plan")
        }
    }
}

@Composable
private fun TaskOptionsDialog(
    task: com.studytrack.app.domain.model.TaskItem,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onToggle: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(task.title, maxLines = 2) },
        text = {
            Column {
                TextButton(
                    onClick = { onToggle(); onDismiss() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (task.isCompleted) "Mark as incomplete" else "Mark as complete")
                }
                TextButton(
                    onClick = { onDelete() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete task")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
