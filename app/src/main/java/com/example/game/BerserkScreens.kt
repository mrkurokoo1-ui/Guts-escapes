package com.example.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.filled.Bolt
import com.example.game.render.drawPursuerArtwork
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import androidx.compose.material.icons.filled.Settings
import com.example.ui.theme.borderAccentFor
import com.example.ui.theme.contrastTextFor
import com.example.ui.theme.AshGrey
import com.example.ui.theme.BoneParchment
import com.example.ui.theme.CharcoalIron
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.DeepCrimsonContainer
import com.example.ui.theme.DragonSilver
import com.example.ui.theme.EclipseObsidian
import com.example.ui.theme.FemtoGlow
import com.example.ui.theme.FemtoViolet
import com.example.ui.theme.GoldBehelit
import com.example.ui.theme.ShadowSteel

@Composable
fun BerserkAppRoot(
    state: GameUiState,
    onUpdateScreenSize: (Boolean) -> Unit,
    onSelectStartingPursuer: (PursuerType) -> Unit,
    onStartGame: (PursuerType) -> Unit,
    onOpenBestiary: () -> Unit,
    onOpenArmory: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onBackToTitle: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
    onSetSfxVolume: (Float) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetScreenShakeEnabled: (Boolean) -> Unit,
    onSelectWallpaper: (AppWallpaper) -> Unit,
    onSetUiButtonColor: (Long) -> Unit,
    onBuyAutoBlocker: (Float, Int) -> Unit,
    onSelectOrBuyGutsSkin: (GutsSkin) -> Unit,
    onSelectOrBuyMonsterSkin: (MonsterSkin) -> Unit,
    onJump: () -> Unit,
    onSlideChanged: (Boolean) -> Unit,
    onDash: () -> Unit,
    onBlockChanged: (Boolean) -> Unit,
    onTickFrame: (Float) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var lastParries by remember { mutableStateOf(0) }
    var lastHealth by remember { mutableStateOf(3) }

    LaunchedEffect(state.parriesCount, state.health, state.hapticsEnabled) {
        if (state.hapticsEnabled && (state.parriesCount > lastParries || state.health < lastHealth)) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        lastParries = state.parriesCount
        lastHealth = state.health
    }

    LaunchedEffect(state.screen) {
        if (state.screen == GameScreen.PLAYING) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dt = (frameNanos - lastNanos) / 1_000_000_000f
                        onTickFrame(dt)
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(EclipseObsidian),
    ) {
        val isWide = maxWidth > maxHeight
        LaunchedEffect(isWide) {
            onUpdateScreenSize(isWide)
        }

        when (state.screen) {
            GameScreen.TITLE -> {
                TitleScreen(
                    state = state,
                    isWide = isWide,
                    onSelectPursuer = onSelectStartingPursuer,
                    onStartGame = { onStartGame(state.startingPursuer) },
                    onOpenBestiary = onOpenBestiary,
                    onOpenArmory = onOpenArmory,
                    onOpenSettings = onOpenSettings,
                    onToggleSound = onToggleSound,
                )
            }

            GameScreen.BESTIARY -> {
                BackHandler(onBack = onBackToTitle)
                BestiaryScreen(
                    state = state,
                    onBack = onBackToTitle,
                    onChallengePursuer = onStartGame,
                )
            }

            GameScreen.ARMORY -> {
                BackHandler(onBack = onBackToTitle)
                ArmoryScreen(
                    state = state,
                    onBack = onBackToTitle,
                    onBuyAutoBlocker = onBuyAutoBlocker,
                    onSelectOrBuyGutsSkin = onSelectOrBuyGutsSkin,
                    onSelectOrBuyMonsterSkin = onSelectOrBuyMonsterSkin,
                )
            }

            GameScreen.SETTINGS -> {
                BackHandler(onBack = onCloseSettings)
                SettingsScreen(
                    state = state,
                    onBack = onCloseSettings,
                    onToggleSound = onToggleSound,
                    onSetSfxVolume = onSetSfxVolume,
                    onSetHapticsEnabled = onSetHapticsEnabled,
                    onSetScreenShakeEnabled = onSetScreenShakeEnabled,
                    onSelectWallpaper = onSelectWallpaper,
                    onSetUiButtonColor = onSetUiButtonColor,
                )
            }

            GameScreen.PLAYING, GameScreen.PAUSED, GameScreen.GAME_OVER -> {
                BackHandler {
                    when (state.screen) {
                        GameScreen.PLAYING -> onTogglePause()
                        GameScreen.PAUSED -> onBackToTitle()
                        GameScreen.GAME_OVER -> onBackToTitle()
                        else -> Unit
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    BerserkGameCanvas(state = state)

                    GameHudOverlay(
                        state = state,
                        isWide = isWide,
                        onTogglePause = onTogglePause,
                        onToggleSound = onToggleSound,
                    )

                    if (state.screen == GameScreen.PLAYING) {
                        GameControlsOverlay(
                            state = state,
                            isWide = isWide,
                            onJump = onJump,
                            onSlideChanged = onSlideChanged,
                            onDash = onDash,
                            onBlockChanged = onBlockChanged,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }

                    AnimatedVisibility(
                        visible = state.screen == GameScreen.PAUSED,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        PauseOverlay(
                            state = state,
                            onResume = onTogglePause,
                            onRestart = { onStartGame(state.startingPursuer) },
                            onOpenSettings = onOpenSettings,
                            onTitle = onBackToTitle,
                        )
                    }

                    AnimatedVisibility(
                        visible = state.screen == GameScreen.GAME_OVER,
                        enter = fadeIn() + scaleIn(initialScale = 0.94f),
                        exit = fadeOut(),
                    ) {
                        GameOverOverlay(
                            state = state,
                            onRetry = { onStartGame(state.startingPursuer) },
                            onTitle = onBackToTitle,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TitleScreen(
    state: GameUiState,
    isWide: Boolean,
    onSelectPursuer: (PursuerType) -> Unit,
    onStartGame: () -> Unit,
    onOpenBestiary: () -> Unit,
    onOpenArmory: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSound: () -> Unit,
) {
    val uiBtnColor = Color(state.uiButtonColorArgb)
    val uiBtnText = contrastTextFor(uiBtnColor)
    val uiBtnBorder = borderAccentFor(uiBtnColor)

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
                            EclipseObsidian.copy(alpha = 0.78f),
                            uiBtnColor.copy(alpha = 0.12f),
                            EclipseObsidian.copy(alpha = 0.94f),
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar: Records, Orbs, Quick Settings & Sound
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 780.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RecordPill(label = stringResource(R.string.label_best), value = "${state.highScore}")
                    RecordPill(label = stringResource(R.string.label_distance), value = "${state.bestDistanceMeters}m")
                    CryingOrbPill(orbs = state.cryingOrbs)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(uiBtnColor.copy(alpha = 0.88f), CircleShape)
                            .border(1.5.dp, uiBtnBorder, CircleShape)
                            .testTag("title_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = uiBtnText,
                        )
                    }
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(CharcoalIron.copy(alpha = 0.85f), CircleShape)
                            .border(1.5.dp, uiBtnBorder.copy(alpha = 0.7f), CircleShape)
                            .testTag("title_sound_button"),
                    ) {
                        Icon(
                            imageVector = if (state.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = stringResource(R.string.action_sound_toggle),
                            tint = BoneParchment,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isWide) 8.dp else 20.dp))

            // Framed Hero Card
            Surface(
                color = CharcoalIron.copy(alpha = 0.72f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, uiBtnBorder.copy(alpha = 0.8f)),
                modifier = Modifier.widthIn(max = 660.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = if (isWide) 14.dp else 18.dp),
                ) {
                    Surface(
                        color = uiBtnColor.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, uiBtnBorder),
                    ) {
                        Text(
                            text = stringResource(R.string.title_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = BoneParchment,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "GUTS: ECLIPSE",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = if (isWide) 34.sp else 38.sp,
                        ),
                        color = BoneParchment,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Leap across shattered ruins, weave through cursed flora & parry apostle fire with the Dragonslayer.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DragonSilver,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = EclipseObsidian.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, ShadowSteel),
                        ) {
                            Text(
                                text = "SKIN: ${state.selectedGutsSkin.displayName.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBehelit,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            color = EclipseObsidian.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, ShadowSteel),
                        ) {
                            Text(
                                text = state.selectedWallpaper.displayName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = AshGrey,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isWide) 10.dp else 18.dp))

            // Starting Pursuer selector
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 780.dp),
            ) {
                Text(
                    text = stringResource(R.string.action_choose_foe),
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBehelit,
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    items(PursuerType.entries) { pursuer ->
                        val selected = pursuer == state.startingPursuer
                        val borderCol = if (selected) uiBtnBorder else ShadowSteel
                        Surface(
                            color = if (selected) CharcoalIron.copy(alpha = 0.94f) else EclipseObsidian.copy(alpha = 0.80f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(if (selected) 2.dp else 1.dp, borderCol),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onSelectPursuer(pursuer) }
                                .testTag("pursuer_chip_${pursuer.name.lowercase()}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.Start,
                            ) {
                                Text(
                                    text = if (pursuer == PursuerType.GRIFFITH_FEMTO) {
                                        "${pursuer.displayName} (HARDEST)"
                                    } else {
                                        pursuer.displayName
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) pursuer.accentColor.toCompose() else BoneParchment,
                                )
                                Text(
                                    text = "Threat ${pursuer.difficultyRank}/6 · ${pursuer.attackName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AshGrey,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Action Deck with user-customizable UI Button Color
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onStartGame,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = uiBtnColor,
                        contentColor = uiBtnText,
                    ),
                    border = BorderStroke(2.dp, uiBtnBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("play_button"),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "START RUN",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onOpenSettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = uiBtnColor.copy(alpha = 0.88f),
                            contentColor = uiBtnText,
                        ),
                        border = BorderStroke(1.5.dp, uiBtnBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("settings_button"),
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "SETTINGS",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenArmory,
                        border = BorderStroke(1.5.dp, GoldBehelit.copy(alpha = 0.85f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CharcoalIron.copy(alpha = 0.72f),
                            contentColor = GoldBehelit,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("armory_button"),
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "SHRINE",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenBestiary,
                        border = BorderStroke(1.5.dp, DragonSilver.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CharcoalIron.copy(alpha = 0.72f),
                            contentColor = DragonSilver,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("bestiary_button"),
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "BESTIARY",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }
                }

                if (state.autoBlockerRemainingSec > 0f) {
                    Surface(
                        color = GoldBehelit.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, GoldBehelit),
                    ) {
                        Text(
                            text = "AEGIS AUTO-BLOCKER READY: ${formatTimer(state.autoBlockerRemainingSec)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBehelit,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.label_controls_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = DragonSilver.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun RecordPill(label: String, value: String) {
    Surface(
        color = CharcoalIron.copy(alpha = 0.85f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, ShadowSteel),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = AshGrey)
            Text(value, style = MaterialTheme.typography.titleMedium, color = GoldBehelit)
        }
    }
}

@Composable
private fun GameHudOverlay(
    state: GameUiState,
    isWide: Boolean,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            // Health + Guard Stamina
            Surface(
                color = CharcoalIron.copy(alpha = 0.80f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, ShadowSteel),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(state.maxHealth) { idx ->
                            val active = idx < state.health
                            Icon(
                                imageVector = if (active) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (active) "Brand intact" else "Brand lost",
                                tint = if (active) CrimsonGlow else AshGrey.copy(alpha = 0.45f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Guard Stamina",
                            tint = if (state.guardBrokenTimer > 0f) CrimsonGlow else DragonSilver,
                            modifier = Modifier.size(14.dp),
                        )
                        LinearProgressIndicator(
                            progress = { state.guardStamina },
                            modifier = Modifier
                                .width(if (isWide) 110.dp else 82.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = when {
                                state.guardBrokenTimer > 0f -> CrimsonGlow
                                state.isBlocking && state.blockHeldTime <= BerserkEngine.PARRY_WINDOW_SEC -> GoldBehelit
                                else -> DragonSilver
                            },
                            trackColor = EclipseObsidian,
                        )
                    }
                }
            }

            // Active Pursuer & Realm Status Pill
            val pursuerAccent = state.currentPursuer.accentColor.toCompose()
            Surface(
                color = CharcoalIron.copy(alpha = 0.82f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.5.dp, pursuerAccent.copy(alpha = 0.75f)),
                modifier = Modifier.padding(horizontal = 6.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "W${state.waveNumber} · ${state.currentPursuer.displayName.uppercase()}",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = pursuerAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = state.currentBiome.title,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = state.currentBiome.rimColor.toCompose(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { state.waveProgress },
                        modifier = Modifier
                            .width(if (isWide) 170.dp else 118.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = pursuerAccent,
                        trackColor = EclipseObsidian,
                    )
                }
            }

            // Score + Audio + Pause
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    color = CharcoalIron.copy(alpha = 0.80f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, ShadowSteel),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.End,
                    ) {
                        Text(
                            text = "${state.score}",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBehelit,
                        )
                        Text(
                            text = "${state.distanceMeters}m · ${state.cryingOrbs} Orbs",
                            style = MaterialTheme.typography.labelSmall,
                            color = AshGrey,
                        )
                        if (state.autoBlockerRemainingSec > 0f) {
                            Text(
                                text = "AEGIS ${formatTimer(state.autoBlockerRemainingSec)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = GoldBehelit,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .background(CharcoalIron.copy(alpha = 0.82f), RoundedCornerShape(8.dp))
                        .border(1.dp, ShadowSteel, RoundedCornerShape(8.dp))
                        .testTag("hud_sound_button"),
                ) {
                    Icon(
                        imageVector = if (state.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = stringResource(R.string.action_sound_toggle),
                        tint = BoneParchment,
                    )
                }

                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .background(CharcoalIron.copy(alpha = 0.82f), RoundedCornerShape(8.dp))
                        .border(1.dp, ShadowSteel, RoundedCornerShape(8.dp))
                        .testTag("pause_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = stringResource(R.string.action_pause),
                        tint = BoneParchment,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Dramatic Wave Transition Banner
        AnimatedVisibility(
            visible = state.waveBannerTimer > 0f && state.screen == GameScreen.PLAYING,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut() + scaleOut(targetScale = 0.95f),
        ) {
            val isGriffith = state.currentPursuer == PursuerType.GRIFFITH_FEMTO
            val bannerAccent = state.currentPursuer.accentColor.toCompose()
            Surface(
                color = (if (isGriffith) FemtoViolet else CrimsonBlood).copy(alpha = 0.24f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.5.dp, bannerAccent),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (isGriffith) Icons.Default.AutoAwesome else Icons.Default.Warning,
                        contentDescription = null,
                        tint = bannerAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = if (isGriffith) {
                                "ECLIPSE CLIMAX · ${state.currentPursuer.displayName.uppercase()}"
                            } else {
                                "WAVE ${state.waveNumber} · ${state.currentPursuer.displayName.uppercase()}"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 15.sp),
                            color = BoneParchment,
                        )
                        Text(
                            text = "${state.currentPursuer.subtitle} · Press [F] or BLOCK to parry ${state.currentPursuer.attackName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = bannerAccent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameControlsOverlay(
    state: GameUiState,
    isWide: Boolean,
    onJump: () -> Unit,
    onSlideChanged: (Boolean) -> Unit,
    onDash: () -> Unit,
    onBlockChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dashReady = state.dashCooldown <= 0f
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = if (isWide) 12.dp else 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        // Left: BLOCK [F] + DASH [D]
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            HoldActionPadButton(
                label = if (state.guardBrokenTimer > 0f) "BROKEN" else "BLOCK [F]",
                icon = Icons.Default.Shield,
                active = state.isBlocking,
                accentColor = if (state.guardBrokenTimer > 0f) CrimsonGlow else GoldBehelit,
                widthDp = if (isWide) 124 else 94,
                heightDp = if (isWide) 66 else 72,
                onPressedChange = onBlockChanged,
                modifier = Modifier.testTag("block_button"),
            )

            TapActionPadButton(
                label = if (dashReady) "DASH [D]" else "WAIT",
                icon = Icons.Default.Bolt,
                active = state.gutsAction == GutsAction.DASHING,
                accentColor = if (dashReady) CrimsonGlow else AshGrey.copy(alpha = 0.5f),
                widthDp = if (isWide) 104 else 80,
                heightDp = if (isWide) 62 else 68,
                onTapDown = onDash,
                modifier = Modifier.testTag("dash_button"),
            )
        }

        // Right: SLIDE [S] + JUMP [W/SPACE]
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            HoldActionPadButton(
                label = "SLIDE [S]",
                icon = Icons.Default.ArrowDownward,
                active = state.gutsAction == GutsAction.SLIDING,
                accentColor = DragonSilver,
                widthDp = if (isWide) 108 else 86,
                heightDp = if (isWide) 62 else 68,
                onPressedChange = onSlideChanged,
                modifier = Modifier.testTag("slide_button"),
            )

            TapActionPadButton(
                label = "JUMP",
                icon = Icons.Default.ArrowUpward,
                active = state.gutsAction == GutsAction.JUMPING || state.gutsAction == GutsAction.VAULTING,
                accentColor = CrimsonGlow,
                widthDp = if (isWide) 114 else 92,
                heightDp = if (isWide) 66 else 72,
                onTapDown = onJump,
                modifier = Modifier.testTag("jump_button"),
            )
        }
    }
}

@Composable
private fun HoldActionPadButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    accentColor: Color,
    widthDp: Int,
    heightDp: Int,
    onPressedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (active) accentColor.copy(alpha = 0.30f) else CharcoalIron.copy(alpha = 0.78f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (active) 2.5.dp else 1.5.dp, if (active) accentColor else accentColor.copy(alpha = 0.55f)),
        modifier = modifier
            .size(width = widthDp.dp, height = heightDp.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressedChange(true)
                    waitForUpOrCancellation()
                    onPressedChange(false)
                }
            },
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) BoneParchment else accentColor,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = BoneParchment,
            )
        }
    }
}

@Composable
private fun TapActionPadButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    accentColor: Color,
    widthDp: Int,
    heightDp: Int,
    onTapDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pressed by remember { mutableStateOf(false) }
    val highlighted = active || pressed
    Surface(
        color = if (highlighted) accentColor.copy(alpha = 0.32f) else CharcoalIron.copy(alpha = 0.78f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (highlighted) 2.5.dp else 1.5.dp, if (highlighted) accentColor else accentColor.copy(alpha = 0.55f)),
        modifier = modifier
            .size(width = widthDp.dp, height = heightDp.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onTapDown()
                    waitForUpOrCancellation()
                    pressed = false
                }
            },
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) BoneParchment else accentColor,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = BoneParchment,
            )
        }
    }
}

@Composable
private fun PauseOverlay(
    state: GameUiState,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    onTitle: () -> Unit,
) {
    val uiBtnColor = Color(state.uiButtonColorArgb)
    val uiBtnText = contrastTextFor(uiBtnColor)
    val uiBtnBorder = borderAccentFor(uiBtnColor)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EclipseObsidian.copy(alpha = 0.78f)),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CharcoalIron),
            border = BorderStroke(1.5.dp, uiBtnBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "ECLIPSE PAUSED",
                    style = MaterialTheme.typography.headlineMedium,
                    color = BoneParchment,
                )
                Text(
                    text = "Pursuer: ${state.currentPursuer.displayName} (Wave ${state.waveNumber})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = state.currentPursuer.accentColor.toCompose(),
                )
                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = uiBtnColor,
                        contentColor = uiBtnText,
                    ),
                    border = BorderStroke(1.5.dp, uiBtnBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("resume_button"),
                ) {
                    Text(stringResource(R.string.action_resume), style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenSettings,
                    border = BorderStroke(1.dp, uiBtnBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pause_settings_button"),
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = BoneParchment, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SETTINGS & THEME", style = MaterialTheme.typography.labelLarge, color = BoneParchment)
                }
                OutlinedButton(
                    onClick = onRestart,
                    border = BorderStroke(1.dp, DragonSilver),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pause_restart_button"),
                ) {
                    Text(stringResource(R.string.action_retry), style = MaterialTheme.typography.labelLarge, color = DragonSilver)
                }
                OutlinedButton(
                    onClick = onTitle,
                    border = BorderStroke(1.dp, ShadowSteel),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pause_title_button"),
                ) {
                    Text(stringResource(R.string.action_menu), style = MaterialTheme.typography.labelLarge, color = AshGrey)
                }
            }
        }
    }
}

@Composable
private fun GameOverOverlay(
    state: GameUiState,
    onRetry: () -> Unit,
    onTitle: () -> Unit,
) {
    val uiBtnColor = Color(state.uiButtonColorArgb)
    val uiBtnText = contrastTextFor(uiBtnColor)
    val uiBtnBorder = borderAccentFor(uiBtnColor)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EclipseObsidian.copy(alpha = 0.84f)),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CharcoalIron),
            border = BorderStroke(2.dp, uiBtnBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.label_game_over),
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrimsonGlow,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Fell to ${state.currentPursuer.displayName} on Wave ${state.waveNumber}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AshGrey,
                    textAlign = TextAlign.Center,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatCell("SOULS", "${state.score}", GoldBehelit)
                    StatCell("DISTANCE", "${state.distanceMeters}m", BoneParchment)
                    StatCell("ORBS", "+${state.runOrbsCollected}", CrimsonGlow)
                }

                if (state.score >= state.highScore && state.score > 0) {
                    Surface(
                        color = GoldBehelit.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, GoldBehelit),
                    ) {
                        Text(
                            text = "NEW HIGH SCORE RECORD: ${state.highScore}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBehelit,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }

                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = uiBtnColor,
                        contentColor = uiBtnText,
                    ),
                    border = BorderStroke(1.5.dp, uiBtnBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("retry_button"),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_retry), style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onTitle,
                    border = BorderStroke(1.dp, DragonSilver.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("gameover_title_button"),
                ) {
                    Text(stringResource(R.string.action_menu), style = MaterialTheme.typography.labelLarge, color = DragonSilver)
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = AshGrey)
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
    }
}

@Composable
private fun BestiaryScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onChallengePursuer: (PursuerType) -> Unit,
) {
    val monsterSkin = state.selectedMonsterSkin
    val uiBtnColor = Color(state.uiButtonColorArgb)
    val uiBtnText = contrastTextFor(uiBtnColor)
    val uiBtnBorder = borderAccentFor(uiBtnColor)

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
                .background(EclipseObsidian.copy(alpha = 0.86f)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .background(CharcoalIron, CircleShape)
                        .border(1.5.dp, uiBtnBorder, CircleShape)
                        .testTag("bestiary_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = BoneParchment,
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.action_bestiary),
                        style = MaterialTheme.typography.headlineMedium,
                        color = BoneParchment,
                    )
                    Text(
                        text = "Creatures shift every wave. Griffith · Femto is the deadliest.",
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
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
            ) {
                items(PursuerType.entries) { pursuer ->
                    val isGriffith = pursuer == PursuerType.GRIFFITH_FEMTO
                    val pursuerColor = pursuer.accentColor.toCompose()
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalIron.copy(alpha = 0.92f)),
                        border = BorderStroke(if (isGriffith) 2.dp else 1.dp, pursuerColor.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Live procedural pixel monster preview
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EclipseObsidian.copy(alpha = 0.85f))
                                    .border(1.dp, pursuerColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawPursuerArtwork(
                                        pursuer = pursuer,
                                        cx = size.width * 0.48f,
                                        groundY = size.height * 0.86f,
                                        unit = size.height * 0.72f,
                                        animPhase = 0.6f,
                                        monsterSkin = monsterSkin,
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = pursuer.displayName.uppercase(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = pursuerColor,
                                    )
                                    Surface(
                                        color = pursuerColor.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(4.dp),
                                    ) {
                                        Text(
                                            text = if (isGriffith) "HARDEST · TIER 6" else "TIER ${pursuer.difficultyRank}/6",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = pursuerColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "${pursuer.subtitle} · Attack: ${pursuer.attackName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BoneParchment,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = pursuer.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AshGrey,
                                )
                            }

                            Button(
                                onClick = { onChallengePursuer(pursuer) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isGriffith) FemtoViolet else uiBtnColor,
                                    contentColor = if (isGriffith) BoneParchment else uiBtnText,
                                ),
                                border = if (!isGriffith) BorderStroke(1.dp, uiBtnBorder) else null,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("challenge_${pursuer.name.lowercase()}"),
                            ) {
                                Text("FIGHT", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}
