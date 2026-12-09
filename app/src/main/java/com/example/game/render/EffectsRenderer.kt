package com.example.game.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.game.FloatingCallout
import com.example.game.MonsterSkin
import com.example.game.ProjectileEntity
import com.example.game.ProjectileKind
import com.example.game.SparkParticle
import com.example.game.shared.GameColor
import com.example.game.shared.GameColors
import com.example.game.shared.PixelSpriteBank
import com.example.game.toCompose
import com.example.ui.theme.SpaceGroteskFontFamily

internal fun DrawScope.drawProjectiles(
    w: Float,
    h: Float,
    projectiles: List<ProjectileEntity>,
    monsterSkin: MonsterSkin,
) {
    for (p in projectiles) {
        val px = p.x * w
        val py = p.y * h
        val r = p.radius * minOf(w, h)
        val cell = (r * 0.42f).coerceAtLeast(3f)

        val primaryGameColor = if (p.reflected) {
            GameColors.GoldBehelit
        } else {
            monsterSkin.accentOverride ?: when (p.kind) {
                ProjectileKind.SHADOW_FANG -> GameColors.CrimsonGlow
                ProjectileKind.BILE_BOULDER -> GameColors.GoldBehelit
                ProjectileKind.VENOM_SPINE -> GameColors.EmeraldVenom
                ProjectileKind.ZODD_CRESCENT -> GameColors.CrimsonGlow
                ProjectileKind.DRAGONFIRE_ORB -> GameColors.DragonFire
                ProjectileKind.FEMTO_SPEAR -> GameColors.FemtoGlow
                ProjectileKind.FEMTO_GRAVITY_ORB -> GameColors.FemtoViolet
            }
        }
        val primaryCompose = primaryGameColor.toCompose()

        val trailDir = if (p.reflected) 1f else -1f
        for (i in 1..3) {
            drawRect(
                color = primaryCompose.copy(alpha = 0.6f - i * 0.16f),
                topLeft = Offset(px + trailDir * i * cell * 2.2f - cell * 0.5f, py - cell * 0.5f),
                size = Size(cell * 1.4f, cell),
            )
        }

        val palette = mapOf(
            'k' to GameColor(0xFF07050AL),
            'c' to primaryGameColor,
            'w' to GameColors.BoneParchment,
        )

        val rows = when (p.kind) {
            ProjectileKind.ZODD_CRESCENT -> if (p.reflected) PixelSpriteBank.CRESCENT_LEFT_SPRITE else PixelSpriteBank.CRESCENT_RIGHT_SPRITE
            ProjectileKind.FEMTO_SPEAR, ProjectileKind.SHADOW_FANG, ProjectileKind.VENOM_SPINE ->
                if (p.reflected) PixelSpriteBank.BOLT_LEFT_SPRITE else PixelSpriteBank.BOLT_RIGHT_SPRITE
            else -> PixelSpriteBank.ORB_PROJECTILE_SPRITE
        }

        drawPixelSprite(
            rows = rows,
            palette = palette,
            originX = px - rows[0].length * cell * 0.5f,
            originY = py - rows.size * cell * 0.5f,
            pixelSize = cell,
        )
    }
}

internal fun DrawScope.drawParticles(w: Float, h: Float, particles: List<SparkParticle>) {
    for (p in particles) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        val sz = (p.size * alpha * 1.5f).coerceAtLeast(3f)
        drawRect(
            color = p.color.toCompose().copy(alpha = alpha),
            topLeft = Offset(p.x * w - sz * 0.5f, p.y * h - sz * 0.5f),
            size = Size(sz, sz),
        )
    }
}

internal fun DrawScope.drawCallouts(
    w: Float,
    h: Float,
    callouts: List<FloatingCallout>,
    textMeasurer: TextMeasurer,
) {
    for (c in callouts) {
        val alpha = (c.life / c.maxLife).coerceIn(0f, 1f)
        val result = textMeasurer.measure(
            text = c.text,
            style = TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = c.color.toCompose().copy(alpha = alpha),
            ),
        )
        val x = (c.x * w - result.size.width * 0.5f).coerceIn(8f, w - result.size.width - 8f)
        val y = (c.y * h).coerceIn(12f, h - 24f)
        drawText(
            textMeasurer.measure(
                text = c.text,
                style = TextStyle(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.Black.copy(alpha = alpha * 0.78f),
                ),
            ),
            topLeft = Offset(x + 2f, y + 2f),
        )
        drawText(result, topLeft = Offset(x, y))
    }
}
