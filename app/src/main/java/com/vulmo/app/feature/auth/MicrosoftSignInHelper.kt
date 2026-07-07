package com.vulmo.app.feature.auth

import android.content.Context
import com.vulmo.app.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Native "Sign in with Microsoft". Returns a Microsoft Entra ID **ID token** (a JWT) that we POST
 * to /api/auth/microsoft, where the backend verifies it against the tenant's JWKS.
 *
 * Entra allows custom-scheme / loopback redirects for public mobile clients, so the real flow is an
 * OAuth2 authorization-code + PKCE round trip via a Chrome Custom Tab (MSAL or AppAuth), exchanging
 * the code for tokens including `id_token`. That requires an Entra app registration (this package +
 * signing-key hash) and its client id in [BuildConfig.MS_CLIENT_ID] / tenant in
 * [BuildConfig.MS_TENANT]. Until those are set this returns a friendly message rather than failing
 * cryptically — mirroring the Google helper's behaviour before its Android OAuth client is registered.
 */
@Singleton
class MicrosoftSignInHelper @Inject constructor() {

    fun isConfigured(): Boolean = BuildConfig.MS_CLIENT_ID.isNotBlank()

    @Suppress("UNUSED_PARAMETER")
    suspend fun getIdToken(context: Context): Result<String> {
        if (!isConfigured()) {
            return Result.failure(
                Exception(
                    "Microsoft sign-in isn't set up yet. Add an Entra ID app registration " +
                        "(this package + signing hash) and set MS_CLIENT_ID to enable it."
                )
            )
        }
        // TODO(auth): launch the Entra authorize URL via Custom Tab (MSAL/AppAuth), complete the
        //  PKCE code exchange, and return tokenResponse.idToken here.
        return Result.failure(Exception("Microsoft sign-in is not available yet on Android."))
    }
}
