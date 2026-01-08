package com.performex.app.ui.screens.debug

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.data.repository.FirestoreRepository
import com.performex.app.data.repository.UserRepository
import com.performex.app.data.User
import com.performex.app.data.Task
import com.performex.app.data.LeaveRequest
import com.performex.app.data.AttendanceRecord
import com.performex.app.data.Notification
import kotlinx.coroutines.launch

enum class DatabaseTab { Users, Tasks, Leave, Attendance, Notifications }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatabaseViewerScreen(
    userRepository: UserRepository,
    firestoreRepository: FirestoreRepository,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(DatabaseTab.Users) }
    val scope = rememberCoroutineScope()

    // Data States
    var users by remember { mutableStateOf(emptyList<com.performex.app.data.User>()) }
    var tasks by remember { mutableStateOf(emptyList<com.performex.app.data.Task>()) }
    var leaveRequests by remember { mutableStateOf(emptyList<com.performex.app.data.LeaveRequest>()) }
    var attendanceRecords by remember { mutableStateOf(emptyList<com.performex.app.data.AttendanceRecord>()) }
    var notifications by remember { mutableStateOf(emptyList<com.performex.app.data.Notification>()) }

    // Fetch Data on Tab Change
    LaunchedEffect(selectedTab) {
        when (selectedTab) {
            DatabaseTab.Users -> users = firestoreRepository.getAllUsers()
            DatabaseTab.Tasks -> tasks = firestoreRepository.getAllTasks()
            DatabaseTab.Leave -> leaveRequests = firestoreRepository.getAllLeaveRequests()
            DatabaseTab.Attendance -> attendanceRecords = firestoreRepository.getAllAttendance()
            DatabaseTab.Notifications -> notifications = firestoreRepository.getAllNotifications()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Admin Database Viewer", fontWeight = FontWeight.Bold)
                        Text("Collection: ${selectedTab.name}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Seed Data Button
                    TextButton(onClick = {
                        scope.launch {
                            firestoreRepository.seedEmployees()
                            // Refresh current tab
                            when (selectedTab) {
                                DatabaseTab.Users -> users = firestoreRepository.getAllUsers()
                                DatabaseTab.Tasks -> tasks = firestoreRepository.getAllTasks()
                                else -> {}
                            }
                        }
                    }) {
                        Text("Seed Data")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = 16.dp
            ) {
                DatabaseTab.values().forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = { Text(tab.name) }
                    )
                }
            }

            // Content
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                when (selectedTab) {
                    DatabaseTab.Users -> UsersTable(users)
                    DatabaseTab.Tasks -> TasksSplitView(tasks)
                    DatabaseTab.Leave -> LeaveTable(leaveRequests, firestoreRepository, scope) {
                        scope.launch { leaveRequests = firestoreRepository.getAllLeaveRequests() }
                    }
                    DatabaseTab.Attendance -> AttendanceTable(attendanceRecords)
                    DatabaseTab.Notifications -> NotificationsTable(notifications)
                }
            }
        }
    }
}

// --- Generic Table Components ---

@Composable
fun TableContainer(
    headers: List<Pair<String, Dp>>,
    content: @Composable () -> Unit
) {
    val horizontalScrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(horizontalScrollState)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            headers.forEach { (title, width) ->
                TableHeaderCell(title, width)
            }
        }
        
        Divider(color = MaterialTheme.colorScheme.outlineVariant)

        // Data Rows
        LazyColumn {
            item { content() }
        }
    }
}

@Composable
fun TableHeaderCell(text: String, width: Dp) {
    Text(
        text = text,
        modifier = Modifier.width(width),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimaryContainer
    )
}

@Composable
fun TableDataCell(text: String, width: Dp, color: Color = Color.Unspecified, fontWeight: FontWeight? = null) {
    Text(
        text = text,
        modifier = Modifier.width(width),
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 1,
        color = color,
        fontWeight = fontWeight
    )
}

// --- Specific Tables ---

@Composable
fun UsersTable(users: List<com.performex.app.data.User>) {
    TableContainer(
        headers = listOf(
            "Name" to 150.dp, "Role" to 100.dp, "Password" to 120.dp, "Email" to 200.dp, "Phone" to 120.dp,
            "Dept" to 120.dp, "Designation" to 150.dp, "Emp ID" to 100.dp
        )
    ) {
        users.forEach { user ->
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TableDataCell(user.name, 150.dp, fontWeight = FontWeight.Bold)
                TableDataCell(user.role.name, 100.dp)
                TableDataCell(user.password.ifEmpty { "******" }, 120.dp, color = MaterialTheme.colorScheme.error)
                TableDataCell(user.email, 200.dp)
                TableDataCell(user.phone, 120.dp)
                TableDataCell(user.department, 120.dp)
                TableDataCell(user.designation, 150.dp)
                TableDataCell(user.uid.take(8), 100.dp)
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun TasksSplitView(tasks: List<com.performex.app.data.Task>) {
    var selectedSubTab by remember { mutableStateOf(0) } // 0: Employee, 1: HR
    val employeeTasks = tasks.filter { it.assignedBy != "hr_sanzie" } // Assuming HR ID
    val hrTasks = tasks.filter { it.assignedBy == "hr_sanzie" }

    Column {
        TabRow(selectedTabIndex = selectedSubTab) {
            Tab(selected = selectedSubTab == 0, onClick = { selectedSubTab = 0 }, text = { Text("Employee Tasks") })
            Tab(selected = selectedSubTab == 1, onClick = { selectedSubTab = 1 }, text = { Text("HR Tasks") })
        }
        Spacer(modifier = Modifier.height(8.dp))
        
        if (selectedSubTab == 0) {
            TasksTable(employeeTasks)
        } else {
            TasksTable(hrTasks)
        }
    }
}

@Composable
fun TasksTable(tasks: List<com.performex.app.data.Task>) {
    TableContainer(
        headers = listOf(
            "Title" to 200.dp, "Status" to 100.dp, "Priority" to 100.dp, 
            "Assigned To" to 150.dp, "Due Date" to 120.dp
        )
    ) {
        tasks.forEach { task ->
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TableDataCell(task.title, 200.dp, fontWeight = FontWeight.Medium)
                
                val statusColor = when(task.status) {
                    "Completed", "Done" -> Color(0xFF4CAF50)
                    "In Progress" -> Color(0xFF2196F3)
                    else -> Color(0xFFFFC107)
                }
                TableDataCell(task.status, 100.dp, color = statusColor)
                
                val priorityColor = when(task.priority) {
                    "High" -> Color.Red
                    "Medium" -> Color(0xFFFF9800)
                    else -> Color.Gray
                }
                TableDataCell(task.priority, 100.dp, color = priorityColor)
                TableDataCell(task.assignedTo, 150.dp)
                TableDataCell(task.deadline, 120.dp)
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun LeaveTable(
    requests: List<com.performex.app.data.LeaveRequest>,
    firestoreRepository: FirestoreRepository,
    scope: kotlinx.coroutines.CoroutineScope,
    onRefresh: () -> Unit
) {
    TableContainer(
        headers = listOf(
            "User" to 150.dp, "Type" to 100.dp, "Status" to 100.dp, 
            "Start Date" to 120.dp, "End Date" to 120.dp, "Reason" to 200.dp, "Actions" to 200.dp
        )
    ) {
        requests.forEach { req ->
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TableDataCell(req.userName, 150.dp, fontWeight = FontWeight.Bold)
                TableDataCell(req.type, 100.dp)
                
                val statusColor = when(req.status) {
                    "Approved" -> Color(0xFF4CAF50)
                    "Rejected" -> Color.Red
                    else -> Color(0xFFFFC107)
                }
                TableDataCell(req.status, 100.dp, color = statusColor)
                TableDataCell(req.startDate, 120.dp)
                TableDataCell(req.endDate, 120.dp)
                TableDataCell(req.reason, 200.dp)
                
                // Actions
                Row(modifier = Modifier.width(200.dp)) {
                    if (req.status == "Pending") {
                        Button(
                            onClick = {
                                scope.launch {
                                    firestoreRepository.updateLeaveRequestStatus(req.id, "Approved", "admin")
                                    onRefresh()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("Approve", fontSize = 10.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    firestoreRepository.updateLeaveRequestStatus(req.id, "Rejected", "admin")
                                    onRefresh()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("Reject", fontSize = 10.sp)
                        }
                    } else {
                        Text(req.status, color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun AttendanceTable(records: List<com.performex.app.data.AttendanceRecord>) {
    TableContainer(
        headers = listOf(
            "Date" to 120.dp, "User ID" to 150.dp, "Check In" to 100.dp, 
            "Check Out" to 100.dp, "Status" to 100.dp
        )
    ) {
        records.forEach { record ->
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TableDataCell(record.date, 120.dp)
                TableDataCell(record.userId, 150.dp)
                TableDataCell(record.checkIn ?: "-", 100.dp)
                TableDataCell(record.checkOut ?: "-", 100.dp)
                TableDataCell(record.status.name, 100.dp)
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun NotificationsTable(notifications: List<com.performex.app.data.Notification>) {
    TableContainer(
        headers = listOf(
            "Title" to 150.dp, "Message" to 250.dp, "Type" to 100.dp, 
            "User ID" to 150.dp, "Read" to 80.dp
        )
    ) {
        notifications.forEach { notif ->
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TableDataCell(notif.title, 150.dp, fontWeight = FontWeight.Bold)
                TableDataCell(notif.message, 250.dp)
                TableDataCell(notif.type, 100.dp)
                TableDataCell(notif.userId, 150.dp)
                TableDataCell(notif.isRead.toString(), 80.dp)
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
    }
}
