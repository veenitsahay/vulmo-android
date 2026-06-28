package com.vulmo.app.data.remote

import com.vulmo.app.data.remote.dto.AuthResponse
import com.vulmo.app.data.remote.dto.FxHistoryResponse
import com.vulmo.app.data.remote.dto.GoogleRequest
import com.vulmo.app.data.remote.dto.LoginRequest
import com.vulmo.app.data.remote.dto.RefreshRequest
import com.vulmo.app.data.remote.dto.RegisterRequest
import com.vulmo.app.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("api/auth/google")
    suspend fun google(@Body body: GoogleRequest): AuthResponse

    @POST("api/auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): AuthResponse

    @GET("api/auth/me")
    suspend fun me(): UserDto

    @GET("api/fx/history")
    suspend fun fxHistory(
        @Query("from") from: String,
        @Query("to") to: String,
        @Query("days") days: Int = 30,
    ): FxHistoryResponse
}
