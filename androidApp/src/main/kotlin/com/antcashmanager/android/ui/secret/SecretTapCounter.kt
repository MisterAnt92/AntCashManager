package com.antcashmanager.android.ui.secret

/**
 * Counts consecutive taps for a hidden gesture (7 taps on the drawer version unlock the secret section).
 *
 * Taps must be close together: a gap longer than [maxGapMillis] restarts the count. When the
 * [threshold] is reached [onTap] returns true and the counter resets, so the next tap starts again.
 * Time is passed in by the caller so the logic stays pure and testable.
 */
class SecretTapCounter(
    private val threshold: Int = 7,
    private val maxGapMillis: Long = 2_000L,
) {
    private var count = 0
    private var lastTapMillis: Long? = null

    /** Registers a tap at [nowMillis]. Returns true exactly when the threshold is reached. */
    fun onTap(nowMillis: Long): Boolean {
        val last = lastTapMillis
        count = if (last != null && nowMillis - last <= maxGapMillis) count + 1 else 1
        lastTapMillis = nowMillis
        if (count >= threshold) {
            count = 0
            lastTapMillis = null
            return true
        }
        return false
    }
}
