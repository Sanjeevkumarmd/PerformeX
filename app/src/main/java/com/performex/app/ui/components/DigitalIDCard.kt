package com.performex.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.util.QRCodeGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun DigitalIDCard(
    name: String,
    role: String,
    profilePictureUrl: String,
    idNumber: String,
    department: String = "Engineering",
    joiningDate: String = "Jan 2024",
    tier: String = "GOLD",
    gender: String,
    dob: String,
    address: String
) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    
    // Rotation State (Tilt Effect)
    var rotationX by remember { mutableFloatStateOf(0f) }
    var rotationY by remember { mutableFloatStateOf(0f) }

    // Flip State
    var isFlipped by remember { mutableStateOf(false) }
    val flipRotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "flip"
    )

    // Animations (Subtle Loop)
    val infiniteTransition = rememberInfiniteTransition(label = "card_animations")
    


    // Subtle Shimmer Translate
    val shimmerTranslate by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    if (it.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                        val xTilt = it.values[0]
                        val yTilt = it.values[1]
                        rotationY = -(xTilt * 2f).coerceIn(-15f, 15f)
                        rotationX = (yTilt * 2f).coerceIn(-15f, 15f)
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    // Tier Brushes
    val cardBrush = when (tier) {
        "PLATINUM" -> Brush.linearGradient(
            colors = listOf(Color(0xFFE5E4E2), Color(0xFFFFFFFF), Color(0xFFB0C4DE), Color(0xFFE5E4E2)),
            start = Offset(0f, 0f), end = Offset(1000f, 1000f)
        )
        "SILVER" -> Brush.linearGradient(
            colors = listOf(Color(0xFFC0C0C0), Color(0xFFE8E8E8), Color(0xFFA9A9A9), Color(0xFFC0C0C0)),
            start = Offset(0f, 0f), end = Offset(1000f, 1000f)
        )
        "BRONZE" -> Brush.linearGradient(
            colors = listOf(Color(0xFFCD7F32), Color(0xFFD2B48C), Color(0xFFA0522D), Color(0xFFCD7F32)),
            start = Offset(0f, 0f), end = Offset(1000f, 1000f)
        )
        else -> Brush.linearGradient( // GOLD (Default)
            colors = listOf(Color(0xFFBF953F), Color(0xFFFCF6BA), Color(0xFFB38728), Color(0xFFFBF5B7), Color(0xFFAA771C)),
            start = Offset(0f, 0f), end = Offset(1000f, 1000f)
        )
    }
    
    val textColor = if (tier == "PLATINUM" || tier == "SILVER") Color(0xFF212121) else Color(0xFF3E2723)

    // Holographic Overlay
    val holoBrush = Brush.linearGradient(
        colors = listOf(Color.Transparent, Color(0x30FFFFFF), Color.Transparent),
        start = Offset(0f + (rotationY * 10) + shimmerTranslate, 0f + (rotationX * 10)),
        end = Offset(500f + (rotationY * 10) + shimmerTranslate, 500f + (rotationX * 10)),
        tileMode = TileMode.Mirror
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .graphicsLayer {
                this.rotationX = rotationX
                this.rotationY = rotationY + flipRotation
                cameraDistance = 16f * density
                
                // Dynamic Shadow: Removed as per request
                shadowElevation = 0f
                
                shape = RoundedCornerShape(24.dp)
                clip = true
            }
            .clickable { isFlipped = !isFlipped }
            .background(brush = cardBrush, shape = RoundedCornerShape(24.dp))
    ) {
        // Animated Border Layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = if (tier == "PLATINUM") listOf(Color.White, Color(0xFFB0C4DE), Color.White) 
                                 else listOf(Color(0xFFBF953F), Color(0xFFFCF6BA), Color(0xFFBF953F)),
                        start = Offset(0f + shimmerTranslate, 0f),
                        end = Offset(200f + shimmerTranslate, 200f),
                        tileMode = TileMode.Mirror
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
        )
        
        // Static Slim Black Border
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(1.dp, Color.Black.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
        )

        // Content
        if (flipRotation <= 90f) {
            FrontContent(
                name = name,
                role = role,
                profilePictureUrl = profilePictureUrl,
                idNumber = idNumber,
                holoBrush = holoBrush,
                textColor = textColor,
                tier = tier,
                gender = gender
            )
        } else {
            Box(modifier = Modifier.graphicsLayer { scaleX = -1f }) {
                BackContent(
                    idNumber = idNumber,
                    department = department,
                    joiningDate = joiningDate,
                    holoBrush = holoBrush,
                    textColor = textColor,
                    dob = dob,
                    address = address
                )
            }
        }
    }
}

@Composable
fun FrontContent(
    name: String,
    role: String,
    profilePictureUrl: String,
    idNumber: String,
    holoBrush: Brush,
    textColor: Color,
    tier: String,
    gender: String
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Holographic Shine
        Box(modifier = Modifier.fillMaxSize().background(holoBrush))

        // Pattern Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 40f
            for (x in 0..size.width.toInt() step step.toInt()) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.05f),
                    start = Offset(x.toFloat(), 0f),
                    end = Offset(x.toFloat(), size.height),
                    strokeWidth = 1f
                )
            }
        }

        // Top: PerformEX
        Text(
            text = "PerformEX",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = textColor.copy(alpha = 0.7f),
            letterSpacing = 1.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp)
        )

        // Center: Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Side: Profile Picture & Badge (Overlay)
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier.width(100.dp).height(105.dp) // Ensure enough height for overlay
                ) {
                    // Profile Picture
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                            .shadow(6.dp, CircleShape)
                            .align(Alignment.TopCenter)
                    ) {
                        UserProfileImage(
                            profilePictureUrl = profilePictureUrl,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    
                    // PerformEX Badge (Overlay)
                    Box(
                        modifier = Modifier
                            .offset(y = (-4).dp) // Slight overlap upwards into the picture
                            .background(Color(0xFF007AFF), RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White, RoundedCornerShape(12.dp)) // White border for pop
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "PerformEX",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(20.dp))

                // Right Side: User Details
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start // Explicit Start Alignment
                ) {
                    // Name
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = name.uppercase(),
                            style = MaterialTheme.typography.headlineSmall, // Bigger Font
                            fontWeight = FontWeight.ExtraBold,
                            color = textColor,
                            letterSpacing = 0.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (tier == "GOLD" || tier == "PLATINUM") {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Verified",
                                tint = Color(0xFF007AFF),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    // Role
                    Text(
                        text = role,
                        style = MaterialTheme.typography.titleMedium, // Bigger Font
                        color = textColor.copy(alpha = 0.9f),
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // ID Number (ATM Style)
                    Text(
                        text = idNumber,
                        style = androidx.compose.ui.text.TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp,
                            shadow = Shadow(
                                color = Color.White.copy(alpha = 0.5f),
                                offset = Offset(1f, 1f),
                                blurRadius = 2f
                            )
                        ),
                        color = textColor
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Gender
                    Text(
                        text = gender,
                        style = MaterialTheme.typography.labelMedium,
                        color = textColor.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

    }
}

@Composable
fun BackContent(
    idNumber: String,
    department: String,
    joiningDate: String,
    holoBrush: Brush,
    textColor: Color,
    dob: String,
    address: String
) {
    var qrCodeBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(idNumber) {
        withContext(Dispatchers.IO) {
            qrCodeBitmap = QRCodeGenerator.generateQRCode(idNumber)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Holographic Shine
        Box(modifier = Modifier.fillMaxSize().background(holoBrush))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Top Left: PerformEX
            Text(
                text = "PerformEX",
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // QR Code
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (qrCodeBitmap != null) {
                        Image(
                            bitmap = qrCodeBitmap!!.asImageBitmap(),
                            contentDescription = "QR Code",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize().background(Color.Black))
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                ) {
                    DetailItem(label = "Department", value = department, color = textColor)
                    Spacer(modifier = Modifier.height(10.dp))
                    DetailItem(label = "Joined", value = joiningDate, color = textColor)
                    Spacer(modifier = Modifier.height(10.dp))
                    DetailItem(label = "DOB", value = dob, color = textColor)
                    Spacer(modifier = Modifier.height(10.dp))
                    DetailItem(label = "Location", value = address, color = textColor)
                }
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(alpha = 0.6f),
            fontSize = 10.sp,
            letterSpacing = 1.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
