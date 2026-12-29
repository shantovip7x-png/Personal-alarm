package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Light & Dark M3 ColorSchemes aligned with the requested Color Matrix tokens.
 * Dynamic color is intentionally kept off so the botanical emerald/amber Color Matrix
 * brand identity remains consistent across every Android device and OEM skin.
 */
private val LightColorScheme: ColorScheme = lightColorScheme(
    primary = AppColors.LightPrimary,
    onPrimary = AppColors.LightOnPrimary,
    primaryContainer = AppColors.LightPrimaryContainer,
    onPrimaryContainer = AppColors.LightOnPrimaryContainer,
    secondary = AppColors.LightSecondary,
    onSecondary = AppColors.LightOnSecondary,
    secondaryContainer = AppColors.LightSecondaryContainer,
    onSecondaryContainer = AppColors.LightOnSecondaryContainer,
    tertiary = AppColors.LightTertiary,
    onTertiary = AppColors.LightOnTertiary,
    tertiaryContainer = AppColors.LightTertiaryContainer,
    onTertiaryContainer = AppColors.LightOnTertiaryContainer,
    background = AppColors.LightBackground,
    onBackground = AppColors.LightOnBackground,
    surface = AppColors.LightSurface,
    onSurface = AppColors.LightOnSurface,
    surfaceVariant = AppColors.LightSurfaceVariant,
    onSurfaceVariant = AppColors.LightOnSurfaceVariant,
    surfaceContainerLowest = AppColors.LightSurface,
    surfaceContainerLow = AppColors.LightSurfaceContainerLow,
    surfaceContainer = AppColors.LightSurfaceContainer,
    surfaceContainerHigh = AppColors.LightSurfaceContainerHigh,
    surfaceContainerHighest = AppColors.LightSurfaceContainerHighest,
    outline = AppColors.LightOutline,
    outlineVariant = AppColors.LightOutlineVariant,
    error = AppColors.LightError,
    onError = AppColors.LightOnError,
    errorContainer = AppColors.LightErrorContainer,
    onErrorContainer = AppColors.LightOnErrorContainer
)

private val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = AppColors.DarkPrimary,
    onPrimary = AppColors.DarkOnPrimary,
    primaryContainer = AppColors.DarkPrimaryContainer,
    onPrimaryContainer = AppColors.DarkOnPrimaryContainer,
    secondary = AppColors.DarkSecondary,
    onSecondary = AppColors.DarkOnSecondary,
    secondaryContainer = AppColors.DarkSecondaryContainer,
    onSecondaryContainer = AppColors.DarkOnSecondaryContainer,
    tertiary = AppColors.DarkTertiary,
    onTertiary = AppColors.DarkOnTertiary,
    tertiaryContainer = AppColors.DarkTertiaryContainer,
    onTertiaryContainer = AppColors.DarkOnTertiaryContainer,
    background = AppColors.DarkBackground,
    onBackground = AppColors.DarkOnBackground,
    surface = AppColors.DarkSurface,
    onSurface = AppColors.DarkOnSurface,
    surfaceVariant = AppColors.DarkSurfaceVariant,
    onSurfaceVariant = AppColors.DarkOnSurfaceVariant,
    surfaceContainerLowest = AppColors.DarkBackground,
    surfaceContainerLow = AppColors.DarkSurfaceContainerLow,
    surfaceContainer = AppColors.DarkSurfaceContainer,
    surfaceContainerHigh = AppColors.DarkSurfaceContainerHigh,
    surfaceContainerHighest = AppColors.DarkSurfaceContainerHighest,
    outline = AppColors.DarkOutline,
    outlineVariant = AppColors.DarkOutlineVariant,
    error = AppColors.DarkError,
    onError = AppColors.DarkOnError,
    errorContainer = AppColors.DarkErrorContainer,
    onErrorContainer = AppColors.DarkOnErrorContainer
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Immutable
data class ReminderStatusColors(
    val success: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color
)

val LocalReminderStatusColors = staticCompositionLocalOf {
    ReminderStatusColors(
        success = AppColors.LightSuccess,
        warning = AppColors.LightSecondary,
        warningContainer = AppColors.LightSecondaryContainer,
        onWarningContainer = AppColors.LightOnSecondaryContainer
    )
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Composable
fun DailyReminderTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) {
        ReminderStatusColors(
            success = AppColors.DarkSuccess,
            warning = AppColors.DarkSecondary,
            warningContainer = AppColors.DarkSecondaryContainer,
            onWarningContainer = AppColors.DarkOnSecondaryContainer
        )
    } else {
        ReminderStatusColors(
            success = AppColors.LightSuccess,
            warning = AppColors.LightSecondary,
            warningContainer = AppColors.LightSecondaryContainer,
            onWarningContainer = AppColors.LightOnSecondaryContainer
        )
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalReminderStatusColors provides statusColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
