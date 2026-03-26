package com.mvnh.feature.applications.presentation.mapper

import com.mvnh.feature.applications.domain.model.LoanApplicationFilter
import com.mvnh.feature.applications.domain.model.LoanApplicationStatus
import com.mvnh.feature.applications.presentation.model.ApplicationFilterUiModel

/**
 * Maps the UI filter model to the domain filter model
 * used for database-level querying.
 */
internal fun ApplicationFilterUiModel.toDomainFilter(
    baseStatuses: List<LoanApplicationStatus>
): LoanApplicationFilter = LoanApplicationFilter(
    statuses = baseStatuses,
    loanTypes = selectedLoanType?.let { listOf(it) },
    amountMin = amountMin,
    amountMax = amountMax,
    termMin = termMin,
    termMax = termMax,
    showImported = showImported,
    sortBy = sortBy
)
