package com.antcashmanager.domain.usecase.transaction

import kotlin.test.Test
import kotlin.test.assertEquals

class TagsNormalizationTest {
    @Test
    fun normalizeTagsStripsLeadingHash() {
        assertEquals("pizza", normalizeTags("#pizza"))
    }

    @Test
    fun normalizeTagsTrimsWhitespaceAroundEachTag() {
        assertEquals("pizza, lunch", normalizeTags("  pizza ,   lunch  "))
    }

    @Test
    fun normalizeTagsDedupesCaseInsensitiveVariants_keepingFirstOccurrence() {
        assertEquals("pizza", normalizeTags("pizza, #pizza, Pizza"))
    }

    @Test
    fun normalizeTagsDropsEmptySegments() {
        assertEquals("pizza, lunch", normalizeTags("pizza,, lunch, #"))
    }

    @Test
    fun normalizeTagsReturnsEmptyString_whenInputIsBlank() {
        assertEquals("", normalizeTags(""))
    }
}
