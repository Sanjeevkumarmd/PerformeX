package com.performex.app.ui.screens.hr

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.PrimaryBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.performex.app.ui.components.GlossyButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEmployeeScreen(onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Software Engineer") }
    var department by remember { mutableStateOf("Engineering") }
    var joiningDate by remember { mutableStateOf("") }
    
    var roleExpanded by remember { mutableStateOf(false) }
    var deptExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    
    val datePickerState = rememberDatePickerState()
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Employee") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Name
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Role Dropdown
                    ExposedDropdownMenuBox(
                        expanded = roleExpanded,
                        onExpandedChange = { roleExpanded = !roleExpanded }
                    ) {
                        OutlinedTextField(
                            value = role,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Role") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = roleExpanded,
                            onDismissRequest = { roleExpanded = false }
                        ) {
                            listOf("Software Engineer", "Product Manager", "Designer", "HR Specialist", "QA Engineer").forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        role = item
                                        roleExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Department Dropdown
                    ExposedDropdownMenuBox(
                        expanded = deptExpanded,
                        onExpandedChange = { deptExpanded = !deptExpanded }
                    ) {
                        OutlinedTextField(
                            value = department,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Department") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = deptExpanded,
                            onDismissRequest = { deptExpanded = false }
                        ) {
                            listOf("Engineering", "Product", "Design", "HR", "Sales").forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        department = item
                                        deptExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Joining Date
                    Box {
                        OutlinedTextField(
                            value = joiningDate,
                            onValueChange = { },
                            readOnly = true,
                            label = { Text("Joining Date (DD/MM/YYYY)") },
                            trailingIcon = { Icon(Icons.Default.CalendarToday, null) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showDatePicker = true }
                        )
                    }

                    if (showDatePicker) {
                        DatePickerDialog(
                            onDismissRequest = { showDatePicker = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    datePickerState.selectedDateMillis?.let { millis ->
                                        joiningDate = dateFormatter.format(Date(millis))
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
                            DatePicker(state = datePickerState)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Create Button
            GlossyButton(
                onClick = { 
                    // onBack() // Removed immediate back navigation
                    // Show success dialog with credentials
                    showSuccessDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                text = "Create Account",
                backgroundColor = PrimaryBlue
            )
        }
    }

    if (showSuccessDialog) {
        val context = androidx.compose.ui.platform.LocalContext.current
        
        AlertDialog(
            onDismissRequest = { /* Prevent dismissal without clicking Done */ },
            title = { Text("Employee Created Successfully", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Employee registered successfully. Please share the signup instructions with them.")
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Email: $email", fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Instructions: Download the PerformEx app and Sign Up using this email.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    
                    // Share Button
                    Button(
                        onClick = {
                            val currentTime = java.text.SimpleDateFormat("HH:mm, dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date())
                            val hrName = "Sanzie" // Using seeded HR name
                            
                            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "message/rfc822"
                                setPackage("com.google.android.gm") // Target Gmail directly
                                putExtra(android.content.Intent.EXTRA_EMAIL, arrayOf(email))
                                putExtra(android.content.Intent.EXTRA_SUBJECT, "Official Account Registration - PerformEx")
                                putExtra(android.content.Intent.EXTRA_TEXT, """
                                    Dear ${if (name.isNotEmpty()) name else "Employee"},
                                    
                                    Welcome to the PerformEx team! We are excited to have you on board.
                                    
                                    We are pleased to inform you that your official employee account has been successfully created.
                                    
                                    To activate your account and access your dashboard, please proceed with the following steps:
                                    1. Download the PerformEx application.
                                    2. Sign Up using your registered email address: $email
                                    
                                    Account Credentials:
                                    - Registered Email: $email
                                    - HR Representative: $hrName
                                    - Registered Time: $currentTime
                                    
                                    If you encounter any issues or have questions, please do not hesitate to contact the HR department.
                                    
                                    Best regards,
                                    The PerformEx Team
                                """.trimIndent())
                            }
                            try {
                                context.startActivity(shareIntent)
                            } catch (e: Exception) {
                                // Fallback if Gmail is not installed, try generic email app
                                val genericIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "message/rfc822"
                                    putExtra(android.content.Intent.EXTRA_EMAIL, arrayOf(email))
                                    putExtra(android.content.Intent.EXTRA_SUBJECT, "Official Account Registration - PerformEx")
                                    putExtra(android.content.Intent.EXTRA_TEXT, """
                                        Dear ${if (name.isNotEmpty()) name else "Employee"},
                                        
                                        Welcome to the PerformEx team! We are excited to have you on board.
                                        
                                        We are pleased to inform you that your official employee account has been successfully created.
                                        
                                        To activate your account and access your dashboard, please proceed with the following steps:
                                        1. Download the PerformEx application.
                                        2. Sign Up using your registered email address: $email
                                        
                                        Account Credentials:
                                        - Registered Email: $email
                                        - HR Representative: $hrName
                                        - Registered Time: $currentTime
                                        
                                        If you encounter any issues or have questions, please do not hesitate to contact the HR department.
                                        
                                        Best regards,
                                        The PerformEx Team
                                    """.trimIndent())
                                }
                                try {
                                    context.startActivity(android.content.Intent.createChooser(genericIntent, "Send Email"))
                                } catch (e2: Exception) {
                                    // Fallback to plain text share if no email client is configured
                                    val fallbackIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(android.content.Intent.EXTRA_SUBJECT, "Official Account Registration - PerformEx")
                                        putExtra(android.content.Intent.EXTRA_TEXT, "Welcome to PerformEx! Please sign up with your email: $email")
                                    }
                                    context.startActivity(android.content.Intent.createChooser(fallbackIntent, "Share via"))
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send Email")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        onBack()
                    }
                ) {
                    Text("Done")
                }
            }
        )
    }
}
