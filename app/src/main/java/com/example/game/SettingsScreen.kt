package com.example.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AshGrey
import com.example.ui.theme.BoneParchment
import com.example.ui.theme.CharcoalIron
import com.example.ui.theme.DragonSilver
import com.example.ui.theme.EclipseObsidian
import com.example.ui.theme.GoldBehelit
import com.example.ui.theme.ShadowSteel
import com.example.ui.theme.borderAccentFor
import com.example.ui.theme.contrastTextFor
import kotlin.math.roundToInt

private data class UiColorPreset(
    val id: String,
    val label: String,
    val argb: Long,
)

private val UI_COLOR_PRESETS = listOf(
    UiColorPreset("black", "Black", 0xFF141218L),
    UiColorPreset("red", "Crimson", 0xFFC9182BL),
    UiColorPreset("blue", "Blue", 0xFF1E6BFFL),
    UiColorPreset("cyan", "Cyan", 0xFF00B8D9L),
    UiColorPreset("green", "Emerald", 0xFF22A85AL),
    UiColorPreset("violet", "Violet", 0xFF7B3FE4L),
    UiColorPreset("gold", "Gold", 0xFFD49B27L),
    UiColorPreset("orange", "Ember", 0xFFE05A1BL),
    UiColorPreset("steel", "Steel", 0xFF4C5564L),
    UiColorPreset("white", "Ivory", 0xFFEAE2D6L),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSetSfxVolume: (Float) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetScreenShakeEnabled: (Boolean) -> Unit,
    onSelectWallpaper: (AppWallpaper) -> Unit,
    onSetUiButtonColor: (Long) -> Unit,
) {
    val uiBtnColor = Color(state.uiButtonColorArgb)
    val uiBtnText = contrastTextFor(uiBtnColor)
    val uiBtnBorder = borderAccentFor(uiBtnColor)

    val rawArgb = uiBtnColor.toArgb()
    val redChannel = (rawArgb shr 16) and 0xFF
    val greenChannel = (rawArgb shr 8) and 0xFF
    val blueChannel = rawArgb and 0xFF

    fun updateRgb(r: Int, g: Int, b: Int) {
        val packed = (0xFFL shl 24) or
            ((r.coerceIn(0, 255).toLong()) shl 16) or
            ((g.coerceIn(0, 255).toLong()) shl 8) or
            b.coerceIn(0, 255).toLong()
        onSetUiButtonColor(packed)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = state.selectedWallpaper.drawableRes),
            contentDescription = state.selectedWallpaper.displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            EclipseObsidian.copy(alpha = 0.88f),
                            EclipseObsidian.copy(alpha = 0.78f),
                            EclipseObsidian.copy(alpha = 0.94f),
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .background(CharcoalIron.copy(alpha = 0.9f), CircleShape)
                        .border(1.5.dp, uiBtnBorder, CircleShape)
                        .testTag("settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = BoneParchment,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SETTINGS & THEME",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BoneParchment,
                    )
                    Text(
                        text = "Volume, haptics, wallpaper & customizable UI button colors",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AshGrey,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
            ) {
                // SECTION 1: AUDIO & TACTILE FEEL
                item {
                    SectionLabel(
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        title = "AUDIO & GAMEPLAY FEEL",
                        tint = GoldBehelit,
                    )
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalIron.copy(alpha = 0.92f)),
                        border = BorderStroke(1.dp, uiBtnBorder.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ToggleSettingRow(
                                title = "Sound Effects",
                                subtitle = if (state.soundEnabled) "Combat SFX & chimes active" else "All game audio muted",
                                checked = state.soundEnabled,
                                accentColor = uiBtnColor,
                                borderAccent = uiBtnBorder,
                                testTag = "settings_sound_switch",
                                onCheckedChange = { onToggleSound() },
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "SFX Volume",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BoneParchment,
                                    )
                                    Text(
                                        text = "${(state.sfxVolume * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldBehelit,
                                    )
                                }
                                Slider(
                                    value = state.sfxVolume,
                                    onValueChange = onSetSfxVolume,
                                    valueRange = 0f..1f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = uiBtnBorder,
                                        activeTrackColor = uiBtnBorder,
                                        inactiveTrackColor = EclipseObsidian,
                                    ),
                                    modifier = Modifier.testTag("settings_volume_slider"),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    listOf(0.25f to "25%", 0.50f to "50%", 0.85f to "85%", 1.0f to "100%").forEach { (vol, label) ->
                                        val active = kotlin.math.abs(state.sfxVolume - vol) < 0.04f
                                        Surface(
                                            color = if (active) uiBtnColor else EclipseObsidian.copy(alpha = 0.8f),
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, if (active) uiBtnBorder else ShadowSteel),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .clickable { onSetSfxVolume(vol) },
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (active) uiBtnText else DragonSilver,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            ToggleSettingRow(
                                title = "Haptic Feedback",
                                subtitle = "Vibrate on sword parries and hits",
                                checked = state.hapticsEnabled,
                                accentColor = uiBtnColor,
                                borderAccent = uiBtnBorder,
                                testTag = "settings_haptics_switch",
                                onCheckedChange = onSetHapticsEnabled,
                            )

                            ToggleSettingRow(
                                title = "Impact Screen Shake",
                                subtitle = "Camera tremor on heavy clashes & blocks",
                                checked = state.screenShakeEnabled,
                                accentColor = uiBtnColor,
                                borderAccent = uiBtnBorder,
                                testTag = "settings_shake_switch",
                                onCheckedChange = onSetScreenShakeEnabled,
                            )
                        }
                    }
                }

                // SECTION 2: UI BUTTON & ACCENT COLOR (ALL COLORS)
                item {
                    SectionLabel(
                        icon = Icons.Default.Palette,
                        title = "UI BUTTONS & MENU COLOR",
                        tint = uiBtnBorder,
                    )
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalIron.copy(alpha = 0.92f)),
                        border = BorderStroke(1.dp, uiBtnBorder.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                text = "Choose Black, Red, Blue, or mix any custom RGB color for your Play, Settings, and menu buttons.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AshGrey,
                            )

                            // Live preview of Play & Settings buttons
                            Surface(
                                color = EclipseObsidian.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ShadowSteel),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "LIVE BUTTON PREVIEW · #${"%02X%02X%02X".format(redChannel, greenChannel, blueChannel)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DragonSilver,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Button(
                                            onClick = {},
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = uiBtnColor,
                                                contentColor = uiBtnText,
                                            ),
                                            border = BorderStroke(1.5.dp, uiBtnBorder),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("PLAY", style = MaterialTheme.typography.labelLarge)
                                        }

                                        OutlinedButton(
                                            onClick = {},
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = uiBtnColor.copy(alpha = 0.22f),
                                                contentColor = BoneParchment,
                                            ),
                                            border = BorderStroke(1.5.dp, uiBtnBorder),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                        ) {
                                            Icon(Icons.Default.Settings, contentDescription = null, tint = uiBtnBorder, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("SETTINGS", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }

                            // Preset swatches
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                UI_COLOR_PRESETS.forEach { preset ->
                                    val swatchColor = Color(preset.argb)
                                    val selected = state.uiButtonColorArgb == preset.argb
                                    Surface(
                                        color = if (selected) swatchColor.copy(alpha = 0.25f) else EclipseObsidian.copy(alpha = 0.72f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) borderAccentFor(swatchColor) else ShadowSteel,
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { onSetUiButtonColor(preset.argb) }
                                            .testTag("color_preset_${preset.id}"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(swatchColor)
                                                    .border(1.dp, DragonSilver.copy(alpha = 0.7f), CircleShape),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = contrastTextFor(swatchColor),
                                                        modifier = Modifier.size(12.dp),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = preset.label,
                                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                                color = BoneParchment,
                                            )
                                        }
                                    }
                                }
                            }

                            // Custom RGB sliders for ANY color
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "CUSTOM COLOR MIXER (ALL COLORS)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBehelit,
                                )
                                RgbChannelSlider(
                                    label = "R",
                                    value = redChannel,
                                    trackColor = Color(0xFFE03A4B),
                                    testTag = "color_slider_red",
                                    onValueChange = { updateRgb(it, greenChannel, blueChannel) },
                                )
                                RgbChannelSlider(
                                    label = "G",
                                    value = greenChannel,
                                    trackColor = Color(0xFF39C66B),
                                    testTag = "color_slider_green",
                                    onValueChange = { updateRgb(redChannel, it, blueChannel) },
                                )
                                RgbChannelSlider(
                                    label = "B",
                                    value = blueChannel,
                                    trackColor = Color(0xFF3C8BFF),
                                    testTag = "color_slider_blue",
                                    onValueChange = { updateRgb(redChannel, greenChannel, it) },
                                )
                            }
                        }
                    }
                }

                // SECTION 3: APP WALLPAPER
                item {
                    SectionLabel(
                        icon = Icons.Default.Wallpaper,
                        title = "APP WALLPAPER",
                        tint = DragonSilver,
                    )
                }
                items(AppWallpaper.entries.size) { idx ->
                    val wallpaper = AppWallpaper.entries[idx]
                    val selected = wallpaper == state.selectedWallpaper
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalIron.copy(alpha = 0.92f)),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) uiBtnBorder else ShadowSteel,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectWallpaper(wallpaper) }
                            .testTag("wallpaper_${wallpaper.name.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Image(
                                painter = painterResource(id = wallpaper.drawableRes),
                                contentDescription = wallpaper.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 88.dp, height = 60.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, if (selected) uiBtnBorder else ShadowSteel, RoundedCornerShape(8.dp)),
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = wallpaper.displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BoneParchment,
                                )
                                Text(
                                    text = wallpaper.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AshGrey,
                                )
                            }

                            if (selected) {
                                Surface(
                                    color = uiBtnColor,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, uiBtnBorder),
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected wallpaper",
                                            tint = uiBtnText,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(top = 4.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = tint,
        )
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accentColor: Color,
    borderAccent: Color,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = BoneParchment)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = AshGrey)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = contrastTextFor(accentColor),
                checkedTrackColor = borderAccent,
                uncheckedThumbColor = DragonSilver,
                uncheckedTrackColor = EclipseObsidian,
                uncheckedBorderColor = ShadowSteel,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun RgbChannelSlider(
    label: String,
    value: Int,
    trackColor: Color,
    testTag: String,
    onValueChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = trackColor,
            modifier = Modifier.width(18.dp),
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(
                thumbColor = trackColor,
                activeTrackColor = trackColor,
                inactiveTrackColor = EclipseObsidian,
            ),
            modifier = Modifier
                .weight(1f)
                .testTag(testTag),
        )
        Text(
            text = value.toString().padStart(3, '0'),
            style = MaterialTheme.typography.labelSmall,
            color = BoneParchment,
            modifier = Modifier.width(30.dp),
        )
    }
}
