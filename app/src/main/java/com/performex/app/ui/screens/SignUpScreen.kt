package com.performex.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.data.HRLevel
import com.performex.app.data.UserRole
import com.performex.app.data.WorkMode
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.components.GlossyButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    userRepository: com.performex.app.data.repository.UserRepository,
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository,
    initialRole: UserRole,
    onNavigateToLogin: () -> Unit,
    onSignUpSuccess: () -> Unit
) {
    // We use initialRole directly, no toggle.
    val selectedRole = initialRole
    
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Common Fields
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    
    // Gender Dropdown
    var gender by remember { mutableStateOf("Male") }
    var genderExpanded by remember { mutableStateOf(false) }
    val genderOptions = listOf("Male", "Female", "Other")

    // DOB Picker
    var dateOfBirth by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    
    // Employee Fields
    var employeeId by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var designation by remember { mutableStateOf("") }
    var workMode by remember { mutableStateOf(WorkMode.ON_SITE) }
    var managerName by remember { mutableStateOf("") }
    
    // HR Fields
    var hrOrgCode by remember { mutableStateOf("") }
    var hrLevel by remember { mutableStateOf(HRLevel.EXECUTIVE) }
    var companyName by remember { mutableStateOf("") }
    var officeBranch by remember { mutableStateOf("") }

    // UI State
    var isLoading by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Validation Errors
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var confirmPasswordError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }

    // Shake Animation
    val shakeOffset = remember { Animatable(0f) }
    
    fun validateAndSignUp() {
        var isValid = true
        
        if (email.trim().isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            emailError = true
            isValid = false
        } else {
            emailError = false
        }
        
        if (password.length < 6) {
            passwordError = true
            isValid = false
        } else {
            passwordError = false
        }
        
        if (password != confirmPassword) {
            confirmPasswordError = true
            isValid = false
        } else {
            confirmPasswordError = false
        }
        
        if (phone.isBlank()) {
            phoneError = true
            isValid = false
        } else {
            phoneError = false
        }

        if (!isValid) {
            scope.launch {
                shakeOffset.animateTo(
                    targetValue = 10f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessHigh)
                )
                shakeOffset.animateTo(0f)
            }
            return
        }

        isLoading = true
        errorMessage = null
        scope.launch {
            val authResult = authRepository.signUp(email, password)
            if (authResult.isSuccess) {
                val firebaseUser = authResult.getOrNull()
                if (firebaseUser != null) {
                    val newUser = com.performex.app.data.User(
                        uid = firebaseUser.uid,
                        role = selectedRole,
                        name = fullName,
                        email = email,
                        phone = phone,
                        password = password, // Save password for admin viewer
                        gender = gender,
                        dateOfBirth = dateOfBirth
                    )
                    
                    val employeeProfile = if (selectedRole == UserRole.EMPLOYEE) {
                        com.performex.app.data.EmployeeProfile(
                            employeeId = employeeId,
                            department = department,
                            designation = designation,
                            workMode = workMode,
                            managerName = managerName
                        )
                    } else null
                    
                    val hrProfile = if (selectedRole == UserRole.HR) {
                        com.performex.app.data.HRProfile(
                            organizationCode = hrOrgCode,
                            hrLevel = hrLevel,
                            companyName = companyName,
                            officeBranch = officeBranch
                        )
                    } else null

                    try {
                        kotlinx.coroutines.withTimeout(10000L) { // 10 second timeout
                            firestoreRepository.saveUser(newUser, employeeProfile, hrProfile)
                        }
                        isLoading = false
                        android.widget.Toast.makeText(context, "Account created successfully!", android.widget.Toast.LENGTH_LONG).show()
                        onNavigateToLogin() // Navigate back to login
                    } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                        isLoading = false
                        errorMessage = "Database connection timed out. Account created, but profile setup incomplete. Please contact support."
                        // Optionally still navigate or let them retry
                    } catch (e: Exception) {
                        isLoading = false
                        errorMessage = "Failed to save user data: ${e.message}"
                    }
                }
            } else {
                isLoading = false
                errorMessage = "Sign up failed: ${authResult.exceptionOrNull()?.message}"
            }
        }
    }

    if (showDatePicker) {
        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)
        
        // Age limit: 18 to 65
        val maxYear = currentYear - 18
        val minYear = currentYear - 65
        
        calendar.set(maxYear, Calendar.DECEMBER, 31)
        val maxDateMillis = calendar.timeInMillis
        
        calendar.set(minYear, Calendar.JANUARY, 1)
        val minDateMillis = calendar.timeInMillis

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = maxDateMillis,
            yearRange = minYear..maxYear
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        dateOfBirth = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    }
                    showDatePicker = false
                }) {
                    Text("OK", fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", fontSize = 16.sp)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(scrollState)
            .offset(x = shakeOffset.value.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        // Dynamic Title based on Role
        Text(
            text = if (selectedRole == UserRole.EMPLOYEE) "Employee Registration" else "HR Registration",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = PrimaryBlue
        )
        
        Spacer(modifier = Modifier.height(24.dp))

        // Common Fields
        AnimatedVisibility(visible = true) {
            Column {
                CustomTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = "Full Name",
                    icon = Icons.Default.Person
                )
                CustomTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    icon = Icons.Default.Email,
                    isError = emailError,
                    errorMessage = "Invalid email address"
                )
                CustomTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Phone Number",
                    icon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone,
                    isError = phoneError,
                    errorMessage = "Phone number required"
                )
                CustomTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    icon = Icons.Default.Lock,
                    isPassword = true,
                    passwordVisible = passwordVisible,
                    onPasswordVisibilityChange = { passwordVisible = !passwordVisible },
                    isError = passwordError,
                    errorMessage = "Password must be at least 6 chars"
                )
                CustomTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = "Confirm Password",
                    icon = Icons.Default.Lock,
                    isPassword = true,
                    passwordVisible = passwordVisible,
                    onPasswordVisibilityChange = { passwordVisible = !passwordVisible },
                    isError = confirmPasswordError,
                    errorMessage = "Passwords do not match"
                )
                
                // Gender Dropdown
                CustomDropdownField(
                    value = gender,
                    onValueChange = { gender = it },
                    label = "Gender",
                    icon = Icons.Default.Person,
                    options = genderOptions
                )
                
                // DOB Picker Field
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    OutlinedTextField(
                        value = dateOfBirth,
                        onValueChange = { },
                        readOnly = true,
                        label = { Text("Date of Birth", fontSize = 18.sp) },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false, // Disable direct editing, handle click on parent or overlay
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 20.sp)
                    )
                    // Overlay for click since enabled=false blocks clicks
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showDatePicker = true }
                    )
                }
            }
        }

        // Employee Specific Fields
        AnimatedVisibility(
            visible = selectedRole == UserRole.EMPLOYEE,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Employee Details", style = MaterialTheme.typography.titleMedium, color = PrimaryBlue, fontSize = 22.sp)
                Spacer(modifier = Modifier.height(8.dp))
                
                CustomTextField(
                    value = employeeId,
                    onValueChange = { employeeId = it },
                    label = "Employee ID",
                    icon = Icons.Default.Badge
                )
                
                CustomDropdownField(
                    value = department,
                    onValueChange = { department = it },
                    label = "Department",
                    icon = Icons.Default.Work,
                    options = listOf("Engineering", "Product", "Design", "Marketing", "Sales", "HR", "Finance")
                )
                
                CustomTextField(
                    value = designation,
                    onValueChange = { designation = it },
                    label = "Designation",
                    icon = Icons.Default.Star
                )
                
                CustomDropdownField(
                    value = workMode.name,
                    onValueChange = { 
                         // Assuming we can parse it back or just store string. 
                         // For now, let's just update the state if we can, but workMode is an Enum.
                         // We'll need to map string back to enum or just use string for display.
                         // Simpler to just update the enum.
                         try {
                             workMode = WorkMode.valueOf(it)
                         } catch (e: Exception) {}
                    },
                    label = "Work Mode",
                    icon = Icons.Default.Business,
                    options = WorkMode.values().map { it.name }
                )
                
                CustomDropdownField(
                    value = managerName,
                    onValueChange = { managerName = it },
                    label = "Manager Name",
                    icon = Icons.Default.SupervisorAccount,
                    options = listOf("Alice Smith", "Bob Jones", "Charlie Brown", "David Lee", "Eva Green")
                )
            }
        }

        // HR Specific Fields
        AnimatedVisibility(
            visible = selectedRole == UserRole.HR,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column {
                Spacer(modifier = Modifier.height(16.dp))
                Text("HR Details", style = MaterialTheme.typography.titleMedium, color = PrimaryBlue, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(8.dp))
                
                CustomTextField(
                    value = hrOrgCode,
                    onValueChange = { hrOrgCode = it },
                    label = "HR Organization Code",
                    icon = Icons.Default.VpnKey
                )
                CustomTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = "Company Name",
                    icon = Icons.Default.Business
                )
                 CustomTextField(
                    value = officeBranch,
                    onValueChange = { officeBranch = it },
                    label = "Office Branch",
                    icon = Icons.Default.LocationOn
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Error Message Display
        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Create Account Button
        GlossyButton(
            onClick = { validateAndSignUp() },
            modifier = Modifier.fillMaxWidth(),
            text = "Create Account",
            enabled = !isLoading,
            isLoading = isLoading,
            backgroundColor = PrimaryBlue
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Already have an account? ", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp)
            TextButton(onClick = onNavigateToLogin) {
                Text("Login", fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 16.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordVisibilityChange: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    errorMessage: String = ""
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = {
                if (keyboardType == KeyboardType.Number || keyboardType == KeyboardType.Phone) {
                    if (it.all { char -> char.isDigit() }) {
                        onValueChange(it)
                    }
                } else {
                    onValueChange(it)
                }
            },
            label = { Text(label, fontSize = 18.sp) },
            leadingIcon = { Icon(icon, contentDescription = null) },
            trailingIcon = if (isPassword && onPasswordVisibilityChange != null) {
                {
                    IconButton(onClick = onPasswordVisibilityChange) {
                        Icon(
                            if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle Password Visibility"
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) MaterialTheme.colorScheme.error else PrimaryBlue,
                unfocusedBorderColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
            ),
            isError = isError,
            textStyle = LocalTextStyle.current.copy(fontSize = 20.sp)
        )
        if (isError) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp),
                fontSize = 16.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDropdownField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    options: List<String>
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, fontSize = 18.sp) },
            leadingIcon = { Icon(icon, contentDescription = null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            textStyle = LocalTextStyle.current.copy(fontSize = 20.sp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 18.sp) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
