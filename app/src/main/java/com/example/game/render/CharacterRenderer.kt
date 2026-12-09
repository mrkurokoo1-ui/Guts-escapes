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
import com.example.game.shared.GameColor
import com.example.game.shared.PixelSpriteBank
import com.example.game.toCompose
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

        drawRect(
            color = Color.Black.copy(alpha = 0.4f),
            topLeft = Offset(left + px, top + thickness),
            size = Size(width - px, px),
        )

        val (topTrim, bodyA, bodyB, accent) = when (plat.kind) {
            PlatformKind.IRON_CATWALK -> listOf(GoldBehelit, Color(0xFF3E3846), Color(0xFF221E28), CrimsonBlood)
            PlatformKind.CRYSTAL_BRIDGE -> listOf(state.currentBiome.rimColor.toCompose(), Color(0xFF2B1C3D), Color(0xFF150E22), Color.White)
            PlatformKind.RUIN_LEDGE -> if (state.currentBiome == WorldBiome.ASTRAL_MIRE) {
                listOf(Color(0xFF478C56), Color(0xFF3A2C22), Color(0xFF211812), EmeraldVenom)
            } else {
                listOf(DragonSilver, Color(0xFF473E4D), Color(0xFF251F2A), Color(0xFF3C6E47))
            }
        }

        drawRect(bodyB, Offset(left, top), Size(width, thickness))
        drawRect(topTrim, Offset(left, top), Size(width, px))

        val brickW = px * 3f
        var bx = left
        var idx = 0
        while (bx < left + width - px) {
            val bw = brickW.coerceAtMost(left + width - bx - 2f)
            if (idx % 2 == 0) {
                drawRect(bodyA, Offset(bx + 2f, top + px), Size(bw, thickness - px * 2f))
            }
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
    val sprite = PixelSpriteBank.orbSprite()
    for (orb in orbs) {
        val ox = orb.x * w
        val oy = orb.y * h
        val unit = minOf(w, h) * 0.052f
        val px = (unit / sprite.rows.size).coerceAtLeast(2.0f)
        val sw = sprite.rows[0].length * px
        val sh = sprite.rows.size * px

        val pulse = 0.55f + 0.35f * sin(orb.phase)
        drawRect(
            color = CrimsonGlow.copy(alpha = 0.28f * pulse),
            topLeft = Offset(ox - sw * 0.7f, oy - sh * 0.7f),
            size = Size(sw * 1.4f, sh * 1.4f),
        )
        drawPixelSprite(
            rows = sprite.rows,
            palette = sprite.palette,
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
                val sprite = PixelSpriteBank.obstacleSprite(obs.kind, obs.biome)
                val px = maxOf(width / sprite.rows[0].length, height / sprite.rows.size)
                val sw = sprite.rows[0].length * px
                val sh = sprite.rows.size * px
                drawPixelSprite(
                    rows = sprite.rows,
                    palette = sprite.palette,
                    originX = left + (width - sw) * 0.5f,
                    originY = bottom - sh,
                    pixelSize = px,
                )
            }

            ObstacleKind.TOMBSTONE_PILLAR -> {
                val sprite = PixelSpriteBank.obstacleSprite(obs.kind, obs.biome)
                val px = (height / sprite.rows.size).coerceAtLeast(2.2f)
                val sw = sprite.rows[0].length * px
                drawPixelSprite(
                    rows = sprite.rows,
                    palette = sprite.palette,
                    originX = left + (width - sw) * 0.5f,
                    originY = top,
                    pixelSize = px,
                )
                if (!obs.vaulted) {
                    drawRect(GoldBehelit.copy(alpha = 0.85f), Offset(left + 2f, top), Size(width - 4f, px * 0.8f))
                }
            }

            ObstacleKind.HANGING_CHAINS -> {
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
                val px = (width / 12f).coerceAtLeast(2.5f)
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

                val sprite = PixelSpriteBank.obstacleSprite(obs.kind, obs.biome)
                val cpx = (width / sprite.rows[0].length).coerceAtLeast(2.2f)
                val ch = sprite.rows.size * cpx
                drawPixelSprite(
                    rows = sprite.rows,
                    palette = mapOf(
                        'k' to GameColor(0xFF09070CL),
                        'v' to GameColor(stemColor.value.toLong() ushr 32),
                        'l' to GameColor(leafColor.value.toLong() ushr 32),
                        'r' to com.example.game.shared.GameColors.CrimsonGlow,
                        'g' to GameColor(0xFF241D2AL),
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
    val palette = PixelSpriteBank.gutsPalette(skin)
    for (ghost in ghosts) {
        val alpha = (ghost.life / ghost.maxLife).coerceIn(0f, 1f) * 0.42f
        val gx = ghost.x * w
        val gy = ghost.y * h
        val unit = h * 0.140f
        val rows = PixelSpriteBank.gutsSprite(
            skin = skin,
            action = if (ghost.action == GutsAction.SLIDING || ghost.action == GutsAction.DASHING) ghost.action else GutsAction.JUMPING,
            isBlocking = false,
            frameB = false,
        )
        val px = (unit * 1.38f / 101f).coerceAtLeast(0.8f)
        val sw = rows[0].length * px
        val sh = rows.size * px
        rotate(degrees = ghost.flipAngleDeg, pivot = Offset(gx, gy - sh * 0.5f)) {
            drawPixelSprite(
                rows = rows,
                palette = palette,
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
    // Compact high-res Blasphemous scale matching engine hitbox while revealing crisp pixel art
    val unit = h * 0.140f

    val shadowAnchorY = if (state.onPlatform) gy else BerserkEngine.GROUND_Y * h
    val heightOff = ((BerserkEngine.GROUND_Y - state.gutsY).coerceAtLeast(0f)) * h
    val shadowScale = if (state.onPlatform) 1f else (1f - heightOff / (h * 0.36f)).coerceIn(0.35f, 1f)
    drawRect(
        color = Color.Black.copy(alpha = 0.55f * shadowScale),
        topLeft = Offset(gx - unit * 0.38f * shadowScale, shadowAnchorY - 3f),
        size = Size(unit * 0.76f * shadowScale, 5f),
    )

    if (state.autoBlockerRemainingSec > 0f) {
        val aegisR = unit * 0.85f
        val center = Offset(gx, gy - unit * 0.50f)
        drawRect(
            color = GoldBehelit.copy(alpha = 0.20f),
            topLeft = Offset(center.x - aegisR, center.y - aegisR * 0.75f),
            size = Size(aegisR * 2f, aegisR * 1.5f),
            style = Stroke(width = 2.5f),
        )
        for (i in 0..3) {
            val angle = state.runCycle * 0.9f + i * 1.57f
            val bx = center.x + cos(angle) * aegisR * 0.95f
            val by = center.y + sin(angle) * aegisR * 0.68f
            drawRect(GoldBehelit, Offset(bx - 3.5f, by - 3.5f), Size(7f, 7f))
            drawRect(CrimsonGlow, Offset(bx - 1.5f, by - 1.5f), Size(3f, 3f))
        }
    }

    drawGutsSprite(
        skin = state.selectedGutsSkin,
        action = state.gutsAction,
        isBlocking = state.isBlocking,
        parryWindowActive = state.isBlocking && state.blockHeldTime <= BerserkEngine.PARRY_WINDOW_SEC,
        cx = gx,
        groundY = gy,
        pixelSize = (unit * 1.38f / 101f).coerceAtLeast(0.8f),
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
        pixelSize = (unit / 101f).coerceAtLeast(0.55f),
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
    pixelSize: Float,
    animPhase: Float,
    flipAngleDeg: Float,
) {
    val frameB = sin(animPhase) > 0f
    val rows = PixelSpriteBank.gutsSprite(skin, action, isBlocking, frameB)
    val sw = rows[0].length * pixelSize
    val sh = rows.size * pixelSize
    val pivot = Offset(cx, groundY - sh * 0.5f)

    rotate(degrees = flipAngleDeg, pivot = pivot) {
        if (action == GutsAction.DASHING) {
            val accentColor = skin.cloakAccent.toCompose()
            for (i in 0..2) {
                drawRect(
                    color = accentColor.copy(alpha = 0.55f),
                    topLeft = Offset(cx - sw * (0.85f + i * 0.22f), groundY - sh * (0.25f + i * 0.22f)),
                    size = Size(sw * 0.5f, pixelSize * 2f),
                )
            }
        }

        drawPixelSprite(
            rows = rows,
            palette = PixelSpriteBank.gutsPalette(skin),
            originX = cx - sw * 0.5f,
            originY = groundY - sh,
            pixelSize = pixelSize,
        )

        if (isBlocking && parryWindowActive) {
            drawRect(
                color = GoldBehelit.copy(alpha = 0.55f),
                topLeft = Offset(cx - sw * 0.42f, groundY - sh * 0.92f),
                size = Size(pixelSize * 3f, sh * 0.86f),
            )
        }
    }
}
