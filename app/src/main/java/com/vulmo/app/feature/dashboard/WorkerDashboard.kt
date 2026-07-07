package com.vulmo.app.feature.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vulmo.app.data.remote.dto.CreateRecipientRequest
import com.vulmo.app.data.remote.dto.RecipientDto
import com.vulmo.app.data.remote.dto.ScoreDto
import com.vulmo.app.data.remote.dto.TransferDto
import com.vulmo.app.format.money
import com.vulmo.app.format.shortDate
import com.vulmo.app.ui.components.ErrorBanner
import com.vulmo.app.ui.components.ScoreGauge
import com.vulmo.app.ui.components.SectionCard
import com.vulmo.app.ui.components.StatusBadge
import com.vulmo.app.ui.components.VulmoDropdown
import com.vulmo.app.ui.components.VulmoPrimaryButton
import com.vulmo.app.ui.components.VulmoTextField
import com.vulmo.app.ui.theme.Danger
import com.vulmo.app.ui.theme.Green
import com.vulmo.app.ui.theme.InkMuted
import com.vulmo.app.ui.theme.Paper2
import kotlinx.coroutines.delay

private val deliveryMethods = listOf("GCASH", "BKASH", "EASYPAISA", "CASH_PICKUP", "BANK")

/** Emits the worker dashboard sections into a [LazyListScope]. */
fun LazyListScope.workerDashboard(vm: DashboardViewModel) {
    val ui = vm.worker
    // Live corridors from the user's country, right at the top (mirrors the web home strip).
    if (ui.corridors.isNotEmpty()) {
        item("corridors") { CorridorsStrip(ui.corridors) }
    }
    item("balance") { BalanceCard(ui) }
    item("score") { ScoreCard(ui.score) }
    item("fx") { FxChartCard(ui) }
    item("send") { SendMoneyCard(ui, vm) }
    item("recipients") { RecipientsCard(ui, vm) }
    item("history") { TransferHistoryCard(ui.transfers) }
}

@Composable
private fun BalanceCard(ui: WorkerUiState) {
    val balance = ui.balance
    SectionCard(title = "Available to send") {
        if (balance == null) {
            Text(
                "Your employer hasn't added you yet, so there are no earnings to show. " +
                    "Once they do, your earned balance will appear here.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                money(balance.available, balance.currency),
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            balance.employerName?.let {
                Text("Earned at $it", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatTile("Hours", "%.1fh".format(balance.hoursWorked))
                StatTile("Earned", money(balance.earned, balance.currency))
                StatTile("Advance", "${balance.advancePercent.toInt()}%")
                StatTile("Sent", money(balance.alreadySent, balance.currency))
            }
            if (balance.advanceLimit > 0) {
                Spacer(Modifier.height(16.dp))
                val used = (balance.alreadySent / balance.advanceLimit).toFloat().coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { used },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = Green,
                    trackColor = Paper2,
                )
                Text(
                    "${money(balance.alreadySent, balance.currency)} of " +
                        "${money(balance.advanceLimit, balance.currency)} advance used",
                    fontSize = 12.sp,
                    color = InkMuted,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Text(label, fontSize = 12.sp, color = InkMuted)
    }
}

@Composable
private fun ScoreCard(score: ScoreDto?) {
    SectionCard(title = "Your VulmoScore") {
        if (score == null) {
            Text(
                "We're still building your VulmoScore. It grows as you get paid and send money.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                ScoreGauge(score.score, score.bandLabel)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Range 500–850 · ${score.lenderMatches} lender ${if (score.lenderMatches == 1) "match" else "matches"}",
                fontSize = 13.sp,
                color = InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            if (score.factors.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                score.factors.forEach { factor ->
                    FactorBar(factor.name, factor.value)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun FactorBar(name: String, value: Double) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
            Text("${value.toInt()}%", fontSize = 13.sp, color = InkMuted)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (value / 100.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = Green,
            trackColor = Paper2,
        )
    }
}

@Composable
private fun FxChartCard(ui: WorkerUiState) {
    val points = ui.fxPoints
    val title = if (ui.fxFrom.isNotBlank()) "FX · ${ui.fxFrom} → ${ui.fxTo} (30 days)" else "FX · last 30 days"
    SectionCard(title = title) {
        if (points.size < 2) {
            Text("No FX history available yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            val rates = points.map { it.rate }
            val min = rates.minOrNull() ?: 0.0
            val max = rates.maxOrNull() ?: 1.0
            val first = rates.first()
            val last = rates.last()
            val pct = if (first != 0.0) (last - first) / first * 100 else 0.0
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "1 ${ui.fxFrom} = ${"%.2f".format(last)} ${ui.fxTo}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "${if (pct >= 0) "▲" else "▼"} ${"%.2f".format(kotlin.math.abs(pct))}%",
                    color = if (pct >= 0) Green else Danger,
                    fontSize = 13.sp,
                )
            }
            Spacer(Modifier.height(12.dp))
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp),
            ) {
                val span = (max - min).takeIf { it > 0.0 } ?: 1.0
                val stepX = if (rates.size > 1) size.width / (rates.size - 1) else size.width
                val path = Path()
                rates.forEachIndexed { i, r ->
                    val x = stepX * i
                    val y = size.height - ((r - min) / span).toFloat() * size.height
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color = Green, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
private fun SendMoneyCard(ui: WorkerUiState, vm: DashboardViewModel) {
    var selectedRecipient by remember { mutableStateOf<RecipientDto?>(null) }
    var amountText by remember { mutableStateOf("") }
    val amount = amountText.toDoubleOrNull() ?: 0.0

    // Drop the selection if that recipient disappears after a refresh.
    LaunchedEffect(ui.recipients) {
        val current = selectedRecipient
        if (current != null && ui.recipients.none { it.id == current.id }) {
            selectedRecipient = null
        }
    }
    // Clear the amount once a transfer succeeds.
    LaunchedEffect(ui.sendSuccess) {
        if (ui.sendSuccess != null) amountText = ""
    }

    val corridor = remember(selectedRecipient, ui.corridors) {
        selectedRecipient?.let { r ->
            ui.corridors.firstOrNull { it.destCountry.equals(r.country, ignoreCase = true) }
        }
    }

    // Debounced live quote as the amount / corridor change.
    LaunchedEffect(corridor?.id, amount) {
        val c = corridor
        if (c != null && amount > 0.0) {
            delay(400)
            vm.getQuote(c.id, amount)
        } else {
            vm.clearQuote()
        }
    }

    SectionCard(title = "Send money home") {
        if (ui.recipients.isEmpty()) {
            Text("Add a recipient below to start sending.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            VulmoDropdown(
                label = "Recipient",
                options = ui.recipients,
                selected = selectedRecipient,
                optionLabel = { "${it.fullName} · ${it.country}" },
                onSelect = { selectedRecipient = it },
            )
            val selected = selectedRecipient
            if (selected != null && corridor == null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "No remittance corridor is available to ${selected.country} yet.",
                    color = Danger,
                    fontSize = 13.sp,
                )
            }
            Spacer(Modifier.height(12.dp))
            VulmoTextField(
                value = amountText,
                onValueChange = { input -> amountText = input.filter { it.isDigit() || it == '.' } },
                label = if (corridor != null) "Amount (${corridor.sourceCurrency})" else "Amount",
                keyboardType = KeyboardType.Decimal,
            )

            ui.quote?.let { quote ->
                Spacer(Modifier.height(12.dp))
                Surface(color = Paper2, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        QuoteRow("Fee (${quote.feePercent}%)", money(quote.feeAmount, quote.sourceCurrency))
                        QuoteRow("Rate", "1 ${quote.sourceCurrency} = ${quote.fxRate} ${quote.destCurrency}")
                        Spacer(Modifier.height(6.dp))
                        Text("Recipient gets", fontSize = 12.sp, color = InkMuted)
                        Text(
                            money(quote.destAmount, quote.destCurrency),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            ui.sendError?.let {
                Spacer(Modifier.height(12.dp))
                ErrorBanner(it)
            }
            ui.sendSuccess?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = Green, fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(16.dp))
            VulmoPrimaryButton(
                text = "Send transfer",
                loading = ui.sending,
                enabled = selectedRecipient != null && corridor != null && amount > 0.0,
                onClick = {
                    val r = selectedRecipient
                    val c = corridor
                    if (r != null && c != null) vm.submitTransfer(r.id, c.id, amount)
                },
            )
        }
    }
}

@Composable
private fun QuoteRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, fontSize = 13.sp, color = InkMuted)
        Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun RecipientsCard(ui: WorkerUiState, vm: DashboardViewModel) {
    var showForm by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var method by remember { mutableStateOf(deliveryMethods.first()) }
    var account by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("") }

    SectionCard(title = "Who you send to") {
        if (ui.recipients.isEmpty()) {
            Text("No recipients yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            ui.recipients.forEach { r ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                ) {
                    Text(r.fullName, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        listOfNotNull(r.country, r.deliveryMethod, r.relationship).joinToString(" · "),
                        fontSize = 12.sp,
                        color = InkMuted,
                    )
                }
                HorizontalDivider(color = Paper2)
            }
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { showForm = !showForm }) {
            Text(if (showForm) "Cancel" else "+ Add recipient")
        }

        if (showForm) {
            Spacer(Modifier.height(4.dp))
            VulmoTextField(fullName, { fullName = it }, "Full name")
            Spacer(Modifier.height(8.dp))
            VulmoTextField(country, { country = it.uppercase().take(2) }, "Country code (e.g. PH)")
            Spacer(Modifier.height(8.dp))
            VulmoDropdown(
                label = "Delivery method",
                options = deliveryMethods,
                selected = method,
                optionLabel = { it },
                onSelect = { method = it },
            )
            Spacer(Modifier.height(8.dp))
            VulmoTextField(account, { account = it }, "Account / phone / wallet ID")
            Spacer(Modifier.height(8.dp))
            VulmoTextField(relationship, { relationship = it }, "Relationship (optional)")
            ui.addRecipientError?.let {
                Spacer(Modifier.height(8.dp))
                ErrorBanner(it)
            }
            Spacer(Modifier.height(12.dp))
            VulmoPrimaryButton(
                text = "Save recipient",
                loading = ui.addingRecipient,
                enabled = fullName.isNotBlank() && country.isNotBlank() && account.isNotBlank(),
                onClick = {
                    vm.addRecipient(
                        CreateRecipientRequest(
                            fullName = fullName.trim(),
                            country = country.trim().uppercase(),
                            deliveryMethod = method,
                            accountIdentifier = account.trim(),
                            relationship = relationship.trim().ifBlank { null },
                        ),
                    ) {
                        fullName = ""
                        country = ""
                        account = ""
                        relationship = ""
                        method = deliveryMethods.first()
                        showForm = false
                    }
                },
            )
        }
    }
}

@Composable
private fun TransferHistoryCard(transfers: List<TransferDto>) {
    SectionCard(title = "Your transfers") {
        if (transfers.isEmpty()) {
            Text("No transfers yet. Send your first one above.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            transfers.forEach { t ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${t.recipientName} · ${t.route}",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "${shortDate(t.createdAt)} · ${t.deliveryMethod}",
                            fontSize = 12.sp,
                            color = InkMuted,
                        )
                    }
                    Spacer(Modifier.height(0.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            money(t.sourceAmount, t.sourceCurrency),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        StatusBadge(t.status)
                    }
                }
                HorizontalDivider(color = Paper2)
            }
        }
    }
}
