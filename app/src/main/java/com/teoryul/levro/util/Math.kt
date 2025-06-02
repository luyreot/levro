package com.teoryul.levro.util

import com.teoryul.levro.domain.model.TargetCurrency
import timber.log.Timber
import kotlin.math.round
import kotlin.math.roundToInt

object Math {

    fun Float.roundToFirstDecimal(): Float {
        return (this * 10).roundToInt() / 10f
    }

    fun convertPrice(
        price: String,
        targetCurrency: TargetCurrency,
        rateToEuro: Float,
        rateToBgn: Float
    ): String? {
        try {
            return if (targetCurrency == TargetCurrency.EUR) {
                (multiplyAndRoundUpPrice(price.toFloat(), rateToEuro)).toString()
            } else {
                (multiplyAndRoundUpPrice(price.toFloat(), rateToBgn)).toString()
            }
        } catch (e: Exception) {
            Timber.e(e)
            return null
        }
    }

    // todo test and verify according to the law
    private fun multiplyAndRoundUpPrice(a: Float, b: Float): Float {
        val result = a * b
        return (result * 100).let { round(it) / 100f }
    }
}