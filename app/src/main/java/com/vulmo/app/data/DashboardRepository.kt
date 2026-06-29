package com.vulmo.app.data

import com.vulmo.app.data.remote.ApiService
import com.vulmo.app.data.remote.safeApiCall
import com.vulmo.app.data.remote.dto.AddWorkerRequest
import com.vulmo.app.data.remote.dto.BalanceDto
import com.vulmo.app.data.remote.dto.ChatMessageDto
import com.vulmo.app.data.remote.dto.ChatRequest
import com.vulmo.app.data.remote.dto.ConnectPayrollRequest
import com.vulmo.app.data.remote.dto.CorridorDto
import com.vulmo.app.data.remote.dto.FxHistoryResponse
import com.vulmo.app.data.remote.dto.LenderOfferDto
import com.vulmo.app.data.remote.dto.CreateRecipientRequest
import com.vulmo.app.data.remote.dto.CreateTransferRequest
import com.vulmo.app.data.remote.dto.EmployerProfileDto
import com.vulmo.app.data.remote.dto.PayrollConnectionDto
import com.vulmo.app.data.remote.dto.QuoteDto
import com.vulmo.app.data.remote.dto.QuoteRequest
import com.vulmo.app.data.remote.dto.RecipientDto
import com.vulmo.app.data.remote.dto.ScoreDto
import com.vulmo.app.data.remote.dto.TransferDto
import com.vulmo.app.data.remote.dto.WorkerDto
import javax.inject.Inject
import javax.inject.Singleton

/** Worker + employer dashboard data. Every call returns a [Result] via [safeApiCall]. */
@Singleton
class DashboardRepository @Inject constructor(
    private val api: ApiService,
) {
    // ---- worker ----
    suspend fun balance(): Result<BalanceDto> = safeApiCall { api.balance() }
    suspend fun score(): Result<ScoreDto> = safeApiCall { api.score() }
    suspend fun scoreOffers(): Result<List<LenderOfferDto>> = safeApiCall { api.scoreOffers() }
    suspend fun transfers(): Result<List<TransferDto>> = safeApiCall { api.transfers() }
    suspend fun recipients(): Result<List<RecipientDto>> = safeApiCall { api.recipients() }
    suspend fun corridors(): Result<List<CorridorDto>> = safeApiCall { api.corridors() }

    suspend fun createRecipient(req: CreateRecipientRequest): Result<RecipientDto> =
        safeApiCall { api.createRecipient(req) }

    suspend fun quote(corridorId: Long, sourceAmount: Double): Result<QuoteDto> =
        safeApiCall { api.quote(QuoteRequest(corridorId, sourceAmount)) }

    suspend fun createTransfer(recipientId: Long, corridorId: Long, sourceAmount: Double): Result<TransferDto> =
        safeApiCall { api.createTransfer(CreateTransferRequest(recipientId, corridorId, sourceAmount)) }

    suspend fun fxHistory(from: String, to: String, days: Int = 30): Result<FxHistoryResponse> =
        safeApiCall { api.fxHistory(from, to, days) }

    // ---- AI assistant ----
    suspend fun chat(messages: List<ChatMessageDto>): Result<String> =
        safeApiCall { api.chat(ChatRequest(messages)).reply }

    // ---- employer ----
    suspend fun employerProfile(): Result<EmployerProfileDto> = safeApiCall { api.employerProfile() }
    suspend fun employerWorkers(): Result<List<WorkerDto>> = safeApiCall { api.employerWorkers() }
    suspend fun payrollConnections(): Result<List<PayrollConnectionDto>> = safeApiCall { api.payrollConnections() }

    suspend fun addWorker(req: AddWorkerRequest): Result<WorkerDto> = safeApiCall { api.addWorker(req) }

    suspend fun connectPayroll(req: ConnectPayrollRequest): Result<PayrollConnectionDto> =
        safeApiCall { api.connectPayroll(req) }
}
