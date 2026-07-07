package com.vulmo.app.feature.auth

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vulmo.app.data.AuthRepository
import com.vulmo.app.data.remote.dto.RegisterRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repo: AuthRepository,
    private val googleHelper: GoogleSignInHelper,
    private val microsoftHelper: MicrosoftSignInHelper,
    private val appleHelper: AppleSignInHelper,
) : ViewModel() {

    var ui by mutableStateOf(AuthUiState())
        private set

    /** Whether each SSO provider is configured on this build (used to enable/label the buttons). */
    val microsoftEnabled: Boolean get() = microsoftHelper.isConfigured()
    val appleEnabled: Boolean get() = appleHelper.isConfigured()

    fun login(identifier: String, password: String, onSuccess: () -> Unit) {
        if (identifier.isBlank() || password.isBlank()) {
            ui = ui.copy(error = "Enter your email/username and password.")
            return
        }
        ui = ui.copy(loading = true, error = null)
        viewModelScope.launch {
            repo.login(identifier, password)
                .onSuccess { ui = ui.copy(loading = false); onSuccess() }
                .onFailure { ui = ui.copy(loading = false, error = it.message) }
        }
    }

    fun register(
        firstName: String,
        lastName: String,
        email: String,
        username: String,
        password: String,
        accountType: String,
        agreed: Boolean,
        onSuccess: () -> Unit,
    ) {
        when {
            firstName.isBlank() || lastName.isBlank() || email.isBlank() ||
                username.isBlank() || password.isBlank() -> {
                ui = ui.copy(error = "Please fill in every field.")
                return
            }
            password.length < 8 -> {
                ui = ui.copy(error = "Password must be at least 8 characters.")
                return
            }
            !agreed -> {
                ui = ui.copy(error = "Please accept the terms to continue.")
                return
            }
        }
        ui = ui.copy(loading = true, error = null)
        viewModelScope.launch {
            repo.register(
                RegisterRequest(
                    firstName = firstName.trim(),
                    lastName = lastName.trim(),
                    email = email.trim(),
                    username = username.trim(),
                    password = password,
                    accountType = accountType,
                    agreed = agreed,
                )
            )
                .onSuccess { ui = ui.copy(loading = false); onSuccess() }
                .onFailure { ui = ui.copy(loading = false, error = it.message) }
        }
    }

    /**
     * Native Google sign-in: obtain an ID token via Credential Manager, then exchange it at
     * /api/auth/google. [accountType] only matters when the Google account is new to Vulmo.
     */
    fun loginWithGoogle(context: Context, accountType: String, onSuccess: () -> Unit) {
        ui = ui.copy(loading = true, error = null)
        viewModelScope.launch {
            googleHelper.getIdToken(context)
                .onSuccess { idToken ->
                    repo.loginWithGoogle(idToken, accountType)
                        .onSuccess { ui = ui.copy(loading = false); onSuccess() }
                        .onFailure { ui = ui.copy(loading = false, error = it.message) }
                }
                .onFailure { ui = ui.copy(loading = false, error = it.message) }
        }
    }

    /**
     * Native Microsoft sign-in: obtain an Entra ID token, then exchange it at /api/auth/microsoft.
     * [accountType] only matters when the Microsoft account is new to Vulmo.
     */
    fun loginWithMicrosoft(context: Context, accountType: String, onSuccess: () -> Unit) {
        ui = ui.copy(loading = true, error = null)
        viewModelScope.launch {
            microsoftHelper.getIdToken(context)
                .onSuccess { idToken ->
                    repo.loginWithMicrosoft(idToken, accountType)
                        .onSuccess { ui = ui.copy(loading = false); onSuccess() }
                        .onFailure { ui = ui.copy(loading = false, error = it.message) }
                }
                .onFailure { ui = ui.copy(loading = false, error = it.message) }
        }
    }

    /**
     * Native Apple sign-in: obtain an Apple identity token (+ name on first authorization), then
     * exchange it at /api/auth/apple. [accountType] only matters when the Apple account is new.
     */
    fun loginWithApple(context: Context, accountType: String, onSuccess: () -> Unit) {
        ui = ui.copy(loading = true, error = null)
        viewModelScope.launch {
            appleHelper.getCredential(context)
                .onSuccess { cred ->
                    repo.loginWithApple(cred.idToken, accountType, cred.firstName, cred.lastName)
                        .onSuccess { ui = ui.copy(loading = false); onSuccess() }
                        .onFailure { ui = ui.copy(loading = false, error = it.message) }
                }
                .onFailure { ui = ui.copy(loading = false, error = it.message) }
        }
    }
}
