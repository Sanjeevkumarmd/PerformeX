package com.performex.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveScreen(
    onBack: () -> Unit,
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Apply Leave", "History")
    val scope = rememberCoroutineScope()
    
    // History State
    val leaveHistory = remember { mutableStateListOf<com.performex.app.data.LeaveRequest>() }
    
    var leaveBalance by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        val currentUser = authRepository.currentUser
        if (currentUser != null) {
            val requests = firestoreRepository.getLeaveRequests(currentUser.uid)
            leaveHistory.clear()
            leaveHistory.addAll(requests)
            
            val user = firestoreRepository.getUser(currentUser.uid)
            if (user is com.performex.app.data.EmployeeProfile) {
                leaveBalance = user.leaveBalance
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Leave Management", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Stats (Mock for now, could be calculated from history)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LeaveBalanceCard("Casual", "5", PrimaryBlue, Modifier.weight(1f))
                LeaveBalanceCard("Sick", "3", ErrorRed, Modifier.weight(1f))
                LeaveBalanceCard("Earned", "4", SuccessGreen, Modifier.weight(1f))
            }

            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PrimaryBlue
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) },
                        selectedContentColor = PrimaryBlue,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Content
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                AnimatedContent(targetState = selectedTab, label = "TabTransition") { tab ->
                    if (tab == 0) {
                        ApplyLeaveForm(
                            leaveBalance = leaveBalance,
                            onSuccess = {
                                // Refresh history
                                scope.launch {
                                    val currentUser = authRepository.currentUser
                                    if (currentUser != null) {
                                        val requests = firestoreRepository.getLeaveRequests(currentUser.uid)
                                        leaveHistory.clear()
                                        leaveHistory.addAll(requests)
                                    }
                                    onBack()
                                }
                            },
                            onSubmit = { request ->
                                scope.launch {
                                    val currentUser = authRepository.currentUser
                                    if (currentUser != null) {
                                        val user = firestoreRepository.getUser(currentUser.uid)
                                        val fullRequest = request.copy(
                                            userId = currentUser.uid,
                                            userName = user?.name ?: "Unknown",
                                            userRole = user?.role?.name ?: "Employee", // Enum to String
                                            userProfilePic = user?.profilePictureUrl ?: ""
                                        )
                                        firestoreRepository.saveLeaveRequest(fullRequest)
                                    }
                                }
                            }
                        )
                    } else {
                        LeaveHistoryList(leaveHistory)
                    }
                }
            }
        }
    }
}

@Composable
fun LeaveBalanceCard(type: String, count: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
            Text(type, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyLeaveForm(leaveBalance: Int, onSuccess: () -> Unit, onSubmit: (com.performex.app.data.LeaveRequest) -> Unit) {
    // Form State
    var leaveType by remember { mutableStateOf("Casual Leave") }
    var startDate by remember { mutableStateOf<LocalDate?>(null) }
    var endDate by remember { mutableStateOf<LocalDate?>(null) }
    var reason by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var alternateContact by remember { mutableStateOf("") }
    var leaveMode by remember { mutableStateOf("Full Day") }
    var approver by remember { mutableStateOf("Manager") }
    
    // UI State
    var leaveTypeExpanded by remember { mutableStateOf(false) }
    var approverExpanded by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf<String?>(null) }

    // Calculated Fields
    val totalDays = remember(startDate, endDate) {
        if (startDate != null && endDate != null) {
            if (endDate!!.isBefore(startDate)) {
                0L
            } else {
                ChronoUnit.DAYS.between(startDate, endDate) + 1
            }
        } else {
            0L
        }
    }

    // Date Formatters
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { 
                showSuccessDialog = false 
                onSuccess()
            },
            icon = { Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(48.dp)) },
            title = { Text("Request Submitted!") },
            text = { Text("Your leave request for $totalDays days has been sent to $approver for approval.") },
            confirmButton = {
                Button(onClick = { 
                    showSuccessDialog = false
                    onSuccess() 
                }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                   shape = RoundedCornerShape(50)) {
                    Text("Done")
                }
            }
        )
    }

    // Context for Toast
    val context = androidx.compose.ui.platform.LocalContext.current

    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val selected = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                        val now = java.time.LocalDateTime.now()
                        
                        if (selected.isBefore(LocalDate.now())) {
                            showError = "Cannot select past dates."
                        } else if (selected.isEqual(LocalDate.now()) && now.hour >= 18) {
                            showError = "Cannot apply for leave for today after 6 PM."
                        } else {
                            startDate = selected
                            showStartDatePicker = false
                            showError = null
                        }
                    } ?: run { showStartDatePicker = false }
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showStartDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val selected = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                        val minDate = startDate ?: LocalDate.now()
                        
                        if (selected.isBefore(minDate)) {
                            showError = "End date cannot be before start date."
                        } else {
                            endDate = selected
                            showEndDatePicker = false
                            showError = null
                        }
                    } ?: run { showEndDatePicker = false }
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showEndDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            // Leave Type
            Text("Leave Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ExposedDropdownMenuBox(expanded = leaveTypeExpanded, onExpandedChange = { leaveTypeExpanded = !leaveTypeExpanded }) {
                OutlinedTextField(
                    value = leaveType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Leave Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = leaveTypeExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = leaveTypeExpanded, onDismissRequest = { leaveTypeExpanded = false }) {
                    listOf("Casual Leave", "Sick Leave", "Earned Leave", "Work From Home", "Emergency Leave").forEach { item ->
                        DropdownMenuItem(text = { Text(item) }, onClick = { leaveType = item; leaveTypeExpanded = false })
                    }
                }
            }
        }

        item {
            // Dates
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = startDate?.format(dateFormatter) ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Start Date") },
                    trailingIcon = { Icon(Icons.Default.CalendarToday, null, Modifier.clickable { showStartDatePicker = true }) },
                    modifier = Modifier.weight(1f).clickable { showStartDatePicker = true },
                    enabled = false, // Disable typing, force click
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                OutlinedTextField(
                    value = endDate?.format(dateFormatter) ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("End Date") },
                    trailingIcon = { Icon(Icons.Default.CalendarToday, null, Modifier.clickable { showEndDatePicker = true }) },
                    modifier = Modifier.weight(1f).clickable { showEndDatePicker = true },
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            if (startDate != null && endDate != null && endDate!!.isBefore(startDate)) {
                Text("End date cannot be before start date", color = ErrorRed, style = MaterialTheme.typography.bodySmall)
            }
        }

        item {
            // Auto-Calculated Fields
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Total Days", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = if (totalDays == 1L) "$totalDays Day" else "$totalDays Days", 
                            style = MaterialTheme.typography.titleMedium, 
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Remaining Balance", style = MaterialTheme.typography.labelMedium)
                        Text("$leaveBalance Days", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SuccessGreen)
                    }
                }
            }
        }

        item {
            // Leave Mode
            Text("Leave Mode", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Full Day", "Half Day (AM)", "Half Day (PM)").forEach { mode ->
                    FilterChip(
                        selected = leaveMode == mode,
                        onClick = { leaveMode = mode },
                        label = { Text(mode) },
                        leadingIcon = if (leaveMode == mode) {
                            { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }
        }

        item {
            // Reason
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Reason for Leave") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                maxLines = 3
            )
        }

        item {
            // Attachment
            Text("Attachment (Optional)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), RoundedCornerShape(8.dp))
                    .clickable { 
                        android.widget.Toast.makeText(context, "Document Upload Coming Soon!", android.widget.Toast.LENGTH_SHORT).show()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.UploadFile, null, tint = PrimaryBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload Doctor Note / Document", color = PrimaryBlue)
                }
            }
        }

        item {
            // Contact Details
            Text("Contact During Leave", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Phone Number (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = { Icon(Icons.Default.Phone, null) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = alternateContact,
                onValueChange = { alternateContact = it },
                label = { Text("Alternate Contact (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = { Icon(Icons.Default.ContactPhone, null) }
            )
        }

        item {
            // Approver
            Text("Approver", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ExposedDropdownMenuBox(expanded = approverExpanded, onExpandedChange = { approverExpanded = !approverExpanded }) {
                OutlinedTextField(
                    value = approver,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Approver") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = approverExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = approverExpanded, onDismissRequest = { approverExpanded = false }) {
                    listOf("Manager (John Doe)", "HR (Jane Smith)").forEach { item ->
                        DropdownMenuItem(text = { Text(item) }, onClick = { approver = item; approverExpanded = false })
                    }
                }
            }
        }

        item {
            // Submit Button
            Button(
                onClick = {
                    if (startDate == null || endDate == null) {
                        showError = "Please select start and end dates."
                    } else if (endDate!!.isBefore(startDate)) {
                        showError = "End date cannot be before start date."
                    } else if (reason.isBlank()) {
                        showError = "Please provide a reason."
                    } else {
                        showError = null
                        // Fetch user details first (or pass them in)
                        // Ideally, we should have user details in the parent or fetch them.
                        // For now, we will launch a coroutine to fetch and submit.
                        // But onSubmit is a callback. We should probably do it in the parent.
                        // However, to keep it simple, we will pass the basic request and let the parent fill in user details.
                        // Wait, the parent `LeaveScreen` has `authRepository` and `firestoreRepository`.
                        // So we should update `onSubmit` to just take the basic fields, OR update the parent to fetch user details.
                        
                        // Let's update the parent to handle user details fetching.
                        // We will pass the partial request here.
                        onSubmit(
                            com.performex.app.data.LeaveRequest(
                                type = leaveType,
                                startDate = startDate!!.format(dateFormatter),
                                endDate = endDate!!.format(dateFormatter),
                                reason = reason,
                                status = "Pending"
                            )
                        )
                        showSuccessDialog = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Submit Leave Request", fontWeight = FontWeight.Bold)
            }
            if (showError != null) {
                Text(showError!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
fun LeaveHistoryList(history: List<com.performex.app.data.LeaveRequest>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(history) { item ->
            LeaveHistoryItem(item)
        }
    }
}

@Composable
fun LeaveHistoryItem(item: com.performex.app.data.LeaveRequest) {
    var expanded by remember { mutableStateOf(false) }
    
    val statusColor = when (item.status) {
        "Approved" -> SuccessGreen
        "Rejected" -> ErrorRed
        else -> WarningYellow
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { expanded = !expanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(item.type, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("${item.startDate} - ${item.endDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = statusColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = item.status,
                            color = statusColor,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Reason:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(item.reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
