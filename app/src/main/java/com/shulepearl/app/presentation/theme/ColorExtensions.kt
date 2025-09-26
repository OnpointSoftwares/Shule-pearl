package com.shulepearl.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Extended color properties for ShulePearl theme
 * These provide easy access to custom colors not covered by Material 3 ColorScheme
 */

// Story gradient brush
val storyGradientBrush = Brush.linearGradient(
    colors = listOf(
        StoryRingGradientStart,
        StoryRingGradientMiddle,
        StoryRingGradientEnd
    )
)

// Premium gradient brush
val premiumGradientBrush = Brush.linearGradient(
    colors = listOf(
        PremiumGradientStart,
        PremiumGradientEnd
    )
)

// Educational context colors
object EducationalColors {
    val academic = ShulePearlAcademic
    val creative = ShulePearlCreative
    val sports = ShulePearlSports
    val science = ShulePearlScience
}

// Interactive state colors
object InteractiveColors {
    val default = ShulePearlInteractive
    val hover = ShulePearlInteractiveHover
    val pressed = ShulePearlInteractivePressed
}

// Semantic colors with consistent naming
object SemanticColors {
    val success = ShulePearlSuccess
    val warning = ShulePearlWarning
    val error = ShulePearlError
    val info = ShulePearlInfo
}

// Border colors for different contexts
object BorderColors {
    val light = BorderLight
    val medium = BorderMedium
    val dark = BorderDark
}

// Overlay colors for different opacity levels
object OverlayColors {
    val light = OverlayLight
    val medium = OverlayMedium
    val dark = OverlayDark
}

// Extension properties for ColorScheme to access custom colors
val ColorScheme.textSecondary: Color
    @Composable get() = if (isSystemInDarkTheme()) TextSecondaryDark else TextSecondary

val ColorScheme.textTertiary: Color
    @Composable get() = if (isSystemInDarkTheme()) TextTertiaryDark else TextTertiary

val ColorScheme.textDisabled: Color
    @Composable get() = if (isSystemInDarkTheme()) TextDisabledDark else TextDisabled

val ColorScheme.borderColor: Color
    @Composable get() = if (isSystemInDarkTheme()) BorderDark else BorderLight

val ColorScheme.success: Color
    get() = ShulePearlSuccess

val ColorScheme.warning: Color
    get() = ShulePearlWarning

val ColorScheme.info: Color
    get() = ShulePearlInfo

// Helper functions for creating color variations
fun Color.withAlpha(alpha: Float): Color = this.copy(alpha = alpha)

fun Color.lighten(factor: Float): Color {
    return Color(
        red = (red + (1f - red) * factor).coerceIn(0f, 1f),
        green = (green + (1f - green) * factor).coerceIn(0f, 1f),
        blue = (blue + (1f - blue) * factor).coerceIn(0f, 1f),
        alpha = alpha
    )
}

fun Color.darken(factor: Float): Color {
    return Color(
        red = (red * (1f - factor)).coerceIn(0f, 1f),
        green = (green * (1f - factor)).coerceIn(0f, 1f),
        blue = (blue * (1f - factor)).coerceIn(0f, 1f),
        alpha = alpha
    )
}

// Predefined color combinations for common UI patterns
object ColorCombinations {
    // For cards and elevated surfaces
    val cardColors = listOf(
        ShulePearlSurface,
        ShulePearlSurfaceVariant
    )
    
    // For status indicators
    val statusColors = listOf(
        ShulePearlSuccess,
        ShulePearlWarning,
        ShulePearlError,
        ShulePearlInfo
    )
    
    // For educational categories
    val categoryColors = listOf(
        ShulePearlAcademic,
        ShulePearlCreative,
        ShulePearlSports,
        ShulePearlScience
    )
}
