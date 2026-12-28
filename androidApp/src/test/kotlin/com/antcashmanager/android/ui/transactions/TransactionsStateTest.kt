package com.antcashmanager.android.ui.transactions

import com.antcashmanager.android.ui.screen.transactions.TransactionsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class TransactionsStateTest {
    private fun assertDateMatchesPreset(index: Int) {
        val expectedFrom =
            Calendar.getInstance().apply {
                timeInMillis = System.currentTimeMillis()
                when (index) {
                    0 -> add(Calendar.DAY_OF_YEAR, -1)
                    1 -> add(Calendar.DAY_OF_YEAR, -7)
                    2 -> add(Calendar.MONTH, -1)
                    3 -> add(Calendar.MONTH, -3)
                    4 -> add(Calendar.MONTH, -6)
                    5 -> add(Calendar.YEAR, -1)
                    6 -> add(Calendar.YEAR, -2)
                    7 -> add(Calendar.YEAR, -3)
                    8 -> add(Calendar.YEAR, -5)
                    9 -> add(Calendar.YEAR, -6)
                    10 -> set(2000, Calendar.JANUARY, 1)
                    else -> add(Calendar.DAY_OF_YEAR, -7)
                }
            }.timeInMillis
        assertTrue(Math.abs(TransactionsState.getDateFromForPreset(index) - expectedFrom) < 5_000)
    }

    @Test
    fun getDateFromForPreset_shouldReturnOneDayAgo_whenIndexIsZero() {
        assertDateMatchesPreset(0)
    }

    @Test
    fun getDateFromForPreset_shouldReturnOneYearAgo_whenIndexIsFive() {
        assertDateMatchesPreset(5)
    }

    @Test
    fun getDateFromForPreset_shouldReturnTwoYearsAgo_whenIndexIsSix() {
        assertDateMatchesPreset(6)
    }

    @Test
    fun getDateFromForPreset_shouldReturnThreeYearsAgo_whenIndexIsSeven() {
        assertDateMatchesPreset(7)
    }

    @Test
    fun getDateFromForPreset_shouldReturnFiveYearsAgo_whenIndexIsEight() {
        assertDateMatchesPreset(8)
    }

    @Test
    fun getDateFromForPreset_shouldReturnSixYearsAgo_whenIndexIsNine() {
        assertDateMatchesPreset(9)
    }

    @Test
    fun getDateFromForPreset_shouldReturnAllTimeAgo_whenIndexIsTen() {
        assertDateMatchesPreset(10)
    }

    @Test
    fun getDateFromForPreset_shouldFallBackToOneWeekAgo_whenIndexIsUnknown() {
        assertDateMatchesPreset(99)
    }

    @Test
    fun presets_shouldIncludeAllUnifiedRanges() {
        assertEquals(11, TransactionsState.PRESETS.size)
    }
}
