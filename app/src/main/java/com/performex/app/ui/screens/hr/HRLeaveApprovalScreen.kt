package com.performex.app.ui.screens.hr

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow

data class LeaveRequestItem(
    val id: Int,
    val employeeName: String,
    val type: String,
    val dates: String,
    val reason: String,
    val status: String // Pending, Approved, Rejected
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRLeaveApprovalScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Pending", "History")

    // Mock Data
    val pendingRequests = remember {
        mutableStateListOf(
            LeaveRequestItem(1, "Alice Johnson", "Sick Leave", "10 Dec - 12 Dec", "Flu", "Pending"),
            LeaveRequestItem(2, "Bob Smith", "Casual Leave", "15 Dec", "Personal work", "Pending")
        )
    }

    val historyRequests = remember {
        mutableStateListOf(
            LeaveRequestItem(3, "Charlie Brown", "Earned Leave", "01 Nov - 05 Nov", "Vacation", "Approved"),
            LeaveRequestItem(4, "Diana Prince", "Sick Leave", "20 Oct", "Migraine", "Rejected")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Leave Approvals", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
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
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val items = if (selectedTab == 0) pendingRequests else historyRequests
                items(items) { request ->
                    LeaveRequestCard(
                        request = request,
                        isPending = selectedTab == 0,
                        onApprove = {
                            pendingRequests.remove(request)
                            historyRequests.add(0, request.copy(status = "Approved"))
                        },
                        onReject = {
                            pendingRequests.remove(request)
                            historyRequests.add(0, request.copy(status = "Rejected"))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LeaveRequestCard(
    request: LeaveRequestItem,
    isPending: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(request.employeeName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                if (!isPending) {
                    LeaveStatusBadge(request.status)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("${request.type} • ${request.dates}", style = MaterialTheme.typography.bodySmall, color = PrimaryBlue)
            Spacer(modifier = Modifier.height(8.dp))
            Text(request.reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (isPending) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onReject,
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed.copy(alpha = 0.1f), contentColor = ErrorRed),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reject")
                    }
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Approve")
                    }
                }
            }
        }
    }
}

@Composable
fun LeaveStatusBadge(status: String) {
    val color = when (status) {
        "Approved" -> SuccessGreen
        "Rejected" -> ErrorRed
        else -> WarningYellow
    }
    
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = status,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontWeight = FontWeight.Bold
        )
    }
}
