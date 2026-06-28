package com.vulmo.app.data.remote

import com.vulmo.app.data.local.TokenStore
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tags every request as a native client (so the backend returns the refresh token in
 * the response body instead of an httpOnly cookie) and attaches the bearer access
 * token when one is stored.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenStore: TokenStore,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
            .header("X-Client-Platform", "native")
        tokenStore.accessToken?.let { builder.header("Authorization", "Bearer $it") }
        return chain.proceed(builder.build())
    }
}
