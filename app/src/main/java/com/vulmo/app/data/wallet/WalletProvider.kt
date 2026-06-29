package com.vulmo.app.data.wallet

import javax.inject.Inject
import javax.inject.Singleton

data class WalletBalance(
    val fiat: Double,
    val currency: String,
    val cryptoLinked: Boolean,
)

/**
 * Seam for the future Vulmo Wallet — a single balance that can hold/transfer fiat or crypto and
 * act as a payment method. Holding or moving funds is regulated (e-money / VASP), and the Vulmo
 * whitepaper is explicit that money moves through *licensed partners*, not Vulmo's own rails. So
 * the live adapter drops in behind this interface once a partner + keys exist; until then
 * [ComingSoonWalletProvider] reports the wallet as not live and the UI shows a preview.
 */
interface WalletProvider {
    val isLive: Boolean
    suspend fun balance(): Result<WalletBalance>
    suspend fun linkCryptoWallet(): Result<Unit>
}

@Singleton
class ComingSoonWalletProvider @Inject constructor() : WalletProvider {
    override val isLive: Boolean = false

    override suspend fun balance(): Result<WalletBalance> =
        Result.failure(IllegalStateException("Wallet not available yet."))

    override suspend fun linkCryptoWallet(): Result<Unit> =
        Result.failure(
            IllegalStateException(
                "Crypto wallet linking is coming soon — it needs a non-custodial WalletConnect integration.",
            ),
        )
}
