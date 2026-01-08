package com.performex.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.components.AnimatedLineChart
import com.performex.app.ui.components.PerformExCard
import com.performex.app.ui.theme.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

import com.performex.app.data.AttendanceRecord as DataAttendanceRecord
import com.performex.app.data.AttendanceStatus
import kotlinx.coroutines.launch

data class UIAttendanceRecord(
    val date: LocalDate,
    val status: AttendanceStatus,
    val checkIn: LocalTime? = null,
    val checkOut: LocalTime? = null,
    val tasksCompleted: List<String> = emptyList()
)



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    onBack: () -> Unit,
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    val scope = rememberCoroutineScope()
    
    // Real Data State
    val attendanceData = remember { mutableStateMapOf<LocalDate, UIAttendanceRecord>() }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(currentMonth) {
        val currentUser = authRepository.currentUser
        if (currentUser != null) {
            try {
                val records = firestoreRepository.getAttendance(currentUser.uid, currentMonth)
                attendanceData.clear()
                records.forEach { record ->
                    val dateStr = record.date
                    if (dateStr.isNotEmpty()) {
                        try {
                            val date = LocalDate.parse(dateStr)
                            val status = record.status
                            val checkInStr = record.checkIn
                            val checkOutStr = record.checkOut
                            
                            val checkIn = if (checkInStr != null) LocalTime.parse(checkInStr) else null
                            val checkOut = if (checkOutStr != null) LocalTime.parse(checkOutStr) else null
                            
                            attendanceData[date] = UIAttendanceRecord(date, status, checkIn, checkOut)
                        } catch (e: Exception) {
                            // Ignore invalid date/time formats
                            e.printStackTrace()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        isLoading = false
    }

    val todayRecord = attendanceData[LocalDate.now()] ?: UIAttendanceRecord(LocalDate.now(), AttendanceStatus.FUTURE)

    fun performCheckIn() {
        scope.launch {
            val currentUser = authRepository.currentUser
            if (currentUser != null) {
                firestoreRepository.checkIn(currentUser.uid)
                // Refresh local state immediately for UI responsiveness
                attendanceData[LocalDate.now()] = todayRecord.copy(checkIn = LocalTime.now(), status = AttendanceStatus.PRESENT)
            }
        }
    }

    fun performCheckOut() {
        scope.launch {
            val currentUser = authRepository.currentUser
            if (currentUser != null) {
                firestoreRepository.checkOut(currentUser.uid)
                // Refresh local state
                attendanceData[LocalDate.now()] = todayRecord.copy(checkOut = LocalTime.now())
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("My Attendance", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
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
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Monthly Stats
            item {
                MonthlyStatsSection()
            }

            // 2. Calendar
            item {
                CalendarSection(
                    currentMonth = currentMonth,
                    onMonthChange = { currentMonth = it },
                    selectedDate = selectedDate,
                    onDateSelected = { selectedDate = it },
                    attendanceData = attendanceData,
                    todayStatus = todayRecord.status
                )
            }

            // 3. Date Details (Interactive for Today)
            item {
                val record = getAttendanceRecordForDate(selectedDate, attendanceData)
                
                DateDetailsSection(
                    date = selectedDate,
                    record = record,
                    isToday = selectedDate == LocalDate.now(),
                    onCheckIn = { performCheckIn() },
                    onCheckOut = { performCheckOut() }
                )
            }




        }
    }
}

@Composable
fun DepartmentSelector(
    selectedDepartment: String,
    onDepartmentSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val departments = listOf("All Departments", "Engineering", "Product", "Design", "Marketing", "HR")

    Column {
        Text("Department", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedDepartment,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                departments.forEach { dept ->
                    DropdownMenuItem(
                        text = { Text(dept) },
                        onClick = {
                            onDepartmentSelected(dept)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TimePeriodTabs(
    selectedPeriod: String,
    onPeriodSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        listOf("Today", "Week", "Month").forEach { period ->
            val isSelected = selectedPeriod == period
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) PrimaryBlue else Color.Transparent)
                    .clickable { onPeriodSelected(period) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = period,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun AttendanceSummaryStats(timePeriod: String) {
    // Mock stats based on period
    val (present, late, absent) = when (timePeriod) {
        "Today" -> Triple("42", "5", "3")
        "Week" -> Triple("210", "15", "8")
        "Month" -> Triple("850", "45", "20")
        else -> Triple("0", "0", "0")
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatSummaryCard("Present", present, SuccessGreen, Modifier.weight(1f))
        StatSummaryCard("Late", late, WarningYellow, Modifier.weight(1f))
        StatSummaryCard("Absent", absent, ErrorRed, Modifier.weight(1f))
    }
}

@Composable
fun StatSummaryCard(title: String, value: String, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), // Dark background
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun HREmployeeAttendanceList(department: String, timePeriod: String) {
    val employees = when (timePeriod) {
        "Today" -> listOf(
            Triple("John Doe", "On Time", "09:00 AM - 06:00 PM"),
            Triple("Jane Smith", "Late", "09:45 AM - 06:15 PM"),
            Triple("Mike Johnson", "Absent", "-"),
            Triple("Sarah Williams", "On Time", "08:55 AM - 05:55 PM")
        )
        "Week" -> listOf(
            Triple("John Doe", "Present (5/5)", "Avg: 09:05 AM"),
            Triple("Jane Smith", "Late (2/5)", "Avg: 09:30 AM"),
            Triple("Mike Johnson", "Absent (1/5)", "Avg: 09:00 AM"),
            Triple("Sarah Williams", "Present (5/5)", "Avg: 08:50 AM"),
            Triple("David Lee", "Present (5/5)", "Avg: 09:00 AM")
        )
        "Month" -> listOf(
             Triple("John Doe", "Present (20/22)", "95% Attendance"),
             Triple("Jane Smith", "Late (5/22)", "88% Attendance"),
             Triple("Mike Johnson", "Absent (3/22)", "90% Attendance"),
             Triple("Sarah Williams", "Present (22/22)", "100% Attendance"),
             Triple("David Lee", "Present (21/22)", "98% Attendance"),
             Triple("Emily Chen", "Leave (2/22)", "92% Attendance")
        )
        else -> emptyList()
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        employees.forEach { (name, status, details) ->
             val statusColor = when {
                 status.contains("Present") || status.contains("On Time") -> SuccessGreen
                 status.contains("Late") -> WarningYellow
                 else -> ErrorRed
             }
             HREmployeeAttendanceCard(name, department, status, details, "", statusColor)
        }
    }
}

@Composable
fun HREmployeeAttendanceCard(
    name: String, 
    dept: String, 
    status: String, 
    details1: String, 
    details2: String, 
    statusColor: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(dept, style = MaterialTheme.typography.bodySmall, color = PrimaryBlue)
                Spacer(modifier = Modifier.height(4.dp))
                Text(details1, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }
            
            Box(
                modifier = Modifier
                    .background(statusColor.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CalendarSection(
    currentMonth: YearMonth,
    onMonthChange: (YearMonth) -> Unit,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    attendanceData: Map<LocalDate, UIAttendanceRecord>,
    todayStatus: AttendanceStatus
) {
    var isSlideLeft by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Month Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { 
                isSlideLeft = false
                onMonthChange(currentMonth.minusMonths(1)) 
            }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month", tint = MaterialTheme.colorScheme.onSurface)
            }
            
            Text(
                text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            IconButton(onClick = { 
                isSlideLeft = true
                onMonthChange(currentMonth.plusMonths(1)) 
            }) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Days of Week
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Calendar Grid
        AnimatedContent(
            targetState = currentMonth,
            transitionSpec = {
                if (isSlideLeft) {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                } else {
                    slideInHorizontally { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width } + fadeOut()
                }
            }, label = "CalendarSlide"
        ) { month ->
            val daysInMonth = month.lengthOfMonth()
            val firstDayOfMonth = month.atDay(1).dayOfWeek.value % 7 
            val totalCells = daysInMonth + firstDayOfMonth
            
            Column {
                val rows = (totalCells + 6) / 7
                for (row in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (col in 0 until 7) {
                            val dayIndex = row * 7 + col - firstDayOfMonth + 1
                            if (dayIndex in 1..daysInMonth) {
                                val date = month.atDay(dayIndex)
                                val finalRecord = getAttendanceRecordForDate(date, attendanceData)
                                val status = finalRecord.status
                                val isFuture = date.isAfter(LocalDate.now())
                                val isEnabled = !isFuture
                                
                                val isSelected = date == selectedDate
                                
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    DayCell(
                                        day = dayIndex,
                                        status = status,
                                        isSelected = isSelected,
                                        isEnabled = isEnabled,

                                        onClick = { if (isEnabled) onDateSelected(date) }
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DayCell(
    day: Int,
    status: AttendanceStatus,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1f,
        label = "DayScale"
    )

    Column(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else Color.Transparent)
            .clickable(enabled = isEnabled, onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Determine text color based on status if not selected and enabled (past date)
        val textColor = if (isSelected) {
            PrimaryBlue
        } else if (!isEnabled) {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f) // Future dates
        } else {
            // Past dates - color based on status
            when (status) {
                AttendanceStatus.PRESENT -> SuccessGreen
                AttendanceStatus.ABSENT -> ErrorRed
                AttendanceStatus.HALF_DAY -> WarningYellow
                AttendanceStatus.LATE -> WarningYellow
                AttendanceStatus.HOLIDAY -> SecondaryPurple
                else -> MaterialTheme.colorScheme.onSurface
            }
        }

        Text(
            text = day.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
    }
}

@Composable
fun DateDetailsSection(
    date: LocalDate,
    record: UIAttendanceRecord,
    isToday: Boolean,
    onCheckIn: () -> Unit,
    onCheckOut: () -> Unit
) {
    var showCheckInDialog by remember { mutableStateOf(false) }
    val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")

    if (showCheckInDialog) {
        AlertDialog(
            onDismissRequest = { showCheckInDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = if (record.checkOut != null) "Checked Out Successfully!" else "Checked In Successfully!",
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Your attendance has been recorded for ${date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))} at ${
                        (record.checkOut ?: record.checkIn)?.format(timeFormatter)
                    }.",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = { showCheckInDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("OK")
                }
            }
        )
    }

    Column {
        Text(
            text = date.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM")),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        if (isToday) {
            // Interactive Card for Today
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Check In Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable(enabled = record.checkIn == null) {
                                    if (record.checkIn == null) {
                                        onCheckIn()
                                        showCheckInDialog = true
                                    }
                                }
                                .padding(8.dp)
                                .alpha(if (record.checkIn != null) 1f else 1f)
                        ) {
                            Icon(Icons.Default.Login, contentDescription = null, tint = if (record.checkIn != null) SuccessGreen else Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Check In", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                Text(
                                    text = record.checkIn?.format(timeFormatter) ?: "--:--", 
                                    fontWeight = FontWeight.Bold, 
                                    style = MaterialTheme.typography.titleMedium, 
                                    color = if (record.checkIn != null) SuccessGreen else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        
                        Divider(modifier = Modifier.height(24.dp).width(1.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
                        
                        // Check Out Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable(enabled = record.checkIn != null && record.checkOut == null) {
                                    if (record.checkIn != null && record.checkOut == null) {
                                        onCheckOut()
                                        showCheckInDialog = true
                                    }
                                }
                                .padding(8.dp)
                                .alpha(if (record.checkIn == null) 0.5f else 1f)
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = null, tint = if (record.checkOut != null) ErrorRed else Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Check Out", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                Text(
                                    text = record.checkOut?.format(timeFormatter) ?: "--:--", 
                                    fontWeight = FontWeight.Bold, 
                                    style = MaterialTheme.typography.titleMedium, 
                                    color = if (record.checkOut != null) ErrorRed else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Read-Only Status Card for Past Dates
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Status", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        val (statusText, statusColor) = when (record.status) {
                            AttendanceStatus.PRESENT -> "Present" to SuccessGreen
                            AttendanceStatus.ABSENT -> "Absent" to ErrorRed
                            AttendanceStatus.HALF_DAY -> "Half Day" to WarningYellow
                            AttendanceStatus.WEEKEND -> "Weekend" to Color.Gray
                            AttendanceStatus.HOLIDAY -> "Holiday" to SecondaryPurple
                            AttendanceStatus.FUTURE -> "Upcoming" to Color.Gray
                            AttendanceStatus.LATE -> "Late" to WarningYellow
                        }
                        
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }
                    
                    if (record.checkIn != null) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Timings", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${record.checkIn.format(timeFormatter)} - ${record.checkOut?.format(timeFormatter) ?: "..."}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
        
        // Tasks Section
        if (record.tasksCompleted.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Tasks Worked On", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    record.tasksCompleted.forEachIndexed { index, task ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryBlue)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(task, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        if (index < record.tasksCompleted.size - 1) {
                            Divider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyStatsSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard("Total Days", "22", Icons.Default.DateRange, PrimaryBlue, Modifier.weight(1f))
        StatCard("Overtime", "4h 30m", Icons.Default.AccessTime, SecondaryPurple, Modifier.weight(1f))
        StatCard("Late", "2", Icons.Default.Warning, WarningYellow, Modifier.weight(1f))
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier) {
    val gradient = Brush.linearGradient(
        colors = listOf(color.copy(alpha = 0.15f), color.copy(alpha = 0.05f))
    )
    
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.Start
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}







@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRFilterSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = true,
            onClick = { },
            label = { Text("Today") },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryBlue, selectedLabelColor = Color.White)
        )
        FilterChip(selected = false, onClick = { }, label = { Text("Weekly") })
        FilterChip(selected = false, onClick = { }, label = { Text("Monthly") })
    }
}

@Composable
fun HREmployeeAttendanceList() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HREmployeeAttendanceCard("John Doe", "Present", "09:00 AM", "06:00 PM", SuccessGreen)
        HREmployeeAttendanceCard("Jane Smith", "Absent", "-", "-", ErrorRed)
        HREmployeeAttendanceCard("Mike Johnson", "Late", "10:15 AM", "06:30 PM", WarningYellow)
        HREmployeeAttendanceCard("Sarah Williams", "Present", "08:55 AM", "05:55 PM", SuccessGreen)
    }
}

@Composable
fun HREmployeeAttendanceCard(name: String, status: String, checkIn: String, checkOut: String, statusColor: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(statusColor).border(1.dp, MaterialTheme.colorScheme.surface, CircleShape))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("In: $checkIn", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                Text("Out: $checkOut", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

private fun getAttendanceRecordForDate(
    date: LocalDate,
    attendanceData: Map<LocalDate, UIAttendanceRecord>
): UIAttendanceRecord {
    // 1. Check for real data first
    val realRecord = attendanceData[date]
    if (realRecord != null) return realRecord

    val today = LocalDate.now()
    
    // 2. Future dates
    if (date.isAfter(today)) {
        return UIAttendanceRecord(date, AttendanceStatus.FUTURE)
    }

    // 3. Today (if no real record, it's Future/Pending until checked in)
    if (date.isEqual(today)) {
         return UIAttendanceRecord(date, AttendanceStatus.FUTURE)
    }

    // 4. Weekends
    val dayOfWeek = date.dayOfWeek
    if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
        return UIAttendanceRecord(date, AttendanceStatus.WEEKEND)
    }

    // 5. Deterministic Dummy Data for Past Weekdays
    val status = when {
        date.dayOfMonth % 10 == 3 -> AttendanceStatus.ABSENT // Red
        date.dayOfMonth % 7 == 2 -> AttendanceStatus.LATE   // Yellow
        date.dayOfMonth % 13 == 5 -> AttendanceStatus.HALF_DAY // Yellow/Orange
        else -> AttendanceStatus.PRESENT // Green
    }

    // Generate dummy tasks if present
    val dummyTasks = if (status == AttendanceStatus.PRESENT) {
        when (date.dayOfMonth % 3) {
            0 -> listOf("Completed UI Design for Dashboard", "Fixed Navigation Bug", "Team Sync Meeting")
            1 -> listOf("Code Review for PR #123", "Implemented Authentication Flow", "Updated Documentation")
            else -> listOf("Client Presentation Preparation", "Refactored Database Schema", "Unit Testing for API")
        }
    } else emptyList()

    val checkIn = when (status) {
        AttendanceStatus.PRESENT -> LocalTime.of(9, 0)
        AttendanceStatus.LATE -> LocalTime.of(10, 45) // Late arrival
        AttendanceStatus.HALF_DAY -> LocalTime.of(13, 0) // Afternoon half day
        else -> null
    }
    
    val checkOut = when (status) {
        AttendanceStatus.PRESENT -> LocalTime.of(18, 0)
        AttendanceStatus.LATE -> LocalTime.of(18, 30) // Stayed late to make up?
        AttendanceStatus.HALF_DAY -> LocalTime.of(18, 0)
        else -> null
    }

    return UIAttendanceRecord(
        date = date, 
        status = status, 
        checkIn = checkIn, 
        checkOut = checkOut, 
        tasksCompleted = dummyTasks
    )
}
