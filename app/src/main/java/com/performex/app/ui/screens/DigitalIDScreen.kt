package com.performex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.blur
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.performex.app.ui.components.DigitalIDCard

@Composable
fun DigitalIDScreen(
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository,
    onBack: () -> Unit
) {
    var userName by remember { mutableStateOf("User") }
    var userRole by remember { mutableStateOf("Employee") }
    var userProfilePictureUrl by remember { mutableStateOf("") }
    var employeeId by remember { mutableStateOf("PX-DEMO-2025") }
    var department by remember { mutableStateOf("General") }
    var joiningDate by remember { mutableStateOf("2024") }
    var tier by remember { mutableStateOf("GOLD") }
    var gender by remember { mutableStateOf("N/A") }
    var dob by remember { mutableStateOf("N/A") }
    var address by remember { mutableStateOf("N/A") }

    LaunchedEffect(Unit) {
        val currentUser = authRepository.currentUser
        if (currentUser != null) {
            val user = firestoreRepository.getUser(currentUser.uid)
            if (user != null) {
                userName = user.name
                userProfilePictureUrl = user.profilePictureUrl
                tier = user.cardTier
                gender = user.gender
                dob = user.dateOfBirth
                
                if (user is com.performex.app.data.EmployeeProfile) {
                    userRole = if (user.designation.isNotEmpty()) user.designation else user.role.name
                    employeeId = if (user.digitalId.isNotEmpty()) user.digitalId else (if (user.employeeId.isNotEmpty()) user.employeeId else "PX-${user.uid.take(4).uppercase()}")
                    department = if (user.department.isNotEmpty()) user.department else "General"
                    joiningDate = if (user.joiningDate.isNotEmpty()) user.joiningDate else "2024"
                    address = user.address
                } else {
                    userRole = user.role.name
                    employeeId = if (user.digitalId.isNotEmpty()) user.digitalId else "PRXHR-${user.uid.take(3).uppercase()}"
                    address = user.officeBranch
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black), // Fallback
        contentAlignment = Alignment.Center
    ) {
        // Ambient Background with Blur
        Box(modifier = Modifier.fillMaxSize()) {
            // Blue Blob
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .align(Alignment.TopStart)
                    .offset(x = (-100).dp, y = (-100).dp)
                    .background(Color(0xFF007AFF).copy(alpha = 0.3f), CircleShape)
                    .blur(100.dp)
            )
            // Purple Blob
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 100.dp, y = 100.dp)
                    .background(Color(0xFF9C27B0).copy(alpha = 0.3f), CircleShape)
                    .blur(100.dp)
            )
        }

        // Close Button
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                "DIGITAL ACCESS PASS",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.7f),
                letterSpacing = 4.sp
            )
            
            Spacer(modifier = Modifier.height(40.dp))

            DigitalIDCard(
                name = userName,
                role = userRole,
                profilePictureUrl = userProfilePictureUrl,
                idNumber = employeeId,
                department = department,
                joiningDate = joiningDate,
                tier = tier,
                gender = gender,
                dob = dob,
                address = address
            )

            Spacer(modifier = Modifier.height(60.dp))

            // Updated Text with Icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp)).padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.TouchApp,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Tap to flip • No NFC needed",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}
