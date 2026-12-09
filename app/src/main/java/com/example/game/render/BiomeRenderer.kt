package com.example.game.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.example.game.AmbientMote
import com.example.game.BerserkEngine
import com.example.game.GameUiState
import com.example.game.WorldBiome
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawEvolvingWorld(w: Float, h: Float, state: GameUiState) {
    val t = state.biomeTransition.coerceIn(0f, 1f)
    val prev = state.previousBiome
    val curr = state.currentBiome

    val skyTop = lerp(prev.skyTop, curr.skyTop, t)
    val skyMid = lerp(prev.skyMid, curr.skyMid, t)
    val skyHorizon = lerp(prev.skyHorizon, curr.skyHorizon, t)
    val coronaColor = lerp(prev.coronaColor, curr.coronaColor, t)
    val farColor = lerp(prev.farSilhouetteColor, curr.farSilhouetteColor, t)
    val midColor = lerp(prev.midSilhouetteColor, curr.midSilhouetteColor, t)
    val groundTop = lerp(prev.groundTop, curr.groundTop, t)
    val groundBottom = lerp(prev.groundBottom, curr.groundBottom, t)
    val rimColor = lerp(prev.rimColor, curr.rimColor, t)
    val mistColor = lerp(prev.mistColor, curr.mistColor, t)
    val moteColor = lerp(prev.moteColor, curr.moteColor, t)

    val groundY = h * BerserkEngine.GROUND_Y

    // 1. Multi-stop Eclipse Sky Gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(skyTop, skyMid, skyHorizon, groundBottom),
            startY = 0f,
            endY = groundY,
        ),
        size = Size(w, groundY),
    )

    // Subtle atmospheric stars / astral dust high in sky
    val starScroll = (state.worldScroll * w * 0.03f)
    for (i in 0 until 24) {
        val sx = (((i * 173 + 41) % 1000) / 1000f * w - starScroll + w * 4f) % w
        val sy = (((i * 257 + 19) % 1000) / 1000f) * groundY * 0.55f
        val twinkle = 0.25f + 0.45f * (0.5f + 0.5f * sin(state.runCycle * 0.4f + i))
        drawCircle(
            color = coronaColor.copy(alpha = twinkle * 0.45f),
            radius = if (i % 4 == 0) 2.4f else 1.4f,
            center = Offset(sx, sy),
        )
    }

    // 2. The Eclipse Sun with Solar Corona & Astral Halo
    val sunCenter = Offset(w * 0.68f, h * 0.24f)
    val sunRadius = minOf(w, h) * 0.105f
    val pulse = 1f + sin(state.runCycle * 0.45f) * 0.06f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                coronaColor.copy(alpha = 0.72f),
                coronaColor.copy(alpha = 0.24f),
                Color.Transparent,
            ),
            center = sunCenter,
            radius = sunRadius * 2.9f * pulse,
        ),
        center = sunCenter,
        radius = sunRadius * 2.9f * pulse,
    )

    // Solar prominence rays around the Eclipse
    val rayCount = 12
    for (i in 0 until rayCount) {
        val angle = (i * (2f * PI.toFloat() / rayCount)) + state.runCycle * 0.025f
        val inner = sunRadius * 1.04f
        val outer = sunRadius * (1.28f + 0.16f * sin(state.runCycle * 0.7f + i * 1.3f))
        drawLine(
            color = coronaColor.copy(alpha = 0.55f),
            start = Offset(sunCenter.x + cos(angle) * inner, sunCenter.y + sin(angle) * inner),
            end = Offset(sunCenter.x + cos(angle) * outer, sunCenter.y + sin(angle) * outer),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round,
        )
    }

    drawCircle(color = coronaColor, radius = sunRadius * 1.09f, center = sunCenter)
    drawCircle(color = Color(0xFF040307), radius = sunRadius, center = sunCenter)

    // Outer arcane ring for Abyss / Conviction / Caldera
    if (curr == WorldBiome.ECLIPSE_ABYSS || curr == WorldBiome.CRYSTAL_DRAGON_KEEP) {
        drawCircle(
            color = coronaColor.copy(alpha = 0.35f),
            radius = sunRadius * 1.55f,
            center = sunCenter,
            style = Stroke(width = 1.6f),
        )
    }

    // 3. Far Parallax Layer (changes geometry per active biome!)
    drawFarParallaxLayer(w, h, groundY, state.worldScroll, curr, farColor, coronaColor)

    // 4. Midground Parallax Layer (swords, gnarled swamp trees, gibbets, crystals, monoliths)
    drawMidParallaxLayer(w, h, groundY, state.worldScroll, curr, midColor, rimColor)

    // 5. Rolling Horizon Mist Band
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, mistColor.copy(alpha = 0.28f), mistColor.copy(alpha = 0.52f)),
            startY = groundY - h * 0.16f,
            endY = groundY,
        ),
        topLeft = Offset(0f, groundY - h * 0.16f),
        size = Size(w, h * 0.16f),
    )

    // 6. Ambient Drifting Weather Motes (embers, spores, ash, astral dust)
    drawAmbientMotes(w, h, state.ambientMotes, moteColor)

    // 7. Detailed Cursed Ground & Stone Slabs
    drawCursedGround(w, h, groundY, state.worldScroll, groundTop, groundBottom, rimColor)
}

private fun DrawScope.drawFarParallaxLayer(
    w: Float,
    h: Float,
    groundY: Float,
    worldScroll: Float,
    biome: WorldBiome,
    farColor: Color,
    accentColor: Color,
) {
    val farSpan = w * 0.34f
    val farOffset = (worldScroll * w * 0.13f) % farSpan
    var rx = -farOffset - farSpan
    var idx = 0

    while (rx < w + farSpan) {
        val hFactor = 0.15f + ((idx * 37) % 10) * 0.017f
        val peakH = h * hFactor
        val peakW = farSpan * 0.85f

        when (biome) {
            WorldBiome.TOWER_OF_CONVICTION -> {
                // Tall jagged gothic cathedral towers & flying buttresses
                val towerW = peakW * 0.42f
                val towerX = rx + peakW * 0.2f
                val towerPath = Path().apply {
                    moveTo(towerX, groundY)
                    lineTo(towerX + towerW * 0.08f, groundY - peakH * 0.72f)
                    lineTo(towerX + towerW * 0.5f, groundY - peakH * 1.15f)
                    lineTo(towerX + towerW * 0.92f, groundY - peakH * 0.72f)
                    lineTo(towerX + towerW, groundY)
                    close()
                }
                drawPath(towerPath, farColor)
                // Narrow glowing cathedral lancet window
                if (idx % 2 == 0) {
                    drawLine(
                        color = accentColor.copy(alpha = 0.28f),
                        start = Offset(towerX + towerW * 0.5f, groundY - peakH * 0.62f),
                        end = Offset(towerX + towerW * 0.5f, groundY - peakH * 0.40f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            WorldBiome.ASTRAL_MIRE -> {
                // Twisted swamp canopy mounds & gnarled ancient tree trunks
                val mound = Path().apply {
                    moveTo(rx, groundY)
                    quadraticTo(rx + peakW * 0.25f, groundY - peakH * 0.65f, rx + peakW * 0.5f, groundY - peakH * 0.52f)
                    quadraticTo(rx + peakW * 0.78f, groundY - peakH * 0.85f, rx + peakW, groundY)
                    close()
                }
                drawPath(mound, farColor)
            }

            WorldBiome.CRYSTAL_DRAGON_KEEP -> {
                // Sharp volcanic crags & giant faceted crystal clusters
                val crag = Path().apply {
                    moveTo(rx, groundY)
                    lineTo(rx + peakW * 0.18f, groundY - peakH * 0.62f)
                    lineTo(rx + peakW * 0.42f, groundY - peakH * 1.12f)
                    lineTo(rx + peakW * 0.60f, groundY - peakH * 0.55f)
                    lineTo(rx + peakW * 0.78f, groundY - peakH * 0.88f)
                    lineTo(rx + peakW, groundY)
                    close()
                }
                drawPath(crag, farColor)
                drawLine(
                    color = accentColor.copy(alpha = 0.25f),
                    start = Offset(rx + peakW * 0.42f, groundY - peakH * 1.12f),
                    end = Offset(rx + peakW * 0.48f, groundY - peakH * 0.55f),
                    strokeWidth = 2f,
                )
            }

            WorldBiome.ECLIPSE_ABYSS -> {
                // Towering Eclipse monoliths / Giant God Hand finger silhouettes!
                val monoW = peakW * 0.26f
                val mx = rx + peakW * 0.35f
                val mono = Path().apply {
                    moveTo(mx, groundY)
                    lineTo(mx + monoW * 0.15f, groundY - peakH * 1.05f)
                    lineTo(mx + monoW * 0.5f, groundY - peakH * 1.22f)
                    lineTo(mx + monoW * 0.85f, groundY - peakH * 1.02f)
                    lineTo(mx + monoW, groundY)
                    close()
                }
                drawPath(mono, farColor)
                drawPath(mono, accentColor.copy(alpha = 0.22f), style = Stroke(1.6f))
            }

            WorldBiome.CURSED_MOOR -> {
                // Jagged gothic hills & shattered citadel spires
                val path = Path().apply {
                    moveTo(rx, groundY)
                    lineTo(rx + peakW * 0.22f, groundY - peakH * 0.68f)
                    lineTo(rx + peakW * 0.48f, groundY - peakH)
                    lineTo(rx + peakW * 0.76f, groundY - peakH * 0.60f)
                    lineTo(rx + peakW, groundY)
                    close()
                }
                drawPath(path, farColor)
            }
        }
        rx += farSpan * 0.78f
        idx++
    }
}

private fun DrawScope.drawMidParallaxLayer(
    w: Float,
    h: Float,
    groundY: Float,
    worldScroll: Float,
    biome: WorldBiome,
    midColor: Color,
    accentColor: Color,
) {
    val midSpan = w * 0.24f
    val midOffset = (worldScroll * w * 0.38f) % midSpan
    var mx = -midOffset - midSpan
    var idx = 0

    while (mx < w + midSpan) {
        val propH = h * (0.075f + ((idx * 29) % 7) * 0.014f)
        val px = mx + midSpan * 0.25f

        when (biome) {
            WorldBiome.CURSED_MOOR -> {
                // Hill of Swords: slanted battlefield blades & ragged banners
                drawLine(midColor, Offset(px, groundY), Offset(px + 8f, groundY - propH), strokeWidth = 4.5f)
                drawLine(midColor, Offset(px - 7f, groundY - propH * 0.66f), Offset(px + 13f, groundY - propH * 0.70f), strokeWidth = 3.2f)
                if (idx % 3 == 0) {
                    val banner = Path().apply {
                        moveTo(px + 6f, groundY - propH * 0.85f)
                        lineTo(px + 22f, groundY - propH * 0.75f)
                        lineTo(px + 14f, groundY - propH * 0.55f)
                        close()
                    }
                    drawPath(banner, accentColor.copy(alpha = 0.35f))
                }
            }

            WorldBiome.ASTRAL_MIRE -> {
                // Crooked dead mire trees & glowing swamp spore bulbs
                drawLine(midColor, Offset(px, groundY), Offset(px - 6f, groundY - propH), strokeWidth = 5.5f, cap = StrokeCap.Round)
                drawLine(midColor, Offset(px - 4f, groundY - propH * 0.65f), Offset(px + 14f, groundY - propH * 0.92f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawCircle(accentColor.copy(alpha = 0.55f), radius = 3.5f, center = Offset(px + 14f, groundY - propH * 0.92f))
            }

            WorldBiome.TOWER_OF_CONVICTION -> {
                // Iron gibbet posts & broken gothic arches
                drawLine(midColor, Offset(px, groundY), Offset(px, groundY - propH * 1.1f), strokeWidth = 5f)
                drawLine(midColor, Offset(px, groundY - propH * 1.05f), Offset(px + 20f, groundY - propH * 1.05f), strokeWidth = 4f)
                drawCircle(accentColor.copy(alpha = 0.35f), radius = 5f, center = Offset(px + 18f, groundY - propH * 0.78f), style = Stroke(2f))
            }

            WorldBiome.CRYSTAL_DRAGON_KEEP -> {
                // Glowing corundum crystal shards erupting from ground
                val shard = Path().apply {
                    moveTo(px - 7f, groundY)
                    lineTo(px + 3f, groundY - propH)
                    lineTo(px + 12f, groundY)
                    close()
                }
                drawPath(shard, midColor)
                drawPath(shard, accentColor.copy(alpha = 0.45f), style = Stroke(1.8f))
            }

            WorldBiome.ECLIPSE_ABYSS -> {
                // Floating jagged astral obelisk shards
                val floatY = groundY - propH * 0.65f + sin(worldScroll * 4f + idx) * 6f
                val obelisk = Path().apply {
                    moveTo(px, floatY - propH * 0.45f)
                    lineTo(px + 8f, floatY)
                    lineTo(px, floatY + propH * 0.35f)
                    lineTo(px - 8f, floatY)
                    close()
                }
                drawPath(obelisk, midColor)
                drawPath(obelisk, accentColor.copy(alpha = 0.5f), style = Stroke(1.6f))
            }
        }
        mx += midSpan
        idx++
    }
}

private fun DrawScope.drawAmbientMotes(
    w: Float,
    h: Float,
    motes: List<AmbientMote>,
    moteColor: Color,
) {
    for (m in motes) {
        val pulse = 0.65f + 0.35f * sin(m.phase)
        drawCircle(
            color = moteColor.copy(alpha = (m.alpha * pulse).coerceIn(0f, 1f)),
            radius = m.size,
            center = Offset(m.x * w, m.y * h),
        )
    }
}

private fun DrawScope.drawCursedGround(
    w: Float,
    h: Float,
    groundY: Float,
    worldScroll: Float,
    groundTop: Color,
    groundBottom: Color,
    rimColor: Color,
) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(groundTop, groundBottom),
            startY = groundY,
            endY = h,
        ),
        topLeft = Offset(0f, groundY),
        size = Size(w, h - groundY),
    )

    // Glowing horizon rim line + soft top glow
    drawLine(
        color = rimColor.copy(alpha = 0.9f),
        start = Offset(0f, groundY),
        end = Offset(w, groundY),
        strokeWidth = 3.6f,
    )
    drawLine(
        color = rimColor.copy(alpha = 0.25f),
        start = Offset(0f, groundY + 4f),
        end = Offset(w, groundY + 4f),
        strokeWidth = 6f,
    )

    // Beveled stone pavers, cracks, and glowing fissures
    val tileW = w * 0.13f
    val scrollPx = (worldScroll * w) % tileW
    var x = -scrollPx
    var tileIdx = 0
    while (x < w + tileW) {
        drawLine(
            color = Color.White.copy(alpha = 0.08f),
            start = Offset(x + 4f, groundY + 8f),
            end = Offset(x + tileW - 10f, groundY + 8f),
            strokeWidth = 2f,
        )
        drawLine(
            color = Color.Black.copy(alpha = 0.55f),
            start = Offset(x, groundY + 2f),
            end = Offset(x - 16f, groundY + 34f),
            strokeWidth = 2.6f,
        )
        if (tileIdx % 2 == 0) {
            drawLine(
                color = rimColor.copy(alpha = 0.30f),
                start = Offset(x + tileW * 0.35f, groundY + 14f),
                end = Offset(x + tileW * 0.62f, groundY + 22f),
                strokeWidth = 2f,
                cap = StrokeCap.Round,
            )
        }
        x += tileW
        tileIdx++
    }
}
