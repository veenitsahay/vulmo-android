package com.vulmo.app.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vulmo.app.data.remote.dto.AddWorkerRequest
import com.vulmo.app.data.remote.dto.ConnectPayrollRequest
import com.vulmo.app.data.remote.dto.WorkerDto
import com.vulmo.app.format.money
import com.vulmo.app.format.shortDate
import com.vulmo.app.ui.components.ErrorBanner
import com.vulmo.app.ui.components.SectionCard
import com.vulmo.app.ui.components.StatusBadge
import com.vulmo.app.ui.components.VulmoDropdown
import com.vulmo.app.ui.components.VulmoPrimaryButton
import com.vulmo.app.ui.components.VulmoTextField
import com.vulmo.app.ui.theme.Green
import com.vulmo.app.ui.theme.InkMuted
import com.vulmo.app.ui.theme.Paper2

private val payrollProviders = listOf("XERO", "ADP", "SAGE", "GUSTO")

/** Emits the employer dashboard sections into a [LazyListScope]. */
fun LazyListScope.employerDashboard(vm: DashboardViewModel) {
    val ui = vm.employer
    item("org") { OrgCard(ui) }
    item("addWorker") { AddWorkerCard(ui, vm) }
    item("payroll") { ConnectPayrollCard(ui, vm) }
    item("workforce") { WorkforceCard(ui.workers) }
}

@Composable
private fun OrgCard(ui: EmployerUiState) {
    SectionCard(title = ui.profile?.companyName ?: "Your organisation") {
        val workers = "${ui.workers.size} ${if (ui.workers.size == 1) "worker" else "workers"}"
        val conns = "${ui.connections.size} payroll ${if (ui.connections.size == 1) "connection" else "connections"}"
        Text("$workers · $conns", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AddWorkerCard(ui: EmployerUiState, vm: DashboardViewModel) {
    var identifier by remember { mutableStateOf("") }
    var position by remember { mutableStateOf("") }
    var hourlyRate by remember { mutableStateOf("") }
    var advancePercent by remember { mutableStateOf("") }

    SectionCard(title = "Add a worker") {
        VulmoTextField(identifier, { identifier = it }, "Worker email or username")
        Spacer(Modifier.height(8.dp))
        VulmoTextField(position, { position = it }, "Position (optional)")
        Spacer(Modifier.height(8.dp))
        VulmoTextField(
            value = hourlyRate,
            onValueChange = { input -> hourlyRate = input.filter { it.isDigit() || it == '.' } },
            label = "Hourly rate",
            keyboardType = KeyboardType.Decimal,
        )
        Spacer(Modifier.height(8.dp))
        VulmoTextField(
            value = advancePercent,
            onValueChange = { input -> advancePercent = input.filter { it.isDigit() } },
            label = "Advance % (e.g. 70)",
            keyboardType = KeyboardType.Number,
        )
        ui.actionError?.let {
            Spacer(Modifier.height(8.dp))
            ErrorBanner(it)
        }
        ui.actionSuccess?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Green, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(12.dp))
        VulmoPrimaryButton(
            text = "Add worker",
            loading = ui.actionLoading,
            enabled = identifier.isNotBlank() && (hourlyRate.toDoubleOrNull() ?: 0.0) > 0.0,
            onClick = {
                vm.addWorker(
                    AddWorkerRequest(
                        workerIdentifier = identifier.trim(),
                        hourlyRate = hourlyRate.toDoubleOrNull() ?: 0.0,
                        position = position.trim().ifBlank { null },
                        currency = null,
                        advancePercent = advancePercent.toDoubleOrNull(),
                    ),
                ) {
                    identifier = ""
                    position = ""
                    hourlyRate = ""
                    advancePercent = ""
                }
            },
        )
    }
}

@Composable
private fun ConnectPayrollCard(ui: EmployerUiState, vm: DashboardViewModel) {
    var provider by remember { mutableStateOf(payrollProviders.first()) }

    SectionCard(title = "Payroll") {
        if (ui.connections.isEmpty()) {
            Text("No payroll connected yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            ui.connections.forEach { c ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(c.provider, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        c.lastSyncedAt?.let {
                            Text("Last synced ${shortDate(it)}", fontSize = 12.sp, color = InkMuted)
                        }
                    }
                    StatusBadge(c.status)
                }
                HorizontalDivider(color = Paper2)
            }
        }
        Spacer(Modifier.height(12.dp))
        VulmoDropdown(
            label = "Provider",
            options = payrollProviders,
            selected = provider,
            optionLabel = { it },
            onSelect = { provider = it },
        )
        Spacer(Modifier.height(12.dp))
        VulmoPrimaryButton(
            text = "Connect payroll",
            loading = ui.actionLoading,
            onClick = { vm.connectPayroll(ConnectPayrollRequest(provider, null)) {} },
        )
    }
}

@Composable
private fun WorkforceCard(workers: List<WorkerDto>) {
    SectionCard(title = "Your workforce") {
        if (workers.isEmpty()) {
            Text("No workers yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            workers.forEach { w ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${w.workerName} · @${w.workerUsername}",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            listOfNotNull(w.position, "${w.advancePercent.toInt()}% advance").joinToString(" · "),
                            fontSize = 12.sp,
                            color = InkMuted,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            money(w.hourlyRate, w.currency) + "/h",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            if (w.active) "Active" else "Inactive",
                            fontSize = 12.sp,
                            color = if (w.active) Green else InkMuted,
                        )
                    }
                }
                HorizontalDivider(color = Paper2)
            }
        }
    }
}
