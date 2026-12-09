package com.example.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.render.drawGutsPreview
import com.example.game.render.drawPursuerArtwork
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.borderAccentFor
import com.example.ui.theme.contrastTextFor
import com.example.ui.theme.AshGrey
import com.example.ui.theme.BoneParchment
import com.example.ui.theme.CharcoalIron
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.DragonSilver
import com.example.ui.theme.EclipseObsidian
import com.example.ui.theme.FemtoGlow
import com.example.ui.theme.FemtoViolet
import com.example.ui.theme.GoldBehelit
import com.example.ui.theme.ShadowSteel

@Composable
fun ArmoryScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onBuyAutoBlocker: (Float, Int) -> Unit,
    onSelectOrBuyGutsSkin: (GutsSkin) -> Unit,
    onSelectOrBuyMonsterSkin: (MonsterSkin) -> Unit,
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
                .background(EclipseObsidian.copy(alpha = 0.86f)),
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
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(CharcoalIron, CircleShape)
                            .border(1.5.dp, uiBtnBorder, CircleShape)
                            .testTag("armory_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = BoneParchment,
                        )
                    }
                    Column {
                        Text(
                            text = "BEHELIT SHRINE & SKINS",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BoneParchment,
                        )
                        Text(
                            text = "Spend Crying Orbs on Auto-Blocker & Pixel Skins",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AshGrey,
                        )
                    }
                }

                CryingOrbPill(orbs = state.cryingOrbs)
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                // SECTION 1: AUTO-BLOCKER ABILITY
                item {
                    Text(
                        text = "AEGIS AUTO-BLOCKER ABILITY",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBehelit,
                    )
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalIron.copy(alpha = 0.94f)),
                        border = BorderStroke(1.5.dp, GoldBehelit.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Default.Shield, contentDescription = null, tint = GoldBehelit)
                                    Column {
                                        Text(
                                            text = "Behelit Auto-Blocker",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = BoneParchment,
                                        )
                                        Text(
                                            text = "Automatically parries & reflects incoming monster shots during combat.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = AshGrey,
                                        )
                                    }
                                }
                            }

                            if (state.autoBlockerRemainingSec > 0f) {
                                Surface(
                                    color = GoldBehelit.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, GoldBehelit),
                                ) {
                                    Text(
                                        text = "ACTIVE REMAINING: ${formatTimer(state.autoBlockerRemainingSec)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldBehelit,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                val canBuy2 = state.cryingOrbs >= GameUiState.AUTO_BLOCK_2_MIN_COST
                                Button(
                                    onClick = {
                                        onBuyAutoBlocker(
                                            GameUiState.AUTO_BLOCK_2_MIN_SEC,
                                            GameUiState.AUTO_BLOCK_2_MIN_COST,
                                        )
                                    },
                                    enabled = canBuy2,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = uiBtnColor,
                                        contentColor = uiBtnText,
                                    ),
                                    border = BorderStroke(1.dp, uiBtnBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("buy_autoblocker_2min"),
                                ) {
                                    Text(
                                        text = "2 MIN · ${GameUiState.AUTO_BLOCK_2_MIN_COST} ORBS",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    )
                                }

                                val canBuy5 = state.cryingOrbs >= GameUiState.AUTO_BLOCK_5_MIN_COST
                                Button(
                                    onClick = {
                                        onBuyAutoBlocker(
                                            GameUiState.AUTO_BLOCK_5_MIN_SEC,
                                            GameUiState.AUTO_BLOCK_5_MIN_COST,
                                        )
                                    },
                                    enabled = canBuy5,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = FemtoViolet,
                                        contentColor = BoneParchment,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("buy_autoblocker_5min"),
                                ) {
                                    Text(
                                        text = "5 MIN · ${GameUiState.AUTO_BLOCK_5_MIN_COST} ORBS",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    )
                                }
                            }
                        }
                    }
                }

                // SECTION 2: GUTS PIXEL SKINS
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "GUTS PIXEL SKINS",
                        style = MaterialTheme.typography.labelLarge,
                        color = CrimsonGlow,
                    )
                }
                items(GutsSkin.entries) { skin ->
                    val unlocked = skin in state.unlockedGutsSkins
                    val equipped = skin == state.selectedGutsSkin
                    val canBuy = state.cryingOrbs >= skin.orbCost
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalIron.copy(alpha = 0.92f)),
                        border = BorderStroke(if (equipped) 2.dp else 1.dp, if (equipped) GoldBehelit else ShadowSteel),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EclipseObsidian)
                                    .border(1.dp, skin.cloakAccent.toCompose().copy(alpha = 0.6f), RoundedCornerShape(8.dp)),
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawGutsPreview(
                                        skin = skin,
                                        cx = size.width * 0.5f,
                                        groundY = size.height * 0.88f,
                                        unit = size.height * 0.74f,
                                        animPhase = 0.3f,
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(skin.displayName, style = MaterialTheme.typography.titleLarge, color = BoneParchment)
                                Text(skin.description, style = MaterialTheme.typography.bodyMedium, color = AshGrey)
                            }

                            if (equipped) {
                                OutlinedButton(
                                    onClick = {},
                                    border = BorderStroke(1.dp, GoldBehelit),
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = GoldBehelit, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("EQUIPPED", style = MaterialTheme.typography.labelSmall, color = GoldBehelit)
                                }
                            } else {
                                Button(
                                    onClick = { onSelectOrBuyGutsSkin(skin) },
                                    enabled = unlocked || canBuy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (unlocked) DragonSilver else uiBtnColor,
                                        contentColor = if (unlocked) EclipseObsidian else uiBtnText,
                                    ),
                                    border = if (!unlocked) BorderStroke(1.dp, uiBtnBorder) else null,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("guts_skin_${skin.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = if (unlocked) "EQUIP" else "${skin.orbCost} ORBS",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                }

                // SECTION 3: MONSTER PIXEL SKINS
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "APOSTLE MONSTER SKINS",
                        style = MaterialTheme.typography.labelLarge,
                        color = FemtoGlow,
                    )
                }
                items(MonsterSkin.entries) { skin ->
                    val unlocked = skin in state.unlockedMonsterSkins
                    val equipped = skin == state.selectedMonsterSkin
                    val canBuy = state.cryingOrbs >= skin.orbCost
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalIron.copy(alpha = 0.92f)),
                        border = BorderStroke(if (equipped) 2.dp else 1.dp, if (equipped) FemtoGlow else ShadowSteel),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EclipseObsidian)
                                    .border(
                                        1.dp,
                                        (skin.accentOverride?.toCompose() ?: CrimsonGlow).copy(alpha = 0.6f),
                                        RoundedCornerShape(8.dp),
                                    ),
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawPursuerArtwork(
                                        pursuer = state.startingPursuer,
                                        cx = size.width * 0.5f,
                                        groundY = size.height * 0.88f,
                                        unit = size.height * 0.72f,
                                        animPhase = 0.4f,
                                        monsterSkin = skin,
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(skin.displayName, style = MaterialTheme.typography.titleLarge, color = BoneParchment)
                                Text(skin.description, style = MaterialTheme.typography.bodyMedium, color = AshGrey)
                            }

                            if (equipped) {
                                OutlinedButton(
                                    onClick = {},
                                    border = BorderStroke(1.dp, FemtoGlow),
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = FemtoGlow, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("EQUIPPED", style = MaterialTheme.typography.labelSmall, color = FemtoGlow)
                                }
                            } else {
                                Button(
                                    onClick = { onSelectOrBuyMonsterSkin(skin) },
                                    enabled = unlocked || canBuy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (unlocked) DragonSilver else FemtoViolet,
                                        contentColor = if (unlocked) EclipseObsidian else BoneParchment,
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("monster_skin_${skin.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = if (unlocked) "EQUIP" else "${skin.orbCost} ORBS",
                                        style = MaterialTheme.typography.labelLarge,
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

@Composable
fun CryingOrbPill(orbs: Int, modifier: Modifier = Modifier) {
    Surface(
        color = CharcoalIron.copy(alpha = 0.88f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, CrimsonGlow.copy(alpha = 0.7f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Default.WaterDrop,
                contentDescription = "Crying Orbs",
                tint = CrimsonGlow,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "$orbs",
                style = MaterialTheme.typography.titleMedium,
                color = BoneParchment,
            )
        }
    }
}

fun formatTimer(seconds: Float): String {
    val total = seconds.toInt().coerceAtLeast(0)
    val mins = total / 60
    val secs = total % 60
    return "%d:%02d".format(mins, secs)
}
