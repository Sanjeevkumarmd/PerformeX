package com.performex.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable
fun SkeletonLoader(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp)
) {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f),
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim.value, y = translateAnim.value)
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun DashboardSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // News Carousel Skeleton
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SkeletonLoader(modifier = Modifier.size(24.dp).clip(RoundedCornerShape(4.dp)))
                Spacer(modifier = Modifier.width(8.dp))
                SkeletonLoader(modifier = Modifier.width(150.dp).height(24.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            SkeletonLoader(modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)))
        }

        // Top Stats Grid Skeleton
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SkeletonLoader(modifier = Modifier.weight(1f).height(80.dp))
                SkeletonLoader(modifier = Modifier.weight(1f).height(80.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SkeletonLoader(modifier = Modifier.weight(1f).height(80.dp))
                SkeletonLoader(modifier = Modifier.weight(1f).height(80.dp))
            }
        }

        // Department Breakdown Skeleton
        SkeletonLoader(modifier = Modifier.fillMaxWidth().height(150.dp))

        // Pending Approvals Skeleton
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SkeletonLoader(modifier = Modifier.width(150.dp).height(24.dp))
                SkeletonLoader(modifier = Modifier.width(60.dp).height(24.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(3) {
                    SkeletonLoader(modifier = Modifier.fillMaxWidth().height(100.dp))
                }
            }
        }
    }
}
