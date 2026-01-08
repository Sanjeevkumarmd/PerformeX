package com.performex.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow

data class NotificationItem(
    val id: Int,
    val title: String,
    val description: String,
    val time: String,
    val type: NotificationType,
    val isRead: Boolean
)

enum class NotificationType {
    TASK, HR, ATTENDANCE, SYSTEM
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository
) {
    val currentUser = authRepository.currentUser
    val notificationsFlow = remember(currentUser) {
        if (currentUser != null) {
            firestoreRepository.getNotificationsFlow(currentUser.uid)
        } else {
            kotlinx.coroutines.flow.flowOf(emptyList())
        }
    }
    
    val notificationsList by notificationsFlow.collectAsState(initial = emptyList())
    
    // Mark all as read AND ensure data exists when screen opens
    LaunchedEffect(currentUser, notificationsList.size) {
        if (currentUser != null) {
            firestoreRepository.markAllNotificationsAsRead(currentUser.uid)
            
            // If empty, force seed immediately so user sees data
            if (notificationsList.isEmpty()) {
            // If empty, force seed immediately so user sees data
            // if (notificationsList.isEmpty()) {
            //    firestoreRepository.seedDemoNotifications(currentUser.uid)
            // }
            }
        }
    }
    
    // Map Firestore Notification to UI NotificationItem
    val notifications = remember(notificationsList) {
        notificationsList.map { notif ->
            // Calculate relative time
            val now = System.currentTimeMillis()
            val diff = now - notif.timestamp
            val timeString = when {
                diff < 60000 -> "Just now"
                diff < 3600000 -> "${diff / 60000}m ago"
                diff < 86400000 -> "${diff / 3600000}h ago"
                diff < 172800000 -> "Yesterday"
                else -> "${diff / 86400000}d ago"
            }

            NotificationItem(
                id = notif.id.hashCode(), // Use hashCode for Int ID or change NotificationItem ID to String
                title = notif.title,
                description = notif.message,
                time = timeString,
                type = when(notif.type) {
                    "Task" -> NotificationType.TASK
                    "Leave" -> NotificationType.HR
                    "Attendance" -> NotificationType.ATTENDANCE
                    else -> NotificationType.SYSTEM
                },
                isRead = notif.isRead
            )
        }
    }

    val groupedNotifications = notifications.groupBy { it.type }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        // Mark all read logic
                    }) {
                        Text("Mark all read", color = PrimaryBlue)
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
        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No notifications", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                groupedNotifications.forEach { (type, items) ->
                    stickyHeader {
                        NotificationHeader(type)
                    }
                    
                    items(items, key = { it.id }) { notification ->
                        SwipeToDismissNotificationItem(
                            notification = notification,
                            onDismiss = {
                                // Dismiss logic
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationHeader(type: NotificationType) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = type.name,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = getNotificationIcon(type),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDismissNotificationItem(
    notification: NotificationItem,
    onDismiss: () -> Unit
) {
    val dismissState = rememberDismissState(
        confirmValueChange = {
            if (it == DismissValue.DismissedToStart || it == DismissValue.DismissedToEnd) {
                onDismiss()
                true
            } else false
        }
    )

    SwipeToDismiss(
        state = dismissState,
        background = {
            val color = if (dismissState.dismissDirection == DismissDirection.StartToEnd) SuccessGreen else ErrorRed
            val alignment = if (dismissState.dismissDirection == DismissDirection.StartToEnd) Alignment.CenterStart else Alignment.CenterEnd
            val icon = if (dismissState.dismissDirection == DismissDirection.StartToEnd) Icons.Default.Check else Icons.Default.Delete

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color, RoundedCornerShape(12.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = alignment
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        },
        dismissContent = {
            Card(
                colors = CardDefaults.cardColors(containerColor = if (notification.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Icon
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(getNotificationColor(notification.type).copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = getNotificationIcon(notification.type),
                            contentDescription = null,
                            tint = getNotificationColor(notification.type)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Content
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(notification.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            if (!notification.isRead) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(PrimaryBlue, CircleShape)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(notification.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(notification.time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                    }
                }
            }
        }
    )
}

@Composable
fun getNotificationIcon(type: NotificationType): androidx.compose.ui.graphics.vector.ImageVector {
    return when (type) {
        NotificationType.TASK -> Icons.Default.Assignment
        NotificationType.HR -> Icons.Default.Campaign
        NotificationType.ATTENDANCE -> Icons.Default.AccessTime
        NotificationType.SYSTEM -> Icons.Default.Settings
    }
}

@Composable
fun getNotificationColor(type: NotificationType): Color {
    return when (type) {
        NotificationType.TASK -> PrimaryBlue
        NotificationType.HR -> SecondaryPurple
        NotificationType.ATTENDANCE -> WarningYellow
        NotificationType.SYSTEM -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}
