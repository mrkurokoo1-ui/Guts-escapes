package com.example.game.render

import android.graphics.Bitmap
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.shared.GameColor
import kotlin.math.ceil
import kotlin.math.roundToInt

private data class ComposeSpriteKey(
    val rowsIdentity: Int,
    val palette: Map<Char, GameColor>,
    val tintArgb: Int,
    val hasTint: Boolean,
    val tintStrengthBits: Int,
)

private object ComposeSpriteCache {
    private const val MAX_ENTRIES = 96
    private val cache = object : LinkedHashMap<ComposeSpriteKey, ImageBitmap>(MAX_ENTRIES, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<ComposeSpriteKey, ImageBitmap>?): Boolean {
            return size > MAX_ENTRIES
        }
    }

    @Synchronized
    fun getOrBuild(
        rows: Array<String>,
        palette: Map<Char, GameColor>,
        tintOverlay: GameColor?,
        tintStrength: Float,
    ): ImageBitmap {
        val key = ComposeSpriteKey(
            rowsIdentity = System.identityHashCode(rows),
            palette = palette,
            tintArgb = tintOverlay?.toIntArgb() ?: 0,
            hasTint = tintOverlay != null,
            tintStrengthBits = tintStrength.toRawBits(),
        )
        cache[key]?.let { return it }

        val h = rows.size
        val w = rows.maxOfOrNull { it.length } ?: 1
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
            val row = rows[y]
            val rowOffset = y * w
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
                pixels[rowOffset + x] = finalColor.toIntArgb()
            }
        }
        val bitmap = Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
        cache[key] = bitmap
        return bitmap
    }
}

/**
 * Renders a crisp nearest-neighbor pixel-art sprite using a cached offscreen ImageBitmap
 * so high-resolution Blasphemous-style sprites draw at 60fps in a single GPU call.
 */
internal fun DrawScope.drawPixelSprite(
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
    val bitmap = ComposeSpriteCache.getOrBuild(rows, palette, tintOverlay, tintStrength)
    val dstW = ceil((bitmap.width * pixelSize).toDouble()).toInt().coerceAtLeast(1)
    val dstH = ceil((bitmap.height * pixelSize).toDouble()).toInt().coerceAtLeast(1)
    drawImage(
        image = bitmap,
        dstOffset = IntOffset(originX.roundToInt(), originY.roundToInt()),
        dstSize = IntSize(dstW, dstH),
        alpha = alpha.coerceIn(0f, 1f),
        filterQuality = FilterQuality.None,
    )
}
