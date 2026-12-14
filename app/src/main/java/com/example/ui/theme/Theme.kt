package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SanjeevDarkColorScheme = darkColorScheme(
    primary = CrimsonRed,
    onPrimary = Color.White,
    primaryContainer = DeepCrimsonContainer,
    onPrimaryContainer = SoftCrimsonText,
    secondary = GoldAmber,
    onSecondary = ObsidianBlack,
    secondaryContainer = CinemaSurfaceHighlight,
    onSecondaryContainer = TextPrimary,
    tertiary = CrimsonGlow,
    onTertiary = Color.White,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = CinemaSurface,
    onSurface = TextPrimary,
    surfaceVariant = CinemaSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = DividerSubtle,
    outlineVariant = CinemaSurfaceHighlight,
    error = Color(0xFFFF4D5A),
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SanjeevVideoTvTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SanjeevDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
