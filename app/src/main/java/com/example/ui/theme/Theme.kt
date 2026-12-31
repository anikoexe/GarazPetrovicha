package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GarageColorScheme = darkColorScheme(
    primary = LampAmber,
    onPrimary = GarageNight,
    primaryContainer = LampAmberContainer,
    onPrimaryContainer = InkCream,
    secondary = VaporMint,
    onSecondary = GarageNight,
    secondaryContainer = VaporMintContainer,
    onSecondaryContainer = InkCream,
    tertiary = TuningViolet,
    onTertiary = InkCream,
    background = GarageNight,
    onBackground = InkCream,
    surface = GarageSurface,
    onSurface = InkCream,
    surfaceVariant = GarageCard,
    onSurfaceVariant = InkMuted,
    outline = GarageOutline,
    error = DefectCoral,
    onError = InkCream
)

val GarageShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GarazhUDedaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GarageColorScheme,
        typography = GarageTypography,
        shapes = GarageShapes,
        content = content
    )
}
