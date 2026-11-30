package com.example.stylesync.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await
import java.util.Locale

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    suspend fun register(name: String, email: String, password: String) {
        val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
            ?: error("Firebase no devolvió el usuario creado")

        val profile = UserProfileChangeRequest.Builder()
            .setDisplayName(name.trim())
            .build()
        user.updateProfile(profile).await()
        applyEmailLanguage()
        user.sendEmailVerification().await()

        auth.signOut()
    }

    suspend fun login(email: String, password: String): Boolean {
        val user = auth.signInWithEmailAndPassword(email.trim(), password).await().user
            ?: error("Firebase no devolvió el usuario autenticado")

        user.reload().await()
        val refreshedUser = auth.currentUser
        val isVerified = refreshedUser?.isEmailVerified == true
        if (isVerified) {
            refreshedUser.getIdToken(true).await()
        }
        return isVerified
    }

    suspend fun resendVerificationEmail() {
        val user = auth.currentUser ?: error("No hay una sesión pendiente de verificación")
        applyEmailLanguage()
        user.sendEmailVerification().await()
    }

    suspend fun sendPasswordResetEmail(email: String) {
        applyEmailLanguage()
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    private fun applyEmailLanguage() {
        auth.setLanguageCode(Locale.getDefault().language)
    }

    fun signOut() = auth.signOut()
}
