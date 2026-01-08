package com.performex.app.ui.screens.hr

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.performex.app.ui.components.*
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow

import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun HREmployeeDetailScreen(onBack: () -> Unit) {
    var showSuspendDialog by remember { mutableStateOf(false) }
    var showRemoveDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "Tasks", "Attendance", "Salary", "Performance")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Employee Details", fontWeight = FontWeight.Bold) },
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
            // Profile Header (Fixed)
            ProfileHeaderCard()

            // Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PrimaryBlue,
                edgePadding = 16.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = PrimaryBlue
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedContent(targetState = selectedTab, label = "TabContent") { tab ->
                    when (tab) {
                        0 -> OverviewSection(
                            onEdit = { /* TODO */ },
                            onSuspend = { showSuspendDialog = true },
                            onRemove = { showRemoveDialog = true }
                        )
                        1 -> TasksSection()
                        2 -> AttendanceSection()
                        3 -> SalarySection()
                        4 -> PerformanceSection()
                    }
                }
            }
        }
    }

    if (showSuspendDialog) {
        AlertDialog(
            onDismissRequest = { showSuspendDialog = false },
            title = { Text("Suspend Employee") },
            text = { Text("Are you sure you want to suspend this employee? They will lose access to the system.") },
            confirmButton = {
                TextButton(onClick = { showSuspendDialog = false }, colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed)) {
                    Text("Suspend")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSuspendDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showRemoveDialog) {
        AlertDialog(
            onDismissRequest = { showRemoveDialog = false },
            title = { Text("Remove Employee") },
            text = { Text("This action is irreversible. All data associated with this employee will be archived.") },
            confirmButton = {
                TextButton(onClick = { showRemoveDialog = false }, colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed)) {
                    Text("Remove Forever")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProfileHeaderCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(0.dp), // Flat bottom for tabs
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue),
                contentAlignment = Alignment.Center
            ) {
                Text("JD", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("John Doe", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Software Engineer", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("john.doe@performex.com", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun OverviewSection(onEdit: () -> Unit, onSuspend: () -> Unit, onRemove: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        QuickActionsCard(onEdit, onSuspend, onRemove)
        
        PerformExCard {
            Text("Personal Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            DetailRow("Joining Date", "Jan 12, 2024")
            DetailRow("Department", "Engineering")
            DetailRow("Phone", "+1 234 567 890")
            DetailRow("Location", "New York, USA")
        }

        PerformExCard {
            Text("Recent Activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            ActivityItem("Checked In", "Today, 09:00 AM", SuccessGreen)
            ActivityItem("Task Completed: UI Design", "Yesterday, 04:30 PM", PrimaryBlue)
            ActivityItem("Late Check-in", "Mon, 10:15 AM", ErrorRed)
        }
    }
}

@Composable
fun TasksSection() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PerformExCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Active Tasks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("3 Pending", color = WarningYellow, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            TaskProgressItem("UI Design System", 0.8f, PrimaryBlue)
            TaskProgressItem("Backend Integration", 0.4f, SecondaryPurple)
            TaskProgressItem("Unit Testing", 0.1f, WarningYellow)
        }
    }
}

@Composable
fun AttendanceSection() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PerformExCard {
            Text("Monthly Attendance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            AnimatedLineChart(
                dataPoints = listOf(8f, 9f, 8.5f, 9.2f, 8f, 7.5f, 9f),
                modifier = Modifier.fillMaxWidth().height(150.dp)
            )
        }
        
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SimpleStatCard("Present", "22", SuccessGreen, Modifier.weight(1f))
            SimpleStatCard("Absent", "2", ErrorRed, Modifier.weight(1f))
        }
    }
}

@Composable
fun SalarySection() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PerformExCard {
            Text("Salary Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            DetailRow("Base Salary", "$5,000")
            DetailRow("HRA", "$2,000")
            DetailRow("Special Allowance", "$1,500")
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Net Salary", fontWeight = FontWeight.Bold)
                Text("$8,500", fontWeight = FontWeight.Bold, color = SuccessGreen)
            }
        }
        
        Button(
            onClick = { /* TODO */ },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            Icon(Icons.Default.Download, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Download Payslip")
        }
    }
}

@Composable
fun PerformanceSection() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            CircularProgressCard("Overall Rating", 0.85f, Modifier.weight(1f), PrimaryBlue)
            CircularProgressCard("Goal Completion", 0.92f, Modifier.weight(1f), SuccessGreen)
        }
        
        PerformExCard {
            Text("Strengths", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            ChipRow(listOf("Leadership", "Communication", "Technical Skills"), SuccessGreen)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Areas for Improvement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            ChipRow(listOf("Time Management", "Documentation"), WarningYellow)
        }
    }
}

@Composable
fun QuickActionsCard(onEdit: () -> Unit, onSuspend: () -> Unit, onRemove: () -> Unit) {
    PerformExCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ActionButton(Icons.Default.Edit, "Edit", PrimaryBlue, onEdit)
            ActionButton(Icons.Default.NotInterested, "Suspend", WarningYellow, onSuspend)
            ActionButton(Icons.Default.DeleteForever, "Remove", ErrorRed, onRemove)
        }
    }
}

@Composable
fun ActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(color.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = color)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun TaskProgressItem(title: String, progress: Float, color: Color) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, fontWeight = FontWeight.Medium)
            Text("${(progress * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
fun ChipRow(chips: List<String>, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        chips.forEach { chip ->
            Surface(
                color = color.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = chip,
                    color = color,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ActivityItem(title: String, time: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.Medium)
            Text(time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
