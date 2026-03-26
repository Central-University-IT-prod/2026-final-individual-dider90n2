package com.mvnh.feature.loans.presentation.mvi.delegate

import com.mvnh.core.ui.mvi.ViewModelDelegate
import com.mvnh.core.ui.util.toUiTextOrNull
import com.mvnh.feature.loans.domain.usecase.GetAddressSuggestionsUseCase
import com.mvnh.feature.loans.domain.usecase.GetEmailSuggestionsUseCase
import com.mvnh.feature.loans.domain.usecase.GetFioSuggestionsUseCase
import com.mvnh.feature.loans.domain.usecase.GetFmsUnitSuggestionsUseCase
import com.mvnh.feature.loans.domain.validation.PassportDataValidator
import com.mvnh.feature.loans.domain.validation.PersonalDataValidator
import com.mvnh.feature.loans.presentation.model.AddressUiModel
import com.mvnh.feature.loans.presentation.model.FmsUnitUiModel
import com.mvnh.feature.loans.presentation.model.toUiModel
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Effect
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.State
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

internal class SuggestionsDelegate @Inject constructor(
    private val getFioSuggestionsUseCase: GetFioSuggestionsUseCase,
    private val getEmailSuggestionsUseCase: GetEmailSuggestionsUseCase,
    private val getFmsUnitSuggestionsUseCase: GetFmsUnitSuggestionsUseCase,
    private val getAddressSuggestionsUseCase: GetAddressSuggestionsUseCase
) : ViewModelDelegate<State, Effect>() {

    private var fioSuggestionsJob: Job? = null
    private var emailSuggestionsJob: Job? = null
    private var fmsUnitSuggestionsJob: Job? = null
    private var registrationAddressSuggestionsJob: Job? = null
    private var propertyAddressSuggestionsJob: Job? = null

    private companion object {
        const val SUGGESTION_DEBOUNCE_MS = 500L
        const val EMAIL_DEBOUNCE_MS = 300L
        const val MIN_QUERY_LENGTH = 3
        const val MIN_FIO_QUERY_LENGTH = 2
    }

    /**
     * Called when the single-line fullName field changes (non-split mode).
     * Parses the full name string into individual name components.
     */
    fun onFullNameChanged(fullName: String) {
        val nameParts = fullName.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }

        reduce {
            copy(
                personalDataState = personalDataState.copy(
                    fullName = fullName,
                    lastName = nameParts.getOrNull(0) ?: "",
                    firstName = nameParts.getOrNull(1) ?: "",
                    middleName = nameParts.getOrNull(2) ?: ""
                )
            )
        }

        val parts = when (nameParts.size) {
            1 -> listOf("SURNAME")
            2 -> listOf("SURNAME", "NAME")
            else -> listOf("SURNAME", "NAME", "PATRONYMIC")
        }

        loadFioSuggestions(fullName, parts)
    }

    /**
     * Called from split-mode to sync the combined fullName string
     * without parsing it back into individual fields.
     */
    fun onFullNameSyncOnly(fullName: String) {
        reduce {
            copy(personalDataState = personalDataState.copy(fullName = fullName))
        }
    }

    fun onFirstNameChanged(firstName: String) {
        reduce {
            val current = personalDataState
            val newFullName = listOf(
                current.lastName, firstName, current.middleName
            ).filter { it.isNotBlank() }.joinToString(" ")

            copy(personalDataState = current.copy(firstName = firstName, fullName = newFullName))
        }

        if (firstName.isNotBlank()) {
            loadFioSuggestions(firstName, listOf("NAME"), activeField = FioField.FIRST_NAME)
        }
    }

    fun onLastNameChanged(lastName: String) {
        reduce {
            val current = personalDataState
            val newFullName = listOf(
                lastName, current.firstName, current.middleName
            ).filter { it.isNotBlank() }.joinToString(" ")

            copy(personalDataState = current.copy(lastName = lastName, fullName = newFullName))
        }

        if (lastName.isNotBlank()) {
            loadFioSuggestions(lastName, listOf("SURNAME"), activeField = FioField.LAST_NAME)
        }
    }

    fun onMiddleNameChanged(middleName: String) {
        reduce {
            val current = personalDataState
            val newFullName = listOf(
                current.lastName, current.firstName, middleName
            ).filter { it.isNotBlank() }.joinToString(" ")

            copy(personalDataState = current.copy(middleName = middleName, fullName = newFullName))
        }

        if (middleName.isNotBlank()) {
            loadFioSuggestions(middleName, listOf("PATRONYMIC"), activeField = FioField.MIDDLE_NAME)
        }
    }

    private enum class FioField { FULL_NAME, LAST_NAME, FIRST_NAME, MIDDLE_NAME }

    private fun loadFioSuggestions(
        query: String,
        parts: List<String>? = null,
        activeField: FioField = FioField.FULL_NAME
    ) {
        fioSuggestionsJob?.cancel()

        val trimmedQuery = query.trim()

        if (trimmedQuery.length < MIN_FIO_QUERY_LENGTH) {
            reduce {
                copy(
                    personalDataState = personalDataState.copy(
                        fioSuggestions = persistentListOf(),
                        isLoadingFioSuggestions = false,
                        isLoadingLastNameSuggestions = false,
                        isLoadingFirstNameSuggestions = false,
                        isLoadingMiddleNameSuggestions = false
                    )
                )
            }
            return
        }

        fioSuggestionsJob = scope.launch {
            reduce {
                copy(
                    personalDataState = personalDataState.copy(
                        isLoadingFioSuggestions = activeField == FioField.FULL_NAME,
                        isLoadingLastNameSuggestions = activeField == FioField.LAST_NAME,
                        isLoadingFirstNameSuggestions = activeField == FioField.FIRST_NAME,
                        isLoadingMiddleNameSuggestions = activeField == FioField.MIDDLE_NAME
                    )
                )
            }

            delay(SUGGESTION_DEBOUNCE_MS)

            getFioSuggestionsUseCase(trimmedQuery, parts = parts)
                .onSuccess { suggestions ->
                    val filtered = suggestions
                        .filter { it.fullName != trimmedQuery }
                        .map { it.toUiModel() }

                    reduce {
                        copy(
                            personalDataState = personalDataState.copy(
                                fioSuggestions = if (filtered.isEmpty()) persistentListOf() else filtered.toPersistentList(),
                                isLoadingFioSuggestions = false,
                                isLoadingLastNameSuggestions = false,
                                isLoadingFirstNameSuggestions = false,
                                isLoadingMiddleNameSuggestions = false
                            )
                        )
                    }
                }
                .onFailure {
                    reduce {
                        copy(
                            personalDataState = personalDataState.copy(
                                fioSuggestions = persistentListOf(),
                                isLoadingFioSuggestions = false,
                                isLoadingLastNameSuggestions = false,
                                isLoadingFirstNameSuggestions = false,
                                isLoadingMiddleNameSuggestions = false
                            )
                        )
                    }
                }
        }
    }

    fun onEmailChanged(email: String) {
        val error = PersonalDataValidator.validateEmail(email).toUiTextOrNull()
        reduce {
            copy(
                personalDataState = personalDataState.copy(
                    email = email,
                    emailError = error
                )
            )
        }
        if (email.isNotBlank() && email.contains("@")) {
            loadEmailSuggestions(email)
        }
    }

    private fun loadEmailSuggestions(query: String) {
        emailSuggestionsJob?.cancel()

        if (query.trim().length < 2) {
            reduce {
                copy(
                    personalDataState = personalDataState.copy(
                        emailSuggestions = persistentListOf(),
                        isLoadingEmailSuggestions = false
                    )
                )
            }
            return
        }

        emailSuggestionsJob = scope.launch {
            reduce {
                copy(personalDataState = personalDataState.copy(isLoadingEmailSuggestions = true))
            }

            delay(EMAIL_DEBOUNCE_MS)

            getEmailSuggestionsUseCase(query)
                .onSuccess { suggestions ->
                    val filtered = suggestions
                        .filter { it.email != query }
                        .map { it.toUiModel() }

                    reduce {
                        copy(
                            personalDataState = personalDataState.copy(
                                emailSuggestions = if (filtered.isEmpty()) persistentListOf() else filtered.toPersistentList(),
                                isLoadingEmailSuggestions = false
                            )
                        )
                    }
                }
                .onFailure {
                    reduce {
                        copy(
                            personalDataState = personalDataState.copy(
                                emailSuggestions = persistentListOf(),
                                isLoadingEmailSuggestions = false
                            )
                        )
                    }
                }
        }
    }

    fun onPassportIssuedByChanged(value: String) {
        reduce {
            copy(passportDataState = passportDataState.copy(issuedBy = value))
        }
        loadFmsUnitSuggestions(value)
    }

    fun onPassportDepartmentCodeChanged(value: String) {
        val error = PassportDataValidator.validateDepartmentCode(value).toUiTextOrNull()
        reduce {
            copy(
                passportDataState = passportDataState.copy(
                    departmentCode = value,
                    departmentCodeError = error
                )
            )
        }
        if (value.length >= 3) {
            loadFmsUnitSuggestionsByCode(value)
        }
    }

    fun onFmsUnitSuggestionSelected(suggestion: FmsUnitUiModel) {
        reduce {
            copy(
                passportDataState = passportDataState.copy(
                    issuedBy = suggestion.value,
                    departmentCode = suggestion.code?.replace("-", "")
                        ?: passportDataState.departmentCode,
                    fmsUnitSuggestions = persistentListOf()
                )
            )
        }
    }

    private fun loadFmsUnitSuggestions(query: String) {
        fmsUnitSuggestionsJob?.cancel()

        if (query.trim().length < 2) {
            reduce {
                copy(
                    passportDataState = passportDataState.copy(
                        fmsUnitSuggestions = persistentListOf(),
                        isLoadingFmsUnitSuggestions = false
                    )
                )
            }
            return
        }

        fmsUnitSuggestionsJob = scope.launch {
            reduce {
                copy(passportDataState = passportDataState.copy(isLoadingFmsUnitSuggestions = true))
            }

            delay(SUGGESTION_DEBOUNCE_MS)

            getFmsUnitSuggestionsUseCase(query)
                .onSuccess { suggestions ->
                    reduce {
                        copy(
                            passportDataState = passportDataState.copy(
                                fmsUnitSuggestions = suggestions.map { it.toUiModel() }
                                    .toPersistentList(),
                                isLoadingFmsUnitSuggestions = false
                            )
                        )
                    }
                }
                .onFailure {
                    reduce {
                        copy(
                            passportDataState = passportDataState.copy(
                                fmsUnitSuggestions = persistentListOf(),
                                isLoadingFmsUnitSuggestions = false
                            )
                        )
                    }
                }
        }
    }

    private fun loadFmsUnitSuggestionsByCode(code: String) {
        fmsUnitSuggestionsJob?.cancel()

        val formattedCode = if (code.length >= 3) {
            "${code.take(3)}-${code.drop(3).take(3)}"
        } else code

        fmsUnitSuggestionsJob = scope.launch {
            reduce {
                copy(passportDataState = passportDataState.copy(isLoadingFmsUnitSuggestions = true))
            }

            delay(EMAIL_DEBOUNCE_MS)

            getFmsUnitSuggestionsUseCase(formattedCode)
                .onSuccess { suggestions ->
                    val exactMatch = suggestions.find {
                        it.code?.replace("-", "") == code
                    }

                    reduce {
                        copy(
                            passportDataState = passportDataState.copy(
                                issuedBy = exactMatch?.value ?: passportDataState.issuedBy,
                                fmsUnitSuggestions = suggestions.map { it.toUiModel() }
                                    .toPersistentList(),
                                isLoadingFmsUnitSuggestions = false
                            )
                        )
                    }
                }
                .onFailure {
                    reduce {
                        copy(
                            passportDataState = passportDataState.copy(
                                fmsUnitSuggestions = persistentListOf(),
                                isLoadingFmsUnitSuggestions = false
                            )
                        )
                    }
                }
        }
    }

    fun onRegistrationAddressChanged(value: String) {
        reduce {
            copy(passportDataState = passportDataState.copy(registrationAddress = value))
        }
        loadAddressSuggestions(value)
    }

    fun onAddressSuggestionSelected(suggestion: AddressUiModel) {
        reduce {
            copy(
                passportDataState = passportDataState.copy(
                    registrationAddress = suggestion.fullAddress,
                    addressSuggestions = persistentListOf()
                )
            )
        }
    }

    fun onPropertyAddressChanged(value: String) {
        reduce {
            copy(calculatorState = calculatorState.copy(propertyAddress = value))
        }
        loadPropertyAddressSuggestions(value)
    }

    fun onPropertyAddressSuggestionSelected(suggestion: AddressUiModel) {
        reduce {
            copy(
                calculatorState = calculatorState.copy(
                    propertyAddress = suggestion.fullAddress,
                    propertyAddressSuggestions = persistentListOf()
                )
            )
        }
    }

    private fun loadAddressSuggestions(query: String) {
        registrationAddressSuggestionsJob?.cancel()

        if (query.trim().length < MIN_QUERY_LENGTH) {
            reduce {
                copy(
                    passportDataState = passportDataState.copy(
                        addressSuggestions = persistentListOf(),
                        isLoadingAddressSuggestions = false
                    )
                )
            }
            return
        }

        registrationAddressSuggestionsJob = scope.launch {
            reduce {
                copy(passportDataState = passportDataState.copy(isLoadingAddressSuggestions = true))
            }

            delay(SUGGESTION_DEBOUNCE_MS)

            getAddressSuggestionsUseCase(query)
                .onSuccess { suggestions ->
                    reduce {
                        copy(
                            passportDataState = passportDataState.copy(
                                addressSuggestions = suggestions.map { it.toUiModel() }
                                    .toPersistentList(),
                                isLoadingAddressSuggestions = false
                            )
                        )
                    }
                }
                .onFailure {
                    reduce {
                        copy(
                            passportDataState = passportDataState.copy(
                                addressSuggestions = persistentListOf(),
                                isLoadingAddressSuggestions = false
                            )
                        )
                    }
                }
        }
    }

    private fun loadPropertyAddressSuggestions(query: String) {
        propertyAddressSuggestionsJob?.cancel()

        if (query.trim().length < MIN_QUERY_LENGTH) {
            reduce {
                copy(
                    calculatorState = calculatorState.copy(
                        propertyAddressSuggestions = persistentListOf(),
                        isLoadingPropertyAddressSuggestions = false
                    )
                )
            }
            return
        }

        propertyAddressSuggestionsJob = scope.launch {
            reduce {
                copy(calculatorState = calculatorState.copy(isLoadingPropertyAddressSuggestions = true))
            }

            delay(SUGGESTION_DEBOUNCE_MS)

            getAddressSuggestionsUseCase(query)
                .onSuccess { suggestions ->
                    reduce {
                        copy(
                            calculatorState = calculatorState.copy(
                                propertyAddressSuggestions = suggestions.map { it.toUiModel() }
                                    .toPersistentList(),
                                isLoadingPropertyAddressSuggestions = false
                            )
                        )
                    }
                }
                .onFailure {
                    reduce {
                        copy(
                            calculatorState = calculatorState.copy(
                                propertyAddressSuggestions = persistentListOf(),
                                isLoadingPropertyAddressSuggestions = false
                            )
                        )
                    }
                }
        }
    }
}
