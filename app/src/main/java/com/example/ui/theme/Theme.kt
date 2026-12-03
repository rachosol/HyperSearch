package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

val LocalCrossWindowBlurEnabled = compositionLocalOf { false }
val LocalDarkTheme = compositionLocalOf { false }

private val HyperDarkColorScheme = darkColorScheme(
    primary = HyperAzure,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF17315E),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = HyperCyan,
    onSecondary = Color(0xFF062535),
    secondaryContainer = Color(0xFF113549),
    onSecondaryContainer = Color(0xFFCFF2FF),
    tertiary = AccentSystem,
    onTertiary = Color.White,
    background = ObsidianCanvas,
    onBackground = TextPrimaryDark,
    surface = SlateSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceVariant,
    surfaceContainerHigh = SlateSurfaceElevated,
    outline = CrystalBorderDark,
    outlineVariant = Color(0xFF1F2A3C)
)

private val HyperLightColorScheme = lightColorScheme(
    primary = HyperCobalt,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBE7FF),
    onPrimaryContainer = Color(0xFF0A2458),
    secondary = HyperSky,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8F1FF),
    onSecondaryContainer = Color(0xFF072D42),
    tertiary = AccentSystem,
    onTertiary = Color.White,
    background = FrostCanvas,
    onBackground = TextPrimaryLight,
    surface = FrostSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = FrostSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLow = FrostSurfaceElevated,
    surfaceContainer = FrostSurface,
    surfaceContainerHigh = FrostSurfaceVariant,
    outline = CrystalBorderLight,
    outlineVariant = Color(0xFFE6ECF4)
)

val HyperShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

enum class ThemePreference {
    SYSTEM, DARK, LIGHT
}

@Composable
fun LupaOsTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    crossWindowBlurEnabled: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> HyperDarkColorScheme
        else -> HyperLightColorScheme
    }

    CompositionLocalProvider(
        LocalCrossWindowBlurEnabled provides crossWindowBlurEnabled,
        LocalDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = HyperShapes,
            content = content
        )
    }
}

@Composable
fun frostedSurfaceColor(elevated: Boolean = false): Color {
    val blurEnabled = LocalCrossWindowBlurEnabled.current
    val base = if (elevated) {
        MaterialTheme.colorScheme.surfaceContainerHigh
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val alpha = when {
        blurEnabled && elevated -> 0.68f
        blurEnabled -> 0.56f
        elevated -> 0.90f
        else -> 0.84f
    }
    return base.copy(alpha = alpha)
}

@Composable
fun frostedBorderStroke(accent: Color? = null): BorderStroke {
    val darkTheme = LocalDarkTheme.current
    val blurEnabled = LocalCrossWindowBlurEnabled.current
    if (accent != null) {
        return BorderStroke(1.dp, accent.copy(alpha = if (blurEnabled) 0.50f else 0.38f))
    }
    val topHighlight = if (darkTheme) {
        Color.White.copy(alpha = if (blurEnabled) 0.22f else 0.12f)
    } else {
        Color.White.copy(alpha = if (blurEnabled) 0.80f else 0.60f)
    }
    val bottomEdge = if (darkTheme) {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    }
    return BorderStroke(
        width = 1.dp,
        brush = Brush.verticalGradient(listOf(topHighlight, bottomEdge))
    )
}
