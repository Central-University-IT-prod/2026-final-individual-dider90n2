package com.mvnh.feature.loans.presentation.navigation

import com.mvnh.core.navigation.NavigableRoute
import kotlinx.serialization.Serializable

@Serializable
internal data class LoanApplicationRoute(
    val loanOptionId: String
) : NavigableRoute

@Serializable
internal data object LoanSuccessRoute : NavigableRoute