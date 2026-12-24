package com.hivemind.spellingbee.game

import com.hivemind.spellingbee.data.DifficultyTier
import com.hivemind.spellingbee.data.SpellingWord
import com.hivemind.spellingbee.data.WordBank
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

enum class ScreenMode {
    SETUP,
    PLAYING,
    SUMMARY
}

data class RoundAttempt(
    val word: SpellingWord,
    val userSpelling: String,
    val isCorrect: Boolean,
    val wasSkipped: Boolean,
    val pointsEarned: Int
)

data class BeeRank(val minScore: Int, val label: String)

object ScoringRules {
    val ranks = listOf(
        BeeRank(0, "🐝 Busy Bee"),
        BeeRank(400, "🍯 Honey Seeker"),
        BeeRank(1000, "📚 Hive Scholar"),
        BeeRank(2000, "⚡ Golden Stinger"),
        BeeRank(3500, "🏅 Royal Beekeeper"),
        BeeRank(5500, "👑 Spelling Monarch")
    )

    val praisePhrases = listOf(
        "Bee-autiful spelling!",
        "Spot on!",
        "Nailed it!",
        "Un-bee-lievable!",
        "Brilliant work!",
        "Pure gold!",
        "Spelling superstar!"
    )

    fun multiplierForStreak(streak: Int): Double = when {
        streak >= 12 -> 3.0
        streak >= 8 -> 2.5
        streak >= 5 -> 2.0
        streak >= 3 -> 1.5
        else -> 1.0
    }

    fun rankForScore(score: Int): String {
        var current = ranks.first().label
        for (rank in ranks) {
            if (score >= rank.minScore) current = rank.label
        }
        return current
    }

    fun calculatePoints(tier: DifficultyTier, newStreak: Int, letterHintsUsed: Int): Int {
        val base = tier.basePoints
        val mult = multiplierForStreak(newStreak)
        val cleanBonus = if (letterHintsUsed == 0) 25 else max(0, 25 - letterHintsUsed * 10)
        return (base * mult).roundToInt() + cleanBonus
    }
}

data class GameUiState(
    val screen: ScreenMode = ScreenMode.SETUP,
    val selectedTier: DifficultyTier = DifficultyTier.THREE_BEE,
    val roundLength: Int = 12, // 0 = Endless, -1 = Full List
    val isEndless: Boolean = false,
    val speechRate: Float = 0.95f,
    val sfxEnabled: Boolean = true,
    val isSpeaking: Boolean = false,
    val ttsReady: Boolean = false,
    val availableVoiceNames: List<String> = emptyList(),
    val selectedVoiceName: String = "",

    // Active round state
    val queue: List<SpellingWord> = emptyList(),
    val currentIndex: Int = 0,
    val adaptiveLevel: Int = 1,
    val usedAdaptiveWords: Set<String> = emptySet(),
    val inputText: String = "",
    val showDefinition: Boolean = false,
    val showSentence: Boolean = false,
    val showOrigin: Boolean = false,
    val revealedLetterIndices: Set<Int> = emptySet(),
    val answered: Boolean = false,
    val lastAttempt: RoundAttempt? = null,
    val lastPraise: String = "",
    val confettiTriggerId: Int = 0,

    // Scores
    val score: Int = 0,
    val streak: Int = 0,
    val bestRoundStreak: Int = 0,
    val highScore: Int = 0,
    val history: List<RoundAttempt> = emptyList()
) {
    val currentWord: SpellingWord?
        get() = queue.getOrNull(currentIndex)

    val currentMultiplier: Double
        get() = ScoringRules.multiplierForStreak(streak)

    val currentRank: String
        get() = ScoringRules.rankForScore(score)

    val isLastWordInRound: Boolean
        get() = !isEndless && currentIndex + 1 >= queue.size

    val maxLetterHints: Int
        get() = currentWord?.let { max(1, it.word.length / 2) } ?: 1

    val canRevealMoreLetters: Boolean
        get() = !answered && revealedLetterIndices.size < maxLetterHints
}

class GameEngine(private val random: Random = Random.Default) {

    fun startRound(
        current: GameUiState,
        customWords: List<SpellingWord>? = null
    ): GameUiState {
        val isEndless = customWords == null && current.roundLength == 0
        val isFullList = customWords == null && current.roundLength < 0
        val adaptiveLevel = 1
        val usedAdaptive = mutableSetOf<String>()

        val queue: List<SpellingWord> = when {
            customWords != null && customWords.isNotEmpty() -> customWords.shuffled(random)
            current.selectedTier == DifficultyTier.ADAPTIVE -> {
                val first = pickAdaptiveWord(adaptiveLevel, usedAdaptive)
                usedAdaptive.add(first.word)
                listOf(first)
            }
            else -> {
                val pool = WordBank.wordsForTier(current.selectedTier).shuffled(random)
                if (isEndless || isFullList) pool else pool.take(current.roundLength.coerceAtMost(pool.size))
            }
        }

        return current.copy(
            screen = ScreenMode.PLAYING,
            isEndless = isEndless,
            queue = queue,
            currentIndex = 0,
            adaptiveLevel = adaptiveLevel,
            usedAdaptiveWords = usedAdaptive,
            inputText = "",
            showDefinition = false,
            showSentence = false,
            showOrigin = false,
            revealedLetterIndices = emptySet(),
            answered = false,
            lastAttempt = null,
            lastPraise = "",
            score = 0,
            streak = 0,
            bestRoundStreak = 0,
            history = emptyList()
        )
    }

    fun revealLetter(current: GameUiState): GameUiState {
        val word = current.currentWord?.word ?: return current
        if (!current.canRevealMoreLetters) return current

        val nextIdx = if (0 !in current.revealedLetterIndices) {
            0
        } else {
            val remaining = word.indices.filter { it !in current.revealedLetterIndices }
            if (remaining.isEmpty()) return current
            remaining[random.nextInt(remaining.size)]
        }

        return current.copy(
            revealedLetterIndices = current.revealedLetterIndices + nextIdx
        )
    }

    fun submitAnswer(current: GameUiState, skipped: Boolean = false): GameUiState {
        val wordObj = current.currentWord ?: return current
        if (current.answered) return current

        val typed = current.inputText.trim()
        if (!skipped && typed.isEmpty()) return current

        val isCorrect = !skipped && wordObj.matchesSpelling(typed)
        val newStreak = if (isCorrect) current.streak + 1 else 0
        val newBestStreak = max(current.bestRoundStreak, newStreak)

        val pointsEarned = if (isCorrect) {
            ScoringRules.calculatePoints(
                tier = wordObj.tier,
                newStreak = newStreak,
                letterHintsUsed = current.revealedLetterIndices.size
            )
        } else {
            0
        }

        val newScore = current.score + pointsEarned
        val newHighScore = max(current.highScore, newScore)

        val newAdaptiveLevel = if (current.selectedTier == DifficultyTier.ADAPTIVE) {
            when {
                isCorrect && newStreak % 2 == 0 && current.adaptiveLevel < 4 -> current.adaptiveLevel + 1
                !isCorrect && current.adaptiveLevel > 1 -> current.adaptiveLevel - 1
                else -> current.adaptiveLevel
            }
        } else {
            current.adaptiveLevel
        }

        val attempt = RoundAttempt(
            word = wordObj,
            userSpelling = if (skipped) "(skipped)" else typed,
            isCorrect = isCorrect,
            wasSkipped = skipped,
            pointsEarned = pointsEarned
        )

        val praise = if (isCorrect) {
            ScoringRules.praisePhrases[random.nextInt(ScoringRules.praisePhrases.size)]
        } else {
            ""
        }

        return current.copy(
            answered = true,
            score = newScore,
            streak = newStreak,
            bestRoundStreak = newBestStreak,
            highScore = newHighScore,
            adaptiveLevel = newAdaptiveLevel,
            lastAttempt = attempt,
            lastPraise = praise,
            confettiTriggerId = if (isCorrect) current.confettiTriggerId + 1 else current.confettiTriggerId,
            history = current.history + attempt
        )
    }

    fun nextWord(current: GameUiState): GameUiState {
        val nextIndex = current.currentIndex + 1

        // Fixed round length reached
        if (!current.isEndless) {
            if (current.selectedTier == DifficultyTier.ADAPTIVE) {
                val targetLen = if (current.roundLength < 0) WordBank.advancedWords.size else current.roundLength
                if (nextIndex >= targetLen) {
                    return current.copy(screen = ScreenMode.SUMMARY)
                }
            } else if (nextIndex >= current.queue.size) {
                return current.copy(screen = ScreenMode.SUMMARY)
            }
        }

        var updatedQueue = current.queue
        var updatedUsed = current.usedAdaptiveWords

        if (current.selectedTier == DifficultyTier.ADAPTIVE && nextIndex >= updatedQueue.size) {
            val picked = pickAdaptiveWord(current.adaptiveLevel, updatedUsed)
            updatedQueue = updatedQueue + picked
            updatedUsed = updatedUsed + picked.word
        } else if (current.isEndless && nextIndex >= updatedQueue.size) {
            updatedQueue = updatedQueue + WordBank.wordsForTier(current.selectedTier).shuffled(random)
        }

        return current.copy(
            queue = updatedQueue,
            usedAdaptiveWords = updatedUsed,
            currentIndex = nextIndex,
            inputText = "",
            showDefinition = false,
            showSentence = false,
            showOrigin = false,
            revealedLetterIndices = emptySet(),
            answered = false,
            lastAttempt = null,
            lastPraise = ""
        )
    }

    private fun pickAdaptiveWord(level: Int, used: Set<String>): SpellingWord {
        val tier = DifficultyTier.fromLevel(level)
        val pool = WordBank.wordsForTier(tier)
        val fresh = pool.filter { it.word !in used }
        val candidates = fresh.ifEmpty { pool }
        return candidates[random.nextInt(candidates.size)]
    }
}
