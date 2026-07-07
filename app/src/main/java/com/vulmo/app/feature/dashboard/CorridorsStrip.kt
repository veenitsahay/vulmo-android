package com.vulmo.app.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vulmo.app.data.remote.dto.CorridorDto
import com.vulmo.app.format.countryFlag
import com.vulmo.app.format.countryName
import com.vulmo.app.format.currencySymbol
import com.vulmo.app.format.deviceCountry
import com.vulmo.app.ui.theme.InkMuted

/** A live corridor chip's display fields. */
private data class CorridorChip(val flags: String, val text: String, val rate: String)

/** Shown when the API is unreachable so the strip always renders (mirrors the web fallback). */
private val FALLBACK = listOf(
    CorridorChip("🇬🇧🇵🇭", "UK → Philippines", "£1 = ₱71.60 · 0.5%"),
    CorridorChip("🇬🇧🇮🇳", "UK → India", "£1 = ₹106.40 · 0.5%"),
    CorridorChip("🇦🇪🇵🇰", "UAE → Pakistan", "AED1 = PKR75.20 · 0.5%"),
    CorridorChip("🇬🇧🇳🇬", "UK → Nigeria", "£1 = ₦2,140 · 0.5%"),
)
private val FALLBACK_SRC = listOf("GB", "GB", "AE", "GB")

private fun formatRate(c: CorridorDto): String {
    val r = "%,.2f".format(c.fxRate).trimEnd('0').trimEnd('.')
    val fee = if (c.feePercent % 1.0 == 0.0) "%.0f".format(c.feePercent) else c.feePercent.toString()
    return "${currencySymbol(c.sourceCurrency)}1 = ${currencySymbol(c.destCurrency)}$r · $fee%"
}

/**
 * A horizontal strip of live remittance corridors, originating from the user's device country
 * (falls back to all active corridors when the device country has none, or the demo/fallback
 * set when the API is unavailable). Mirrors the web home page's corridors strip.
 */
@Composable
fun CorridorsStrip(corridors: List<CorridorDto>, modifier: Modifier = Modifier) {
    val country = remember { deviceCountry() }

    val chips = remember(corridors, country) {
        val active = corridors.filter { it.active }
        val local = if (country != null) active.filter { it.sourceCountry.equals(country, true) } else emptyList()
        val chosen = if (local.isNotEmpty()) local else active
        when {
            chosen.isNotEmpty() -> chosen.take(6).map {
                CorridorChip(
                    flags = countryFlag(it.sourceCountry) + countryFlag(it.destCountry),
                    text = "${countryName(it.sourceCountry)} → ${countryName(it.destCountry)}",
                    rate = formatRate(it),
                )
            }
            // No live data — filter the static fallback by device country, else show it all.
            country != null && FALLBACK_SRC.any { it == country } ->
                FALLBACK.filterIndexed { i, _ -> FALLBACK_SRC[i] == country }
            else -> FALLBACK
        }
    }

    Column(modifier) {
        Text(
            "LIVE CORRIDORS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.secondary,
        )
        Spacer(Modifier.padding(top = 8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
        ) {
            items(chips, key = { it.text }) { chip ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    shadowElevation = 1.dp,
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Text(chip.flags, fontSize = 18.sp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                chip.text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(chip.rate, fontSize = 12.sp, color = InkMuted)
                        }
                    }
                }
            }
        }
    }
}
