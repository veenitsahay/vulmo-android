package com.vulmo.app.data

import com.vulmo.app.data.remote.ApiService
import com.vulmo.app.data.remote.safeApiCall
import com.vulmo.app.data.remote.dto.AppleRequest
import com.vulmo.app.data.remote.dto.GoogleRequest
import com.vulmo.app.data.remote.dto.LoginRequest
import com.vulmo.app.data.remote.dto.MicrosoftRequest
import com.vulmo.app.data.remote.dto.RefreshRequest
import com.vulmo.app.data.remote.dto.RegisterRequest
import com.vulmo.app.data.remote.dto.UserDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: ApiService,
    private val session: SessionManager,
) {
    suspend fun login(identifier: String, password: String): Result<UserDto> = safeApiCall {
        val auth = api.login(LoginRequest(identifier.trim(), password))
        session.save(auth)
        auth.user
    }

    suspend fun register(req: RegisterRequest): Result<UserDto> = safeApiCall {
        val auth = api.register(req)
        session.save(auth)
        auth.user
    }

    suspend fun loginWithGoogle(idToken: String, accountType: String): Result<UserDto> = safeApiCall {
        val auth = api.google(GoogleRequest(idToken, accountType))
        session.save(auth)
        auth.user
    }

    suspend fun loginWithApple(
        idToken: String,
        accountType: String,
        firstName: String?,
        lastName: String?,
    ): Result<UserDto> = safeApiCall {
        val auth = api.apple(AppleRequest(idToken, accountType, firstName, lastName))
        session.save(auth)
        auth.user
    }

    suspend fun loginWithMicrosoft(idToken: String, accountType: String): Result<UserDto> = safeApiCall {
        val auth = api.microsoft(MicrosoftRequest(idToken, accountType))
        session.save(auth)
        auth.user
    }

    /** Best-effort server-side revoke, then clear the local session regardless. */
    suspend fun logout() {
        session.refreshToken()?.let { rt ->
            runCatching { api.logout(RefreshRequest(rt)) }
        }
        session.clear()
    }
}
