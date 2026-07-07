package com.vulmo.app.feature.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vulmo.app.ui.components.ErrorBanner
import com.vulmo.app.ui.components.SsoButton
import com.vulmo.app.ui.components.VulmoLogo
import com.vulmo.app.ui.components.VulmoPrimaryButton
import com.vulmo.app.ui.components.VulmoTextField

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onSignup: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val ui = viewModel.ui
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        VulmoLogo()
        Spacer(Modifier.height(8.dp))
        Text(
            "Send today. Build forever.",
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(32.dp))

        ErrorBanner(ui.error)
        Spacer(Modifier.height(12.dp))

        VulmoTextField(identifier, { identifier = it }, "Email or username", keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        VulmoTextField(password, { password = it }, "Password", isPassword = true, keyboardType = KeyboardType.Password)
        Spacer(Modifier.height(20.dp))

        VulmoPrimaryButton(
            text = "Log in",
            loading = ui.loading,
            onClick = { viewModel.login(identifier, password, onLoggedIn) },
        )
        Spacer(Modifier.height(16.dp))

        // Native Google sign-in via Credential Manager. Requires an Android OAuth client
        // (package + SHA-1) registered in the Google Cloud project; until then this surfaces a
        // friendly "no credential available" error instead of signing in.
        OutlinedButton(
            onClick = { viewModel.loginWithGoogle(context, "worker", onLoggedIn) },
            enabled = !ui.loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text("Continue with Google")
        }
        Spacer(Modifier.height(12.dp))

        SsoButton(
            text = "Continue with Microsoft",
            enabled = !ui.loading,
            onClick = { viewModel.loginWithMicrosoft(context, "worker", onLoggedIn) },
        )
        Spacer(Modifier.height(12.dp))

        SsoButton(
            text = "Continue with Apple",
            enabled = !ui.loading,
            onClick = { viewModel.loginWithApple(context, "worker", onLoggedIn) },
        )
        Spacer(Modifier.height(24.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                "New to Vulmo? ",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            )
            Text(
                "Create an account",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onSignup() },
            )
        }
    }
}
