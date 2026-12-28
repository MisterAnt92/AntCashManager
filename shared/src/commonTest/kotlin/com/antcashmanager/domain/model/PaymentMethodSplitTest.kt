package com.antcashmanager.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class PaymentMethodSplitTest {

    private fun expense(
        amount: Double,
        paymentType: PaymentType,
        voucherDifference: Double = 0.0,
        differenceMethod: PaymentType? = null,
    ) = Transaction(
        title = "t",
        amount = amount,
        category = "c",
        type = TransactionType.EXPENSE,
        paymentType = paymentType,
        mealVoucherCount = 2,
        mealVoucherDifference = voucherDifference,
        mealVoucherDifferencePaymentType = differenceMethod,
    )

    @Test
    fun paymentAmountsByMethod_shouldKeepWholeAmount_whenNotMealVouchers() {
        val tx = expense(-40.0, PaymentType.ELECTRONIC)

        assertEquals(mapOf(PaymentType.ELECTRONIC to -40.0), tx.paymentAmountsByMethod())
    }

    @Test
    fun paymentAmountsByMethod_shouldKeepWholeAmount_whenMealVouchersWithoutDifference() {
        val tx = expense(-20.0, PaymentType.MEAL_VOUCHERS, voucherDifference = 0.0)

        assertEquals(mapOf(PaymentType.MEAL_VOUCHERS to -20.0), tx.paymentAmountsByMethod())
    }

    @Test
    fun paymentAmountsByMethod_shouldSplitToElectronic_whenDifferenceIsElectronic() {
        val tx = expense(-25.0, PaymentType.MEAL_VOUCHERS, voucherDifference = 5.0, differenceMethod = PaymentType.ELECTRONIC)

        assertEquals(
            mapOf(PaymentType.MEAL_VOUCHERS to -20.0, PaymentType.ELECTRONIC to -5.0),
            tx.paymentAmountsByMethod(),
        )
    }

    @Test
    fun paymentAmountsByMethod_shouldSplitToCash_whenDifferenceIsCash() {
        val tx = expense(-25.0, PaymentType.MEAL_VOUCHERS, voucherDifference = 5.0, differenceMethod = PaymentType.CASH)

        assertEquals(
            mapOf(PaymentType.MEAL_VOUCHERS to -20.0, PaymentType.CASH to -5.0),
            tx.paymentAmountsByMethod(),
        )
    }

    @Test
    fun paymentAmountsByMethod_shouldDefaultDifferenceToCash_whenMethodIsMissing() {
        // Righe storiche: differenza salvata senza metodo, contano come contanti.
        val tx = expense(-25.0, PaymentType.MEAL_VOUCHERS, voucherDifference = 5.0, differenceMethod = null)

        assertEquals(
            mapOf(PaymentType.MEAL_VOUCHERS to -20.0, PaymentType.CASH to -5.0),
            tx.paymentAmountsByMethod(),
        )
    }

    @Test
    fun paymentAmountsByMethod_shouldCapDifferenceToTotal_whenDifferenceExceedsAmount() {
        val tx = expense(-10.0, PaymentType.MEAL_VOUCHERS, voucherDifference = 15.0, differenceMethod = PaymentType.ELECTRONIC)

        assertEquals(
            mapOf(PaymentType.ELECTRONIC to -10.0),
            tx.paymentAmountsByMethod(),
        )
    }

    @Test
    fun sumAmountsByPaymentMethod_shouldAggregateSplitsAcrossTransactions() {
        val txs =
            listOf(
                expense(-25.0, PaymentType.MEAL_VOUCHERS, voucherDifference = 5.0, differenceMethod = PaymentType.CASH),
                expense(-15.0, PaymentType.MEAL_VOUCHERS, voucherDifference = 3.0, differenceMethod = PaymentType.CASH),
                expense(-10.0, PaymentType.ELECTRONIC),
            )

        assertEquals(
            mapOf(
                PaymentType.MEAL_VOUCHERS to -32.0,
                PaymentType.CASH to -8.0,
                PaymentType.ELECTRONIC to -10.0,
            ),
            txs.sumAmountsByPaymentMethod(),
        )
    }
}
