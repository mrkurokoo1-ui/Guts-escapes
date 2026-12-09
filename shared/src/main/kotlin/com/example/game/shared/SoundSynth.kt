package com.example.game.shared

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin 16-bit mono PCM synthesizer shared between Android AudioTrack and PC JavaSound.
 */
object SoundSynth {
    const val SAMPLE_RATE = 22050

    fun synthesizeSweep(
        startHz: Float,
        endHz: Float,
        durationMs: Int,
        noiseMix: Float,
    ): ShortArray {
        val count = SAMPLE_RATE * durationMs / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 4.2f)
            val tone = sin(phase).toFloat()
            val noise = Random.nextFloat() * 2f - 1f
            val mixed = (tone * (1f - noiseMix) + noise * noiseMix) * env
            out[i] = (mixed.coerceIn(-1f, 1f) * Short.MAX_VALUE * 0.7f).toInt().toShort()
        }
        return out
    }

    fun synthesizeClang(
        baseHz: Float,
        durationMs: Int,
        sharp: Boolean,
    ): ShortArray {
        val count = SAMPLE_RATE * durationMs / 1000
        val out = ShortArray(count)
        val ratios = if (sharp) floatArrayOf(1f, 1.51f, 2.37f, 3.85f) else floatArrayOf(1f, 1.42f, 2.1f)
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val sec = i.toFloat() / SAMPLE_RATE
            val env = exp(-t * (if (sharp) 6.5f else 9.0f))
            var sum = 0f
            for (r in ratios) {
                sum += sin(2.0 * PI * baseHz * r * sec).toFloat() / ratios.size
            }
            val impact = if (i < count / 10) (Random.nextFloat() * 2f - 1f) * 0.45f else 0f
            val sample = (sum + impact) * env
            out[i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE * 0.85f).toInt().toShort()
        }
        return out
    }

    fun synthesizeEclipseHorn(durationMs: Int): ShortArray {
        val count = SAMPLE_RATE * durationMs / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val sec = i.toFloat() / SAMPLE_RATE
            val env = sin(t * PI).toFloat()
            val low = sin(2.0 * PI * 92.0 * sec).toFloat()
            val fifth = sin(2.0 * PI * 138.0 * sec).toFloat() * 0.65f
            val sub = sin(2.0 * PI * 46.0 * sec).toFloat() * 0.7f
            val sample = (low + fifth + sub) / 2.2f * env
            out[i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE * 0.75f).toInt().toShort()
        }
        return out
    }
}
