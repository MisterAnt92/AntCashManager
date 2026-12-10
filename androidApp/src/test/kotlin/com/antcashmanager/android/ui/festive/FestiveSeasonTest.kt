package com.antcashmanager.android.ui.festive

import java.time.LocalDate
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FestiveSeasonTest {

    @Test
    fun isFestiveSeason_shouldReturnTrue_whenFirstOfDecember() {
        assertTrue(isFestiveSeason(LocalDate.of(2026, 12, 1)))
    }

    @Test
    fun isFestiveSeason_shouldReturnTrue_whenLastOfDecember() {
        assertTrue(isFestiveSeason(LocalDate.of(2026, 12, 31)))
    }

    @Test
    fun isFestiveSeason_shouldReturnFalse_whenLastOfNovember() {
        assertFalse(isFestiveSeason(LocalDate.of(2026, 11, 30)))
    }

    @Test
    fun isFestiveSeason_shouldReturnFalse_whenFirstOfJanuary() {
        assertFalse(isFestiveSeason(LocalDate.of(2027, 1, 1)))
    }

    @Test
    fun festiveHatLetterIndex_shouldReturnNull_whenOutsideDecember() {
        assertNull(festiveHatLetterIndex("Totale", LocalDate.of(2026, 11, 30), FixedRandom(roll = 0)))
    }

    @Test
    fun festiveHatLetterIndex_shouldReturnNull_whenTextContainsDigits() {
        assertNull(festiveHatLetterIndex("Saldo 120", DECEMBER, FixedRandom(roll = 0)))
    }

    @Test
    fun festiveHatLetterIndex_shouldReturnNull_whenTextTooShort() {
        assertNull(festiveHatLetterIndex("Ok", DECEMBER, FixedRandom(roll = 0)))
    }

    @Test
    fun festiveHatLetterIndex_shouldReturnNull_whenRollMisses() {
        assertNull(festiveHatLetterIndex("Totale", DECEMBER, FixedRandom(roll = FESTIVE_HAT_PROBABILITY_PERCENT)))
    }

    @Test
    fun festiveHatLetterIndex_shouldReturnLetterIndex_whenEligibleAndRollHits() {
        assertEquals(0, festiveHatLetterIndex("Totale", DECEMBER, FixedRandom(roll = 0)))
    }

    private companion object {
        val DECEMBER: LocalDate = LocalDate.of(2026, 12, 10)
    }

    /** Deterministic Random: the roll (nextInt(100)) is fixed; any other pick returns the first item. */
    private class FixedRandom(private val roll: Int) : Random() {
        override fun nextBits(bitCount: Int): Int = 0

        override fun nextInt(until: Int): Int = if (until == 100) roll else 0
    }
}
