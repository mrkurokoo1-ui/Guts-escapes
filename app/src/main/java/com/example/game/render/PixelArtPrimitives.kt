package com.example.game.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp

/**
 * Renders a crisp pixel-art sprite from ASCII rows, coalescing adjacent identical pixels
 * into single rectangles for razor-sharp 16-bit edges and fast 60fps performance.
 */
internal fun DrawScope.drawPixelSprite(
    rows: Array<String>,
    palette: Map<Char, Color>,
    originX: Float,
    originY: Float,
    pixelSize: Float,
    alpha: Float = 1f,
    tintOverlay: Color? = null,
    tintStrength: Float = 0.42f,
) {
    if (rows.isEmpty() || pixelSize <= 0f) return
    for (rowIdx in rows.indices) {
        val row = rows[rowIdx]
        val y = originY + rowIdx * pixelSize
        var col = 0
        val len = row.length
        while (col < len) {
            val ch = row[col]
            if (ch == '.' || ch == ' ') {
                col++
                continue
            }
            var endCol = col + 1
            while (endCol < len && row[endCol] == ch) {
                endCol++
            }
            val baseColor = palette[ch]
            if (baseColor != null) {
                val finalColor = if (tintOverlay != null && ch != 'k' && ch != 'e' && ch != 'w') {
                    lerp(baseColor, tintOverlay, tintStrength)
                } else {
                    baseColor
                }
                drawRect(
                    color = finalColor.copy(alpha = finalColor.alpha * alpha),
                    topLeft = Offset(originX + col * pixelSize, y),
                    size = Size((endCol - col) * pixelSize + 0.5f, pixelSize + 0.5f),
                )
            }
            col = endCol
        }
    }
}
