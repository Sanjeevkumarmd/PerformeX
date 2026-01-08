package com.performex.app.ui.screens.hr

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.data.AppThemeMode
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow

import com.performex.app.data.repository.UserRepository
import com.performex.app.ui.screens.hr.HRPayrollScreen
import com.performex.app.ui.screens.hr.HRAnnouncementScreen

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun HRMainScreen(
    userRepository: UserRepository,
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository,
    onNavigateToDatabase: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToLeaveApprovals: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToDepartments: () -> Unit,
    onNavigateToAddEmployee: () -> Unit,
    currentTheme: AppThemeMode,
    onThemeChange: (AppThemeMode) -> Unit,
    onNavigateToCompanyProfile: () -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onNavigateTo2FA: () -> Unit,
    onNavigateToHelpCenter: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToHRProfile: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            HRBottomNavBar(selectedTab = selectedTab, onTabSelected = { selectedTab = it })
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) togetherWith 
                    fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                },
                label = "HRTabTransition"
            ) { tab ->
                when (tab) {
                    0 -> HRDashboardScreen(
                        authRepository = authRepository,
                        firestoreRepository = firestoreRepository,
                        onLogout = onNavigateToLogin,
                        onNavigateToEmployeeList = { selectedTab = 1 },
                        onNavigateToAttendance = { selectedTab = 2 },
                        onNavigateToTasks = onNavigateToTasks,
                        onNavigateToPayroll = { selectedTab = 3 },
                        onNavigateToLeaveApprovals = onNavigateToLeaveApprovals,
                        onNavigateToSettings = { selectedTab = 4 },
                        onNavigateToNotifications = onNavigateToNotifications,
                        onNavigateToDepartments = onNavigateToDepartments,
                        onNavigateToAnnouncements = { selectedTab = 5 },
                        newsRepository = remember { com.performex.app.data.repository.NewsRepository() }
                    )
                    1 -> EmployeeListScreen(
                        onBack = { selectedTab = 0 },
                        onNavigateToAddEmployee = onNavigateToAddEmployee
                    )
                    2 -> HRAttendanceScreen(onBack = { selectedTab = 0 })
                    3 -> HRPayrollScreen(onBack = { selectedTab = 0 })
                    4 -> HRSettingsScreen(
                        authRepository = authRepository,
                        firestoreRepository = firestoreRepository,
                        onNavigateToDatabase = onNavigateToDatabase,
                        currentTheme = currentTheme,
                        onThemeChange = onThemeChange,
                        onBack = { selectedTab = 0 },
                        onLogout = onNavigateToLogin,
                        onNavigateToCompanyProfile = onNavigateToCompanyProfile,
                        onNavigateToNotifications = onNavigateToNotifications,
                        onNavigateToChangePassword = onNavigateToChangePassword,
                        onNavigateTo2FA = onNavigateTo2FA,
                        onNavigateToHelpCenter = onNavigateToHelpCenter,
                        onNavigateToAbout = onNavigateToAbout,
                        onNavigateToHRProfile = onNavigateToHRProfile
                    )
                    5 -> HRAnnouncementScreen(
                        firestoreRepository = firestoreRepository,
                        onBack = { selectedTab = 0 }
                    )
                }
            }
        }
    }
}

@Composable
fun HRBottomNavBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    val items = listOf(
        HRBottomNavItem("Dashboard", Icons.Rounded.Dashboard, PrimaryBlue),
        HRBottomNavItem("Employees", Icons.Rounded.People, SecondaryPurple),
        HRBottomNavItem("Attendance", Icons.Rounded.DateRange, SuccessGreen),
        HRBottomNavItem("Payroll", Icons.Rounded.AttachMoney, WarningYellow),
        HRBottomNavItem("Settings", Icons.Rounded.Settings, Color.Gray)
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 16.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f), // Slightly less transparent for better contrast
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = selectedTab == index
                
                // Scale animation for icon
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.15f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "scale"
                )

                // Color animation
                val iconColor = if (isSelected) item.color else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null // Remove default ripple for cleaner look
                        ) { onTabSelected(index) }
                        .padding(vertical = 4.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        // Glow effect behind selected icon
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        brush = Brush.radialGradient(
                                            colors = listOf(item.color.copy(alpha = 0.2f), Color.Transparent)
                                        ),
                                        shape = CircleShape
                                    )
                            )
                        }

                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = iconColor,
                            modifier = Modifier.scale(scale)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Label with Fade In/Out
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isSelected,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = item.color,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            // Glowing Indicator Dot
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .shadow(4.dp, CircleShape, spotColor = item.color)
                                    .background(item.color, CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

data class HRBottomNavItem(val label: String, val icon: ImageVector, val color: Color)
