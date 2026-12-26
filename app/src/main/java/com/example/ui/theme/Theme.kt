package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val ColorSurfaceLowLight = androidx.compose.ui.graphics.Color(0xFFF3F6F5)
private val ColorSurfaceHighLight = androidx.compose.ui.graphics.Color(0xFFE6ECEA)
private val ColorSurfaceHighestLight = androidx.compose.ui.graphics.Color(0xFFDEE6E4)

private val LightColorScheme = lightColorScheme(
    primary = TurquoisePrimary,
    onPrimary = OnTurquoisePrimary,
    primaryContainer = TurquoisePrimaryContainer,
    onPrimaryContainer = OnTurquoisePrimaryContainer,
    secondary = SaffronSecondary,
    onSecondary = OnSaffronSecondary,
    secondaryContainer = SaffronSecondaryContainer,
    onSecondaryContainer = OnSaffronSecondaryContainer,
    tertiary = CoralTertiary,
    onTertiary = OnCoralTertiary,
    tertiaryContainer = CoralTertiaryContainer,
    onTertiaryContainer = OnCoralTertiaryContainer,
    background = AlabasterBackground,
    onBackground = OnAlabasterBackground,
    surface = PureSurface,
    onSurface = OnAlabasterBackground,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = OnSoftSurfaceVariant,
    outline = HairlineOutline,
    outlineVariant = HairlineOutlineVariant,
    surfaceContainerLowest = PureSurface,
    surfaceContainerLow = ColorSurfaceLowLight,
    surfaceContainer = SoftSurfaceVariant,
    surfaceContainerHigh = ColorSurfaceHighLight,
    surfaceContainerHighest = ColorSurfaceHighestLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTurquoisePrimary,
    onPrimary = DarkOnTurquoisePrimary,
    primaryContainer = DarkTurquoisePrimaryContainer,
    onPrimaryContainer = DarkOnTurquoisePrimaryContainer,
    secondary = DarkSaffronSecondary,
    onSecondary = DarkOnSaffronSecondary,
    secondaryContainer = DarkSaffronSecondaryContainer,
    onSecondaryContainer = DarkOnSaffronSecondaryContainer,
    tertiary = DarkCoralTertiary,
    onTertiary = DarkOnCoralTertiary,
    tertiaryContainer = DarkCoralTertiaryContainer,
    onTertiaryContainer = DarkOnCoralTertiaryContainer,
    background = MidnightBackground,
    onBackground = OnMidnightBackground,
    surface = MidnightSurface,
    onSurface = OnMidnightBackground,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = OnMidnightSurfaceVariant,
    outline = MidnightOutline,
    outlineVariant = MidnightOutlineVariant,
    surfaceContainerLowest = androidx.compose.ui.graphics.Color(0xFF0A1111),
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = androidx.compose.ui.graphics.Color(0xFF192727),
    surfaceContainerHigh = MidnightSurfaceVariant,
    surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFF253737),
)

val YadavariShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun YadavariTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = YadavariShapes,
            content = content
        )
    }
}
