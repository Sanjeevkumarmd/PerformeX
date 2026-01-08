package com.performex.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.font.FontWeight
import com.performex.app.data.AppThemeMode
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToAIAssistant: () -> Unit,

    onNavigateToChat: () -> Unit,
    onNavigateToAnnouncements: () -> Unit,
    onNavigateToTicTacToe: () -> Unit,
    onNavigateToPerformance: () -> Unit, // Added parameter
    onNavigateToLeave: () -> Unit, // Added parameter
    onNavigateToChangePassword: () -> Unit,
    onNavigateToHelpCenter: () -> Unit,
    onNavigateToAbout: () -> Unit,
    // onNavigateToDigitalID: () -> Unit, // Removed
    currentTheme: AppThemeMode,
    onThemeChange: (AppThemeMode) -> Unit,
    onLogout: () -> Unit,
    userPreferences: com.performex.app.data.UserPreferences // Added parameter
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var zenModeDuration by rememberSaveable { mutableIntStateOf(25) }
    
    Scaffold(
        bottomBar = {
            if (selectedTab != 5) {
                BottomNavBar(selectedTab = selectedTab, onTabSelected = { selectedTab = it })
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn() + slideInVertically { it / 10 } with fadeOut() + slideOutVertically { -it / 10 }
                },
                label = "TabTransition"
            ) { tab ->
                when (tab) {
                    0 -> EmployeeDashboardScreen(
                        authRepository = com.performex.app.data.repository.AuthRepository(),
                        firestoreRepository = com.performex.app.data.repository.FirestoreRepository(),
                        onNavigateToProfile = { selectedTab = 4 },
                        onNavigateToAttendance = { selectedTab = 2 },
                        onNavigateToTasks = { selectedTab = 1 },
                        onNavigateToPerformance = onNavigateToPerformance,
                        onNavigateToLeave = onNavigateToLeave,
                        onNavigateToNotifications = onNavigateToNotifications,

                        onNavigateToChat = onNavigateToChat,
                        onNavigateToAnnouncements = onNavigateToAnnouncements,
                        onNavigateToTicTacToe = onNavigateToTicTacToe,
                        onNavigateToAIAssistant = onNavigateToAIAssistant,
                        onNavigateToZenMode = { minutes ->
                            zenModeDuration = minutes
                            selectedTab = 5
                        },
                        userPreferences = userPreferences // Pass to dashboard
                    )
                    1 -> TasksScreen(
                        onBack = { selectedTab = 0 },
                        authRepository = com.performex.app.data.repository.AuthRepository(),
                        firestoreRepository = com.performex.app.data.repository.FirestoreRepository()
                    )
                    2 -> AttendanceScreen(
                        onBack = { selectedTab = 0 },
                        authRepository = com.performex.app.data.repository.AuthRepository(),
                        firestoreRepository = com.performex.app.data.repository.FirestoreRepository()
                    )
                    3 -> SalaryScreen(onBack = { selectedTab = 0 })
                    4 -> ProfileScreen(
                        currentTheme = currentTheme,
                        onThemeChange = onThemeChange,
                        onLogout = onLogout,
                        onBack = { selectedTab = 0 },
                        onNavigateToChangePassword = onNavigateToChangePassword,
                        onNavigateToHelpCenter = onNavigateToHelpCenter,
                        onNavigateToAbout = onNavigateToAbout,
                        // onNavigateToDigitalID = onNavigateToDigitalID,
                        authRepository = com.performex.app.data.repository.AuthRepository(),
                        firestoreRepository = com.performex.app.data.repository.FirestoreRepository()
                    )
                    5 -> com.performex.app.ui.components.ZenModeScreen(
                        durationMinutes = zenModeDuration,
                        onExit = { selectedTab = 0 },
                        onComplete = { minutes ->
                            // TODO: Update streak/rewards
                            selectedTab = 0 
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    val items = listOf(
        BottomNavItem("Home", Icons.Default.Home, PrimaryBlue),
        BottomNavItem("Tasks", Icons.Default.Assignment, SecondaryPurple),
        BottomNavItem("Attendance", Icons.Default.Schedule, SuccessGreen),
        BottomNavItem("Payroll", Icons.Default.CurrencyRupee, WarningYellow),
        BottomNavItem("Profile", Icons.Default.Person, Color.Gray)
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 16.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = selectedTab == index
                
                // Unique Animations
                val scale by animateFloatAsState(
                    targetValue = if (isSelected && index == 0) 1.2f else 1.0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                )
                
                val rotation by animateFloatAsState(
                    targetValue = if (isSelected) {
                        when (index) {
                            1 -> 15f // Wiggle for Tasks
                            2 -> 360f // Spin for Attendance
                            else -> 0f
                        }
                    } else 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessLow)
                )

                // Coin Spin Effect (Rotation Y) for Payroll
                val rotationY by animateFloatAsState(
                    targetValue = if (isSelected && index == 3) 360f else 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessLow)
                )

                val offsetY by animateFloatAsState(
                    targetValue = if (isSelected && index == 3) -10f else 0f, 
                    animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTabSelected(index) }
                        .padding(12.dp) // Increased padding
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) item.color else Color.LightGray,
                        modifier = Modifier
                            .size(32.dp) // Increased size
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                rotationZ = rotation
                                this.rotationY = rotationY
                                translationY = offsetY
                            }
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) item.color else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp, // Increased size
                        maxLines = 1
                    )

                    if (isSelected) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .background(item.color, CircleShape)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(8.dp)) // Placeholder for alignment
                    }
                }
            }
        }
    }
}

data class BottomNavItem(val label: String, val icon: ImageVector, val color: Color)
