package com.studytrack.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studytrack.app.domain.model.DayPlan
import com.studytrack.app.domain.model.TaskItem
import com.studytrack.app.ui.theme.CompletedGreen
import com.studytrack.app.ui.theme.ProgressBlue
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val headerDateFormat = DateTimeFormatter.ofPattern("EEE, d MMM")

@Composable
fun DaySection(
    dayPlan: DayPlan,
    onTaskToggle: (TaskItem, Boolean) -> Unit,
    onTaskLongClick: (TaskItem) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = true
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    val isToday = dayPlan.date == LocalDate.now()
    val isDone = dayPlan.completedTasks == dayPlan.totalTasks && dayPlan.totalTasks > 0
    val accentColor = if (isDone) CompletedGreen else ProgressBlue

    Column(modifier = modifier.fillMaxWidth()) {
        // Day header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dayPlan.dayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isToday) accentColor else MaterialTheme.colorScheme.onSurface
                    )
                    if (isToday) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = accentColor.copy(alpha = 0.15f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "TODAY",
                                style = MaterialTheme.typography.labelMedium,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = dayPlan.date.format(headerDateFormat),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "${dayPlan.completedTasks}/${dayPlan.totalTasks}",
                style = MaterialTheme.typography.labelLarge,
                color = accentColor
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column {
                if (dayPlan.tasks.isEmpty()) {
                    Text(
                        text = "No tasks for this day",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
                    )
                } else {
                    dayPlan.tasks.forEach { task ->
                        TaskItemCard(
                            task = task,
                            onToggle = { completed -> onTaskToggle(task, completed) },
                            onLongClick = { onTaskLongClick(task) },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
    }
}
