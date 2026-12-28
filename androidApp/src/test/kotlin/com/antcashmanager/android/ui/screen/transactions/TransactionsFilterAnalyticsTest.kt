package com.antcashmanager.android.ui.screen.transactions

import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionsFilterAnalyticsTest {
    @Test
    fun activeFilterTypes_shouldReturnEmpty_whenNoFilterActive() {
        val result = TransactionsFilterAnalytics.activeFilterTypes(false, false, false, false)

        assertEquals(emptyList<String>(), result)
    }

    @Test
    fun activeFilterTypes_shouldReturnAllTypesInFixedOrder_whenAllFiltersActive() {
        val result = TransactionsFilterAnalytics.activeFilterTypes(true, true, true, true)

        assertEquals(listOf("search", "category", "type", "payment_type"), result)
    }

    @Test
    fun activeFilterTypes_shouldReturnOnlyActiveTypes_whenSomeFiltersActive() {
        val result = TransactionsFilterAnalytics.activeFilterTypes(false, true, false, true)

        assertEquals(listOf("category", "payment_type"), result)
    }
}
