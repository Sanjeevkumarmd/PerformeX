package com.performex.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.performex.app.data.Task
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SuccessGreen
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown

@Composable
fun TaskItem(
    task: Task, 
    showAssignee: Boolean = false,
    onStatusChange: (String) -> Unit
) {
    // We need to handle status change string, but the callback expects boolean.
    // We will assume "Completed" = true, others = false for the callback if we can't change signature easily without breaking HRTasksScreen.
    // However, HRTasksScreen passes a lambda that takes Boolean. We should update HRTasksScreen to accept String or handle it here.
    // Better to update TaskItem signature to take String, and update HRTasksScreen usage.
    // But wait, replace_file_content is for single file. I should update HRTasksScreen first if I change signature.
    // Or I can keep this signature and just toggle between Completed/Pending if I use checkbox, but I want dropdown.
    // Let's change the signature to (String) -> Unit. I will need to update HRTasksScreen in next step.
    
    // Actually, I can't update two files atomically with replace_file_content.
    // I will update TaskItem to take (String) -> Unit, and it will break HRTasksScreen until I fix it.
    // That's fine, I'll fix HRTasksScreen immediately after.
    
    var statusExpanded by remember { mutableStateOf(false) }

    PerformExCard {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                PriorityTag(task.priority)
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (showAssignee) {
                Text("Assigned to: ${task.assignedTo}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Deadline: ${task.deadline}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                
                // Status Dropdown
                Box {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = when (task.status) {
                            "Completed" -> SuccessGreen.copy(alpha = 0.1f)
                            "In Progress" -> PrimaryBlue.copy(alpha = 0.1f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier
                            .clickable { statusExpanded = true }
                            .padding(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = task.status,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when (task.status) {
                                    "Completed" -> SuccessGreen
                                    "In Progress" -> PrimaryBlue
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = when (task.status) {
                                    "Completed" -> SuccessGreen
                                    "In Progress" -> PrimaryBlue
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                    
                    DropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        listOf("Pending", "In Progress", "Completed").forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status) },
                                onClick = {
                                    onStatusChange(status)
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PriorityTag(priority: String) {
    val (color, containerColor) = when (priority) {
        "High" -> com.performex.app.ui.theme.ErrorRed to com.performex.app.ui.theme.ErrorRed.copy(alpha = 0.1f)
        "Medium" -> com.performex.app.ui.theme.WarningYellow to com.performex.app.ui.theme.WarningYellow.copy(alpha = 0.1f)
        else -> SuccessGreen to SuccessGreen.copy(alpha = 0.1f)
    }
    
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = priority,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
