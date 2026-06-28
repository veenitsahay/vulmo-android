package com.vulmo.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val VulmoLightColors = lightColorScheme(
    primary = Navy,
    onPrimary = White,
    secondary = Green,
    onSecondary = White,
    tertiary = Green,
    background = Paper,
    onBackground = Navy,
    surface = White,
    onSurface = Navy,
    surfaceVariant = Paper2,
    onSurfaceVariant = InkMuted,
    error = Danger,
    onError = White,
)

@Composable
fun VulmoTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Navy.toArgb()
            // Navy status bar -> light (white) icons.
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = VulmoLightColors,
        typography = VulmoTypography,
        content = content,
    )
}
