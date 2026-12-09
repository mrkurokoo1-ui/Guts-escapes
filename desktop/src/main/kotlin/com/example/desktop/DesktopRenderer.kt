package com.example.desktop

import com.example.game.BerserkEngine
import com.example.game.GameUiState
import com.example.game.GutsAction
import com.example.game.GutsSkin
import com.example.game.MonsterSkin
import com.example.game.ObstacleKind
import com.example.game.PlatformKind
import com.example.game.ProjectileKind
import com.example.game.PursuerType
import com.example.game.WorldBiome
import com.example.game.shared.GameColor
import com.example.game.shared.GameColors
import com.example.game.shared.PixelSpriteBank
import java.awt.AlphaComposite
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.geom.AffineTransform
import java.awt.image.BufferedImage
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun GameColor.toAwt(): Color = Color(toIntArgb(), true)

fun contrastAwtFor(bg: Color): Color {
    val lum = (0.299 * bg.red + 0.587 * bg.green + 0.114 * bg.blue) / 255.0
    return if (lum > 0.45) GameColors.EclipseObsidian.toAwt() else GameColors.BoneParchment.toAwt()
}

fun borderAwtFor(bg: Color): Color {
    val lum = (0.299 * bg.red + 0.587 * bg.green + 0.114 * bg.blue) / 255.0
    return if (lum < 0.08) Color(184, 196, 212, 220) else Color(bg.red, bg.green, bg.blue, 240)
}

object DesktopRenderer {

    fun drawWorldAndEntities(g: Graphics2D, w: Float, h: Float, state: GameUiState, calloutFont: Font) {
        val shakeMag = if (state.screenShakeEnabled) state.screenShake * 10f else 0f
        val shakeX = if (shakeMag > 0.2f) sin(state.runCycle * 19f) * shakeMag else 0f
        val shakeY = if (shakeMag > 0.2f) cos(state.runCycle * 23f) * shakeMag * 0.7f else 0f

        val oldTx = g.transform
        g.translate(shakeX.toDouble(), shakeY.toDouble())

        drawEvolvingWorld(g, w, h, state)
        drawPlatforms(g, w, h, state)
        drawObstacles(g, w, h, state)
        drawOrbs(g, w, h, state)
        drawPursuer(g, w, h, state)
        drawAfterimages(g, w, h, state)
        drawGuts(g, w, h, state)
        drawProjectiles(g, w, h, state)
        drawParticles(g, w, h, state)
        drawCallouts(g, w, h, state, calloutFont)

        g.transform = oldTx
    }

    private data class SpriteCacheKey(
        val rowsIdentity: Int,
        val palette: Map<Char, GameColor>,
        val tintArgb: Int,
        val hasTint: Boolean,
        val tintStrengthBits: Int,
    )

    private val spriteCache = object : LinkedHashMap<SpriteCacheKey, BufferedImage>(96, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<SpriteCacheKey, BufferedImage>?): Boolean {
            return size > 96
        }
    }

    @Synchronized
    private fun getOrBuildSprite(
        rows: Array<String>,
        palette: Map<Char, GameColor>,
        tintOverlay: GameColor?,
        tintStrength: Float,
    ): BufferedImage {
        val key = SpriteCacheKey(
            rowsIdentity = System.identityHashCode(rows),
            palette = palette,
            tintArgb = tintOverlay?.toIntArgb() ?: 0,
            hasTint = tintOverlay != null,
            tintStrengthBits = tintStrength.toRawBits(),
        )
        spriteCache[key]?.let { return it }

        val h = rows.size
        val w = rows.maxOfOrNull { it.length } ?: 1
        val img = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB)
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
            val row = rows[y]
            val offset = y * w
            val len = row.length
            for (x in 0 until len) {
                val ch = row[x]
                if (ch == '.' || ch == ' ') continue
                val baseColor = palette[ch] ?: continue
                val finalColor = if (tintOverlay != null && ch != 'k' && ch != 'e' && ch != 'w') {
                    GameColor.lerp(baseColor, tintOverlay, tintStrength)
                } else {
                    baseColor
                }
                pixels[offset + x] = finalColor.toIntArgb()
            }
        }
        img.setRGB(0, 0, w, h, pixels, 0, w)
        spriteCache[key] = img
        return img
    }

    fun drawPixelSprite(
        g: Graphics2D,
        rows: Array<String>,
        palette: Map<Char, GameColor>,
        originX: Float,
        originY: Float,
        pixelSize: Float,
        alpha: Float = 1f,
        tintOverlay: GameColor? = null,
        tintStrength: Float = 0.42f,
    ) {
        if (rows.isEmpty() || pixelSize <= 0f) return
        val img = getOrBuildSprite(rows, palette, tintOverlay, tintStrength)
        val dstW = ceil((img.width * pixelSize).toDouble()).toInt().coerceAtLeast(1)
        val dstH = ceil((img.height * pixelSize).toDouble()).toInt().coerceAtLeast(1)
        val oldInterp = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION)
        val oldComp = g.composite
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR)
        if (alpha < 0.999f) {
            g.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha.coerceIn(0f, 1f))
        }
        g.drawImage(img, originX.roundToInt(), originY.roundToInt(), dstW, dstH, null)
        g.composite = oldComp
        if (oldInterp != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp)
        }
    }

    fun drawGutsPreview(g: Graphics2D, skin: GutsSkin, cx: Float, groundY: Float, unit: Float) {
        val rows = PixelSpriteBank.gutsSprite(skin, GutsAction.RUNNING, isBlocking = false, frameB = false)
        val px = (unit / 101f).coerceAtLeast(0.45f)
        val sw = rows[0].length * px
        val sh = rows.size * px
        drawPixelSprite(
            g = g,
            rows = rows,
            palette = PixelSpriteBank.gutsPalette(skin),
            originX = cx - sw * 0.5f,
            originY = groundY - sh,
            pixelSize = px,
        )
    }

    fun drawPursuerPreview(g: Graphics2D, pursuer: PursuerType, skin: MonsterSkin, cx: Float, groundY: Float, unit: Float) {
        val sprite = PixelSpriteBank.pursuerSprite(pursuer, skin, frameB = false)
        val px = (unit / sprite.rows.size).coerceAtLeast(0.45f)
        val sw = sprite.rows[0].length * px
        val sh = sprite.rows.size * px
        drawPixelSprite(
            g = g,
            rows = sprite.rows,
            palette = sprite.palette,
            originX = cx - sw * 0.5f,
            originY = groundY - sh,
            pixelSize = px,
            tintOverlay = sprite.tintOverlay,
            tintStrength = sprite.tintStrength,
        )
    }

    private fun drawEvolvingWorld(g: Graphics2D, w: Float, h: Float, state: GameUiState) {
        val t = state.biomeTransition.coerceIn(0f, 1f)
        val prev = state.previousBiome
        val curr = state.currentBiome

        val skyTop = GameColor.lerp(prev.skyTop, curr.skyTop, t)
        val skyMid = GameColor.lerp(prev.skyMid, curr.skyMid, t)
        val skyHorizon = GameColor.lerp(prev.skyHorizon, curr.skyHorizon, t)
        val coronaColor = GameColor.lerp(prev.coronaColor, curr.coronaColor, t)
        val farColor = GameColor.lerp(prev.farSilhouetteColor, curr.farSilhouetteColor, t)
        val midColor = GameColor.lerp(prev.midSilhouetteColor, curr.midSilhouetteColor, t)
        val groundTop = GameColor.lerp(prev.groundTop, curr.groundTop, t)
        val groundBottom = GameColor.lerp(prev.groundBottom, curr.groundBottom, t)
        val rimColor = GameColor.lerp(prev.rimColor, curr.rimColor, t)
        val mistColor = GameColor.lerp(prev.mistColor, curr.mistColor, t)
        val moteColor = GameColor.lerp(prev.moteColor, curr.moteColor, t)

        val groundY = h * BerserkEngine.GROUND_Y
        val pxUnit = (minOf(w, h) / 140f).coerceAtLeast(3f)

        val bandCount = 10
        val bandH = groundY / bandCount
        for (b in 0 until bandCount) {
            val frac = b.toFloat() / (bandCount - 1)
            val bandColor = if (frac < 0.5f) {
                GameColor.lerp(skyTop, skyMid, frac * 2f)
            } else {
                GameColor.lerp(skyMid, skyHorizon, (frac - 0.5f) * 2f)
            }
            g.color = bandColor.toAwt()
            g.fillRect(0, (b * bandH).toInt(), w.toInt() + 1, bandH.toInt() + 2)
        }

        val starScroll = state.worldScroll * w * 0.03f
        for (i in 0 until 24) {
            val sx = (((i * 173 + 41) % 1000) / 1000f * w - starScroll + w * 4f) % w
            val sy = (((i * 257 + 19) % 1000) / 1000f) * groundY * 0.55f
            val twinkle = if (((state.runCycle * 1.8f + i).toInt() % 3) == 0) 0.7f else 0.35f
            val sz = if (i % 4 == 0) pxUnit * 1.2f else pxUnit * 0.75f
            g.color = coronaColor.copy(alpha = twinkle * 0.55f).toAwt()
            g.fillRect(sx.toInt(), sy.toInt(), sz.toInt(), sz.toInt())
        }

        val sunCenterX = w * 0.68f
        val sunCenterY = h * 0.24f
        val sunRadius = minOf(w, h) * 0.105f
        val sunGridPx = (sunRadius * 2f / 14f).coerceAtLeast(4f)
        val sunOriginX = sunCenterX - 7f * sunGridPx
        val sunOriginY = sunCenterY - 7f * sunGridPx

        g.color = coronaColor.copy(alpha = 0.22f).toAwt()
        g.fillRect((sunOriginX - sunGridPx * 2f).toInt(), (sunOriginY - sunGridPx * 2f).toInt(), (18f * sunGridPx).toInt(), (18f * sunGridPx).toInt())
        drawPixelSprite(
            g = g,
            rows = PixelSpriteBank.ECLIPSE_SUN_SPRITE,
            palette = mapOf(
                'c' to coronaColor,
                'd' to GameColor(0xFF040307L),
                'g' to coronaColor.copy(alpha = 0.5f),
            ),
            originX = sunOriginX,
            originY = sunOriginY,
            pixelSize = sunGridPx,
        )

        // Far parallax layer
        val farSpan = w * 0.32f
        val farOffset = (state.worldScroll * w * 0.13f) % farSpan
        var rx = -farOffset - farSpan
        var idx = 0
        g.color = farColor.toAwt()
        while (rx < w + farSpan) {
            val hFactor = 0.14f + ((idx * 37) % 8) * 0.018f
            val peakH = h * hFactor
            val blockW = farSpan * 0.72f
            when (curr) {
                WorldBiome.TOWER_OF_CONVICTION -> {
                    val tw = blockW * 0.45f
                    val tx = rx + blockW * 0.22f
                    g.color = farColor.toAwt()
                    g.fillRect(tx.toInt(), (groundY - peakH * 0.85f).toInt(), tw.toInt(), (peakH * 0.85f).toInt())
                    g.fillRect((tx + tw * 0.2f).toInt(), (groundY - peakH * 1.1f).toInt(), (tw * 0.6f).toInt(), (peakH * 0.25f).toInt())
                    g.fillRect((tx + tw * 0.4f).toInt(), (groundY - peakH * 1.25f).toInt(), (tw * 0.2f).toInt(), (peakH * 0.15f).toInt())
                    g.color = coronaColor.copy(alpha = 0.35f).toAwt()
                    g.fillRect((tx + tw * 0.44f).toInt(), (groundY - peakH * 0.65f).toInt(), (pxUnit * 1.4f).toInt(), (pxUnit * 4f).toInt())
                }
                WorldBiome.ECLIPSE_ABYSS -> {
                    val mw = blockW * 0.32f
                    val mx = rx + blockW * 0.3f
                    g.color = farColor.toAwt()
                    g.fillRect(mx.toInt(), (groundY - peakH * 1.1f).toInt(), mw.toInt(), (peakH * 1.1f).toInt())
                    g.fillRect((mx + mw * 0.2f).toInt(), (groundY - peakH * 1.25f).toInt(), (mw * 0.6f).toInt(), (peakH * 0.15f).toInt())
                    g.color = coronaColor.copy(alpha = 0.28f).toAwt()
                    g.fillRect(mx.toInt(), (groundY - peakH * 1.1f).toInt(), pxUnit.toInt(), (peakH * 1.1f).toInt())
                }
                else -> {
                    g.color = farColor.toAwt()
                    g.fillRect(rx.toInt(), (groundY - peakH * 0.45f).toInt(), blockW.toInt(), (peakH * 0.45f).toInt())
                    g.fillRect((rx + blockW * 0.18f).toInt(), (groundY - peakH * 0.75f).toInt(), (blockW * 0.64f).toInt(), (peakH * 0.30f).toInt())
                    g.fillRect((rx + blockW * 0.36f).toInt(), (groundY - peakH).toInt(), (blockW * 0.28f).toInt(), (peakH * 0.25f).toInt())
                }
            }
            rx += farSpan * 0.82f
            idx++
        }

        // Midground layer
        val midSpan = w * 0.22f
        val midOffset = (state.worldScroll * w * 0.38f) % midSpan
        var mx = -midOffset - midSpan
        var midIdx = 0
        while (mx < w + midSpan) {
            val propH = h * (0.08f + ((midIdx * 29) % 6) * 0.015f)
            val xPos = mx + midSpan * 0.28f
            when (curr) {
                WorldBiome.ASTRAL_MIRE -> {
                    g.color = midColor.toAwt()
                    g.fillRect(xPos.toInt(), (groundY - propH).toInt(), (pxUnit * 2.2f).toInt(), propH.toInt())
                    g.fillRect((xPos - pxUnit * 3f).toInt(), (groundY - propH * 0.78f).toInt(), (pxUnit * 8f).toInt(), (pxUnit * 2.4f).toInt())
                    g.color = rimColor.copy(alpha = 0.6f).toAwt()
                    g.fillRect((xPos + pxUnit * 3.5f).toInt(), (groundY - propH * 0.86f).toInt(), (pxUnit * 1.6f).toInt(), (pxUnit * 1.6f).toInt())
                }
                WorldBiome.CURSED_MOOR -> {
                    g.color = midColor.toAwt()
                    g.fillRect(xPos.toInt(), (groundY - propH).toInt(), (pxUnit * 1.5f).toInt(), propH.toInt())
                    g.fillRect((xPos - pxUnit * 2f).toInt(), (groundY - propH * 0.72f).toInt(), (pxUnit * 5.5f).toInt(), (pxUnit * 1.4f).toInt())
                    if (midIdx % 2 == 0) {
                        g.color = Color(40, 70, 44, 180)
                        g.fillRect((xPos + pxUnit * 4f).toInt(), (groundY - pxUnit * 3f).toInt(), (pxUnit * 4f).toInt(), (pxUnit * 3f).toInt())
                    }
                }
                WorldBiome.TOWER_OF_CONVICTION -> {
                    g.color = midColor.toAwt()
                    g.fillRect(xPos.toInt(), (groundY - propH * 1.1f).toInt(), (pxUnit * 1.8f).toInt(), (propH * 1.1f).toInt())
                    g.fillRect(xPos.toInt(), (groundY - propH * 1.1f).toInt(), (pxUnit * 6f).toInt(), (pxUnit * 1.6f).toInt())
                    g.color = rimColor.copy(alpha = 0.45f).toAwt()
                    g.fillRect((xPos + pxUnit * 4.5f).toInt(), (groundY - propH * 0.82f).toInt(), (pxUnit * 2f).toInt(), (pxUnit * 2.5f).toInt())
                }
                WorldBiome.CRYSTAL_DRAGON_KEEP -> {
                    g.color = midColor.toAwt()
                    g.fillRect((xPos - pxUnit * 2f).toInt(), (groundY - propH * 0.55f).toInt(), (pxUnit * 5f).toInt(), (propH * 0.55f).toInt())
                    g.fillRect((xPos - pxUnit).toInt(), (groundY - propH).toInt(), (pxUnit * 3f).toInt(), (propH * 0.45f).toInt())
                    g.color = rimColor.copy(alpha = 0.5f).toAwt()
                    g.fillRect(xPos.toInt(), (groundY - propH).toInt(), pxUnit.toInt(), (propH * 0.85f).toInt())
                }
                WorldBiome.ECLIPSE_ABYSS -> {
                    val floatY = groundY - propH * 0.65f + sin(state.worldScroll * 4f + midIdx) * pxUnit * 1.5f
                    g.color = midColor.toAwt()
                    g.fillRect((xPos - pxUnit * 1.5f).toInt(), (floatY - propH * 0.4f).toInt(), (pxUnit * 3.5f).toInt(), (propH * 0.75f).toInt())
                    g.color = rimColor.copy(alpha = 0.55f).toAwt()
                    g.fillRect((xPos - pxUnit * 1.5f).toInt(), (floatY - propH * 0.4f).toInt(), pxUnit.toInt(), (propH * 0.75f).toInt())
                }
            }
            mx += midSpan
            midIdx++
        }

        g.color = mistColor.copy(alpha = 0.22f).toAwt()
        g.fillRect(0, (groundY - pxUnit * 7f).toInt(), w.toInt() + 1, (pxUnit * 4f).toInt())
        g.color = mistColor.copy(alpha = 0.40f).toAwt()
        g.fillRect(0, (groundY - pxUnit * 3f).toInt(), w.toInt() + 1, (pxUnit * 3f).toInt())

        for (m in state.ambientMotes) {
            val pulse = 0.65f + 0.35f * sin(m.phase)
            val sz = (m.size * 1.1f).coerceAtLeast(pxUnit * 0.6f).toInt()
            g.color = moteColor.copy(alpha = (m.alpha * pulse).coerceIn(0f, 1f)).toAwt()
            g.fillRect((m.x * w).toInt(), (m.y * h).toInt(), sz, sz)
        }

        // Ground strata
        val groundH = h - groundY
        g.color = groundBottom.toAwt()
        g.fillRect(0, groundY.toInt(), w.toInt() + 1, groundH.toInt() + 2)
        g.color = groundTop.toAwt()
        g.fillRect(0, groundY.toInt(), w.toInt() + 1, (groundH * 0.42f).toInt())
        g.color = rimColor.copy(alpha = 0.92f).toAwt()
        g.fillRect(0, groundY.toInt(), w.toInt() + 1, (pxUnit * 1.2f).toInt())

        val tileW = w * 0.12f
        val scrollPx = (state.worldScroll * w) % tileW
        var gx = -scrollPx
        var gIdx = 0
        while (gx < w + tileW) {
            g.color = Color(0, 0, 0, 140)
            g.fillRect(gx.toInt(), (groundY + pxUnit * 1.5f).toInt(), (pxUnit * 0.9f).toInt(), (pxUnit * 4f).toInt())
            g.color = Color(255, 255, 255, 20)
            g.fillRect((gx + pxUnit * 1.5f).toInt(), (groundY + pxUnit * 2.2f).toInt(), (tileW * 0.65f).toInt(), (pxUnit * 0.9f).toInt())
            g.color = Color(0, 0, 0, 115)
            g.fillRect((gx + tileW * 0.5f).toInt(), (groundY + pxUnit * 5.8f).toInt(), (pxUnit * 0.9f).toInt(), (pxUnit * 4.5f).toInt())
            if (gIdx % 2 == 0) {
                g.color = rimColor.copy(alpha = 0.75f).toAwt()
                g.fillRect((gx + tileW * 0.25f).toInt(), (groundY - pxUnit * 1.1f).toInt(), (pxUnit * 1.2f).toInt(), (pxUnit * 1.2f).toInt())
                g.color = rimColor.copy(alpha = 0.6f).toAwt()
                g.fillRect((gx + tileW * 0.25f + pxUnit * 1.6f).toInt(), (groundY - pxUnit * 0.8f).toInt(), pxUnit.toInt(), pxUnit.toInt())
            }
            gx += tileW
            gIdx++
        }
    }

    private fun drawPlatforms(g: Graphics2D, w: Float, h: Float, state: GameUiState) {
        for (plat in state.platforms) {
            val left = plat.x * w
            val top = plat.y * h
            val width = plat.width * w
            val thickness = plat.thickness * h
            val px = (thickness / 4f).coerceAtLeast(3f)

            g.color = Color(0, 0, 0, 102)
            g.fillRect((left + px).toInt(), (top + thickness).toInt(), (width - px).toInt(), px.toInt())

            val (topTrim, bodyA, bodyB, accent) = when (plat.kind) {
                PlatformKind.IRON_CATWALK -> listOf(GameColors.GoldBehelit, GameColor(0xFF3E3846L), GameColor(0xFF221E28L), GameColors.CrimsonBlood)
                PlatformKind.CRYSTAL_BRIDGE -> listOf(state.currentBiome.rimColor, GameColor(0xFF2B1C3DL), GameColor(0xFF150E22L), GameColors.White)
                PlatformKind.RUIN_LEDGE -> if (state.currentBiome == WorldBiome.ASTRAL_MIRE) {
                    listOf(GameColor(0xFF478C56L), GameColor(0xFF3A2C22L), GameColor(0xFF211812L), GameColors.EmeraldVenom)
                } else {
                    listOf(GameColors.DragonSilver, GameColor(0xFF473E4DL), GameColor(0xFF251F2AL), GameColor(0xFF3C6E47L))
                }
            }

            g.color = bodyB.toAwt()
            g.fillRect(left.toInt(), top.toInt(), width.toInt(), thickness.toInt())
            g.color = topTrim.toAwt()
            g.fillRect(left.toInt(), top.toInt(), width.toInt(), px.toInt())

            val brickW = px * 3f
            var bx = left
            var idx = 0
            while (bx < left + width - px) {
                val bw = brickW.coerceAtMost(left + width - bx - 2f)
                if (idx % 2 == 0) {
                    g.color = bodyA.toAwt()
                    g.fillRect((bx + 2f).toInt(), (top + px).toInt(), bw.toInt(), (thickness - px * 2f).toInt())
                }
                if (idx % 3 == 0 && plat.kind == PlatformKind.RUIN_LEDGE) {
                    g.color = accent.copy(alpha = 0.75f).toAwt()
                    g.fillRect((bx + px).toInt(), (top + thickness).toInt(), px.toInt(), (px * 1.4f).toInt())
                }
                bx += brickW + 2f
                idx++
            }
            g.color = Color(10, 8, 13)
            g.stroke = BasicStroke(2f)
            g.drawRect(left.toInt(), top.toInt(), width.toInt(), thickness.toInt())
        }
    }

    private fun drawObstacles(g: Graphics2D, w: Float, h: Float, state: GameUiState) {
        for (obs in state.obstacles) {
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
                    drawPixelSprite(g, sprite.rows, sprite.palette, left + (width - sw) * 0.5f, bottom - sh, px)
                }
                ObstacleKind.TOMBSTONE_PILLAR -> {
                    val sprite = PixelSpriteBank.obstacleSprite(obs.kind, obs.biome)
                    val px = (height / sprite.rows.size).coerceAtLeast(2.2f)
                    val sw = sprite.rows[0].length * px
                    drawPixelSprite(g, sprite.rows, sprite.palette, left + (width - sw) * 0.5f, top, px)
                    if (!obs.vaulted) {
                        g.color = GameColors.GoldBehelit.copy(alpha = 0.85f).toAwt()
                        g.fillRect((left + 2f).toInt(), top.toInt(), (width - 4f).toInt(), (px * 0.8f).toInt().coerceAtLeast(2))
                    }
                }
                ObstacleKind.HANGING_CHAINS -> {
                    val stemColor = when (obs.biome) {
                        WorldBiome.ASTRAL_MIRE, WorldBiome.CURSED_MOOR -> GameColor(0xFF284B2EL)
                        WorldBiome.CRYSTAL_DRAGON_KEEP -> GameColor(0xFF4A251DL)
                        else -> GameColor(0xFF484254L)
                    }
                    val leafColor = when (obs.biome) {
                        WorldBiome.ASTRAL_MIRE -> GameColors.EmeraldVenom
                        WorldBiome.CURSED_MOOR -> GameColor(0xFF477844L)
                        WorldBiome.CRYSTAL_DRAGON_KEEP -> GameColors.DragonFire
                        WorldBiome.ECLIPSE_ABYSS -> GameColors.FemtoGlow
                        else -> GameColors.GoldBehelit
                    }
                    val px = (width / 12f).coerceAtLeast(3f)
                    var vy = 0f
                    val canopyTop = bottom - height * 0.36f
                    while (vy < canopyTop) {
                        g.color = stemColor.toAwt()
                        g.fillRect((left + width * 0.22f).toInt(), vy.toInt(), px.toInt(), (px * 1.4f).toInt())
                        g.fillRect((left + width * 0.72f).toInt(), (vy + px * 0.4f).toInt(), px.toInt(), (px * 1.4f).toInt())
                        if ((vy / px).toInt() % 3 == 0) {
                            g.color = leafColor.copy(alpha = 0.75f).toAwt()
                            g.fillRect((left + width * 0.22f - px * 0.6f).toInt(), vy.toInt(), (px * 0.8f).toInt(), (px * 0.8f).toInt())
                        }
                        vy += px * 2.1f
                    }
                    val sprite = PixelSpriteBank.obstacleSprite(obs.kind, obs.biome)
                    val cpx = (width / sprite.rows[0].length).coerceAtLeast(2.2f)
                    val ch = sprite.rows.size * cpx
                    drawPixelSprite(g, sprite.rows, sprite.palette, left, bottom - ch, cpx)
                }
            }
        }
    }

    private fun drawOrbs(g: Graphics2D, w: Float, h: Float, state: GameUiState) {
        val sprite = PixelSpriteBank.orbSprite()
        for (orb in state.orbs) {
            val ox = orb.x * w
            val oy = orb.y * h
            val unit = minOf(w, h) * 0.046f
            val px = (unit / sprite.rows.size).coerceAtLeast(2.0f)
            val sw = sprite.rows[0].length * px
            val sh = sprite.rows.size * px
            val pulse = 0.55f + 0.35f * sin(orb.phase)
            g.color = GameColors.CrimsonGlow.copy(alpha = 0.28f * pulse).toAwt()
            g.fillRect((ox - sw * 0.7f).toInt(), (oy - sh * 0.7f).toInt(), (sw * 1.4f).toInt(), (sh * 1.4f).toInt())
            drawPixelSprite(g, sprite.rows, sprite.palette, ox - sw * 0.5f, oy - sh * 0.5f, px)
        }
    }

    private fun drawPursuer(g: Graphics2D, w: Float, h: Float, state: GameUiState) {
        val px = BerserkEngine.PURSUER_X * w
        val groundY = BerserkEngine.GROUND_Y * h
        val staggerOffset = if (state.pursuerStaggerTimer > 0f) -w * 0.036f else 0f
        val cx = px + staggerOffset
        val unit = h * 0.172f
        val frameB = sin(state.runCycle * 1.1f) > 0f
        val bob = if (frameB) -unit * 0.03f else 0f
        val auraAccent = state.selectedMonsterSkin.accentOverride ?: state.currentPursuer.accentColor

        val auraAlpha = if (state.pursuerAttackFlash > 0f) 0.45f else 0.22f
        val auraSize = unit * 0.92f
        g.color = auraAccent.copy(alpha = auraAlpha * 0.45f).toAwt()
        g.fillRect((cx - auraSize * 0.55f).toInt(), (groundY - auraSize * 1.05f + bob).toInt(), (auraSize * 1.1f).toInt(), (auraSize * 0.95f).toInt())

        g.color = Color(0, 0, 0, 140)
        g.fillRect((cx - unit * 0.42f).toInt(), (groundY - 3f).toInt(), (unit * 0.84f).toInt(), 6)

        val sprite = PixelSpriteBank.pursuerSprite(state.currentPursuer, state.selectedMonsterSkin, frameB)
        val pixelSize = (unit / sprite.rows.size) * 1.02f
        val spriteW = sprite.rows[0].length * pixelSize
        val spriteH = sprite.rows.size * pixelSize
        val hoverOffset = if (state.currentPursuer == PursuerType.GRIFFITH_FEMTO) -unit * 0.10f + bob * 1.3f else bob

        drawPixelSprite(
            g = g,
            rows = sprite.rows,
            palette = sprite.palette,
            originX = cx - spriteW * 0.5f,
            originY = groundY - spriteH + hoverOffset,
            pixelSize = pixelSize,
            tintOverlay = sprite.tintOverlay,
            tintStrength = sprite.tintStrength,
        )

        if (state.pursuerStaggerTimer > 0f) {
            g.color = GameColors.GoldBehelit.copy(alpha = 0.85f).toAwt()
            g.stroke = BasicStroke(3f)
            g.drawRect((cx - spriteW * 0.52f).toInt(), (groundY - spriteH + hoverOffset).toInt(), (spriteW * 1.04f).toInt(), spriteH.toInt())
        }
    }

    private fun drawAfterimages(g: Graphics2D, w: Float, h: Float, state: GameUiState) {
        val palette = PixelSpriteBank.gutsPalette(state.selectedGutsSkin)
        for (ghost in state.afterimages) {
            val alpha = (ghost.life / ghost.maxLife).coerceIn(0f, 1f) * 0.42f
            val gx = ghost.x * w
            val gy = ghost.y * h
            val unit = h * 0.140f
            val rows = PixelSpriteBank.gutsSprite(state.selectedGutsSkin, ghost.action, isBlocking = false, frameB = false)
            val px = (unit * 1.38f / 101f).coerceAtLeast(0.8f)
            val sw = rows[0].length * px
            val sh = rows.size * px
            val oldTx = g.transform
            if (ghost.flipAngleDeg != 0f) {
                g.rotate(Math.toRadians(ghost.flipAngleDeg.toDouble()), gx.toDouble(), (gy - sh * 0.5f).toDouble())
            }
            drawPixelSprite(g, rows, palette, gx - sw * 0.5f, gy - sh, px, alpha = alpha, tintOverlay = ghost.tint, tintStrength = 0.75f)
            g.transform = oldTx
        }
    }

    private fun drawGuts(g: Graphics2D, w: Float, h: Float, state: GameUiState) {
        if (state.invulnTimer > 0f && ((state.invulnTimer * 18f).toInt() % 2 == 0)) return

        val gx = state.gutsX * w
        val gy = state.gutsY * h
        val unit = h * 0.140f

        val shadowAnchorY = if (state.onPlatform) gy else BerserkEngine.GROUND_Y * h
        val heightOff = (BerserkEngine.GROUND_Y - state.gutsY).coerceAtLeast(0f) * h
        val shadowScale = if (state.onPlatform) 1f else (1f - heightOff / (h * 0.36f)).coerceIn(0.35f, 1f)
        g.color = Color(0, 0, 0, (140 * shadowScale).toInt())
        g.fillRect((gx - unit * 0.32f * shadowScale).toInt(), (shadowAnchorY - 3f).toInt(), (unit * 0.64f * shadowScale).toInt(), 5)

        if (state.autoBlockerRemainingSec > 0f) {
            val aegisR = unit * 0.78f
            val centerY = gy - unit * 0.50f
            g.color = GameColors.GoldBehelit.copy(alpha = 0.25f).toAwt()
            g.stroke = BasicStroke(2.5f)
            g.drawRect((gx - aegisR).toInt(), (centerY - aegisR * 0.75f).toInt(), (aegisR * 2f).toInt(), (aegisR * 1.5f).toInt())
            for (i in 0..3) {
                val angle = state.runCycle * 0.9f + i * 1.57f
                val bx = gx + cos(angle) * aegisR * 0.95f
                val by = centerY + sin(angle) * aegisR * 0.68f
                g.color = GameColors.GoldBehelit.toAwt()
                g.fillRect((bx - 3f).toInt(), (by - 3f).toInt(), 6, 6)
                g.color = GameColors.CrimsonGlow.toAwt()
                g.fillRect((bx - 1.5f).toInt(), (by - 1.5f).toInt(), 3, 3)
            }
        }

        val frameB = sin(state.runCycle) > 0f
        val rows = PixelSpriteBank.gutsSprite(state.selectedGutsSkin, state.gutsAction, state.isBlocking, frameB)
        val px = (unit * 1.38f / 101f).coerceAtLeast(0.8f)
        val sw = rows[0].length * px
        val sh = rows.size * px
        val parryWindow = state.isBlocking && state.blockHeldTime <= BerserkEngine.PARRY_WINDOW_SEC

        val oldTx: AffineTransform = g.transform
        if (state.flipAngleDeg != 0f) {
            g.rotate(Math.toRadians(state.flipAngleDeg.toDouble()), gx.toDouble(), (gy - sh * 0.5f).toDouble())
        }

        if (state.gutsAction == GutsAction.DASHING) {
            g.color = state.selectedGutsSkin.cloakAccent.copy(alpha = 0.55f).toAwt()
            for (i in 0..2) {
                g.fillRect((gx - sw * (0.9f + i * 0.25f)).toInt(), (gy - sh * (0.25f + i * 0.22f)).toInt(), (sw * 0.55f).toInt(), (px * 2f).toInt().coerceAtLeast(2))
            }
        }

        drawPixelSprite(
            g = g,
            rows = rows,
            palette = PixelSpriteBank.gutsPalette(state.selectedGutsSkin),
            originX = gx - sw * 0.5f,
            originY = gy - sh,
            pixelSize = px,
        )

        if (state.isBlocking && parryWindow) {
            g.color = GameColors.GoldBehelit.copy(alpha = 0.55f).toAwt()
            g.fillRect((gx - sw * 0.42f).toInt(), (gy - sh * 0.92f).toInt(), (px * 3f).toInt().coerceAtLeast(3), (sh * 0.86f).toInt())
        }

        g.transform = oldTx
    }

    private fun drawProjectiles(g: Graphics2D, w: Float, h: Float, state: GameUiState) {
        val skin = state.selectedMonsterSkin
        for (p in state.projectiles) {
            val px = p.x * w
            val py = p.y * h
            val r = p.radius * minOf(w, h)
            val cell = (r * 0.42f).coerceAtLeast(2.6f)

            val primaryColor = if (p.reflected) {
                GameColors.GoldBehelit
            } else {
                skin.accentOverride ?: when (p.kind) {
                    ProjectileKind.SHADOW_FANG -> GameColors.CrimsonGlow
                    ProjectileKind.BILE_BOULDER -> GameColors.GoldBehelit
                    ProjectileKind.VENOM_SPINE -> GameColors.EmeraldVenom
                    ProjectileKind.ZODD_CRESCENT -> GameColors.CrimsonGlow
                    ProjectileKind.DRAGONFIRE_ORB -> GameColors.DragonFire
                    ProjectileKind.FEMTO_SPEAR -> GameColors.FemtoGlow
                    ProjectileKind.FEMTO_GRAVITY_ORB -> GameColors.FemtoViolet
                }
            }

            val trailDir = if (p.reflected) 1f else -1f
            for (i in 1..3) {
                g.color = primaryColor.copy(alpha = 0.6f - i * 0.16f).toAwt()
                g.fillRect((px + trailDir * i * cell * 2.2f - cell * 0.5f).toInt(), (py - cell * 0.5f).toInt(), (cell * 1.4f).toInt(), cell.toInt().coerceAtLeast(2))
            }

            val rows = when (p.kind) {
                ProjectileKind.ZODD_CRESCENT -> if (p.reflected) PixelSpriteBank.CRESCENT_LEFT_SPRITE else PixelSpriteBank.CRESCENT_RIGHT_SPRITE
                ProjectileKind.FEMTO_SPEAR, ProjectileKind.SHADOW_FANG, ProjectileKind.VENOM_SPINE ->
                    if (p.reflected) PixelSpriteBank.BOLT_LEFT_SPRITE else PixelSpriteBank.BOLT_RIGHT_SPRITE
                else -> PixelSpriteBank.ORB_PROJECTILE_SPRITE
            }
            val palette = mapOf('k' to GameColor(0xFF07050AL), 'c' to primaryColor, 'w' to GameColors.BoneParchment)
            drawPixelSprite(g, rows, palette, px - rows[0].length * cell * 0.5f, py - rows.size * cell * 0.5f, cell)
        }
    }

    private fun drawParticles(g: Graphics2D, w: Float, h: Float, state: GameUiState) {
        for (p in state.particles) {
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            val sz = (p.size * alpha * 1.5f).coerceAtLeast(3f).toInt()
            g.color = p.color.copy(alpha = alpha).toAwt()
            g.fillRect((p.x * w - sz * 0.5f).toInt(), (p.y * h - sz * 0.5f).toInt(), sz, sz)
        }
    }

    private fun drawCallouts(g: Graphics2D, w: Float, h: Float, state: GameUiState, calloutFont: Font) {
        g.font = calloutFont
        val fm = g.fontMetrics
        for (c in state.callouts) {
            val alpha = (c.life / c.maxLife).coerceIn(0f, 1f)
            val tw = fm.stringWidth(c.text)
            val x = (c.x * w - tw * 0.5f).coerceIn(8f, w - tw - 8f).toInt()
            val y = (c.y * h).coerceIn(18f, h - 20f).toInt()
            g.color = Color(0, 0, 0, (200 * alpha).toInt())
            g.drawString(c.text, x + 2, y + 2)
            g.color = c.color.copy(alpha = alpha).toAwt()
            g.drawString(c.text, x, y)
        }
    }
}
