package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.shared.SoundSynth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class SoundEngine {
    private val sampleRate = SoundSynth.SAMPLE_RATE
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var masterVolume: Float = 0.85f

    private val jumpPcm: ShortArray by lazy { SoundSynth.synthesizeSweep(startHz = 180f, endHz = 420f, durationMs = 110, noiseMix = 0.15f) }
    private val slidePcm: ShortArray by lazy { SoundSynth.synthesizeSweep(startHz = 260f, endHz = 95f, durationMs = 140, noiseMix = 0.45f) }
    private val dashPcm: ShortArray by lazy { SoundSynth.synthesizeSweep(startHz = 480f, endHz = 160f, durationMs = 130, noiseMix = 0.55f) }
    private val vaultPcm: ShortArray by lazy { SoundSynth.synthesizeSweep(startHz = 240f, endHz = 580f, durationMs = 120, noiseMix = 0.22f) }
    private val orbPcm: ShortArray by lazy { SoundSynth.synthesizeSweep(startHz = 520f, endHz = 880f, durationMs = 115, noiseMix = 0.06f) }
    private val blockPcm: ShortArray by lazy { SoundSynth.synthesizeClang(baseHz = 360f, durationMs = 180, sharp = false) }
    private val parryPcm: ShortArray by lazy { SoundSynth.synthesizeClang(baseHz = 620f, durationMs = 280, sharp = true) }
    private val hurtPcm: ShortArray by lazy { SoundSynth.synthesizeSweep(startHz = 160f, endHz = 55f, durationMs = 220, noiseMix = 0.55f) }
    private val wavePcm: ShortArray by lazy { SoundSynth.synthesizeEclipseHorn(durationMs = 460) }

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

    fun release() {
        scope.cancel()
    }
}
