package com.performex.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FocusSelectionDialog(
    onStartFocus: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMinutes by remember { mutableIntStateOf(25) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.8f))
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { onDismiss() })
                },
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .pointerInput(Unit) { detectTapGestures { /* Consume taps */ } },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Set Focus Timer",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Drag to select duration",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))

                    // Circular Slider
                    Box(contentAlignment = Alignment.Center) {
                        CircularSlider(
                            modifier = Modifier.size(250.dp),
                            value = selectedMinutes,
                            onValueChange = { selectedMinutes = it },
                            range = 3..390 // 3 mins to 6.5 hours (390 mins)
                        )
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val hours = selectedMinutes / 60
                            val mins = selectedMinutes % 60
                            val timeText = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
                            
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Focus Time",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = { 
                            if (selectedMinutes > 0) onStartFocus(selectedMinutes) 
                        },
                        enabled = selectedMinutes > 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF8E2DE2),
                            disabledContainerColor = Color(0xFF8E2DE2).copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Start Zen Mode", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CircularSlider(
    modifier: Modifier = Modifier,
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange
) {
    var angle by remember { mutableFloatStateOf(0f) }
    
    // Convert value to angle on init
    LaunchedEffect(Unit) {
        val progress = (value - range.first).toFloat() / (range.last - range.first)
        angle = progress * 360f
    }

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDrag = { change: PointerInputChange, dragAmount: Offset ->
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val touchPoint = change.position
                    val dx = touchPoint.x - center.x
                    val dy = touchPoint.y - center.y
                    
                    // Calculate angle in degrees (0 at top)
                    var newAngle = (Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())) + 90).toFloat()
                    if (newAngle < 0) newAngle += 360f
                    
                    angle = newAngle
                    
                    // Map angle to value
                    val progress = angle / 360f
                    val newValue = (range.first + (range.last - range.first) * progress).toInt()
                    // Snap to nearest 5 mins for easier selection
                    val snappedValue = (newValue / 5) * 5
                    onValueChange(snappedValue.coerceIn(range.first, range.last))
                }
                )
            }
    ) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2 - 20.dp.toPx()
        val strokeWidth = 20.dp.toPx()
        
        // Background Track
        drawCircle(
            color = Color.White.copy(alpha = 0.1f),
            radius = radius,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
        
        // Progress Arc
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0), Color(0xFF8E2DE2))
            ),
            startAngle = -90f,
            sweepAngle = angle,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
        
        // Thumb
        val thumbRadius = 16.dp.toPx()
        val thumbAngleRad = Math.toRadians((angle - 90).toDouble())
        val thumbX = center.x + radius * kotlin.math.cos(thumbAngleRad).toFloat()
        val thumbY = center.y + radius * kotlin.math.sin(thumbAngleRad).toFloat()
        
        drawCircle(
            color = Color.White,
            radius = thumbRadius,
            center = Offset(thumbX, thumbY)
        )
        drawCircle(
            color = Color(0xFF8E2DE2),
            radius = thumbRadius * 0.6f,
            center = Offset(thumbX, thumbY)
        )
    }
}

// TimePickerColumn removed as it is no longer used


@Composable
fun ZenModeScreen(
    durationMinutes: Int,
    onExit: () -> Unit,
    onComplete: (Int) -> Unit
) {
    var timeLeftSeconds by remember { mutableLongStateOf(durationMinutes * 60L) }
    var isPaused by remember { mutableStateOf(false) }
    
    // Timer Logic
    LaunchedEffect(isPaused) {
        if (!isPaused) {
            val startTime = System.currentTimeMillis()
            val endTime = startTime + timeLeftSeconds * 1000
            
            while (timeLeftSeconds > 0) {
                val currentTime = System.currentTimeMillis()
                timeLeftSeconds = (endTime - currentTime) / 1000
                delay(100)
                if (timeLeftSeconds <= 0) {
                    onComplete(durationMinutes)
                }
            }
        }
    }

    // Breathing Animation State
    val infiniteTransition = rememberInfiniteTransition(label = "zen_breathing")
    
    // 4-4-4-4 Box Breathing Pattern (16s cycle) or 4-7-8. Let's do 4-2-4 (10s) for simplicity.
    // Inhale (4s) -> Hold (2s) -> Exhale (4s)
    val breathingState by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breathing_state"
    )

    val breathingScale = when {
        breathingState < 4f -> 1f + (breathingState / 4f) * 0.5f // Inhale: 1.0 -> 1.5
        breathingState < 6f -> 1.5f // Hold: 1.5
        else -> 1.5f - ((breathingState - 6f) / 4f) * 0.5f // Exhale: 1.5 -> 1.0
    }

    val breathingPhase = when {
        breathingState < 4f -> "Inhale"
        breathingState < 6f -> "Hold"
        else -> "Exhale"
    }
    
    val textAlpha = when {
        breathingState < 4f -> 0.5f + (breathingState / 4f) * 0.5f
        breathingState < 6f -> 1f
        else -> 0.5f + ((10f - breathingState) / 4f) * 0.5f
    }
    
    // Color Cycle
    val breathingColor by infiniteTransition.animateColor(
        initialValue = Color(0xFF4A00E0), // Blue
        targetValue = Color(0xFF8E2DE2), // Purple
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 10000
                Color(0xFF4A00E0) at 0 // Blue
                Color(0xFF8E2DE2) at 4000 // Purple (Hold start)
                Color(0xFF8E2DE2) at 6000 // Purple (Hold end)
                Color(0xFF00B4DB) at 10000 // Teal (End)
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "breathing_color"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black) // Completely Black Background
    ) {
        val isLandscape = maxWidth > maxHeight
        
        // Starfield Animation
        Starfield(modifier = Modifier.fillMaxSize())

        // Background Pulse
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(if (isLandscape) 200.dp else 300.dp)
                .scale(breathingScale)
                .clip(CircleShape)
                .background(breathingColor.copy(alpha = 0.2f))
        )
        
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(if (isLandscape) 150.dp else 200.dp)
                .scale(breathingScale * 0.8f)
                .clip(CircleShape)
                .background(breathingColor.copy(alpha = 0.4f))
        )
        
        // Breathing Text
        Text(
            text = breathingPhase,
            style = MaterialTheme.typography.headlineMedium, // Bigger text
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = textAlpha.coerceIn(0.3f, 1f)),
            modifier = Modifier.align(Alignment.Center) // Centered, no offset
        )

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Side: Title & Status
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "ZEN MODE",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.7f),
                        letterSpacing = 4.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TypewriterQuote()
                }

                // Center: Timer
                TimerDisplay(timeLeftSeconds = timeLeftSeconds)

                // Right Side: Exit
                ExitButton(onExit = onExit)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "ZEN MODE",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.7f),
                    letterSpacing = 4.sp
                )
                
                Spacer(modifier = Modifier.height(48.dp))
                
                TimerDisplay(timeLeftSeconds = timeLeftSeconds)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                TypewriterQuote()

                Spacer(modifier = Modifier.weight(1f))
                
                ExitButton(onExit = onExit)
            }
        }
    }
}

@Composable
fun TimerDisplay(timeLeftSeconds: Long) {
    val hrs = timeLeftSeconds / 3600
    val mins = (timeLeftSeconds % 3600) / 60
    val secs = timeLeftSeconds % 60
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (hrs > 0) {
            DigitGroup(hrs)
            Text(":", style = MaterialTheme.typography.displayLarge.copy(fontSize = 80.sp, fontWeight = FontWeight.Bold), color = Color.White)
        }
        DigitGroup(mins)
        Text(":", style = MaterialTheme.typography.displayLarge.copy(fontSize = 80.sp, fontWeight = FontWeight.Bold), color = Color.White)
        DigitGroup(secs)
    }
}

@Composable
fun DigitGroup(value: Long) {
    Row {
        RollingDigit((value / 10).toInt())
        RollingDigit((value % 10).toInt())
    }
}

@Composable
fun RollingDigit(digit: Int) {
    AnimatedContent(
        targetState = digit,
        transitionSpec = {
            if (targetState < initialState) { // Counting down
                slideInVertically { -it } + fadeIn() togetherWith slideOutVertically { it } + fadeOut()
            } else { // Counting up (shouldn't happen often in countdown but good to handle)
                slideInVertically { it } + fadeIn() togetherWith slideOutVertically { -it } + fadeOut()
            }
        },
        label = "rolling_digit"
    ) { targetDigit ->
        Text(
            text = "$targetDigit",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 100.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum" // Tabular (monospaced) figures
            ),
            color = Color.White
        )
    }
}

// ExitButton removed from here as it is redefined below


@Composable
fun Starfield(modifier: Modifier = Modifier) {
    val stars = remember { List(100) { Star(
        x = Random.nextFloat(),
        y = Random.nextFloat(),
        size = Random.nextFloat() * 3f + 1f,
        alpha = Random.nextFloat()
    ) } }

    val infiniteTransition = rememberInfiniteTransition(label = "star_twinkle")
    val twinkleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    Canvas(modifier = modifier) {
        stars.forEach { star ->
            drawCircle(
                color = Color.White.copy(alpha = (star.alpha * twinkleAlpha).coerceIn(0f, 1f)),
                radius = star.size,
                center = Offset(star.x * size.width, star.y * size.height)
            )
        }
    }
}

@Composable
fun TypewriterQuote() {
    val quotes = remember {
        listOf(
            "Deep work matters.", "One step at a time.", "Focus on the present.", "Breathe in, breathe out.",
            "You are doing great.", "Stay in the flow.", "Calm mind, strong focus.", "Embrace the silence.",
            "Progress, not perfection.", "Let go of distractions.", "Your potential is limitless.", "Peace begins with you.",
            "Simplicity is the key.", "Trust the process.", "Be here now.", "Find joy in the work.",
            "Clarity comes from calm.", "Energy flows where focus goes.", "Small steps, big results.", "Believe in yourself.",
            "Create with purpose.", "Silence the noise.", "Listen to your intuition.", "Balance is key.",
            "Gratitude changes everything.", "Kindness is strength.", "Patience is a virtue.", "Resilience is power.",
            "Dream big, start small.", "Action cures fear.", "Consistency is key.", "Discipline is freedom.",
            "Focus is a muscle.", "Rest is productive.", "Nature heals.", "Connect with yourself.",
            "Observe without judgment.", "Accept what is.", "Change is constant.", "Growth happens outside comfort.",
            "Challenges make you stronger.", "Failure is learning.", "Success is a journey.", "Happiness is a choice.",
            "Love what you do.", "Do what you love.", "Be the change.", "Lead by example.",
            "Inspire others.", "Make a difference.", "Live in the moment.", "Cherish every breath.",
            "You are enough.", "You are worthy.", "You are loved.", "You are safe.",
            "All is well.", "This too shall pass.", "The best is yet to come.", "Keep moving forward.",
            "Don't give up.", "Stay strong.", "Be brave.", "Be kind.",
            "Be humble.", "Be grateful.", "Be present.", "Be you.",
            "Shine your light.", "Share your gifts.", "Live your truth.", "Follow your heart.",
            "Trust your gut.", "Listen to your soul.", "Find your passion.", "Pursue your dreams.",
            "Create your reality.", "Manifest your desires.", "Attract abundance.", "Radiate positivity.",
            "Choose joy.", "Choose love.", "Choose peace.", "Choose happiness.",
            "Smile often.", "Laugh daily.", "Hug someone.", "Spread kindness.",
            "Make someone's day.", "Help a stranger.", "Volunteer your time.", "Donate to charity.",
            "Plant a tree.", "Save the planet.", "Protect nature.", "Love animals.",
            "Be a good human.", "Make the world better.", "Leave a legacy.", "Live with no regrets."
        ).shuffled()
    }
    
    var quoteIndex by remember { mutableIntStateOf(0) }
    var displayedText by remember { mutableStateOf("") }
    var alpha by remember { mutableFloatStateOf(0f) }
    
    LaunchedEffect(quoteIndex) {
        val targetQuote = quotes[quoteIndex]
        
        // Fade In
        animate(0f, 1f, animationSpec = tween(1000)) { value, _ -> alpha = value }
        
        // Type out
        for (i in 1..targetQuote.length) {
            displayedText = targetQuote.substring(0, i)
            delay(50)
        }
        
        // Stay
        delay(4000)
        
        // Fade Out
        animate(1f, 0f, animationSpec = tween(1000)) { value, _ -> alpha = value }
        
        displayedText = ""
        quoteIndex = (quoteIndex + 1) % quotes.size
    }

    Text(
        text = displayedText,
        style = MaterialTheme.typography.headlineSmall, // Bigger
        fontWeight = FontWeight.Bold, // Bold
        color = Color.White.copy(alpha = alpha), // Brighter
        minLines = 2, // Allow more space
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        modifier = Modifier.height(80.dp) // More height
    )
}

@Composable
fun ExitButton(onExit: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var showHint by remember { mutableStateOf(false) }
    
    LaunchedEffect(isPressed) {
        if (isPressed) {
            val duration = 3000L // 3 seconds
            val startTime = System.currentTimeMillis()
            while (isPressed && progress < 1f) {
                val elapsed = System.currentTimeMillis() - startTime
                progress = (elapsed / duration.toFloat()).coerceIn(0f, 1f)
                if (progress >= 1f) {
                    onExit()
                }
                delay(16) // ~60fps
            }
        } else {
            progress = 0f
        }
    }

    // Hint Timeout
    LaunchedEffect(showHint) {
        if (showHint) {
            delay(2000)
            showHint = false
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedVisibility(
            visible = showHint,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            Text(
                "Hold 3 seconds to exit",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Red.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold
            )
        }
        
        if (!showHint) {
            Text(
                "Hold to exit",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.5f)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            tryAwaitRelease()
                            isPressed = false
                        },
                        onTap = {
                            showHint = true
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Background Circle
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
            )
            
            // Progress Indicator
            CircularProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxSize(),
                color = Color.White,
                trackColor = Color.Transparent,
                strokeWidth = 4.dp
            )

            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Exit",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
    }
}
}

data class Star(val x: Float, val y: Float, val size: Float, val alpha: Float)

