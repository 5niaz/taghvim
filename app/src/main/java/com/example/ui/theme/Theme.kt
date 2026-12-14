package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = PersianTurquoise,
    onPrimary = OnPersianTurquoise,
    primaryContainer = TurquoiseContainer,
    onPrimaryContainer = OnTurquoiseContainer,
    secondary = SaffronGold,
    onSecondary = OnSaffronGold,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = LapisIndigo,
    onTertiary = OnLapisIndigo,
    tertiaryContainer = LapisContainer,
    onTertiaryContainer = OnLapisContainer,
    error = PomegranateRed,
    onError = OnPomegranateRed,
    errorContainer = PomegranateContainer,
    onErrorContainer = OnPomegranateContainer,
    background = ParchmentBackground,
    onBackground = InkSlate,
    surface = ParchmentSurface,
    onSurface = InkSlate,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = ParchmentSurfaceContainer,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = TurquoiseLight,
    onPrimary = OnTurquoiseDark,
    primaryContainer = TurquoiseContainerDark,
    onPrimaryContainer = OnTurquoiseContainerDark,
    secondary = SaffronLight,
    onSecondary = OnSaffronDark,
    secondaryContainer = SaffronContainerDark,
    onSecondaryContainer = OnSaffronContainerDark,
    tertiary = LapisLight,
    onTertiary = OnLapisDark,
    tertiaryContainer = LapisContainerDark,
    onTertiaryContainer = OnLapisContainerDark,
    error = PomegranateLight,
    onError = OnPomegranateDark,
    errorContainer = PomegranateContainerDark,
    onErrorContainer = OnPomegranateContainerDark,
    background = MidnightBackground,
    onBackground = MistInk,
    surface = MidnightSurface,
    onSurface = MistInk,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = MistMuted,
    surfaceContainerLow = MidnightSurfaceContainer,
    outline = MidnightOutline,
    outlineVariant = MidnightOutline
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TaghvimTheme(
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
