package com.performex.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun GlossyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    backgroundColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    content: (@Composable () -> Unit)? = null
) {
    var buttonSize by remember { mutableStateOf(IntSize.Zero) }
    val interactionSource = remember { MutableInteractionSource() }
    val coroutineScope = rememberCoroutineScope()
    
    // Animation state for the glossy ripple
    val rippleAlpha = remember { Animatable(0f) }
    val rippleRadius = remember { Animatable(0f) }
    val rippleCenter = remember { mutableStateOf(Offset.Zero) }

    val effectiveBackgroundColor = if (enabled) backgroundColor else backgroundColor.copy(alpha = 0.5f)

    // Observe interactions for ripple effect
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is androidx.compose.foundation.interaction.PressInteraction.Press) {
                val pressPosition = interaction.pressPosition
                rippleCenter.value = pressPosition
                
                coroutineScope.launch {
                    rippleAlpha.snapTo(0.5f)
                    rippleRadius.snapTo(0f)
                    
                    launch {
                        rippleRadius.animateTo(
                            targetValue = maxOf(buttonSize.width, buttonSize.height).toFloat() * 1.5f,
                            animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        rippleAlpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 400, easing = LinearEasing)
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(50))
            .background(effectiveBackgroundColor)
            .onSizeChanged { buttonSize = it }
            .clickable(
                interactionSource = interactionSource,
                indication = null, // We draw our own ripple
                enabled = enabled && !isLoading,
                onClick = onClick
            )
            .drawWithContent {
                drawContent()
                
                // Draw the glossy ripple
                if (rippleAlpha.value > 0f && rippleRadius.value > 0f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = rippleAlpha.value),
                                Color.White.copy(alpha = 0f)
                            ),
                            center = rippleCenter.value,
                            radius = rippleRadius.value
                        ),
                        radius = rippleRadius.value,
                        center = rippleCenter.value
                    )
                }
                
                // Add a permanent subtle top gloss for "glassy" feel
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.3f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.5f
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            androidx.compose.material3.CircularProgressIndicator(
                color = contentColor,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        } else {
            if (text != null) {
                Text(
                    text = text,
                    color = contentColor,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            } else if (content != null) {
                Box(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                    content()
                }
            }
        }
    }
}
