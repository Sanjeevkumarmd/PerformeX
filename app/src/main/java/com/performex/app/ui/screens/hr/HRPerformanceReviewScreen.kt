package com.performex.app.ui.screens.hr

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.performex.app.ui.components.PerformExCard
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow

data class ReviewEmployee(
    val id: Int,
    val name: String,
    val role: String,
    val department: String,
    val avatarColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRPerformanceReviewScreen(onBack: () -> Unit) {
    var selectedDepartment by remember { mutableStateOf("Engineering") }
    var showDeptMenu by remember { mutableStateOf(false) }
    val departments = listOf("Engineering", "Product", "Design", "HR", "Sales")

    val employees = remember {
        listOf(
            ReviewEmployee(1, "John Doe", "Software Engineer", "Engineering", PrimaryBlue),
            ReviewEmployee(2, "David Brown", "QA Engineer", "Engineering", SuccessGreen),
            ReviewEmployee(3, "Jane Smith", "Product Manager", "Product", SecondaryPurple),
            ReviewEmployee(4, "Mike Johnson", "Designer", "Design", WarningYellow)
        )
    }

    val filteredEmployees = employees.filter { it.department == selectedDepartment }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Performance Reviews", fontWeight = FontWeight.Bold) },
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
            // Department Picker
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
                    .shadow(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showDeptMenu = true }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Department", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(selectedDepartment, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Department", tint = PrimaryBlue)
                }
                DropdownMenu(
                    expanded = showDeptMenu,
                    onDismissRequest = { showDeptMenu = false }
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

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(filteredEmployees) { index, employee ->
                    // Staggered Entry Animation
                    val visibleState = remember { MutableTransitionState(false).apply { targetState = true } }
                    
                    AnimatedVisibility(
                        visibleState = visibleState,
                        enter = slideInVertically(
                            initialOffsetY = { 50 },
                            animationSpec = tween(durationMillis = 300, delayMillis = index * 100)
                        ) + fadeIn(animationSpec = tween(durationMillis = 300, delayMillis = index * 100))
                    ) {
                        EmployeeReviewCard(employee)
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeeReviewCard(employee: ReviewEmployee) {
    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }
    var showAISummary by remember { mutableStateOf(false) }

    PerformExCard {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(4.dp, CircleShape)
                    .background(employee.avatarColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = employee.name.split(" ").map { it.take(1) }.joinToString(""),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(employee.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(employee.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(16.dp))

        // Rating
        Text("Performance Rating", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..5).forEach { star ->
                val scale by animateFloatAsState(
                    targetValue = if (star == rating) 1.2f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                )
                
                Icon(
                    imageVector = if (star <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = null,
                    tint = if (star <= rating) WarningYellow else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier
                        .size(32.dp)
                        .scale(scale)
                        .clickable { 
                            rating = star
                            showAISummary = true
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tags
        Text("Key Attributes", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SuggestionChip(
                onClick = {}, 
                label = { Text("Reliable") },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            )
            SuggestionChip(
                onClick = {}, 
                label = { Text("Team Player") },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            )
            SuggestionChip(
                onClick = {}, 
                label = { Text("Proactive") },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Comment
        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text("Additional Comments") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
        )

        // AI Summary
        AnimatedVisibility(
            visible = showAISummary,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    SecondaryPurple.copy(alpha = 0.1f),
                                    PrimaryBlue.copy(alpha = 0.05f)
                                )
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(1.dp, SecondaryPurple.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                ) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SecondaryPurple, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "AI Insight",
                                style = MaterialTheme.typography.labelMedium,
                                color = SecondaryPurple,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Based on a $rating-star rating, ${employee.name} is performing ${if(rating > 3) "above expectations" else "within expectations"}. Consider discussing career growth opportunities.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
