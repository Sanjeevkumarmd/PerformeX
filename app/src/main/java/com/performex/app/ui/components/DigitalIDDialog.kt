package com.performex.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun DigitalIDDialog(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    name: String,
    role: String,
    profilePictureUrl: String,
    idNumber: String,
    department: String,
    joiningDate: String,
    tier: String,
    gender: String,
    dob: String,
    address: String
) {
    if (isVisible) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                usePlatformDefaultWidth = false, // Full screen width for custom layout
                decorFitsSystemWindows = false
            )
        ) {
            // Transparent Background Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Animated Card Content
                var showCard by remember { mutableStateOf(false) }
                
                LaunchedEffect(Unit) {
                    showCard = true
                }

                AnimatedVisibility(
                    visible = showCard,
                    enter = androidx.compose.animation.slideInVertically(
                        initialOffsetY = { fullHeight -> fullHeight }, // Slide up from bottom
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow // Heavy feel
                        )
                    ) + fadeIn(),
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Prevent click propagation to background
                    Box(modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Consume clicks
                    )) {
                        DigitalIDCard(
                            name = name,
                            role = role,
                            profilePictureUrl = profilePictureUrl,
                            idNumber = idNumber,
                            department = department,
                            joiningDate = joiningDate,
                            tier = tier,
                            gender = gender,
                            dob = dob,
                            address = address
                        )
                    }
                }
            }
        }
    }
}
