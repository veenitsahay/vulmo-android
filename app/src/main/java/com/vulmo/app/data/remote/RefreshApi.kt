package com.vulmo.app.data.remote

import com.vulmo.app.data.remote.dto.AuthResponse
import com.vulmo.app.data.remote.dto.RefreshRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Minimal, synchronous refresh endpoint used only by [TokenAuthenticator]. It is served by a
 * dedicated, auth-free OkHttp client (no [AuthInterceptor], no authenticator) so that refreshing
 * a 401'd request can't recurse back through the authenticator and deadlock/loop.
 */
interface RefreshApi {
    @POST("api/auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<AuthResponse>
}
