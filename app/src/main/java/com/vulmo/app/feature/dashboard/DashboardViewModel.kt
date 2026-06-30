package com.vulmo.app.feature.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vulmo.app.data.AuthRepository
import com.vulmo.app.data.DashboardRepository
import com.vulmo.app.data.SessionManager
import com.vulmo.app.data.SessionState
import com.vulmo.app.data.demo.DemoMode
import com.vulmo.app.data.remote.dto.AddWorkerRequest
import com.vulmo.app.data.remote.dto.BalanceDto
import com.vulmo.app.data.remote.dto.ConnectPayrollRequest
import com.vulmo.app.data.remote.dto.CorridorDto
import com.vulmo.app.data.remote.dto.CreateRecipientRequest
import com.vulmo.app.data.remote.dto.EmployerProfileDto
import com.vulmo.app.data.remote.dto.FxPointDto
import com.vulmo.app.data.remote.dto.PayrollConnectionDto
import com.vulmo.app.data.remote.dto.QuoteDto
import com.vulmo.app.data.remote.dto.RecipientDto
import com.vulmo.app.data.remote.dto.ScoreDto
import com.vulmo.app.data.remote.dto.TransferDto
import com.vulmo.app.data.remote.dto.UserDto
import com.vulmo.app.data.remote.dto.WorkerDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WorkerUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val balance: BalanceDto? = null,
    val score: ScoreDto? = null,
    val transfers: List<TransferDto> = emptyList(),
    val recipients: List<RecipientDto> = emptyList(),
    val corridors: List<CorridorDto> = emptyList(),
    val fxFrom: String = "",
    val fxTo: String = "",
    val fxPoints: List<FxPointDto> = emptyList(),
    val quote: QuoteDto? = null,
    val quoteLoading: Boolean = false,
    val sending: Boolean = false,
    val sendError: String? = null,
    val sendSuccess: String? = null,
    val addingRecipient: Boolean = false,
    val addRecipientError: String? = null,
)

data class EmployerUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val profile: EmployerProfileDto? = null,
    val workers: List<WorkerDto> = emptyList(),
    val connections: List<PayrollConnectionDto> = emptyList(),
    val actionLoading: Boolean = false,
    val actionError: String? = null,
    val actionSuccess: String? = null,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repo: DashboardRepository,
    private val auth: AuthRepository,
    private val session: SessionManager,
) : ViewModel() {

    val user: UserDto? = session.currentUser()
    val isEmployer: Boolean = user?.role.equals("EMPLOYER", ignoreCase = true)
    val sessionState: StateFlow<SessionState> = session.state

    var worker by mutableStateOf(WorkerUiState())
        private set
    var employer by mutableStateOf(EmployerUiState())
        private set

    init { load() }

    fun load() {
        if (isEmployer) loadEmployer() else loadWorker()
    }

    val demoEnabled: Boolean get() = DemoMode.enabled

    /** Debug-only: flip demo data on/off and reload. */
    fun toggleDemo() {
        DemoMode.enabled = !DemoMode.enabled
        load()
    }

    // ---------- worker ----------

    private fun loadWorker() {
        worker = worker.copy(loading = true, error = null)
        viewModelScope.launch {
            coroutineScope {
                val balanceD = async { repo.balance() }
                val scoreD = async { repo.score() }
                val transfersD = async { repo.transfers() }
                val recipientsD = async { repo.recipients() }
                val corridorsD = async { repo.corridors() }

                val balance = balanceD.await()
                val score = scoreD.await()
                val transfers = transfersD.await()
                val recipients = recipientsD.await()
                val corridors = corridorsD.await()

                // Only treat it as a hard error if everything failed (e.g. no network). A worker
                // with no employer simply has no balance yet — that's an onboarding state, not an
                // error, so individual failures degrade gracefully.
                val allFailed = listOf(balance, score, transfers, recipients, corridors).all { it.isFailure }
                val activeCorridors = corridors.getOrNull().orEmpty().filter { it.active }
                worker = worker.copy(
                    loading = false,
                    error = if (allFailed) balance.exceptionOrNull()?.message ?: "Couldn't load your dashboard." else null,
                    balance = balance.getOrNull(),
                    score = score.getOrNull(),
                    transfers = transfers.getOrNull().orEmpty(),
                    recipients = recipients.getOrNull().orEmpty(),
                    corridors = activeCorridors,
                )
                loadFx(activeCorridors)
            }
        }
    }

    /** FX history for a representative corridor (the first active one, else GBP→INR). */
    private fun loadFx(corridors: List<CorridorDto>) {
        val corridor = corridors.firstOrNull()
        val from = corridor?.sourceCurrency ?: "GBP"
        val to = corridor?.destCurrency ?: "INR"
        viewModelScope.launch {
            repo.fxHistory(from, to, 30).onSuccess {
                worker = worker.copy(fxFrom = it.from, fxTo = it.to, fxPoints = it.points)
            }
        }
    }

    fun clearQuote() {
        if (worker.quote != null || worker.quoteLoading) {
            worker = worker.copy(quote = null, quoteLoading = false)
        }
    }

    fun getQuote(corridorId: Long, sourceAmount: Double) {
        if (sourceAmount <= 0.0) {
            clearQuote()
            return
        }
        worker = worker.copy(quoteLoading = true)
        viewModelScope.launch {
            repo.quote(corridorId, sourceAmount)
                .onSuccess { worker = worker.copy(quote = it, quoteLoading = false) }
                .onFailure { worker = worker.copy(quote = null, quoteLoading = false) }
        }
    }

    fun submitTransfer(recipientId: Long, corridorId: Long, sourceAmount: Double) {
        worker = worker.copy(sending = true, sendError = null, sendSuccess = null)
        viewModelScope.launch {
            repo.createTransfer(recipientId, corridorId, sourceAmount)
                .onSuccess { transfer ->
                    worker = worker.copy(
                        sending = false,
                        sendSuccess = "Transfer sent to ${transfer.recipientName}.",
                        quote = null,
                    )
                    refreshBalanceAndTransfers()
                }
                .onFailure { worker = worker.copy(sending = false, sendError = it.message) }
        }
    }

    private fun refreshBalanceAndTransfers() {
        viewModelScope.launch {
            val balance = repo.balance()
            val transfers = repo.transfers()
            worker = worker.copy(
                balance = balance.getOrNull() ?: worker.balance,
                transfers = transfers.getOrNull() ?: worker.transfers,
            )
        }
    }

    fun dismissSendStatus() {
        worker = worker.copy(sendError = null, sendSuccess = null)
    }

    fun addRecipient(req: CreateRecipientRequest, onAdded: () -> Unit) {
        worker = worker.copy(addingRecipient = true, addRecipientError = null)
        viewModelScope.launch {
            repo.createRecipient(req)
                .onSuccess { created ->
                    val refreshed = repo.recipients()
                    worker = worker.copy(
                        addingRecipient = false,
                        recipients = refreshed.getOrNull() ?: (worker.recipients + created),
                    )
                    onAdded()
                }
                .onFailure { worker = worker.copy(addingRecipient = false, addRecipientError = it.message) }
        }
    }

    // ---------- employer ----------

    private fun loadEmployer() {
        employer = employer.copy(loading = true, error = null)
        viewModelScope.launch {
            coroutineScope {
                val profileD = async { repo.employerProfile() }
                val workersD = async { repo.employerWorkers() }
                val connectionsD = async { repo.payrollConnections() }

                val profile = profileD.await()
                val workers = workersD.await()
                val connections = connectionsD.await()

                val allFailed = profile.isFailure && workers.isFailure && connections.isFailure
                employer = employer.copy(
                    loading = false,
                    error = if (allFailed) profile.exceptionOrNull()?.message ?: "Couldn't load your dashboard." else null,
                    profile = profile.getOrNull(),
                    workers = workers.getOrNull().orEmpty(),
                    connections = connections.getOrNull().orEmpty(),
                )
            }
        }
    }

    fun dismissEmployerStatus() {
        employer = employer.copy(actionError = null, actionSuccess = null)
    }

    fun addWorker(req: AddWorkerRequest, onDone: () -> Unit) {
        employer = employer.copy(actionLoading = true, actionError = null, actionSuccess = null)
        viewModelScope.launch {
            repo.addWorker(req)
                .onSuccess { created ->
                    val refreshed = repo.employerWorkers()
                    employer = employer.copy(
                        actionLoading = false,
                        actionSuccess = "Added ${created.workerName}.",
                        workers = refreshed.getOrNull() ?: (employer.workers + created),
                    )
                    onDone()
                }
                .onFailure { employer = employer.copy(actionLoading = false, actionError = it.message) }
        }
    }

    fun connectPayroll(req: ConnectPayrollRequest, onDone: () -> Unit) {
        employer = employer.copy(actionLoading = true, actionError = null, actionSuccess = null)
        viewModelScope.launch {
            repo.connectPayroll(req)
                .onSuccess { created ->
                    val refreshed = repo.payrollConnections()
                    employer = employer.copy(
                        actionLoading = false,
                        actionSuccess = "Connected ${created.provider}.",
                        connections = refreshed.getOrNull() ?: (employer.connections + created),
                    )
                    onDone()
                }
                .onFailure { employer = employer.copy(actionLoading = false, actionError = it.message) }
        }
    }

    // ---------- session ----------

    /** Clears the session (after a best-effort server revoke). The screen observes
     *  [sessionState] and navigates back to login when it flips to Unauthenticated. */
    fun logout() {
        viewModelScope.launch { auth.logout() }
    }
}
