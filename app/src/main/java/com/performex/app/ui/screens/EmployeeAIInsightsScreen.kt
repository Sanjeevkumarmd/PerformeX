package com.performex.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow
import com.performex.app.ui.theme.ErrorRed
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeAIInsightsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Insights", fontWeight = FontWeight.Bold) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp), // Increased padding
            verticalArrangement = Arrangement.spacedBy(20.dp) // Increased spacing
        ) {
            // 1. Productivity Score Card
            item { ProductivityScoreCard() }

            // 2. Work Pattern Analysis
            item { WorkPatternCard() }

            // 3. Skill Gap Detection
            item { SkillGapCard() }

            // 4. Attendance Behavior Insight
            item { AttendanceBehaviorCard() }

            // 5. Team Performance Comparison
            item { TeamComparisonCard() }

            // 6. Mood & Stress Indicator
            item { MoodStressCard() }

            // 7. Achievement Highlights
            item { AchievementHighlightsCard() }

            // 8. Career Growth Recommendation
            item { CareerGrowthCard() }

            // 9. Sentiment-Based Insight
            item { SentimentInsightCard() }
        }
    }
}

// 1. Productivity Score Card
@Composable
fun ProductivityScoreCard() {
    var score by remember { mutableStateOf(0) }
    val animScore = animateIntAsState(
        targetValue = score,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing)
    )
    
    LaunchedEffect(Unit) {
        score = 82
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) { // Increased padding
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(32.dp)) // Increased icon size
                Spacer(modifier = Modifier.width(8.dp))
                Text("Productivity Score", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) // Increased text style
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${animScore.value}/100",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Text(
                        "You improved 6% this week — great momentum!",
                        style = MaterialTheme.typography.bodyMedium, // Increased text style
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // Mini Graph
                ProductivityLineGraph()
            }
        }
    }
}

@Composable
fun ProductivityLineGraph() {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animProgress.animateTo(1f, animationSpec = tween(800))
    }

    Canvas(modifier = Modifier.size(width = 80.dp, height = 40.dp)) {
        val path = Path()
        val points = listOf(
            Offset(0f, size.height),
            Offset(size.width * 0.2f, size.height * 0.8f),
            Offset(size.width * 0.4f, size.height * 0.6f),
            Offset(size.width * 0.6f, size.height * 0.7f),
            Offset(size.width * 0.8f, size.height * 0.3f),
            Offset(size.width, 0f)
        )
        
        if (points.isNotEmpty()) {
            path.moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                path.lineTo(points[i].x, points[i].y)
            }
        }

        // Clip path based on animation progress
        // Simplified for this demo: just drawing the full path with alpha or similar could work, 
        // but for "drawing itself", we can use PathMeasure but that's complex in Compose Canvas directly without Android Path.
        // Instead, we'll just scale the width of the drawing area.
        
        drawPath(
            path = path,
            color = SuccessGreen,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            alpha = animProgress.value
        )
    }
}

// 2. Work Pattern Analysis
@Composable
fun WorkPatternCard() {
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        )
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(20.dp)) { // Increased padding
            Icon(
                Icons.Default.Schedule, 
                contentDescription = null, 
                tint = PrimaryBlue,
                modifier = Modifier.scale(pulseScale).size(32.dp) // Increased icon size
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("Peak Focus: 10 AM – 1 PM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) // Increased text style
                Text(
                    "You complete high-priority tasks fastest during this window.",
                    style = MaterialTheme.typography.bodyMedium, // Increased text style
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                // Heatmap Bar
                HeatmapBar()
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("9 AM", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text("12 PM", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text("3 PM", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text("6 PM", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun HeatmapBar() {
    val colors = listOf(
        Color(0xFFE3F2FD), Color(0xFFBBDEFB), Color(0xFF64B5F6), 
        Color(0xFF2196F3), Color(0xFF1976D2), Color(0xFF1565C0),
        Color(0xFF2196F3), Color(0xFF64B5F6)
    )
    
    Row(
        modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        colors.forEachIndexed { index, color ->
            val animAlpha = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                // Instant
                animAlpha.animateTo(1f, tween(500))
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(color.copy(alpha = animAlpha.value))
            )
        }
    }
}

// 3. Skill Gap Detection
@Composable
fun SkillGapCard() {
    var progress by remember { mutableStateOf(0f) }
    val animProgress = animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1500, easing = FastOutSlowInEasing)
    )
    
    LaunchedEffect(Unit) {
        progress = 0.68f
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp), // Increased padding
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(70.dp)) { // Increased size
                CircularProgressIndicator(
                    progress = 1f,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    strokeWidth = 8.dp, // Increased stroke
                    modifier = Modifier.fillMaxSize()
                )
                CircularProgressIndicator(
                    progress = animProgress.value,
                    color = WarningYellow,
                    strokeWidth = 8.dp, // Increased stroke
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    "${(animProgress.value * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium, // Increased text style
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("UI Review Skill Score: 68/100", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) // Increased text style
                Text(
                    "Practice 15 mins daily to improve accuracy.",
                    style = MaterialTheme.typography.bodyMedium, // Increased text style
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// 4. Attendance Behavior Insight
@Composable
fun AttendanceBehaviorCard() {
    val animOffset = remember { Animatable(20f) }
    val animAlpha = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        animOffset.animateTo(0f, tween(800))
        animAlpha.animateTo(1f, tween(800))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp), // Increased padding
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.EventAvailable, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(32.dp)) // Increased icon size
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("On-time check-ins improved by 12%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) // Increased text style
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        Icons.Default.ArrowUpward, 
                        contentDescription = null, 
                        tint = SuccessGreen,
                        modifier = Modifier.size(20.dp).offset(y = animOffset.value.dp) // Increased icon size
                    )
                }
                Text(
                    "Only 1 missed check-in this week — great consistency.",
                    style = MaterialTheme.typography.bodyMedium, // Increased text style
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// 5. Team Performance Comparison
@Composable
fun TeamComparisonCard() {
    var myScore by remember { mutableStateOf(0f) }
    var teamScore by remember { mutableStateOf(0f) }
    
    val animMyScore = animateFloatAsState(targetValue = myScore, animationSpec = tween(1000))
    val animTeamScore = animateFloatAsState(targetValue = teamScore, animationSpec = tween(1000))

    LaunchedEffect(Unit) {
        myScore = 0.82f
        teamScore = 0.74f
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) { // Increased padding
            Text("Team Performance Comparison", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) // Increased text style
            Spacer(modifier = Modifier.height(12.dp))
            
            // My Score
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("You", modifier = Modifier.width(40.dp), style = MaterialTheme.typography.bodyMedium) // Increased text style
                Spacer(modifier = Modifier.width(8.dp))
                LinearProgressIndicator(
                    progress = animMyScore.value,
                    color = PrimaryBlue,
                    modifier = Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(6.dp)) // Increased height
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("${(animMyScore.value * 100).toInt()}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold) // Increased text style
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Team Score
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Team", modifier = Modifier.width(40.dp), style = MaterialTheme.typography.bodyMedium) // Increased text style
                Spacer(modifier = Modifier.width(8.dp))
                LinearProgressIndicator(
                    progress = animTeamScore.value,
                    color = Color.Gray,
                    modifier = Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(6.dp)) // Increased height
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("${(animTeamScore.value * 100).toInt()}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold) // Increased text style
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "You are performing 8% better than your team average.",
                style = MaterialTheme.typography.bodyMedium, // Increased text style
                color = SuccessGreen
            )
        }
    }
}

// 6. Mood & Stress Indicator
@Composable
fun MoodStressCard() {
    val infiniteTransition = rememberInfiniteTransition()
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Reverse
        )
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp), // Increased padding
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp) // Increased size
                    .background(WarningYellow.copy(alpha = 0.2f), CircleShape)
                    .background(WarningYellow.copy(alpha = glowAlpha * 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Mood, contentDescription = null, tint = WarningYellow, modifier = Modifier.size(32.dp)) // Increased icon size
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("Stress Level: Medium", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = WarningYellow) // Increased text style
                Text(
                    "Try spacing tasks to avoid overload.",
                    style = MaterialTheme.typography.bodyMedium, // Increased text style
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// 7. Achievement Highlights
@Composable
fun AchievementHighlightsCard() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp), // Increased padding
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(32.dp)) // Increased icon size
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("Achievements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) // Increased text style
                Spacer(modifier = Modifier.height(8.dp))
                AnimatedVisibility(visible = visible, enter = slideInVertically() + fadeIn()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { // Increased spacing
                        Text("• Completed 18 tasks this month", style = MaterialTheme.typography.bodyMedium) // Increased text style
                        Text("• Started a 12-day productivity streak", style = MaterialTheme.typography.bodyMedium) // Increased text style
                        Text("• Top performer in UI reviews", style = MaterialTheme.typography.bodyMedium) // Increased text style
                    }
                }
            }
        }
    }
}

// 8. Career Growth Recommendation
@Composable
fun CareerGrowthCard() {
    val animY = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animY.animateTo(-10f, tween(1000, easing = LinearOutSlowInEasing))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SecondaryPurple.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp), // Increased padding
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.RocketLaunch, 
                contentDescription = null, 
                tint = SecondaryPurple,
                modifier = Modifier.offset(y = animY.value.dp).size(32.dp) // Increased icon size
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("You’re ready for leadership-level tasks.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SecondaryPurple) // Increased text style
                Text(
                    "Suggested next step: try handling a small module independently.",
                    style = MaterialTheme.typography.bodyMedium, // Increased text style
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// 9. Sentiment-Based Insight
@Composable
fun SentimentInsightCard() {
    var progress by remember { mutableStateOf(0f) }
    val animProgress = animateFloatAsState(targetValue = progress, animationSpec = tween(1200))

    LaunchedEffect(Unit) {
        progress = 0.8f
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) { // Increased padding
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ChatBubble, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(32.dp)) // Increased icon size
                Spacer(modifier = Modifier.width(8.dp))
                Text("Communication Clarity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) // Increased text style
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Communication clarity improved 20% this week. Keep maintaining positive task updates.",
                style = MaterialTheme.typography.bodyMedium, // Increased text style
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = animProgress.value,
                color = SuccessGreen,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)) // Increased height
            )
        }
    }
}
