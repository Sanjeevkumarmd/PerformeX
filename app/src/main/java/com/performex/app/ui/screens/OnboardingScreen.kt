package com.performex.app.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.components.GlossyButton
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.drawscope.clipRect

data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    userPreferences: com.performex.app.data.UserPreferences? = null, // Optional for preview/compatibility
    onNavigateToLogin: () -> Unit,
    onNavigateToDashboard: (() -> Unit)? = null,
    onNavigateToHRDashboard: (() -> Unit)? = null
) {
    // Auto-login check (Replacing Splash Screen)
    LaunchedEffect(Unit) {
        if (userPreferences != null && onNavigateToDashboard != null && onNavigateToHRDashboard != null) {
            val session = userPreferences.getUserSession()
            if (session != null) {
                if (session.role == "HR") {
                    onNavigateToHRDashboard()
                } else {
                    onNavigateToDashboard()
                }
            }
        }
    }

    val pages = listOf(
        OnboardingPage(
            "Welcome to PerformEx",
            "Your all-in-one platform for employee performance and HR management.",
            Icons.Default.Home,
            Color(0xFF00B0FF) // Cyan
        ),
        OnboardingPage(
            "Track Attendance",
            "Easily check-in and check-out to keep track of your work hours.",
            Icons.Default.DateRange,
            Color(0xFF00E676) // Green
        ),
        OnboardingPage(
            "Manage Tasks",
            "Stay organized with your daily tasks and boost your productivity.",
            Icons.Default.CheckCircle,
            Color(0xFFFFC400) // Amber
        ),
        OnboardingPage(
            "AI-Powered Insights",
            "Unlock the power of AI to analyze trends and optimize workflows.",
            Icons.Default.AutoAwesome,
            Color(0xFFD500F9) // Purple
        ),
        OnboardingPage(
            "Boost Performance",
            "Get AI-driven insights to improve your performance and grow.",
            Icons.Default.Star,
            Color(0xFFFF3D00) // Deep Orange
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Skip Button
        if (pagerState.currentPage < pages.size - 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onNavigateToLogin) {
                    Text("Skip", color = PrimaryBlue)
                }
            }
        }

        // Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            OnboardingPageContent(
                page = pages[page],
                isVisible = pagerState.currentPage == page,
                pageIndex = page
            )
        }

        // Indicators and Next Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(pages.size) { iteration ->
                    val color = if (pagerState.currentPage == iteration) PrimaryBlue else Color.Gray.copy(alpha = 0.5f)
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            // Next/Get Started Button
            // Next/Get Started Button
            GlossyButton(
                onClick = {
                    if (pagerState.currentPage < pages.size - 1) {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        onNavigateToLogin()
                    }
                },
                modifier = Modifier.height(50.dp),
                text = if (pagerState.currentPage == pages.size - 1) "Get Started" else null,
                content = if (pagerState.currentPage < pages.size - 1) {
                    { Icon(Icons.Default.ArrowForward, contentDescription = "Next", tint = Color.White) }
                } else null
            )
        }
    }
}

@Composable
fun OnboardingPageContent(page: OnboardingPage, isVisible: Boolean, pageIndex: Int) {
    val scale = remember { Animatable(0.5f) }
    val rotationZAnim = remember { Animatable(0f) }
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            when (pageIndex) {
                0 -> { // Welcome: Rising Bar Reveal & Shake
                    // Reset
                    scale.snapTo(1f)
                    alphaAnim.snapTo(1f)
                    offsetX.snapTo(0f)
                    offsetY.snapTo(0f)
                    
                    // We'll use a specific "reveal" progress for the logo
                    // 0f = fully hidden (bottom), 1f = fully visible
                    val revealAnim = Animatable(0f)
                    
                    launch {
                        // 1. Rise from bottom (Bar Chart effect) - Slower
                        revealAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(2500, easing = FastOutSlowInEasing)
                        )
                        
                        // 2. Shake/Gesture effect after rising - Slower
                        // Shake sequence
                        rotationZAnim.animateTo(-5f, tween(100, easing = LinearEasing))
                        rotationZAnim.animateTo(5f, tween(100, easing = LinearEasing))
                        rotationZAnim.animateTo(-3f, tween(100, easing = LinearEasing))
                        rotationZAnim.animateTo(3f, tween(100, easing = LinearEasing))
                        rotationZAnim.animateTo(0f, tween(100, easing = LinearEasing))
                    }
                    
                    // Text Slide In (delayed slightly)
                    launch {
                        offsetX.snapTo(-100f)
                        alphaAnim.snapTo(0f)
                        delay(500)
                        launch { offsetX.animateTo(0f, spring()) }
                        launch { alphaAnim.animateTo(1f, tween(500)) }
                    }
                }
                1 -> { // Attendance: Slide In
                    offsetX.snapTo(300f)
                    scale.snapTo(1f)
                    alphaAnim.snapTo(0f)
                    offsetY.snapTo(0f)
                    rotationZAnim.snapTo(0f)
                    
                    launch {
                        offsetX.animateTo(0f, tween(500, easing = FastOutSlowInEasing))
                    }
                    launch {
                        alphaAnim.animateTo(1f, tween(300))
                    }
                }
                2 -> { // Tasks: Vertical Bounce
                    scale.snapTo(1f)
                    offsetX.snapTo(0f)
                    alphaAnim.snapTo(1f)
                    rotationZAnim.snapTo(0f)
                    
                    launch {
                        offsetY.animateTo(
                            targetValue = -30f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(600, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            )
                        )
                    }
                }
                3 -> { // AI: Rhythmic Pulse
                    scale.snapTo(1f)
                    offsetX.snapTo(0f)
                    offsetY.snapTo(0f)
                    alphaAnim.snapTo(1f)
                    rotationZAnim.snapTo(0f)

                    launch {
                        scale.animateTo(
                            targetValue = 1.2f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(800, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            )
                        )
                    }
                }
                4 -> { // Performance: Smooth Spin
                    scale.snapTo(1f)
                    offsetX.snapTo(0f)
                    offsetY.snapTo(0f)
                    alphaAnim.snapTo(1f)
                    
                    launch {
                        rotationZAnim.animateTo(
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(3000, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            )
                        )
                    }
                }
            }
        } else {
            // Exit Animation: Fade out
            launch {
                alphaAnim.animateTo(0f, tween(300))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon without background
        // Icon or Logo
        if (pageIndex == 0) {
            // Rising Reveal Animation
            val revealProgress = remember { Animatable(0f) }
            LaunchedEffect(isVisible) {
                if (isVisible) {
                    revealProgress.snapTo(0f)
                    revealProgress.animateTo(1f, tween(2500, easing = FastOutSlowInEasing))
                }
            }

            // Fixed height container to ensure text alignment across pages
            Box(
                modifier = Modifier.height(350.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(300.dp) // HUGE Logo (300dp)
                        .graphicsLayer {
                            rotationZ = rotationZAnim.value // Shake effect
                        }
                        .drawWithCache {
                            onDrawWithContent {
                                // Clip from bottom to top based on progress
                                clipRect(
                                    left = 0f,
                                    top = size.height * (1f - revealProgress.value),
                                    right = size.width,
                                    bottom = size.height
                                ) {
                                    this@onDrawWithContent.drawContent()
                                }
                            }
                        }
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = com.performex.app.R.drawable.app_logo),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else {
            // Fixed height container for icons too
            Box(
                modifier = Modifier.height(350.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = page.icon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(140.dp)
                        .graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                            translationX = if (pageIndex == 1) offsetX.value else 0f
                            translationY = if (pageIndex == 2) offsetY.value else 0f
                            rotationZ = rotationZAnim.value
                            alpha = alphaAnim.value
                        },
                    tint = page.color
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        
        // Title Animation
        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.graphicsLayer {
                if (pageIndex == 0) {
                    translationX = offsetX.value // Slide in "Welcome to PerformEx"
                    alpha = alphaAnim.value
                }
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
