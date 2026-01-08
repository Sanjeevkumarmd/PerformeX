package com.performex.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

@Composable
fun DailyPulseWidget() {
    var selectedMood by remember { mutableStateOf<String?>(null) }
    var tip by remember { mutableStateOf("") }
    var showTip by remember { mutableStateOf(false) }

    // Auto-hide Timer
    // Auto-hide Timer
    LaunchedEffect(selectedMood) {
        if (selectedMood != null) {
            showTip = true
            kotlinx.coroutines.delay(5000) // 5 seconds
            showTip = false
            kotlinx.coroutines.delay(500) // Wait for fade out
            selectedMood = null // Reset selection
        }
    }

    val moods = listOf(
        "🔥" to "On Fire!",
        "😀" to "Good",
        "😐" to "Okay",
        "😫" to "Tired",
        "🧊" to "Burnt Out"
    )

    val tips = mapOf(
        "🔥" to "Your energy is contagious! Channel this fire into your most challenging project today. You are unstoppable!",
        "😀" to "Positivity fuels productivity! Keep this momentum going and maybe help a teammate out. Great job!",
        "😐" to "Balance is key. You're doing just fine. A steady pace wins the race. Keep moving forward!",
        "😫" to "It's okay to feel tired. Listen to your body. Prioritize what truly matters and leave the rest for tomorrow.",
        "🧊" to "Your well-being is the priority. Step away, take a deep breath, and recharge. You can't pour from an empty cup."
    )

    // Breathing Animation for Emojis
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "breathing")
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = tween(1500, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "breathing_scale"
    )

    // Dark Gradient Animation for AI Tip
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = tween(3000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "gradient_offset"
    )

    // Mood-Specific Gradients
    val moodGradients = mapOf(
        "🔥" to listOf(Color(0xFFFF512F), Color(0xFFDD2476)), // Fire: Red/Orange
        "😀" to listOf(Color(0xFF11998e), Color(0xFF38ef7d)), // Good: Green/Teal
        "😐" to listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0)), // Okay: Purple/Blue
        "😫" to listOf(Color(0xFF3E5151), Color(0xFFDECBA4)), // Tired: Grey/Beige
        "🧊" to listOf(Color(0xFF000428), Color(0xFF004e92))  // Burnt Out: Dark Blue
    )

    val currentGradient = moodGradients[selectedMood] ?: listOf(
        Color(0xFF2D0C57), Color(0xFF4A148C), Color(0xFF24243E) // Default
    )

    val tipBrush = androidx.compose.ui.graphics.Brush.linearGradient(
        colors = currentGradient,
        start = androidx.compose.ui.geometry.Offset(0f + gradientOffset, 0f),
        end = androidx.compose.ui.geometry.Offset(500f + gradientOffset, 500f),
        tileMode = androidx.compose.ui.graphics.TileMode.Mirror
    )

    PerformExCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "How are you feeling today?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(16.dp))

    var hoveredMood by remember { mutableStateOf<String?>(null) }

    // ... (existing code)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                moods.forEach { (emoji, label) ->
                    Box(contentAlignment = Alignment.TopCenter) {
                        MoodItem(
                            emoji = emoji,
                            isSelected = selectedMood == emoji,
                            breathingScale = breathingScale,
                            onClick = {
                                selectedMood = emoji
                                tip = tips[emoji] ?: ""
                            },
                            onHover = { isHovered ->
                                hoveredMood = if (isHovered) label else null
                            }
                        )
                        
                        androidx.compose.animation.AnimatedVisibility(
                            visible = hoveredMood == label,
                            enter = fadeIn() + androidx.compose.animation.scaleIn(),
                            exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.scaleOut(),
                            modifier = Modifier.offset(y = (-40).dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showTip,
                enter = fadeIn() + slideInVertically(),
                exit = androidx.compose.animation.shrinkVertically(
                    animationSpec = tween(500),
                    shrinkTowards = Alignment.Top
                ) + androidx.compose.animation.fadeOut(animationSpec = tween(500))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .background(
                            brush = tipBrush,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Daily Comfort",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black.copy(alpha = 0.5f),
                                offset = androidx.compose.ui.geometry.Offset(1f, 1f),
                                blurRadius = 2f
                            )
                        ),
                        color = Color.White,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}



@Composable
fun MoodItem(
    emoji: String,
    isSelected: Boolean,
    breathingScale: Float,
    onClick: () -> Unit,
    onHover: (Boolean) -> Unit = {}
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.3f else breathingScale, // Higher bounce on select
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .scale(scale)
            .clip(CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        try {
                            withTimeout(300) {
                                tryAwaitRelease()
                            }
                        } catch (e: TimeoutCancellationException) {
                            onHover(true)
                            tryAwaitRelease()
                            onHover(false)
                        }
                    },
                    onTap = { onClick() }
                )
            }
            .background(if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else Color.Transparent)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emoji,
            fontSize = 32.sp,
            style = androidx.compose.ui.text.TextStyle(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color.Black.copy(alpha = 0.3f),
                    offset = androidx.compose.ui.geometry.Offset(0f, 4f),
                    blurRadius = 4f
                )
            )
        )
    }
}
