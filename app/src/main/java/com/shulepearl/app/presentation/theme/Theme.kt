package com.shulepearl.app.presentation.theme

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
    // Primary colors
    primary = ShulePearlPrimary,
    onPrimary = Color.White,
    primaryContainer = ShulePearlPrimaryVariant,
    onPrimaryContainer = Color.White,
    
    // Secondary colors
    secondary = ShulePearlSecondary,
    onSecondary = Color.White,
    secondaryContainer = ShulePearlSecondary.copy(alpha = 0.2f),
    onSecondaryContainer = ShulePearlSecondary,
    
    // Tertiary colors
    tertiary = ShulePearlTertiary,
    onTertiary = Color.White,
    tertiaryContainer = ShulePearlTertiary.copy(alpha = 0.2f),
    onTertiaryContainer = ShulePearlTertiary,
    
    // Background and surface
    background = ShulePearlBackgroundDark,
    onBackground = ShulePearlOnBackgroundDark,
    surface = ShulePearlSurfaceDark,
    onSurface = ShulePearlOnSurfaceDark,
    surfaceVariant = ShulePearlSurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    
    // Error colors
    error = ShulePearlError,
    onError = Color.White,
    errorContainer = ShulePearlError.copy(alpha = 0.2f),
    onErrorContainer = ShulePearlError,
    
    // Outline and other colors
    outline = BorderDark,
    outlineVariant = BorderDark.copy(alpha = 0.5f),
    scrim = Color.Black,
    inverseSurface = ShulePearlSurface,
    inverseOnSurface = ShulePearlOnSurface,
    inversePrimary = ShulePearlPrimary
)

private val LightColorScheme = lightColorScheme(
    // Primary colors
    primary = ShulePearlPrimary,
    onPrimary = Color.White,
    primaryContainer = ShulePearlPrimary.copy(alpha = 0.1f),
    onPrimaryContainer = ShulePearlPrimaryVariant,
    
    // Secondary colors
    secondary = ShulePearlSecondary,
    onSecondary = Color.White,
    secondaryContainer = ShulePearlSecondary.copy(alpha = 0.1f),
    onSecondaryContainer = ShulePearlSecondary,
    
    // Tertiary colors
    tertiary = ShulePearlTertiary,
    onTertiary = Color.White,
    tertiaryContainer = ShulePearlTertiary.copy(alpha = 0.1f),
    onTertiaryContainer = ShulePearlTertiary,
    
    // Background and surface
    background = ShulePearlBackground,
    onBackground = ShulePearlOnBackground,
    surface = ShulePearlSurface,
    onSurface = ShulePearlOnSurface,
    surfaceVariant = ShulePearlSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    
    // Error colors
    error = ShulePearlError,
    onError = Color.White,
    errorContainer = ShulePearlError.copy(alpha = 0.1f),
    onErrorContainer = ShulePearlError,
    
    // Outline and other colors
    outline = BorderLight,
    outlineVariant = BorderLight.copy(alpha = 0.5f),
    scrim = Color.Black,
    inverseSurface = ShulePearlSurfaceDark,
    inverseOnSurface = ShulePearlOnSurfaceDark,
    inversePrimary = ShulePearlSecondary
)

@Composable
fun ShulePearlTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color disabled by default for consistent branding
    dynamicColor: Boolean = false,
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
            // Modern approach using WindowInsetsController
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val insetsController = WindowCompat.getInsetsController(window, view)
            // Set status bar content to be dark on light theme, light on dark theme
            insetsController.isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
