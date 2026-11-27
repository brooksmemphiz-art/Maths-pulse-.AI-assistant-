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

private val MathPulseDarkColorScheme = darkColorScheme(
    primary = CyanPulse,
    onPrimary = NavyDeep,
    primaryContainer = CyanContainerDark,
    onPrimaryContainer = Color(0xFFB6F2FC),
    secondary = AmberLight,
    onSecondary = NavyDeep,
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = EmeraldLight,
    onTertiary = NavyDeep,
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = NavyDeep,
    onBackground = InkLight,
    surface = NavySurface,
    onSurface = InkLight,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = InkLightMuted,
    outline = NavyBorder,
    error = CoralLight,
    onError = NavyDeep
)

private val MathPulseLightColorScheme = lightColorScheme(
    primary = CyanDeep,
    onPrimary = Color.White,
    primaryContainer = CyanContainerLight,
    onPrimaryContainer = Color(0xFF003547),
    secondary = AmberSpark,
    onSecondary = Color.White,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = EmeraldMastery,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = Color(0xFF064E3B),
    background = PaperIvory,
    onBackground = InkDark,
    surface = PaperCard,
    onSurface = InkDark,
    surfaceVariant = PaperElevated,
    onSurfaceVariant = InkMuted,
    outline = OutlineLight,
    error = CoralError,
    onError = Color.White
)

val MathPulseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MathPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MathPulseDarkColorScheme else MathPulseLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MathPulseTypography,
        shapes = MathPulseShapes,
        content = content
    )
}
