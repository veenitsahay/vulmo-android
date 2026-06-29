package com.vulmo.app.data.remote

import com.vulmo.app.data.SessionManager
import com.vulmo.app.data.local.TokenStore
import com.vulmo.app.data.remote.dto.RefreshRequest
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

/**
 * On a 401, mints a fresh access token from the stored refresh token and retries the request with
 * it — mirroring the web client's silent-refresh behaviour. If there is no refresh token or the
 * refresh fails, the session is cleared so the UI (which observes [SessionManager.state]) bounces
 * back to login instead of getting stuck on a blank, perpetually-401'ing screen.
 */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenStore: TokenStore,
    private val session: SessionManager,
    private val refreshApi: RefreshApi,
) : Authenticator {

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        // Already retried once — give up rather than loop forever.
        if (responseCount(response) > 1) return null

        val bearerUsed = response.request.header("Authorization")?.removePrefix("Bearer ")
        val current = tokenStore.accessToken
        // Another thread may have refreshed while this request was in flight; just reuse it.
        if (current != null && current != bearerUsed) {
            return response.request.newBuilder()
                .header("Authorization", "Bearer $current")
                .build()
        }

        val refreshToken = tokenStore.refreshToken
        if (refreshToken == null) {
            session.clear()
            return null
        }

        val refreshed = runCatching { refreshApi.refresh(RefreshRequest(refreshToken)).execute() }.getOrNull()
        val body = refreshed?.body()
        return if (refreshed?.isSuccessful == true && body != null) {
            session.save(body)
            response.request.newBuilder()
                .header("Authorization", "Bearer ${body.token}")
                .build()
        } else {
            session.clear()
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
