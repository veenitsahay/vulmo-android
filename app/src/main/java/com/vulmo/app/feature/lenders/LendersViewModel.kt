package com.vulmo.app.feature.lenders

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vulmo.app.data.DashboardRepository
import com.vulmo.app.data.remote.dto.LenderOfferDto
import com.vulmo.app.data.remote.dto.ScoreDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LendersUiState(
    val loading: Boolean = true,
    val score: ScoreDto? = null,
    val offers: List<LenderOfferDto> = emptyList(),
    val offersAvailable: Boolean = true, // false when the backend endpoint isn't live yet
    val error: String? = null,
)

@HiltViewModel
class LendersViewModel @Inject constructor(
    private val repo: DashboardRepository,
) : ViewModel() {

    var ui by mutableStateOf(LendersUiState())
        private set

    init { load() }

    fun load() {
        ui = ui.copy(loading = true, error = null)
        viewModelScope.launch {
            coroutineScope {
                val scoreD = async { repo.score() }
                val offersD = async { repo.scoreOffers() }
                val score = scoreD.await()
                val offers = offersD.await()
                ui = ui.copy(
                    loading = false,
                    score = score.getOrNull(),
                    offers = offers.getOrNull().orEmpty(),
                    offersAvailable = offers.isSuccess,
                    error = if (score.isFailure && offers.isFailure) score.exceptionOrNull()?.message else null,
                )
            }
        }
    }
}
