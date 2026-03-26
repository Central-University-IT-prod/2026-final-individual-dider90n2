package com.mvnh.feature.loans.presentation.mvi.delegate

import com.mvnh.core.ui.mvi.ViewModelDelegate
import com.mvnh.core.ui.util.toUiTextOrNull
import com.mvnh.feature.loans.domain.usecase.ConvertCurrencyUseCase
import com.mvnh.feature.loans.domain.usecase.FindPartyByInnUseCase
import com.mvnh.feature.loans.domain.validation.EmploymentDataValidator
import com.mvnh.feature.loans.presentation.model.toUiModel
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Effect
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.State
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.floor

internal class EmploymentDelegate @Inject constructor(
    private val findPartyByInnUseCase: FindPartyByInnUseCase,
    private val convertCurrencyUseCase: ConvertCurrencyUseCase
) : ViewModelDelegate<State, Effect>() {

    private var findPartyJob: Job? = null
    private var convertCurrencyJob: Job? = null

    private companion object {
        const val CURRENCY_CONVERSION_DEBOUNCE_MS = 300L
        const val TARGET_CURRENCY = "RUB"
    }

    fun onEmployerNameChanged(value: String) {
        reduce {
            copy(employmentDataState = employmentDataState.copy(employerName = value))
        }
    }

    fun onEmployerInnChanged(value: String) {
        val error = EmploymentDataValidator.validateEmployerInn(value).toUiTextOrNull()
        reduce {
            copy(employmentDataState = employmentDataState.copy(employerInn = value, employerInnError = error))
        }

        if (value.length == 10 || value.length == 12) {
            findPartyByInn(value)
        } else {
            reduce {
                copy(
                    employmentDataState = employmentDataState.copy(
                        foundParty = null,
                        isLoadingParty = false
                    )
                )
            }
        }
    }

    fun onPersonalInnChanged(value: String) {
        val error = EmploymentDataValidator.validatePersonalInn(value).toUiTextOrNull()
        reduce {
            copy(employmentDataState = employmentDataState.copy(personalInn = value, personalInnError = error))
        }
    }

    fun onMonthlyIncomeChanged(value: String) {
        reduce {
            copy(employmentDataState = employmentDataState.copy(monthlyIncome = value))
        }

        val currentCurrency = currentState.employmentDataState.selectedCurrency
        if (currentCurrency != "RUB" && value.isNotBlank()) {
            val amount = value.replace(" ", "").toDoubleOrNull()
            if (amount != null && amount > 0) {
                convertToRub(amount, currentCurrency)
            }
        } else {
            reduce {
                copy(employmentDataState = employmentDataState.copy(incomeInRub = null))
            }
        }
    }

    fun onCurrencyChanged(currency: String) {
        reduce {
            copy(employmentDataState = employmentDataState.copy(selectedCurrency = currency))
        }

        val income = currentState.employmentDataState.monthlyIncome
        if (currency != "RUB" && income.isNotBlank()) {
            val amount = income.replace(" ", "").toDoubleOrNull()
            if (amount != null && amount > 0) {
                convertToRub(amount, currency)
            }
        } else {
            reduce {
                copy(employmentDataState = employmentDataState.copy(incomeInRub = null))
            }
        }
    }

    private fun findPartyByInn(inn: String) {
        findPartyJob?.cancel()

        findPartyJob = scope.launch {
            reduce {
                copy(employmentDataState = employmentDataState.copy(isLoadingParty = true))
            }

            findPartyByInnUseCase(inn)
                .onSuccess { party ->
                    val partyUiModel = party?.toUiModel()
                    reduce {
                        copy(
                            employmentDataState = employmentDataState.copy(
                                foundParty = partyUiModel,
                                employerName = party?.name ?: employmentDataState.employerName,
                                isLoadingParty = false
                            )
                        )
                    }
                }
                .onFailure {
                    reduce {
                        copy(
                            employmentDataState = employmentDataState.copy(
                                foundParty = null,
                                isLoadingParty = false
                            )
                        )
                    }
                }
        }
    }

    private fun convertToRub(amount: Double, fromCurrency: String) {
        convertCurrencyJob?.cancel()

        convertCurrencyJob = scope.launch {
            reduce {
                copy(employmentDataState = employmentDataState.copy(isConvertingCurrency = true))
            }

            delay(CURRENCY_CONVERSION_DEBOUNCE_MS)

            convertCurrencyUseCase(amount, fromCurrency, TARGET_CURRENCY)
                .onSuccess { rubAmount ->
                    reduce {
                        copy(
                            employmentDataState = employmentDataState.copy(
                                incomeInRub = floor(rubAmount),
                                isConvertingCurrency = false
                            )
                        )
                    }
                }
                .onFailure {
                    reduce {
                        copy(
                            employmentDataState = employmentDataState.copy(
                                incomeInRub = null,
                                isConvertingCurrency = false
                            )
                        )
                    }
                }
        }
    }
}
