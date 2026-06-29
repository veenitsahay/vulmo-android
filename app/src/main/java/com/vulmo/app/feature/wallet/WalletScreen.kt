package com.vulmo.app.feature.wallet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vulmo.app.format.money
import com.vulmo.app.ui.components.SectionCard
import com.vulmo.app.ui.components.VulmoPrimaryButton
import com.vulmo.app.ui.theme.BabyBlue
import com.vulmo.app.ui.theme.InkMuted

@Composable
fun WalletScreen(
    onBack: () -> Unit,
    viewModel: WalletViewModel = hiltViewModel(),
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
                    "Vulmo Wallet",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        if (!ui.live) {
            item { InfoBanner("Preview — one balance to hold, send, and pay with fiat or crypto.") }
        }
        ui.message?.let { message ->
            item { DismissibleBanner(message) { viewModel.dismissMessage() } }
        }
        item { BalanceCard(ui) }
        item { ActionsCard(viewModel) }
        item { CryptoCard(ui, viewModel) }
        item { NoteCard() }
    }
}

@Composable
private fun BalanceCard(ui: WalletUiState) {
    SectionCard(title = "Wallet balance") {
        Text(
            money(0.0, ui.earnedCurrency),
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )
        ui.earnedAvailable?.let {
            Text(
                "Fundable from earnings: ${money(it, ui.earnedCurrency)}",
                color = InkMuted,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun ActionsCard(viewModel: WalletViewModel) {
    SectionCard(title = "Pay & transfer") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WalletAction("Top up", Modifier.weight(1f)) { viewModel.comingSoon("Top up from earnings") }
            WalletAction("Send", Modifier.weight(1f)) { viewModel.comingSoon("Wallet send") }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WalletAction("Receive", Modifier.weight(1f)) { viewModel.comingSoon("Wallet receive") }
            WalletAction("Pay", Modifier.weight(1f)) { viewModel.comingSoon("Pay (QR / UPI)") }
        }
    }
}

@Composable
private fun CryptoCard(ui: WalletUiState, viewModel: WalletViewModel) {
    SectionCard(title = "Crypto wallet") {
        Text(
            if (ui.cryptoLinked) {
                "Your non-custodial wallet is linked."
            } else {
                "Link a non-custodial wallet (WalletConnect) to view balances and, later, send stablecoins home."
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        VulmoPrimaryButton(
            text = if (ui.cryptoLinked) "Linked" else "Link crypto wallet",
            enabled = !ui.cryptoLinked,
            onClick = { viewModel.linkCrypto() },
        )
    }
}

@Composable
private fun NoteCard() {
    SectionCard(title = "Why preview?") {
        Text(
            "Holding or moving money is regulated. In line with the Vulmo whitepaper, the wallet will " +
                "move funds only through licensed e-money and crypto partners — the screens and provider " +
                "seam are ready; the live rails switch on once a partner is in place.",
            color = InkMuted,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun WalletAction(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(46.dp)) {
        Text(label, maxLines = 1)
    }
}

@Composable
private fun InfoBanner(text: String) {
    Surface(
        color = BabyBlue.copy(alpha = 0.25f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text,
            modifier = Modifier.padding(14.dp),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun DismissibleBanner(message: String, onDismiss: () -> Unit) {
    Surface(
        color = BabyBlue.copy(alpha = 0.25f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                message,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, top = 12.dp, bottom = 12.dp),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 13.sp,
            )
            TextButton(onClick = onDismiss) { Text("Dismiss") }
        }
    }
}
