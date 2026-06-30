package com.vulmo.app.data

import com.vulmo.app.data.demo.DemoData
import com.vulmo.app.data.demo.DemoMode
import com.vulmo.app.data.remote.ApiService
import com.vulmo.app.data.remote.safeApiCall
import com.vulmo.app.data.remote.dto.AddWorkerRequest
import com.vulmo.app.data.remote.dto.BalanceDto
import com.vulmo.app.data.remote.dto.ChatMessageDto
import com.vulmo.app.data.remote.dto.ChatRequest
import com.vulmo.app.data.remote.dto.ConnectPayrollRequest
import com.vulmo.app.data.remote.dto.CorridorDto
import com.vulmo.app.data.remote.dto.CreateRecipientRequest
import com.vulmo.app.data.remote.dto.CreateTransferRequest
import com.vulmo.app.data.remote.dto.EmployerProfileDto
import com.vulmo.app.data.remote.dto.FxHistoryResponse
import com.vulmo.app.data.remote.dto.LenderOfferDto
import com.vulmo.app.data.remote.dto.PayrollConnectionDto
import com.vulmo.app.data.remote.dto.QuoteDto
import com.vulmo.app.data.remote.dto.RecipientDto
import com.vulmo.app.data.remote.dto.ScoreDto
import com.vulmo.app.data.remote.dto.TransferDto
import com.vulmo.app.data.remote.dto.WorkerDto
import kotlin.random.Random
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Worker + employer dashboard data. Every call returns a [Result] via [safeApiCall]. When
 * [DemoMode] is on, returns canned [DemoData] instead of hitting the backend.
 */
@Singleton
class DashboardRepository @Inject constructor(
    private val api: ApiService,
) {
    // ---- worker ----
    suspend fun balance(): Result<BalanceDto> =
        if (DemoMode.enabled) Result.success(DemoData.balance) else safeApiCall { api.balance() }

    suspend fun score(): Result<ScoreDto> =
        if (DemoMode.enabled) Result.success(DemoData.score) else safeApiCall { api.score() }

    suspend fun scoreOffers(): Result<List<LenderOfferDto>> =
        if (DemoMode.enabled) Result.success(DemoData.offers) else safeApiCall { api.scoreOffers() }

    suspend fun transfers(): Result<List<TransferDto>> =
        if (DemoMode.enabled) Result.success(DemoData.transfers) else safeApiCall { api.transfers() }

    suspend fun recipients(): Result<List<RecipientDto>> =
        if (DemoMode.enabled) Result.success(DemoData.recipients) else safeApiCall { api.recipients() }

    suspend fun corridors(): Result<List<CorridorDto>> =
        if (DemoMode.enabled) Result.success(DemoData.corridors) else safeApiCall { api.corridors() }

    suspend fun createRecipient(req: CreateRecipientRequest): Result<RecipientDto> =
        if (DemoMode.enabled) {
            Result.success(
                RecipientDto(Random.nextLong(10, 999), req.fullName, req.country, req.deliveryMethod, req.accountIdentifier, req.relationship),
            )
        } else {
            safeApiCall { api.createRecipient(req) }
        }

    suspend fun quote(corridorId: Long, sourceAmount: Double): Result<QuoteDto> =
        if (DemoMode.enabled) Result.success(DemoData.quote(corridorId, sourceAmount))
        else safeApiCall { api.quote(com.vulmo.app.data.remote.dto.QuoteRequest(corridorId, sourceAmount)) }

    suspend fun createTransfer(recipientId: Long, corridorId: Long, sourceAmount: Double): Result<TransferDto> =
        if (DemoMode.enabled) Result.success(DemoData.createdTransfer(recipientId, corridorId, sourceAmount))
        else safeApiCall { api.createTransfer(CreateTransferRequest(recipientId, corridorId, sourceAmount)) }

    suspend fun fxHistory(from: String, to: String, days: Int = 30): Result<FxHistoryResponse> =
        if (DemoMode.enabled) Result.success(DemoData.fxHistory(from, to)) else safeApiCall { api.fxHistory(from, to, days) }

    // ---- AI assistant ----
    suspend fun chat(messages: List<ChatMessageDto>): Result<String> =
        if (DemoMode.enabled) {
            Result.success(
                "Demo mode: based on your sample data, you have £203.75 available and a VulmoScore of 658 " +
                    "(Good standing). Sending more on time would lift your Transfer consistency factor.",
            )
        } else {
            safeApiCall { api.chat(ChatRequest(messages)).reply }
        }

    // ---- employer ----
    suspend fun employerProfile(): Result<EmployerProfileDto> =
        if (DemoMode.enabled) Result.success(DemoData.employerProfile) else safeApiCall { api.employerProfile() }

    suspend fun employerWorkers(): Result<List<WorkerDto>> =
        if (DemoMode.enabled) Result.success(DemoData.workers) else safeApiCall { api.employerWorkers() }

    suspend fun payrollConnections(): Result<List<PayrollConnectionDto>> =
        if (DemoMode.enabled) Result.success(DemoData.payroll) else safeApiCall { api.payrollConnections() }

    suspend fun addWorker(req: AddWorkerRequest): Result<WorkerDto> =
        if (DemoMode.enabled) {
            Result.success(
                WorkerDto(Random.nextLong(10, 999), req.workerIdentifier, req.workerIdentifier, req.position, req.hourlyRate, req.currency ?: "GBP", req.advancePercent ?: 70.0, true),
            )
        } else {
            safeApiCall { api.addWorker(req) }
        }

    suspend fun connectPayroll(req: ConnectPayrollRequest): Result<PayrollConnectionDto> =
        if (DemoMode.enabled) Result.success(PayrollConnectionDto(Random.nextLong(10, 999), req.provider, "CONNECTED", null))
        else safeApiCall { api.connectPayroll(req) }
}
