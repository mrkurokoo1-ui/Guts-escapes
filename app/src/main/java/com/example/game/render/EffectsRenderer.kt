package com.example.game.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.game.FloatingCallout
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

internal fun DrawScope.drawProjectiles(w: Float, h: Float, projectiles: List<ProjectileEntity>) {
    for (p in projectiles) {
        val px = p.x * w
        val py = p.y * h
        val r = p.radius * minOf(w, h)

        val primaryColor = if (p.reflected) {
            GoldBehelit
        } else {
            when (p.kind) {
                ProjectileKind.SHADOW_FANG -> CrimsonGlow
                ProjectileKind.BILE_BOULDER -> GoldBehelit
                ProjectileKind.VENOM_SPINE -> EmeraldVenom
                ProjectileKind.ZODD_CRESCENT -> CrimsonGlow
                ProjectileKind.DRAGONFIRE_ORB -> DragonFire
                ProjectileKind.FEMTO_SPEAR -> FemtoGlow
                ProjectileKind.FEMTO_GRAVITY_ORB -> FemtoViolet
            }
        }

        // Glow halo around projectile
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(px, py),
                radius = r * 2.4f,
            ),
            center = Offset(px, py),
            radius = r * 2.4f,
        )

        // Speed trail
        val trailDir = if (p.reflected) 1f else -1f
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(primaryColor.copy(alpha = 0.78f), Color.Transparent),
                startX = px,
                endX = px + trailDir * r * 4.4f,
            ),
            start = Offset(px, py),
            end = Offset(px + trailDir * r * 4.4f, py),
            strokeWidth = r * 0.9f,
            cap = StrokeCap.Round,
        )

        when (p.kind) {
            ProjectileKind.ZODD_CRESCENT -> {
                drawArc(
                    color = primaryColor,
                    startAngle = if (p.reflected) 120f else -60f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(px - r * 1.5f, py - r * 1.5f),
                    size = Size(r * 3.0f, r * 3.0f),
                    style = Stroke(width = 7f, cap = StrokeCap.Round),
                )
                drawArc(
                    color = BoneParchment,
                    startAngle = if (p.reflected) 130f else -50f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = Offset(px - r * 1.35f, py - r * 1.35f),
                    size = Size(r * 2.7f, r * 2.7f),
                    style = Stroke(width = 2.2f, cap = StrokeCap.Round),
                )
            }

            ProjectileKind.FEMTO_SPEAR, ProjectileKind.SHADOW_FANG, ProjectileKind.VENOM_SPINE -> {
                val tipX = if (p.reflected) px - r * 1.8f else px + r * 1.8f
                val tailX = if (p.reflected) px + r * 1.4f else px - r * 1.4f
                val spear = Path().apply {
                    moveTo(tipX, py)
                    lineTo(px, py - r * 0.75f)
                    lineTo(tailX, py)
                    lineTo(px, py + r * 0.75f)
                    close()
                }
                drawPath(spear, color = primaryColor)
                drawPath(spear, color = BoneParchment, style = Stroke(1.6f))
            }

            ProjectileKind.FEMTO_GRAVITY_ORB -> {
                rotate(degrees = p.age * 360f, pivot = Offset(px, py)) {
                    drawCircle(color = Color(0xFF07040D), radius = r * 1.15f, center = Offset(px, py))
                    drawCircle(color = primaryColor, radius = r * 1.35f, center = Offset(px, py), style = Stroke(2.6f))
                    drawArc(
                        color = BoneParchment.copy(alpha = 0.8f),
                        startAngle = 0f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = Offset(px - r * 1.7f, py - r * 1.7f),
                        size = Size(r * 3.4f, r * 3.4f),
                        style = Stroke(2f, cap = StrokeCap.Round),
                    )
                }
            }

            else -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(BoneParchment, primaryColor, primaryColor.copy(alpha = 0.25f)),
                        center = Offset(px, py),
                        radius = r * 1.65f,
                    ),
                    center = Offset(px, py),
                    radius = r * 1.42f,
                )
            }
        }
    }
}

internal fun DrawScope.drawParticles(w: Float, h: Float, particles: List<SparkParticle>) {
    for (p in particles) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        drawCircle(
            color = p.color.copy(alpha = alpha),
            radius = p.size * alpha + 1.5f,
            center = Offset(p.x * w, p.y * h),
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
        // Subtle drop shadow for legibility
        drawText(
            textMeasurer.measure(
                text = c.text,
                style = TextStyle(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.Black.copy(alpha = alpha * 0.7f),
                ),
            ),
            topLeft = Offset(x + 1.5f, y + 1.5f),
        )
        drawText(result, topLeft = Offset(x, y))
    }
}
