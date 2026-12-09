package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class SoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var masterVolume: Float = 0.85f

    private val jumpPcm: ShortArray by lazy { synthesizeSweep(startHz = 180f, endHz = 420f, durationMs = 110, noiseMix = 0.15f) }
    private val slidePcm: ShortArray by lazy { synthesizeSweep(startHz = 260f, endHz = 95f, durationMs = 140, noiseMix = 0.45f) }
    private val dashPcm: ShortArray by lazy { synthesizeSweep(startHz = 480f, endHz = 160f, durationMs = 130, noiseMix = 0.55f) }
    private val vaultPcm: ShortArray by lazy { synthesizeSweep(startHz = 240f, endHz = 580f, durationMs = 120, noiseMix = 0.22f) }
    private val orbPcm: ShortArray by lazy { synthesizeSweep(startHz = 520f, endHz = 880f, durationMs = 115, noiseMix = 0.06f) }
    private val blockPcm: ShortArray by lazy { synthesizeClang(baseHz = 360f, durationMs = 180, sharp = false) }
    private val parryPcm: ShortArray by lazy { synthesizeClang(baseHz = 620f, durationMs = 280, sharp = true) }
    private val hurtPcm: ShortArray by lazy { synthesizeSweep(startHz = 160f, endHz = 55f, durationMs = 220, noiseMix = 0.55f) }
    private val wavePcm: ShortArray by lazy { synthesizeEclipseHorn(durationMs = 460) }

    fun playJump() = playClip(jumpPcm, volume = 0.45f)
    fun playSlide() = playClip(slidePcm, volume = 0.40f)
    fun playDash() = playClip(dashPcm, volume = 0.50f)
    fun playVault() = playClip(vaultPcm, volume = 0.48f)
    fun playOrbPickup() = playClip(orbPcm, volume = 0.52f)
    fun playBlock() = playClip(blockPcm, volume = 0.60f)
    fun playParry() = playClip(parryPcm, volume = 0.80f)
    fun playHurt() = playClip(hurtPcm, volume = 0.65f)
    fun playWaveTransition() = playClip(wavePcm, volume = 0.55f)

    private fun playClip(samples: ShortArray, volume: Float) {
        if (!enabled || masterVolume <= 0.01f) return
        val scaledVol = (volume * masterVolume).coerceIn(0f, 1f)
        scope.launch {
            runCatching {
                val byteSize = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.setVolume(scaledVol)
                track.play()
                val sleepMs = (samples.size * 1000L / sampleRate) + 40L
                kotlinx.coroutines.delay(sleepMs)
                track.stop()
                track.release()
            }
        }
    }

    private fun synthesizeSweep(
        startHz: Float,
        endHz: Float,
        durationMs: Int,
        noiseMix: Float,
    ): ShortArray {
        val count = sampleRate * durationMs / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-t * 4.2f)
            val tone = sin(phase).toFloat()
            val noise = Random.nextFloat() * 2f - 1f
            val mixed = (tone * (1f - noiseMix) + noise * noiseMix) * env
            out[i] = (mixed.coerceIn(-1f, 1f) * Short.MAX_VALUE * 0.7f).toInt().toShort()
        }
        return out
    }

    private fun synthesizeClang(
        baseHz: Float,
        durationMs: Int,
        sharp: Boolean,
    ): ShortArray {
        val count = sampleRate * durationMs / 1000
        val out = ShortArray(count)
        val ratios = if (sharp) floatArrayOf(1f, 1.51f, 2.37f, 3.85f) else floatArrayOf(1f, 1.42f, 2.1f)
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val sec = i.toFloat() / sampleRate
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

    private fun synthesizeEclipseHorn(durationMs: Int): ShortArray {
        val count = sampleRate * durationMs / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val sec = i.toFloat() / sampleRate
            val env = sin(t * PI).toFloat()
            val low = sin(2.0 * PI * 92.0 * sec).toFloat()
            val fifth = sin(2.0 * PI * 138.0 * sec).toFloat() * 0.65f
            val sub = sin(2.0 * PI * 46.0 * sec).toFloat() * 0.7f
            val sample = (low + fifth + sub) / 2.2f * env
            out[i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE * 0.75f).toInt().toShort()
        }
        return out
    }

    fun release() {
        scope.cancel()
    }
}
