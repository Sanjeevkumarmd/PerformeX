package com.performex.app.ui.screens.hr

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow
import kotlinx.coroutines.delay

import com.performex.app.data.PayrollEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRPayrollScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: My Payroll, 1: Employees, 2: Detail View
    var selectedPayrollId by remember { mutableStateOf<String?>(null) }
    val tabs = listOf("My Payroll", "Employees")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payroll Center", fontWeight = FontWeight.Bold) },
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
        Column(modifier = Modifier.padding(padding)) {
            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PrimaryBlue,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = PrimaryBlue
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.Bold) },
                        selectedContentColor = PrimaryBlue,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Content
            Box(modifier = Modifier.fillMaxSize()) {
                if (selectedTab == 0) {
                    MyPayrollSection()
                } else if (selectedTab == 1) {
                    EmployeePayrollSection(onViewDetail = { id ->
                        selectedPayrollId = id
                        selectedTab = 2
                    })
                } else if (selectedTab == 2) {
                    com.performex.app.ui.screens.SalaryScreen(
                        onBack = { selectedTab = 1 },
                        payrollId = selectedPayrollId
                    )
                }
            }
        }
    }
}

@Composable
fun MyPayrollSection() {
    // Reusing the logic from SalaryScreen but simplified for HR's view or embedding it
    // For now, we'll create a dedicated view for HR's own payroll
    com.performex.app.ui.screens.SalaryScreen(onBack = {}, showBackButton = false)
}

@Composable
fun EmployeePayrollSection(onViewDetail: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val payrollRepository = remember { com.performex.app.data.repository.LocalPayrollRepository(context) }
    var payrollList by remember { mutableStateOf(emptyList<PayrollEntry>()) }

    LaunchedEffect(Unit) {
        payrollRepository.seedDemoData()
        payrollList = payrollRepository.getPayrollEntries()
    }
    
    var isProcessing by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(isProcessing) {
        if (isProcessing) {
            // Instant load
            payrollRepository.processAllPending()
            payrollList = payrollRepository.getPayrollEntries()
            isProcessing = false
            showSuccess = true
            delay(2000)
            showSuccess = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary Cards
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PayrollSummaryCard("Total Payroll", "₹ 18,50,000", PrimaryBlue, Modifier.weight(1f))
                    PayrollSummaryCard("Pending", "₹ 6,50,000", WarningYellow, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Process All Button
            item {
                 Button(
                    onClick = { isProcessing = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    enabled = !isProcessing && payrollList.any { it.status == "Pending" }
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Processing...", fontWeight = FontWeight.Bold)
                    } else {
                        Text("Process All Pending", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(payrollList, key = { it.id }) { entry ->
                PayrollItemCard(
                    entry = entry, 
                    onViewDetail = onViewDetail,
                    onPay = { id ->
                        payrollRepository.updatePayrollStatus(id, "Paid")
                        payrollList = payrollRepository.getPayrollEntries()
                    }
                )
            }
        }

        // Success Overlay
        androidx.compose.animation.AnimatedVisibility(
            visible = showSuccess,
            enter = scaleIn(tween(500)) + fadeIn(tween(500)),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = SuccessGreen,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Payroll Processed!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun PayrollSummaryCard(title: String, amount: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(amount, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun PayrollItemCard(entry: PayrollEntry, onViewDetail: (String) -> Unit, onPay: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = entry.name.take(1),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.name, fontWeight = FontWeight.Bold)
                    Text(entry.role, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                
                if (entry.status == "Pending") {
                    Button(
                        onClick = { 
                            // Prevent click propagation to card expansion
                            onPay(entry.id) 
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(32.dp)
                            .padding(end = 12.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Pay", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(entry.salary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    PayrollStatusBadge(entry.status)
                }
            }
            
            // Expanded View More
            AnimatedVisibility(visible = expanded) {
                Column {
                    Divider(modifier = Modifier.padding(vertical = 12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Month: ${entry.month}", style = MaterialTheme.typography.bodySmall)
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                             if (entry.status == "Pending") {
                                Button(
                                    onClick = { onPay(entry.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("Pay Now", fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                            }
                            
                            Text(
                                "View Full Slip >", 
                                style = MaterialTheme.typography.bodySmall, 
                                color = PrimaryBlue, 
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onViewDetail(entry.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PayrollStatusBadge(status: String) {
    val color = if (status == "Paid") SuccessGreen else WarningYellow
    val icon = if (status == "Paid") Icons.Default.CheckCircle else Icons.Default.Schedule
    
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = status,
                color = color,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
