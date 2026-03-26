package com.mvnh.feature.loans.api.navigation

import com.mvnh.core.navigation.NavigableGraph
import com.mvnh.core.navigation.NavigableRoute
import kotlinx.serialization.Serializable

@Serializable
data object LoansGraph : NavigableGraph

@Serializable
data object LoansRoute : NavigableRoute

@Serializable
data class LoanApplicationEditRoute(val applicationId: String) : NavigableRoute

@Serializable
data class LoanApplicationViewRoute(
    val applicationId: String,
    val viewOnly: Boolean = true
) : NavigableRoute
