package com.performex.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.performex.app.data.ThemePreferenceManager
import com.performex.app.ui.screens.*
import com.performex.app.ui.screens.MainScreen
import com.performex.app.ui.screens.debug.DatabaseViewerScreen

@Composable
fun AppNavigation(
    themePreferenceManager: ThemePreferenceManager,
    userRepository: com.performex.app.data.repository.UserRepository,
    authRepository: com.performex.app.data.repository.AuthRepository,
    firestoreRepository: com.performex.app.data.repository.FirestoreRepository
) {
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current
    val userPreferences = remember { com.performex.app.data.UserPreferences(context) }
    val themeMode by themePreferenceManager.themeMode.collectAsState()

    val darkTheme = when (themeMode) {
        com.performex.app.data.AppThemeMode.LIGHT -> false
        com.performex.app.data.AppThemeMode.DARK -> true
        com.performex.app.data.AppThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
    }

    com.performex.app.ui.theme.PerformExTheme(darkTheme = darkTheme) {
        NavHost(navController = navController, startDestination = "onboarding") {
            // Splash Screen removed as per user request

            composable("onboarding") {
                OnboardingScreen(
                    userPreferences = userPreferences,
                    onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    },
                    onNavigateToDashboard = {
                        navController.navigate("dashboard") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    },
                    onNavigateToHRDashboard = {
                        navController.navigate("hr_dashboard") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
                )
            }
            composable("login") {
                LoginScreen(
                    userRepository = userRepository,
                    authRepository = authRepository,
                    firestoreRepository = firestoreRepository,
                    userPreferences = userPreferences,
                    onNavigateToDashboard = {
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToHRDashboard = {
                        navController.navigate("hr_dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToSignUp = { role ->
                        navController.navigate("signup/${role.name}")
                    },
                    onNavigateToForgotPassword = {
                        navController.navigate("forgot_password")
                    }
                )
            }
            composable("forgot_password") {
                ForgotPasswordScreen(
                    authRepository = authRepository,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            // Digital ID route removed

            composable("signup/{role}") { backStackEntry ->
                val roleName = backStackEntry.arguments?.getString("role") ?: "EMPLOYEE"
                val role = com.performex.app.data.UserRole.valueOf(roleName)
                SignUpScreen(
                    userRepository = userRepository,
                    authRepository = authRepository,
                    firestoreRepository = firestoreRepository,
                    initialRole = role,
                    onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo("signup") { inclusive = true }
                        }
                    },
                    onSignUpSuccess = {
                        // For now, navigate to login after success
                        navController.navigate("login") {
                            popUpTo("signup") { inclusive = true }
                        }
                    }
                )
            }
            composable("database_viewer") {
                com.performex.app.ui.screens.debug.DatabaseViewerScreen(
                    userRepository = userRepository,
                    firestoreRepository = firestoreRepository,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("dashboard") {
                val scope = androidx.compose.runtime.rememberCoroutineScope()
                MainScreen(
                    onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo("dashboard") { inclusive = true }
                        }
                    },
                    onNavigateToNotifications = { navController.navigate("notifications") },
                    onNavigateToAIAssistant = { navController.navigate("ai_assistant") },

                    onNavigateToChat = { navController.navigate("chat") },
                    onNavigateToAnnouncements = { navController.navigate("announcement_feed") },
                    onNavigateToTicTacToe = { navController.navigate("tic_tac_toe") },
                    onNavigateToPerformance = { navController.navigate("performance") },
                    onNavigateToLeave = { navController.navigate("leave") },
                    onNavigateToChangePassword = { navController.navigate("settings_change_password") },
                    onNavigateToHelpCenter = { navController.navigate("settings_help_center") },
                    onNavigateToAbout = { navController.navigate("settings_about") },
                    // onNavigateToDigitalID = { navController.navigate("digital_id") }, // Removed
                    currentTheme = themeMode,
                    onThemeChange = { themePreferenceManager.setThemeMode(it) },
                    onLogout = {
                        scope.launch {
                            userPreferences.clearUserSession()
                            navController.navigate("login") {
                                popUpTo("dashboard") { inclusive = true }
                            }
                        }
                    },
                    userPreferences = userPreferences
                )
            }

            composable("profile") {
                val scope = androidx.compose.runtime.rememberCoroutineScope()
                ProfileScreen(
                    authRepository = authRepository,
                    firestoreRepository = firestoreRepository,
                    onBack = { navController.popBackStack() },
                    currentTheme = themeMode,
                    onThemeChange = { themePreferenceManager.setThemeMode(it) },
                    onLogout = {
                        scope.launch {
                            userPreferences.clearUserSession()
                            navController.navigate("login") {
                                popUpTo("dashboard") { inclusive = true }
                            }
                        }
                    },
                    onNavigateToChangePassword = { navController.navigate("settings_change_password") },
                    onNavigateToHelpCenter = { navController.navigate("settings_help_center") },
                    onNavigateToAbout = { navController.navigate("settings_about") }
                )
            }
            composable("attendance") {
                AttendanceScreen(
                    onBack = { navController.popBackStack() },
                    authRepository = authRepository,
                    firestoreRepository = firestoreRepository
                )
            }
            composable("tasks") {
                TasksScreen(
                    onBack = { navController.popBackStack() },
                    authRepository = authRepository,
                    firestoreRepository = firestoreRepository
                )
            }
            composable("performance") {
                PerformanceScreen(onBack = { navController.popBackStack() })
            }
            composable("leave") {
                LeaveScreen(
                    onBack = { navController.popBackStack() },
                    authRepository = authRepository,
                    firestoreRepository = firestoreRepository
                )
            }
            composable("notifications") {
                NotificationsScreen(
                    onBack = { navController.popBackStack() },
                    authRepository = authRepository,
                    firestoreRepository = firestoreRepository
                )
            }
    
            composable("hr_dashboard") {
                com.performex.app.ui.screens.hr.HRMainScreen(
                    userRepository = userRepository,
                    authRepository = authRepository,
                    firestoreRepository = firestoreRepository,
                    onNavigateToTasks = { navController.navigate("hr_tasks") },
                    onNavigateToLeaveApprovals = { navController.navigate("hr_leave") },
                    onNavigateToDatabase = { navController.navigate("database_viewer") },
                    onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo("hr_dashboard") { inclusive = true }
                        }
                    },
                    onNavigateToNotifications = { navController.navigate("notifications") },
                    onNavigateToDepartments = { navController.navigate("hr_departments") },
                    onNavigateToAddEmployee = { navController.navigate("add_employee") },
                    currentTheme = themeMode,
                    onThemeChange = { themePreferenceManager.setThemeMode(it) },
                    onNavigateToCompanyProfile = { navController.navigate("settings_company_profile") },
                    onNavigateToChangePassword = { navController.navigate("settings_change_password") },
                    onNavigateTo2FA = { navController.navigate("settings_2fa") },
                    onNavigateToHelpCenter = { navController.navigate("settings_help_center") },
                    onNavigateToAbout = { navController.navigate("settings_about") },
                    onNavigateToHRProfile = { navController.navigate("hr_profile") }
                )
            }
            composable("employee_list") {
                com.performex.app.ui.screens.hr.EmployeeListScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToAddEmployee = { navController.navigate("add_employee") }
                )
            }
            composable("add_employee") {
                com.performex.app.ui.screens.hr.AddEmployeeScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable("hr_attendance") {
                com.performex.app.ui.screens.hr.HRAttendanceScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable("hr_tasks") {
                com.performex.app.ui.screens.hr.HRTasksScreen(
                    onNavigateBack = { navController.popBackStack() },
                    authRepository = authRepository,
                    firestoreRepository = firestoreRepository
                )
            }
            // hr_insights removed

            composable("hr_leave") {
                com.performex.app.ui.screens.hr.HRLeaveApprovalScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable("hr_settings") {
                val scope = androidx.compose.runtime.rememberCoroutineScope()
                com.performex.app.ui.screens.hr.HRSettingsScreen(
                    authRepository = authRepository,
                    firestoreRepository = firestoreRepository,
                    onNavigateToDatabase = { navController.navigate("database_viewer") },
                    currentTheme = themeMode,
                    onThemeChange = { themePreferenceManager.setThemeMode(it) },
                    onBack = { navController.popBackStack() },
                    onLogout = {
                        scope.launch {
                            userPreferences.clearUserSession()
                            navController.navigate("login") {
                                popUpTo("hr_dashboard") { inclusive = true }
                            }
                        }
                    },
                    onNavigateToCompanyProfile = { navController.navigate("settings_company_profile") },
                    onNavigateToNotifications = { navController.navigate("settings_notifications") },
                    onNavigateToChangePassword = { navController.navigate("settings_change_password") },
                    onNavigateTo2FA = { navController.navigate("settings_2fa") },
                    onNavigateToHelpCenter = { navController.navigate("settings_help_center") },
                    onNavigateToAbout = { navController.navigate("settings_about") },
                    onNavigateToHRProfile = { navController.navigate("hr_profile") }
                )
            }
            composable("hr_employee_detail") {
                com.performex.app.ui.screens.hr.HREmployeeDetailScreen(onBack = { navController.popBackStack() })
            }
            composable("hr_departments") {
                com.performex.app.ui.screens.hr.HRDepartmentScreen(onBack = { navController.popBackStack() })
            }
            composable("hr_payroll") {
                com.performex.app.ui.screens.hr.HRPayrollScreen(onBack = { navController.popBackStack() })
            }
            composable("employee_payroll") {
                com.performex.app.ui.screens.SalaryScreen(onBack = { navController.popBackStack() })
            }
            composable("hr_announcements") {
                com.performex.app.ui.screens.hr.HRAnnouncementScreen(
                    firestoreRepository = firestoreRepository,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("hr_reports") {
                com.performex.app.ui.screens.hr.HRReportsScreen(onBack = { navController.popBackStack() })
            }
            composable("ai_assistant") {
                AIAssistantScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToTicTacToe = { navController.navigate("tic_tac_toe") }
                )
            }
            composable("chat") {
                ChatScreen(onBack = { navController.popBackStack() })
            }
            composable("announcement_feed") {
                AnnouncementFeedScreen(
                    onBack = { navController.popBackStack() },
                    firestoreRepository = firestoreRepository
                )
            }
            composable("tic_tac_toe") {
                TicTacToeScreen(onBack = { navController.popBackStack() })
            }
            composable("messages") {
                MessagesScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToChatDetail = { name -> 
                        navController.navigate("chat_detail/$name")
                    }
                )
            }
            composable("chat_detail/{contactName}") { backStackEntry ->
                val contactName = backStackEntry.arguments?.getString("contactName") ?: "Chat"
                ChatDetailScreen(
                    contactName = contactName,
                    onBack = { navController.popBackStack() }
                )
            }
            
            // Settings Routes
            composable("settings_company_profile") {
                com.performex.app.ui.screens.settings.CompanyProfileScreen(onBack = { navController.popBackStack() })
            }
            composable("settings_notifications") {
                com.performex.app.ui.screens.settings.NotificationSettingsScreen(onBack = { navController.popBackStack() })
            }
            composable("settings_change_password") {
                com.performex.app.ui.screens.settings.ChangePasswordScreen(onBack = { navController.popBackStack() })
            }
            composable("settings_2fa") {
                com.performex.app.ui.screens.settings.TwoFactorAuthScreen(onBack = { navController.popBackStack() })
            }
            composable("settings_help_center") {
                com.performex.app.ui.screens.settings.HelpCenterScreen(onBack = { navController.popBackStack() })
            }
            composable("settings_about") {
                com.performex.app.ui.screens.settings.AboutScreen(onBack = { navController.popBackStack() })
            }
            composable("hr_profile") {
                com.performex.app.ui.screens.hr.HRProfileScreen(
                    authRepository = authRepository,
                    firestoreRepository = firestoreRepository,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
