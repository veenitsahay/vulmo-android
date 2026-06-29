package com.vulmo.app.data.remote

import retrofit2.HttpException

/**
 * Wraps a suspending API call in a [Result], turning Retrofit/HTTP failures into user-facing
 * messages. Shared by the auth and dashboard repositories.
 */
suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> =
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
