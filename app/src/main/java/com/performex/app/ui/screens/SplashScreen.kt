package com.performex.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    userPreferences: com.performex.app.data.UserPreferences,
    onNavigateToLogin: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToHRDashboard: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "SplashAnimations")

    // Text Pulse Animation
    val textScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "TextPulse"
    )

    // Icon Scale Animation
    val iconScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "IconPulse"
    )

    // Background Gradient Animation
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GradientShift"
    )

    LaunchedEffect(Unit) {
        // No delay for instant load
        
        println("SplashScreen: Checking user session...")
        val session = userPreferences.getUserSession()
        println("SplashScreen: Session: $session")
        
        if (session != null) {
            if (session.role == "HR") {
                println("SplashScreen: Navigating to HR Dashboard")
                onNavigateToHRDashboard()
            } else {
                println("SplashScreen: Navigating to Dashboard")
                onNavigateToDashboard()
            }
        } else {
            println("SplashScreen: Navigating to Login (via Onboarding)")
            onNavigateToLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background), // Adaptive background
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated Icon
            Image(
                painter = androidx.compose.ui.res.painterResource(id = com.performex.app.R.drawable.app_logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(200.dp) // Increased size for better visibility
                    .scale(iconScale)
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            // Animated Text
            Text(
                text = "PerformEx",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground // Adaptive text color
                ),
                modifier = Modifier.scale(textScale)
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Loader
            SegmentedProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary // Adaptive loader color
            )
        }
    }
}

@Composable
fun SegmentedProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    segmentCount: Int = 8,
    durationMillis: Int = 1000
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loader")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Canvas(modifier = modifier) {
        val segmentAngle = 360f / segmentCount
        val radius = size.minDimension / 2
        val segmentHeight = radius * 0.4f
        val segmentWidth = radius * 0.15f
        val cornerRadius = androidx.compose.ui.geometry.CornerRadius(segmentWidth / 2)

        rotate(angle) {
            for (i in 0 until segmentCount) {
                rotate(degrees = i * segmentAngle) {
                    val alpha = (i.toFloat() / segmentCount)
                    drawRoundRect(
                        color = color.copy(alpha = 0.3f + 0.7f * alpha),
                        topLeft = Offset(center.x - segmentWidth / 2, center.y - radius),
                        size = androidx.compose.ui.geometry.Size(segmentWidth, segmentHeight),
                        cornerRadius = cornerRadius
                    )
                }
            }
        }
    }
}
