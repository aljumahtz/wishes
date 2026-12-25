package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.sin

enum class WaveType {
    SINE, TRIANGLE, SAWTOOTH
}

/**
 * Lightweight AudioTrack synthesizer for Christmas music box background melody,
 * jingle bells, Ho Ho Ho, magical gift-opening shimmer, snow sparkles,
 * ornament chimes, and post-gift celebration melody.
 */
class ChristmasSoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    var soundEnabled: Boolean = true

    var isMusicPlaying by mutableStateOf(false)
        private set

    fun playTone(
        freqHz: Double,
        durationSec: Double = 0.25,
        delaySec: Double = 0.0,
        type: WaveType = WaveType.SINE,
        volume: Double = 0.08
    ) {
        if (!soundEnabled) return
        scope.launch {
            if (delaySec > 0.0) {
                delay((delaySec * 1000.0).toLong())
            }
            if (!soundEnabled) return@launch
            playBufferInternal(freqHz, durationSec, type, volume)
        }
    }

    fun playBells() {
        val notes = intArrayOf(1319, 1319, 1319, 1319, 1319, 1319, 1319, 1568, 1047, 1175, 1319)
        notes.forEachIndexed { i, freq ->
            val offset = i * 0.2 + (if (i > 2) 0.15 else 0.0) + (if (i > 5) 0.15 else 0.0)
            playTone(freq.toDouble(), durationSec = 0.30, delaySec = offset, type = WaveType.SINE, volume = 0.08)
        }
    }

    fun playHoho() {
        doubleArrayOf(0.0, 0.3, 0.6).forEach { t ->
            playTone(150.0, durationSec = 0.22, delaySec = t, type = WaveType.SAWTOOTH, volume = 0.055)
            playTone(115.0, durationSec = 0.20, delaySec = t + 0.1, type = WaveType.TRIANGLE, volume = 0.085)
        }
    }

    fun playGiftOpenMagic() {
        if (!soundEnabled) return
        // Shimmering ascending celesta arpeggio for ribbon untie + lid reveal
        val arp = doubleArrayOf(523.25, 659.25, 783.99, 1046.5, 1318.51, 1567.98, 2093.0)
        arp.forEachIndexed { i, freq ->
            playTone(freq, durationSec = 0.42, delaySec = i * 0.075, type = WaveType.SINE, volume = 0.075)
            playTone(freq * 1.5, durationSec = 0.28, delaySec = i * 0.075 + 0.03, type = WaveType.TRIANGLE, volume = 0.03)
        }
    }

    fun playSnowSparkle() {
        if (!soundEnabled) return
        val freqs = doubleArrayOf(1760.0, 2349.32, 2637.02)
        freqs.forEachIndexed { i, f ->
            playTone(f, durationSec = 0.22, delaySec = i * 0.05, type = WaveType.SINE, volume = 0.045)
        }
    }

    fun playOrnamentChime(index: Int) {
        if (!soundEnabled) return
        val pentatonic = doubleArrayOf(587.33, 659.25, 783.99, 880.0, 1046.5, 1174.66, 1318.51)
        val freq = pentatonic[index.mod(pentatonic.size)]
        playTone(freq, durationSec = 0.50, type = WaveType.SINE, volume = 0.075)
        playTone(freq * 2.0, durationSec = 0.25, delaySec = 0.04, type = WaveType.SINE, volume = 0.03)
    }

    fun playCelebrationMelody() {
        if (!soundEnabled) return
        // Gentle music-box celebration phrase ("We Wish You a Merry Christmas" motif)
        val melody = listOf(
            392.0 to 260L, 523.25 to 260L, 523.25 to 140L, 587.33 to 140L,
            523.25 to 140L, 493.88 to 140L, 440.0 to 260L, 440.0 to 260L,
            440.0 to 260L, 587.33 to 260L, 587.33 to 140L, 659.25 to 140L,
            587.33 to 140L, 523.25 to 140L, 493.88 to 260L, 392.0 to 260L,
            392.0 to 260L, 659.25 to 260L, 659.25 to 140L, 698.46 to 140L,
            659.25 to 140L, 587.33 to 140L, 523.25 to 260L, 440.0 to 260L,
            392.0 to 140L, 392.0 to 140L, 440.0 to 260L, 587.33 to 260L,
            493.88 to 260L, 523.25 to 520L
        )
        scope.launch {
            delay(350L)
            for ((freq, durMs) in melody) {
                if (!soundEnabled || !isActive) break
                launch {
                    playBufferInternal(freq, (durMs / 1000.0) * 1.35, WaveType.SINE, 0.045)
                }
                launch {
                    playBufferInternal(freq * 2.0, (durMs / 1000.0) * 0.85, WaveType.TRIANGLE, 0.015)
                }
                delay(durMs)
            }
        }
    }

    /**
     * Starts a gentle looping Christmas music-box theme.
     * Always triggered strictly after user interaction.
     */
    fun startMusic() {
        if (!soundEnabled || isMusicPlaying) return
        isMusicPlaying = true
        musicJob?.cancel()
        musicJob = scope.launch {
            // Soft celesta rendition of Jingle Bells chorus + restful pause
            val phrase = listOf(
                // Jingle bells, jingle bells, jingle all the way
                659.25 to 280L, 659.25 to 280L, 659.25 to 540L,
                659.25 to 280L, 659.25 to 280L, 659.25 to 540L,
                659.25 to 280L, 783.99 to 280L, 523.25 to 380L, 587.33 to 180L, 659.25 to 860L,
                // Oh what fun it is to ride
                698.46 to 280L, 698.46 to 280L, 698.46 to 380L, 698.46 to 180L,
                698.46 to 280L, 659.25 to 280L, 659.25 to 280L, 659.25 to 160L, 659.25 to 160L,
                659.25 to 280L, 587.33 to 280L, 587.33 to 280L, 659.25 to 280L,
                587.33 to 520L, 783.99 to 540L
            )
            // Soft bass accompaniment roots (quiet warm pad feel)
            while (isActive && soundEnabled && isMusicPlaying) {
                for ((idx, note) in phrase.withIndex()) {
                    if (!isActive || !soundEnabled || !isMusicPlaying) break
                    val (freq, durMs) = note
                    launch {
                        playBufferInternal(freq, (durMs / 1000.0) * 1.4, WaveType.SINE, 0.028)
                    }
                    if (idx == 0 || idx == 6 || idx == 11 || idx == 20) {
                        val bass = when (idx) {
                            11 -> 174.61 // F3
                            20 -> 196.00 // G3
                            else -> 130.81 // C3
                        }
                        launch {
                            playBufferInternal(bass, 1.35, WaveType.TRIANGLE, 0.022)
                        }
                    }
                    delay(durMs)
                }
                if (isActive && soundEnabled && isMusicPlaying) {
                    delay(1400L)
                }
            }
            isMusicPlaying = false
        }
    }

    fun pauseMusic() {
        isMusicPlaying = false
        musicJob?.cancel()
        musicJob = null
    }

    fun toggleMusic() {
        if (isMusicPlaying) {
            pauseMusic()
        } else {
            if (!soundEnabled) soundEnabled = true
            startMusic()
        }
    }

    private fun playBufferInternal(
        freqHz: Double,
        durationSec: Double,
        type: WaveType,
        volume: Double
    ) {
        val numSamples = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val pcm = ShortArray(numSamples)
        val decayRate = 5.8 / durationSec
        val phaseStep = freqHz / sampleRate

        var phase = 0.0
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val attack = if (i < 88) i / 88.0 else 1.0
            val env = exp(-decayRate * t) * attack
            val sample = when (type) {
                WaveType.SINE -> sin(2.0 * PI * phase)
                WaveType.TRIANGLE -> {
                    val p = phase - floor(phase)
                    if (p < 0.5) 4.0 * p - 1.0 else 3.0 - 4.0 * p
                }
                WaveType.SAWTOOTH -> {
                    val p = phase - floor(phase)
                    2.0 * p - 1.0
                }
            }
            val value = (sample * env * volume * Short.MAX_VALUE * 2.2)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            pcm[i] = value.toShort()
            phase += phaseStep
        }

        val byteBufferSize = numSamples * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteBufferSize)

        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(byteBufferSize, minBuf))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, numSamples)
            track.play()
            Thread.sleep((durationSec * 1000.0).toLong() + 30L)
        } catch (_: Throwable) {
            // Audio device unavailable or interrupted during teardown
        } finally {
            try {
                track?.stop()
            } catch (_: Throwable) {
            }
            try {
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun release() {
        pauseMusic()
        scope.cancel()
    }
}
