package com.vulmo.app.data.remote.dto

// ---- requests ----

data class LoginRequest(
    val identifier: String,
    val password: String,
)

data class RegisterRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
    val username: String,
    val password: String,
    val accountType: String,   // "worker" | "employer"
    val agreed: Boolean,
)

data class GoogleRequest(
    val idToken: String,
    val accountType: String = "worker",
)

data class AppleRequest(
    val idToken: String,
    val accountType: String = "worker",
    // Apple only shares the name on first authorization (never inside the token),
    // so it rides along for account creation.
    val firstName: String? = null,
    val lastName: String? = null,
)

data class MicrosoftRequest(
    val idToken: String,
    val accountType: String = "worker",
)

data class RefreshRequest(
    val refreshToken: String?,
)

// ---- responses (field names match the backend JSON exactly) ----

data class UserDto(
    val id: Long,
    val email: String,
    val username: String,
    val firstName: String,
    val lastName: String,
    val fullName: String,
    val role: String,          // WORKER | EMPLOYER | ADMIN
    val enabled: Boolean,
)

data class AuthResponse(
    val token: String,
    val tokenType: String,
    val expiresInMs: Long,
    val refreshToken: String?, // present only for native clients (X-Client-Platform: native)
    val refreshExpiresInMs: Long,
    val user: UserDto,
)
