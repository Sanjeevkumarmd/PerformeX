package com.performex.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow
import java.text.SimpleDateFormat
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import android.net.Uri
import android.os.StrictMode
import androidx.compose.animation.core.animateFloatAsState
import com.performex.app.ui.components.PerformExCard
import java.util.Locale
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalaryScreen(onBack: () -> Unit, payrollId: String? = null, showBackButton: Boolean = true) {
    val context = LocalContext.current
    val payrollRepository = remember { com.performex.app.data.repository.LocalPayrollRepository(context) }
    val authRepository = remember { com.performex.app.data.repository.AuthRepository() }
    val firestoreRepository = remember { com.performex.app.data.repository.FirestoreRepository() }
    
    var payrollEntry by remember { mutableStateOf<com.performex.app.data.PayrollEntry?>(null) }
    var userProfile by remember { mutableStateOf<com.performex.app.data.User?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            kotlinx.coroutines.withTimeout(5000) {
                payrollRepository.seedDemoData()
                
                // Fetch current user profile
                val currentUser = authRepository.currentUser
                if (currentUser != null) {
                    userProfile = firestoreRepository.getUser(currentUser.uid)
                }

                if (payrollId != null) {
                     val entries = payrollRepository.getPayrollEntries()
                     payrollEntry = entries.find { it.id == payrollId }
                } else {
                     // For "My Payroll", try to find entry for this user, otherwise show first or placeholder
                     val entries = payrollRepository.getPayrollEntries()
                     // In a real app, we'd filter by userId. For now, if we have a profile, we can try to match name or just show first
                     payrollEntry = entries.firstOrNull() 
                }
            }
        } catch (e: Exception) {
            // Handle timeout or error
        } finally {
            isLoading = false
        }
    }

    // Instant load - removed blocking loading indicator


    val scrollState = rememberScrollState()
    
    // Data from Repository or Fallback to User Profile
    val employeeName = payrollEntry?.name ?: userProfile?.name ?: "John Doe"
    val employeeId = payrollEntry?.id ?: "EMP-2025-042"
    val designation = payrollEntry?.role ?: (if (userProfile is com.performex.app.data.EmployeeProfile) (userProfile as com.performex.app.data.EmployeeProfile).designation else userProfile?.role?.name) ?: "Senior Software Engineer"
    val department = "Engineering" 
    val netPay = payrollEntry?.salary ?: "INR 1,31,200.00"
    val payMonth = payrollEntry?.month ?: "December 2025"
    
    // Date Generation
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val currentDate = remember { dateFormat.format(Date()) }
    val currentMonth = payMonth

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("My Payroll", fontWeight = FontWeight.Bold)
                        Text(employeeId, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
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
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Net Pay Card (Premium Look)
            NetPayCard(currentMonth, netPay)

            // 2. Employee Info Summary
            EmployeeInfoCard(employeeName, designation, department)

            // 3. Earnings & Deductions Breakdown
            EarningsDeductionsCard()

            // 4. Performance Insights (New)
            PerformanceInsightsCard()

            // 5. Download Payslip Section (Official)
            PayslipDownloadSection(currentDate, payrollEntry)
        }
    }
}

@Composable
fun PerformanceInsightsCard() {
    var animate by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animate = true }

    val performanceScore by animateFloatAsState(
        targetValue = if (animate) 4.8f else 0f,
        animationSpec = tween(1000)
    )
    
    val bonusPercentage by animateFloatAsState(
        targetValue = if (animate) 0.85f else 0f,
        animationSpec = tween(1200)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = WarningYellow)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Performance Insights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(modifier = Modifier.height(20.dp))
            
            // Rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Monthly Rating", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        String.format("%.1f/5.0", performanceScore), 
                        style = MaterialTheme.typography.headlineSmall, 
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = performanceScore / 5f,
                        modifier = Modifier.size(60.dp),
                        color = PrimaryBlue,
                        trackColor = PrimaryBlue.copy(alpha = 0.2f),
                        strokeWidth = 6.dp
                    )
                    Text(
                        text = String.format("%.1f", performanceScore),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // Bonus Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Quarterly Bonus Goal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${(bonusPercentage * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = SuccessGreen)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = bonusPercentage,
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = SuccessGreen,
                trackColor = SuccessGreen.copy(alpha = 0.2f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Excellent work! You're on track for the Q1 Bonus.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun NetPayCard(month: String, amount: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(PrimaryBlue, SecondaryPurple)
                    )
                )
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Net Pay for $month",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // Format amount if needed, ensuring it looks clean
                val displayAmount = if (amount.contains("INR")) amount.replace("INR", "₹").trim() else "₹ $amount"
                
                Text(
                    displayAmount,
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        "Paid on 30th ${month.split(" ")[0]}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
fun EmployeeInfoCard(name: String, role: String, dept: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(PrimaryBlue.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    name.take(1),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text("$role • $dept", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun EarningsDeductionsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Salary Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(16.dp))
            
            // Earnings
            Text("EARNINGS", style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            BreakdownRow("Basic Salary", "INR 60,000.00")
            BreakdownRow("HRA", "INR 30,000.00")
            BreakdownRow("Special Allowance", "INR 45,000.00")
            BreakdownRow("Medical Allowance", "INR 5,000.00")
            BreakdownRow("Internet Allowance", "INR 5,000.00")
            
            Divider(modifier = Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            
            // Deductions
            Text("DEDUCTIONS", style = MaterialTheme.typography.labelSmall, color = ErrorRed, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            BreakdownRow("Provident Fund (PF)", "-INR 3,600.00")
            BreakdownRow("Professional Tax (PT)", "-INR 200.00")
            BreakdownRow("Income Tax (TDS)", "-INR 10,000.00")
        }
    }
}

@Composable
fun BreakdownRow(label: String, amount: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}



@Composable
fun PayslipDownloadSection(generatedDate: String, entry: com.performex.app.data.PayrollEntry?) {
    val context = LocalContext.current
    var expandedMonth by remember { mutableStateOf(false) }
    var expandedYear by remember { mutableStateOf(false) }
    
    val months = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    val years = listOf("2024", "2025", "2026")
    
    var selectedMonth by remember { mutableStateOf(months[11]) } // Default Dec
    var selectedYear by remember { mutableStateOf(years[1]) } // Default 2025

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = ErrorRed)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text("Download Payslip", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Month Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { expandedMonth = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Text(selectedMonth)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = expandedMonth,
                        onDismissRequest = { expandedMonth = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        months.forEach { month ->
                            DropdownMenuItem(
                                text = { Text(month, color = MaterialTheme.colorScheme.onSurface) },
                                onClick = { 
                                    selectedMonth = month
                                    expandedMonth = false 
                                }
                            )
                        }
                    }
                }
                
                // Year Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { expandedYear = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Text(selectedYear)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = expandedYear,
                        onDismissRequest = { expandedYear = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        years.forEach { year ->
                            DropdownMenuItem(
                                text = { Text(year, color = MaterialTheme.colorScheme.onSurface) },
                                onClick = { 
                                    selectedYear = year
                                    expandedYear = false 
                                }
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {
                    if (entry != null) {
                        // Create a modified entry with selected date
                        val modifiedEntry = entry.copy(month = "$selectedMonth $selectedYear")
                        val file = com.performex.app.utils.PdfGenerator.generatePayslipPdf(context, modifiedEntry)
                        if (file != null) {
                            try {
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.provider",
                                    file
                                )
                                
                                val intent = Intent(Intent.ACTION_VIEW)
                                intent.setDataAndType(uri, "application/pdf")
                                intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_GRANT_READ_URI_PERMISSION
                                val chooser = Intent.createChooser(intent, "Open Payslip")
                                context.startActivity(chooser)
                            } catch (e: Exception) {
                                e.printStackTrace()
                                Toast.makeText(context, "No PDF viewer found or error opening file", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "No data to generate PDF", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download PDF")
            }
        }
    }
}
