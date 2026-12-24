package com.hivemind.spellingbee.game

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.hivemind.spellingbee.audio.Pronouncer
import com.hivemind.spellingbee.audio.SoundEffects
import com.hivemind.spellingbee.data.DifficultyTier
import com.hivemind.spellingbee.data.SpellingWord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SpellingBeeViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("hivemind_bee_prefs", Context.MODE_PRIVATE)
    private val engine = GameEngine()

    private val _uiState = MutableStateFlow(
        GameUiState(
            highScore = prefs.getInt(KEY_HIGH_SCORE, 0),
            speechRate = prefs.getFloat(KEY_SPEECH_RATE, 0.95f),
            sfxEnabled = prefs.getBoolean(KEY_SFX_ENABLED, true)
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val pronouncer = Pronouncer(
        context = application,
        onReady = { voices, defaultVoice ->
            _uiState.update {
                it.copy(
                    ttsReady = true,
                    availableVoiceNames = voices,
                    selectedVoiceName = defaultVoice
                )
            }
        },
        onSpeakingChanged = { speaking ->
            _uiState.update { it.copy(isSpeaking = speaking) }
        }
    )

    fun selectTier(tier: DifficultyTier) {
        _uiState.update { it.copy(selectedTier = tier) }
    }

    fun selectRoundLength(length: Int) {
        _uiState.update { it.copy(roundLength = length) }
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.65f, 1.2f)
        prefs.edit().putFloat(KEY_SPEECH_RATE, clamped).apply()
        _uiState.update { it.copy(speechRate = clamped) }
    }

    fun selectVoice(voiceName: String) {
        pronouncer.selectVoice(voiceName)
        _uiState.update { it.copy(selectedVoiceName = voiceName) }
    }

    fun toggleSfx() {
        _uiState.update { state ->
            val next = !state.sfxEnabled
            prefs.edit().putBoolean(KEY_SFX_ENABLED, next).apply()
            state.copy(sfxEnabled = next)
        }
    }

    fun testPronouncer() {
        pronouncer.speak(
            "Welcome to HiveMind Spelling Bee! Your first word is: kaleidoscope.",
            _uiState.value.speechRate
        )
    }

    fun openSetup() {
        pronouncer.stop()
        _uiState.update { it.copy(screen = ScreenMode.SETUP) }
    }

    fun startRound(customWords: List<SpellingWord>? = null) {
        val started = engine.startRound(_uiState.value, customWords)
        _uiState.value = started
        speakCurrentWord(slow = false)
    }

    fun practiceMissedWords() {
        val missed = _uiState.value.history
            .filter { !it.isCorrect }
            .map { it.word }
        if (missed.isNotEmpty()) {
            startRound(missed)
        }
    }

    fun onInputChange(text: String) {
        // Keep letters and basic punctuation clean, prevent newlines
        val cleaned = text.replace("\n", "")
        _uiState.update { it.copy(inputText = cleaned) }
    }

    fun speakCurrentWord(slow: Boolean = false) {
        val word = _uiState.value.currentWord?.word ?: return
        val baseRate = _uiState.value.speechRate
        val rate = if (slow) (baseRate * 0.62f).coerceAtLeast(0.5f) else baseRate
        pronouncer.speak(word, rate)
    }

    fun requestDefinition() {
        val word = _uiState.value.currentWord ?: return
        _uiState.update { it.copy(showDefinition = true) }
        pronouncer.speak(word.definition, _uiState.value.speechRate)
    }

    fun requestSentence() {
        val word = _uiState.value.currentWord ?: return
        _uiState.update { it.copy(showSentence = true) }
        pronouncer.speak(word.spokenSentence(), _uiState.value.speechRate)
    }

    fun requestOrigin() {
        val word = _uiState.value.currentWord ?: return
        _uiState.update { it.copy(showOrigin = true) }
        pronouncer.speak(
            "Part of speech: ${word.partOfSpeech}. Language of origin: ${word.origin}.",
            _uiState.value.speechRate
        )
    }

    fun revealLetter() {
        _uiState.update { engine.revealLetter(it) }
    }

    fun submitSpelling(skipped: Boolean = false) {
        val before = _uiState.value
        val after = engine.submitAnswer(before, skipped = skipped)
        if (!after.answered || before.answered) return

        if (after.highScore > before.highScore) {
            prefs.edit().putInt(KEY_HIGH_SCORE, after.highScore).apply()
        }
        _uiState.value = after

        val attempt = after.lastAttempt ?: return
        if (attempt.isCorrect) {
            if (after.sfxEnabled) SoundEffects.playCorrect()
            pronouncer.speak("Correct! ${attempt.word.word}.", after.speechRate)
        } else {
            if (after.sfxEnabled) SoundEffects.playWrong()
            val spoken = if (skipped) {
                "The word is ${attempt.word.word}."
            } else {
                "Not quite. The correct spelling is ${attempt.word.word}."
            }
            pronouncer.speak(spoken, after.speechRate)
        }
    }

    fun spellOutCurrentWord() {
        val word = _uiState.value.currentWord?.word ?: return
        val spelled = word.uppercase().toCharArray().joinToString(", ")
        pronouncer.speak("$word. $spelled.", (_uiState.value.speechRate * 0.85f).coerceAtLeast(0.65f))
    }

    fun nextWord() {
        val next = engine.nextWord(_uiState.value)
        _uiState.value = next
        if (next.screen == ScreenMode.PLAYING) {
            speakCurrentWord(slow = false)
        } else if (next.screen == ScreenMode.SUMMARY) {
            pronouncer.stop()
            val total = next.history.size
            val correct = next.history.count { it.isCorrect }
            if (total > 0 && correct * 100 / total >= 70 && next.sfxEnabled) {
                SoundEffects.playFanfare()
            }
        }
    }

    fun finishRoundEarly() {
        pronouncer.stop()
        _uiState.update { it.copy(screen = ScreenMode.SUMMARY) }
    }

    override fun onCleared() {
        pronouncer.shutdown()
        super.onCleared()
    }

    companion object {
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_SPEECH_RATE = "speech_rate"
        private const val KEY_SFX_ENABLED = "sfx_enabled"
    }
}
