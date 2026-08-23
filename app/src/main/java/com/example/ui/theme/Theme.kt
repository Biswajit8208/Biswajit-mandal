package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = WorkerAmber,
    onPrimary = WorkerNavy,
    primaryContainer = WorkerNavyCard,
    onPrimaryContainer = WorkerAmberLight,
    secondary = WorkerAmberLight,
    onSecondary = WorkerNavy,
    tertiary = WorkerSafetyOrange,
    background = WorkerBackgroundDark,
    onBackground = WorkerTextPrimaryDark,
    surface = WorkerSurfaceDark,
    onSurface = WorkerTextPrimaryDark,
    surfaceVariant = WorkerNavyCard,
    onSurfaceVariant = WorkerTextSecondaryDark,
    outline = WorkerBorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = WorkerAmberDark,
    onPrimary = Color.White,
    primaryContainer = WorkerAmberLight,
    onPrimaryContainer = WorkerNavy,
    secondary = WorkerNavy,
    onSecondary = Color.White,
    tertiary = WorkerSafetyOrange,
    background = WorkerBackgroundLight,
    onBackground = WorkerTextPrimary,
    surface = WorkerSurfaceLight,
    onSurface = WorkerTextPrimary,
    surfaceVariant = WorkerAmberContainer,
    onSurfaceVariant = WorkerTextSecondary,
    outline = WorkerBorder
)

@Composable
fun WorkerSinuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = MyApplicationTheme(darkTheme, dynamicColor, content)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep consistent high-contrast worker brand colors
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
