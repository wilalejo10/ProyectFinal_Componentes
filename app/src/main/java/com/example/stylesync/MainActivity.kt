package com.example.stylesync

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.stylesync.data.PlanStore
import com.example.stylesync.data.local.AppLocale
import com.example.stylesync.navigation.StyleSyncApp
import com.example.stylesync.ui.theme.StyleSyncTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val preferences = newBase.getSharedPreferences("stylesync_session", Context.MODE_PRIVATE)
        val language = preferences.getString("app_language", "system") ?: "system"
        super.attachBaseContext(AppLocale.wrap(newBase, language))
    }

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        PlanStore.refreshDayLabels()
        enableEdgeToEdge()
        setContent {
            StyleSyncTheme {
                StyleSyncApp()
            }
        }
    }
}