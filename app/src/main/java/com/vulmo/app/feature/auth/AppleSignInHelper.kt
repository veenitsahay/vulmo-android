package com.vulmo.app.feature.auth

import android.content.Context
import com.vulmo.app.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

/** An Apple identity token plus the name Apple shares only on first authorization. */
data class AppleCredential(
    val idToken: String,
    val firstName: String? = null,
    val lastName: String? = null,
)

/**
 * "Sign in with Apple" on Android. Returns an Apple identity token (a JWT) that we POST to
 * /api/auth/apple, where the backend verifies it against Apple's JWKS.
 *
 * Apple provides no native Android SDK, and — unlike Microsoft — it only permits **HTTPS** redirect
 * URIs (no custom schemes). So the real flow is a Chrome Custom Tab to appleid.apple.com/auth/authorize
 * whose redirect is a verified App Link back into the app (or a backend callback that deep-links back),
 * driven by an Apple Services ID in [BuildConfig.APPLE_SERVICES_ID] + [BuildConfig.APPLE_REDIRECT_URI].
 * Until that infrastructure is configured this returns a friendly message — the button stays visible
 * (mirroring the web) but clearly indicates setup is needed.
 */
@Singleton
class AppleSignInHelper @Inject constructor() {

    fun isConfigured(): Boolean =
        BuildConfig.APPLE_SERVICES_ID.isNotBlank() && BuildConfig.APPLE_REDIRECT_URI.isNotBlank()

    @Suppress("UNUSED_PARAMETER")
    suspend fun getCredential(context: Context): Result<AppleCredential> {
        if (!isConfigured()) {
            return Result.failure(
                Exception(
                    "Apple sign-in isn't set up yet. It needs an Apple Services ID with an HTTPS " +
                        "return URL (App Link) — set APPLE_SERVICES_ID and APPLE_REDIRECT_URI to enable it."
                )
            )
        }
        // TODO(auth): open appleid.apple.com/auth/authorize in a Custom Tab, capture the id_token via
        //  the verified App Link redirect, and return AppleCredential(idToken, firstName, lastName).
        return Result.failure(Exception("Apple sign-in is not available yet on Android."))
    }
}
