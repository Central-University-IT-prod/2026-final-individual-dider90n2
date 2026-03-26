package com.mvnh.feature.applications.domain.model

import com.mvnh.feature.loans.api.model.LoanType

/**
 * Domain-level filter specification for loan application queries.
 * All fields are optional — null means "do not filter by this criterion".
 */
data class LoanApplicationFilter(
    val statuses: List<LoanApplicationStatus>? = null,
    val loanTypes: List<LoanType>? = null,
    val amountMin: Int? = null,
    val amountMax: Int? = null,
    val termMin: Int? = null,
    val termMax: Int? = null,
    val showImported: Boolean = true,
    val sortBy: SortOrder = SortOrder.LAST_MODIFIED_DESC
)

enum class SortOrder(val columnName: String, val direction: String) {
    LAST_MODIFIED_DESC("lastModifiedAt", "DESC"),
    LAST_MODIFIED_ASC("lastModifiedAt", "ASC"),
    AMOUNT_DESC("amount", "DESC"),
    AMOUNT_ASC("amount", "ASC"),
    CREATED_DESC("createdAt", "DESC"),
    CREATED_ASC("createdAt", "ASC")
}
