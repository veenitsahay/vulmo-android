package com.vulmo.app.feature.wallet

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vulmo.app.data.DashboardRepository
import com.vulmo.app.data.wallet.WalletProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WalletUiState(
    val loading: Boolean = true,
    val live: Boolean = false,
    val earnedAvailable: Double? = null,
    val earnedCurrency: String = "GBP",
    val cryptoLinked: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val dashboardRepo: DashboardRepository,
    private val wallet: WalletProvider,
) : ViewModel() {

    var ui by mutableStateOf(WalletUiState())
        private set

    init { load() }

    fun load() {
        viewModelScope.launch {
            val balance = dashboardRepo.balance().getOrNull()
            ui = ui.copy(
                loading = false,
                live = wallet.isLive,
                earnedAvailable = balance?.available,
                earnedCurrency = balance?.currency ?: "GBP",
            )
        }
    }

    fun comingSoon(feature: String) {
        ui = ui.copy(
            message = "$feature is coming soon. The Vulmo Wallet will move money only through " +
                "licensed e-money and crypto partners before it can hold or transfer funds.",
        )
    }

    fun linkCrypto() {
        viewModelScope.launch {
            wallet.linkCryptoWallet()
                .onSuccess { ui = ui.copy(cryptoLinked = true, message = null) }
                .onFailure { ui = ui.copy(message = it.message) }
        }
    }

    fun dismissMessage() {
        ui = ui.copy(message = null)
    }
}
