package com.performex.app.data

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
    
    // Encrypted SharedPreferences for sensitive data
    private val securePrefs: SharedPreferences by lazy {
        try {
            androidx.security.crypto.EncryptedSharedPreferences.create(
                context,
                "secure_user_session",
                androidx.security.crypto.MasterKey.Builder(context)
                    .setKeyScheme(androidx.security.crypto.MasterKey.KeyScheme.AES256_GCM)
                    .build(),
                androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            // Fallback or handle error (e.g., if device doesn't support it, though minSdk 24 should be fine)
            // For this demo, we might just log or return normal prefs (NOT RECOMMENDED for production but prevents crash)
            e.printStackTrace()
            context.getSharedPreferences("secure_user_session_fallback", Context.MODE_PRIVATE)
        }
    }

    suspend fun saveUserSession(userId: String, role: String) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        prefs.edit().apply {
            putString(KEY_USER_ID, userId)
            putString(KEY_USER_ROLE, role)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    suspend fun saveRememberedEmail(email: String) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        prefs.edit().putString(KEY_REMEMBERED_EMAIL, email).apply()
    }

    suspend fun getRememberedEmail(): String? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        prefs.getString(KEY_REMEMBERED_EMAIL, null)
    }

    suspend fun clearRememberedEmail() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        prefs.edit().remove(KEY_REMEMBERED_EMAIL).apply()
    }
    
    suspend fun saveRememberedPassword(password: String) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        securePrefs.edit().putString(KEY_REMEMBERED_PASSWORD, password).apply()
    }

    suspend fun getRememberedPassword(): String? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        securePrefs.getString(KEY_REMEMBERED_PASSWORD, null)
    }

    suspend fun clearRememberedPassword() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        securePrefs.edit().remove(KEY_REMEMBERED_PASSWORD).apply()
    }

    suspend fun getUserSession(): UserSession? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        if (!isLoggedIn) return@withContext null

        val userId = prefs.getString(KEY_USER_ID, null) ?: return@withContext null
        val role = prefs.getString(KEY_USER_ROLE, null) ?: return@withContext null

        UserSession(userId, role)
    }

    suspend fun clearUserSession() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        prefs.edit().remove(KEY_USER_ID).remove(KEY_USER_ROLE).remove(KEY_IS_LOGGED_IN).apply()
    }

    suspend fun saveLastSeenAnnouncementId(id: String) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        prefs.edit().putString(KEY_LAST_SEEN_ANNOUNCEMENT_ID, id).apply()
    }

    suspend fun getLastSeenAnnouncementId(): String? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        prefs.getString(KEY_LAST_SEEN_ANNOUNCEMENT_ID, null)
    }

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_REMEMBERED_EMAIL = "remembered_email"
        private const val KEY_REMEMBERED_PASSWORD = "remembered_password"
        private const val KEY_LAST_SEEN_ANNOUNCEMENT_ID = "last_seen_announcement_id"
    }
}

data class UserSession(
    val userId: String,
    val role: String
)
