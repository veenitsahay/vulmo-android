package com.vulmo.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vulmo.app.feature.auth.LoginScreen
import com.vulmo.app.feature.auth.SignupScreen
import com.vulmo.app.feature.chat.ChatScreen
import com.vulmo.app.feature.dashboard.DashboardScreen
import com.vulmo.app.feature.lenders.LendersScreen
import com.vulmo.app.feature.wallet.WalletScreen

object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val DASHBOARD = "dashboard"
    const val CHAT = "chat"
    const val LENDERS = "lenders"
    const val WALLET = "wallet"
    // Coming in later phases: KYC, LINK_BANK, LINK_WALLET, REMIT
}

@Composable
fun VulmoNavGraph(startDestination: String) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoggedIn = {
                    nav.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onSignup = { nav.navigate(Routes.SIGNUP) },
            )
        }
        composable(Routes.SIGNUP) {
            // TODO(Phase 2): route a successful signup to KYC instead of straight to the dashboard.
            SignupScreen(
                onRegistered = {
                    nav.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onLoggedOut = {
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onOpenChat = { nav.navigate(Routes.CHAT) },
                onOpenLenders = { nav.navigate(Routes.LENDERS) },
                onOpenWallet = { nav.navigate(Routes.WALLET) },
            )
        }
        composable(Routes.CHAT) {
            ChatScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.LENDERS) {
            LendersScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.WALLET) {
            WalletScreen(onBack = { nav.popBackStack() })
        }
    }
}
