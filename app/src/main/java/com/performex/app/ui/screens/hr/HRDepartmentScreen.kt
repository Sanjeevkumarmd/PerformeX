package com.performex.app.ui.screens.hr

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow
import com.performex.app.ui.components.PerformExCard

data class Department(
    val id: Int,
    val name: String,
    val headCount: Int,
    val budgetTotal: String,
    val budgetUsed: Float, // 0.0 to 1.0
    val leadName: String,
    val activeProjects: Int,
    val performanceScore: Float, // 0.0 to 5.0
    val color: Color
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRDepartmentScreen(onBack: () -> Unit) {
    var departments by remember {
        mutableStateOf(
            listOf(
                Department(1, "Engineering", 45, "₹ 1.2Cr", 0.75f, "Amit Verma", 8, 4.8f, PrimaryBlue),
                Department(2, "Design", 12, "₹ 40L", 0.45f, "Sara Khan", 4, 4.9f, SecondaryPurple),
                Department(3, "Marketing", 20, "₹ 60L", 0.60f, "Rahul Roy", 6, 4.5f, WarningYellow),
                Department(4, "HR", 8, "₹ 25L", 0.30f, "Priya Singh", 2, 4.7f, SuccessGreen)
            )
        )
    }
    var editingDepartment by remember { mutableStateOf<Department?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Departments", fontWeight = FontWeight.Bold) },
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryBlue,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Department")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(departments, key = { it.id }) { dept ->
                DepartmentCard(dept, onEdit = { editingDepartment = dept })
            }
        }
    }

    if (showAddDialog) {
        AddDepartmentDialog(
            existingDepartments = departments,
            onDismiss = { showAddDialog = false },
            onAdd = { name, budget ->
                val newId = (departments.maxOfOrNull { it.id } ?: 0) + 1
                // Add with default dummy values for detailed fields
                departments = departments + Department(newId, name, 0, budget, 0f, "TBD", 0, 0f, PrimaryBlue)
                showAddDialog = false
            }
        )
    }
    
    if (editingDepartment != null) {
        EditDepartmentDialog(
            department = editingDepartment!!,
            onDismiss = { editingDepartment = null },
            onSave = { newBudget ->
                departments = departments.map { 
                    if (it.id == editingDepartment!!.id) it.copy(budgetTotal = newBudget) else it 
                }
                editingDepartment = null
            }
        )
    }
}

@Composable
fun DepartmentCard(dept: Department, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Icon, Name, Lead
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(dept.color.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dept.name.take(1),
                        color = dept.color,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(dept.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Lead: ${dept.leadName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats Row (Simple)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Group, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${dept.headCount} Employees", style = MaterialTheme.typography.bodyMedium)
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${dept.performanceScore} Rating", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Budget Section (Compact)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Budget: ${dept.budgetTotal}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${(dept.budgetUsed * 100).toInt()}% Used", 
                        style = MaterialTheme.typography.bodySmall, 
                        fontWeight = FontWeight.Bold,
                        color = if (dept.budgetUsed > 0.8f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = dept.budgetUsed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (dept.budgetUsed > 0.8f) MaterialTheme.colorScheme.error else dept.color,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDepartmentDialog(
    existingDepartments: List<Department>,
    onDismiss: () -> Unit, 
    onAdd: (String, String) -> Unit
) {
    // Predefined list of potential departments
    val allDepartments = listOf(
        "Engineering", "Design", "Marketing", "HR", "Sales", "Product", 
        "Finance", "Legal", "Operations", "Customer Support", "IT", "R&D"
    )
    // Filter out departments that already exist
    val availableDepartments = allDepartments.filter { deptName -> 
        existingDepartments.none { it.name.equals(deptName, ignoreCase = true) }
    }

    var name by remember { mutableStateOf(if (availableDepartments.isNotEmpty()) availableDepartments[0] else "") }
    var budget by remember { mutableStateOf("") }
    var isExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Department") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Department Dropdown
                ExposedDropdownMenuBox(
                    expanded = isExpanded,
                    onExpandedChange = { isExpanded = !isExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Department Name") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isExpanded,
                        onDismissRequest = { isExpanded = false }
                    ) {
                        if (availableDepartments.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("All departments added") },
                                onClick = { isExpanded = false }
                            )
                        } else {
                            availableDepartments.forEach { dept ->
                                DropdownMenuItem(
                                    text = { Text(dept) },
                                    onClick = {
                                        name = dept
                                        isExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                
                // Budget Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Budget Allocation", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "₹ ${budget.ifEmpty { "0" }}L",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    var sliderValue by remember { mutableFloatStateOf(0f) }
                    Slider(
                        value = sliderValue,
                        onValueChange = { 
                            sliderValue = it
                            budget = it.toInt().toString()
                        },
                        valueRange = 0f..100f,
                        steps = 19,
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryBlue,
                            activeTrackColor = PrimaryBlue,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                    Text(
                        "Slide to set budget (0 - 100 Lakhs)", 
                        style = MaterialTheme.typography.labelSmall, 
                        color = Color.Gray
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, "₹ ${budget}L") },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                enabled = name.isNotEmpty()
            ) {
                Text("Add")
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
fun EditDepartmentDialog(
    department: Department,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit // Returns new budget string
) {
    // Parse existing budget to float for slider (e.g., "₹ 40L" -> 40f)
    val initialBudgetVal = try {
        department.budgetTotal.replace(Regex("[^0-9]"), "").toFloatOrNull() ?: 0f
    } catch (e: Exception) { 0f }
    
    var budget by remember { mutableStateOf(initialBudgetVal.toInt().toString()) }
    var sliderValue by remember { mutableFloatStateOf(initialBudgetVal) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${department.name} Budget") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Budget Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Budget Allocation", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "₹ ${budget}L",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Slider(
                        value = sliderValue,
                        onValueChange = { 
                            sliderValue = it
                            budget = it.toInt().toString()
                        },
                        valueRange = 0f..100f,
                        steps = 19,
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryBlue,
                            activeTrackColor = PrimaryBlue,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                    Text(
                        "Slide to set budget (0 - 100 Lakhs)", 
                        style = MaterialTheme.typography.labelSmall, 
                        color = Color.Gray
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave("₹ ${budget}L") },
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
