package com.vulmo.app.data.remote.dto

// Field names match the backend JSON exactly (see vulmo-front/src/api.ts). Money/rate
// values are Double, ids Long, counts Int. Nullable fields mirror the `| null` types there.

// ---- worker: balance ----

data class BalanceDto(
    val currency: String,
    val hoursWorked: Double,
    val earned: Double,
    val advancePercent: Double,
    val advanceLimit: Double,
    val alreadySent: Double,
    val available: Double,
    val payday: String?,
    val employerName: String?,
)

// ---- worker: VulmoScore ----

data class ScoreFactorDto(
    val name: String,
    val value: Double,
)

data class ScoreDto(
    val score: Int,
    val band: String,
    val bandLabel: String,
    val lenderMatches: Int,
    val factors: List<ScoreFactorDto>,
    val updatedAt: String,
)

// ---- remittance: corridors / recipients / transfers / quotes ----

data class CorridorDto(
    val id: Long,
    val sourceCountry: String,
    val destCountry: String,
    val sourceCurrency: String,
    val destCurrency: String,
    val fxRate: Double,
    val feePercent: Double,
    val active: Boolean,
)

data class RecipientDto(
    val id: Long,
    val fullName: String,
    val country: String,
    val deliveryMethod: String,
    val accountIdentifier: String,
    val relationship: String?,
)

data class TransferDto(
    val id: Long,
    val reference: String,
    val recipientId: Long,
    val recipientName: String,
    val route: String,
    val sourceAmount: Double,
    val feeAmount: Double,
    val feePercent: Double,
    val fxRate: Double,
    val destAmount: Double,
    val sourceCurrency: String,
    val destCurrency: String,
    val deliveryMethod: String,
    val status: String,
    val settled: Boolean,
    val createdAt: String,
    val deliveredAt: String?,
)

data class QuoteDto(
    val corridorId: Long,
    val sourceAmount: Double,
    val feeAmount: Double,
    val feePercent: Double,
    val fxRate: Double,
    val destAmount: Double,
    val sourceCurrency: String,
    val destCurrency: String,
)

data class QuoteRequest(
    val corridorId: Long,
    val sourceAmount: Double,
)

data class CreateTransferRequest(
    val recipientId: Long,
    val corridorId: Long,
    val sourceAmount: Double,
)

data class CreateRecipientRequest(
    val fullName: String,
    val country: String,
    val deliveryMethod: String,
    val accountIdentifier: String,
    val relationship: String?,
)

// ---- employer ----

data class EmployerProfileDto(
    val companyName: String,
)

data class WorkerDto(
    val id: Long,
    val workerName: String,
    val workerUsername: String,
    val position: String?,
    val hourlyRate: Double,
    val currency: String,
    val advancePercent: Double,
    val active: Boolean,
)

data class PayrollConnectionDto(
    val id: Long,
    val provider: String,
    val status: String,
    val lastSyncedAt: String?,
)

data class AddWorkerRequest(
    val workerIdentifier: String,
    val hourlyRate: Double,
    val position: String?,
    val currency: String?,
    val advancePercent: Double?,
)

data class ConnectPayrollRequest(
    val provider: String,
    val externalAccountId: String?,
)

// ---- lender marketplace (whitepaper §9 Phase 3) ----
// Proposed contract for GET /api/score/offers (backend endpoint to be added). Each row is a
// lender pre-match keyed off the worker's VulmoScore.

data class LenderOfferDto(
    val id: Long,
    val lenderName: String,
    val productType: String,   // PERSONAL_LOAN | MORTGAGE | CREDIT_BUILDER | CAR_FINANCE | ...
    val minScore: Int,
    val maxAmount: Double?,
    val currency: String?,
    val indicativeApr: Double?,
    val eligible: Boolean,
    val note: String?,
)
