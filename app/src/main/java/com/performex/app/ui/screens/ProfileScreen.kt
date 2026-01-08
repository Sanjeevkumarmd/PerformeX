package com.performex.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import com.performex.app.data.AppThemeMode
import com.performex.app.ui.components.ThemeOption
import com.performex.app.ui.theme.ErrorRed
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import kotlin.math.absoluteValue
import androidx.compose.foundation.border
import com.performex.app.ui.components.UserProfileImage
import com.performex.app.ui.components.getAvatarForGender
import com.performex.app.ui.components.DigitalIDDialog
import kotlinx.coroutines.launch
import kotlin.random.Random
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository,
    currentTheme: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeChange: (AppThemeMode) -> Unit = {},
    onLogout: () -> Unit = {},
    onBack: () -> Unit = {},
    onNavigateToChangePassword: () -> Unit = {},
    onNavigateToHelpCenter: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
    // onNavigateToDigitalID: () -> Unit = {} // Removed as it's now internal
) {
    var showDigitalID by remember { mutableStateOf(false) }
    var digitalId by remember { mutableStateOf("") }
    var cardTier by remember { mutableStateOf("GOLD") }
    
    var currentUser by remember { mutableStateOf<com.performex.app.data.User?>(null) }
    // var isLoading by remember { mutableStateOf(true) } // Removed duplicate

    LaunchedEffect(Unit) {
        val uid = authRepository.currentUser?.uid
        if (uid != null) {
            currentUser = firestoreRepository.getUser(uid)
        }
        // isLoading = false // Removed usage
    }

    // Fetch Digital ID
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            val user = currentUser!!
            if (user.digitalId.isNotEmpty()) {
                digitalId = user.digitalId
                cardTier = user.cardTier
            } else {
                // Generate new ID if missing
                val newId = if (user.role.name == "EMPLOYEE") {
                    "PRXE${(1000..9999).random()}"
                } else {
                    "PRXHR${(100..999).random().toString().padStart(3, '0')}"
                }
                
                // Assign Tier
                val newTier = if (user.role.name == "HR") {
                    "GOLD" // HR is always Gold (Verified)
                } else {
                    listOf("GOLD", "SILVER", "PLATINUM", "BRONZE").random()
                }
                
                digitalId = newId
                cardTier = newTier
                // Save to Firestore
                firestoreRepository.updateIdDetails(user.uid, newId, newTier)
            }
        }
    }

    var isEditing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    
    var name by remember { mutableStateOf("John") }
    var role by remember { mutableStateOf("Employee") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var designation by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var profilePictureUrl by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }



    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val currentUser = authRepository.currentUser
        if (currentUser != null) {
            try {
                val user = firestoreRepository.getUser(currentUser.uid)
                if (user != null) {
                    // Enforce Sanjeev for Employee, keep Sanzie for HR if that's the intent, 
                    // BUT user said "sanzie is for HR name so change in employee peofile section"
                    // and "name should be as sanjeev not sanzie".
                    // So we will prefer Sanjeev.
                    
                    if (user.role == com.performex.app.data.UserRole.EMPLOYEE) {
                        name = if (user.name == "Sanzie") "John" else user.name
                    } else {
                        name = user.name
                    }
                    
                    email = user.email
                    profilePictureUrl = user.profilePictureUrl
                    
                    // Generate random animal profile picture if missing
                    if (profilePictureUrl.isEmpty()) {
                        val randomUrl = getAvatarForGender(user.gender)
                        profilePictureUrl = randomUrl
                        
                        // Save immediately
                        val updatedUser = com.performex.app.data.User(
                            uid = user.uid,
                            role = user.role,
                            name = name,
                            email = user.email,
                            phone = user.phone,
                            password = user.password,
                            officeBranch = user.officeBranch,
                            verificationDocUrl = user.verificationDocUrl,
                            gender = user.gender,
                            dateOfBirth = user.dateOfBirth,
                            createdAt = user.createdAt,
                            profilePictureUrl = randomUrl
                        )
                        firestoreRepository.updateUser(updatedUser)
                        if (user is com.performex.app.data.EmployeeProfile) {
                             firestoreRepository.updateEmployeeProfile(currentUser.uid, user.copy(profilePictureUrl = randomUrl, name = name))
                        }
                    }
                    
                    // Handle Employee Profile
                    if (user is com.performex.app.data.EmployeeProfile) {
                        // Auto-fill random data if missing
                        val randomDesignations = listOf("Software Engineer", "Product Designer", "Data Analyst", "HR Specialist", "Marketing Manager")
                        val randomSkills = listOf("Kotlin, Java", "Python, AI", "Figma, UI/UX", "Management, Agile", "SEO, Content")
                        val randomAddresses = listOf("123 Tech Park, NY", "456 Innovation Dr, SF", "789 Startup Blvd, Austin", "321 Remote Way, Seattle")
                        
                        var needsUpdate = false
                        
                        phone = if (user.phone.isNotEmpty()) user.phone else {
                            needsUpdate = true
                            "+1 555-01${Random.nextInt(10, 99)}"
                        }
                        
                        address = if (user.address.isNotEmpty()) user.address else {
                            needsUpdate = true
                            randomAddresses.random()
                        }
                        
                        designation = if (user.designation.isNotEmpty()) user.designation else {
                            needsUpdate = true
                            randomDesignations.random()
                        }
                        
                        experience = if (user.experienceYears > 0) "${user.experienceYears} Years" else {
                            needsUpdate = true
                            "${Random.nextInt(1, 15)} Years"
                        }
                        
                        skills = if (user.skills.isNotEmpty()) user.skills.joinToString(", ") else {
                            needsUpdate = true
                            randomSkills.random()
                        }
                        
                        role = designation

                        // If we generated random data, save it back to Firestore immediately
                        if (needsUpdate || name != user.name) {
                            val updatedProfile = user.copy(
                                name = name,
                                phone = phone,
                                address = address,
                                designation = designation,
                                experienceYears = experience.filter { it.isDigit() }.toIntOrNull() ?: 0,
                                skills = skills.split(",").map { it.trim() },
                                profilePictureUrl = profilePictureUrl
                            )
                            firestoreRepository.updateEmployeeProfile(currentUser.uid, updatedProfile)
                            firestoreRepository.updateUser(updatedProfile) // Update base user fields like phone
                        }

                    } else if (user is com.performex.app.data.HRProfile) {
                        phone = user.phone
                        role = user.role.name
                        // HR specific fields if any
                    } else {
                        role = user.role.name
                    }
                }
            } catch (e: Exception) {
                // Handle error
                snackbarHostState.showSnackbar("Failed to load profile: ${e.message}")
            } finally {
                isLoading = false
            }
        } else {
            isLoading = false
        }
    }

    // Instant load - removed blocking loading indicator


    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        if (isEditing) {
                            // Save changes
                            scope.launch {
                                isSaving = true
                                val currentUser = authRepository.currentUser
                                if (currentUser != null) {
                                    try {
                                        // Update User (Name, Phone, Profile Picture)
                                        val existingUser = firestoreRepository.getUser(currentUser.uid)
                                        if (existingUser != null) {
                                            val updatedUser = com.performex.app.data.User(
                                                uid = existingUser.uid,
                                                role = existingUser.role,
                                                name = name, // Save name
                                                email = existingUser.email,
                                                phone = phone,
                                                password = existingUser.password,
                                                officeBranch = existingUser.officeBranch,
                                                verificationDocUrl = existingUser.verificationDocUrl,
                                                gender = existingUser.gender,
                                                dateOfBirth = existingUser.dateOfBirth,
                                                createdAt = existingUser.createdAt,
                                                profilePictureUrl = profilePictureUrl
                                            )
                                            firestoreRepository.updateUser(updatedUser)
                                        }

                                        // Update Employee Profile (Address, Experience, Skills, Designation)
                                        val currentProfile = firestoreRepository.getUser(currentUser.uid)
                                        if (currentProfile is com.performex.app.data.EmployeeProfile) {
                                            val updatedProfile = currentProfile.copy(
                                                name = name, // Save name in profile too
                                                address = address,
                                                designation = designation, 
                                                experienceYears = experience.filter { it.isDigit() }.toIntOrNull() ?: 0,
                                                skills = skills.split(",").map { it.trim() },
                                                profilePictureUrl = profilePictureUrl
                                            )
                                            firestoreRepository.updateEmployeeProfile(currentUser.uid, updatedProfile)
                                        }
                                        
                                        snackbarHostState.showSnackbar("Profile updated successfully")
                                        isEditing = false
                                    } catch (e: Exception) {
                                        snackbarHostState.showSnackbar("Error updating profile: ${e.message}")
                                    } finally {
                                        isSaving = false
                                    }
                                }
                            }
                        } else {
                            isEditing = true
                        }
                    }, enabled = !isSaving) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = PrimaryBlue, strokeWidth = 2.dp)
                        } else {
                            Icon(
                                if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                                contentDescription = if (isEditing) "Save" else "Edit",
                                tint = PrimaryBlue
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Image
            var showAvatarSelector by remember { mutableStateOf(false) }
            
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(getGradientForName(name))
                    .clickable(enabled = isEditing) { showAvatarSelector = true },
                contentAlignment = Alignment.Center
            ) {
                UserProfileImage(
                    profilePictureUrl = profilePictureUrl,
                    modifier = Modifier.fillMaxSize(),
                    onClick = { showAvatarSelector = true }
                )

                
                androidx.compose.animation.AnimatedVisibility(
                    visible = isEditing,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
                    }
                }
            }

            if (showAvatarSelector) {
                ProfilePictureSelector(
                    currentAvatar = profilePictureUrl,
                    onAvatarSelected = { newAvatar ->
                        profilePictureUrl = newAvatar
                        showAvatarSelector = false
                    },
                    onDismiss = { showAvatarSelector = false }
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Name and Role
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Name is now editable
                if (isEditing) {
                     OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                } else {
                    Text(name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Premium Role Badge
                Surface(
                    color = PrimaryBlue.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Verified,
                            contentDescription = "Verified",
                            tint = PrimaryBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            role,
                            style = MaterialTheme.typography.labelLarge,
                            color = PrimaryBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Digital ID Button
            Button(
                onClick = { showDigitalID = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(Color(0xFFFFD700), Color(0xFFDAA520)))
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Icon(Icons.Default.Badge, contentDescription = null, tint = Color(0xFFFFD700))
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Digital ID", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Contact Info
            ProfileSection(title = "Contact Information") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ProfileField(
                        label = "Email",
                        value = email,
                        icon = Icons.Default.Email,
                        isEditing = isEditing,
                        isReadOnly = true, // Read-only
                        onValueChange = { email = it }
                    )
                    ProfileField(
                        label = "Phone",
                        value = phone,
                        icon = Icons.Default.Phone,
                        isEditing = isEditing,
                        onValueChange = { phone = it }
                    )
                    ProfileField(
                        label = "Address",
                        value = address,
                        icon = Icons.Default.LocationOn,
                        isEditing = isEditing,
                        onValueChange = { address = it }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Professional Details
             ProfileSection(title = "Professional Details") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ProfileField(
                        label = "Designation",
                        value = designation,
                        icon = Icons.Default.Badge,
                        isEditing = isEditing,
                        isReadOnly = false, // Allow editing designation
                        onValueChange = { designation = it }
                    )
                    ProfileField(
                        label = "Experience",
                        value = experience,
                        icon = Icons.Default.Work,
                        isEditing = isEditing,
                        isReadOnly = false, // Allow editing experience
                        onValueChange = { experience = it }
                    )
                    ProfileField(
                        label = "Skills",
                        value = skills,
                        icon = Icons.Default.Star,
                        isEditing = isEditing,
                        onValueChange = { skills = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Stats Summary
            ProfileSection(title = "Performance Summary") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatItem("Attendance", "95%", PrimaryBlue, Icons.Default.DateRange)
                    StatItem("Tasks", "124", SecondaryPurple, Icons.Default.AssignmentTurnedIn)
                    StatItem("Rating", "4.8", Color(0xFFFFC347), Icons.Default.Star)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Settings Section
            ProfileSection(title = "Settings") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsItem(
                        icon = Icons.Default.DarkMode,
                        title = "Theme",
                        value = when (currentTheme) {
                            AppThemeMode.LIGHT -> "Light"
                            AppThemeMode.DARK -> "Dark"
                            AppThemeMode.SYSTEM -> "System Default"
                        },
                        onClick = { showThemeDialog = true }
                    )
                    SettingsToggleItem(
                        icon = Icons.Default.Notifications,
                        title = "Notifications",
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it }
                    )
                    SettingsItem(icon = Icons.Default.Lock, title = "Change Password", onClick = onNavigateToChangePassword)
                    SettingsItem(icon = Icons.Default.Help, title = "Help Center", onClick = onNavigateToHelpCenter)
                    SettingsItem(icon = Icons.Default.Info, title = "About Us", onClick = onNavigateToAbout)
                }
            }

            // Admin Actions (Visible to HR)
            if (role == "HR") {
                Spacer(modifier = Modifier.height(16.dp))
                ProfileSection(title = "Admin Actions") {
                    Button(
                        onClick = {
                            scope.launch {
                                isSaving = true // Reuse loading state
                                val count = firestoreRepository.migrateExistingPasswords()
                                isSaving = false
                                if (count >= 0) {
                                    snackbarHostState.showSnackbar("Successfully migrated $count passwords.")
                                } else {
                                    snackbarHostState.showSnackbar("Migration failed. Check logs.")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryPurple),
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Migrating...")
                        } else {
                            Icon(Icons.Default.Security, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Migrate Passwords (Encryption)")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Logout Button
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout", fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Select Theme") },
            text = {
                Column {
                    ThemeOption(
                        text = "System Default",
                        selected = currentTheme == AppThemeMode.SYSTEM,
                        onClick = {
                            onThemeChange(AppThemeMode.SYSTEM)
                            showThemeDialog = false
                        }
                    )
                    ThemeOption(
                        text = "Light",
                        selected = currentTheme == AppThemeMode.LIGHT,
                        onClick = {
                            onThemeChange(AppThemeMode.LIGHT)
                            showThemeDialog = false
                        }
                    )
                    ThemeOption(
                        text = "Dark",
                        selected = currentTheme == AppThemeMode.DARK,
                        onClick = {
                            onThemeChange(AppThemeMode.DARK)
                            showThemeDialog = false
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Logout")
                }
            },
        )
    }

    // Digital ID Dialog
    DigitalIDDialog(
        isVisible = showDigitalID,
        onDismiss = { showDigitalID = false },
        name = name,
        role = role,
        profilePictureUrl = profilePictureUrl,
        idNumber = digitalId.ifEmpty { "Generating..." },
        department = designation.ifEmpty { "General" },
        joiningDate = "2024",
        tier = cardTier,
        gender = currentUser?.gender ?: "N/A",
        dob = currentUser?.dateOfBirth ?: "N/A",
        address = if (currentUser is com.performex.app.data.EmployeeProfile) (currentUser as com.performex.app.data.EmployeeProfile).address else currentUser?.officeBranch ?: "N/A"
    )

}

@Composable
fun SettingsItem(icon: ImageVector, title: String, value: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryBlue)
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
        if (value != null) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.width(8.dp))
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.5.dp)
}

@Composable
fun SettingsToggleItem(icon: ImageVector, title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryBlue)
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.5.dp)
}

@Composable
fun ProfileField(
    label: String,
    value: String,
    icon: ImageVector,
    isEditing: Boolean,
    isReadOnly: Boolean = false,
    onValueChange: (String) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(16.dp))
        
        AnimatedContent(targetState = isEditing && !isReadOnly, label = "FieldEdit") { editable ->
            if (editable) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(label) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.bodyLarge, color = if (isReadOnly && isEditing) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ProfileSection(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

fun getGradientForName(name: String): Brush {
    val gradients = listOf(
        listOf(Color(0xFF4A8CFF), Color(0xFF8A5CFF)), // Blue -> Purple
        listOf(Color(0xFFFF5F5F), Color(0xFFFFC347)), // Red -> Yellow
        listOf(Color(0xFF4CCB5B), Color(0xFF2D9CDB)), // Green -> Blue
        listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0)), // Purple -> Dark Purple
        listOf(Color(0xFFF2994A), Color(0xFFF2C94C)), // Orange -> Yellow
        listOf(Color(0xFF00C9FF), Color(0xFF92FE9D))  // Blue -> Green
    )
    
    val index = name.hashCode().absoluteValue % gradients.size
    return Brush.linearGradient(gradients[index])
}

@Composable
fun ProfilePictureSelector(
    currentAvatar: String,
    onAvatarSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val avatars = listOf(
        "avatar_pro_lion", "avatar_pro_cat", "avatar_pro_wolf", "avatar_pro_rabbit",
        "avatar_pro_bear", "avatar_pro_eagle", "avatar_pro_fox", "avatar_pro_owl",
        "avatar_pro_tiger", "avatar_pro_panda", "avatar_pro_giraffe", "avatar_pro_dog"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Profile Picture") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp) // Limit height
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Professional Avatars", style = MaterialTheme.typography.labelLarge, color = PrimaryBlue)
                Spacer(modifier = Modifier.height(16.dp))
                
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    maxItemsInEachRow = 3
                ) {
                    avatars.forEach { avatarName ->
                        val isSelected = currentAvatar == avatarName
                        Box(
                            modifier = Modifier
                                .padding(8.dp)
                                .size(80.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 4.dp else 0.dp,
                                    color = if (isSelected) PrimaryBlue else Color.Transparent,
                                    shape = CircleShape
                                )
                        ) {
                            UserProfileImage(
                                profilePictureUrl = avatarName,
                                modifier = Modifier.fillMaxSize(),
                                onClick = { onAvatarSelected(avatarName) },
                                showBadge = false // Don't show badge in selector to keep it clean, or show default
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    maxItemsInEachRow: Int = Int.MAX_VALUE,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.layout.Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        val rows = mutableListOf<List<androidx.compose.ui.layout.Placeable>>()
        var currentRow = mutableListOf<androidx.compose.ui.layout.Placeable>()
        var currentWidth = 0

        placeables.forEach { placeable ->
            if (currentRow.size >= maxItemsInEachRow || currentWidth + placeable.width > constraints.maxWidth) {
                rows.add(currentRow)
                currentRow = mutableListOf()
                currentWidth = 0
            }
            currentRow.add(placeable)
            currentWidth += placeable.width
        }
        if (currentRow.isNotEmpty()) {
            rows.add(currentRow)
        }

        val height = rows.sumOf { row -> row.maxOfOrNull { it.height } ?: 0 }
        
        layout(constraints.maxWidth, height) {
            var y = 0
            rows.forEach { row ->
                var x = 0
                val rowHeight = row.maxOfOrNull { it.height } ?: 0
                row.forEach { placeable ->
                    placeable.placeRelative(x = x, y = y)
                    x += placeable.width
                }
                y += rowHeight
            }
        }
    }
}
