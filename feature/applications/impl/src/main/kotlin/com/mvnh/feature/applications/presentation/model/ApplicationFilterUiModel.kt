package com.mvnh.feature.applications.presentation.model

import androidx.compose.runtime.Immutable
import com.mvnh.feature.applications.domain.model.SortOrder
import com.mvnh.feature.loans.api.model.LoanType

@Immutable
data class ApplicationFilterUiModel(
    val amountMin: Int? = null,
    val amountMax: Int? = null,
    val termMin: Int? = null,
    val termMax: Int? = null,
    val selectedLoanType: LoanType? = null,
    val showImported: Boolean = true,
    val sortBy: SortOrder = SortOrder.LAST_MODIFIED_DESC
) {
    val isActive: Boolean
        get() = amountMin != null || amountMax != null ||
                termMin != null || termMax != null ||
                selectedLoanType != null || !showImported ||
                sortBy != SortOrder.LAST_MODIFIED_DESC
}
