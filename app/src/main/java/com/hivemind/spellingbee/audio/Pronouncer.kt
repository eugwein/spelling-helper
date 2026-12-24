package com.hivemind.spellingbee.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale
import java.util.UUID

class Pronouncer(
    context: Context,
    private val onReady: (voices: List<String>, defaultVoice: String) -> Unit,
    private val onSpeakingChanged: (Boolean) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var voicesByName: Map<String, Voice> = emptyMap()
    private var pendingSpeak: Pair<String, Float>? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                engine.language = Locale.US

                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        mainHandler.post { onSpeakingChanged(true) }
                    }

                    override fun onDone(utteranceId: String?) {
                        mainHandler.post { onSpeakingChanged(false) }
                    }

                    @Deprecated("Deprecated in Android API")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post { onSpeakingChanged(false) }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        mainHandler.post { onSpeakingChanged(false) }
                    }
                })

                val englishVoices = try {
                    engine.voices
                        ?.filter { it.locale.language.equals("en", ignoreCase = true) && !it.isNetworkConnectionRequired }
                        ?.sortedByDescending { voice ->
                            var score = 0
                            if (voice.locale == Locale.US) score += 4
                            else if (voice.locale == Locale.UK) score += 3
                            if (voice.quality >= Voice.QUALITY_HIGH) score += 3
                            score
                        }
                        .orEmpty()
                } catch (_: Exception) {
                    emptyList()
                }

                voicesByName = englishVoices.associateBy { formatVoiceLabel(it) }
                val voiceLabels = voicesByName.keys.toList()
                val defaultLabel = voiceLabels.firstOrNull().orEmpty()
                if (defaultLabel.isNotEmpty()) {
                    voicesByName[defaultLabel]?.let { engine.voice = it }
                }

                isInitialized = true
                mainHandler.post {
                    onReady(voiceLabels, defaultLabel)
                    pendingSpeak?.let { (text, rate) ->
                        pendingSpeak = null
                        speak(text, rate)
                    }
                }
            } else {
                mainHandler.post { onReady(emptyList(), "") }
            }
        }
    }

    private fun formatVoiceLabel(voice: Voice): String {
        val country = voice.locale.displayCountry.ifBlank { voice.locale.country }
        val shortName = voice.name.substringAfterLast("-").take(14)
        return "English ($country) · $shortName"
    }

    fun selectVoice(label: String) {
        val voice = voicesByName[label] ?: return
        tts?.voice = voice
    }

    fun speak(text: String, rate: Float = 0.95f) {
        if (!isInitialized) {
            pendingSpeak = text to rate
            return
        }
        val engine = tts ?: return
        engine.setSpeechRate(rate.coerceIn(0.45f, 1.5f))
        engine.setPitch(1.0f)
        val id = UUID.randomUUID().toString()
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun stop() {
        tts?.stop()
        mainHandler.post { onSpeakingChanged(false) }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
