package com.example.game.shared

import kotlin.math.roundToInt

/**
 * Lightweight platform-independent ARGB color shared by both Android (Compose) and PC Desktop (Java2D/Swing).
 */
@JvmInline
value class GameColor(val argb: Long) {
    val alpha: Float get() = ((argb shr 24) and 0xFFL) / 255f
    val red: Float get() = ((argb shr 16) and 0xFFL) / 255f
    val green: Float get() = ((argb shr 8) and 0xFFL) / 255f
    val blue: Float get() = (argb and 0xFFL) / 255f

    fun copy(alpha: Float = this.alpha): GameColor {
        val a = (alpha.coerceIn(0f, 1f) * 255f).roundToInt().toLong() and 0xFFL
        return GameColor((argb and 0x00FFFFFFL) or (a shl 24))
    }

    fun toIntArgb(): Int = argb.toInt()

    companion object {
        fun lerp(a: GameColor, b: GameColor, t: Float): GameColor {
            val f = t.coerceIn(0f, 1f)
            val ca = ((a.alpha + (b.alpha - a.alpha) * f) * 255f).roundToInt().coerceIn(0, 255).toLong()
            val cr = ((a.red + (b.red - a.red) * f) * 255f).roundToInt().coerceIn(0, 255).toLong()
            val cg = ((a.green + (b.green - a.green) * f) * 255f).roundToInt().coerceIn(0, 255).toLong()
            val cb = ((a.blue + (b.blue - a.blue) * f) * 255f).roundToInt().coerceIn(0, 255).toLong()
            return GameColor((ca shl 24) or (cr shl 16) or (cg shl 8) or cb)
        }
    }
}

object GameColors {
    val EclipseObsidian = GameColor(0xFF0A080CL)
    val CharcoalIron = GameColor(0xFF151118L)
    val ShadowSteel = GameColor(0xFF231D28L)
    val DarkSurfaceVariant = GameColor(0xFF2E2634L)
    val CrimsonBlood = GameColor(0xFFC9182BL)
    val CrimsonGlow = GameColor(0xFFFF3347L)
    val DeepCrimsonContainer = GameColor(0xFF4A0A14L)
    val DragonSilver = GameColor(0xFFB8C4D4L)
    val BoneParchment = GameColor(0xFFEAE2D6L)
    val AshGrey = GameColor(0xFFA095A3L)
    val GoldBehelit = GameColor(0xFFE6B84DL)
    val FemtoViolet = GameColor(0xFF8C52FFL)
    val FemtoGlow = GameColor(0xFFC299FFL)
    val EmeraldVenom = GameColor(0xFF49C674L)
    val DragonFire = GameColor(0xFFFF7A2FL)
    val White = GameColor(0xFFFFFFFFL)
    val Black = GameColor(0xFF000000L)
}
