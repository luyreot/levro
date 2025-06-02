package com.teoryul.levro.extensions

import com.teoryul.levro.domain.model.TargetCurrency

fun MutableList<*>.clearSafe() {
    if (isEmpty()) return
    clear()
}

fun MutableSet<*>.clearSafe() {
    if (isEmpty()) return
    clear()
}

fun MutableMap<*, *>.clearSafe() {
    if (isEmpty()) return
    clear()
}

fun String.addCurrencySymbol(
    isStartingCurrency: Boolean,
    targetCurrency: TargetCurrency
): String {
    return if (isStartingCurrency) {
        if (targetCurrency == TargetCurrency.EUR) {
            this + TargetCurrency.BGN.symbol
        } else {
            TargetCurrency.EUR.symbol + this
        }
    } else {
        if (targetCurrency == TargetCurrency.EUR) {
            TargetCurrency.EUR.symbol + this
        } else {
            this + TargetCurrency.BGN.symbol
        }
    }
}