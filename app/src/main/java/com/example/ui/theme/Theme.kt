package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SkyCobalt,
    onPrimary = CrispWhite,
    primaryContainer = SkyCobaltLight,
    onPrimaryContainer = SkyCobaltDark,
    secondary = SunnyAmber,
    onSecondary = CrispWhite,
    secondaryContainer = SunnyAmberLight,
    onSecondaryContainer = SunnyAmberDark,
    tertiary = MintEmerald,
    onTertiary = CrispWhite,
    tertiaryContainer = MintEmeraldLight,
    onTertiaryContainer = MintEmeraldDark,
    error = CoralRed,
    onError = CrispWhite,
    errorContainer = CoralRedLight,
    onErrorContainer = CoralRedDark,
    background = SunnyCream,
    onBackground = SlateInk,
    surface = CrispWhite,
    onSurface = SlateInk,
    surfaceVariant = SoftSkyTint,
    onSurfaceVariant = SlateMuted,
    outline = SoftBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlue80,
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = SkyCobaltLight,
    secondary = Amber80,
    onSecondary = Color(0xFF452B00),
    secondaryContainer = Color(0xFF633F00),
    onSecondaryContainer = SunnyAmberLight,
    tertiary = Mint80,
    onTertiary = Color(0xFF003919),
    tertiaryContainer = Color(0xFF005227),
    onTertiaryContainer = MintEmeraldLight,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = CoralRedLight,
    background = DarkBg,
    onBackground = Color(0xFFF1F5F9),
    surface = DarkSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF475569)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ToanLop1Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
