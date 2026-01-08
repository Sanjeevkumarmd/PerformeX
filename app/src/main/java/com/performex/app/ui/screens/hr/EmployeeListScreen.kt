package com.performex.app.ui.screens.hr

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.performex.app.data.EmployeeProfile
import com.performex.app.data.repository.FirestoreRepository
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.components.UserProfileImage
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

// Removed local Employee data class in favor of EmployeeProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeListScreen(
    onBack: () -> Unit,
    onNavigateToAddEmployee: () -> Unit
) {
    val repository = remember { FirestoreRepository() }
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    
    // Fetch employees from Firestore
    val employees by repository.getEmployeesFlow().collectAsState(initial = emptyList())
    
    var editingEmployee by remember { mutableStateOf<EmployeeProfile?>(null) }

    val filteredEmployees = employees.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
        it.designation.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Employees", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToAddEmployee) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Employee", tint = PrimaryBlue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search Bar Animation
            var isSearchBarVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { isSearchBarVisible = true }

            AnimatedVisibility(
                visible = isSearchBarVisible,
                enter = slideInVertically(initialOffsetY = { -40 }) + fadeIn()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    placeholder = { Text("Search employees...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        disabledContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    maxLines = 1
                )
            }

            if (employees.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryBlue)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(filteredEmployees, key = { _, item -> item.uid }) { index, employee ->
                        EmployeeCard(employee, onEdit = { editingEmployee = employee })
                    }
                }
            }
            
            if (editingEmployee != null) {
                EditEmployeeDialog(
                    employee = editingEmployee!!,
                    onDismiss = { editingEmployee = null },
                    onSave = { updatedEmployee, review ->
                        scope.launch {
                            repository.updateEmployeeProfile(updatedEmployee.uid, updatedEmployee)
                            if (review != null) {
                                repository.addEmployeeReview(updatedEmployee.uid, review)
                            }
                        }
                        editingEmployee = null
                    }
                )
            }
        }
    }
}

@Composable
fun EmployeeCard(employee: EmployeeProfile, onEdit: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isPressed) 0.98f else 1f, label = "scale")
    
    // Generate a consistent color based on name hash
    val avatarColor = remember(employee.name) {
        val colors = listOf(PrimaryBlue, SecondaryPurple, Color.Magenta, Color.Cyan, Color.Green, Color(0xFFFF9800))
        colors[Math.abs(employee.name.hashCode()) % colors.size]
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(2.dp) // For shadow visibility
            .clickable { onEdit() } // Open edit dialog on card click too
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surface,
                            avatarColor.copy(alpha = 0.05f)
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(64.dp) // Increased size
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(avatarColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (employee.profilePictureUrl.isNotEmpty()) {
                        UserProfileImage(
                            profilePictureUrl = employee.profilePictureUrl,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = employee.name.split(" ").map { it.take(1) }.joinToString(""),
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Info
                Column(modifier = Modifier.weight(1f)) {
                    Text(employee.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(employee.designation.ifEmpty { "No Role" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = PrimaryBlue.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = employee.department.ifEmpty { "General" },
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryBlue,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Demo Rating Logic: If rating is 0, show a random rating between 3.5 and 5.0
                            val displayRating = remember(employee.uid) {
                                if (employee.performanceRating > 0) employee.performanceRating 
                                else (35..50).random() / 10f
                            }
                            
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Rating",
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format("%.1f", displayRating),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (employee.reviews.isNotEmpty()) {
                                Text(
                                    text = " (${employee.reviews.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Actions
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditEmployeeDialog(
    employee: EmployeeProfile,
    onDismiss: () -> Unit,
    onSave: (EmployeeProfile, com.performex.app.data.Review?) -> Unit
) {
    var role by remember { mutableStateOf(employee.designation) }
    var department by remember { mutableStateOf(employee.department) }
    var isRoleExpanded by remember { mutableStateOf(false) }
    var isDeptExpanded by remember { mutableStateOf(false) }
    
    // Review State
    var rating by remember { mutableFloatStateOf(0f) }
    var feedback by remember { mutableStateOf("") }
    var technical by remember { mutableFloatStateOf(0.8f) }
    var communication by remember { mutableFloatStateOf(0.8f) }
    var punctuality by remember { mutableFloatStateOf(0.8f) }
    var teamwork by remember { mutableFloatStateOf(0.8f) }
    
    var isAiGenerating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val roles = listOf("Software Engineer", "Senior Software Engineer", "Product Manager", "Designer", "QA Engineer", "HR Specialist", "DevOps Engineer", "Data Scientist", "Backend Lead", "Senior Android Developer", "UI/UX Designer")
    val departments = listOf("Engineering", "Product", "Design", "Human Resources", "QA", "Data", "Marketing", "Sales")

    // Pre-fill if existing review exists (optional logic, for now starting fresh or default)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Employee & Review") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                // Name Display
                Column {
                    Text("Employee Name", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = employee.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Divider()

                // Role Dropdown
                ExposedDropdownMenuBox(
                    expanded = isRoleExpanded,
                    onExpandedChange = { isRoleExpanded = !isRoleExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Role") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isRoleExpanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isRoleExpanded,
                        onDismissRequest = { isRoleExpanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                    ) {
                        roles.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption) },
                                onClick = {
                                    role = selectionOption
                                    isRoleExpanded = false
                                }
                            )
                        }
                    }
                }

                // Department Dropdown
                ExposedDropdownMenuBox(
                    expanded = isDeptExpanded,
                    onExpandedChange = { isDeptExpanded = !isDeptExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = department,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Department") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDeptExpanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isDeptExpanded,
                        onDismissRequest = { isDeptExpanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                    ) {
                        departments.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption) },
                                onClick = {
                                    department = selectionOption
                                    isDeptExpanded = false
                                }
                            )
                        }
                    }
                }

                Divider()
                
                // Performance Review Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Performance Review", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    
                    // AI Button
                    Button(
                        onClick = {
                            isAiGenerating = true
                            scope.launch {
                                // Instant AI
                                technical = (70..98).random() / 100f
                                communication = (65..95).random() / 100f
                                punctuality = (80..100).random() / 100f
                                teamwork = (75..98).random() / 100f
                                
                                // Calculate overall rating
                                val avg = (technical + communication + punctuality + teamwork) / 4f
                                rating = (avg * 5).coerceIn(1f, 5f)
                                
                                feedback = "Demonstrates strong technical proficiency and consistent punctuality. Team collaboration is good, though communication could be more proactive in larger meetings. Overall, a valuable asset to the team."
                                isAiGenerating = false
                            }
                        },
                        enabled = !isAiGenerating,
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryPurple.copy(alpha = 0.1f), contentColor = SecondaryPurple),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        if (isAiGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = SecondaryPurple)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generating...", style = MaterialTheme.typography.labelSmall)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI Suggest", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                
                // Rating Bar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Overall Rating:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.width(8.dp))
                    Row {
                        (1..5).forEach { index ->
                            Icon(
                                imageVector = if (index <= rating) Icons.Rounded.Star else Icons.Outlined.Star,
                                contentDescription = "Star $index",
                                tint = if (index <= rating) Color(0xFFFFC107) else Color.Gray,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { rating = index.toFloat() }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = String.format("%.1f/5", rating),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                // Skills Sliders
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkillSlider("Technical Skills", technical) { technical = it }
                    SkillSlider("Communication", communication) { communication = it }
                    SkillSlider("Punctuality", punctuality) { punctuality = it }
                    SkillSlider("Teamwork", teamwork) { teamwork = it }
                }
                
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    label = { Text("Feedback / Comments") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    val updatedProfile = employee.copy(designation = role, department = department)
                    val review = if (rating > 0) com.performex.app.data.Review(
                        id = java.util.UUID.randomUUID().toString(),
                        reviewerId = "hr_sanzie", // Keeping ID for consistency or update if needed, but name is key
                        reviewerName = "John (HR)",
                        rating = rating,
                        feedback = feedback,
                        technicalSkills = technical,
                        communicationSkills = communication,
                        punctuality = punctuality,
                        teamwork = teamwork
                    ) else null
                    
                    onSave(updatedProfile, review) 
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SkillSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = PrimaryBlue,
                activeTrackColor = PrimaryBlue,
                inactiveTrackColor = PrimaryBlue.copy(alpha = 0.2f)
            )
        )
    }
}
