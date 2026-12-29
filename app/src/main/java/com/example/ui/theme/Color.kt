package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix

/**
 * Centralized Color Matrix design token system for Daily Reminder (দৈনিক রিমাইন্ডার).
 * All UI colors, routine accents, and tonal surfaces derive from these tokens to preserve
 * strict WCAG AA contrast across light and dark modes.
 */
object AppColors {
    // Light theme matrix tokens (exact specification)
    val LightPrimary = Color(0xFF0B6E4F)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFFC8F0DF)
    val LightOnPrimaryContainer = Color(0xFF002116)

    val LightSecondary = Color(0xFFF2A65A)
    val LightOnSecondary = Color(0xFF2B1800)
    val LightSecondaryContainer = Color(0xFFFFE4C7)
    val LightOnSecondaryContainer = Color(0xFF2D1600)

    val LightTertiary = Color(0xFF2B6B73)
    val LightOnTertiary = Color(0xFFFFFFFF)
    val LightTertiaryContainer = Color(0xFFD2F0F4)
    val LightOnTertiaryContainer = Color(0xFF002023)

    val LightBackground = Color(0xFFF7F9F8)
    val LightOnBackground = Color(0xFF1B1F1D)
    val LightSurface = Color(0xFFFFFFFF)
    val LightOnSurface = Color(0xFF1B1F1D)
    val LightSurfaceVariant = Color(0xFFE1E8E4)
    val LightOnSurfaceVariant = Color(0xFF424B46)
    val LightSurfaceContainerLow = Color(0xFFF1F5F3)
    val LightSurfaceContainer = Color(0xFFEBF0ED)
    val LightSurfaceContainerHigh = Color(0xFFE4EAE7)
    val LightSurfaceContainerHighest = Color(0xFFDDE4E0)

    val LightOutline = Color(0xFF707B75)
    val LightOutlineVariant = Color(0xFFC5CFC9)

    val LightError = Color(0xFFD64545)
    val LightOnError = Color(0xFFFFFFFF)
    val LightErrorContainer = Color(0xFFFFDAD6)
    val LightOnErrorContainer = Color(0xFF410002)

    // Dark theme matrix tokens (exact specification)
    val DarkPrimary = Color(0xFF6FD3A8)
    val DarkOnPrimary = Color(0xFF003824)
    val DarkPrimaryContainer = Color(0xFF005238)
    val DarkOnPrimaryContainer = Color(0xFFC8F0DF)

    val DarkSecondary = Color(0xFFFFC078)
    val DarkOnSecondary = Color(0xFF422600)
    val DarkSecondaryContainer = Color(0xFF5D3A09)
    val DarkOnSecondaryContainer = Color(0xFFFFE4C7)

    val DarkTertiary = Color(0xFF8CD1DA)
    val DarkOnTertiary = Color(0xFF00363C)
    val DarkTertiaryContainer = Color(0xFF0A4F57)
    val DarkOnTertiaryContainer = Color(0xFFD2F0F4)

    val DarkBackground = Color(0xFF101412)
    val DarkOnBackground = Color(0xFFE6EFEA)
    val DarkSurface = Color(0xFF1A211E)
    val DarkOnSurface = Color(0xFFE6EFEA)
    val DarkSurfaceVariant = Color(0xFF3A443F)
    val DarkOnSurfaceVariant = Color(0xFFB9C6BF)
    val DarkSurfaceContainerLow = Color(0xFF151B18)
    val DarkSurfaceContainer = Color(0xFF1D2521)
    val DarkSurfaceContainerHigh = Color(0xFF252E2A)
    val DarkSurfaceContainerHighest = Color(0xFF2E3833)

    val DarkOutline = Color(0xFF84918A)
    val DarkOutlineVariant = Color(0xFF3D4842)

    val DarkError = Color(0xFFFF8A8A)
    val DarkOnError = Color(0xFF5F1414)
    val DarkErrorContainer = Color(0xFF7D2424)
    val DarkOnErrorContainer = Color(0xFFFFDAD6)

    // Optional semantic success indicator harmonized with primary
    val LightSuccess = Color(0xFF0B6E4F)
    val DarkSuccess = Color(0xFF6FD3A8)

    /**
     * Optional ColorMatrix filters strictly for illustration artwork/icons (never main UI text/cards).
     * Gently adapts artwork contrast/saturation when a reminder is paused vs active or in dark mode.
     */
    val PausedArtworkColorMatrix: ColorMatrix = ColorMatrix().apply {
        setToSaturation(0.28f)
    }

    val DarkModeArtworkMatrix: ColorMatrix = ColorMatrix(
        floatArrayOf(
            0.88f, 0f, 0f, 0f, -8f,
            0f, 0.90f, 0f, 0f, -6f,
            0f, 0f, 0.88f, 0f, -8f,
            0f, 0f, 0f, 1f, 0f
        )
    )
}
