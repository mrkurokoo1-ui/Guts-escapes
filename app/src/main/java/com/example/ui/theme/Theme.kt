package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

fun contrastTextFor(background: Color): Color {
    return if (background.luminance() > 0.42f) EclipseObsidian else BoneParchment
}

fun borderAccentFor(buttonColor: Color): Color {
    // Ensure pure black or very dark buttons still have a crisp visible rim!
    return if (buttonColor.luminance() < 0.06f) {
        DragonSilver.copy(alpha = 0.78f)
    } else {
        buttonColor.copy(alpha = 0.92f)
    }
}

private val EclipseShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
)

@Composable
fun GutsEclipseTheme(
    accentColor: Color = CrimsonBlood,
    content: @Composable () -> Unit,
) {
    val onAccent = contrastTextFor(accentColor)
    val dynamicScheme = darkColorScheme(
        primary = accentColor,
        onPrimary = onAccent,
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

    MaterialTheme(
        colorScheme = dynamicScheme,
        typography = EclipseTypography,
        shapes = EclipseShapes,
        content = content,
    )
}
