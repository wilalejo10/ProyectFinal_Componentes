package com.example.stylesync.data.local

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    val isLoggedIn: Boolean
        get() = auth.currentUser?.isEmailVerified == true

    val userName: String
        get() {
            val user = auth.currentUser
            return user?.displayName?.takeIf { it.isNotBlank() }
                ?: user?.email?.substringBefore('@').orEmpty()
        }

    val userEmail: String
        get() = auth.currentUser?.email.orEmpty()

    var notificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIF, false)
        set(value) = prefs.edit().putBoolean(KEY_NOTIF, value).apply()

    var reminderHour: Int
        get() = prefs.getInt(KEY_HOUR, 8)
        set(value) = prefs.edit().putInt(KEY_HOUR, value).apply()

    var reminderMinute: Int
        get() = prefs.getInt(KEY_MINUTE, 0)
        set(value) = prefs.edit().putInt(KEY_MINUTE, value).apply()
    
    var language: String
        get() = prefs.getString(KEY_LANGUAGE, LANGUAGE_SYSTEM) ?: LANGUAGE_SYSTEM
        set(value) {
            val safeValue = value.takeIf { it in SUPPORTED_LANGUAGES } ?: LANGUAGE_SYSTEM
            prefs.edit().putString(KEY_LANGUAGE, safeValue).apply()
        }

    fun logout() {
        auth.signOut()
        prefs.edit().remove(KEY_LEGACY_LOGGED).remove(KEY_LEGACY_EMAIL)
            .remove(KEY_LEGACY_NAME).apply()
    }

    init {
        if (!prefs.getBoolean(KEY_CREDENTIALS_CLEANED, false)) {
            val editor = prefs.edit()
            prefs.all.keys
                .filter { it.startsWith("pwd_") || it.startsWith("name_") }
                .forEach(editor::remove)
            editor.remove(KEY_LEGACY_LOGGED)
                .remove(KEY_LEGACY_EMAIL)
                .remove(KEY_LEGACY_NAME)
                .putBoolean(KEY_CREDENTIALS_CLEANED, true)
                .apply()
        }
    }

    private companion object {
        const val PREFS_NAME = "stylesync_session"
        const val KEY_NOTIF = "notifications"
        const val KEY_HOUR = "reminder_hour"
        const val KEY_MINUTE = "reminder_minute"
        const val KEY_LANGUAGE = "app_language"
        const val KEY_CREDENTIALS_CLEANED = "legacy_credentials_cleaned"
        const val KEY_LEGACY_LOGGED = "logged"
        const val KEY_LEGACY_NAME = "name"
        const val KEY_LEGACY_EMAIL = "email"
        const val LANGUAGE_SYSTEM = "system"
        val SUPPORTED_LANGUAGES = setOf(LANGUAGE_SYSTEM, "es", "en")
    }
}
