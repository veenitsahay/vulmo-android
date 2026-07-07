package com.vulmo.app.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
fun SignupScreen(
    onRegistered: () -> Unit,
    onBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var accountType by remember { mutableStateOf("worker") }
    var agreed by remember { mutableStateOf(false) }
    val ui = viewModel.ui
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        VulmoLogo(markSize = 36.dp, textSize = 26.sp)
        Spacer(Modifier.height(20.dp))
        Text(
            "Create your account",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "It takes a minute. Next you'll verify your identity.",
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(24.dp))

        ErrorBanner(ui.error)
        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            VulmoTextField(firstName, { firstName = it }, "First name", modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            VulmoTextField(lastName, { lastName = it }, "Last name", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        VulmoTextField(email, { email = it }, "Email", keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        VulmoTextField(username, { username = it }, "Username")
        Spacer(Modifier.height(12.dp))
        VulmoTextField(password, { password = it }, "Password (min 8 chars)", isPassword = true, keyboardType = KeyboardType.Password)
        Spacer(Modifier.height(16.dp))

        Text("I am a", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        Row {
            FilterChip(
                selected = accountType == "worker",
                onClick = { accountType = "worker" },
                label = { Text("Worker") },
            )
            Spacer(Modifier.width(8.dp))
            FilterChip(
                selected = accountType == "employer",
                onClick = { accountType = "employer" },
                label = { Text("Employer") },
            )
        }
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = agreed, onCheckedChange = { agreed = it })
            Text(
                "I agree to the Terms & Privacy Policy",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            )
        }
        Spacer(Modifier.height(20.dp))

        VulmoPrimaryButton(
            text = "Create account",
            loading = ui.loading,
            onClick = {
                viewModel.register(firstName, lastName, email, username, password, accountType, agreed, onRegistered)
            },
        )
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { viewModel.loginWithGoogle(context, accountType, onRegistered) },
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
            // A new Microsoft user is created as the currently selected account type.
            onClick = { viewModel.loginWithMicrosoft(context, accountType, onRegistered) },
        )
        Spacer(Modifier.height(12.dp))
        SsoButton(
            text = "Continue with Apple",
            enabled = !ui.loading,
            onClick = { viewModel.loginWithApple(context, accountType, onRegistered) },
        )
        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Back to login")
        }
        Spacer(Modifier.height(24.dp))
    }
}
