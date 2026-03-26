package com.mvnh.feature.loans.api.model

enum class Currency(val code: String, val symbol: String) {
    RUB("RUB", "₽"),
    USD("USD", "$"),
    EUR("EUR", "€"),
    CNY("CNY", "¥"),
    USDT("USDT", "₮")
}
