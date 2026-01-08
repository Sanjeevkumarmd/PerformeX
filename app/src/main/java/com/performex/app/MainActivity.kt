package com.performex.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.performex.app.data.AppThemeMode
import com.performex.app.data.AppwriteClient
import com.performex.app.data.ThemePreferenceManager
import com.performex.app.navigation.AppNavigation
import com.performex.app.ui.theme.PerformExTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class MainActivity : ComponentActivity() {
    private lateinit var userRepository: com.performex.app.data.repository.UserRepository
    private lateinit var authRepository: com.performex.app.data.repository.AuthRepository
    private lateinit var firestoreRepository: com.performex.app.data.repository.FirestoreRepository
    private lateinit var themePreferenceManager: ThemePreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Keep screen on
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        // Initialize Appwrite client
        AppwriteClient.initialize(applicationContext)
        // Ping Appwrite to verify connectivity (already on IO thread)
        AppwriteClient.ping()
        
        themePreferenceManager = ThemePreferenceManager(this)

        // Initialize Database and Repositories here, once.
        val db = androidx.room.Room.databaseBuilder(
            applicationContext,
            com.performex.app.data.local.AppDatabase::class.java, "performex-database"
        ).build()
        userRepository = com.performex.app.data.repository.UserRepository(db.userDao())
        authRepository = com.performex.app.data.repository.AuthRepository()
        firestoreRepository = com.performex.app.data.repository.FirestoreRepository()
        
        // Seed initial data
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                android.util.Log.d("PerformExSeeding", "--- STARTING FIREBASE SEEDING ---")
                firestoreRepository.seedEmployees()
                android.util.Log.d("PerformExSeeding", "--- FIREBASE SEEDING COMPLETED ---")
                android.util.Log.d("PerformExSeeding", "You can now check the Firebase Console.")
            } catch (e: Exception) {
                android.util.Log.e("PerformExSeeding", "Error seeding data", e)
                e.printStackTrace()
            }
        }
        
        setContent {
            val themeMode by themePreferenceManager.themeMode.collectAsState()
            val isDarkTheme = when (themeMode) {
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            PerformExTheme(darkTheme = isDarkTheme) {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        themePreferenceManager = themePreferenceManager,
                        userRepository = userRepository,
                        authRepository = authRepository,
                        firestoreRepository = firestoreRepository
                    )
                }
            }
        }
    }
}


