package com.performex.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import coil.compose.AsyncImage
import androidx.compose.ui.graphics.Brush
import com.performex.app.ui.theme.PrimaryBlue
import androidx.compose.ui.graphics.vector.rememberVectorPainter

@Composable
fun UserProfileImage(
    profilePictureUrl: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = "Profile Picture",
    contentScale: ContentScale = ContentScale.Crop,
    onClick: (() -> Unit)? = null,
    showBadge: Boolean = true
) {
    val context = LocalContext.current
    
    val resId = remember(profilePictureUrl) {
        val mappedUrl = when (profilePictureUrl) {
            "avatar_male_lion" -> "avatar_pro_lion"
            "avatar_male_bear" -> "avatar_pro_bear"
            "avatar_male_wolf" -> "avatar_pro_wolf"
            "avatar_male_eagle" -> "avatar_pro_eagle"
            "avatar_female_cat" -> "avatar_pro_cat"
            "avatar_female_rabbit" -> "avatar_pro_rabbit"
            "avatar_female_fox" -> "avatar_pro_fox"
            "avatar_female_owl" -> "avatar_pro_owl"
            "avatar_male_tiger" -> "avatar_pro_tiger"
            "avatar_female_panda" -> "avatar_pro_panda"
            "avatar_male_giraffe" -> "avatar_pro_giraffe"
            "avatar_female_dog" -> "avatar_pro_dog"
            else -> profilePictureUrl
        }

        if (mappedUrl.startsWith("avatar_")) {
            context.resources.getIdentifier(mappedUrl, "drawable", context.packageName)
        } else {
            0
        }
    }

    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        Dialog(onDismissRequest = { showDialog = false }) {
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(4.dp, PrimaryBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (resId != 0) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (profilePictureUrl.isNotEmpty()) {
                    AsyncImage(
                        model = profilePictureUrl,
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        error = rememberVectorPainter(Icons.Default.Person),
                        placeholder = rememberVectorPainter(Icons.Default.Person)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = contentDescription,
                        modifier = Modifier.size(150.dp),
                        tint = Color.Gray
                    )
                }
                
                // Badge in Dialog
                if (showBadge) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 20.dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF4FACFE), Color(0xFF00F2FE))
                                ),
                                shape = RoundedCornerShape(50)
                            )
                            .border(1.dp, Color.White, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        androidx.compose.material3.Text(
                            text = "PerformEx",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .border(2.dp, PrimaryBlue, CircleShape)
            .clickable { 
                if (onClick != null) {
                    onClick()
                } else {
                    showDialog = true 
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (resId != 0) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = contentScale
            )
        } else if (profilePictureUrl.isNotEmpty()) {
            AsyncImage(
                model = profilePictureUrl,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = contentScale,
                error = rememberVectorPainter(Icons.Default.Person),
                placeholder = rememberVectorPainter(Icons.Default.Person)
            )
        } else {
            // Fallback icon if no URL and no local avatar
             Icon(
                imageVector = Icons.Default.Person,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxSize(0.6f)
            )
        }
        
        // Badge Overlay
        if (showBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-4).dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF4FACFE), // Light Blue
                                Color(0xFF00F2FE)  // Cyan/Glow Blue
                            )
                        ),
                        shape = RoundedCornerShape(50) // Pill shape
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White.copy(alpha = 0.8f), Color.Transparent)
                        ),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                androidx.compose.material3.Text(
                    text = "PerformEx",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = 8.sp
                )
            }
        }
    }
}

fun getAvatarForGender(gender: String): String {
    val maleAvatars = listOf("avatar_pro_lion", "avatar_pro_bear", "avatar_pro_wolf", "avatar_pro_eagle", "avatar_pro_tiger", "avatar_pro_giraffe")
    val femaleAvatars = listOf("avatar_pro_cat", "avatar_pro_rabbit", "avatar_pro_fox", "avatar_pro_owl", "avatar_pro_panda", "avatar_pro_dog")
    
    return when (gender.lowercase()) {
        "male", "m" -> maleAvatars.random()
        "female", "f" -> femaleAvatars.random()
        else -> (maleAvatars + femaleAvatars).random()
    }
}
