package com.vulmo.app.data

import com.google.gson.Gson
import com.vulmo.app.data.local.TokenStore
import com.vulmo.app.data.remote.dto.AuthResponse
import com.vulmo.app.data.remote.dto.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed interface SessionState {
    data object Unauthenticated : SessionState
    data class Authenticated(val user: UserDto) : SessionState
}

/**
 * Single source of truth for auth state. Persists tokens + the cached user via
 * [TokenStore] and exposes the current state as a [StateFlow] for UI to observe.
 */
@Singleton
class SessionManager @Inject constructor(
    private val tokenStore: TokenStore,
    private val gson: Gson,
) {
    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    fun hasSession(): Boolean = tokenStore.accessToken != null

    fun refreshToken(): String? = tokenStore.refreshToken

    fun currentUser(): UserDto? = tokenStore.userJson?.let {
        runCatching { gson.fromJson(it, UserDto::class.java) }.getOrNull()
    }

    fun save(auth: AuthResponse) {
        tokenStore.accessToken = auth.token
        auth.refreshToken?.let { tokenStore.refreshToken = it }
        tokenStore.userJson = gson.toJson(auth.user)
        _state.value = SessionState.Authenticated(auth.user)
    }

    fun clear() {
        tokenStore.clear()
        _state.value = SessionState.Unauthenticated
    }

    private fun initialState(): SessionState {
        val user = currentUser()
        return if (tokenStore.accessToken != null && user != null) {
            SessionState.Authenticated(user)
        } else {
            SessionState.Unauthenticated
        }
    }
}
