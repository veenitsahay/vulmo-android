package com.vulmo.app.format

import java.text.NumberFormat
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

private val dateOut: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())

/** Formats [amount] as currency for the given ISO-4217 [currencyCode], falling back gracefully. */
fun money(amount: Double, currencyCode: String): String =
    try {
        NumberFormat.getCurrencyInstance().apply {
            currency = Currency.getInstance(currencyCode)
        }.format(amount)
    } catch (e: Exception) {
        "%,.2f %s".format(amount, currencyCode)
    }

/** Renders an ISO-8601 timestamp (offset or instant) as e.g. "5 Jun 2026". */
fun shortDate(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return try {
        OffsetDateTime.parse(iso).format(dateOut)
    } catch (e: Exception) {
        try {
            Instant.parse(iso).atZone(ZoneId.systemDefault()).format(dateOut)
        } catch (e2: Exception) {
            iso.take(10)
        }
    }
}
