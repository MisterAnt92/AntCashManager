package com.antcashmanager.android.ui.festive

import java.time.LocalDate
import kotlin.random.Random

/**
 * Returns true when the festive "Christmas trick" must be active: the whole of December.
 *
 * The date is injected so the rule can be unit tested. Production callers use the default
 * (device local date). `java.time` is available natively since minSdk 26.
 */
fun isFestiveSeason(today: LocalDate = LocalDate.now()): Boolean = today.monthValue == 12

/** Percentage of eligible body labels that get a Santa hat during the festive season. */
const val FESTIVE_HAT_PROBABILITY_PERCENT = 10

/** Percentage of eligible title labels that get a Santa hat: titles are the preferred spot. */
const val FESTIVE_HAT_TITLE_PROBABILITY_PERCENT = 40

/**
 * Decides whether a label gets a Santa hat, and on which letter.
 *
 * Returns the index of the letter to decorate, or null when the label is not eligible:
 * outside December, too short, containing digits (amounts, dates, counters), no letters at all,
 * or not picked by the random roll. Titles ([isTitle] = true) use a higher probability.
 * Pure function, so it can be unit tested.
 */
fun festiveHatLetterIndex(
    text: String,
    today: LocalDate = LocalDate.now(),
    random: Random = Random.Default,
    isTitle: Boolean = false,
): Int? {
    if (!isFestiveSeason(today)) return null
    if (text.length < 3 || text.any { it.isDigit() }) return null
    val letterIndices = text.indices.filter { text[it].isLetter() }
    if (letterIndices.isEmpty()) return null
    val probability = if (isTitle) FESTIVE_HAT_TITLE_PROBABILITY_PERCENT else FESTIVE_HAT_PROBABILITY_PERCENT
    if (random.nextInt(100) >= probability) return null
    return letterIndices.random(random)
}
