package com.example.game.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.AfterimageGhost
import com.example.game.BerserkEngine
import com.example.game.GameUiState
import com.example.game.GutsAction
import com.example.game.GutsSkin
import com.example.game.ObstacleEntity
import com.example.game.ObstacleKind
import com.example.game.OrbEntity
import com.example.game.PlatformEntity
import com.example.game.PlatformKind
import com.example.game.WorldBiome
import com.example.ui.theme.BoneParchment
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.DragonFire
import com.example.ui.theme.DragonSilver
import com.example.ui.theme.EmeraldVenom
import com.example.ui.theme.FemtoGlow
import com.example.ui.theme.GoldBehelit
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawPlatforms(w: Float, h: Float, platforms: List<PlatformEntity>, state: GameUiState) {
    for (plat in platforms) {
        val left = plat.x * w
        val top = plat.y * h
        val width = plat.width * w
        val thickness = plat.thickness * h
        val px = (thickness / 4f).coerceAtLeast(3f)

        // Pixel drop shadow
        drawRect(
            color = Color.Black.copy(alpha = 0.4f),
            topLeft = Offset(left + px, top + thickness),
            size = Size(width - px, px),
        )

        val (topTrim, bodyA, bodyB, accent) = when (plat.kind) {
            PlatformKind.IRON_CATWALK -> listOf(GoldBehelit, Color(0xFF3E3846), Color(0xFF221E28), CrimsonBlood)
            PlatformKind.CRYSTAL_BRIDGE -> listOf(state.currentBiome.rimColor, Color(0xFF2B1C3D), Color(0xFF150E22), Color.White)
            PlatformKind.RUIN_LEDGE -> if (state.currentBiome == WorldBiome.ASTRAL_MIRE) {
                listOf(Color(0xFF478C56), Color(0xFF3A2C22), Color(0xFF211812), EmeraldVenom)
            } else {
                listOf(DragonSilver, Color(0xFF473E4D), Color(0xFF251F2A), Color(0xFF3C6E47))
            }
        }

        // Main chunky pixel-brick span
        drawRect(bodyB, Offset(left, top), Size(width, thickness))
        drawRect(topTrim, Offset(left, top), Size(width, px))

        val brickW = px * 3f
        var bx = left
        var idx = 0
        while (bx < left + width - px) {
            val bw = (brickW).coerceAtMost(left + width - bx - 2f)
            if (idx % 2 == 0) {
                drawRect(bodyA, Offset(bx + 2f, top + px), Size(bw, thickness - px * 2f))
            }
            // Hanging moss/vines or rivets underneath bridge
            if (idx % 3 == 0 && plat.kind == PlatformKind.RUIN_LEDGE) {
                drawRect(accent.copy(alpha = 0.75f), Offset(bx + px, top + thickness), Size(px, px * 1.4f))
            }
            bx += brickW + 2f
            idx++
        }
        drawRect(Color(0xFF0A080D), Offset(left, top), Size(width, thickness), style = Stroke(2f))
    }
}

internal fun DrawScope.drawOrbs(w: Float, h: Float, orbs: List<OrbEntity>) {
    for (orb in orbs) {
        val ox = orb.x * w
        val oy = orb.y * h
        val unit = minOf(w, h) * 0.055f
        val px = (unit / ORB_SPRITE.size).coerceAtLeast(2.2f)
        val sw = ORB_SPRITE[0].length * px
        val sh = ORB_SPRITE.size * px

        // Soft pulsing pixel halo
        val pulse = 0.55f + 0.35f * sin(orb.phase)
        drawRect(
            color = CrimsonGlow.copy(alpha = 0.28f * pulse),
            topLeft = Offset(ox - sw * 0.7f, oy - sh * 0.7f),
            size = Size(sw * 1.4f, sh * 1.4f),
        )
        drawPixelSprite(
            rows = ORB_SPRITE,
            palette = ORB_PALETTE,
            originX = ox - sw * 0.5f,
            originY = oy - sh * 0.5f,
            pixelSize = px,
        )
    }
}

internal fun DrawScope.drawObstacles(w: Float, h: Float, obstacles: List<ObstacleEntity>) {
    for (obs in obstacles) {
        val left = obs.x * w
        val width = obs.width * w
        val bottom = obs.bottomY * h
        val height = obs.height * h
        val top = bottom - height

        when (obs.kind) {
            ObstacleKind.IRON_SPIKES -> {
                // Biome-meaningful low hazard: carnivorous plants/briars, battlefield swords, magma flora, tendrils!
                val rows = when (obs.biome) {
                    WorldBiome.ASTRAL_MIRE -> PLANT_BRIAR_SPRITE
                    WorldBiome.CRYSTAL_DRAGON_KEEP -> MAGMA_CRYSTAL_SPRITE
                    WorldBiome.ECLIPSE_ABYSS -> ASTRAL_HANDS_SPRITE
                    else -> SWORD_THORN_SPRITE
                }
                val palette = obstaclePalette(obs.biome)
                val px = maxOf(width / rows[0].length, height / rows.size)
                val sw = rows[0].length * px
                val sh = rows.size * px
                drawPixelSprite(
                    rows = rows,
                    palette = palette,
                    originX = left + (width - sw) * 0.5f,
                    originY = bottom - sh,
                    pixelSize = px,
                )
            }

            ObstacleKind.TOMBSTONE_PILLAR -> {
                // Biome-meaningful tall vaultable monument / gnarled tree stump / totem
                val rows = when (obs.biome) {
                    WorldBiome.ASTRAL_MIRE -> STUMP_PILLAR_SPRITE
                    else -> MONUMENT_PILLAR_SPRITE
                }
                val palette = obstaclePalette(obs.biome)
                val px = (height / rows.size).coerceAtLeast(2.5f)
                val sw = rows[0].length * px
                drawPixelSprite(
                    rows = rows,
                    palette = palette,
                    originX = left + (width - sw) * 0.5f,
                    originY = top,
                    pixelSize = px,
                )
                if (!obs.vaulted) {
                    // Bright pixel vault-rim bar on top
                    drawRect(GoldBehelit.copy(alpha = 0.85f), Offset(left + 2f, top), Size(width - 4f, px * 0.8f))
                }
            }

            ObstacleKind.HANGING_CHAINS -> {
                // Overhead hanging strangler vines / iron gibbet arch (slide under!)
                val stemColor = when (obs.biome) {
                    WorldBiome.ASTRAL_MIRE, WorldBiome.CURSED_MOOR -> Color(0xFF284B2E)
                    WorldBiome.CRYSTAL_DRAGON_KEEP -> Color(0xFF4A251D)
                    else -> Color(0xFF484254)
                }
                val leafColor = when (obs.biome) {
                    WorldBiome.ASTRAL_MIRE -> EmeraldVenom
                    WorldBiome.CURSED_MOOR -> Color(0xFF477844)
                    WorldBiome.CRYSTAL_DRAGON_KEEP -> DragonFire
                    WorldBiome.ECLIPSE_ABYSS -> FemtoGlow
                    else -> GoldBehelit
                }
                val px = (width / 12f).coerceAtLeast(3f)
                // Pixelated hanging vine/chain stalks from ceiling
                var vy = 0f
                val canopyTop = bottom - height * 0.36f
                while (vy < canopyTop) {
                    drawRect(stemColor, Offset(left + width * 0.22f, vy), Size(px, px * 1.4f))
                    drawRect(stemColor, Offset(left + width * 0.72f, vy + px * 0.4f), Size(px, px * 1.4f))
                    if ((vy / px).toInt() % 3 == 0) {
                        drawRect(leafColor.copy(alpha = 0.75f), Offset(left + width * 0.22f - px * 0.6f, vy), Size(px * 0.8f, px * 0.8f))
                    }
                    vy += px * 2.1f
                }

                // Chunky pixel canopy cluster / iron arch block
                val rows = VINE_CANOPY_SPRITE
                val cpx = (width / rows[0].length).coerceAtLeast(2.5f)
                val ch = rows.size * cpx
                drawPixelSprite(
                    rows = rows,
                    palette = mapOf(
                        'k' to Color(0xFF09070C),
                        'v' to stemColor,
                        'l' to leafColor,
                        'r' to CrimsonGlow,
                        'g' to Color(0xFF241D2A),
                    ),
                    originX = left,
                    originY = bottom - ch,
                    pixelSize = cpx,
                )
            }
        }
    }
}

internal fun DrawScope.drawAfterimages(w: Float, h: Float, ghosts: List<AfterimageGhost>, skin: GutsSkin) {
    for (ghost in ghosts) {
        val alpha = (ghost.life / ghost.maxLife).coerceIn(0f, 1f) * 0.42f
        val gx = ghost.x * w
        val gy = ghost.y * h
        val unit = h * 0.19f
        val rows = when (ghost.action) {
            GutsAction.SLIDING -> GUTS_SLIDE
            GutsAction.DASHING -> GUTS_DASH
            else -> GUTS_JUMP
        }
        val px = (unit / 19f).coerceAtLeast(2.2f)
        val sw = rows[0].length * px
        val sh = rows.size * px
        rotate(degrees = ghost.flipAngleDeg, pivot = Offset(gx, gy - sh * 0.5f)) {
            drawPixelSprite(
                rows = rows,
                palette = gutsPalette(skin),
                originX = gx - sw * 0.5f,
                originY = gy - sh,
                pixelSize = px,
                alpha = alpha,
                tintOverlay = ghost.tint,
                tintStrength = 0.75f,
            )
        }
    }
}

internal fun DrawScope.drawGuts(w: Float, h: Float, state: GameUiState) {
    if (state.invulnTimer > 0f && ((state.invulnTimer * 18f).toInt() % 2 == 0)) {
        return
    }

    val gx = state.gutsX * w
    val gy = state.gutsY * h
    val unit = h * 0.195f

    // Pixelated shadow directly beneath Guts
    val shadowAnchorY = if (state.onPlatform) gy else BerserkEngine.GROUND_Y * h
    val heightOff = ((BerserkEngine.GROUND_Y - state.gutsY).coerceAtLeast(0f)) * h
    val shadowScale = if (state.onPlatform) 1f else (1f - heightOff / (h * 0.36f)).coerceIn(0.35f, 1f)
    drawRect(
        color = Color.Black.copy(alpha = 0.55f * shadowScale),
        topLeft = Offset(gx - unit * 0.32f * shadowScale, shadowAnchorY - 3f),
        size = Size(unit * 0.64f * shadowScale, 6f),
    )

    // Auto-Blocker Behelit Aegis Barrier (orbiting pixel shield when active!)
    if (state.autoBlockerRemainingSec > 0f) {
        val aegisR = unit * 0.78f
        val center = Offset(gx, gy - unit * 0.50f)
        drawRect(
            color = GoldBehelit.copy(alpha = 0.20f),
            topLeft = Offset(center.x - aegisR, center.y - aegisR * 0.75f),
            size = Size(aegisR * 2f, aegisR * 1.5f),
            style = Stroke(width = 3f),
        )
        for (i in 0..3) {
            val angle = state.runCycle * 0.9f + i * 1.57f
            val bx = center.x + cos(angle) * aegisR * 0.95f
            val by = center.y + sin(angle) * aegisR * 0.68f
            drawRect(GoldBehelit, Offset(bx - 4f, by - 4f), Size(8f, 8f))
            drawRect(CrimsonGlow, Offset(bx - 2f, by - 2f), Size(4f, 4f))
        }
    }

    drawGutsSprite(
        skin = state.selectedGutsSkin,
        action = state.gutsAction,
        isBlocking = state.isBlocking,
        parryWindowActive = state.isBlocking && state.blockHeldTime <= BerserkEngine.PARRY_WINDOW_SEC,
        cx = gx,
        groundY = gy,
        unit = unit,
        animPhase = state.runCycle,
        flipAngleDeg = state.flipAngleDeg,
    )
}

fun DrawScope.drawGutsPreview(
    skin: GutsSkin,
    cx: Float,
    groundY: Float,
    unit: Float,
    animPhase: Float,
) {
    drawGutsSprite(
        skin = skin,
        action = GutsAction.RUNNING,
        isBlocking = false,
        parryWindowActive = false,
        cx = cx,
        groundY = groundY,
        unit = unit,
        animPhase = animPhase,
        flipAngleDeg = 0f,
    )
}

private fun DrawScope.drawGutsSprite(
    skin: GutsSkin,
    action: GutsAction,
    isBlocking: Boolean,
    parryWindowActive: Boolean,
    cx: Float,
    groundY: Float,
    unit: Float,
    animPhase: Float,
    flipAngleDeg: Float,
) {
    val frameB = sin(animPhase) > 0f
    val rows = when {
        isBlocking -> GUTS_BLOCK
        action == GutsAction.DASHING -> GUTS_DASH
        action == GutsAction.SLIDING -> GUTS_SLIDE
        action == GutsAction.JUMPING || action == GutsAction.VAULTING -> GUTS_JUMP
        frameB -> GUTS_RUN_2
        else -> GUTS_RUN_1
    }

    val px = (unit / 19f).coerceAtLeast(2.2f)
    val sw = rows[0].length * px
    val sh = rows.size * px
    val pivot = Offset(cx, groundY - sh * 0.5f)

    rotate(degrees = flipAngleDeg, pivot = pivot) {
        if (action == GutsAction.DASHING) {
            for (i in 0..2) {
                drawRect(
                    color = skin.cloakAccent.copy(alpha = 0.55f),
                    topLeft = Offset(cx - sw * (0.9f + i * 0.25f), groundY - sh * (0.25f + i * 0.22f)),
                    size = Size(sw * 0.55f, px),
                )
            }
        }

        drawPixelSprite(
            rows = rows,
            palette = gutsPalette(skin),
            originX = cx - sw * 0.5f,
            originY = groundY - sh,
            pixelSize = px,
        )

        // Active Rear-Guard Dragonslayer Shield Flash behind Guts
        if (isBlocking) {
            val shieldColor = if (parryWindowActive) GoldBehelit else DragonSilver
            drawRect(
                color = shieldColor.copy(alpha = if (parryWindowActive) 0.90f else 0.55f),
                topLeft = Offset(cx - sw * 0.62f, groundY - sh * 1.04f),
                size = Size(px * 2.2f, sh * 1.02f),
            )
        }
    }
}

private fun gutsPalette(skin: GutsSkin): Map<Char, Color> = mapOf(
    'k' to Color(0xFF07060A),
    'h' to if (skin.visorHelm) skin.armorDark else Color(0xFF15121B),
    'w' to if (skin.visorHelm) skin.armorLight else Color(0xFFF0E8DA),
    's' to if (skin.visorHelm) skin.armorDark else Color(0xFFDABEA8),
    'e' to skin.eyeColor,
    'c' to skin.cloakDark,
    'r' to skin.cloakAccent,
    'a' to skin.armorDark,
    'm' to skin.armorLight,
    'b' to skin.swordBlade,
    'd' to Color(0xFF393F4D),
    'g' to GoldBehelit,
)

private fun obstaclePalette(biome: WorldBiome): Map<Char, Color> = when (biome) {
    WorldBiome.ASTRAL_MIRE -> mapOf(
        'k' to Color(0xFF070908),
        'g' to Color(0xFF285934),
        'l' to EmeraldVenom,
        's' to Color(0xFF4D3826),
        'r' to CrimsonGlow,
        'w' to BoneParchment,
    )
    WorldBiome.CRYSTAL_DRAGON_KEEP -> mapOf(
        'k' to Color(0xFF0A0505),
        'g' to Color(0xFF702116),
        'l' to DragonFire,
        's' to Color(0xFF381E1A),
        'r' to GoldBehelit,
        'w' to BoneParchment,
    )
    WorldBiome.ECLIPSE_ABYSS -> mapOf(
        'k' to Color(0xFF06040D),
        'g' to Color(0xFF3B1E5C),
        'l' to FemtoGlow,
        's' to Color(0xFF211433),
        'r' to CrimsonGlow,
        'w' to BoneParchment,
    )
    WorldBiome.TOWER_OF_CONVICTION -> mapOf(
        'k' to Color(0xFF090708),
        'g' to Color(0xFF4F3E34),
        'l' to GoldBehelit,
        's' to Color(0xFF2E2628),
        'r' to DragonFire,
        'w' to DragonSilver,
    )
    WorldBiome.CURSED_MOOR -> mapOf(
        'k' to Color(0xFF08060A),
        'g' to Color(0xFF2F5234),
        'l' to DragonSilver,
        's' to Color(0xFF342A38),
        'r' to CrimsonGlow,
        'w' to BoneParchment,
    )
}

// --- 16-BIT GUTS PIXEL SPRITES (Chunky Armored Black Swordsman) ---

private val GUTS_RUN_1 = arrayOf(
    "..kk......kkwhkk..",
    ".kbbk....khhhhhkk.",
    ".kbbdk...khhshhsk.",
    "..kbbdk..khsssehk.",
    "..kkbbdk.kksssskk.",
    "...kbbdkkkmmmmmmk.",
    "..kkccbbkmaaaammmk",
    ".kccccrbbkmaaaamk.",
    "kccccccrbbkmmammk.",
    "kcccccccrkmaaaaamk",
    "kccccrrcckmaaaamk.",
    ".kccckkcckmaaaak..",
    "..kkk..kkmaaaamk..",
    ".......kmmakkmamk.",
    "......kmmk..kmmmk.",
    ".....kmmk....kmmk.",
    "....kddk......kddk",
    "....kkkk......kkkk",
)

private val GUTS_RUN_2 = arrayOf(
    ".................. ",
    "..kk......kkwhkk..",
    ".kbbk....khhhhhkk.",
    ".kbbdk...khhshhsk.",
    "..kbbdk..khsssehk.",
    "..kkbbdk.kksssskk.",
    "...kbbdkkkmmmmmmk.",
    "..kkccbbkmaaaammmk",
    ".kccccrbbkmaaaamk.",
    "kccccccrbbkmmammk.",
    "kcccccccrkmaaaaamk",
    "kccccrrcckmaaaamk.",
    ".kccckkcckmaaaak..",
    "..kkk..kkmaaaamk..",
    "........kmmakmmk..",
    "........kmmkkmmk..",
    "........kddkkddk..",
    "........kkkkkkkk..",
)

private val GUTS_JUMP = arrayOf(
    "..kk......kkwhkk..",
    ".kbbk....khhhhhkk.",
    ".kbbdk...khhshhsk.",
    "..kbbdk..khsssehk.",
    "..kkbbdk.kksssskk.",
    "...kbbdkkkmmmmmmk.",
    ".kkcccbbkmaaaammmk",
    "kcccccrbbkmaaaamk.",
    "kccccccrbbkmmammk.",
    ".kccccccrkmaaaaamk",
    "..kccrrcckmaaaamk.",
    "...kkkcckkmaaaak..",
    "......kmmkmaamk...",
    ".....kmmk..kmmmk..",
    "....kddk....kddk..",
    "....kkkk....kkkk..",
    "..................",
    "..................",
)

private val GUTS_SLIDE = arrayOf(
    "......kkwhkk............",
    ".....khhhhhkk...........",
    "....khhshhsek...........",
    ".kkkkkksssskk...........",
    "kbbbbbbmmmmmmkkkk.......",
    "kddbbbbmaaaaaammmkk.....",
    ".kkccccmaaaaaaammmmk....",
    "..kccrrmaaaaaaaaammddk..",
    "...kkkkmaaaaaaaaaamddk..",
    "......kkkkkkkkkkkkkkkk..",
)

private val GUTS_BLOCK = arrayOf(
    "..kk......kkwhkk....",
    ".kbbk....khhhhhkk...",
    ".kbbk....khhshhsk...",
    ".kbbk....khsssehk...",
    ".kbbk....kksssskk...",
    ".kbbk...kkmmmmmmk...",
    ".kbbk..kccmaaaammmk.",
    "kgbbgk.kccmaaaamk...",
    ".kbbk..kccrmmammk...",
    ".kbbk..kccmaaaaamk..",
    ".kbbk..kccmaaaamk...",
    ".kddk...kccaaaak....",
    ".kddk....kmaaamk....",
    ".kkkk....kmmkmmk....",
    "........kmmk.kmmk...",
    "........kmmk.kmmk...",
    "........kddk.kddk...",
    "........kkkk.kkkk...",
)

private val GUTS_DASH = arrayOf(
    "........kkwhkk..........",
    ".......khhhhhkk.........",
    "......khhshhsek.........",
    ".kkkk.kksssskk..........",
    "kcccckkmmmmmmkkkkbbbbbbk",
    "kcccrccmaaaaaammmgbbbbdk",
    ".kccrccmaaaaaammmkddddkk",
    "..kkkccmaaaaaamk........",
    "....kmmmaaaaamk.........",
    "...kmmk...kmmmk.........",
    "..kddk.....kddk.........",
    "..kkkk.....kkkk.........",
)

// --- CRYING ORB (BEHELIT TEAR ORB) ---

private val ORB_SPRITE = arrayOf(
    "...kkkk...",
    "..kggggk..",
    ".kgrrrrgk.",
    "kgrrwwrrgk",
    "kgrkrrkrgk",
    "kgrrrrrrgk",
    "kgbbggbbgk",
    ".kgrrrrgk.",
    "..kggggk..",
    "...kbbk...",
    "...kbbk...",
)

private val ORB_PALETTE = mapOf(
    'k' to Color(0xFF09060C),
    'g' to GoldBehelit,
    'r' to CrimsonGlow,
    'w' to BoneParchment,
    'b' to Color(0xFF70D6FF), // Crying tear droplets!
)

// --- BIOME-COHESIVE OBSTACLE PIXEL SPRITES (PLANTS, BRIARS, SWORDS, MONUMENTS, CANOPIES) ---

private val PLANT_BRIAR_SPRITE = arrayOf(
    "....kk......kk....",
    "...kllk....kllk...",
    "..klrrk....krrlk..",
    ".kllggk.kk.kggllk.",
    ".kggglkklrkklgggk.",
    "kgggggllggllgggggk",
    "kssggssggggssggssk",
    "kssssssssssssssssk",
    ".kkkkkkkkkkkkkkkk.",
)

private val SWORD_THORN_SPRITE = arrayOf(
    ".....kk....kk.....",
    "....kllk..kllk....",
    "..kkklwk..kwlkkk..",
    ".krrklwk..kwlkrrk.",
    ".kllksskkkksskllk.",
    "kgggkllkssklgkgggk",
    "kgggssggssggssgggk",
    "kssssssssssssssssk",
    ".kkkkkkkkkkkkkkkk.",
)

private val MAGMA_CRYSTAL_SPRITE = arrayOf(
    "......kk..kk......",
    ".....kllkkrrk.....",
    "..kk.kllkkrrk.kk..",
    ".kllkklrkkrlkkllk.",
    ".klrkklrkkrlkklrk.",
    "kssggggggggggggssk",
    "kssssssssssssssssk",
    ".kkkkkkkkkkkkkkkk.",
)

private val ASTRAL_HANDS_SPRITE = arrayOf(
    "..kk...kk...kk....",
    ".kllk.kwwk.kllk...",
    ".klgk.klgk.klgk...",
    "kgggk.kggk.kgggk..",
    "kssgkkssgkkssggk..",
    "ksssssssssssssssk.",
    ".kkkkkkkkkkkkkkkk.",
)

private val MONUMENT_PILLAR_SPRITE = arrayOf(
    "..kkkkkkkkkk..",
    ".kggggggggggk.",
    ".kggwwggwwggk.",
    ".kggggrrggggk.",
    ".kgggrrrrgggk.",
    ".kggggrrggggk.",
    ".kssggssggssk.",
    "kssssssssssssk",
    "kssggssssggssk",
    "kssssssssssssk",
    ".kkkkkkkkkkkk.",
)

private val STUMP_PILLAR_SPRITE = arrayOf(
    "..kkkkkkkkkk..",
    ".kllggggggllk.",
    ".kggggggggggk.",
    ".kssggllggssk.",
    ".kssgllllgssk.",
    ".kssggssggssk.",
    "kssssssssssssk",
    "kssllssssllssk",
    "kssssssssssssk",
    ".kkkkkkkkkkkk.",
)

private val VINE_CANOPY_SPRITE = arrayOf(
    "kkkkkkkkkkkkkkkk",
    "kvvvllllvvvvllvk",
    "kggvvvvvvvvvvggk",
    "kllggvvrrvvggllk",
    ".kkllkkrkkkllkk.",
    "...kk..kk..kk...",
)
