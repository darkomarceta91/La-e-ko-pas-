package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LiarsTableColorScheme = lightColorScheme(
    primary = CoralAccent,
    onPrimary = Color.White,
    primaryContainer = CoralSurface,
    onPrimaryContainer = CoralDark,
    secondary = BlueAccent,
    onSecondary = Color.White,
    secondaryContainer = BlueSurface,
    onSecondaryContainer = BlueDark,
    tertiary = MintAccent,
    onTertiary = CharcoalText,
    tertiaryContainer = MintSurface,
    onTertiaryContainer = MintText,
    background = WarmBackground,
    onBackground = CharcoalText,
    surface = CardWhite,
    onSurface = CharcoalText,
    surfaceVariant = SoftNeutral,
    onSurfaceVariant = MutedGreyText,
    outline = SoftBorder,
    outlineVariant = SoftBorder,
    error = CoralDark,
    onError = Color.White,
    errorContainer = CoralSurface,
    onErrorContainer = CoralDark
)

val LiarsTableShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun LiarsTableTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LiarsTableColorScheme,
        typography = LiarsTableTypography,
        shapes = LiarsTableShapes,
        content = content
    )
}
