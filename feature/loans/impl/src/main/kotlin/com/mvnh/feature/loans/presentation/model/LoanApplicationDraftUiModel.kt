package com.mvnh.feature.loans.presentation.model

import androidx.compose.runtime.Immutable
import com.mvnh.core.storage.local.entity.LoanApplicationEntity

@Immutable
data class LoanApplicationDraftUiModel(
    val id: String,
    val lastModifiedAt: Long,
    val loanOptionId: String,
    val loanType: String,

    // Calculator
    val amount: String,
    val termInMonths: Int?,
    val propertyAddress: String,
    val selectedCarBrand: String,

    // Personal
    val firstName: String,
    val lastName: String,
    val middleName: String,
    val phoneNumber: String,
    val email: String,
    val snils: String,

    // Passport
    val passportSeriesNumber: String,
    val passportIssuedBy: String,
    val passportIssueDate: String,
    val passportDepartmentCode: String,
    val registrationAddress: String,

    // Employment
    val employerName: String,
    val employerInn: String,
    val personalInn: String,
    val monthlyIncome: String,
    val selectedCurrency: String,
    val isImported: Boolean
)

fun LoanApplicationEntity.toDraftUiModel() = LoanApplicationDraftUiModel(
    id = id,
    lastModifiedAt = lastModifiedAt,
    loanOptionId = loanOptionId,
    loanType = loanType,
    amount = amount,
    termInMonths = termInMonths,
    propertyAddress = propertyAddress,
    selectedCarBrand = selectedCarBrand,
    firstName = firstName,
    lastName = lastName,
    middleName = middleName,
    phoneNumber = phoneNumber,
    email = email,
    snils = snils,
    passportSeriesNumber = passportSeriesNumber,
    passportIssuedBy = passportIssuedBy,
    passportIssueDate = passportIssueDate,
    passportDepartmentCode = passportDepartmentCode,
    registrationAddress = registrationAddress,
    employerName = employerName,
    employerInn = employerInn,
    personalInn = personalInn,
    monthlyIncome = monthlyIncome,
    selectedCurrency = selectedCurrency,
    isImported = isImported
)
