package com.example.game.render

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.AfterimageGhost
import com.example.game.BerserkEngine
import com.example.game.GameUiState
import com.example.game.GutsAction
import com.example.game.ObstacleEntity
import com.example.game.ObstacleKind
import com.example.game.PlatformEntity
import com.example.game.PlatformKind
import com.example.ui.theme.BoneParchment
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.DragonSilver
import com.example.ui.theme.EmeraldVenom
import com.example.ui.theme.FemtoGlow
import com.example.ui.theme.GoldBehelit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawPlatforms(w: Float, h: Float, platforms: List<PlatformEntity>, state: GameUiState) {
    for (plat in platforms) {
        val left = plat.x * w
        val top = plat.y * h
        val width = plat.width * w
        val thickness = plat.thickness * h

        // Drop shadow beneath platform
        drawRect(
            color = Color.Black.copy(alpha = 0.35f),
            topLeft = Offset(left + 4f, top + thickness),
            size = Size(width - 4f, 8f),
        )

        when (plat.kind) {
            PlatformKind.RUIN_LEDGE -> {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF473C4B), Color(0xFF211B24)),
                        startY = top,
                        endY = top + thickness,
                    ),
                    topLeft = Offset(left, top),
                    size = Size(width, thickness),
                    cornerRadius = CornerRadius(5f, 5f),
                )
                // Bright walkable top ledge highlight
                drawLine(
                    color = DragonSilver.copy(alpha = 0.72f),
                    start = Offset(left + 4f, top + 1.5f),
                    end = Offset(left + width - 4f, top + 1.5f),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round,
                )
                // Cracked stone masonry joints
                val segments = 3
                for (i in 1 until segments) {
                    val jx = left + width * (i.toFloat() / segments)
                    drawLine(Color(0xFF141017), Offset(jx, top + 2f), Offset(jx - 3f, top + thickness - 2f), 2f)
                }
            }

            PlatformKind.IRON_CATWALK -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF3B3642), Color(0xFF1A171F)),
                        startY = top,
                        endY = top + thickness,
                    ),
                    topLeft = Offset(left, top),
                    size = Size(width, thickness),
                )
                drawLine(GoldBehelit.copy(alpha = 0.75f), Offset(left, top + 1.5f), Offset(left + width, top + 1.5f), 2.5f)
                // Rivets & truss zig-zag
                val steps = 5
                val sw = width / steps
                for (i in 0 until steps) {
                    val sx = left + i * sw
                    drawLine(Color(0xFF595062), Offset(sx, top + thickness), Offset(sx + sw * 0.5f, top + 3f), 2f)
                    drawLine(Color(0xFF595062), Offset(sx + sw * 0.5f, top + 3f), Offset(sx + sw, top + thickness), 2f)
                }
            }

            PlatformKind.CRYSTAL_BRIDGE -> {
                val bridgeColor = state.currentBiome.rimColor
                val bridgePath = Path().apply {
                    moveTo(left + 6f, top)
                    lineTo(left + width - 6f, top)
                    lineTo(left + width, top + thickness * 0.55f)
                    lineTo(left + width - 12f, top + thickness)
                    lineTo(left + 12f, top + thickness)
                    lineTo(left, top + thickness * 0.55f)
                    close()
                }
                drawPath(
                    bridgePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF2B1C3D), Color(0xFF120B1C)),
                        startY = top,
                        endY = top + thickness,
                    ),
                )
                drawPath(bridgePath, bridgeColor.copy(alpha = 0.85f), style = Stroke(2.2f))
                drawLine(Color.White.copy(alpha = 0.7f), Offset(left + 8f, top + 2f), Offset(left + width - 8f, top + 2f), 2f)
            }
        }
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
                // Dark timber/iron base block
                drawRoundRect(
                    color = Color(0xFF211920),
                    topLeft = Offset(left - 3f, bottom - height * 0.22f),
                    size = Size(width + 6f, height * 0.22f),
                    cornerRadius = CornerRadius(3f, 3f),
                )
                val spikeCount = 3
                val sw = width / spikeCount
                for (i in 0 until spikeCount) {
                    val sx = left + i * sw
                    val path = Path().apply {
                        moveTo(sx, bottom - height * 0.14f)
                        lineTo(sx + sw * 0.5f, top)
                        lineTo(sx + sw, bottom - height * 0.14f)
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.horizontalGradient(
                            colors = listOf(DragonSilver, Color(0xFF473E4B), Color(0xFF201A24)),
                            startX = sx,
                            endX = sx + sw,
                        ),
                    )
                    // Metallic edge & blood-tipped highlight
                    drawLine(
                        color = CrimsonGlow.copy(alpha = 0.85f),
                        start = Offset(sx + sw * 0.5f, top),
                        end = Offset(sx + sw * 0.38f, top + height * 0.24f),
                        strokeWidth = 2.2f,
                        cap = StrokeCap.Round,
                    )
                    drawPath(path, CrimsonBlood.copy(alpha = 0.65f), style = Stroke(width = 1.6f))
                }
            }

            ObstacleKind.TOMBSTONE_PILLAR -> {
                val stonePath = Path().apply {
                    moveTo(left + 3f, bottom)
                    lineTo(left, top + height * 0.18f)
                    lineTo(left + width * 0.22f, top)
                    lineTo(left + width * 0.84f, top + height * 0.06f)
                    lineTo(left + width, top + height * 0.20f)
                    lineTo(left + width - 2f, bottom)
                    close()
                }
                drawPath(
                    stonePath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF3D3445), Color(0xFF221C27)),
                        startX = left,
                        endX = left + width,
                    ),
                )
                drawPath(stonePath, DragonSilver.copy(alpha = 0.5f), style = Stroke(2f))

                // Vault-edge rim glow on top so players know they can vault off it!
                if (!obs.vaulted) {
                    drawLine(
                        color = GoldBehelit.copy(alpha = 0.75f),
                        start = Offset(left + width * 0.22f, top + 1.5f),
                        end = Offset(left + width * 0.82f, top + height * 0.06f),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round,
                    )
                }

                // Glowing red Brand of Sacrifice glyph carved on pillar
                val cx = left + width * 0.48f
                val cy = top + height * 0.52f
                drawLine(CrimsonGlow, Offset(cx, cy - 13f), Offset(cx, cy + 13f), strokeWidth = 2.4f)
                drawLine(CrimsonGlow, Offset(cx - 8f, cy - 5f), Offset(cx + 8f, cy + 4f), strokeWidth = 2f)
                drawLine(CrimsonGlow, Offset(cx + 8f, cy - 5f), Offset(cx - 8f, cy + 4f), strokeWidth = 2f)
            }

            ObstacleKind.HANGING_CHAINS -> {
                val c1 = left + width * 0.22f
                val c2 = left + width * 0.78f
                val cageTop = bottom - height * 0.34f
                // Linked chain rings
                val linkStep = 14f
                var ly = 0f
                while (ly < cageTop) {
                    drawOval(
                        color = Color(0xFF6B6378),
                        topLeft = Offset(c1 - 3.5f, ly),
                        size = Size(7f, 11f),
                        style = Stroke(2.4f),
                    )
                    drawOval(
                        color = Color(0xFF6B6378),
                        topLeft = Offset(c2 - 3.5f, ly + 4f),
                        size = Size(7f, 11f),
                        style = Stroke(2.4f),
                    )
                    ly += linkStep
                }

                // Iron spiked skull cage
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF332A3A), Color(0xFF1A141F)),
                        startY = cageTop,
                        endY = bottom,
                    ),
                    topLeft = Offset(left, cageTop),
                    size = Size(width, bottom - cageTop),
                    cornerRadius = CornerRadius(6f, 6f),
                )
                drawRoundRect(
                    color = CrimsonGlow.copy(alpha = 0.85f),
                    topLeft = Offset(left, cageTop),
                    size = Size(width, bottom - cageTop),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 2.2f),
                )
                // Inner cage bars
                drawLine(Color(0xFF564D61), Offset(left + width * 0.35f, cageTop + 4f), Offset(left + width * 0.35f, bottom - 4f), 2f)
                drawLine(Color(0xFF564D61), Offset(left + width * 0.65f, cageTop + 4f), Offset(left + width * 0.65f, bottom - 4f), 2f)

                // Three downward warning spikes under cage
                for (i in 0..2) {
                    val sx = left + width * (0.22f + i * 0.28f)
                    val spike = Path().apply {
                        moveTo(sx - 5f, bottom)
                        lineTo(sx, bottom + 11f)
                        lineTo(sx + 5f, bottom)
                        close()
                    }
                    drawPath(spike, CrimsonGlow)
                }
            }
        }
    }
}

internal fun DrawScope.drawAfterimages(w: Float, h: Float, ghosts: List<AfterimageGhost>) {
    for (ghost in ghosts) {
        val alpha = (ghost.life / ghost.maxLife).coerceIn(0f, 1f) * 0.38f
        val gx = ghost.x * w
        val gy = ghost.y * h
        val unit = h * 0.175f
        val isSlide = ghost.action == GutsAction.SLIDING
        val bodyH = h * (if (isSlide) BerserkEngine.GUTS_SLIDE_HEIGHT else BerserkEngine.GUTS_STAND_HEIGHT)

        rotate(degrees = ghost.flipAngleDeg, pivot = Offset(gx, gy - bodyH * 0.5f)) {
            drawOval(
                color = ghost.tint.copy(alpha = alpha),
                topLeft = Offset(gx - unit * 0.22f, gy - bodyH * 0.92f),
                size = Size(unit * 0.44f, bodyH * 0.90f),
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
    val isSliding = state.gutsAction == GutsAction.SLIDING
    val isBlocking = state.gutsAction == GutsAction.BLOCKING || state.isBlocking
    val isDashing = state.gutsAction == GutsAction.DASHING
    val isJumping = !state.isGrounded && state.gutsY < BerserkEngine.GROUND_Y - 0.01f

    val bodyH = h * (if (isSliding) BerserkEngine.GUTS_SLIDE_HEIGHT else BerserkEngine.GUTS_STAND_HEIGHT)
    val unit = h * 0.175f

    // Ground shadow projected straight down to ground or platform
    val shadowAnchorY = if (state.onPlatform) state.gutsY * h else BerserkEngine.GROUND_Y * h
    val heightOff = ((BerserkEngine.GROUND_Y - state.gutsY).coerceAtLeast(0f)) * h
    val shadowScale = if (state.onPlatform) 1f else (1f - heightOff / (h * 0.36f)).coerceIn(0.32f, 1f)
    drawOval(
        color = Color.Black.copy(alpha = 0.54f * shadowScale),
        topLeft = Offset(gx - unit * 0.32f * shadowScale, shadowAnchorY - 5f),
        size = Size(unit * 0.64f * shadowScale, 10f),
    )

    // Dash speed streaks behind Guts
    if (isDashing) {
        for (i in 0..3) {
            val sy = gy - bodyH * (0.25f + i * 0.2f)
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, CrimsonGlow.copy(alpha = 0.85f)),
                    startX = gx - unit * 1.15f,
                    endX = gx - unit * 0.15f,
                ),
                start = Offset(gx - unit * 1.15f, sy),
                end = Offset(gx - unit * 0.15f, sy),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round,
            )
        }
    }

    val pivot = Offset(gx, gy - bodyH * 0.52f)
    rotate(degrees = state.flipAngleDeg, pivot = pivot) {
        // Multi-layered tattered Black Swordsman cape with crimson inner lining
        val capeWave = sin(state.runCycle * 1.45f) * unit * 0.11f
        val shoulderY = gy - bodyH * 0.74f
        val capeExtend = if (isDashing) 1.02f else 0.84f

        val capeInner = Path().apply {
            moveTo(gx - unit * 0.06f, shoulderY + 3f)
            quadraticTo(gx - unit * 0.44f, shoulderY + capeWave * 0.5f + 5f, gx - unit * capeExtend * 0.90f, gy - bodyH * 0.24f + capeWave)
            lineTo(gx - unit * 0.12f, gy - bodyH * 0.26f)
            close()
        }
        drawPath(capeInner, CrimsonBlood.copy(alpha = 0.45f))

        val capeOuter = Path().apply {
            moveTo(gx - unit * 0.04f, shoulderY)
            quadraticTo(
                gx - unit * 0.48f,
                shoulderY + capeWave * 0.6f,
                gx - unit * capeExtend,
                gy - bodyH * 0.36f + capeWave,
            )
            lineTo(gx - unit * (capeExtend * 0.84f), gy - bodyH * 0.16f - capeWave * 0.4f)
            lineTo(gx - unit * 0.46f, gy - bodyH * 0.26f + capeWave * 0.5f)
            lineTo(gx - unit * 0.12f, gy - bodyH * 0.30f)
            close()
        }
        drawPath(
            capeOuter,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF17131D), Color(0xFF09070C)),
                start = Offset(gx, shoulderY),
                end = Offset(gx - unit * capeExtend, gy - bodyH * 0.2f),
            ),
        )
        drawPath(capeOuter, color = CrimsonBlood.copy(alpha = 0.42f), style = Stroke(width = 1.5f))

        if (isSliding) {
            drawSlidingGuts(gx, gy, bodyH, unit, isBlocking)
        } else {
            drawStandingOrAirGuts(gx, gy, bodyH, unit, state, isJumping, isDashing, isBlocking)
        }

        // Active Rear-Guard Dragonslayer Block Stance!
        if (isBlocking) {
            val parryWindowActive = state.blockHeldTime <= BerserkEngine.PARRY_WINDOW_SEC
            val hilt = Offset(gx - unit * 0.15f, gy - bodyH * 0.48f)
            drawDragonslayer(
                hilt = hilt,
                angleDeg = -92f,
                length = unit * 1.10f,
                width = unit * 0.17f,
                glowingGuard = true,
                parryFlash = parryWindowActive,
            )
            val shieldColor = if (parryWindowActive) GoldBehelit else DragonSilver
            drawArc(
                color = shieldColor.copy(alpha = if (parryWindowActive) 0.92f else 0.65f),
                startAngle = 115f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(gx - unit * 0.58f, gy - bodyH * 1.06f),
                size = Size(unit * 0.64f, bodyH * 1.04f),
                style = Stroke(width = if (parryWindowActive) 6.5f else 4f, cap = StrokeCap.Round),
            )
        }
    }
}

private fun DrawScope.drawSlidingGuts(
    gx: Float,
    gy: Float,
    bodyH: Float,
    unit: Float,
    isBlocking: Boolean,
) {
    val torsoStart = Offset(gx - unit * 0.28f, gy - bodyH * 0.55f)
    val torsoEnd = Offset(gx + unit * 0.18f, gy - bodyH * 0.28f)
    drawLine(Color(0xFF1F1B26), torsoStart, torsoEnd, strokeWidth = unit * 0.22f, cap = StrokeCap.Round)
    // Metallic chest strap
    drawLine(DragonSilver.copy(alpha = 0.7f), Offset(gx - unit * 0.18f, gy - bodyH * 0.55f), Offset(gx + unit * 0.06f, gy - bodyH * 0.34f), 2.5f)
    // Extended lead leg + shin greave
    drawLine(Color(0xFF2B2634), torsoEnd, Offset(gx + unit * 0.46f, gy - 4f), strokeWidth = unit * 0.11f, cap = StrokeCap.Round)
    drawLine(DragonSilver.copy(alpha = 0.5f), Offset(gx + unit * 0.30f, gy - bodyH * 0.16f), Offset(gx + unit * 0.45f, gy - 4f), strokeWidth = 3f, cap = StrokeCap.Round)

    // Head low
    val headCenter = Offset(gx - unit * 0.22f, gy - bodyH * 0.76f)
    drawCircle(Color(0xFFD6C8BE), radius = unit * 0.12f, center = headCenter)
    drawSpikyGutsHair(headCenter.x, headCenter.y - unit * 0.03f, unit * 0.135f)
    drawCircle(CrimsonGlow, radius = 2.6f, center = Offset(headCenter.x + unit * 0.06f, headCenter.y))

    if (!isBlocking) {
        drawDragonslayer(
            hilt = Offset(gx - unit * 0.08f, gy - bodyH * 0.64f),
            angleDeg = -168f,
            length = unit * 0.96f,
            width = unit * 0.14f,
            glowingGuard = false,
            parryFlash = false,
        )
    }
}

private fun DrawScope.drawStandingOrAirGuts(
    gx: Float,
    gy: Float,
    bodyH: Float,
    unit: Float,
    state: GameUiState,
    isJumping: Boolean,
    isDashing: Boolean,
    isBlocking: Boolean,
) {
    val lean = if (isDashing) unit * 0.12f else unit * 0.05f
    val stride = sin(state.runCycle)
    val oppStride = sin(state.runCycle + PI.toFloat())
    val legSwing = if (isDashing) 0.65f else if (isJumping) 0.48f else stride
    val oppSwing = if (isDashing) -0.55f else if (isJumping) -0.38f else oppStride

    val hip = Offset(gx, gy - bodyH * 0.38f)

    // Articulated legs with knee bend & armored greaves
    fun drawLeg(swing: Float, legColor: Color) {
        val knee = Offset(gx + swing * unit * 0.16f + unit * 0.03f, gy - bodyH * 0.19f)
        val foot = Offset(gx + swing * unit * 0.26f, gy - if (isJumping) unit * 0.09f else 2f)
        drawLine(legColor, hip, knee, strokeWidth = unit * 0.115f, cap = StrokeCap.Round)
        drawLine(legColor, knee, foot, strokeWidth = unit * 0.105f, cap = StrokeCap.Round)
        drawLine(DragonSilver.copy(alpha = 0.55f), knee, foot, strokeWidth = 2.5f, cap = StrokeCap.Round)
    }

    drawLeg(oppSwing, Color(0xFF18141E))
    drawLeg(legSwing, Color(0xFF2C2535))

    // Armored Torso (Black Swordsman / Berserker silhouette)
    val neck = Offset(gx + lean, gy - bodyH * 0.78f)
    drawLine(Color(0xFF1F1A26), hip, neck, strokeWidth = unit * 0.22f, cap = StrokeCap.Round)
    // Chest plate & crimson Brand glint at neck
    drawLine(DragonSilver.copy(alpha = 0.72f), Offset(gx - unit * 0.04f, gy - bodyH * 0.72f), Offset(gx + unit * 0.11f + lean * 0.4f, gy - bodyH * 0.47f), strokeWidth = 3.2f)
    drawCircle(CrimsonGlow.copy(alpha = 0.75f), radius = 2.2f, center = Offset(neck.x - unit * 0.04f, neck.y + 3f))

    // Prosthetic Iron Left Arm (reaching forward dynamically)
    val shoulder = Offset(gx + lean * 0.7f, gy - bodyH * 0.72f)
    val elbow = Offset(shoulder.x + unit * 0.12f, shoulder.y + unit * 0.12f)
    val hand = Offset(elbow.x + unit * 0.13f, elbow.y - unit * 0.04f)
    drawLine(Color(0xFF282230), shoulder, elbow, strokeWidth = unit * 0.085f, cap = StrokeCap.Round)
    drawLine(DragonSilver, elbow, hand, strokeWidth = unit * 0.08f, cap = StrokeCap.Round)

    // Head & spiky dark hair with white lock
    val headCenter = Offset(gx + lean + unit * 0.04f, gy - bodyH * 0.90f)
    drawCircle(Color(0xFFD6C8BE), radius = unit * 0.118f, center = headCenter)
    drawSpikyGutsHair(headCenter.x, headCenter.y - unit * 0.03f, unit * 0.135f)
    // Glowing crimson eye + Berserker rage trail
    val eyePos = Offset(headCenter.x + unit * 0.06f, headCenter.y - 1f)
    drawLine(CrimsonGlow.copy(alpha = 0.65f), Offset(eyePos.x - unit * 0.14f, eyePos.y - 2f), eyePos, strokeWidth = 2.4f, cap = StrokeCap.Round)
    drawCircle(CrimsonGlow, radius = 2.8f, center = eyePos)

    // Dragonslayer slung over back or drawn dynamically during dash
    if (!isBlocking) {
        val swordAngle = if (isDashing) -22f else -138f
        val hilt = if (isDashing) hand else Offset(gx + lean + unit * 0.03f, gy - bodyH * 0.74f)
        drawDragonslayer(
            hilt = hilt,
            angleDeg = swordAngle,
            length = unit * 0.98f,
            width = unit * 0.145f,
            glowingGuard = isDashing,
            parryFlash = false,
        )
    }
}

private fun DrawScope.drawSpikyGutsHair(cx: Float, cy: Float, r: Float) {
    val hairPath = Path().apply {
        moveTo(cx - r * 0.98f, cy + r * 0.25f)
        lineTo(cx - r * 1.18f, cy - r * 0.58f)
        lineTo(cx - r * 0.45f, cy - r * 0.46f)
        lineTo(cx - r * 0.34f, cy - r * 1.08f)
        lineTo(cx + r * 0.16f, cy - r * 0.54f)
        lineTo(cx + r * 0.78f, cy - r * 0.98f)
        lineTo(cx + r * 0.66f, cy - r * 0.25f)
        lineTo(cx + r * 0.96f, cy + r * 0.12f)
        close()
    }
    drawPath(hairPath, color = Color(0xFF110F15))
    // Iconic white lock of hair
    drawLine(
        color = BoneParchment,
        start = Offset(cx + r * 0.06f, cy - r * 0.55f),
        end = Offset(cx + r * 0.58f, cy - r * 0.88f),
        strokeWidth = 3f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawDragonslayer(
    hilt: Offset,
    angleDeg: Float,
    length: Float,
    width: Float,
    glowingGuard: Boolean,
    parryFlash: Boolean,
) {
    rotate(degrees = angleDeg, pivot = hilt) {
        // Pommel chain link + wrapped grip
        drawCircle(DragonSilver, radius = width * 0.16f, center = Offset(hilt.x - length * 0.18f, hilt.y), style = Stroke(2f))
        drawLine(
            color = Color(0xFF4E3B30),
            start = Offset(hilt.x - length * 0.16f, hilt.y),
            end = hilt,
            strokeWidth = width * 0.36f,
            cap = StrokeCap.Round,
        )
        // Heavy iron crossguard
        drawLine(
            color = DragonSilver,
            start = Offset(hilt.x, hilt.y - width * 0.72f),
            end = Offset(hilt.x, hilt.y + width * 0.72f),
            strokeWidth = 5.5f,
            cap = StrokeCap.Round,
        )
        // Colossal slab blade with fuller groove & bevels
        val bladePath = Path().apply {
            moveTo(hilt.x, hilt.y - width * 0.50f)
            lineTo(hilt.x + length * 0.82f, hilt.y - width * 0.45f)
            lineTo(hilt.x + length, hilt.y)
            lineTo(hilt.x + length * 0.82f, hilt.y + width * 0.45f)
            lineTo(hilt.x, hilt.y + width * 0.50f)
            close()
        }
        drawPath(
            bladePath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    if (parryFlash) GoldBehelit else DragonSilver,
                    Color(0xFF333944),
                    Color(0xFF15171D),
                ),
                startY = hilt.y - width * 0.52f,
                endY = hilt.y + width * 0.52f,
            ),
        )
        // Center fuller ridge
        drawLine(
            color = if (parryFlash) Color.White else Color(0xFF7B8596),
            start = Offset(hilt.x + length * 0.06f, hilt.y),
            end = Offset(hilt.x + length * 0.86f, hilt.y),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round,
        )
        drawPath(
            bladePath,
            color = if (parryFlash) GoldBehelit else if (glowingGuard) DragonSilver else Color(0xFF788292),
            style = Stroke(width = if (glowingGuard) 3f else 1.8f, join = StrokeJoin.Miter),
        )
    }
}
