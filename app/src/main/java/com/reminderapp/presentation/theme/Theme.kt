package com.reminderapp.presentation.theme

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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = Dark_Background,
    surface = Dark_Surface,
    onPrimary = Dark_OnPrimary,
    onSecondary = Dark_OnSecondary,
    onTertiary = Dark_OnTertiary,
    onBackground = Dark_OnBackground,
    onSurface = Dark_OnSurface,
    error = Dark_Error,
    onError = Dark_OnError,
    errorContainer = Dark_ErrorContainer,
    onErrorContainer = Dark_OnErrorContainer,
    outline = Dark_Outline,
    outlineVariant = Dark_OutlineVariant,
    surfaceVariant = Dark_SurfaceVariant,
    onSurfaceVariant = Dark_OnSurfaceVariant
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = Light_Background,
    surface = Light_Surface,
    onPrimary = Light_OnPrimary,
    onSecondary = Light_OnSecondary,
    onTertiary = Light_OnTertiary,
    onBackground = Light_OnBackground,
    onSurface = Light_OnSurface,
    error = Light_Error,
    onError = Light_OnError,
    errorContainer = Light_ErrorContainer,
    onErrorContainer = Light_OnErrorContainer,
    outline = Light_Outline,
    outlineVariant = Light_OutlineVariant,
    surfaceVariant = Light_SurfaceVariant,
    onSurfaceVariant = Light_OnSurfaceVariant
)

@Composable
fun ReminderAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}