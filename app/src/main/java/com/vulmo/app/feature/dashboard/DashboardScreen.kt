package com.vulmo.app.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.vulmo.app.BuildConfig
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vulmo.app.data.SessionState
import com.vulmo.app.ui.components.ErrorBanner
import com.vulmo.app.ui.components.VulmoPrimaryButton

@Composable
fun DashboardScreen(
    onLoggedOut: () -> Unit,
    onOpenChat: () -> Unit = {},
    onOpenLenders: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val user = viewModel.user
    val sessionState by viewModel.sessionState.collectAsState()

    // A failed mid-session refresh (or an explicit logout) clears the session — bounce to login.
    LaunchedEffect(sessionState) {
        if (sessionState is SessionState.Unauthenticated) onLoggedOut()
    }

    // Read the role's UI state here in the composable body (not inside the LazyListScope lambda,
    // which isn't a composable scope) so state changes recompose the list. Each state object is
    // replaced wholesale on update, so this single read observes every field.
    val loading = if (viewModel.isEmployer) viewModel.employer.loading else viewModel.worker.loading
    val error = if (viewModel.isEmployer) viewModel.employer.error else viewModel.worker.error

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item("header") {
            Column {
                Text(
                    "Welcome back,",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                )
                Text(
                    user?.firstName ?: "there",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "@${user?.username ?: ""} · ${user?.role ?: ""}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (BuildConfig.DEBUG) {
                    TextButton(
                        onClick = { viewModel.toggleDemo() },
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text(if (viewModel.demoEnabled) "● Demo data: ON" else "○ Demo data: OFF")
                    }
                }
            }
        }

        item("actions") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!viewModel.isEmployer) {
                    QuickAction("Wallet", Modifier.weight(1f), onOpenWallet)
                    QuickAction("Lenders", Modifier.weight(1f), onOpenLenders)
                }
                QuickAction("Ask Vulmo", Modifier.weight(1f), onOpenChat)
            }
        }

        when {
            loading -> item("loading") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> item("error") {
                Column {
                    ErrorBanner(error)
                    Spacer(Modifier.height(12.dp))
                    VulmoPrimaryButton(text = "Retry", onClick = { viewModel.load() })
                }
            }

            viewModel.isEmployer -> employerDashboard(viewModel)
            else -> workerDashboard(viewModel)
        }

        item("logout") {
            OutlinedButton(
                onClick = { viewModel.logout() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text("Log out")
            }
        }
    }
}

@Composable
private fun QuickAction(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(46.dp)) {
        Text(label, maxLines = 1)
    }
}
