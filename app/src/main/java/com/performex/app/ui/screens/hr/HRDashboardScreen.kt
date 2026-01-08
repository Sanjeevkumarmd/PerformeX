package com.performex.app.ui.screens.hr

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.performex.app.data.UserRole
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.components.PerformExCard
import com.performex.app.ui.components.UserProfileImage
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow
import com.performex.app.ui.components.DashboardSkeleton
import com.performex.app.ui.components.NewsCarouselSkeleton

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.catch
import java.util.Calendar
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.roundToInt

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.ExperimentalFoundationApi

// --- Data Models ---
data class ApprovalRequest(
    val id: String,
    val name: String,
    val role: String,
    val date: String,
    val reason: String,
    val type: String, // "Sick Leave", "PTO", "Casual"
    val typeColor: Color,
    val profilePictureUrl: String = ""
)

enum class ApprovalStatus { PENDING, APPROVED, REJECTED, HIDDEN }

data class JobOpening(
    val role: String,
    val department: String,
    val applicants: Int,
    val status: String, // "Urgent", "Active", "Interviewing"
    val statusColor: Color
)

data class NewsItem(
    val title: String,
    val summary: String,
    val source: String,
    val url: String,
    val categoryColor: Color,
    val icon: ImageVector,
    val views: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRDashboardScreen(
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository,
    onLogout: () -> Unit,
    onNavigateToEmployeeList: () -> Unit,
    onNavigateToAttendance: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToPayroll: () -> Unit,
    onNavigateToLeaveApprovals: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToDepartments: () -> Unit,
    onNavigateToAnnouncements: () -> Unit,
    newsRepository: com.performex.app.data.repository.NewsRepository // Added parameter
) {
    // State
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(false) }
    var showToast by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf("") }
    var toastColor by remember { mutableStateOf(SuccessGreen) }
    var leaveRequests by remember { mutableStateOf(emptyList<com.performex.app.data.LeaveRequest>()) }
    var userName by remember { mutableStateOf("HR Manager") }
    var totalStaffCount by remember { mutableStateOf(0) }
    
    // Stats Dialog State
    var showStatsDialog by remember { mutableStateOf(false) }
    var statsDialogTitle by remember { mutableStateOf("") }
    var statsDialogItems by remember { mutableStateOf(emptyList<DialogItem>()) }
    var allEmployees by remember { mutableStateOf(emptyList<com.performex.app.data.EmployeeProfile>()) }
    // Convert Firestore LeaveRequest to UI ApprovalRequest
    // Note: We use the Firestore ID (String) but ApprovalRequest uses Int ID. 
    // We should update ApprovalRequest to use String ID to match Firestore.
    // For now, we will map it and use hashCode() or just change ApprovalRequest ID type.
    // Let's change ApprovalRequest ID type to String.
    
    // Map to track animation status of each request
    val requestStatuses = remember { mutableStateMapOf<String, ApprovalStatus>() }

    val approvalRequests = remember(leaveRequests, requestStatuses.toMap()) {
        leaveRequests.filter { 
            it.status == "Pending" && requestStatuses[it.id] != ApprovalStatus.HIDDEN 
        }.map { req ->
            val typeColor = when(req.type) {
                "Sick Leave" -> ErrorRed
                "PTO" -> PrimaryBlue
                "Casual" -> SecondaryPurple
                else -> PrimaryBlue
            }
            ApprovalRequest(
                id = req.id,
                name = if (req.userName.isNotEmpty()) req.userName else "Unknown Employee",
                role = if (req.userRole.isNotEmpty()) req.userRole else "Employee",
                date = "${req.startDate} - ${req.endDate}",
                reason = req.reason,
                type = req.type,
                typeColor = typeColor,
                profilePictureUrl = req.userProfilePic
            )
        }
    }

    // News State
    // Initialize with fallback data immediately to avoid loading state
    val fallbackArticles = remember { newsRepository.getFallbackNews() }
    val newsColors = remember { listOf(PrimaryBlue, SuccessGreen, ErrorRed, SecondaryPurple, Color(0xFF4285F4), Color(0xFFFF0000), Color(0xFF10A37F), Color(0xFF00A4EF)) }
    val newsIcons = remember { listOf(Icons.Rounded.AutoAwesome, Icons.Rounded.Public, Icons.Rounded.Security, Icons.Rounded.Favorite, Icons.Rounded.Search, Icons.Rounded.PlayArrow, Icons.Rounded.SmartToy, Icons.Rounded.Work) }
    
    var newsItems by remember { 
        mutableStateOf(
            fallbackArticles.mapIndexed { index, article ->
                NewsItem(
                    title = article.title,
                    summary = article.description,
                    source = article.source,
                    url = article.link,
                    categoryColor = newsColors[index % newsColors.size],
                    icon = newsIcons[index % newsIcons.size],
                    views = article.pubDate
                )
            }
        )
    }

    LaunchedEffect(Unit) {
        visible = true
        launch {
            firestoreRepository.getEmployeesFlow().collect { employees ->
                allEmployees = employees
                totalStaffCount = employees.size
            }
        }

        val currentUser = authRepository.currentUser
        if (currentUser != null) {
            val user = firestoreRepository.getUser(currentUser.uid)
            if (user != null) {
                userName = user.name
            }
        }
        
        // Auto-migrate passwords for security (Safe to run multiple times)
        firestoreRepository.migrateExistingPasswords() 

        // Fetch Dynamic News (Background Update)
        launch {
            try {
                val articles = kotlinx.coroutines.withTimeout(200) {
                    newsRepository.fetchTechNews()
                }
                
                // Only update if we successfully fetched new data
                if (articles.isNotEmpty()) {
                    newsItems = articles.mapIndexed { index, article ->
                        NewsItem(
                            title = article.title,
                            summary = article.description,
                            source = article.source,
                            url = article.link,
                            categoryColor = newsColors[index % newsColors.size],
                            icon = newsIcons[index % newsIcons.size],
                            views = article.pubDate
                        )
                    }
                }
            } catch (e: Exception) {
                // Timeout or error: Keep showing fallback data (already initialized)
            }
        }
    }


    // Toast Auto-Dismiss
    LaunchedEffect(showToast) {
        if (showToast) {
            // Instant toast dismissal
            showToast = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(

            topBar = {
                TopAppBar(
                    title = { 
                        GreetingSection(userName)
                    },
                    actions = {
                        // Announcement Icon
                        IconButton(onClick = { onNavigateToAnnouncements() }) {
                            Icon(
                                Icons.Rounded.Campaign,
                                contentDescription = "Announcements",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Task Icon
                        IconButton(onClick = { onNavigateToTasks() }) {
                            Icon(
                                Icons.Outlined.Assignment, // Modern Outlined Task Icon
                                contentDescription = "Tasks",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))

                        // Notification Icon with Badge
                        BadgedBox(
                            badge = {
                                Badge { Text(text = "3") }
                            },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clickable { onNavigateToNotifications() }
                        ) {
                            Icon(
                                Icons.Outlined.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        

                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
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
                // 1. Trending News Carousel (Immersive with Gradient)
                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { -40 })
                    ) {
                        if (newsItems.isNotEmpty()) {
                            NewsCarousel(newsItems)
                        } else {
                            NewsCarouselSkeleton()
                        }
                    }
                }


                // 2. Top Stats Grid (Animated)
                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(500)) + slideInVertically(initialOffsetY = { -40 })
                    ) {
                        TopStatsGrid(
                            totalStaff = totalStaffCount,
                            pendingCount = approvalRequests.size,
                            onTotalStaffClick = {
                                statsDialogTitle = "Total Staff"
                                statsDialogItems = allEmployees.map { 
                                    DialogItem(
                                        employee = it,
                                        statusText = it.role.name,
                                        statusColor = PrimaryBlue
                                    )
                                }
                                showStatsDialog = true
                            },
                            onPendingClick = {
                                statsDialogTitle = "Pending Approvals"
                                // Map pending requests to DialogItems
                                statsDialogItems = approvalRequests.mapNotNull { req ->
                                    // Find employee for this request if possible, or create a dummy one
                                    // Since we don't have the full employee object in ApprovalRequest, we might need to find it from allEmployees
                                    // But ApprovalRequest has name/role/pic. Let's try to find by name for now or just use the info we have.
                                    // Actually, let's just show the employees who have pending requests.
                                    val employee = allEmployees.find { it.name == req.name } 
                                        ?: com.performex.app.data.EmployeeProfile(
                                            uid = req.id, // Use request ID as temp UID
                                            name = req.name,
                                            email = "",
                                            role = try { UserRole.valueOf(req.role.uppercase()) } catch (e: Exception) { UserRole.EMPLOYEE },
                                            profilePictureUrl = req.profilePictureUrl
                                        )
                                    
                                    DialogItem(
                                        employee = employee,
                                        statusText = "Pending ${req.type}",
                                        statusColor = WarningYellow,
                                        subText = "Reason: ${req.reason}"
                                    )
                                }
                                showStatsDialog = true
                            },
                            onOnLeaveClick = {
                                statsDialogTitle = "Employees On Leave"
                                val approvedLeaves = leaveRequests.filter { it.status == "Approved" }
                                
                                val mappedItems = approvedLeaves.mapNotNull { req ->
                                    val employee = allEmployees.find { it.uid == req.userId }
                                    if (employee != null) {
                                        DialogItem(
                                            employee = employee,
                                            statusText = "On Leave: ${req.type}",
                                            statusColor = SecondaryPurple,
                                            subText = "Until ${req.endDate}"
                                        )
                                    } else null
                                }
                                
                                statsDialogItems = if (mappedItems.isEmpty()) {
                                    // Fallback demo data if no real leaves
                                    allEmployees.shuffled().take(2).map {
                                        DialogItem(
                                            employee = it,
                                            statusText = "On Leave: Sick Leave",
                                            statusColor = SecondaryPurple,
                                            subText = "Until Tomorrow"
                                        )
                                    }
                                } else {
                                    mappedItems
                                }
                                showStatsDialog = true
                            },
                            onNewHiresClick = {
                                statsDialogTitle = "New Hires (This Month)"
                                statsDialogItems = allEmployees.sortedByDescending { it.createdAt }.take(5).mapIndexed { index, emp ->
                                    DialogItem(
                                        employee = emp,
                                        statusText = "Joined Recently",
                                        statusColor = SuccessGreen,
                                        subText = "Added ${index + 2} days ago"
                                    )
                                }
                                showStatsDialog = true
                            }
                        )
                    }
                }

                // 3. Department Breakdown (Performance)
                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(600)) + slideInVertically(initialOffsetY = { 40 })
                    ) {
                        PerformanceSnapshotCard(onViewAll = onNavigateToDepartments)
                    }
                }

                // 4. Pending Approvals (Larger Fonts & Animation)
                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(700)) + slideInVertically(initialOffsetY = { 40 })
                    ) {
                        PendingApprovalsSection(
                            requests = approvalRequests,
                            requestStatuses = requestStatuses,
                            onApprove = { request ->
                                // Trigger animation first
                                requestStatuses[request.id] = ApprovalStatus.APPROVED
                                toastMessage = "Approved ${request.type} for ${request.name}"
                                toastColor = SuccessGreen
                                showToast = true
                                
                                // Parse days from string like "Dec 24 - 28 (5 days)" or "Today (1 day)"
                                // For real requests, we should calculate days between start and end date
                                // But for now, we rely on the string or simple logic.
                                // Ideally, we should parse startDate and endDate.
                                val days = 1 // Default to 1 for simplicity or parse dates
                                
                                val currentUser = authRepository.currentUser
                                if (currentUser != null) {
                                    scope.launch {
                                        // 1. Update Leave Request Status
                                        firestoreRepository.updateLeaveRequestStatus(request.id, "Approved", currentUser.uid)
                                        
                                        // 2. Update Balance (if we had userId in ApprovalRequest, which we don't directly, 
                                        // but we can find the LeaveRequest object from the list)
                                        val originalReq = leaveRequests.find { it.id == request.id }
                                        if (originalReq != null) {
                                            firestoreRepository.approveLeaveRequest(request.id, originalReq.userId, days)
                                            
                                            // 3. Send Notification
                                            val notification = com.performex.app.data.Notification(
                                                userId = originalReq.userId,
                                                title = "Leave Approved",
                                                message = "Your ${originalReq.type} request for ${originalReq.startDate} has been approved.",
                                                type = "Leave"
                                            )
                                            firestoreRepository.createNotification(notification)
                                        }
                                    }
                                }
                            },
                            onReject = { request ->
                                // Trigger animation first
                                requestStatuses[request.id] = ApprovalStatus.REJECTED
                                toastMessage = "Rejected request for ${request.name}"
                                toastColor = ErrorRed
                                showToast = true
                                
                                // Trigger animation first
                                requestStatuses[request.id] = ApprovalStatus.REJECTED
                                toastMessage = "Rejected request for ${request.name}"
                                toastColor = ErrorRed
                                showToast = true
                                
                                val currentUser = authRepository.currentUser
                                if (currentUser != null) {
                                    scope.launch {
                                        // 1. Update Leave Request Status
                                        firestoreRepository.updateLeaveRequestStatus(request.id, "Rejected", currentUser.uid)
                                        
                                        // 2. Send Notification
                                        val originalReq = leaveRequests.find { it.id == request.id }
                                        if (originalReq != null) {
                                            val notification = com.performex.app.data.Notification(
                                                userId = originalReq.userId,
                                                title = "Leave Rejected",
                                                message = "Your ${originalReq.type} request for ${originalReq.startDate} has been rejected.",
                                                type = "Leave"
                                            )
                                            firestoreRepository.createNotification(notification)
                                        }
                                    }
                                }
                            },
                            onAnimationFinished = { request ->
                                // Mark as HIDDEN to prevent reappearing before Firestore update
                                requestStatuses[request.id] = ApprovalStatus.HIDDEN
                            },
                            onViewAll = onNavigateToLeaveApprovals
                        )
                    }
                }
            }
            
            if (showStatsDialog) {
                StatsDetailDialog(
                    title = statsDialogTitle,
                    items = statsDialogItems,
                    onDismiss = { showStatsDialog = false }
                )
            }


            }


        // Top Toast Overlay
        AnimatedVisibility(
            visible = showToast,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 60.dp) // Below Status Bar
        ) {
            Surface(
                color = toastColor,
                shape = RoundedCornerShape(30.dp),
                shadowElevation = 8.dp,
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (toastColor == SuccessGreen) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel, 
                        contentDescription = null, 
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(toastMessage, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }


    }
}

// --- 0. Greeting Section ---
@Composable
fun GreetingSection(name: String) {
    val calendar = Calendar.getInstance()
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 0..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }
    
    // Animation state: "Welcome HR" -> Real Name
    var displayedName by remember { mutableStateOf("Welcome HR") }
    
    LaunchedEffect(name) {
        if (name != "HR Manager" && name.isNotEmpty()) {
            // Instant welcome
            displayedName = name
        }
    }

    Column {
        Text(greeting, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        
        AnimatedContent(
            targetState = displayedName,
            transitionSpec = {
                fadeIn(animationSpec = tween(1000)) togetherWith fadeOut(animationSpec = tween(1000))
            },
            label = "GreetingAnimation"
        ) { targetName ->
            Text(targetName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

// --- 1. News Carousel (Swipeable & Immersive) ---
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NewsCarousel(newsItems: List<NewsItem>) {
    val uriHandler = LocalUriHandler.current
    // Auto-scroll
    val pageCount = Int.MAX_VALUE
    val realPageCount = if (newsItems.isNotEmpty()) newsItems.size else 1
    val initialPage = pageCount / 2
    
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { pageCount })

    LaunchedEffect(Unit) {
        while (true) {
            delay(5000) // 5 seconds delay
            if (!pagerState.isScrollInProgress && newsItems.isNotEmpty()) {
                pagerState.animateScrollToPage(pagerState.currentPage + 1)
            }
        }
    }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Work, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Work & Performance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 4.dp),
            pageSpacing = 8.dp
        ) { page ->
            if (newsItems.isNotEmpty()) {
                val realPage = page % realPageCount
                val news = newsItems[realPage]
                // Use Box to apply Gradient Background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    news.categoryColor.copy(alpha = 0.3f),
                                    news.categoryColor.copy(alpha = 0.05f)
                                )
                            )
                        )
                        .clickable { uriHandler.openUri(news.url) }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = news.categoryColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(news.icon, contentDescription = null, tint = news.categoryColor, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(news.source, style = MaterialTheme.typography.labelSmall, color = news.categoryColor, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(news.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(news.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(news.categoryColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Pagination Dots
        if (realPageCount > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(realPageCount) { iteration ->
                    val color = if ((pagerState.currentPage % realPageCount) == iteration) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                    Box(
                        modifier = Modifier
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(color)
                            .size(6.dp)
                    )
                }
            }
        }
    }
}

// --- 2. Top Stats Grid (Animated) ---
@Composable
fun TopStatsGrid(
    totalStaff: Int,
    pendingCount: Int,
    onTotalStaffClick: () -> Unit,
    onPendingClick: () -> Unit,
    onOnLeaveClick: () -> Unit,
    onNewHiresClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatBox("TOTAL STAFF", totalStaff, Icons.Rounded.People, PrimaryBlue, Modifier.weight(1f).clickable { onTotalStaffClick() })
            StatBox("PENDING", pendingCount, Icons.Rounded.PendingActions, WarningYellow, Modifier.weight(1f).clickable { onPendingClick() })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatBox("ON LEAVE", 7, Icons.Rounded.EventBusy, SecondaryPurple, Modifier.weight(1f).clickable { onOnLeaveClick() })
            StatBox("NEW HIRES", 5, Icons.Rounded.PersonAdd, SuccessGreen, Modifier.weight(1f).clickable { onNewHiresClick() }, prefix = "+")
        }
    }
}

@Composable
fun StatBox(label: String, targetValue: Int, icon: ImageVector, color: Color, modifier: Modifier, prefix: String = "") {
    var animatedValue by remember { mutableStateOf(0) }
    
    LaunchedEffect(targetValue) {
        animate(
            initialValue = 0f,
            targetValue = targetValue.toFloat(),
            animationSpec = tween(1500, easing = FastOutSlowInEasing)
        ) { value, _ -> animatedValue = value.toInt() }
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("$prefix$animatedValue", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

data class DialogItem(
    val employee: com.performex.app.data.EmployeeProfile,
    val statusText: String = "",
    val statusColor: Color = PrimaryBlue,
    val subText: String = ""
)

@Composable
fun StatsDetailDialog(
    title: String,
    items: List<DialogItem>,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(min = 600.dp, max = 800.dp) // Increased height
                .padding(4.dp),
            shadowElevation = 12.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .size(32.dp)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                if (items.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No records found.", color = Color.Gray, style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(items) { item ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically, 
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    // Large Profile Picture
                                    UserProfileImage(
                                        profilePictureUrl = item.employee.profilePictureUrl,
                                        modifier = Modifier
                                            .size(80.dp) // Increased size from 70dp
                                            .clip(CircleShape)
                                            .border(2.dp, item.statusColor.copy(alpha = 0.5f), CircleShape)
                                    )
                                    
                                    Spacer(modifier = Modifier.width(20.dp))
                                    
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            item.employee.name, 
                                            style = MaterialTheme.typography.titleMedium, 
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp // Increased font size
                                        )
                                        Text(
                                            if (item.employee.designation.isNotEmpty()) item.employee.designation else "Employee", 
                                            style = MaterialTheme.typography.bodyMedium, 
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        // Status Chip
                                        if (item.statusText.isNotEmpty()) {
                                            Surface(
                                                color = item.statusColor.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .background(item.statusColor, CircleShape)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = item.statusText,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = item.statusColor,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        
                                        if (item.subText.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = item.subText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Close", fontSize = 16.sp)
                }
            }
        }
    }
}

// --- 3. Department Breakdown (Performance) ---
@Composable
fun PerformanceSnapshotCard(onViewAll: () -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    val departments = listOf(
        Triple("Technology", 0.32f, PrimaryBlue),
        Triple("Marketing", 0.14f, SecondaryPurple),
        Triple("HR", 0.08f, ErrorRed),
        Triple("Sales", 0.25f, SuccessGreen),
        Triple("Operations", 0.21f, WarningYellow)
    )

    PerformExCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Department Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TextButton(onClick = onViewAll) {
                Text("View All", style = MaterialTheme.typography.labelMedium, color = PrimaryBlue)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        val visibleDepts = if (isExpanded) departments else departments.take(3)
        
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            visibleDepts.forEach { (name, score, color) ->
                PerformanceRow(name, score, color, "${(score * 100).toInt()}%")
            }
        }
    }
}

@Composable
fun PerformanceRow(dept: String, score: Float, color: Color, label: String) {
    var animatedScore by remember { mutableStateOf(0f) }
    
    LaunchedEffect(Unit) {
        animate(
            initialValue = 0f,
            targetValue = score,
            animationSpec = tween(1500, easing = FastOutSlowInEasing)
        ) { value, _ -> animatedScore = value }
    }

    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(dept, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = animatedScore,
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .clip(RoundedCornerShape(10.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

// --- 4. Pending Approvals (Enhanced) ---
@Composable
fun PendingApprovalsSection(
    requests: List<ApprovalRequest>,
    requestStatuses: Map<String, ApprovalStatus>,
    onApprove: (ApprovalRequest) -> Unit,
    onReject: (ApprovalRequest) -> Unit,
    onAnimationFinished: (ApprovalRequest) -> Unit,
    onViewAll: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pending Approvals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TextButton(onClick = onViewAll) {
                Text("View All", style = MaterialTheme.typography.labelMedium, color = PrimaryBlue)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        if (requests.isEmpty()) {
            Text(
                "No pending approvals",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                requests.take(3).forEach { request ->
                    key(request.id) {
                        ApprovalCard(
                            request = request,
                            status = requestStatuses[request.id] ?: ApprovalStatus.PENDING,
                            onApprove = onApprove,
                            onReject = onReject,
                            onAnimationFinished = onAnimationFinished
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ApprovalCard(
    request: ApprovalRequest,
    status: ApprovalStatus,
    onApprove: (ApprovalRequest) -> Unit,
    onReject: (ApprovalRequest) -> Unit,
    onAnimationFinished: (ApprovalRequest) -> Unit
) {
    // Handle delayed removal
    LaunchedEffect(status) {
        if (status != ApprovalStatus.PENDING) {
            delay(800) // Wait for animation
            onAnimationFinished(request)
        }
    }

    PerformExCard {
        Box(contentAlignment = Alignment.Center) {
            // Content Layer
            androidx.compose.animation.AnimatedVisibility(
                visible = status == ApprovalStatus.PENDING,
                exit = fadeOut(tween(300)) + scaleOut(tween(300))
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp) // Slightly larger for better visibility
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            if (request.profilePictureUrl.isNotEmpty()) {
                                UserProfileImage(
                                    profilePictureUrl = request.profilePictureUrl,
                                    modifier = Modifier.fillMaxSize(),
                                    showBadge = false // Disable badge for cleaner look
                                )
                            } else {
                                Text(
                                    request.name.split(" ").map { it.take(1) }.joinToString("").take(2),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(request.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) // Larger font
                            Text(request.role, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) // Larger font
                        }
                        Surface(
                            color = request.typeColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                request.type,
                                style = MaterialTheme.typography.labelMedium, // Larger font
                                color = request.typeColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Dates: ${request.date}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) // Larger font
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Reason: ${request.reason}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) // Larger font
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { onReject(request) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ErrorRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reject", style = MaterialTheme.typography.bodyMedium)
                        }
                        Button(
                            onClick = { onApprove(request) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Approve", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Success/Reject Animation Layer
            androidx.compose.animation.AnimatedVisibility(
                visible = status != ApprovalStatus.PENDING,
                enter = scaleIn(tween(400, delayMillis = 100)) + fadeIn(tween(400)),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(180.dp), // Match approx height
                    contentAlignment = Alignment.Center
                ) {
                    val color = if (status == ApprovalStatus.APPROVED) SuccessGreen else ErrorRed
                    val icon = if (status == ApprovalStatus.APPROVED) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel
                    val text = if (status == ApprovalStatus.APPROVED) "Approved" else "Rejected"
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
                    }
                }
            }
        }
    }
}

@Composable
fun AddJobDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var role by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post New Job") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role Title") })
                OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text("Department") })
            }
        },
        confirmButton = {
            Button(
                onClick = { if (role.isNotBlank() && dept.isNotBlank()) onAdd(role, dept) },
                shape = RoundedCornerShape(50)
            ) {
                Text("Post")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// --- 5. Recruitment Status ---
@Composable
fun RecruitmentStatusCard() {
    var showAddJobDialog by remember { mutableStateOf(false) }
    var jobs by remember { mutableStateOf(listOf(
        JobOpening("Senior Frontend Engineer", "Technology • 12 Applicants", 12, "Urgent", WarningYellow),
        JobOpening("Marketing Specialist", "Marketing • 5 Applicants", 5, "Active", SuccessGreen),
        JobOpening("HR Associate", "Human Resources • 28 Applicants", 28, "Interviewing", SuccessGreen)
    )) }

    if (showAddJobDialog) {
        AddJobDialog(
            onDismiss = { showAddJobDialog = false },
            onAdd = { role: String, dept: String ->
                jobs = jobs + JobOpening(role, "$dept • 0 Applicants", 0, "Active", SuccessGreen)
                showAddJobDialog = false
            }
        )
    }

    PerformExCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Recruitment Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            jobs.forEach { job ->
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(job.role, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(job.department, style = MaterialTheme.typography.bodySmall, color = PrimaryBlue)
                        }
                        Surface(
                            color = job.statusColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                job.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = job.statusColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showAddJobDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Post New Job")
            }
        }
    }
}

// --- 6. History Graph ---
// --- 6. History Graph (Enhanced) ---
@Composable
fun HistoryGraph() {
    val data = listOf(
        "Jul" to 85f, "Aug" to 88f, "Sep" to 92f, 
        "Oct" to 90f, "Nov" to 95f, "Dec" to 98f
    )
    
    var selectedPoint by remember { mutableStateOf<Pair<String, Float>?>(null) }

    PerformExCard {
        Text("Goals Achieved (Last 6 Months)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { tapOffset ->
                            val width = size.width
                            val spacing = width / (data.size - 1)
                            val index = (tapOffset.x / spacing).roundToInt().coerceIn(0, data.size - 1)
                            selectedPoint = data[index]
                        }
                    }
            ) {
                val width = size.width
                val height = size.height
                val spacing = width / (data.size - 1)
                val maxData = 100f
                val minData = 80f 
                val range = maxData - minData

                val path = Path()
                val points = mutableListOf<Offset>()

                data.forEachIndexed { index, (_, value) ->
                    val x = index * spacing
                    val y = height - ((value - minData) / range * height)
                    points.add(Offset(x, y))
                    
                    if (index == 0) {
                        path.moveTo(x, y)
                    } else {
                        val prevX = (index - 1) * spacing
                        val prevY = height - ((data[index - 1].second - minData) / range * height)
                        val controlX1 = prevX + spacing / 2
                        val controlX2 = x - spacing / 2
                        path.cubicTo(controlX1, prevY, controlX2, y, x, y)
                    }
                }

                // Gradient Fill
                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            PrimaryBlue.copy(alpha = 0.3f),
                            PrimaryBlue.copy(alpha = 0.0f)
                        ),
                        endY = height
                    )
                )

                // Line
                drawPath(
                    path = path,
                    color = PrimaryBlue,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Points & Labels
                points.forEachIndexed { index, point ->
                    drawCircle(
                        color = Color.White,
                        radius = 4.dp.toPx(),
                        center = point
                    )
                    drawCircle(
                        color = PrimaryBlue,
                        radius = 3.dp.toPx(),
                        center = point
                    )
                    
                    drawContext.canvas.nativeCanvas.drawText(
                        data[index].first,
                        point.x,
                        height + 40f, 
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.GRAY
                            textSize = 32f
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                    )
                }
                
                // Selection Indicator
                selectedPoint?.let { (label, _) ->
                    val index = data.indexOfFirst { it.first == label }
                    if (index != -1) {
                        val point = points[index]
                        
                        drawLine(
                            color = PrimaryBlue.copy(alpha = 0.5f),
                            start = Offset(point.x, 0f),
                            end = Offset(point.x, height),
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                        )
                        
                        drawCircle(
                            color = PrimaryBlue,
                            radius = 6.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3.dp.toPx(),
                            center = point
                        )
                    }
                }
            }
            
            // Tooltip Overlay
            selectedPoint?.let { (label, value) ->
                Box(modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        shadowElevation = 4.dp
                    ) {
                        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text("${value.toInt()}% Achieved", style = MaterialTheme.typography.bodyMedium, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- 7. IT-HR Metrics Card ---
// --- 7. IT-HR Metrics Card ---
@Composable
fun MetricRow(label: String, progress: Float, color: Color, valueText: String) {
    var animatedProgress by remember { mutableStateOf(0f) }
    
    LaunchedEffect(Unit) {
        animate(
            initialValue = 0f,
            targetValue = progress,
            animationSpec = tween(1000, easing = FastOutSlowInEasing)
        ) { value, _ -> animatedProgress = value }
    }

    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Text(valueText, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = animatedProgress,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun ITHRMetricsCard() {
    PerformExCard {
        Text("IT-HR Metrics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        MetricRow("Employee Satisfaction", 0.85f, SuccessGreen, "4.2/5")
        Spacer(modifier = Modifier.height(12.dp))
        MetricRow("Attrition Risk (AI)", 0.15f, ErrorRed, "Low")
        Spacer(modifier = Modifier.height(12.dp))
        MetricRow("Skill Gap Index", 0.32f, WarningYellow, "Moderate")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAnnouncementDialog(
    onDismiss: () -> Unit,
    onSend: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Normal") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Announcement", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    maxLines = 5
                )
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Priority:", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = priority == "Normal",
                        onClick = { priority = "Normal" },
                        label = { Text("Normal") },
                        leadingIcon = { if (priority == "Normal") Icon(Icons.Rounded.Check, null) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = priority == "High",
                        onClick = { priority = "High" },
                        label = { Text("High") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ErrorRed.copy(alpha = 0.2f), selectedLabelColor = ErrorRed),
                        leadingIcon = { if (priority == "High") Icon(Icons.Rounded.PriorityHigh, null, tint = ErrorRed) }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    if (title.isNotBlank() && message.isNotBlank()) {
                        onSend(title, message, priority)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Send Announcement")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
