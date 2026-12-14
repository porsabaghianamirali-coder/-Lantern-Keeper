package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.GameSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var settings: GameSettings = GameSettings()

    fun updateSettings(newSettings: GameSettings) {
        settings = newSettings
    }

    fun playTap() = playTone(freqStart = 520.0, freqEnd = 660.0, durationMs = 55, gain = 0.25f)

    fun playJump() = playTone(freqStart = 310.0, freqEnd = 580.0, durationMs = 115, gain = 0.32f)

    fun playLantern(lit: Boolean) {
        if (lit) {
            playChord(listOf(523.25, 659.25, 783.99), durationMs = 220, gain = 0.30f)
        } else {
            playTone(freqStart = 440.0, freqEnd = 290.0, durationMs = 110, gain = 0.22f)
        }
    }

    fun playOrbCollected() = playChord(listOf(659.25, 880.0, 1046.5), durationMs = 240, gain = 0.35f)

    fun playLevelComplete() = playChord(listOf(523.25, 659.25, 783.99, 1046.5), durationMs = 420, gain = 0.36f)

    fun playGameOver() = playTone(freqStart = 330.0, freqEnd = 130.0, durationMs = 340, gain = 0.34f)

    private fun effectiveSfxVolume(): Float {
        val current = settings
        if (current.muteAll || current.sfxVolume <= 0) return 0f
        return (current.sfxVolume / 100f).coerceIn(0f, 1f)
    }

    private fun playTone(freqStart: Double, freqEnd: Double, durationMs: Int, gain: Float) {
        val volume = effectiveSfxVolume() * gain
        if (volume <= 0.005f) return

        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs) / 1000
                val samples = ShortArray(count)
                var phase = 0.0
                for (i in 0 until count) {
                    val t = i.toDouble() / count
                    val freq = freqStart + (freqEnd - freqStart) * t
                    val env = exp(-3.5 * t) * (1.0 - t * 0.3)
                    phase += 2.0 * PI * freq / sampleRate
                    val value = sin(phase) * env * volume
                    samples[i] = (value * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                emitPcm(samples, sampleRate)
            }
        }
    }

    private fun playChord(freqs: List<Double>, durationMs: Int, gain: Float) {
        val volume = effectiveSfxVolume() * gain
        if (volume <= 0.005f) return

        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs) / 1000
                val samples = ShortArray(count)
                val noteSpread = count / (freqs.size + 1)
                for (i in 0 until count) {
                    var mix = 0.0
                    for ((idx, f) in freqs.withIndex()) {
                        val offset = idx * noteSpread / 2
                        if (i >= offset) {
                            val localT = (i - offset).toDouble() / (count - offset).coerceAtLeast(1)
                            val env = exp(-3.0 * localT)
                            mix += sin(2.0 * PI * f * (i - offset) / sampleRate) * env
                        }
                    }
                    val normalized = (mix / freqs.size) * volume
                    samples[i] = (normalized * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                emitPcm(samples, sampleRate)
            }
        }
    }

    private fun emitPcm(samples: ShortArray, sampleRate: Int) {
        val bufferSize = samples.size * 2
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
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        val sleepMs = (samples.size * 1000L) / sampleRate + 40L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }
}
