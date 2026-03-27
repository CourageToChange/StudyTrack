package com.studytrack.app.ui.screens.today

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.studytrack.app.ui.components.ProgressCard
import com.studytrack.app.ui.components.TaskItemCard
import com.studytrack.app.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    navController: NavController,
    viewModel: TodayViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val plan = uiState.dayPlan
    val allDone = plan != null && plan.completedTasks == plan.totalTasks && plan.totalTasks > 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.dateLabel.ifBlank { "Today" }) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                actions = {
                    if (plan != null && !allDone && plan.totalTasks > 0) {
                        IconButton(onClick = { viewModel.markAllComplete() }) {
                            Icon(Icons.Filled.DoneAll, contentDescription = "Mark all done")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            }

            plan == null -> {
                NoTodayPlanState(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    onAddPlan = { navController.navigate(Screen.Paste.route) }
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        ProgressCard(
                            title = "Today's Progress",
                            completed = plan.completedTasks,
                            total = plan.totalTasks,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    if (allDone) {
                        item {
                            AllDoneBanner(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                        }
                    }

                    items(plan.tasks, key = { it.id }) { task ->
                        TaskItemCard(
                            task = task,
                            onToggle = { completed -> viewModel.toggleTask(task, completed) },
                            onLongClick = {},
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NoTodayPlanState(modifier: Modifier = Modifier, onAddPlan: () -> Unit) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Nothing scheduled today",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Add a weekly plan to see your tasks here",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onAddPlan) { Text("Add Weekly Plan") }
    }
}

@Composable
private fun AllDoneBanner(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.DoneAll,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "All tasks complete! Great work today.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
