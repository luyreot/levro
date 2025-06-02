package com.teoryul.levro.domain.model

data class PriceCandidate(
    val price: String,
    val convertedPrice: String,
    var confidence: Int = 1
) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as PriceCandidate

        return price == other.price
    }

    override fun hashCode(): Int {
        return price.hashCode()
    }
}