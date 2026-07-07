package com.vulmo.app.data.remote

import com.vulmo.app.data.remote.dto.AddWorkerRequest
import com.vulmo.app.data.remote.dto.AuthResponse
import com.vulmo.app.data.remote.dto.BalanceDto
import com.vulmo.app.data.remote.dto.ChatRequest
import com.vulmo.app.data.remote.dto.ChatResponse
import com.vulmo.app.data.remote.dto.ConnectPayrollRequest
import com.vulmo.app.data.remote.dto.CorridorDto
import com.vulmo.app.data.remote.dto.CreateRecipientRequest
import com.vulmo.app.data.remote.dto.CreateTransferRequest
import com.vulmo.app.data.remote.dto.EmployerProfileDto
import com.vulmo.app.data.remote.dto.FxHistoryResponse
import com.vulmo.app.data.remote.dto.AppleRequest
import com.vulmo.app.data.remote.dto.GoogleRequest
import com.vulmo.app.data.remote.dto.LenderOfferDto
import com.vulmo.app.data.remote.dto.LoginRequest
import com.vulmo.app.data.remote.dto.MicrosoftRequest
import com.vulmo.app.data.remote.dto.PayrollConnectionDto
import com.vulmo.app.data.remote.dto.QuoteDto
import com.vulmo.app.data.remote.dto.QuoteRequest
import com.vulmo.app.data.remote.dto.RecipientDto
import com.vulmo.app.data.remote.dto.RefreshRequest
import com.vulmo.app.data.remote.dto.RegisterRequest
import com.vulmo.app.data.remote.dto.ScoreDto
import com.vulmo.app.data.remote.dto.TransferDto
import com.vulmo.app.data.remote.dto.UserDto
import com.vulmo.app.data.remote.dto.WorkerDto
import retrofit2.Response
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

    @POST("api/auth/apple")
    suspend fun apple(@Body body: AppleRequest): AuthResponse

    @POST("api/auth/microsoft")
    suspend fun microsoft(@Body body: MicrosoftRequest): AuthResponse

    @POST("api/auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): AuthResponse

    @POST("api/auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<Unit>

    @GET("api/auth/me")
    suspend fun me(): UserDto

    @GET("api/fx/history")
    suspend fun fxHistory(
        @Query("from") from: String,
        @Query("to") to: String,
        @Query("days") days: Int = 30,
    ): FxHistoryResponse

    @POST("api/chat")
    suspend fun chat(@Body body: ChatRequest): ChatResponse

    // ---- worker / remittance ----

    @GET("api/corridors") // public
    suspend fun corridors(): List<CorridorDto>

    @GET("api/balance")
    suspend fun balance(): BalanceDto

    @GET("api/score")
    suspend fun score(): ScoreDto

    @GET("api/score/offers")
    suspend fun scoreOffers(): List<LenderOfferDto>

    @GET("api/transfers")
    suspend fun transfers(): List<TransferDto>

    @GET("api/recipients")
    suspend fun recipients(): List<RecipientDto>

    @POST("api/recipients")
    suspend fun createRecipient(@Body body: CreateRecipientRequest): RecipientDto

    @POST("api/transfers/quote")
    suspend fun quote(@Body body: QuoteRequest): QuoteDto

    @POST("api/transfers")
    suspend fun createTransfer(@Body body: CreateTransferRequest): TransferDto

    // ---- employer ----

    @GET("api/employer")
    suspend fun employerProfile(): EmployerProfileDto

    @GET("api/employer/workers")
    suspend fun employerWorkers(): List<WorkerDto>

    @POST("api/employer/workers")
    suspend fun addWorker(@Body body: AddWorkerRequest): WorkerDto

    @GET("api/employer/payroll")
    suspend fun payrollConnections(): List<PayrollConnectionDto>

    @POST("api/employer/payroll")
    suspend fun connectPayroll(@Body body: ConnectPayrollRequest): PayrollConnectionDto
}
