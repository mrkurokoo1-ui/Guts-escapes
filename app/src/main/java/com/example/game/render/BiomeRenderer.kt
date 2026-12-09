package com.example.game.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.example.game.AmbientMote
import com.example.game.BerserkEngine
import com.example.game.GameUiState
import com.example.game.WorldBiome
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
    val pxUnit = (minOf(w, h) / 140f).coerceAtLeast(3f)

    // 1. Stepped 16-bit Sky Bands (pixelated retro gradient bands!)
    val bandCount = 10
    val bandH = groundY / bandCount
    for (b in 0 until bandCount) {
        val frac = b.toFloat() / (bandCount - 1)
        val bandColor = if (frac < 0.5f) {
            lerp(skyTop, skyMid, frac * 2f)
        } else {
            lerp(skyMid, skyHorizon, (frac - 0.5f) * 2f)
        }
        drawRect(
            color = bandColor,
            topLeft = Offset(0f, b * bandH),
            size = Size(w, bandH + 1f),
        )
    }

    // 2. Pixel Stars / Astral Dust
    val starScroll = (state.worldScroll * w * 0.03f)
    for (i in 0 until 24) {
        val sx = (((i * 173 + 41) % 1000) / 1000f * w - starScroll + w * 4f) % w
        val sy = (((i * 257 + 19) % 1000) / 1000f) * groundY * 0.55f
        val twinkle = if (((state.runCycle * 1.8f + i).toInt() % 3) == 0) 0.7f else 0.35f
        val sz = if (i % 4 == 0) pxUnit * 1.2f else pxUnit * 0.75f
        drawRect(
            color = coronaColor.copy(alpha = twinkle * 0.55f),
            topLeft = Offset(sx, sy),
            size = Size(sz, sz),
        )
    }

    // 3. Stepped Pixel Eclipse Sun!
    val sunCenter = Offset(w * 0.68f, h * 0.24f)
    val sunRadius = minOf(w, h) * 0.105f
    val sunGridPx = (sunRadius * 2f / 14f).coerceAtLeast(4f)
    val sunOriginX = sunCenter.x - 7f * sunGridPx
    val sunOriginY = sunCenter.y - 7f * sunGridPx

    // Pixelated corona square halo
    drawRect(
        color = coronaColor.copy(alpha = 0.22f),
        topLeft = Offset(sunOriginX - sunGridPx * 2f, sunOriginY - sunGridPx * 2f),
        size = Size(18f * sunGridPx, 18f * sunGridPx),
    )
    drawPixelSprite(
        rows = ECLIPSE_SUN_SPRITE,
        palette = mapOf(
            'c' to coronaColor,
            'd' to Color(0xFF040307),
            'g' to coronaColor.copy(alpha = 0.5f),
        ),
        originX = sunOriginX,
        originY = sunOriginY,
        pixelSize = sunGridPx,
    )

    // 4. Stepped Pixel Far Parallax Layer
    drawPixelFarLayer(w, h, groundY, state.worldScroll, curr, farColor, coronaColor, pxUnit)

    // 5. Pixel Midground Plants / Trees / Ruined Pillars / Swords
    drawPixelMidLayer(w, h, groundY, state.worldScroll, curr, midColor, rimColor, pxUnit)

    // 6. Stepped Horizon Mist Strip
    drawRect(mistColor.copy(alpha = 0.22f), Offset(0f, groundY - pxUnit * 7f), Size(w, pxUnit * 4f))
    drawRect(mistColor.copy(alpha = 0.40f), Offset(0f, groundY - pxUnit * 3f), Size(w, pxUnit * 3f))

    // 7. Square Pixel Weather Motes
    drawAmbientMotes(w, h, state.ambientMotes, moteColor, pxUnit)

    // 8. Pixel Brick & Grass/Moss Ground
    drawPixelGround(w, h, groundY, state.worldScroll, groundTop, groundBottom, rimColor, pxUnit)
}

private fun DrawScope.drawPixelFarLayer(
    w: Float,
    h: Float,
    groundY: Float,
    worldScroll: Float,
    biome: WorldBiome,
    farColor: Color,
    accentColor: Color,
    px: Float,
) {
    val farSpan = w * 0.32f
    val farOffset = (worldScroll * w * 0.13f) % farSpan
    var rx = -farOffset - farSpan
    var idx = 0

    while (rx < w + farSpan) {
        val hFactor = 0.14f + ((idx * 37) % 8) * 0.018f
        val peakH = h * hFactor
        val blockW = farSpan * 0.72f

        when (biome) {
            WorldBiome.TOWER_OF_CONVICTION -> {
                val tw = blockW * 0.45f
                val tx = rx + blockW * 0.22f
                drawRect(farColor, Offset(tx, groundY - peakH * 0.85f), Size(tw, peakH * 0.85f))
                drawRect(farColor, Offset(tx + tw * 0.2f, groundY - peakH * 1.1f), Size(tw * 0.6f, peakH * 0.25f))
                drawRect(farColor, Offset(tx + tw * 0.4f, groundY - peakH * 1.25f), Size(tw * 0.2f, peakH * 0.15f))
                drawRect(accentColor.copy(alpha = 0.35f), Offset(tx + tw * 0.44f, groundY - peakH * 0.65f), Size(px * 1.4f, px * 4f))
            }

            WorldBiome.ECLIPSE_ABYSS -> {
                val mw = blockW * 0.32f
                val mx = rx + blockW * 0.3f
                drawRect(farColor, Offset(mx, groundY - peakH * 1.1f), Size(mw, peakH * 1.1f))
                drawRect(farColor, Offset(mx + mw * 0.2f, groundY - peakH * 1.25f), Size(mw * 0.6f, peakH * 0.15f))
                drawRect(accentColor.copy(alpha = 0.28f), Offset(mx, groundY - peakH * 1.1f), Size(px, peakH * 1.1f))
            }

            else -> {
                // Stepped 3-tier pixel mountains / canopy ridges
                drawRect(farColor, Offset(rx, groundY - peakH * 0.45f), Size(blockW, peakH * 0.45f))
                drawRect(farColor, Offset(rx + blockW * 0.18f, groundY - peakH * 0.75f), Size(blockW * 0.64f, peakH * 0.30f))
                drawRect(farColor, Offset(rx + blockW * 0.36f, groundY - peakH), Size(blockW * 0.28f, peakH * 0.25f))
            }
        }
        rx += farSpan * 0.82f
        idx++
    }
}

private fun DrawScope.drawPixelMidLayer(
    w: Float,
    h: Float,
    groundY: Float,
    worldScroll: Float,
    biome: WorldBiome,
    midColor: Color,
    accentColor: Color,
    px: Float,
) {
    val midSpan = w * 0.22f
    val midOffset = (worldScroll * w * 0.38f) % midSpan
    var mx = -midOffset - midSpan
    var idx = 0

    while (mx < w + midSpan) {
        val propH = h * (0.08f + ((idx * 29) % 6) * 0.015f)
        val xPos = mx + midSpan * 0.28f

        when (biome) {
            WorldBiome.ASTRAL_MIRE -> {
                // Pixel gnarled swamp trees & spore bushes
                drawRect(midColor, Offset(xPos, groundY - propH), Size(px * 2.2f, propH))
                drawRect(midColor, Offset(xPos - px * 3f, groundY - propH * 0.78f), Size(px * 8f, px * 2.4f))
                drawRect(accentColor.copy(alpha = 0.6f), Offset(xPos + px * 3.5f, groundY - propH * 0.86f), Size(px * 1.6f, px * 1.6f))
            }

            WorldBiome.CURSED_MOOR -> {
                // Pixel battlefield swords & wild dark shrubs
                drawRect(midColor, Offset(xPos, groundY - propH), Size(px * 1.5f, propH))
                drawRect(midColor, Offset(xPos - px * 2f, groundY - propH * 0.72f), Size(px * 5.5f, px * 1.4f))
                if (idx % 2 == 0) {
                    drawRect(Color(0xFF28462C).copy(alpha = 0.7f), Offset(xPos + px * 4f, groundY - px * 3f), Size(px * 4f, px * 3f))
                }
            }

            WorldBiome.TOWER_OF_CONVICTION -> {
                // Pixel iron gibbet posts
                drawRect(midColor, Offset(xPos, groundY - propH * 1.1f), Size(px * 1.8f, propH * 1.1f))
                drawRect(midColor, Offset(xPos, groundY - propH * 1.1f), Size(px * 6f, px * 1.6f))
                drawRect(accentColor.copy(alpha = 0.45f), Offset(xPos + px * 4.5f, groundY - propH * 0.82f), Size(px * 2f, px * 2.5f))
            }

            WorldBiome.CRYSTAL_DRAGON_KEEP -> {
                // Stepped pixel crystal spires
                drawRect(midColor, Offset(xPos - px * 2f, groundY - propH * 0.55f), Size(px * 5f, propH * 0.55f))
                drawRect(midColor, Offset(xPos - px, groundY - propH), Size(px * 3f, propH * 0.45f))
                drawRect(accentColor.copy(alpha = 0.5f), Offset(xPos, groundY - propH), Size(px, propH * 0.85f))
            }

            WorldBiome.ECLIPSE_ABYSS -> {
                // Floating pixel astral monoliths
                val floatY = groundY - propH * 0.65f + sin(worldScroll * 4f + idx) * px * 1.5f
                drawRect(midColor, Offset(xPos - px * 1.5f, floatY - propH * 0.4f), Size(px * 3.5f, propH * 0.75f))
                drawRect(accentColor.copy(alpha = 0.55f), Offset(xPos - px * 1.5f, floatY - propH * 0.4f), Size(px, propH * 0.75f))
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
    px: Float,
) {
    for (m in motes) {
        val pulse = 0.65f + 0.35f * sin(m.phase)
        val sz = (m.size * 1.1f).coerceAtLeast(px * 0.6f)
        drawRect(
            color = moteColor.copy(alpha = (m.alpha * pulse).coerceIn(0f, 1f)),
            topLeft = Offset(m.x * w, m.y * h),
            size = Size(sz, sz),
        )
    }
}

private fun DrawScope.drawPixelGround(
    w: Float,
    h: Float,
    groundY: Float,
    worldScroll: Float,
    groundTop: Color,
    groundBottom: Color,
    rimColor: Color,
    px: Float,
) {
    // Ground base layers (stepped pixel strata)
    val groundH = h - groundY
    drawRect(groundBottom, Offset(0f, groundY), Size(w, groundH))
    drawRect(groundTop, Offset(0f, groundY), Size(w, groundH * 0.42f))
    drawRect(rimColor.copy(alpha = 0.92f), Offset(0f, groundY), Size(w, px * 1.2f))

    // Pixelated stone blocks & surface grass/moss tufts
    val tileW = w * 0.12f
    val scrollPx = (worldScroll * w) % tileW
    var x = -scrollPx
    var idx = 0
    while (x < w + tileW) {
        // Brick seam
        drawRect(Color.Black.copy(alpha = 0.55f), Offset(x, groundY + px * 1.5f), Size(px * 0.9f, px * 4f))
        drawRect(Color.White.copy(alpha = 0.08f), Offset(x + px * 1.5f, groundY + px * 2.2f), Size(tileW * 0.65f, px * 0.9f))

        // Second staggered brick row
        drawRect(Color.Black.copy(alpha = 0.45f), Offset(x + tileW * 0.5f, groundY + px * 5.8f), Size(px * 0.9f, px * 4.5f))

        // Tiny pixel grass / moss / crystal blades along rim
        if (idx % 2 == 0) {
            drawRect(rimColor.copy(alpha = 0.75f), Offset(x + tileW * 0.25f, groundY - px * 1.1f), Size(px * 1.2f, px * 1.2f))
            drawRect(rimColor.copy(alpha = 0.6f), Offset(x + tileW * 0.25f + px * 1.6f, groundY - px * 0.8f), Size(px, px))
        }
        x += tileW
        idx++
    }
}

private val ECLIPSE_SUN_SPRITE = arrayOf(
    "....cccccc....",
    "..ccggggggcc..",
    ".cggddddddggc.",
    ".cgddddddddgc.",
    "cgddddddddddgc",
    "cgddddddddddgc",
    "cgddddddddddgc",
    "cgddddddddddgc",
    "cgddddddddddgc",
    "cgddddddddddgc",
    ".cgddddddddgc.",
    ".cggddddddggc.",
    "..ccggggggcc..",
    "....cccccc....",
)
