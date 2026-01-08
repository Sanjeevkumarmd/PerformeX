package com.performex.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.components.GlossyButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    userRepository: com.performex.app.data.repository.UserRepository,
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository,
    userPreferences: com.performex.app.data.UserPreferences,
    onNavigateToDashboard: () -> Unit,
    onNavigateToHRDashboard: () -> Unit,
    onNavigateToSignUp: (com.performex.app.data.UserRole) -> Unit,
    onNavigateToForgotPassword: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showRoleSelectionSheet by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val rememberedEmail = userPreferences.getRememberedEmail()
        
        if (!rememberedEmail.isNullOrEmpty()) {
            email = rememberedEmail
            rememberMe = true
        }
    }



    if (showRoleSelectionSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRoleSelectionSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Choose Account Type",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    RoleSelectionCard(
                        role = "Employee",
                        icon = Icons.Rounded.Person,
                        onClick = {
                            showRoleSelectionSheet = false
                            onNavigateToSignUp(com.performex.app.data.UserRole.EMPLOYEE)
                        }
                    )
                    RoleSelectionCard(
                        role = "HR",
                        icon = Icons.Rounded.Person, // Using Person for now, can be changed to specific HR icon if available
                        onClick = {
                            showRoleSelectionSheet = false
                            onNavigateToSignUp(com.performex.app.data.UserRole.HR)
                        }
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // Error State
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Auto-dismiss error
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            // Instant dismissal
            errorMessage = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header / Logo Placeholder
            Icon(
                imageVector = Icons.Rounded.Person, // Placeholder for Lottie
                contentDescription = "Login",
                modifier = Modifier.size(100.dp),
                tint = PrimaryBlue
            )
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Welcome Back!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Please sign in to continue",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            // Email Field
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = androidx.compose.ui.text.input.ImeAction.Next
                ),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Toggle Password Visibility"
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = androidx.compose.ui.text.input.ImeAction.Done
                ),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                    onDone = {
                        if (email.isNotBlank() && password.isNotBlank()) {
                            scope.launch {
                                val authResult = authRepository.login(email.trim(), password)
                                if (authResult.isSuccess) {
                                    val firebaseUser = authResult.getOrNull()
                                    if (firebaseUser != null) {
                                        val user = firestoreRepository.getUser(firebaseUser.uid)
                                        if (user != null) {
                                            userPreferences.saveUserSession(user.uid, user.role.name)
                                            if (rememberMe) {
                                                userPreferences.saveRememberedEmail(email.trim())
                                                userPreferences.saveRememberedPassword(password)
                                            } else {
                                                userPreferences.clearRememberedEmail()
                                                userPreferences.clearRememberedPassword()
                                            }

                                            if (user.role == com.performex.app.data.UserRole.HR) {
                                                onNavigateToHRDashboard()
                                            } else {
                                                onNavigateToDashboard()
                                            }
                                        } else {
                                            errorMessage = "User profile not found. Please contact HR."
                                        }
                                    }
                                } else {
                                    val exception = authResult.exceptionOrNull()
                                    errorMessage = when {
                                        exception?.message?.contains("INVALID_LOGIN_CREDENTIALS") == true -> "Invalid email or password."
                                        exception?.message?.contains("The supplied auth credential is incorrect") == true -> "Invalid email or password."
                                        exception?.message?.contains("badly formatted") == true -> "Please enter a valid email address."
                                        exception?.message?.contains("no user record") == true -> "Account not found. Please sign up."
                                        exception?.message?.contains("network") == true -> "Network error. Please check your connection."
                                        exception?.message?.contains("blocked") == true -> "Too many attempts. Please try again later."
                                        else -> "Login failed. Please check your details."
                                    }
                                }
                            }
                        }
                    }
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            // Remember Me & Forgot Password
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        colors = CheckboxDefaults.colors(checkedColor = PrimaryBlue)
                    )
                    Text("Remember Me", style = MaterialTheme.typography.bodyMedium)
                }
                
                TextButton(onClick = onNavigateToForgotPassword) {
                    Text("Forgot Password?", color = com.performex.app.ui.theme.ErrorRed)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            // Unified Login Function
            fun performLogin(targetRole: com.performex.app.data.UserRole) {
                // Demo Login Logic for HR
                var loginEmail = email.trim()
                var loginPassword = password
                
                if (targetRole == com.performex.app.data.UserRole.HR && loginEmail.isEmpty() && loginPassword.isEmpty()) {
                    loginEmail = "san@performex.com"
                    loginPassword = "1234567890"
                }

                if (loginEmail.isBlank() || loginPassword.isBlank()) return
                
                scope.launch {
                    val authResult = authRepository.login(loginEmail, loginPassword)
                    if (authResult.isSuccess) {
                        val firebaseUser = authResult.getOrNull()
                        if (firebaseUser != null) {
                            val user = firestoreRepository.getUser(firebaseUser.uid)
                            if (user != null) {
                                if (user.role == targetRole) {
                                    // Success: Role Matches
                                    userPreferences.saveUserSession(user.uid, user.role.name)
                                    if (rememberMe) {
                                        userPreferences.saveRememberedEmail(loginEmail)
                                        userPreferences.saveRememberedPassword(loginPassword)
                                    } else {
                                        userPreferences.clearRememberedEmail()
                                        userPreferences.clearRememberedPassword()
                                    }
                                    
                                    if (targetRole == com.performex.app.data.UserRole.HR) {
                                        onNavigateToHRDashboard()
                                    } else {
                                        onNavigateToDashboard()
                                    }
                                } else {
                                    // Failure: Role Mismatch
                                    val roleName = if (targetRole == com.performex.app.data.UserRole.EMPLOYEE) "an Employee" else "an HR Manager"
                                    errorMessage = "Access Denied: You are not $roleName."
                                    authRepository.logout() // Logout to prevent partial session
                                }
                            } else {
                                errorMessage = "User profile not found."
                            }
                        }
                    } else {
                        // Login Failed: Check if we need to "Lazily Migrate" (Create Auth Account)
                        // This handles seeded users who exist in Firestore but not Firebase Auth
                        val exception = authResult.exceptionOrNull()
                        val isUserNotFound = exception?.message?.contains("no user record") == true || 
                                           exception?.message?.contains("INVALID_LOGIN_CREDENTIALS") == true

                        if (isUserNotFound) {
                            val firestoreUser = firestoreRepository.getUserByEmail(loginEmail)
                            if (firestoreUser != null) {
                                // Verify Password (Hash Input vs Firestore Hash)
                                val hashedInput = com.performex.app.utils.SecurityUtils.hashPassword(loginPassword)
                                if (hashedInput == firestoreUser.password) {
                                    // Password matches! Create Auth Account.
                                    val signUpResult = authRepository.signUp(loginEmail, loginPassword)
                                    if (signUpResult.isSuccess) {
                                        val newUser = signUpResult.getOrNull()
                                        if (newUser != null) {
                                            // IMPORTANT: Update Firestore ID to match new Auth UID if different
                                            // But wait, seeded users have UUIDs. Auth UID will be different.
                                            // We should probably update the Firestore document ID to match Auth UID?
                                            // Or just keep them separate? Ideally they should match.
                                            // For now, let's just allow login. The Auth UID will be different from Firestore UID.
                                            // This might cause issues if we look up by Auth UID.
                                            // We MUST update the Firestore document to use the new Auth UID.
                                            
                                            // 1. Delete old Firestore doc (with random UUID)
                                            // 2. Create new Firestore doc (with Auth UID)
                                            // This is complex. 
                                            // EASIER: Just update the `uid` field in the existing doc? 
                                            // No, the doc ID itself is the UID usually.
                                            
                                            // Let's check how `getUser` works. It uses `usersCollection.document(uid)`.
                                            // So we MUST migrate the Firestore document to the new Auth UID.
                                            
                                            val oldUid = firestoreUser.uid
                                            val newUid = newUser.uid
                                            
                                            // Copy user data to new ID
                                            // Manual copy since User is an open class
                                            val updatedUser = com.performex.app.data.User(
                                                uid = newUid,
                                                role = firestoreUser.role,
                                                name = firestoreUser.name,
                                                email = firestoreUser.email,
                                                phone = firestoreUser.phone,
                                                password = firestoreUser.password,
                                                officeBranch = firestoreUser.officeBranch,
                                                verificationDocUrl = firestoreUser.verificationDocUrl,
                                                gender = firestoreUser.gender,
                                                dateOfBirth = firestoreUser.dateOfBirth,
                                                createdAt = firestoreUser.createdAt,
                                                profilePictureUrl = firestoreUser.profilePictureUrl,
                                                digitalId = firestoreUser.digitalId,
                                                cardTier = firestoreUser.cardTier,
                                                designation = firestoreUser.designation,
                                                department = firestoreUser.department
                                            )
                                            firestoreRepository.saveUser(updatedUser) // This saves to new ID
                                            
                                            // We also need to move the profile subcollection!
                                            // This is getting complicated for a "quick fix".
                                            // BUT, if we don't do it, `getUser(authUid)` will fail.
                                            
                                            // Alternative: If `seedEmployees` used random UUIDs, and we create a new Auth user,
                                            // we have a mismatch.
                                            
                                            // Let's try to migrate the data.
                                            // Since we can't easily move subcollections client-side without reading/writing all,
                                            // and we are in `LoginScreen`, maybe we just update the `uid` field in the OLD doc
                                            // and rely on email lookup? No, `getUser` uses ID.
                                            
                                            // OK, let's do a best-effort migration:
                                            // 1. Save user to new ID.
                                            // 2. Try to fetch profile from old ID and save to new ID.
                                            
                                            val oldProfile = firestoreRepository.getUser(oldUid) // This gets the user + profile logic
                                            // Actually `getUser` returns `User` object with merged profile data if available.
                                            // So `updatedUser` (which is `firestoreUser` copy) might not have profile fields if `getUserByEmail` only returned base user.
                                            // `getUserByEmail` returns `User` object from `users` collection.
                                            
                                            // We need to fetch the profile from the old ID.
                                            // We can use `firestoreRepository.getUser(oldUid)` to get the full merged object.
                                            val fullUser = firestoreRepository.getUser(oldUid)
                                            if (fullUser != null) {
                                                // Manual copy since User is an open class
                                                val userWithNewId = com.performex.app.data.User(
                                                    uid = newUid,
                                                    role = fullUser.role,
                                                    name = fullUser.name,
                                                    email = fullUser.email,
                                                    phone = fullUser.phone,
                                                    password = fullUser.password,
                                                    officeBranch = fullUser.officeBranch,
                                                    verificationDocUrl = fullUser.verificationDocUrl,
                                                    gender = fullUser.gender,
                                                    dateOfBirth = fullUser.dateOfBirth,
                                                    createdAt = fullUser.createdAt,
                                                    profilePictureUrl = fullUser.profilePictureUrl,
                                                    digitalId = fullUser.digitalId,
                                                    cardTier = fullUser.cardTier,
                                                    designation = fullUser.designation,
                                                    department = fullUser.department
                                                )
                                                
                                                // We need to save this. `saveUser` handles splitting into User + Profile.
                                                // We need to reconstruct EmployeeProfile/HRProfile from `fullUser`.
                                                // This is hard because `fullUser` is flattened.
                                                
                                                // Let's just update the `uid` field in the `User` object and save it.
                                                // `saveUser` takes `User`, `EmployeeProfile`, `HRProfile`.
                                                // If we pass null profiles, it only saves base user.
                                                
                                                // Wait, `saveUser` logic:
                                                // if (employeeProfile != null) save to subcollection.
                                                
                                                // If we only save base user, we lose profile data in the new doc.
                                                
                                                // CRITICAL: We must move the profile.
                                                // Let's assume for seeded users, we know they are employees.
                                                // We can read the old profile directly.
                                                
                                                // Actually, `FirestoreRepository` has `updateEmployeeProfile`.
                                                // Maybe we can use that?
                                                
                                                // Let's try to read the specific profile doc.
                                                // We can't access DB directly here easily without exposing more methods.
                                                
                                                // Hack: Just update the `uid` in the `User` object and save it to the NEW doc ID.
                                                // AND, for the profile, we might lose it if we don't move it.
                                                
                                                // If we don't move the profile, the dashboard will be empty/broken.
                                                
                                                // Let's add `migrateUserToNewId(oldId, newId)` to FirestoreRepository?
                                                // That would be cleaner.
                                                
                                                firestoreRepository.migrateUserToNewId(oldUid, newUid)
                                                
                                                // Now proceed with login success
                                                userPreferences.saveUserSession(newUid, fullUser.role.name)
                                                if (targetRole == com.performex.app.data.UserRole.HR) {
                                                    onNavigateToHRDashboard()
                                                } else {
                                                    onNavigateToDashboard()
                                                }
                                                return@launch
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        errorMessage = when {
                            exception?.message?.contains("INVALID_LOGIN_CREDENTIALS") == true -> "Invalid email or password."
                            exception?.message?.contains("The supplied auth credential is incorrect") == true -> "Invalid email or password."
                            exception?.message?.contains("badly formatted") == true -> "Please enter a valid email address."
                            exception?.message?.contains("no user record") == true -> "Account not found. Please sign up."
                            exception?.message?.contains("network") == true -> "Network error. Please check your connection."
                            exception?.message?.contains("blocked") == true -> "Too many attempts. Please try again later."
                            else -> "Login failed. Please check your details."
                        }
                    }
                }
            }

            // Role-Based Login Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Employee Login Button
                Button(
                    onClick = { performLogin(com.performex.app.data.UserRole.EMPLOYEE) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    enabled = email.isNotBlank() && password.isNotBlank()
                ) {
                    Text("Employee Login", fontWeight = FontWeight.Bold)
                }

                // HR Login Button
                Button(
                    onClick = { performLogin(com.performex.app.data.UserRole.HR) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                    contentPadding = PaddingValues(0.dp) // Reset padding for gradient
                ) {
                    // Gradient Background for HR
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF9C27B0), // Purple
                                        Color(0xFF673AB7)  // Deep Purple
                                    )
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("HR Login", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            // Sign Up Link
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Don't have an account? ",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = { showRoleSelectionSheet = true }) {
                    Text(
                        text = "Sign Up",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        // Custom Error Banner (Top of Screen)
        androidx.compose.animation.AnimatedVisibility(
            visible = errorMessage != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 40.dp, start = 16.dp, end = 16.dp)
        ) {
            Surface(
                color = com.performex.app.ui.theme.ErrorRed,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = "Error",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedBiometricIcons(onClick: () -> Unit) {
    val icons = listOf(
        Icons.Rounded.Face,
        Icons.Rounded.Fingerprint,
        Icons.Rounded.Lock
    )
    
    var currentIndex by remember { mutableIntStateOf(0) }
    
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(50) // Fast cycle
            currentIndex = (currentIndex + 1) % icons.size
        }
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50), // Pill shape
        border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.5f)),
        color = MaterialTheme.colorScheme.surface, // Use surface color
        modifier = Modifier.fillMaxWidth().height(56.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Animated Icon Container
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(32.dp)
            ) {
                icons.forEachIndexed { index, icon ->
                    val isSelected = index == currentIndex
                    val alpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0f,
                        animationSpec = tween(durationMillis = 500),
                        label = "alpha_$index"
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0.5f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "scale_$index"
                    )
                    
                    if (alpha > 0f) { // Only draw if visible
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier
                                .fillMaxSize()
                                .scale(scale)
                                .graphicsLayer { this.alpha = alpha }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = "Autofill Password",
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryBlue,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleSelectionCard(
    role: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .size(120.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = role,
                modifier = Modifier.size(40.dp),
                tint = PrimaryBlue
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = role,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
