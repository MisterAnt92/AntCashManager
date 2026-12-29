package com.antcashmanager.android.ui.festive

import com.antcashmanager.compose.decorative.FESTIVE_HAT_PROBABILITY_PERCENT
import com.antcashmanager.compose.decorative.FESTIVE_HAT_TITLE_PROBABILITY_PERCENT
import com.antcashmanager.compose.decorative.festiveHatLetterIndex
import com.antcashmanager.compose.decorative.isFestiveSeason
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

    @Test
    fun festiveHatLetterIndex_shouldReturnLetterIndex_whenTitleAndRollBelowTitleProbability() {
        assertEquals(0, festiveHatLetterIndex("Totale", DECEMBER, FixedRandom(roll = FESTIVE_HAT_TITLE_PROBABILITY_PERCENT - 1), isTitle = true))
    }

    @Test
    fun festiveHatLetterIndex_shouldReturnNull_whenTitleAndRollAtTitleProbability() {
        assertNull(festiveHatLetterIndex("Totale", DECEMBER, FixedRandom(roll = FESTIVE_HAT_TITLE_PROBABILITY_PERCENT), isTitle = true))
    }

    @Test
    fun festiveHatLetterIndex_shouldReturnNull_whenBodyRollOnlyHitsTitleRange() {
        // A roll that would hit the title range (e.g. 20) must not decorate a body label.
        assertNull(festiveHatLetterIndex("Totale", DECEMBER, FixedRandom(roll = 20), isTitle = false))
    }

    @Test
    fun festiveHatLetterIndex_shouldReturnSameResult_whenSameTextAndSeed() {
        // AppText seeds the roll from the text, so a recycled list item keeps its hat across scrolling.
        val text = "Riepilogo"
        val first = festiveHatLetterIndex(text, DECEMBER, Random(text.hashCode()), isTitle = true)
        val second = festiveHatLetterIndex(text, DECEMBER, Random(text.hashCode()), isTitle = true)
        assertEquals(first, second)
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
