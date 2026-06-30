package com.vulmo.app.data.demo

import com.vulmo.app.data.remote.dto.BalanceDto
import com.vulmo.app.data.remote.dto.CorridorDto
import com.vulmo.app.data.remote.dto.EmployerProfileDto
import com.vulmo.app.data.remote.dto.FxHistoryResponse
import com.vulmo.app.data.remote.dto.FxPointDto
import com.vulmo.app.data.remote.dto.LenderOfferDto
import com.vulmo.app.data.remote.dto.PayrollConnectionDto
import com.vulmo.app.data.remote.dto.QuoteDto
import com.vulmo.app.data.remote.dto.RecipientDto
import com.vulmo.app.data.remote.dto.ScoreDto
import com.vulmo.app.data.remote.dto.ScoreFactorDto
import com.vulmo.app.data.remote.dto.TransferDto
import com.vulmo.app.data.remote.dto.WorkerDto
import java.time.LocalDate
import java.time.OffsetDateTime
import kotlin.math.sin
import kotlin.random.Random

/** Realistic sample data used when [DemoMode] is on, so the screens demo well without a backend. */
object DemoData {

    val balance = BalanceDto(
        currency = "GBP",
        hoursWorked = 37.5,
        earned = 462.50,
        advancePercent = 70.0,
        advanceLimit = 323.75,
        alreadySent = 120.0,
        available = 203.75,
        payday = "2026-07-05",
        employerName = "Greenfield Logistics",
    )

    val score = ScoreDto(
        score = 658,
        band = "GOOD",
        bandLabel = "Good standing",
        lenderMatches = 3,
        factors = listOf(
            ScoreFactorDto("Income stability", 82.0),
            ScoreFactorDto("Transfer consistency", 74.0),
            ScoreFactorDto("Corridor stability", 69.0),
            ScoreFactorDto("Zero reversals", 95.0),
            ScoreFactorDto("Work history", 71.0),
        ),
        updatedAt = OffsetDateTime.now().toString(),
    )

    val corridors = listOf(
        CorridorDto(1, "GB", "PH", "GBP", "PHP", 71.20, 0.5, true),
        CorridorDto(2, "GB", "IN", "GBP", "INR", 105.40, 0.5, true),
        CorridorDto(3, "GB", "NG", "GBP", "NGN", 1850.0, 0.7, true),
        CorridorDto(4, "GB", "PK", "GBP", "PKR", 355.0, 0.6, true),
    )

    val recipients = listOf(
        RecipientDto(1, "Maria Santos", "PH", "GCASH", "+63 917 555 0142", "Mother"),
        RecipientDto(2, "Arjun Patel", "IN", "BANK", "HDFC ****8821", "Brother"),
        RecipientDto(3, "Chidi Okafor", "NG", "BANK", "GTB ****4490", "Cousin"),
    )

    val transfers = listOf(
        TransferDto(101, "VToWPH231", 1, "Maria Santos", "GB→PH", 80.0, 0.40, 0.5, 71.2, 5663.2, "GBP", "PHP", "GCASH", "DELIVERED", true, daysAgo(2), daysAgo(2)),
        TransferDto(102, "VToWIN228", 2, "Arjun Patel", "GB→IN", 120.0, 0.60, 0.5, 105.4, 12583.8, "GBP", "INR", "BANK", "PROCESSING", false, daysAgo(0), null),
        TransferDto(103, "VToWNG221", 3, "Chidi Okafor", "GB→NG", 60.0, 0.42, 0.7, 1850.0, 110223.0, "GBP", "NGN", "BANK", "PENDING", false, daysAgo(0), null),
        TransferDto(104, "VToWPH210", 1, "Maria Santos", "GB→PH", 100.0, 0.50, 0.5, 70.9, 7045.5, "GBP", "PHP", "GCASH", "DELIVERED", true, daysAgo(9), daysAgo(9)),
    )

    val offers = listOf(
        LenderOfferDto(1, "Oakswift Personal Loans", "PERSONAL_LOAN", 600, 5000.0, "GBP", 12.9, true, "Pre-approved up to £5,000"),
        LenderOfferDto(2, "Brightside Car Finance", "CAR_FINANCE", 640, 15000.0, "GBP", 9.4, true, null),
        LenderOfferDto(3, "CreditLift Builder Card", "CREDIT_BUILDER", 500, 1200.0, "GBP", 24.9, true, "Build history with small limits"),
        LenderOfferDto(4, "Harbour Mortgages", "MORTGAGE", 720, 250000.0, "GBP", 5.2, false, "A little more history unlocks this"),
    )

    val employerProfile = EmployerProfileDto("Greenfield Logistics")

    val workers = listOf(
        WorkerDto(1, "Maria Santos", "maria.s", "Warehouse operative", 12.5, "GBP", 70.0, true),
        WorkerDto(2, "Tomasz Kowalski", "tomasz.k", "Driver", 14.0, "GBP", 60.0, true),
        WorkerDto(3, "Aisha Bello", "aisha.b", "Team lead", 16.75, "GBP", 80.0, true),
    )

    val payroll = listOf(
        PayrollConnectionDto(1, "XERO", "CONNECTED", daysAgo(1)),
        PayrollConnectionDto(2, "ADP", "SYNCING", null),
    )

    /** A smooth-ish 30-day FX series centred on the corridor's rate. */
    fun fxHistory(from: String, to: String): FxHistoryResponse {
        val base = corridors.firstOrNull { it.sourceCurrency == from && it.destCurrency == to }?.fxRate ?: 71.0
        val today = LocalDate.now()
        val points = (29 downTo 0).map { i ->
            val day = today.minusDays(i.toLong())
            val wobble = sin(i / 4.0) * (base * 0.012) + Random(i).nextDouble(-base * 0.004, base * 0.004)
            FxPointDto(day.toString(), base + wobble)
        }
        return FxHistoryResponse(from, to, points)
    }

    fun quote(corridorId: Long, amount: Double): QuoteDto {
        val c = corridors.firstOrNull { it.id == corridorId } ?: corridors.first()
        val fee = amount * c.feePercent / 100.0
        return QuoteDto(c.id, amount, fee, c.feePercent, c.fxRate, (amount - fee) * c.fxRate, c.sourceCurrency, c.destCurrency)
    }

    fun createdTransfer(recipientId: Long, corridorId: Long, amount: Double): TransferDto {
        val c = corridors.firstOrNull { it.id == corridorId } ?: corridors.first()
        val r = recipients.firstOrNull { it.id == recipientId }
        val fee = amount * c.feePercent / 100.0
        return TransferDto(
            id = Random.nextLong(1000, 9999),
            reference = "VToW" + Random.nextInt(100, 999),
            recipientId = recipientId,
            recipientName = r?.fullName ?: "Recipient",
            route = "${c.sourceCountry}→${c.destCountry}",
            sourceAmount = amount,
            feeAmount = fee,
            feePercent = c.feePercent,
            fxRate = c.fxRate,
            destAmount = (amount - fee) * c.fxRate,
            sourceCurrency = c.sourceCurrency,
            destCurrency = c.destCurrency,
            deliveryMethod = r?.deliveryMethod ?: "BANK",
            status = "PROCESSING",
            settled = false,
            createdAt = OffsetDateTime.now().toString(),
            deliveredAt = null,
        )
    }

    private fun daysAgo(n: Int): String = OffsetDateTime.now().minusDays(n.toLong()).toString()
}
