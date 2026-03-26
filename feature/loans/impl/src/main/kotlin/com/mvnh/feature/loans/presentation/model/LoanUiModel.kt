package com.mvnh.feature.loans.presentation.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.mvnh.core.common.util.formatDecimal
import com.mvnh.core.common.util.formatWithSpaces
import com.mvnh.core.ui.util.UiText
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.api.model.Currency
import com.mvnh.feature.loans.api.model.LoanType
import com.mvnh.feature.loans.domain.model.LoanOption
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
sealed interface LoanUiModel {
    val id: String
    val type: LoanType
    val title: UiText
    val description: UiText
    @get:DrawableRes
    val iconRes: Int
    val minAmount: Int
    val maxAmount: Int
    val minLoanTermMonths: Int?
    val maxLoanTermMonths: Int?
    val interestRate: Double?
    val attributes: ImmutableList<LoanAttributeUi>
    val advantages: ImmutableList<LoanAdvantageUi>
    val requirements: ImmutableList<UiText>

    companion object {
        val Empty: LoanUiModel = Standard(
            id = "",
            type = LoanType.CASH,
            title = UiText.Raw(""),
            description = UiText.Raw(""),
            iconRes = 0,
            minAmount = 0,
            maxAmount = 0,
            minLoanTermMonths = 0,
            maxLoanTermMonths = 0,
            interestRate = 0.0,
            attributes = persistentListOf(),
            advantages = persistentListOf(),
            requirements = persistentListOf()
        )
    }

    data class Standard(
        override val id: String,
        override val type: LoanType,
        override val title: UiText,
        override val description: UiText,
        @DrawableRes override val iconRes: Int,
        override val minAmount: Int,
        override val maxAmount: Int,
        override val attributes: ImmutableList<LoanAttributeUi>,
        override val advantages: ImmutableList<LoanAdvantageUi>,
        override val requirements: ImmutableList<UiText>,
        override val minLoanTermMonths: Int,
        override val maxLoanTermMonths: Int,
        override val interestRate: Double,
    ) : LoanUiModel

    data class CreditCard(
        override val id: String,
        override val type: LoanType,
        override val title: UiText,
        override val description: UiText,
        @DrawableRes override val iconRes: Int,
        override val minAmount: Int,
        override val maxAmount: Int,
        override val attributes: ImmutableList<LoanAttributeUi>,
        override val advantages: ImmutableList<LoanAdvantageUi>,
        override val requirements: ImmutableList<UiText>,
        val gracePeriodDays: Int,
        override val minLoanTermMonths: Int? = null,
        override val maxLoanTermMonths: Int? = null,
        override val interestRate: Double? = null,
    ) : LoanUiModel
}

@Immutable
data class LoanAttributeUi(
    val value: UiText,
    val label: UiText,
    @DrawableRes val iconRes: Int?
)

@Immutable
data class LoanAdvantageUi(
    val title: UiText,
    val subtitle: UiText?,
    @DrawableRes val iconRes: Int
)

fun LoanOption.toUiModel(): LoanUiModel = when (this) {
    is LoanOption.CreditCard -> mapCreditCard(this)
    is LoanOption.StandardLoan -> mapStandardLoan(this)
}

private fun mapStandardLoan(option: LoanOption.StandardLoan): LoanUiModel.Standard {
    val (titleRes, descriptionRes, iconRes) = when (option.type) {
        LoanType.CASH -> Triple(
            R.string.cash_loan,
            R.string.without_collateral_or_proof_of_income,
            R.drawable.payments_24px
        )

        LoanType.MORTGAGE -> Triple(
            R.string.mortgage,
            R.string.on_secondary_housing_without_encumbrances,
            R.drawable.home_24px
        )

        LoanType.CAR -> Triple(
            R.string.car_loan,
            R.string.for_a_new_car_with_no_down_payment,
            R.drawable.directions_car_24px
        )

        else -> Triple(0, 0, 0)
    }

    val requirements = persistentListOf(
        UiText.Resource(R.string.requirement_1),
        UiText.Resource(R.string.requirement_2),
        UiText.Resource(R.string.thats_all)
    )

    return LoanUiModel.Standard(
        id = option.id,
        type = option.type,
        title = UiText.Resource(titleRes),
        description = UiText.Resource(descriptionRes),
        iconRes = iconRes,
        minAmount = option.minAmount,
        maxAmount = option.maxAmount,
        minLoanTermMonths = option.minLoanTermMonths,
        maxLoanTermMonths = option.maxLoanTermMonths,
        interestRate = option.minInterestRate,
        attributes = getLoanAttributes(option),
        advantages = getLoanAdvantages(option),
        requirements = requirements
    )
}

private fun mapCreditCard(option: LoanOption.CreditCard): LoanUiModel.CreditCard {
    val requirements = persistentListOf(
        UiText.Resource(R.string.requirement_1),
        UiText.Resource(R.string.requirement_2),
        UiText.Resource(R.string.thats_all)
    )

    return LoanUiModel.CreditCard(
        id = option.id,
        type = option.type,
        title = UiText.Resource(R.string.credit_card),
        description = UiText.Resource(R.string.with_interest_free_period_and_cashback),
        iconRes = R.drawable.credit_card_24px,
        minAmount = option.minAmount,
        maxAmount = option.maxAmount,
        gracePeriodDays = option.gracePeriodDays,
        attributes = getLoanAttributes(option),
        advantages = getLoanAdvantages(option),
        requirements = requirements
    )
}

private fun getLoanAttributes(option: LoanOption): ImmutableList<LoanAttributeUi> {
    return when (option) {
        is LoanOption.StandardLoan -> {
            val (termRes, termValue) = if (option.maxLoanTermMonths <= 12) {
                R.plurals.loan_term_months to option.maxLoanTermMonths
            } else {
                R.plurals.loan_term_years to option.maxLoanTermMonths / 12
            }
            persistentListOf(
                LoanAttributeUi(
                    iconRes = null,
                    value = UiText.Resource(
                        resId = R.string.loan_max_amount,
                        args = listOf(option.maxAmount.formatWithSpaces(), "")
                    ),
                    label = UiText.Resource(R.string.amount)
                ),
                LoanAttributeUi(
                    iconRes = null,
                    value = UiText.Resource(
                        resId = R.string.loan_interest_rate,
                        args = listOf(option.minInterestRate.formatDecimal())
                    ),
                    label = UiText.Resource(R.string.interest_rate)
                ),
                LoanAttributeUi(
                    iconRes = null,
                    value = UiText.Plural(
                        resId = termRes,
                        count = termValue,
                        args = listOf(termValue.formatWithSpaces())
                    ),
                    label = UiText.Resource(R.string.term)
                )
            )
        }

        is LoanOption.CreditCard -> persistentListOf(
            LoanAttributeUi(
                iconRes = null,
                value = UiText.Resource(
                    resId = R.string.loan_max_amount,
                    args = listOf(option.maxAmount.formatWithSpaces(), "")
                ),
                label = UiText.Resource(R.string.limit)
            ),
            LoanAttributeUi(
                iconRes = null,
                value = UiText.Plural(
                    resId = R.plurals.loan_term_days,
                    count = option.gracePeriodDays,
                    args = listOf(option.gracePeriodDays.formatWithSpaces())
                ),
                label = UiText.Resource(R.string.grace_period)
            )
        )
    }
}

private fun getLoanAdvantages(option: LoanOption): ImmutableList<LoanAdvantageUi> {
    return when (option.type) {
        LoanType.CASH -> persistentListOf(
            LoanAdvantageUi(
                title = UiText.Resource(R.string.cash_loan_advantage_1),
                subtitle = UiText.Resource(R.string.cash_loan_advantage_1_subtext),
                iconRes = R.drawable.all_inclusive_24px
            ),
            LoanAdvantageUi(
                title = UiText.Resource(R.string.cash_loan_advantage_2),
                subtitle = UiText.Resource(R.string.cash_loan_advantage_2_subtext),
                iconRes = R.drawable.attach_money_24px
            )
        )

        LoanType.MORTGAGE -> persistentListOf(
            LoanAdvantageUi(
                title = UiText.Resource(R.string.mortgage_advantage_1),
                subtitle = UiText.Resource(R.string.mortgage_advantage_1_subtext),
                iconRes = R.drawable.encrypted_24px
            ),
            LoanAdvantageUi(
                title = UiText.Resource(R.string.mortgage_advantage_2),
                subtitle = null,
                iconRes = R.drawable.cloud_24px
            )
        )
        LoanType.CAR -> persistentListOf(
            LoanAdvantageUi(
                title = UiText.Resource(R.string.car_loan_advantage_1),
                subtitle = UiText.Resource(R.string.car_loan_advantage_1_subtext),
                iconRes = R.drawable.money_off_24px
            ),
            LoanAdvantageUi(
                title = UiText.Resource(R.string.car_loan_advantage_2),
                subtitle = UiText.Resource(R.string.car_loan_advantage_2_subtext),
                iconRes = R.drawable.database_search_24px
            )
        )
        LoanType.CARD -> persistentListOf(
            LoanAdvantageUi(
                title = UiText.Resource(R.string.card_advantage_1),
                subtitle = UiText.Resource(R.string.card_advantage_1_subtext),
                iconRes = R.drawable.delivery_truck_speed_24px
            ),
            LoanAdvantageUi(
                title = UiText.Resource(R.string.card_advantage_2),
                subtitle = UiText.Resource(
                    R.string.card_advantage_2_subtext,
                    args = listOf(Currency.RUB.symbol)
                ),
                iconRes = R.drawable.savings_24px
            )
        )
    }
}