package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = HyperShapes,
        content = content
    )
}
