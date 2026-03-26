package com.mvnh.feature.applications.presentation.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.mvnh.core.common.util.formatDate
import com.mvnh.core.common.util.formatWithSpaces
import com.mvnh.core.ui.util.UiText
import com.mvnh.feature.applications.R
import com.mvnh.feature.applications.domain.model.LoanApplication
import com.mvnh.feature.applications.domain.model.LoanApplicationStatus
import com.mvnh.feature.loans.api.model.Currency
import com.mvnh.feature.loans.api.model.LoanType

@Immutable
data class ApplicationItemUiModel(
    val id: String,
    val loanType: LoanType,
    val loanTypeName: UiText,
    @DrawableRes val iconRes: Int,
    val dateFormatted: String,
    val amountFormatted: String,
    val termFormatted: UiText?,
    val status: LoanApplicationStatus,
    val isImported: Boolean,
    val isEdited: Boolean,
    val previousVersionId: String?
)

internal fun LoanApplication.toItemUiModel(): ApplicationItemUiModel {
    val type = runCatching { LoanType.valueOf(loanType) }.getOrDefault(LoanType.CASH)

    val typeName = when (type) {
        LoanType.CASH -> UiText.Resource(R.string.loan_type_cash)
        LoanType.MORTGAGE -> UiText.Resource(R.string.loan_type_mortgage)
        LoanType.CAR -> UiText.Resource(R.string.loan_type_car)
        LoanType.CARD -> UiText.Resource(R.string.loan_type_card)
    }

    val iconRes = when (type) {
        LoanType.CASH -> R.drawable.payments_24px
        LoanType.MORTGAGE -> R.drawable.home_24px
        LoanType.CAR -> R.drawable.directions_car_24px
        LoanType.CARD -> R.drawable.credit_card_24px
    }

    val amountFormatted = amount.toDoubleOrNull()?.formatWithSpaces()
    val amountFormattedWithCurrency = amountFormatted?.let { "$it ${Currency.RUB.symbol}" } ?: amount

    val termStr = termInMonths?.let { m ->
        if (m >= 12 && m % 12 == 0) {
            val y = m / 12
            UiText.Plural(
                resId = R.plurals.years,
                count = y,
                args = listOf(y)
            )
        } else {
            UiText.Plural(
                resId = R.plurals.months,
                count = m,
                args = listOf(m)
            )
        }
    }

    return ApplicationItemUiModel(
        id = id,
        loanType = type,
        loanTypeName = typeName,
        iconRes = iconRes,
        dateFormatted = formatDate(lastModifiedAt),
        amountFormatted = amountFormattedWithCurrency,
        termFormatted = termStr,
        status = status,
        isImported = isImported,
        isEdited = previousVersionId != null,
        previousVersionId = previousVersionId
    )
}