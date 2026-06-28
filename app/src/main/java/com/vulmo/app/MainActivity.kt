package com.vulmo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.vulmo.app.data.SessionManager
import com.vulmo.app.ui.navigation.Routes
import com.vulmo.app.ui.navigation.VulmoNavGraph
import com.vulmo.app.ui.theme.VulmoTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Returning users skip straight to the dashboard; everyone else starts at login.
        val start = if (sessionManager.hasSession()) Routes.DASHBOARD else Routes.LOGIN

        setContent {
            VulmoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    VulmoNavGraph(startDestination = start)
                }
            }
        }
    }
}
