package com.performex.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.components.PerformExCard
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow
import com.performex.app.data.Task
import com.performex.app.data.Comment
import com.performex.app.data.Subtask
import com.performex.app.ui.components.PriorityTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailsScreen(
    task: Task,
    onBack: () -> Unit,
    onStatusChange: (String) -> Unit,
    onSubtaskUpdate: (List<Subtask>) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Section
            item {
                TaskHeaderCard(task)
            }

            // Status Update
            item {
                StatusUpdateCard(currentStatus = task.status, onStatusChange = onStatusChange)
            }

            // Description
            item {
                PerformExCard {
                    Text("Description", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(task.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Subtasks
            item {
                SubtasksCard(
                    subtasks = task.subtasks,
                    onSubtasksUpdate = onSubtaskUpdate
                )
            }

            // AI Tip
            item {
                AITipCard()
            }

            // Attachments
            item {
                AttachmentsCard(task.attachments)
            }

            // Comments
            item {
                CommentsCard(task.comments)
            }


        }
    }
}

@Composable
fun TaskHeaderCard(task: Task) {
    PerformExCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PriorityTag(task.priority)
            Text(
                task.status,
                color = if (task.status == "Completed") SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(task.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Deadline: ${task.deadline}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusUpdateCard(currentStatus: String, onStatusChange: (String) -> Unit) {
    PerformExCard {
        Text("Update Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Pending", "In Progress", "Completed").forEach { status ->
                val isSelected = currentStatus == status
                FilterChip(
                    selected = isSelected,
                    onClick = { onStatusChange(status) },
                    label = { Text(status) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryBlue,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun SubtasksCard(subtasks: List<com.performex.app.data.Subtask>, onSubtasksUpdate: (List<com.performex.app.data.Subtask>) -> Unit) {
    PerformExCard {
        val completedCount = subtasks.count { it.isCompleted }
        val totalCount = subtasks.size
        val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Subtasks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("$completedCount/$totalCount Done", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = PrimaryBlue,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        if (subtasks.isEmpty()) {
            Text("No subtasks", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        } else {
            subtasks.forEach { subtask ->
                SubtaskItem(subtask, onCheckedChange = { isChecked ->
                    val updatedList = subtasks.map { if (it.id == subtask.id) it.copy(isCompleted = isChecked) else it }
                    onSubtasksUpdate(updatedList)
                })
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Add Subtask Input
        var newSubtaskTitle by remember { mutableStateOf("") }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newSubtaskTitle,
                onValueChange = { newSubtaskTitle = it },
                placeholder = { Text("Add new subtask...") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (newSubtaskTitle.isNotBlank()) {
                        val newSubtask = com.performex.app.data.Subtask(
                            id = java.util.UUID.randomUUID().toString(),
                            title = newSubtaskTitle,
                            isCompleted = false
                        )
                        onSubtasksUpdate(subtasks + newSubtask)
                        newSubtaskTitle = ""
                    }
                },
                colors = IconButtonDefaults.iconButtonColors(contentColor = PrimaryBlue)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    }
}

@Composable
fun SubtaskItem(subtask: com.performex.app.data.Subtask, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = subtask.isCompleted,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = PrimaryBlue)
        )
        Text(
            subtask.title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (subtask.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (subtask.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
        )
    }
}

@Composable
fun AITipCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("AI Tip", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onTertiaryContainer, fontWeight = FontWeight.Bold)
                Text(
                    "Based on similar tasks, this usually takes 2 hours. Try to block out time in the morning.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

@Composable
fun AttachmentsCard(attachments: List<String>) {
    PerformExCard {
        Text("Attachments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        if (attachments.isEmpty()) {
            Text("No attachments", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
        } else {
            attachments.forEach { file ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(file, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun CommentsCard(comments: List<Comment>) {
    PerformExCard {
        Text("Comments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        if (comments.isEmpty()) {
            Text("No comments yet", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
        } else {
            comments.forEach { comment ->
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(comment.user, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(comment.time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(comment.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Divider(modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}


