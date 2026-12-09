package com.example.desktop

import com.example.game.shared.SoundSynth
import java.util.concurrent.Executors
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem

class DesktopSoundEngine {
    private val executor = Executors.newCachedThreadPool { r ->
        Thread(r, "guts-pc-audio").apply { isDaemon = true }
    }
    private val audioFormat = AudioFormat(
        SoundSynth.SAMPLE_RATE.toFloat(),
        16,
        1,
        true,
        false,
    )

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var masterVolume: Float = 0.85f

    private val jumpPcm: ShortArray by lazy { SoundSynth.synthesizeSweep(180f, 420f, 110, 0.15f) }
    private val slidePcm: ShortArray by lazy { SoundSynth.synthesizeSweep(260f, 95f, 140, 0.45f) }
    private val dashPcm: ShortArray by lazy { SoundSynth.synthesizeSweep(480f, 160f, 130, 0.55f) }
    private val vaultPcm: ShortArray by lazy { SoundSynth.synthesizeSweep(240f, 580f, 120, 0.22f) }
    private val orbPcm: ShortArray by lazy { SoundSynth.synthesizeSweep(520f, 880f, 115, 0.06f) }
    private val blockPcm: ShortArray by lazy { SoundSynth.synthesizeClang(360f, 180, sharp = false) }
    private val parryPcm: ShortArray by lazy { SoundSynth.synthesizeClang(620f, 280, sharp = true) }
    private val hurtPcm: ShortArray by lazy { SoundSynth.synthesizeSweep(160f, 55f, 220, 0.55f) }
    private val wavePcm: ShortArray by lazy { SoundSynth.synthesizeEclipseHorn(460) }

    fun playJump() = playClip(jumpPcm, 0.45f)
    fun playSlide() = playClip(slidePcm, 0.40f)
    fun playDash() = playClip(dashPcm, 0.50f)
    fun playVault() = playClip(vaultPcm, 0.48f)
    fun playOrbPickup() = playClip(orbPcm, 0.52f)
    fun playBlock() = playClip(blockPcm, 0.60f)
    fun playParry() = playClip(parryPcm, 0.80f)
    fun playHurt() = playClip(hurtPcm, 0.65f)
    fun playWaveTransition() = playClip(wavePcm, 0.55f)

    private fun playClip(samples: ShortArray, volume: Float) {
        if (!enabled || masterVolume <= 0.01f) return
        val scaledVol = (volume * masterVolume).coerceIn(0f, 1f)
        executor.execute {
            runCatching {
                val bytes = ByteArray(samples.size * 2)
                for (i in samples.indices) {
                    val v = (samples[i] * scaledVol).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    bytes[i * 2] = (v and 0xFF).toByte()
                    bytes[i * 2 + 1] = ((v shr 8) and 0xFF).toByte()
                }
                val line = AudioSystem.getSourceDataLine(audioFormat)
                line.open(audioFormat, bytes.size.coerceAtLeast(2048))
                line.start()
                line.write(bytes, 0, bytes.size)
                line.drain()
                line.stop()
                line.close()
            }
        }
    }

    fun release() {
        executor.shutdownNow()
    }
}
