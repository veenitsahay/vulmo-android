package com.vulmo.app.data

import com.vulmo.app.data.remote.ApiService
import com.vulmo.app.data.remote.dto.GoogleRequest
import com.vulmo.app.data.remote.dto.LoginRequest
import com.vulmo.app.data.remote.dto.RegisterRequest
import com.vulmo.app.data.remote.dto.UserDto
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: ApiService,
    private val session: SessionManager,
) {
    suspend fun login(identifier: String, password: String): Result<UserDto> = call {
        val auth = api.login(LoginRequest(identifier.trim(), password))
        session.save(auth)
        auth.user
    }

    suspend fun register(req: RegisterRequest): Result<UserDto> = call {
        val auth = api.register(req)
        session.save(auth)
        auth.user
    }

    suspend fun loginWithGoogle(idToken: String, accountType: String): Result<UserDto> = call {
        val auth = api.google(GoogleRequest(idToken, accountType))
        session.save(auth)
        auth.user
    }

    fun logout() = session.clear()

    private suspend fun <T> call(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: HttpException) {
            Result.failure(Exception(httpMessage(e)))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Something went wrong. Check your connection and try again."))
        }

    /** Pull the backend's { "message" | "error": "..." } out of a failed response. */
    private fun httpMessage(e: HttpException): String {
        val raw = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
        val parsed = raw?.let {
            Regex("\"(?:message|error)\"\\s*:\\s*\"([^\"]+)\"").find(it)?.groupValues?.get(1)
        }
        return parsed ?: when (e.code()) {
            401 -> "Incorrect email/username or password."
            409 -> "That email or username is already taken."
            else -> "Request failed (${e.code()})."
        }
    }
}
