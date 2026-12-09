package com.example.game.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.BerserkEngine
import com.example.game.GameUiState
import com.example.game.MonsterSkin
import com.example.game.PursuerType
import com.example.game.shared.PixelSpriteBank
import com.example.game.toCompose
import com.example.ui.theme.GoldBehelit
import kotlin.math.sin

internal fun DrawScope.drawPursuer(w: Float, h: Float, state: GameUiState) {
    val px = BerserkEngine.PURSUER_X * w
    val groundY = BerserkEngine.GROUND_Y * h
    val staggerOffset = if (state.pursuerStaggerTimer > 0f) -w * 0.036f else 0f
    val cx = px + staggerOffset
    val unit = h * 0.172f

    drawPursuerArtwork(
        pursuer = state.currentPursuer,
        cx = cx,
        groundY = groundY,
        unit = unit,
        animPhase = state.runCycle,
        monsterSkin = state.selectedMonsterSkin,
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
    monsterSkin: MonsterSkin = MonsterSkin.ECLIPSE_CLASSIC,
    attackFlash: Float = 0f,
    staggered: Boolean = false,
) {
    val frameB = sin(animPhase * 1.1f) > 0f
    val bob = if (frameB) -unit * 0.03f else 0f
    val auraAccent = (monsterSkin.accentOverride ?: pursuer.accentColor).toCompose()

    val auraAlpha = if (attackFlash > 0f) 0.45f else 0.22f
    val auraSize = unit * 0.92f
    drawRect(
        color = auraAccent.copy(alpha = auraAlpha * 0.45f),
        topLeft = Offset(cx - auraSize * 0.55f, groundY - auraSize * 1.05f + bob),
        size = Size(auraSize * 1.1f, auraSize * 0.95f),
    )

    drawRect(
        color = Color.Black.copy(alpha = 0.55f),
        topLeft = Offset(cx - unit * 0.44f, groundY - 4f),
        size = Size(unit * 0.88f, 6f),
    )

    val sprite = PixelSpriteBank.pursuerSprite(pursuer, monsterSkin, frameB)
    val pixelSize = (unit / sprite.rows.size) * 1.02f
    val spriteW = sprite.rows[0].length * pixelSize
    val spriteH = sprite.rows.size * pixelSize
    val hoverOffset = if (pursuer == PursuerType.GRIFFITH_FEMTO) -unit * 0.10f + bob * 1.3f else bob

    drawPixelSprite(
        rows = sprite.rows,
        palette = sprite.palette,
        originX = cx - spriteW * 0.5f,
        originY = groundY - spriteH + hoverOffset,
        pixelSize = pixelSize,
        tintOverlay = sprite.tintOverlay,
        tintStrength = sprite.tintStrength,
    )

    if (staggered) {
        drawRect(
            color = GoldBehelit.copy(alpha = 0.85f),
            topLeft = Offset(cx - spriteW * 0.52f, groundY - spriteH + hoverOffset),
            size = Size(spriteW * 1.04f, spriteH),
            style = Stroke(width = 2.5f),
        )
    }
}
