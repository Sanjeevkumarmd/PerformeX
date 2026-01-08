package com.performex.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.alpha
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Games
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
import com.performex.app.ui.components.*
import com.performex.app.ui.components.UserProfileImage
import com.performex.app.ui.theme.*
import androidx.compose.ui.graphics.Brush
import kotlin.math.absoluteValue

import com.performex.app.data.Task
import com.performex.app.ui.components.TaskItem
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.async

@Composable
fun EmployeeDashboardScreen(
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository,
    onNavigateToProfile: () -> Unit,
    onNavigateToAttendance: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToPerformance: () -> Unit,
    onNavigateToLeave: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToAIAssistant: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToTicTacToe: () -> Unit,
    onNavigateToZenMode: (Int) -> Unit,
    onNavigateToAnnouncements: () -> Unit,
    userPreferences: com.performex.app.data.UserPreferences // Added parameter
) {
    var visible by remember { mutableStateOf(false) }
    var showFocusDialog by remember { mutableStateOf(false) }
    var userName by remember { mutableStateOf("User") }
    var userRole by remember { mutableStateOf("Employee") }
    var userProfilePictureUrl by remember { mutableStateOf("") }
    val tasks = remember { mutableStateListOf<Task>() }

    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope() // Added scope

    var attendancePercentage by remember { mutableFloatStateOf(0f) }
    val productivityDataPoints = remember { mutableStateListOf<Float>() }

    var leaveBalance by remember { mutableIntStateOf(12) }
    
    // Notification Logic
    val currentUser = authRepository.currentUser
    val notifications by firestoreRepository.getNotificationsFlow(currentUser?.uid ?: "").collectAsState(initial = emptyList())
    val unreadNotificationCount = notifications.count { !it.isRead }

    // Announcements Logic
    val announcements by firestoreRepository.getAnnouncementsFlow().collectAsState(initial = emptyList())
    val latestAnnouncement = announcements.firstOrNull()

    val infiniteTransition = rememberInfiniteTransition(label = "ai_sparkle")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    // Local state to control banner visibility
    var isBannerVisible by remember { mutableStateOf(false) }

    LaunchedEffect(latestAnnouncement) {
        if (latestAnnouncement != null) {
            val lastSeenId = userPreferences.getLastSeenAnnouncementId()
            if (lastSeenId != latestAnnouncement.id) {
                isBannerVisible = true
                delay(3000)
                isBannerVisible = false
                userPreferences.saveLastSeenAnnouncementId(latestAnnouncement.id)
            }
        }
    }

    LaunchedEffect(Unit) {
        visible = true
        if (currentUser != null) {
            try {
                // Parallelize data fetching for faster loading
                val userDeferred = async { firestoreRepository.getUser(currentUser.uid) }
                val tasksDeferred = async { firestoreRepository.getTasksForUser(currentUser.uid) }
                val attendanceDeferred = async { firestoreRepository.getWeeklyAttendance(currentUser.uid) }
                val completedTasksDeferred = async { firestoreRepository.getCompletedTasksLastWeek(currentUser.uid) }

                // Await all results
                val user = userDeferred.await()
                val fetchedTasks = tasksDeferred.await()
                val weeklyAttendance = attendanceDeferred.await()
                val completedTasks = completedTasksDeferred.await()

                // Update UI State
                if (user != null) {
                    userName = user.name
                    userProfilePictureUrl = user.profilePictureUrl
                    userRole = if (user is com.performex.app.data.EmployeeProfile && user.designation.isNotEmpty()) {
                        leaveBalance = if (user.leaveBalance == 0) 12 else user.leaveBalance
                        user.designation
                    } else {
                        user.role.name
                    }
                }
                
                tasks.clear()
                tasks.addAll(fetchedTasks.take(3))

                val daysAttended = weeklyAttendance.size
                attendancePercentage = (daysAttended / 5f).coerceIn(0f, 1f)
                
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        } else {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            ProfileHeader(
                name = userName,
                role = userRole,
                profilePictureUrl = userProfilePictureUrl,
                onClick = onNavigateToProfile,
                onNotificationClick = onNavigateToNotifications,
                onChatClick = onNavigateToChat,
                notificationCount = unreadNotificationCount,
                onAnnouncementClick = onNavigateToAnnouncements
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(300)) + slideInVertically(initialOffsetY = { 20 })
                    ) {
                        com.performex.app.ui.components.DailyPulseWidget()
                    }
                }



                if (latestAnnouncement != null) {
                    item {
                        AnimatedVisibility(
                            visible = visible && isBannerVisible,
                            enter = fadeIn(tween(320)) + slideInVertically(initialOffsetY = { 20 }),
                            exit = fadeOut(tween(500)) + slideOutVertically(targetOffsetY = { -20 })
                        ) {
                            AnnouncementsBanner(
                                announcement = latestAnnouncement,
                                onClick = onNavigateToAnnouncements
                            )
                        }
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(350)) + slideInVertically(initialOffsetY = { 20 })
                    ) {
                        QuickActionsRow(
                            onCheckInClick = onNavigateToAttendance,
                            onTasksClick = onNavigateToTasks,
                            onLeaveClick = onNavigateToLeave,
                            onGameClick = onNavigateToTicTacToe
                        )
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                UpcomingEventsCard()
                            }
                            Box(modifier = Modifier.weight(0.8f)) {
                                ZenModeCard(onClick = { showFocusDialog = true })
                            }
                        }
                    }
                }
                
                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(450)) + slideInVertically(initialOffsetY = { 20 })
                    ) {
                        StatsRow(
                            leaveBalance = leaveBalance,
                            onPerformanceClick = onNavigateToPerformance,
                            onLeaveClick = onNavigateToLeave
                        )
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(500)) + slideInVertically(initialOffsetY = { 20 })
                    ) {
                         AIAssistantCard(
                            onClick = onNavigateToAIAssistant,
                            modifier = Modifier.alpha(alpha)
                        )
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(550)) + slideInVertically(initialOffsetY = { 20 })
                    ) {
                        TodaysTasks(
                            tasks = tasks, 
                            onViewAllClick = onNavigateToTasks,
                            onTaskStatusChange = { task, newStatus ->
                                scope.launch {
                                    // Update status directly with the string
                                    val updatedTask = task.copy(status = newStatus, progress = if (newStatus == "Completed") 1.0f else task.progress)
                                    firestoreRepository.updateTask(updatedTask)
                                    
                                    val index = tasks.indexOfFirst { it.id == task.id }
                                    if (index != -1) {
                                        tasks[index] = updatedTask
                                    }
                                }
                            }
                        )
                    }
                }
            
                // Announcements Banner Removed from bottom

            }
            
            if (showFocusDialog) {
                com.performex.app.ui.components.FocusSelectionDialog(
                    onStartFocus = { minutes ->
                        showFocusDialog = false
                        onNavigateToZenMode(minutes)
                    },
                    onDismiss = { showFocusDialog = false }
                )
            }


        }
    }
}

@Composable
fun ProfileHeader(
    name: String, 
    role: String, 
    profilePictureUrl: String, 
    onClick: () -> Unit, 
    onNotificationClick: () -> Unit, 
    onChatClick: () -> Unit,
    notificationCount: Int,
    onAnnouncementClick: () -> Unit
) {
    // We use a Card but handle clicks manually to avoid conflict with icons
    PerformExCard(onClick = {}) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Info Section - Clickable
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(getGradientForName(name)),
                    contentAlignment = Alignment.Center
                ) {
                    UserProfileImage(
                        profilePictureUrl = profilePictureUrl,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(role, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
            
            // Icons Section - Separate from Profile Click
            Row(verticalAlignment = Alignment.CenterVertically) {
                
                // Announcement Icon
                Box(modifier = Modifier.clickable(onClick = onAnnouncementClick)) {
                    Icon(Icons.Default.Campaign, contentDescription = "Announcements", tint = Color.Gray)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 2.dp, y = (-2).dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))

                // Notification Icon with Badge
                Box(modifier = Modifier.clickable(onClick = onNotificationClick)) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.Gray)
                    if (notificationCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color.Red),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (notificationCount > 9) "9+" else notificationCount.toString(), 
                                color = Color.White, 
                                style = MaterialTheme.typography.labelSmall, 
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionsRow(onCheckInClick: () -> Unit, onTasksClick: () -> Unit, onLeaveClick: () -> Unit, onGameClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp) // Reduced spacing to fit
    ) {
        QuickActionButton("Check In", Icons.Default.Login, SuccessGreen, onCheckInClick, Modifier.weight(1f))
        QuickActionButton("Tasks", Icons.Default.Assignment, PrimaryBlue, onTasksClick, Modifier.weight(1f))
        QuickActionButton("Leave", Icons.Default.EventBusy, WarningYellow, onLeaveClick, Modifier.weight(1f))
        // Game button removed as per cleanup plan
    }
}

@Composable
fun QuickActionButton(label: String, icon: ImageVector, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.1f), contentColor = color),
        elevation = ButtonDefaults.buttonElevation(0.dp),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp) // Reduced padding
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
             Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
             Spacer(modifier = Modifier.height(4.dp))
             Text(
                text = label, 
                fontSize = 10.sp, // Reduced font size
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun UpcomingEventsCard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    PerformExCard(
        onClick = {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://meet.google.com/yys-ipoz-hbv"))
            context.startActivity(intent)
        }
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Event, contentDescription = null, tint = SecondaryPurple, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Team Sync Meeting", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Tap to join", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
    }
}

@Composable
fun ZenModeCard(onClick: () -> Unit) {
    PerformExCard(onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Zen Mode", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun StatsRow(leaveBalance: Int, onPerformanceClick: () -> Unit, onLeaveClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PerformExCard(
            modifier = Modifier.weight(1f),
            onClick = onLeaveClick
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Leave Balance", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Text("$leaveBalance Days", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = PrimaryBlue)
            }
        }

        PerformExCard(
            modifier = Modifier.weight(1f),
            onClick = onPerformanceClick
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Performance", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = WarningYellow, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("4.8/5", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PayrollCard(onClick: () -> Unit, iconModifier: Modifier = Modifier) {
    PerformExCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AttachMoney, contentDescription = null, tint = SuccessGreen, modifier = iconModifier)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("My Payroll", style = MaterialTheme.typography.labelLarge, color = SuccessGreen, fontWeight = FontWeight.Bold)
                Text(
                    "Your December salary slip is ready. View details and download PDF.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun TodaysTasks(
    tasks: List<Task>, 
    onViewAllClick: () -> Unit,
    onTaskStatusChange: (Task, String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Today's Tasks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TextButton(onClick = onViewAllClick) {
                Text("View All", color = PrimaryBlue)
            }
        }
        
        if (tasks.isEmpty()) {
            Text("No tasks for today.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        } else {
            tasks.forEach { task ->
                TaskItem(
                    task = task, 
                    showAssignee = false,
                    onStatusChange = { newStatus ->
                        onTaskStatusChange(task, newStatus)
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}



@Composable
fun AnnouncementsBanner(announcement: com.performex.app.data.Announcement, onClick: () -> Unit) {
    // Custom card for colored background
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (announcement.priority == "High") ErrorRed else SecondaryPurple
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Campaign, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(announcement.title, color = Color.White, fontWeight = FontWeight.Bold)
                if (announcement.priority == "High") {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.PriorityHigh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                announcement.message,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AIAssistantCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AI Assistant",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Ask about policies, tasks, or just chat!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "AI Assistant",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = modifier.size(32.dp)
            )
        }
    }
}
