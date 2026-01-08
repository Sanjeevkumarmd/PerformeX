package com.performex.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow
import com.performex.app.data.Task
import kotlinx.coroutines.launch
import com.performex.app.ui.components.PriorityTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    onBack: () -> Unit,
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository
) {
    var selectedTask by remember { mutableStateOf<Task?>(null) }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Pending", "In Progress", "Completed")
    val scope = rememberCoroutineScope()
    
    // State for tasks
    val tasks = remember { mutableStateListOf<Task>() }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val currentUser = authRepository.currentUser
        if (currentUser != null) {
            var fetchedTasks = firestoreRepository.getTasksForUser(currentUser.uid)
            
            // Seed demo tasks if empty (Fix for missing HR tasks)
            if (fetchedTasks.isEmpty()) {
                firestoreRepository.seedDemoTasksForEmployee(currentUser.uid)
                fetchedTasks = firestoreRepository.getTasksForUser(currentUser.uid)
            }
            
            tasks.clear()
            tasks.addAll(fetchedTasks)
        }
        isLoading = false
    }

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("My Tasks", "HR Tasks")

    // Fallback/Demo Data if empty (optional, for demo purposes)
    if (tasks.isEmpty() && !isLoading) {
        // Demo data logic if needed
    }

    val filteredTasks = when (selectedTab) {
        0 -> tasks.filter { it.assignedBy == it.assignedTo } // My Tasks (Self-assigned)
        else -> tasks.filter { it.assignedBy != it.assignedTo } // HR Tasks (Assigned by others)
    }.filter { 
        if (selectedFilter == "All") true else it.status == selectedFilter
    }

    BackHandler(enabled = selectedTask != null) {
        selectedTask = null
    }

    var showAddTaskDialog by remember { mutableStateOf(false) }

    if (showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onTaskAdded = { newTask ->
                scope.launch {
                    val currentUser = authRepository.currentUser
                    if (currentUser != null) {
                        // For "My Tasks", assignedBy is same as assignedTo (current user)
                        val taskWithUser = newTask.copy(
                            assignedTo = currentUser.uid,
                            assignedBy = currentUser.uid,
                            type = "Employee"
                        )
                        firestoreRepository.saveTask(taskWithUser)
                        tasks.add(taskWithUser)
                    }
                    showAddTaskDialog = false
                }
            }
        )
    }

    AnimatedContent(targetState = selectedTask, label = "TaskTransition", contentKey = { it?.id }) { task ->
        if (task != null) {
            TaskDetailsScreen(
                task = task,
                onBack = { selectedTask = null },
                onStatusChange = { newStatus ->
                    val index = tasks.indexOfFirst { it.id == task.id }
                    if (index != -1) {
                        val updatedTask = tasks[index].copy(status = newStatus, progress = if (newStatus == "Completed") 1.0f else task.progress)
                        tasks[index] = updatedTask
                        scope.launch {
                            firestoreRepository.updateTask(updatedTask)
                        }
                    }
                },
                onSubtaskUpdate = { newSubtasks ->
                    val index = tasks.indexOfFirst { it.id == task.id }
                    if (index != -1) {
                        val completedCount = newSubtasks.count { it.isCompleted }
                        val totalCount = newSubtasks.size
                        val newProgress = if (totalCount > 0) completedCount.toFloat() / totalCount else task.progress
                        
                        val updatedTask = tasks[index].copy(subtasks = newSubtasks, progress = newProgress)
                        tasks[index] = updatedTask
                        scope.launch {
                            firestoreRepository.updateTask(updatedTask)
                        }
                    }
                }
            )
        } else {
            Scaffold(
                floatingActionButton = {
                    if (selectedTab == 0) { // Only show Add button for "My Tasks"
                        FloatingActionButton(
                            onClick = { showAddTaskDialog = true },
                            containerColor = PrimaryBlue,
                            contentColor = Color.White
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Task")
                        }
                    }
                },
                topBar = {
                    Column {
                        // Tabs
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = PrimaryBlue,
                            indicator = { tabPositions ->
                                if (selectedTab < tabPositions.size) {
                                    TabRowDefaults.Indicator(
                                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                        color = PrimaryBlue
                                    )
                                }
                            }
                        ) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = { Text(title, fontWeight = FontWeight.Bold) }
                                )
                            }
                        }
                        
                        // Filters
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filters.forEach { filter ->
                                FilterChip(
                                    selected = selectedFilter == filter,
                                    onClick = { selectedFilter = filter },
                                    label = { Text(filter) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimaryBlue,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { padding ->
                // Task List
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(padding)
                ) {
                    if (filteredTasks.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    if (selectedTab == 0) "No personal tasks yet." else "No tasks assigned by HR.",
                                    color = Color.Gray
                                )
                            }
                        }
                    } else {
                        items(filteredTasks) { taskItem ->
                            TaskCard(
                                task = taskItem, 
                                onClick = { selectedTask = taskItem },
                                onStatusChange = { newStatus ->
                                    val index = tasks.indexOfFirst { it.id == taskItem.id }
                                    if (index != -1) {
                                        val updatedTask = tasks[index].copy(
                                            status = newStatus, 
                                            progress = if (newStatus == "Completed") 1.0f else if (taskItem.progress == 1.0f) 0.0f else taskItem.progress
                                        )
                                        tasks[index] = updatedTask
                                        scope.launch {
                                            firestoreRepository.updateTask(updatedTask)
                                        }
                                    }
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
fun TaskCard(task: Task, onClick: () -> Unit, onStatusChange: ((String) -> Unit)? = null) {
    var statusExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Due: ${task.deadline}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PriorityTag(task.priority)
                    Spacer(modifier = Modifier.width(8.dp))
                    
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
                                    imageVector = Icons.Default.ArrowDropDown,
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
                                        onStatusChange?.invoke(status)
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Progress", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${(task.progress * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LinearProgressIndicator(
                progress = task.progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (task.status == "Completed") SuccessGreen else PrimaryBlue,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}





@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(onDismiss: () -> Unit, onTaskAdded: (Task) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var priorityExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                OutlinedTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    label = { Text("Deadline (e.g., Tomorrow, 10 AM)") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                ExposedDropdownMenuBox(
                    expanded = priorityExpanded,
                    onExpandedChange = { priorityExpanded = !priorityExpanded }
                ) {
                    OutlinedTextField(
                        value = priority,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Priority") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = priorityExpanded,
                        onDismissRequest = { priorityExpanded = false }
                    ) {
                        listOf("High", "Medium", "Low").forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = { priority = item; priorityExpanded = false }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onTaskAdded(
                            Task(
                                id = "", // Will be generated
                                title = title,
                                deadline = deadline,
                                priority = priority,
                                description = description,
                                status = "Pending",
                                progress = 0f
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(50)
            ) {
                Text("Add Task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
