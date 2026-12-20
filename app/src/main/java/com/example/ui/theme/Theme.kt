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
    primary = SteelInk,
    onPrimary = Color.White,
    primaryContainer = BrushedSurface,
    onPrimaryContainer = SteelInk,
    secondary = SafetyAmber,
    onSecondary = Color.White,
    secondaryContainer = SafetyAmberSoft,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = CobaltSteel,
    onTertiary = Color.White,
    tertiaryContainer = CobaltSteelSoft,
    onTertiaryContainer = Color(0xFF0C4A6E),
    background = StudioBg,
    onBackground = ObsidianText,
    surface = PureCard,
    onSurface = ObsidianText,
    surfaceVariant = BrushedSurfaceLow,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = PureCard,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = BrushedSurfaceLow,
    surfaceContainerHigh = BrushedSurface,
    surfaceContainerHighest = Color(0xFFDDE4EC),
    outline = SteelBorder,
    outlineVariant = Color(0xFFE5EAF0),
    error = DangerRust,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFE2E8F0),
    onPrimary = SteelInk,
    primaryContainer = SteelInkLight,
    onPrimaryContainer = Color.White,
    secondary = SafetyAmberBright,
    onSecondary = Color(0xFF2B1600),
    secondaryContainer = Color(0xFF452400),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF0C4A6E),
    onTertiaryContainer = Color(0xFFBAE6FD),
    background = GunmetalBg,
    onBackground = SilverText,
    surface = GunmetalCard,
    onSurface = SilverText,
    surfaceVariant = GunmetalHigh,
    onSurfaceVariant = SilverMuted,
    surfaceContainerLowest = Color(0xFF0C121B),
    surfaceContainerLow = GunmetalCard,
    surfaceContainer = Color(0xFF1D2938),
    surfaceContainerHigh = GunmetalHigh,
    surfaceContainerHighest = Color(0xFF2C3D53),
    outline = GunmetalBorder,
    outlineVariant = Color(0xFF223042),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

val MdewShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MdewTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MdewTypography,
        shapes = MdewShapes,
        content = content
    )
}
