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
import com.example.ui.theme.BoneParchment
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.DragonFire
import com.example.ui.theme.EmeraldVenom
import com.example.ui.theme.FemtoGlow
import com.example.ui.theme.FemtoViolet
import com.example.ui.theme.GoldBehelit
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

        val primaryColor = if (p.reflected) {
            GoldBehelit
        } else {
            monsterSkin.accentOverride ?: when (p.kind) {
                ProjectileKind.SHADOW_FANG -> CrimsonGlow
                ProjectileKind.BILE_BOULDER -> GoldBehelit
                ProjectileKind.VENOM_SPINE -> EmeraldVenom
                ProjectileKind.ZODD_CRESCENT -> CrimsonGlow
                ProjectileKind.DRAGONFIRE_ORB -> DragonFire
                ProjectileKind.FEMTO_SPEAR -> FemtoGlow
                ProjectileKind.FEMTO_GRAVITY_ORB -> FemtoViolet
            }
        }

        // Pixelated stepped speed trail
        val trailDir = if (p.reflected) 1f else -1f
        for (i in 1..3) {
            drawRect(
                color = primaryColor.copy(alpha = 0.6f - i * 0.16f),
                topLeft = Offset(px + trailDir * i * cell * 2.2f - cell * 0.5f, py - cell * 0.5f),
                size = Size(cell * 1.4f, cell),
            )
        }

        when (p.kind) {
            ProjectileKind.ZODD_CRESCENT -> {
                val rows = if (p.reflected) CRESCENT_LEFT_SPRITE else CRESCENT_RIGHT_SPRITE
                drawPixelSprite(
                    rows = rows,
                    palette = mapOf('k' to Color(0xFF07050A), 'c' to primaryColor, 'w' to BoneParchment),
                    originX = px - rows[0].length * cell * 0.5f,
                    originY = py - rows.size * cell * 0.5f,
                    pixelSize = cell,
                )
            }

            ProjectileKind.FEMTO_SPEAR, ProjectileKind.SHADOW_FANG, ProjectileKind.VENOM_SPINE -> {
                val rows = if (p.reflected) BOLT_LEFT_SPRITE else BOLT_RIGHT_SPRITE
                drawPixelSprite(
                    rows = rows,
                    palette = mapOf('k' to Color(0xFF07050A), 'c' to primaryColor, 'w' to BoneParchment),
                    originX = px - rows[0].length * cell * 0.5f,
                    originY = py - rows.size * cell * 0.5f,
                    pixelSize = cell,
                )
            }

            else -> {
                drawPixelSprite(
                    rows = ORB_PROJECTILE_SPRITE,
                    palette = mapOf('k' to Color(0xFF07050A), 'c' to primaryColor, 'w' to BoneParchment),
                    originX = px - ORB_PROJECTILE_SPRITE[0].length * cell * 0.5f,
                    originY = py - ORB_PROJECTILE_SPRITE.size * cell * 0.5f,
                    pixelSize = cell,
                )
            }
        }
    }
}

internal fun DrawScope.drawParticles(w: Float, h: Float, particles: List<SparkParticle>) {
    for (p in particles) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        val sz = (p.size * alpha * 1.5f).coerceAtLeast(3f)
        drawRect(
            color = p.color.copy(alpha = alpha),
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
                color = c.color.copy(alpha = alpha),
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

private val BOLT_RIGHT_SPRITE = arrayOf(
    "...kk...",
    ".kkckk..",
    "kccwwck.",
    "kcccccck",
    "kccwwck.",
    ".kkckk..",
    "...kk...",
)

private val BOLT_LEFT_SPRITE = arrayOf(
    "...kk...",
    "..kkckk.",
    ".kcwwcck",
    "kcccccck",
    ".kcwwcck",
    "..kkckk.",
    "...kk...",
)

private val CRESCENT_RIGHT_SPRITE = arrayOf(
    "kk.....",
    ".kck...",
    "..kcwk.",
    "...kcwk",
    "..kcwk.",
    ".kck...",
    "kk.....",
)

private val CRESCENT_LEFT_SPRITE = arrayOf(
    ".....kk",
    "...kck.",
    ".kwck..",
    "kwck...",
    ".kwck..",
    "...kck.",
    ".....kk",
)

private val ORB_PROJECTILE_SPRITE = arrayOf(
    "..kkkk..",
    ".kcccck.",
    "kccwwcck",
    "kcwwwwck",
    "kccwwcck",
    ".kcccck.",
    "..kkkk..",
)
