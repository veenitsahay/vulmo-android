package com.vulmo.app.feature.auth

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.vulmo.app.BuildConfig
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Drives the native "Sign in with Google" flow via Credential Manager and returns the Google ID
 * token (a JWT) that we POST to /api/auth/google. The [BuildConfig.GOOGLE_SERVER_CLIENT_ID] is the
 * backend's web client id, used as the serverClientId so the token's audience matches the backend.
 *
 * NOTE: this only succeeds once an Android OAuth client (this app's package + signing SHA-1) is
 * registered in the same Google Cloud project. Until then the call fails with a friendly message
 * (no credential available) rather than crashing.
 */
@Singleton
class GoogleSignInHelper @Inject constructor() {

    suspend fun getIdToken(context: Context): Result<String> {
        val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_SERVER_CLIENT_ID).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        return try {
            val result = CredentialManager.create(context).getCredential(context, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                Result.success(googleIdToken)
            } else {
                Result.failure(Exception("Unexpected Google credential type."))
            }
        } catch (e: GetCredentialCancellationException) {
            // NB: Credential Manager throws this both for a genuine user cancel AND when the Google
            // sheet closes immediately because of a config problem (unregistered Android OAuth
            // client / wrong SHA-1 / consent screen). The logcat below shows the real cause.
            Log.w(TAG, "Google sign-in cancelled or closed early (often a config issue)", e)
            Result.failure(Exception("Google sign-in didn't complete. If you didn't cancel it, the app's Android OAuth client (package + SHA-1) likely isn't registered yet — see README."))
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credential available", e)
            Result.failure(Exception("No Google account is available on this device, or Google sign-in isn't set up yet."))
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Google sign-in failed: type=${e.type}", e)
            Result.failure(Exception(e.message ?: "Google sign-in failed. Please try again."))
        }
    }

    private companion object {
        const val TAG = "GoogleSignIn"
    }
}
