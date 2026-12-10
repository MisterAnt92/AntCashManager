package com.antcashmanager.android.ui.secret

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecretTapCounterTest {

    @Test
    fun onTap_shouldReturnTrueOnlyOnSeventhTap_whenTapsAreClose() {
        val counter = SecretTapCounter()
        val results = (0 until 7).map { counter.onTap(it * 500L) }
        assertFalse(results.dropLast(1).any { it })
        assertTrue(results.last())
    }

    @Test
    fun onTap_shouldRestartCount_whenPauseExceedsMaxGap() {
        val counter = SecretTapCounter()
        repeat(6) { counter.onTap(it * 500L) }
        // 3 s pause after the sixth tap: the count restarts, so this is tap 1 and must not unlock.
        assertFalse(counter.onTap(5_000L))
        // Six more close taps are needed from the restart.
        val results = (1..6).map { counter.onTap(5_000L + it * 500L) }
        assertFalse(results.dropLast(1).any { it })
        assertTrue(results.last())
    }

    @Test
    fun onTap_shouldKeepCounting_whenGapEqualsMaxGap() {
        val counter = SecretTapCounter()
        // Gap of exactly 2000 ms still counts as consecutive.
        val results = (0 until 7).map { counter.onTap(it * 2_000L) }
        assertTrue(results.last())
    }

    @Test
    fun onTap_shouldNotUnlockAgain_whenEighthTapFollowsUnlock() {
        val counter = SecretTapCounter()
        repeat(6) { counter.onTap(it * 100L) }
        assertTrue(counter.onTap(600L))
        // After unlocking the counter is reset: the next tap is tap 1 again.
        assertFalse(counter.onTap(700L))
    }
}
