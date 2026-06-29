package com.vulmo.app.feature.lenders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vulmo.app.data.remote.dto.LenderOfferDto
import com.vulmo.app.data.remote.dto.ScoreDto
import com.vulmo.app.format.money
import com.vulmo.app.ui.components.SectionCard
import com.vulmo.app.ui.theme.Green
import com.vulmo.app.ui.theme.InkMuted

@Composable
fun LendersScreen(
    onBack: () -> Unit,
    viewModel: LendersViewModel = hiltViewModel(),
) {
    val ui = viewModel.ui
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("← Back") }
                Spacer(Modifier.width(8.dp))
                Text(
                    "Lenders for you",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        if (ui.loading) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }
            }
        } else {
            // No scary error banner here — the cards below communicate "no score yet" /
            // "matching coming soon" gracefully on their own.
            item { ScoreSummary(ui.score) }
            if (ui.offers.isNotEmpty()) {
                items(ui.offers.size) { index -> OfferCard(ui.offers[index]) }
            } else {
                item { ComingSoonCard(ui.offersAvailable) }
            }
            ui.score?.let { score ->
                if (score.factors.isNotEmpty()) item { ImproveCard(score) }
            }
        }
    }
}

@Composable
private fun ScoreSummary(score: ScoreDto?) {
    SectionCard(title = "Your standing") {
        if (score == null) {
            Text("We couldn't load your VulmoScore.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Text(
                "${score.score} · ${score.bandLabel}",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                "${score.lenderMatches} lender ${if (score.lenderMatches == 1) "match" else "matches"} unlocked",
                color = InkMuted,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun OfferCard(offer: LenderOfferDto) {
    SectionCard(title = offer.lenderName) {
        Text(prettyProduct(offer.productType), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(6.dp))
        offer.indicativeApr?.let {
            Text("Indicative APR ${"%.1f".format(it)}%", fontSize = 13.sp, color = InkMuted)
        }
        if (offer.maxAmount != null && offer.currency != null) {
            Text("Up to ${money(offer.maxAmount, offer.currency)}", fontSize = 13.sp, color = InkMuted)
        }
        offer.note?.let {
            Text(it, fontSize = 13.sp, color = InkMuted, modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.height(8.dp))
        if (offer.eligible) {
            Text("You likely qualify", color = Green, fontWeight = FontWeight.Medium, fontSize = 13.sp)
        } else {
            Text("Score ${offer.minScore}+ needed", color = InkMuted, fontWeight = FontWeight.Medium, fontSize = 13.sp)
        }
    }
}

@Composable
private fun ComingSoonCard(available: Boolean) {
    SectionCard(title = "Lender matching") {
        Text(
            if (available) {
                "No lender matches yet — keep building your VulmoScore and matches will appear here."
            } else {
                "Lender matching is coming soon. As your VulmoScore grows, we'll match you with " +
                    "lenders likely to offer a personal loan, car finance, or a mortgage — on your own merit."
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ImproveCard(score: ScoreDto) {
    SectionCard(title = "How to improve your score") {
        score.factors.sortedBy { it.value }.take(3).forEach { factor ->
            Text(
                "• Improve ${factor.name} (currently ${factor.value.toInt()}%)",
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical = 2.dp),
            )
        }
    }
}

private fun prettyProduct(type: String): String =
    type.split("_").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar { it.uppercase() }
    }
