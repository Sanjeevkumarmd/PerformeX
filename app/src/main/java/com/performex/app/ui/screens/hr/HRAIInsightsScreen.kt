package com.performex.app.ui.screens.hr

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.WarningYellow

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.scale
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.delay

import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import kotlin.math.roundToInt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRAIInsightsScreen(onBack: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        visible = true
    }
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Key Metrics
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(500))
                ) {
                    Column {
                        Text("Key Metrics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            InsightMetricCard("Attrition Risk", "Low", SuccessGreen, Icons.Default.Warning, Modifier.weight(1f), 0)
                            InsightMetricCard("Productivity", "High", PrimaryBlue, Icons.Default.TrendingUp, Modifier.weight(1f), 100)
                        }
                    }
                }
            }

            // AI Recommendations
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(600)) + slideInVertically(initialOffsetY = { 40 })
                ) {
                    Column {
                        Text("AI Recommendations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(8.dp))
                        InsightCard(
                            title = "Retention Alert",
                            description = "High performer 'Sarah Connor' has a low engagement score recently. Schedule a 1:1 to discuss career growth.",
                            color = ErrorRed,
                            isPriority = true,
                            actionText = "Schedule 1:1",
                            onActionClick = { 
                                val intent = android.content.Intent(android.content.Intent.ACTION_INSERT).apply {
                                    data = android.provider.CalendarContract.Events.CONTENT_URI
                                    putExtra(android.provider.CalendarContract.Events.TITLE, "1:1 with Sarah Connor")
                                    putExtra(android.provider.CalendarContract.Events.DESCRIPTION, "Discuss career growth and engagement.")
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context, "Calendar app not found", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        InsightCard(
                            title = "Skill Gap Analysis",
                            description = "Several developers are struggling with the new Kotlin Multiplatform module. Recommend 'KMP Advanced' course.",
                            color = WarningYellow,
                            actionText = "View Course",
                            onActionClick = { 
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://developer.android.com/kotlin/multiplatform"))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context, "Browser not found", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        InsightCard(
                            title = "Project Risk",
                            description = "The 'Q4 Launch' project is trending behind schedule based on task completion rates.",
                            color = PrimaryBlue,
                            actionText = "View Project",
                            onActionClick = { 
                                android.widget.Toast.makeText(context, "Navigating to Project Dashboard...", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            // Performance Trend Chart
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(700)) + slideInVertically(initialOffsetY = { 40 })
                ) {
                    Column {
                        Text("Performance Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(8.dp))
                        PerformanceTrendChart()
                    }
                }
            }
            
            // Top Performers
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(900)) + slideInVertically(initialOffsetY = { 40 })
                ) {
                    Column {
                        Text("Top Performers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(8.dp))
                        TopPerformersList()
                    }
                }
            }

            // Department Distribution (Pie Chart)
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(1000)) + slideInVertically(initialOffsetY = { 40 })
                ) {
                    Column {
                        Text("Department Distribution", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(8.dp))
                        DepartmentDistributionChart()
                    }
                }
            }
        }
    }
}

@Composable
fun DepartmentDistributionChart() {
    val data = listOf(
        Pair("Engineering", 0.4f),
        Pair("Design", 0.25f),
        Pair("Marketing", 0.2f),
        Pair("HR", 0.15f)
    )
    val colors = listOf(PrimaryBlue, SuccessGreen, WarningYellow, ErrorRed)
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        animationProgress.snapTo(0f)
        // Instant start
        animationProgress.animateTo(1f, animationSpec = tween(1500, easing = FastOutSlowInEasing))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(150.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(150.dp)) {
                    var startAngle = -90f
                    val strokeWidth = 30.dp.toPx()
                    
                    data.forEachIndexed { index, (_, percentage) ->
                        val sweepAngle = percentage * 360f * animationProgress.value
                        drawArc(
                            color = colors[index],
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            size = Size(size.width, size.height),
                            style = Stroke(width = strokeWidth)
                        )
                        startAngle += sweepAngle
                    }
                }
                // Center Text
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("100%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            Spacer(modifier = Modifier.width(24.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                data.forEachIndexed { index, (label, percentage) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(colors[index], RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${(percentage * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun TopPerformersList() {
    val performers = listOf(
        Triple("Sarah Connor", "Engineering", "Platinum"),
        Triple("James Rodriguez", "Sales", "Gold"),
        Triple("Emily Chen", "Marketing", "Bronze")
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        performers.forEach { (name, role, rank) ->
            TopPerformerCard(name, role, rank)
        }
    }
}

@Composable
fun TopPerformerCard(name: String, role: String, rank: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "RankAnimation")
    val shimmerTranslate by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Shimmer"
    )
    
    val rankColor = when (rank) {
        "Platinum" -> Color(0xFF5A5A5A)
        "Gold" -> Color(0xFFFFD700)
        "Bronze" -> Color(0xFFCD7F32)
        else -> Color.Gray
    }

    val rankIcon = Icons.Default.EmojiEvents

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = rankColor.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .border(2.dp, rankColor, CircleShape)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = name.first().toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(role, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                rankColor,
                                Color.White.copy(alpha = 0.8f),
                                rankColor
                            ),
                            start = Offset(shimmerTranslate - 200f, 0f),
                            end = Offset(shimmerTranslate, 200f)
                        )
                    )
                    .padding(10.dp)
            ) {
                Icon(
                    imageVector = rankIcon,
                    contentDescription = rank,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun InsightMetricCard(title: String, value: String, color: Color, icon: ImageVector, modifier: Modifier = Modifier, delay: Int) {
    var scale by remember { mutableStateOf(0f) }
    
    LaunchedEffect(Unit) {
        delay(delay.toLong())
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(500, easing = FastOutSlowInEasing)
        ) { value, _ -> scale = value }
    }

    Card(
        modifier = modifier.scale(scale),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun InsightCard(
    title: String, 
    description: String, 
    color: Color, 
    isPriority: Boolean = false,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val borderStroke = if (isPriority) BorderStroke(1.dp, color.copy(alpha = 0.5f)) else null
    val elevation = if (isPriority) 4.dp else 2.dp
    
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        border = borderStroke
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    // AI Font in Italic as requested, now slightly bold
                    Text(
                        description, 
                        style = MaterialTheme.typography.bodyMedium, 
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            if (actionText != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(12.dp))
                // Using TextButton for a "link" feel, or small Button
                Button(
                    onClick = onActionClick,
                    colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.1f), contentColor = color),
                    elevation = ButtonDefaults.buttonElevation(0.dp),
                    modifier = Modifier.align(Alignment.End),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(actionText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PerformanceTrendChart() {
    val dataPoints = listOf(70f, 75f, 72f, 80f, 85f, 82f, 88f)
    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val animationProgress = remember { Animatable(0f) }
    var selectedIndex by remember { mutableStateOf(-1) }

    LaunchedEffect(Unit) {
        animationProgress.snapTo(0f)
        delay(300)
        animationProgress.animateTo(1f, animationSpec = tween(1500, easing = FastOutSlowInEasing))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(16.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val width = size.width
                        val stepX = width / (dataPoints.size - 1)
                        val index = (offset.x / stepX).roundToInt().coerceIn(0, dataPoints.size - 1)
                        selectedIndex = index
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height * 0.8f
                val maxData = 100f
                val minData = 50f
                val range = maxData - minData
                
                val points = dataPoints.mapIndexed { index, value ->
                    val x = (width / (dataPoints.size - 1)) * index
                    val y = height - ((value - minData) / range) * height
                    Offset(x, y)
                }

                val path = Path().apply {
                    if (points.isNotEmpty()) {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val p0 = points[i - 1]
                            val p1 = points[i]
                            val controlPoint1 = Offset((p0.x + p1.x) / 2, p0.y)
                            val controlPoint2 = Offset((p0.x + p1.x) / 2, p1.y)
                            cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p1.x, p1.y)
                        }
                    }
                }

                drawPath(
                    path = path,
                    color = PrimaryBlue,
                    style = Stroke(width = 4.dp.toPx())
                )
                
                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(PrimaryBlue.copy(alpha = 0.5f), PrimaryBlue.copy(alpha = 0.1f)),
                        startY = 0f,
                        endY = height
                    )
                )

                if (animationProgress.value > 0.8f) {
                    points.forEachIndexed { index, point ->
                        drawCircle(
                            color = Color.White,
                            radius = 6.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = PrimaryBlue,
                            radius = 4.dp.toPx(),
                            center = point
                        )
                        
                        drawContext.canvas.nativeCanvas.drawText(
                            labels[index],
                            point.x,
                            size.height,
                            android.graphics.Paint().apply {
                                color = android.graphics.Color.GRAY
                                textSize = 30f
                                textAlign = android.graphics.Paint.Align.CENTER
                            }
                        )
                    }
                }

                if (selectedIndex != -1 && selectedIndex < points.size) {
                    val point = points[selectedIndex]
                    val value = dataPoints[selectedIndex]
                    
                    val performanceName = when {
                        value >= 85 -> "Excellent"
                        value >= 75 -> "Good"
                        else -> "Average"
                    }

                    drawLine(
                        color = PrimaryBlue.copy(alpha = 0.5f),
                        start = Offset(point.x, 0f),
                        end = Offset(point.x, height),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )

                    drawCircle(
                        color = PrimaryBlue,
                        radius = 8.dp.toPx(),
                        center = point
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4.dp.toPx(),
                        center = point
                    )

                    val text = "$performanceName: ${value.toInt()}%"
                    val paint = android.graphics.Paint().apply {
                        color = android.graphics.Color.BLACK
                        textSize = 35f
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                    }
                    
                    val textBounds = android.graphics.Rect()
                    paint.getTextBounds(text, 0, text.length, textBounds)
                    val bgRect = Rect(
                        offset = Offset(point.x - (textBounds.width().toFloat() + 40f) / 2, point.y - 60f - (textBounds.height().toFloat() + 30f) / 2),
                        size = Size(textBounds.width().toFloat() + 40f, textBounds.height().toFloat() + 30f)
                    )
                    
                    drawRoundRect(
                        color = Color.White,
                        topLeft = bgRect.topLeft,
                        size = bgRect.size,
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = PrimaryBlue,
                        topLeft = bgRect.topLeft,
                        size = bgRect.size,
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 2f)
                    )

                    drawContext.canvas.nativeCanvas.drawText(
                        text,
                        point.x,
                        point.y - 55f,
                        paint
                    )
                }
            }
        }
    }
}
