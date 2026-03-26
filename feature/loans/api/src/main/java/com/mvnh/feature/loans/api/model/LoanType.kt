package com.mvnh.feature.loans.api.model

import kotlinx.serialization.Serializable

@Serializable
enum class LoanType {
    CASH,
    MORTGAGE,
    CAR,
    CARD
}