package com.teoryul.levro.domain.model

enum class TargetCurrency(val symbol: String) {
    EUR("€"),
    BGN(" лв.");
}

fun TargetCurrency.toggle(): TargetCurrency = when (this) {
    TargetCurrency.EUR -> TargetCurrency.BGN
    TargetCurrency.BGN -> TargetCurrency.EUR
}