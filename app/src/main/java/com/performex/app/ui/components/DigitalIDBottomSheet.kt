package com.performex.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalIDBottomSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    name: String,
    role: String,
    profilePictureUrl: String,
    idNumber: String,
    department: String,
    joiningDate: String,
    tier: String = "GOLD",
    gender: String,
    dob: String,
    address: String
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (isVisible) {
        val isDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
        
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = if (isDarkTheme) MaterialTheme.colorScheme.surface else Color(0xFFF5F5F5), // Grey in Light Mode
            dragHandle = {
                androidx.compose.material3.BottomSheetDefaults.DragHandle(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "DIGITAL ACCESS PASS",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    letterSpacing = 2.sp
                )
                
                Spacer(modifier = Modifier.height(32.dp))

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

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Tap card to flip • Works offline",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
