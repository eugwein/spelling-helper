package com.hivemind.spellingbee

import com.hivemind.spellingbee.data.DifficultyTier
import com.hivemind.spellingbee.data.OneBeeList
import com.hivemind.spellingbee.data.ThreeBeeList
import com.hivemind.spellingbee.data.TwoBeeList
import com.hivemind.spellingbee.data.WordBank
import com.hivemind.spellingbee.game.GameEngine
import com.hivemind.spellingbee.game.GameUiState
import com.hivemind.spellingbee.game.ScoringRules
import com.hivemind.spellingbee.game.ScreenMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    @Test
    fun scrippsStudyListsHaveExactCountsAndNoInternalDuplicates() {
        assertEquals(150, OneBeeList.words.size)
        assertEquals(150, TwoBeeList.words.size)
        assertEquals(150, ThreeBeeList.words.size)

        assertEquals(150, OneBeeList.words.map { it.word.lowercase() }.toSet().size)
        assertEquals(150, TwoBeeList.words.map { it.word.lowercase() }.toSet().size)
        assertEquals(150, ThreeBeeList.words.map { it.word.lowercase() }.toSet().size)
    }

    @Test
    fun advancedPracticeListsHave30WordsPerTierAndNoDuplicates() {
        assertEquals(120, WordBank.advancedWords.size)
        assertEquals(570, WordBank.allWords.size)
        val uniqueAdvanced = WordBank.advancedWords.map { it.word.lowercase() }.toSet()
        assertEquals(120, uniqueAdvanced.size)

        for (tier in DifficultyTier.fixedAdvancedTiers) {
            val words = WordBank.wordsForTier(tier)
            assertEquals("Tier ${tier.name} should have 30 words", 30, words.size)
            words.forEach { w ->
                assertTrue("Sentence must contain blank placeholder for ${w.word}", w.sentence.contains("_____"))
                assertFalse("Definition should not contain target word ${w.word}", w.definition.lowercase().contains(w.word.lowercase()))
            }
        }
    }

    @Test
    fun alternateSpellingsAndDiacriticsAreAccepted() {
        val pinata = TwoBeeList.words.first { it.word == "piñata" }
        assertTrue(pinata.matchesSpelling("piñata"))
        assertTrue(pinata.matchesSpelling("pinata"))
        assertTrue(pinata.matchesSpelling("PINATA"))

        val eclair = ThreeBeeList.words.first { it.word == "éclair" }
        assertTrue(eclair.matchesSpelling("éclair"))
        assertTrue(eclair.matchesSpelling("eclair"))

        val glycerin = ThreeBeeList.words.first { it.word == "glycerin" }
        assertTrue(glycerin.matchesSpelling("glycerin"))
        assertTrue(glycerin.matchesSpelling("glycerine"))

        val fertilizer = TwoBeeList.words.first { it.word == "fertilizer" }
        assertTrue(fertilizer.matchesSpelling("fertilizer"))
        assertTrue(fertilizer.matchesSpelling("fertiliser"))

        val aCappella = ThreeBeeList.words.first { it.word == "a cappella" }
        assertTrue(aCappella.matchesSpelling("a cappella"))
        assertTrue(aCappella.matchesSpelling("  A   Cappella "))
    }

    @Test
    fun scoringAppliesStreakMultiplierAndCleanBonus() {
        assertEquals(175, ScoringRules.calculatePoints(DifficultyTier.VARSITY_BEE, newStreak = 1, letterHintsUsed = 0))
        assertEquals(250, ScoringRules.calculatePoints(DifficultyTier.VARSITY_BEE, newStreak = 3, letterHintsUsed = 0))
        assertEquals(240, ScoringRules.calculatePoints(DifficultyTier.VARSITY_BEE, newStreak = 3, letterHintsUsed = 1))
        assertEquals(325, ScoringRules.calculatePoints(DifficultyTier.VARSITY_BEE, newStreak = 5, letterHintsUsed = 0))
    }

    @Test
    fun adaptiveModeLevelsUpAfterTwoCorrectAndDownOnMiss() {
        val engine = GameEngine(Random(42))
        var state = engine.startRound(
            GameUiState(selectedTier = DifficultyTier.ADAPTIVE, roundLength = 5)
        )
        assertEquals(1, state.adaptiveLevel)
        assertEquals(DifficultyTier.RISING_SCHOLAR, state.currentWord?.tier)

        repeat(2) {
            val target = state.currentWord!!.word
            state = engine.submitAnswer(state.copy(inputText = target))
            assertTrue(state.lastAttempt!!.isCorrect)
            state = engine.nextWord(state)
        }
        assertEquals(2, state.adaptiveLevel)
        assertEquals(DifficultyTier.VARSITY_BEE, state.currentWord?.tier)

        state = engine.submitAnswer(state.copy(inputText = "wrongspelling"))
        assertFalse(state.lastAttempt!!.isCorrect)
        assertEquals(1, state.adaptiveLevel)
        assertEquals(0, state.streak)
    }

    @Test
    fun fullListModeLoadsAll150WordsForThreeBee() {
        val engine = GameEngine(Random(11))
        val state = engine.startRound(
            GameUiState(selectedTier = DifficultyTier.THREE_BEE, roundLength = -1)
        )
        assertFalse(state.isEndless)
        assertEquals(150, state.queue.size)
    }

    @Test
    fun practicingMissedWordsEndsCleanlyEvenFromEndlessMode() {
        val engine = GameEngine(Random(7))
        val missed = WordBank.wordsForTier(DifficultyTier.NATIONAL_LEGEND).take(2)
        var state = engine.startRound(
            GameUiState(selectedTier = DifficultyTier.NATIONAL_LEGEND, roundLength = 0),
            customWords = missed
        )
        assertFalse(state.isEndless)
        assertEquals(2, state.queue.size)

        repeat(2) {
            assertNotNull(state.currentWord)
            state = engine.submitAnswer(state.copy(inputText = state.currentWord!!.word))
            state = engine.nextWord(state)
        }
        assertEquals(ScreenMode.SUMMARY, state.screen)
        assertEquals(2, state.history.size)
    }
}
