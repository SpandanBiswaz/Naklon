package com.spandan.naklon.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NaklonDarkColorScheme = darkColorScheme(
    primary = NaklonTextPrimary,
    onPrimary = NaklonBackground,
    secondary = NaklonTextMuted,
    onSecondary = NaklonBackground,
    tertiary = NaklonAccent,
    background = NaklonBackground,
    onBackground = NaklonTextPrimary,
    surface = NaklonSurface,
    onSurface = NaklonTextPrimary,
    surfaceVariant = NaklonSurfaceElevated,
    onSurfaceVariant = NaklonTextMuted,
    outline = NaklonBorder,
    outlineVariant = NaklonBorder,
    error = NaklonDanger,
    onError = NaklonTextPrimary
)

/**
 * Strict dark-slate brutalist theme.
 * Defaults to [darkTheme] = true regardless of the device's system theme so the white
 * Naklon logo and high-contrast typography always render cleanly on `#141414`.
 */
@Composable
fun NaklonTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NaklonDarkColorScheme else NaklonDarkColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = NaklonBackground.toArgb()
            window.navigationBarColor = NaklonBackground.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NaklonTypography,
        content = content
    )
}
