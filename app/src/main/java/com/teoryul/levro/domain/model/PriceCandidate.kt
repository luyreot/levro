package com.teoryul.levro.domain.model

data class PriceCandidate(
    val price: String,
    var confidence: Int = 1
)