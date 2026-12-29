package com.antcashmanager.compose.decorative

/** Which festive animation the overlay plays. Picked at random on each cold start. */
enum class FestiveVariant {
    /** Round white snowflakes falling. */
    SNOW,

    /** Six-armed ice crystals falling and rotating. */
    ICE,

    /** A gift box that opens into confetti. */
    GIFT,

    /** Santa crossing the screen with a gift sack. */
    SANTA,
}
