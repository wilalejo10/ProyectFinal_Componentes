package com.example.stylesync.ui.auth

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stylesync.R
import com.example.stylesync.auth.AuthRepository
import com.example.stylesync.data.local.SessionManager
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")

    var loading by mutableStateOf(false)
        private set

    var nameError by mutableStateOf<Int?>(null)
    var emailError by mutableStateOf<Int?>(null)
    var passwordError by mutableStateOf<Int?>(null)
    var confirmError by mutableStateOf<Int?>(null)
    var formError by mutableStateOf<Int?>(null)
    var infoMessage by mutableStateOf<Int?>(null)
    var canResendVerification by mutableStateOf(false)
        private set

    private fun clearErrors() {
        nameError = null
        emailError = null
        passwordError = null
        confirmError = null
        formError = null
        infoMessage = null
    }

    private fun validEmail() = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    fun login(onSuccess: () -> Unit) {
        clearErrors()
        canResendVerification = false
        var valid = true
        if (!validEmail()) {
            emailError = R.string.auth_error_email_invalid
            valid = false
        }
        if (password.length < 6) {
            passwordError = R.string.auth_error_password_short
            valid = false
        }
        if (!valid) return

        viewModelScope.launch {
            loading = true
            try {
                val verified = authRepository.login(email, password)
                if (verified) {
                    onSuccess()
                } else {
                    canResendVerification = true
                    formError = R.string.auth_error_email_not_verified
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                formError = mapAuthError(error)
            } finally {
                loading = false
            }
        }
    }

    fun register() {
        clearErrors()
        var valid = true
        if (name.isBlank()) {
            nameError = R.string.auth_error_name_empty
            valid = false
        }
        if (!validEmail()) {
            emailError = R.string.auth_error_email_invalid
            valid = false
        }
        if (password.length < 6) {
            passwordError = R.string.auth_error_password_short
            valid = false
        }
        if (confirmPassword != password) {
            confirmError = R.string.auth_error_password_mismatch
            valid = false
        }
        if (!valid) return

        viewModelScope.launch {
            loading = true
            try {
                authRepository.register(name, email, password)
                password = ""
                confirmPassword = ""
                infoMessage = R.string.auth_verification_sent
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                formError = mapAuthError(error)
            } finally {
                loading = false
            }
        }
    }

    fun resendVerification() {
        clearErrors()
        viewModelScope.launch {
            loading = true
            try {
                authRepository.resendVerificationEmail()
                infoMessage = R.string.auth_verification_resent
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                formError = mapAuthError(error)
            } finally {
                loading = false
            }
        }
    }

    fun sendRecovery() {
        clearErrors()
        if (!validEmail()) {
            emailError = R.string.auth_error_email_invalid
            return
        }
        viewModelScope.launch {
            loading = true
            try {
                authRepository.sendPasswordResetEmail(email)
                infoMessage = R.string.auth_recovery_sent
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: FirebaseAuthInvalidUserException) {
                // Evita revelar si una dirección está registrada o no.
                infoMessage = R.string.auth_recovery_sent
            } catch (error: Exception) {
                formError = mapAuthError(error)
            } finally {
                loading = false
            }
        }
    }

    private fun mapAuthError(error: Exception): Int = when (error) {
        is FirebaseAuthWeakPasswordException -> R.string.auth_error_password_short
        is FirebaseAuthUserCollisionException -> R.string.auth_error_email_taken
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> R.string.auth_error_credentials
        is FirebaseNetworkException -> R.string.auth_error_network
        is FirebaseAuthException -> when (error.errorCode) {
            "ERROR_OPERATION_NOT_ALLOWED" -> R.string.auth_error_provider_disabled
            "ERROR_TOO_MANY_REQUESTS" -> R.string.auth_error_network
            else -> R.string.auth_error_generic
        }
        else -> R.string.auth_error_generic
    }
}