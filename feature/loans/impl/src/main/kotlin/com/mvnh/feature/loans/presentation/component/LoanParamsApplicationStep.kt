package com.mvnh.feature.loans.presentation.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mvnh.feature.loans.api.model.LoanType
import com.mvnh.feature.loans.presentation.model.AddressUiModel
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract

@Composable
internal fun LoanParamsApplicationStep(
    state: LoanApplicationContract.State,
    onAmountChanged: (String) -> Unit,
    onLimitChanged: (String) -> Unit,
    onTermChanged: (Int) -> Unit,
    onPropertyAddressChanged: (String) -> Unit = {},
    onPropertyAddressSuggestionSelected: (AddressUiModel) -> Unit = {},
    onCarBrandChanged: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    when (state.loanOption.type) {
        LoanType.CARD -> CardCalculator(
            loanOption = state.loanOption,
            limit = state.calculatorState.amount,
            onLimitChanged = onLimitChanged,
            modifier = modifier
        )

        LoanType.CASH, LoanType.MORTGAGE, LoanType.CAR -> LoanCalculator(
            loanOption = state.loanOption,
            amount = state.calculatorState.amount,
            onAmountChanged = onAmountChanged,
            termInMonths = state.calculatorState.termInMonths!!,
            onTermChanged = onTermChanged,
            monthlyPayment = state.calculatorState.calculateMonthlyPayment(state.loanOption.interestRate),
            currencySymbol = state.calculatorState.currencySymbol,
            loanType = state.loanOption.type,
            propertyAddress = state.calculatorState.propertyAddress,
            onPropertyAddressChanged = onPropertyAddressChanged,
            propertyAddressSuggestions = state.calculatorState.propertyAddressSuggestions,
            isLoadingPropertyAddressSuggestions = state.calculatorState.isLoadingPropertyAddressSuggestions,
            onPropertyAddressSuggestionSelected = onPropertyAddressSuggestionSelected,
            selectedCarBrand = state.calculatorState.selectedCarBrand,
            onCarBrandChanged = onCarBrandChanged,
            modifier = modifier
        )
    }
}