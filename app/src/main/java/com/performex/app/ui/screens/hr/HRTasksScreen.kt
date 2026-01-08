package com.performex.app.ui.screens.hr

import androidx.compose.foundation.background
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.performex.app.data.Task
import com.performex.app.ui.components.PerformExCard
import com.performex.app.ui.theme.PrimaryBlue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.components.TaskItem

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun HRTasksScreen(
    onNavigateBack: () -> Unit,
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("My Tasks", "Company Tasks", "Employee Tasks")
    var showAddTaskDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Real-time Data from Flows
    val currentUser = authRepository.currentUser
    val tasksAssignedToMe by remember(currentUser) {
        if (currentUser != null) firestoreRepository.getTasksForUserFlow(currentUser.uid) else kotlinx.coroutines.flow.flowOf(emptyList())
    }.collectAsState(initial = emptyList())

    val tasksAssignedByMe by remember(currentUser) {
        if (currentUser != null) firestoreRepository.getTasksAssignedByFlow(currentUser.uid) else kotlinx.coroutines.flow.flowOf(emptyList())
    }.collectAsState(initial = emptyList())

    // Derived Lists
    val myTasks = remember(tasksAssignedToMe, currentUser) {
        if (currentUser != null) tasksAssignedToMe.filter { it.assignedBy == currentUser.uid } else emptyList()
    }
    val companyTasks = remember(tasksAssignedToMe, currentUser) {
        if (currentUser != null) tasksAssignedToMe.filter { it.assignedBy != currentUser.uid } else emptyList()
    }
    val employeeTasks = remember(tasksAssignedByMe, currentUser) {
        if (currentUser != null) tasksAssignedByMe.filter { it.assignedTo != currentUser.uid } else emptyList()
    }

    // Seeding Logic (Run once if empty)
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            // Check if we need to seed
            val existingTasks = firestoreRepository.getTasksForUser(currentUser.uid)
            if (existingTasks.isEmpty()) {
                 // Seed Demo My Tasks
                val demoMyTasks = listOf(
                    Task(
                        id = java.util.UUID.randomUUID().toString(),
                        title = "Review Q3 Budget",
                        description = "Analyze the expenses for the last quarter and prepare a report.",
                        deadline = "Tomorrow",
                        priority = "High",
                        status = "In Progress",
                        assignedTo = currentUser.uid,
                        assignedBy = currentUser.uid,
                        type = "HR"
                    ),
                    Task(
                        id = java.util.UUID.randomUUID().toString(),
                        title = "Update Employee Handbook",
                        description = "Add new policies regarding remote work.",
                        deadline = "Next Week",
                        priority = "Medium",
                        status = "Pending",
                        assignedTo = currentUser.uid,
                        assignedBy = currentUser.uid,
                        type = "HR"
                    )
                )
                demoMyTasks.forEach { firestoreRepository.saveTask(it) }

                 // Seed Demo Company Tasks
                val demoCompanyTasks = listOf(
                    Task(
                        id = java.util.UUID.randomUUID().toString(),
                        title = "Q4 Hiring Strategy",
                        description = "Finalize the hiring plan for the upcoming quarter.",
                        deadline = "Dec 30",
                        priority = "High",
                        status = "Pending",
                        assignedTo = currentUser.uid,
                        assignedBy = "COMPANY_ADMIN",
                        type = "HR"
                    ),
                    Task(
                        id = java.util.UUID.randomUUID().toString(),
                        title = "Annual Performance Review",
                        description = "Prepare performance review templates for all departments.",
                        deadline = "Jan 15",
                        priority = "Medium",
                        status = "In Progress",
                        assignedTo = currentUser.uid,
                        assignedBy = "COMPANY_ADMIN",
                        type = "HR"
                    )
                )
                demoCompanyTasks.forEach { firestoreRepository.saveTask(it) }
            }
            
            // Check employee tasks separately
            val existingEmployeeTasks = firestoreRepository.getTasksAssignedBy(currentUser.uid)
            if (existingEmployeeTasks.filter { it.assignedTo != currentUser.uid }.isEmpty()) {
                 // Seed Demo Employee Tasks
                val demoEmployeeTasks = listOf(
                    Task(
                        id = java.util.UUID.randomUUID().toString(),
                        title = "Complete Onboarding",
                        description = "Finish all the modules in the onboarding portal.",
                        deadline = "Today",
                        priority = "High",
                        status = "Pending",
                        assignedTo = "demo_employee_1",
                        assignedBy = currentUser.uid,
                        type = "Employee",
                        assigneeName = "Alice Johnson"
                    ),
                    Task(
                        id = java.util.UUID.randomUUID().toString(),
                        title = "Submit Project Report",
                        description = "Send the final report for the Alpha project.",
                        deadline = "Friday",
                        priority = "Medium",
                        status = "In Progress",
                        assignedTo = "demo_employee_2",
                        assignedBy = currentUser.uid,
                        type = "Employee",
                        assigneeName = "Bob Smith"
                    )
                )
                demoEmployeeTasks.forEach { firestoreRepository.saveTask(it) }
            }
        }
    }

    var selectedTask by remember { mutableStateOf<Task?>(null) }

    androidx.activity.compose.BackHandler(enabled = selectedTask != null) {
        selectedTask = null
    }

    AnimatedContent(targetState = selectedTask, label = "TaskTransition", contentKey = { it?.id }) { task ->
        if (task != null) {
            com.performex.app.ui.screens.TaskDetailsScreen(
                task = task,
                onBack = { selectedTask = null },
                onStatusChange = { newStatus ->
                    val updatedTask = task.copy(status = newStatus, progress = if (newStatus == "Completed") 1.0f else task.progress)
                    
                    // Update Firestore
                    scope.launch {
                        firestoreRepository.updateTask(updatedTask)
                    }

                    // Update selected task to reflect changes immediately in details view
                    selectedTask = updatedTask
                },
                onSubtaskUpdate = { newSubtasks ->
                    val completedCount = newSubtasks.count { it.isCompleted }
                    val totalCount = newSubtasks.size
                    val newProgress = if (totalCount > 0) completedCount.toFloat() / totalCount else task.progress
                    
                    val updatedTask = task.copy(subtasks = newSubtasks, progress = newProgress)
                    
                    scope.launch {
                        firestoreRepository.updateTask(updatedTask)
                    }
                    
                    selectedTask = updatedTask
                }
            )
        } else {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Task Management", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = onNavigateBack) {
                                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                    )
                },
                floatingActionButton = {
                    if (selectedTab == 0) { 
                        FloatingActionButton(
                            onClick = { showAddTaskDialog = true },
                            containerColor = PrimaryBlue,
                            contentColor = Color.White
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add Task")
                        }
                    } else if (selectedTab == 2) {
                         FloatingActionButton(
                            onClick = { showAddTaskDialog = true },
                            containerColor = PrimaryBlue,
                            contentColor = Color.White
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Assign Task")
                        }
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {
                    // Tabs
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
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

                    Spacer(modifier = Modifier.height(16.dp))

                    // Task List
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val tasks = when (selectedTab) {
                            0 -> myTasks
                            1 -> companyTasks
                            else -> employeeTasks
                        }
                        
                        if (tasks.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                    Text("No tasks found.", color = Color.Gray)
                                }
                            }
                        } else {
                            items(tasks) { task ->
                                Box(modifier = Modifier.clickable { selectedTask = task }) {
                                    TaskItem(
                                        task = task, 
                                        showAssignee = selectedTab == 2,
                                        onStatusChange = { newStatus ->
                                            scope.launch {
                                                // Update status directly with the string
                                                val updatedTask = task.copy(status = newStatus, progress = if (newStatus == "Completed") 1.0f else task.progress)
                                                firestoreRepository.updateTask(updatedTask)
                                                
                                                // Refresh logic handled by Flow
                                                // No manual update needed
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
    }

    // Fetch employees for assignment
    val employees by firestoreRepository.getEmployeesFlow().collectAsState(initial = emptyList())

    if (showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onTaskAdded = { _, _ -> },
            authRepository = authRepository,
            firestoreRepository = firestoreRepository,
            employees = employees,
            isPersonal = selectedTab == 0, // Pass context
            onSuccess = {
                showAddTaskDialog = false
            }
        )
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onTaskAdded: (Task, String) -> Unit, // Unused
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository,
    employees: List<com.performex.app.data.EmployeeProfile>,
    isPersonal: Boolean, // New parameter
    onSuccess: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedEmployee by remember { mutableStateOf<com.performex.app.data.EmployeeProfile?>(null) }
    var isAllEmployees by remember { mutableStateOf(false) }
    var assigneeExpanded by remember { mutableStateOf(false) }
    
    var deadline by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var priorityExpanded by remember { mutableStateOf(false) }
    
    // Date Picker State
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = androidx.compose.material3.rememberDatePickerState()
    
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    if (showDatePicker) {
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = java.time.Instant.ofEpochMilli(millis)
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate()
                        deadline = date.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy"))
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            androidx.compose.material3.DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isPersonal) "Add Personal Task" else "Assign Task to Employee") },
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
                    minLines = 3
                )
                
                // Assign To Dropdown (Only show if NOT personal)
                if (!isPersonal) {
                    ExposedDropdownMenuBox(
                        expanded = assigneeExpanded,
                        onExpandedChange = { assigneeExpanded = !assigneeExpanded }
                    ) {
                        OutlinedTextField(
                            value = when {
                                isAllEmployees -> "All Employees"
                                selectedEmployee != null -> selectedEmployee!!.name
                                else -> "Select Employee"
                            },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Assign To") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = assigneeExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = assigneeExpanded,
                            onDismissRequest = { assigneeExpanded = false }
                        ) {
                            // Option: All Employees
                            DropdownMenuItem(
                                text = { Text("All Employees", fontWeight = FontWeight.Bold) },
                                onClick = { 
                                    isAllEmployees = true
                                    selectedEmployee = null
                                    assigneeExpanded = false 
                                }
                            )
                            // Option: Individual Employees
                            employees.forEach { emp ->
                                DropdownMenuItem(
                                    text = { Text(emp.name) },
                                    onClick = { 
                                        selectedEmployee = emp
                                        isAllEmployees = false
                                        assigneeExpanded = false 
                                    }
                                )
                            }
                        }
                    }
                }
                
                // Date Picker Field
                OutlinedTextField(
                    value = deadline,
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Deadline") },
                    placeholder = { Text("Select Date") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }, // Fixed: Removed androidx prefix
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Rounded.CalendarToday, contentDescription = "Select Date")
                        }
                    },
                    enabled = false, // Disable direct text input
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                    scope.launch {
                        if (title.isBlank() || description.isBlank()) {
                            android.widget.Toast.makeText(context, "Please enter title and description", android.widget.Toast.LENGTH_SHORT).show()
                            return@launch
                        }
                        val currentUser = authRepository.currentUser
                        if (currentUser != null) {
                            val result = if (isPersonal) {
                                // Personal Task
                                val task = Task(
                                    title = title,
                                    description = description,
                                    deadline = deadline,
                                    priority = priority,
                                    assignedTo = currentUser.uid,
                                    assignedBy = currentUser.uid,
                                    status = "Pending",
                                    type = "HR"
                                )
                                firestoreRepository.saveTask(task)
                            } else {
                                // Assigned Task
                                if (isAllEmployees) {
                                    // Assign to ALL employees
                                    // We need to handle multiple saves. For simplicity, we'll just launch them all and assume success for now, 
                                    // or wait for all. Ideally batch write.
                                    // For now, let's just do one by one.
                                    var allSuccess = true
                                    employees.forEach { emp ->
                                        val task = Task(
                                            title = title,
                                            description = description,
                                            deadline = deadline,
                                            priority = priority,
                                            assignedTo = emp.uid,
                                            assignedBy = currentUser.uid,
                                            status = "Pending",
                                            type = "Employee"
                                        )
                                        val res = firestoreRepository.saveTask(task)
                                        if (res.isFailure) allSuccess = false
                                    }
                                    if (allSuccess) Result.success(Unit) else Result.failure(Exception("Failed to assign to some employees"))
                                } else if (selectedEmployee != null) {
                                    // Assign to Specific Employee
                                    val task = Task(
                                        title = title,
                                        description = description,
                                        deadline = deadline,
                                        priority = priority,
                                        assignedTo = selectedEmployee!!.uid,
                                        assignedBy = currentUser.uid,
                                        status = "Pending",
                                        type = "Employee"
                                    )
                                    firestoreRepository.saveTask(task)
                                } else {
                                    Result.failure(Exception("No employee selected"))
                                }
                            }
                            
                            if (result.isSuccess) {
                                android.widget.Toast.makeText(context, "Task added successfully", android.widget.Toast.LENGTH_SHORT).show()
                                onSuccess()
                            } else {
                                android.widget.Toast.makeText(context, "Failed to add task: ${result.exceptionOrNull()?.message}", android.widget.Toast.LENGTH_LONG).show()
                            }
                        } else {
                            android.widget.Toast.makeText(context, "User not logged in", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (title.isNotBlank() && description.isNotBlank()) PrimaryBlue else Color.Gray
                ),
                enabled = title.isNotBlank() && description.isNotBlank()
            ) {
                Text(if (isPersonal) "Add Task" else "Assign Task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
