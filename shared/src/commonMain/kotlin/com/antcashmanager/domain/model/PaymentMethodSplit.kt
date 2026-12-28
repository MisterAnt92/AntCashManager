package com.antcashmanager.domain.model

import kotlin.math.abs
import kotlin.math.min

private const val SPLIT_EPSILON = 0.001

/**
 * Ripartisce l'importo di una transazione per metodo di pagamento.
 *
 * Una transazione `MEAL_VOUCHERS` con differenza > 0 si divide in:
 * - buoni pasto (`MEAL_VOUCHERS`) per la parte coperta dai buoni;
 * - metodo della differenza ([Transaction.mealVoucherDifferencePaymentType]), di default `CASH`
 *   per le righe storiche in cui il metodo non è stato salvato.
 *
 * Il segno dell'importo è preservato in entrambe le parti. Le altre transazioni restano intere.
 */
public fun Transaction.paymentAmountsByMethod(): Map<PaymentType, Double> {
    val difference = mealVoucherDifference.coerceAtLeast(0.0)
    if (paymentType != PaymentType.MEAL_VOUCHERS || difference <= SPLIT_EPSILON) {
        return mapOf(paymentType to amount)
    }
    val sign = if (amount < 0) -1.0 else 1.0
    val total = abs(amount)
    val differencePart = min(difference, total)
    val voucherPart = total - differencePart
    val differenceMethod = mealVoucherDifferencePaymentType ?: PaymentType.CASH
    // Le parti nulle non producono voci: evita -0.0 quando la differenza copre tutto l'importo.
    return buildMap {
        if (voucherPart > SPLIT_EPSILON) put(PaymentType.MEAL_VOUCHERS, sign * voucherPart)
        if (differencePart > SPLIT_EPSILON) put(differenceMethod, sign * differencePart)
    }
}

/** Somma gli importi per metodo di pagamento, applicando [paymentAmountsByMethod] a ogni transazione. */
public fun List<Transaction>.sumAmountsByPaymentMethod(): Map<PaymentType, Double> =
    flatMap { it.paymentAmountsByMethod().entries }
        .groupBy({ it.key }, { it.value })
        .mapValues { (_, values) -> values.sum() }
