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

/** The device's ISO-3166 alpha-2 region (e.g. "GB"), or null if unknown. Used to
 *  originate the live-corridor strip from the user's country. */
fun deviceCountry(): String? =
    Locale.getDefault().country.takeIf { it.length == 2 }?.uppercase()

/** Turns an ISO-3166 alpha-2 code into its flag emoji (e.g. "GB" -> 🇬🇧). */
fun countryFlag(cc: String?): String {
    if (cc == null || cc.length != 2) return "🏳️"
    val base = 0x1F1E6
    val up = cc.uppercase()
    return String(Character.toChars(base + up[0].code - 'A'.code)) +
        String(Character.toChars(base + up[1].code - 'A'.code))
}

private val COUNTRY_NAME = mapOf(
    "GB" to "UK", "US" to "USA", "PH" to "Philippines", "IN" to "India", "PK" to "Pakistan",
    "NG" to "Nigeria", "AU" to "Australia", "VN" to "Vietnam", "BD" to "Bangladesh",
    "CA" to "Canada", "AE" to "UAE", "FR" to "France", "DE" to "Germany",
)

fun countryName(cc: String): String = COUNTRY_NAME[cc.uppercase()] ?: cc

private val CCY_SYMBOL = mapOf(
    "GBP" to "£", "USD" to "$", "EUR" to "€", "INR" to "₹", "PHP" to "₱", "PKR" to "PKR ",
    "NGN" to "₦", "AUD" to "A$", "VND" to "₫", "BDT" to "৳", "CAD" to "C$", "AED" to "AED ",
)

fun currencySymbol(code: String): String = CCY_SYMBOL[code.uppercase()] ?: "$code "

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
