package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val EclipseDarkColorScheme = darkColorScheme(
    primary = CrimsonBlood,
    onPrimary = BoneParchment,
    primaryContainer = DeepCrimsonContainer,
    onPrimaryContainer = CrimsonGlow,
    secondary = DragonSilver,
    onSecondary = EclipseObsidian,
    secondaryContainer = ShadowSteel,
    onSecondaryContainer = DragonSilver,
    tertiary = GoldBehelit,
    onTertiary = EclipseObsidian,
    background = EclipseObsidian,
    onBackground = BoneParchment,
    surface = CharcoalIron,
    onSurface = BoneParchment,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = AshGrey,
    error = CrimsonGlow,
    onError = EclipseObsidian,
    outline = ShadowSteel,
)

private val EclipseShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
)

@Composable
fun GutsEclipseTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = EclipseDarkColorScheme,
        typography = EclipseTypography,
        shapes = EclipseShapes,
        content = content,
    )
}
