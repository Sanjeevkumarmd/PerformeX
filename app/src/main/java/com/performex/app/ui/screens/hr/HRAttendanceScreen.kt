package com.performex.app.ui.screens.hr

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.components.PerformExCard
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.FastOutSlowInEasing
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.random.Random

data class AttendanceRecord(
    val id: Int,
    val employeeName: String,
    val checkIn: String,
    val checkOut: String,
    val status: AttendanceStatus,
    val department: String,
    val date: LocalDate
)

enum class AttendanceStatus {
    ON_TIME, LATE, ABSENT, ON_LEAVE, HOLIDAY
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRAttendanceScreen(onBack: () -> Unit) {
    var selectedDepartment by remember { mutableStateOf("All Departments") }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedStatusFilter by remember { mutableStateOf<AttendanceStatus?>(null) } // Null means All
    var showDeptMenu by remember { mutableStateOf(false) }
    var graphViewMode by remember { mutableStateOf("Week") } // Week or Month
    var showDatePicker by remember { mutableStateOf(false) }

    val departments = listOf("All Departments", "Engineering", "Product", "Design", "HR", "Sales")

    // Mock Data Generation
    val attendanceRecords = remember {
        val records = mutableListOf<AttendanceRecord>()
        val employees = listOf(
            Triple("John Doe", "Engineering", 1),
            Triple("Jane Smith", "Product", 2),
            Triple("Mike Johnson", "Design", 3),
            Triple("Sarah Williams", "HR", 4),
            Triple("David Brown", "Engineering", 5),
            Triple("Emily Davis", "Sales", 6),
            Triple("Chris Evans", "Engineering", 7),
            Triple("Natasha Romanoff", "Product", 8)
        )

        // Generate for last 30 days
        for (i in 0..30) {
            val date = LocalDate.now().minusDays(i.toLong())
            val isSunday = date.dayOfWeek == java.time.DayOfWeek.SUNDAY
            
            employees.forEach { (name, dept, id) ->
                val status = if (isSunday) {
                    AttendanceStatus.HOLIDAY
                } else {
                    val rand = Random.nextInt(100)
                    when {
                        rand < 5 -> AttendanceStatus.ABSENT
                        rand < 15 -> AttendanceStatus.LATE
                        rand < 20 -> AttendanceStatus.ON_LEAVE
                        else -> AttendanceStatus.ON_TIME
                    }
                }
                
                val checkIn = if (status == AttendanceStatus.ON_TIME || status == AttendanceStatus.LATE) {
                    val hour = if (status == AttendanceStatus.ON_TIME) 9 else 10
                    val min = Random.nextInt(60)
                    String.format("%02d:%02d AM", hour, min)
                } else "-"
                
                val checkOut = if (status == AttendanceStatus.ON_TIME || status == AttendanceStatus.LATE) {
                    val hour = 18
                    val min = Random.nextInt(60)
                    String.format("%02d:%02d PM", hour, min)
                } else "-"

                records.add(AttendanceRecord(id * 100 + i, name, checkIn, checkOut, status, dept, date))
            }
        }
        records
    }

    val filteredRecords = attendanceRecords.filter { record ->
        (selectedDepartment == "All Departments" || record.department == selectedDepartment) &&
        record.date == selectedDate &&
        (selectedStatusFilter == null || record.status == selectedStatusFilter)
    }
    
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        selectedDate = java.time.Instant.ofEpochMilli(millis).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance Management", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Select Date")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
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
            // 1. Date Selector (Last 7 Days)
            DateSelector(
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it }
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 2. Department Filter
                item {
                    Box {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { showDeptMenu = true }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Department", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(selectedDepartment, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Department")
                        }
                        DropdownMenu(
                            expanded = showDeptMenu,
                            onDismissRequest = { showDeptMenu = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                        ) {
                            departments.forEach { dept ->
                                DropdownMenuItem(
                                    text = { Text(dept) },
                                    onClick = {
                                        selectedDepartment = dept
                                        showDeptMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                // 3. Graph Section
                item {
                    PerformExCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Attendance Trends", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            
                            // Week/Month Toggle
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(4.dp)
                            ) {
                                listOf("Week", "Month").forEach { mode ->
                                    val isSelected = graphViewMode == mode
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (isSelected) MaterialTheme.colorScheme.background else Color.Transparent)
                                            .clickable { graphViewMode = mode }
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = mode,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Generate graph data based on view mode
                        val graphData = remember(graphViewMode) {
                            if (graphViewMode == "Week") {
                                listOf(40f, 45f, 30f, 42f, 48f, 35f, 40f) // Mock data
                            } else {
                                List(30) { Random.nextFloat() * 20 + 30 } // Mock month data
                            }
                        }
                        
                        ProfessionalGraph(
                            dataPoints = graphData,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp), // Smaller height
                            lineColor = SuccessGreen
                        )
                    }
                }

                // 4. Stats Row (Clickable)
                item {
                    val dailyStats = attendanceRecords.filter { it.date == selectedDate }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AttendanceStatCard(
                            label = "Present",
                            value = "${dailyStats.count { it.status == AttendanceStatus.ON_TIME || it.status == AttendanceStatus.LATE }}",
                            color = SuccessGreen,
                            isSelected = selectedStatusFilter == AttendanceStatus.ON_TIME, // Group Present/Late roughly
                            onClick = { selectedStatusFilter = if (selectedStatusFilter == AttendanceStatus.ON_TIME) null else AttendanceStatus.ON_TIME },
                            modifier = Modifier.weight(1f)
                        )
                        AttendanceStatCard(
                            label = "Late",
                            value = "${dailyStats.count { it.status == AttendanceStatus.LATE }}",
                            color = WarningYellow,
                            isSelected = selectedStatusFilter == AttendanceStatus.LATE,
                            onClick = { selectedStatusFilter = if (selectedStatusFilter == AttendanceStatus.LATE) null else AttendanceStatus.LATE },
                            modifier = Modifier.weight(1f)
                        )
                        AttendanceStatCard(
                            label = "Absent",
                            value = "${dailyStats.count { it.status == AttendanceStatus.ABSENT }}",
                            color = ErrorRed,
                            isSelected = selectedStatusFilter == AttendanceStatus.ABSENT,
                            onClick = { selectedStatusFilter = if (selectedStatusFilter == AttendanceStatus.ABSENT) null else AttendanceStatus.ABSENT },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 5. Employee List
                if (filteredRecords.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(
                                if (selectedDate.dayOfWeek == java.time.DayOfWeek.SUNDAY) "It's Sunday! Holiday 🎉" else "No records found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(filteredRecords) { record ->
                        AttendanceRecordItem(record)
                    }
                }
            }
        }
    }
}

@Composable
fun DateSelector(selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    // Generate last 30 days (stable list)
    val dates = remember {
        (0..29).map { LocalDate.now().minusDays(it.toLong()) }.reversed()
    }
    
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val view = androidx.compose.ui.platform.LocalView.current

    // Scroll to selected date when it changes
    LaunchedEffect(selectedDate) {
        val index = dates.indexOf(selectedDate)
        if (index != -1) {
            listState.animateScrollToItem(index)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Date List
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(dates) { date ->
                val isSelected = date == selectedDate
                val isToday = date == LocalDate.now()
                val isSunday = date.dayOfWeek == java.time.DayOfWeek.SUNDAY

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) PrimaryBlue 
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { 
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                            onDateSelected(date) 
                        }
                        .padding(vertical = 12.dp, horizontal = 16.dp)
                ) {
                    Text(
                        text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) Color.White else if (isSunday) ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${date.dayOfMonth}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    if (isToday) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color.White else PrimaryBlue)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfessionalGraph(
    dataPoints: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = PrimaryBlue
) {
    var startAnimation by remember { mutableStateOf(false) }
    val animationProgress by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "GraphAnimation"
    )

    // Restart animation when data changes
    LaunchedEffect(dataPoints) {
        startAnimation = false
        // Instant reset
        startAnimation = true
    }

    Spacer(
        modifier = modifier.drawWithCache {
            val width = size.width
            val height = size.height
            val spacing = width / (dataPoints.size - 1)
            val maxData = dataPoints.maxOrNull() ?: 1f
            val minData = dataPoints.minOrNull() ?: 0f
            val range = maxData - minData

            val path = Path()
            val points = mutableListOf<Offset>()

            dataPoints.forEachIndexed { index, value ->
                val x = index * spacing
                val y = height - ((value - minData) / range * height * 0.8f) - (height * 0.1f)
                points.add(Offset(x, y))
                
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    val prevX = (index - 1) * spacing
                    val prevY = points[index - 1].y
                    val controlX1 = prevX + spacing / 2
                    val controlX2 = x - spacing / 2
                    path.cubicTo(controlX1, prevY, controlX2, y, x, y)
                }
            }

            val pathMeasure = androidx.compose.ui.graphics.PathMeasure()
            pathMeasure.setPath(path, false)
            val pathLength = pathMeasure.length

            // Gradient Path
            val fullFillPath = Path().apply {
                addPath(path)
                lineTo(width, height)
                lineTo(0f, height)
                close()
            }

            onDrawBehind {
                val animatedPath = Path()
                pathMeasure.getSegment(0f, pathLength * animationProgress, animatedPath, true)

                // Draw Gradient (revealing)
                drawContext.canvas.save()
                drawContext.canvas.clipRect(0f, 0f, width * animationProgress, height)
                
                drawPath(
                    path = fullFillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.3f),
                            lineColor.copy(alpha = 0.0f)
                        ),
                        endY = height
                    )
                )
                drawContext.canvas.restore()

                // Draw Line
                drawPath(
                    path = animatedPath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                // Indicators (Dots)
                points.forEach { point ->
                    if (point.x <= width * animationProgress) {
                        drawCircle(
                            color = Color.White,
                            radius = 4.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = lineColor,
                            radius = 3.dp.toPx(),
                            center = point
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun AttendanceStatCard(
    label: String,
    value: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(if (isSelected) 1.05f else 1f, label = "scale")
    val borderWidth = if (isSelected) 2.dp else 0.dp
    val borderColor = if (isSelected) color else Color.Transparent

    Card(
        modifier = modifier
            .scale(scale)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(borderWidth, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AttendanceRecordItem(record: AttendanceRecord) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(record.employeeName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(record.department, style = MaterialTheme.typography.labelSmall, color = PrimaryBlue)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    if (record.status == AttendanceStatus.HOLIDAY) {
                         Text(
                            "Reason: Sunday Holiday",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryPurple,
                            fontWeight = FontWeight.Medium
                        )
                    } else if (record.status != AttendanceStatus.ABSENT && record.status != AttendanceStatus.ON_LEAVE) {
                        Row {
                            Text("In: ${record.checkIn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Out: ${record.checkOut}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                         Text(
                            when(record.status) {
                                AttendanceStatus.ABSENT -> "Absent"
                                AttendanceStatus.ON_LEAVE -> "On Leave"
                                else -> ""
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                AttendanceStatusBadge(record.status)
            }
            
            // Tasks Section for HR View
            if (record.status == AttendanceStatus.ON_TIME || record.status == AttendanceStatus.LATE) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Tasks Completed:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                
                // Deterministic dummy tasks based on employee ID for demo
                val tasks = when (record.id % 3) {
                    0 -> listOf("Updated User Profile UI", "Fixed Login Bug")
                    1 -> listOf("Client Meeting", "Project Planning")
                    else -> listOf("Database Optimization", "API Integration")
                }
                
                tasks.forEach { task ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                        Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(PrimaryBlue))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(task, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceStatusBadge(status: AttendanceStatus) {
    val (color, text) = when (status) {
        AttendanceStatus.ON_TIME -> SuccessGreen to "On Time"
        AttendanceStatus.LATE -> WarningYellow to "Late"
        AttendanceStatus.ABSENT -> ErrorRed to "Absent"
        AttendanceStatus.ON_LEAVE -> PrimaryBlue to "On Leave"
        AttendanceStatus.HOLIDAY -> SecondaryPurple to "Holiday"
    }
    
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontWeight = FontWeight.Bold
        )
    }
}
