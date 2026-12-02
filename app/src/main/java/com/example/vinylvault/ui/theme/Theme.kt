package com.example.vinylvault.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val VinylColors = darkColorScheme(
    primary = BurntOrange,
    onPrimary = Color(0xFF1A0E06),
    primaryContainer = BurntOrangeDeep,
    onPrimaryContainer = Cream,

    secondary = BurntOrangeLight,
    onSecondary = Color(0xFF1A0E06),
    secondaryContainer = BurntOrangeDark,
    onSecondaryContainer = Cream,

    tertiary = SuccessGreen,
    onTertiary = Color(0xFF0B1F0C),
    tertiaryContainer = Color(0xFF1F3A21),
    onTertiaryContainer = Cream,

    background = VinylBlack,
    onBackground = Cream,

    surface = Charcoal,
    onSurface = Cream,
    surfaceVariant = Color(0xFF241F1B),
    onSurfaceVariant = CreamMuted,

    surfaceDim = VinylBlack,
    surfaceBright = Color(0xFF2E2823),
    surfaceContainerLowest = Color(0xFF080706),
    surfaceContainerLow = Color(0xFF13100E),
    surfaceContainer = Color(0xFF1A1613),
    surfaceContainerHigh = Color(0xFF221D19),
    surfaceContainerHighest = Color(0xFF2B2520),

    outline = Color(0xFF6B5F52),
    outlineVariant = Color(0xFF3A322B),

    error = Color(0xFFFF7A6B),
    onError = Color(0xFF2A0A06),
    errorContainer = Color(0xFF5A1D15),
    onErrorContainer = Cream
)

private val VinylShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun VinylVaultTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            // Light icons on the dark status bar and navigation bar
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = VinylColors,
        typography = AppTypography,
        shapes = VinylShapes,
        content = content
    )
}