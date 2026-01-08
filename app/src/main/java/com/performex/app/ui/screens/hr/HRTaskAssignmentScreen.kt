package com.performex.app.ui.screens.hr

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRTaskAssignmentScreen(onBack: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var assignType by remember { mutableStateOf("Employee") } // Employee or Department
    var assignee by remember { mutableStateOf("John Doe") }
    var department by remember { mutableStateOf("Engineering") }
    var deadline by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    
    var assigneeExpanded by remember { mutableStateOf(false) }
    var departmentExpanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }
    
    var showSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(showSuccess) {
        if (showSuccess) {
            // Instant back
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task Assignment", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedVisibility(
                    visible = !showSuccess,
                    enter = slideInVertically(initialOffsetY = { 50 }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { -50 }) + fadeOut()
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Title
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Task Title") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryBlue,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                )
                            )

                            // Description
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Description") },
                                modifier = Modifier.fillMaxWidth().height(100.dp),
                                maxLines = 3,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryBlue,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            
                            // Assign Type Toggle
                            AnimatedContent(targetState = assignType, label = "AssigneeType") { type ->
                                if (type == "Employee") {
                                    ExposedDropdownMenuBox(
                                        expanded = assigneeExpanded,
                                        onExpandedChange = { assigneeExpanded = !assigneeExpanded }
                                    ) {
                                        OutlinedTextField(
                                            value = assignee,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Select Employee") },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = assigneeExpanded) },
                                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                                                focusedBorderColor = PrimaryBlue,
                                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                            ),
                                            modifier = Modifier.menuAnchor().fillMaxWidth()
                                        )
                                        ExposedDropdownMenu(
                                            expanded = assigneeExpanded,
                                            onDismissRequest = { assigneeExpanded = false }
                                        ) {
                                            listOf("John Doe", "Jane Smith", "Mike Johnson").forEach { item ->
                                                DropdownMenuItem(
                                                    text = { Text(item) },
                                                    onClick = {
                                                        assignee = item
                                                        assigneeExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    ExposedDropdownMenuBox(
                                        expanded = departmentExpanded,
                                        onExpandedChange = { departmentExpanded = !departmentExpanded }
                                    ) {
                                        OutlinedTextField(
                                            value = department,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Select Department") },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = departmentExpanded) },
                                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                                                focusedBorderColor = PrimaryBlue,
                                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                            ),
                                            modifier = Modifier.menuAnchor().fillMaxWidth()
                                        )
                                        ExposedDropdownMenu(
                                            expanded = departmentExpanded,
                                            onDismissRequest = { departmentExpanded = false }
                                        ) {
                                            listOf("Engineering", "Design", "Marketing", "HR").forEach { item ->
                                                DropdownMenuItem(
                                                    text = { Text(item) },
                                                    onClick = {
                                                        department = item
                                                        departmentExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Deadline
                            OutlinedTextField(
                                value = deadline,
                                onValueChange = { deadline = it },
                                label = { Text("Deadline (DD/MM/YYYY)") },
                                trailingIcon = { Icon(Icons.Default.CalendarToday, null) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryBlue,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                )
                            )

                            // Priority Dropdown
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
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                                        focusedBorderColor = PrimaryBlue,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = priorityExpanded,
                                    onDismissRequest = { priorityExpanded = false }
                                ) {
                                    listOf("High", "Medium", "Low").forEach { item ->
                                        DropdownMenuItem(
                                            text = { Text(item) },
                                            onClick = {
                                                priority = item
                                                priorityExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Assign Button
                AnimatedVisibility(visible = !showSuccess) {
                    Button(
                        onClick = { showSuccess = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Assign Task", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            // Success Animation Overlay
            AnimatedVisibility(
                visible = showSuccess,
                enter = scaleIn(tween(500)) + fadeIn(tween(500)),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = SuccessGreen,
                        modifier = Modifier.size(100.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Task Assigned Successfully!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
