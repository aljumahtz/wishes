package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale
import java.util.UUID

/**
 * Native Android TextToSpeech voice engine for Santa Claus with warm low-pitch tuning
 * and graceful fallback when TTS is unavailable on the device.
 */
class ChristmasVoiceEngine(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var pendingLine: String? = null

    var isAvailable by mutableStateOf(false)
        private set

    var isSpeaking by mutableStateOf(false)
        private set

    var voiceEnabled: Boolean = true

    var lastSpokenLine: String = ""
        private set

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    val localeResult = engine.setLanguage(Locale.US)
                    val langSupported = localeResult != TextToSpeech.LANG_MISSING_DATA &&
                        localeResult != TextToSpeech.LANG_NOT_SUPPORTED
                    if (!langSupported) {
                        engine.setLanguage(Locale.getDefault())
                    }
                    // Warm, jolly Santa timbre
                    engine.setPitch(0.72f)
                    engine.setSpeechRate(0.88f)
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            isSpeaking = true
                        }

                        override fun onDone(utteranceId: String?) {
                            isSpeaking = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            isSpeaking = false
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            isSpeaking = false
                        }
                    })
                    isReady = true
                    isAvailable = true
                    pendingLine?.let { line ->
                        pendingLine = null
                        if (voiceEnabled) {
                            speakInternal(line)
                        }
                    }
                } else {
                    isAvailable = false
                }
            }
        } catch (_: Throwable) {
            isAvailable = false
        }
    }

    fun speak(line: String, queue: Boolean = false) {
        if (line.isBlank()) return
        lastSpokenLine = line
        if (!voiceEnabled) return
        if (!isReady) {
            pendingLine = line
            return
        }
        speakInternal(line, queue)
    }

    fun replayLast() {
        val line = lastSpokenLine
        if (line.isNotBlank() && voiceEnabled) {
            speak(line, queue = false)
        }
    }

    fun stop() {
        pendingLine = null
        isSpeaking = false
        try {
            tts?.stop()
        } catch (_: Throwable) {
        }
    }

    private fun speakInternal(line: String, queue: Boolean = false) {
        val engine = tts ?: return
        try {
            val mode = if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH
            val utteranceId = UUID.randomUUID().toString()
            engine.speak(line, mode, null, utteranceId)
        } catch (_: Throwable) {
            isSpeaking = false
        }
    }

    fun release() {
        pendingLine = null
        isSpeaking = false
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        } finally {
            tts = null
            isReady = false
        }
    }
}
