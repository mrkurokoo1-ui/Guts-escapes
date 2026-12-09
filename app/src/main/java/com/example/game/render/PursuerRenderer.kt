package com.example.game.render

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
import com.example.game.BerserkEngine
import com.example.game.GameUiState
import com.example.game.PursuerType
import com.example.ui.theme.BoneParchment
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.DragonFire
import com.example.ui.theme.DragonSilver
import com.example.ui.theme.EmeraldVenom
import com.example.ui.theme.FemtoGlow
import com.example.ui.theme.FemtoViolet
import com.example.ui.theme.GoldBehelit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawPursuer(w: Float, h: Float, state: GameUiState) {
    val px = BerserkEngine.PURSUER_X * w
    val groundY = BerserkEngine.GROUND_Y * h
    val staggerOffset = if (state.pursuerStaggerTimer > 0f) -w * 0.036f else 0f
    val cx = px + staggerOffset
    val unit = h * 0.23f

    drawPursuerArtwork(
        pursuer = state.currentPursuer,
        cx = cx,
        groundY = groundY,
        unit = unit,
        animPhase = state.runCycle,
        attackFlash = state.pursuerAttackFlash,
        staggered = state.pursuerStaggerTimer > 0f,
    )
}

fun DrawScope.drawPursuerArtwork(
    pursuer: PursuerType,
    cx: Float,
    groundY: Float,
    unit: Float,
    animPhase: Float,
    attackFlash: Float = 0f,
    staggered: Boolean = false,
) {
    val bob = sin(animPhase * 0.85f) * unit * 0.055f

    // Menacing layered astral aura behind monster
    val auraAlpha = if (attackFlash > 0f) 0.65f else 0.32f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                pursuer.accentColor.copy(alpha = auraAlpha),
                pursuer.secondaryColor.copy(alpha = auraAlpha * 0.45f),
                Color.Transparent,
            ),
            center = Offset(cx, groundY - unit * 0.52f + bob),
            radius = unit * 1.15f,
        ),
        center = Offset(cx, groundY - unit * 0.52f + bob),
        radius = unit * 1.15f,
    )

    // Ground contact shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.55f),
        topLeft = Offset(cx - unit * 0.44f, groundY - 6f),
        size = Size(unit * 0.88f, 12f),
    )

    when (pursuer) {
        PursuerType.APOSTLE_HOUND -> drawDemonHound(cx, groundY, unit, animPhase, bob, attackFlash)
        PursuerType.QLIPHOTH_TROLL -> drawQliphothTroll(cx, groundY, unit, animPhase, bob, attackFlash)
        PursuerType.SNAKE_BARON -> drawSnakeBaron(cx, groundY, unit, animPhase, bob, attackFlash)
        PursuerType.NOSFERATU_ZODD -> drawNosferatuZodd(cx, groundY, unit, animPhase, bob, attackFlash)
        PursuerType.GRUNBELD -> drawGrunbeld(cx, groundY, unit, animPhase, bob, attackFlash)
        PursuerType.GRIFFITH_FEMTO -> drawGriffithFemto(cx, groundY, unit, animPhase, attackFlash)
    }

    if (staggered) {
        drawCircle(
            color = GoldBehelit.copy(alpha = 0.65f),
            radius = unit * 0.52f,
            center = Offset(cx, groundY - unit * 0.52f),
            style = Stroke(width = 3f),
        )
    }
}

private fun DrawScope.drawDemonHound(
    cx: Float,
    groundY: Float,
    unit: Float,
    animPhase: Float,
    bob: Float,
    attackFlash: Float,
) {
    val bodyY = groundY - unit * 0.36f + bob
    val legSwing = sin(animPhase * 1.25f) * unit * 0.22f
    val jawOpen = if (attackFlash > 0f) unit * 0.08f else sin(animPhase * 1.4f).coerceAtLeast(0f) * unit * 0.03f

    // Back legs (darker shadow layer)
    drawLine(Color(0xFF15090D), Offset(cx - unit * 0.28f, bodyY + unit * 0.02f), Offset(cx - unit * 0.44f + legSwing * 0.8f, groundY - 2f), unit * 0.09f, cap = StrokeCap.Round)
    drawLine(Color(0xFF15090D), Offset(cx + unit * 0.14f, bodyY + unit * 0.02f), Offset(cx + unit * 0.04f - legSwing * 0.8f, groundY - 2f), unit * 0.09f, cap = StrokeCap.Round)

    // Whipping spiky tail
    val tail = Path().apply {
        moveTo(cx - unit * 0.36f, bodyY - unit * 0.06f)
        quadraticTo(cx - unit * 0.62f, bodyY - unit * 0.28f + bob * 1.5f, cx - unit * 0.72f, bodyY - unit * 0.14f)
        lineTo(cx - unit * 0.42f, bodyY + unit * 0.02f)
        close()
    }
    drawPath(tail, Color(0xFF1D0D14))

    // Muscular hound torso with crimson dorsal fur spines
    val body = Path().apply {
        moveTo(cx - unit * 0.42f, bodyY + unit * 0.08f)
        lineTo(cx - unit * 0.30f, bodyY - unit * 0.18f)
        lineTo(cx - unit * 0.18f, bodyY - unit * 0.30f) // dorsal spike 1
        lineTo(cx - unit * 0.08f, bodyY - unit * 0.22f)
        lineTo(cx + unit * 0.04f, bodyY - unit * 0.34f) // dorsal spike 2
        lineTo(cx + unit * 0.18f, bodyY - unit * 0.24f)
        lineTo(cx + unit * 0.36f, bodyY - unit * 0.36f) // ears
        lineTo(cx + unit * 0.30f, bodyY - unit * 0.22f)
        lineTo(cx + unit * 0.56f, bodyY - unit * 0.20f) // upper snout
        lineTo(cx + unit * 0.40f, bodyY - unit * 0.09f)
        lineTo(cx + unit * 0.52f, bodyY - unit * 0.01f + jawOpen) // lower jaw
        lineTo(cx + unit * 0.22f, bodyY + unit * 0.14f)
        close()
    }
    drawPath(
        body,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF2B121B), Color(0xFF12080D)),
            startY = bodyY - unit * 0.36f,
            endY = bodyY + unit * 0.14f,
        ),
    )
    drawPath(body, CrimsonGlow.copy(alpha = 0.75f), style = Stroke(2f, join = StrokeJoin.Miter))

    // Sharp ivory fangs inside jaw
    drawLine(BoneParchment, Offset(cx + unit * 0.44f, bodyY - unit * 0.13f), Offset(cx + unit * 0.46f, bodyY - unit * 0.04f), 2.5f)
    drawLine(BoneParchment, Offset(cx + unit * 0.51f, bodyY - unit * 0.15f), Offset(cx + unit * 0.52f, bodyY - unit * 0.06f), 2.5f)

    // Front galloping legs with claws
    drawLine(Color(0xFF28121A), Offset(cx - unit * 0.22f, bodyY + unit * 0.06f), Offset(cx - unit * 0.34f - legSwing, groundY - 2f), unit * 0.10f, cap = StrokeCap.Round)
    drawLine(Color(0xFF28121A), Offset(cx + unit * 0.16f, bodyY + unit * 0.06f), Offset(cx + unit * 0.30f + legSwing, groundY - 2f), unit * 0.10f, cap = StrokeCap.Round)

    // Spiked iron collar
    drawLine(DragonSilver, Offset(cx + unit * 0.14f, bodyY - unit * 0.22f), Offset(cx + unit * 0.22f, bodyY + unit * 0.08f), 4f)

    // Glowing crimson eye + trail
    val eyePos = Offset(cx + unit * 0.33f, bodyY - unit * 0.21f)
    drawLine(CrimsonGlow.copy(alpha = 0.6f), Offset(eyePos.x - unit * 0.12f, eyePos.y - 2f), eyePos, 3f, cap = StrokeCap.Round)
    drawCircle(CrimsonGlow, radius = 4.5f, center = eyePos)
    drawCircle(BoneParchment, radius = 1.8f, center = eyePos)
}

private fun DrawScope.drawQliphothTroll(
    cx: Float,
    groundY: Float,
    unit: Float,
    animPhase: Float,
    bob: Float,
    attackFlash: Float,
) {
    val cy = groundY - unit * 0.48f + bob
    val stomp = sin(animPhase * 0.9f) * unit * 0.12f
    val armSwing = if (attackFlash > 0f) -28f else sin(animPhase * 0.9f) * 14f

    // Stomping thick legs
    drawLine(Color(0xFF1D2116), Offset(cx - unit * 0.16f, cy + unit * 0.2f), Offset(cx - unit * 0.22f - stomp, groundY - 3f), unit * 0.17f, cap = StrokeCap.Round)
    drawLine(Color(0xFF282D1F), Offset(cx + unit * 0.14f, cy + unit * 0.2f), Offset(cx + unit * 0.20f + stomp, groundY - 3f), unit * 0.17f, cap = StrokeCap.Round)

    // Hulking hunched body with craggy shoulder silhouette
    val torso = Path().apply {
        moveTo(cx - unit * 0.36f, cy + unit * 0.22f)
        quadraticTo(cx - unit * 0.44f, cy - unit * 0.22f, cx - unit * 0.10f, cy - unit * 0.42f)
        quadraticTo(cx + unit * 0.26f, cy - unit * 0.45f, cx + unit * 0.38f, cy - unit * 0.15f)
        lineTo(cx + unit * 0.30f, cy + unit * 0.24f)
        close()
    }
    drawPath(
        torso,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF333925), Color(0xFF1A1D13)),
            startY = cy - unit * 0.45f,
            endY = cy + unit * 0.25f,
        ),
    )
    drawPath(torso, GoldBehelit.copy(alpha = 0.55f), style = Stroke(2.2f))

    // Tattered leather belt & loincloth
    drawRect(Color(0xFF3B281E), Offset(cx - unit * 0.28f, cy + unit * 0.10f), Size(unit * 0.56f, unit * 0.10f))

    // Snarling horned head & tusks
    val headCenter = Offset(cx + unit * 0.22f, cy - unit * 0.24f)
    drawCircle(Color(0xFF2B3020), radius = unit * 0.18f, center = headCenter)
    drawCircle(EmeraldVenom.copy(alpha = 0.45f), radius = unit * 0.18f, center = headCenter, style = Stroke(1.8f))
    // Curved tusks
    val tusk = Path().apply {
        moveTo(headCenter.x + unit * 0.08f, headCenter.y + unit * 0.09f)
        lineTo(headCenter.x + unit * 0.24f, headCenter.y - unit * 0.04f)
        lineTo(headCenter.x + unit * 0.16f, headCenter.y + unit * 0.12f)
        close()
    }
    drawPath(tusk, BoneParchment)
    // Glowing toxic eye
    drawCircle(EmeraldVenom, radius = 4.5f, center = Offset(headCenter.x + unit * 0.07f, headCenter.y - unit * 0.03f))
    drawCircle(Color.White, radius = 1.6f, center = Offset(headCenter.x + unit * 0.07f, headCenter.y - unit * 0.03f))

    // Heavy arm wielding spiked warclub
    val shoulder = Offset(cx + unit * 0.04f, cy - unit * 0.12f)
    rotate(degrees = armSwing, pivot = shoulder) {
        drawLine(Color(0xFF363D28), shoulder, Offset(shoulder.x + unit * 0.32f, shoulder.y + unit * 0.22f), unit * 0.14f, cap = StrokeCap.Round)
        val hand = Offset(shoulder.x + unit * 0.34f, shoulder.y + unit * 0.22f)
        drawLine(Color(0xFF4F3424), hand, Offset(hand.x + unit * 0.16f, hand.y - unit * 0.36f), unit * 0.09f, cap = StrokeCap.Round)
        drawCircle(Color(0xFF3D291D), radius = unit * 0.10f, center = Offset(hand.x + unit * 0.16f, hand.y - unit * 0.36f))
        drawCircle(GoldBehelit.copy(alpha = 0.6f), radius = unit * 0.10f, center = Offset(hand.x + unit * 0.16f, hand.y - unit * 0.36f), style = Stroke(2f))
    }
}

private fun DrawScope.drawSnakeBaron(
    cx: Float,
    groundY: Float,
    unit: Float,
    animPhase: Float,
    bob: Float,
    attackFlash: Float,
) {
    val wave1 = sin(animPhase * 1.1f) * unit * 0.10f
    val wave2 = cos(animPhase * 1.1f) * unit * 0.08f
    val headPos = Offset(cx + unit * 0.22f, groundY - unit * 0.78f + bob)

    // Coiled muscular serpent body
    val bodyPath = Path().apply {
        moveTo(cx - unit * 0.34f, groundY)
        cubicTo(
            cx - unit * 0.50f + wave1, groundY - unit * 0.35f,
            cx - unit * 0.12f + wave2, groundY - unit * 0.60f,
            headPos.x - unit * 0.06f, headPos.y,
        )
        lineTo(headPos.x + unit * 0.18f, headPos.y + unit * 0.12f)
        cubicTo(
            cx + unit * 0.18f + wave2, groundY - unit * 0.45f,
            cx + unit * 0.06f + wave1, groundY - unit * 0.20f,
            cx + unit * 0.18f, groundY,
        )
        close()
    }
    drawPath(
        bodyPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1A3626), Color(0xFF0C1A12)),
            startY = headPos.y,
            endY = groundY,
        ),
    )
    drawPath(bodyPath, EmeraldVenom.copy(alpha = 0.75f), style = Stroke(2.2f))

    // Belly scale stripes
    for (i in 1..5) {
        val sy = groundY - i * unit * 0.13f
        val sx = cx - unit * 0.12f + sin(animPhase * 1.1f + i) * unit * 0.05f
        drawLine(GoldBehelit.copy(alpha = 0.45f), Offset(sx, sy), Offset(sx + unit * 0.16f, sy + 4f), 2.5f)
    }

    // Flared Cobra Hood + Armored Apostle Crest
    val hood = Path().apply {
        moveTo(headPos.x - unit * 0.22f, headPos.y + unit * 0.14f)
        quadraticTo(headPos.x - unit * 0.26f, headPos.y - unit * 0.22f, headPos.x + unit * 0.04f, headPos.y - unit * 0.24f)
        lineTo(headPos.x + unit * 0.28f, headPos.y - unit * 0.04f)
        lineTo(headPos.x + unit * 0.12f, headPos.y + unit * 0.14f)
        close()
    }
    drawPath(hood, Color(0xFF1E3E2C))
    drawPath(hood, GoldBehelit.copy(alpha = 0.8f), style = Stroke(2f))

    // Flickering forked tongue
    val tongueLen = if (attackFlash > 0f || sin(animPhase * 2.5f) > 0.3f) unit * 0.22f else unit * 0.10f
    val mouth = Offset(headPos.x + unit * 0.22f, headPos.y + unit * 0.02f)
    drawLine(CrimsonGlow, mouth, Offset(mouth.x + tongueLen, mouth.y + 3f), 2.2f)
    drawLine(CrimsonGlow, Offset(mouth.x + tongueLen, mouth.y + 3f), Offset(mouth.x + tongueLen + 6f, mouth.y - 3f), 1.8f)
    drawLine(CrimsonGlow, Offset(mouth.x + tongueLen, mouth.y + 3f), Offset(mouth.x + tongueLen + 6f, mouth.y + 8f), 1.8f)

    // Piercing golden serpent eye
    drawCircle(GoldBehelit, radius = 4.8f, center = Offset(headPos.x + unit * 0.10f, headPos.y - unit * 0.06f))
    drawLine(Color.Black, Offset(headPos.x + unit * 0.10f, headPos.y - unit * 0.10f), Offset(headPos.x + unit * 0.10f, headPos.y - unit * 0.02f), 2f)
}

private fun DrawScope.drawNosferatuZodd(
    cx: Float,
    groundY: Float,
    unit: Float,
    animPhase: Float,
    bob: Float,
    attackFlash: Float,
) {
    val cy = groundY - unit * 0.56f + bob
    val wingFlap = sin(animPhase * 1.35f) * unit * 0.24f

    // Huge tattered bat wing with wing ribs
    val wing = Path().apply {
        moveTo(cx - unit * 0.04f, cy - unit * 0.22f)
        lineTo(cx - unit * 0.72f, cy - unit * 0.68f + wingFlap)
        lineTo(cx - unit * 0.58f, cy - unit * 0.28f + wingFlap * 0.7f)
        lineTo(cx - unit * 0.62f, cy - unit * 0.04f + wingFlap * 0.5f)
        lineTo(cx - unit * 0.42f, cy + unit * 0.14f + wingFlap * 0.3f)
        lineTo(cx - unit * 0.18f, cy + unit * 0.16f)
        close()
    }
    drawPath(
        wing,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF291118), Color(0xFF10080C)),
            start = Offset(cx - unit * 0.7f, cy - unit * 0.6f),
            end = Offset(cx, cy + unit * 0.15f),
        ),
    )
    drawPath(wing, CrimsonBlood.copy(alpha = 0.85f), style = Stroke(2.2f))
    // Wing finger bones
    drawLine(Color(0xFF3E1B24), Offset(cx - unit * 0.06f, cy - unit * 0.18f), Offset(cx - unit * 0.58f, cy - unit * 0.28f + wingFlap * 0.7f), 2.6f)
    drawLine(Color(0xFF3E1B24), Offset(cx - unit * 0.06f, cy - unit * 0.14f), Offset(cx - unit * 0.42f, cy + unit * 0.12f + wingFlap * 0.3f), 2.4f)

    // Muscular legs
    val stride = sin(animPhase * 1.0f) * unit * 0.14f
    drawLine(Color(0xFF1B1216), Offset(cx - unit * 0.15f, cy + unit * 0.26f), Offset(cx - unit * 0.22f - stride, groundY - 2f), unit * 0.16f, cap = StrokeCap.Round)
    drawLine(Color(0xFF281A20), Offset(cx + unit * 0.12f, cy + unit * 0.26f), Offset(cx + unit * 0.20f + stride, groundY - 2f), unit * 0.16f, cap = StrokeCap.Round)

    // Massive beast torso + shaggy mane
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF2E1E24), Color(0xFF140D11)),
            startY = cy - unit * 0.40f,
            endY = cy + unit * 0.38f,
        ),
        topLeft = Offset(cx - unit * 0.34f, cy - unit * 0.38f),
        size = Size(unit * 0.70f, unit * 0.80f),
    )
    drawOval(CrimsonBlood.copy(alpha = 0.65f), Offset(cx - unit * 0.34f, cy - unit * 0.38f), Size(unit * 0.70f, unit * 0.80f), style = Stroke(2.2f))

    // Furred mane & battle scars
    drawLine(CrimsonBlood.copy(alpha = 0.75f), Offset(cx - unit * 0.12f, cy - unit * 0.12f), Offset(cx + unit * 0.20f, cy + unit * 0.14f), 3f)
    drawLine(DragonSilver.copy(alpha = 0.45f), Offset(cx - unit * 0.18f, cy - unit * 0.26f), Offset(cx + unit * 0.20f, cy + unit * 0.10f), 4f)

    // Curved Bull Horns
    val hornL = Path().apply {
        moveTo(cx + unit * 0.02f, cy - unit * 0.34f)
        quadraticTo(cx - unit * 0.16f, cy - unit * 0.56f, cx - unit * 0.04f, cy - unit * 0.72f)
        quadraticTo(cx + unit * 0.02f, cy - unit * 0.52f, cx + unit * 0.12f, cy - unit * 0.34f)
        close()
    }
    val hornR = Path().apply {
        moveTo(cx + unit * 0.22f, cy - unit * 0.32f)
        quadraticTo(cx + unit * 0.44f, cy - unit * 0.50f, cx + unit * 0.38f, cy - unit * 0.68f)
        quadraticTo(cx + unit * 0.30f, cy - unit * 0.48f, cx + unit * 0.16f, cy - unit * 0.30f)
        close()
    }
    drawPath(hornL, BoneParchment)
    drawPath(hornR, BoneParchment)

    // Heavy Kushan Cleaver swung forward
    val armAngle = if (attackFlash > 0f) -24f else sin(animPhase * 1.1f) * 14f
    val shoulder = Offset(cx + unit * 0.16f, cy - unit * 0.10f)
    rotate(armAngle, pivot = shoulder) {
        drawLine(Color(0xFF2D1E24), shoulder, Offset(shoulder.x + unit * 0.28f, shoulder.y + unit * 0.18f), unit * 0.13f, cap = StrokeCap.Round)
        val blade = Path().apply {
            moveTo(shoulder.x + unit * 0.24f, shoulder.y + unit * 0.18f)
            lineTo(shoulder.x + unit * 0.52f, shoulder.y - unit * 0.24f)
            lineTo(shoulder.x + unit * 0.64f, shoulder.y - unit * 0.10f)
            lineTo(shoulder.x + unit * 0.32f, shoulder.y + unit * 0.24f)
            close()
        }
        drawPath(blade, DragonSilver)
        drawPath(blade, CrimsonGlow.copy(alpha = 0.7f), style = Stroke(1.8f))
    }

    // Roaring crimson eyes & fangs
    drawCircle(CrimsonGlow, radius = 5.5f, center = Offset(cx + unit * 0.22f, cy - unit * 0.22f))
    drawCircle(Color.White, radius = 2f, center = Offset(cx + unit * 0.22f, cy - unit * 0.22f))
}

private fun DrawScope.drawGrunbeld(
    cx: Float,
    groundY: Float,
    unit: Float,
    animPhase: Float,
    bob: Float,
    attackFlash: Float,
) {
    val cy = groundY - unit * 0.58f + bob
    val stride = sin(animPhase * 0.85f) * unit * 0.12f

    // Crystal-armored legs
    drawLine(Color(0xFF3A1617), Offset(cx - unit * 0.14f, cy + unit * 0.22f), Offset(cx - unit * 0.22f - stride, groundY - 2f), unit * 0.17f, cap = StrokeCap.Round)
    drawLine(Color(0xFF4F1D1E), Offset(cx + unit * 0.14f, cy + unit * 0.22f), Offset(cx + unit * 0.22f + stride, groundY - 2f), unit * 0.17f, cap = StrokeCap.Round)

    // Layered Corundum Crystal Dragon Armor Silhouette
    val armor = Path().apply {
        moveTo(cx - unit * 0.36f, cy + unit * 0.28f)
        lineTo(cx - unit * 0.38f, cy - unit * 0.24f)
        lineTo(cx - unit * 0.18f, cy - unit * 0.54f) // jagged back crystal
        lineTo(cx - unit * 0.04f, cy - unit * 0.38f)
        lineTo(cx + unit * 0.16f, cy - unit * 0.62f) // dragon helm crest
        lineTo(cx + unit * 0.48f, cy - unit * 0.42f) // dragon snout visor
        lineTo(cx + unit * 0.28f, cy - unit * 0.18f)
        lineTo(cx + unit * 0.36f, cy + unit * 0.26f)
        close()
    }
    drawPath(
        armor,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF6B1E1B), Color(0xFF330D0E), Color(0xFF1A0708)),
            startY = cy - unit * 0.62f,
            endY = cy + unit * 0.28f,
        ),
    )
    drawPath(armor, DragonFire, style = Stroke(2.6f, join = StrokeJoin.Miter))

    // Glowing magma veins between crystal armor plates
    drawLine(DragonFire.copy(alpha = 0.85f), Offset(cx - unit * 0.16f, cy - unit * 0.18f), Offset(cx + unit * 0.18f, cy - unit * 0.06f), 3f)
    drawLine(GoldBehelit.copy(alpha = 0.7f), Offset(cx - unit * 0.10f, cy + unit * 0.04f), Offset(cx + unit * 0.16f, cy + unit * 0.14f), 2.5f)

    // Massive Dragon-Crest Shield / Flame Cannon arm
    val shieldPos = Offset(cx + unit * 0.32f, cy - unit * 0.02f)
    val shield = Path().apply {
        moveTo(shieldPos.x - unit * 0.12f, shieldPos.y - unit * 0.24f)
        lineTo(shieldPos.x + unit * 0.18f, shieldPos.y - unit * 0.12f)
        lineTo(shieldPos.x + unit * 0.14f, shieldPos.y + unit * 0.26f)
        lineTo(shieldPos.x - unit * 0.12f, shieldPos.y + unit * 0.16f)
        close()
    }
    drawPath(shield, Color(0xFF4A1414))
    drawPath(shield, if (attackFlash > 0f) GoldBehelit else DragonFire, style = Stroke(2.5f))

    // Furnace dragon eye
    drawCircle(DragonFire, radius = 5.5f, center = Offset(cx + unit * 0.24f, cy - unit * 0.40f))
    drawCircle(GoldBehelit, radius = 2.5f, center = Offset(cx + unit * 0.24f, cy - unit * 0.40f))
}

private fun DrawScope.drawGriffithFemto(
    cx: Float,
    groundY: Float,
    unit: Float,
    animPhase: Float,
    attackFlash: Float,
) {
    val hoverY = groundY - unit * 0.72f + sin(animPhase * 0.9f) * unit * 0.08f
    val wingFlap = sin(animPhase * 1.15f) * unit * 0.20f

    // Orbiting Eclipse spatial distortion rings
    val ringAlpha = if (attackFlash > 0f) 0.85f else 0.50f
    drawCircle(
        color = FemtoViolet.copy(alpha = ringAlpha),
        radius = unit * 0.56f,
        center = Offset(cx, hoverY - unit * 0.06f),
        style = Stroke(width = 2.5f),
    )
    drawCircle(
        color = FemtoGlow.copy(alpha = ringAlpha * 0.55f),
        radius = unit * 0.72f,
        center = Offset(cx, hoverY - unit * 0.06f),
        style = Stroke(width = 1.4f),
    )

    // Layered dark iridescent hawk wings (feathered silhouette)
    val leftWing = Path().apply {
        moveTo(cx - unit * 0.04f, hoverY - unit * 0.08f)
        cubicTo(
            cx - unit * 0.52f, hoverY - unit * 0.72f + wingFlap,
            cx - unit * 0.82f, hoverY - unit * 0.24f + wingFlap,
            cx - unit * 0.62f, hoverY + unit * 0.20f,
        )
        lineTo(cx - unit * 0.42f, hoverY + unit * 0.10f)
        lineTo(cx - unit * 0.48f, hoverY + unit * 0.30f)
        lineTo(cx - unit * 0.20f, hoverY + unit * 0.16f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(cx + unit * 0.06f, hoverY - unit * 0.06f)
        cubicTo(
            cx - unit * 0.15f, hoverY - unit * 0.64f - wingFlap * 0.6f,
            cx + unit * 0.42f, hoverY - unit * 0.56f - wingFlap * 0.6f,
            cx + unit * 0.28f, hoverY + unit * 0.18f,
        )
        lineTo(cx + unit * 0.10f, hoverY + unit * 0.24f)
        close()
    }
    drawPath(
        leftWing,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF281947), Color(0xFF0E0919)),
            start = Offset(cx - unit * 0.7f, hoverY - unit * 0.6f),
            end = Offset(cx, hoverY + unit * 0.2f),
        ),
    )
    drawPath(leftWing, FemtoGlow.copy(alpha = 0.85f), style = Stroke(2.2f))

    drawPath(rightWing, Color(0xFF1D1233))
    drawPath(rightWing, FemtoGlow.copy(alpha = 0.65f), style = Stroke(1.8f))

    // Sleek dark-chitin Femto torso & folded cloak
    val torso = Path().apply {
        moveTo(cx - unit * 0.13f, hoverY - unit * 0.22f)
        lineTo(cx + unit * 0.15f, hoverY - unit * 0.20f)
        lineTo(cx + unit * 0.10f, hoverY + unit * 0.34f)
        lineTo(cx - unit * 0.10f, hoverY + unit * 0.38f)
        close()
    }
    drawPath(
        torso,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF22163D), Color(0xFF0B0714)),
            startY = hoverY - unit * 0.22f,
            endY = hoverY + unit * 0.38f,
        ),
    )
    drawPath(torso, FemtoViolet.copy(alpha = 0.7f), style = Stroke(1.8f))

    // Iconic Falcon Helm with sharp beak visor
    val hawkHelm = Path().apply {
        moveTo(cx - unit * 0.08f, hoverY - unit * 0.22f)
        lineTo(cx - unit * 0.02f, hoverY - unit * 0.50f)
        lineTo(cx + unit * 0.28f, hoverY - unit * 0.30f)
        lineTo(cx + unit * 0.14f, hoverY - unit * 0.15f)
        close()
    }
    drawPath(hawkHelm, Color(0xFF1A102E))
    drawPath(hawkHelm, FemtoGlow, style = Stroke(2.2f))

    // Piercing luminous Femto eye slit
    drawLine(
        color = Color.White,
        start = Offset(cx + unit * 0.07f, hoverY - unit * 0.31f),
        end = Offset(cx + unit * 0.19f, hoverY - unit * 0.30f),
        strokeWidth = 3.2f,
        cap = StrokeCap.Round,
    )

    // Drifting dark feathers around Femto
    for (i in 0..2) {
        val fAngle = animPhase * 0.6f + i * 2.1f
        val fx = cx + cos(fAngle) * unit * 0.42f
        val fy = hoverY + sin(fAngle * 1.3f) * unit * 0.28f
        drawLine(FemtoGlow.copy(alpha = 0.6f), Offset(fx - 4f, fy - 3f), Offset(fx + 5f, fy + 3f), 2f)
    }
}
