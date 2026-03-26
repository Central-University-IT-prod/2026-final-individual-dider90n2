package com.mvnh.feature.applications.data.mapper

import com.mvnh.core.storage.local.entity.ApplicationStatus
import com.mvnh.core.storage.local.entity.LoanApplicationEntity
import com.mvnh.feature.applications.domain.model.LoanApplication
import com.mvnh.feature.applications.domain.model.LoanApplicationStatus

internal fun LoanApplicationEntity.toDomain(): LoanApplication = LoanApplication(
    id = id,
    createdAt = createdAt,
    lastModifiedAt = lastModifiedAt,
    status = status.toDomain(),
    previousVersionId = previousVersionId,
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

internal fun LoanApplication.toEntity(): LoanApplicationEntity = LoanApplicationEntity(
    id = id,
    createdAt = createdAt,
    lastModifiedAt = lastModifiedAt,
    status = status.toEntity(),
    previousVersionId = previousVersionId,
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

private fun ApplicationStatus.toDomain(): LoanApplicationStatus = when (this) {
    ApplicationStatus.DRAFT -> LoanApplicationStatus.DRAFT
    ApplicationStatus.SUBMITTED -> LoanApplicationStatus.SUBMITTED
    ApplicationStatus.ARCHIVED -> LoanApplicationStatus.ARCHIVED
}

private fun LoanApplicationStatus.toEntity(): ApplicationStatus = when (this) {
    LoanApplicationStatus.DRAFT -> ApplicationStatus.DRAFT
    LoanApplicationStatus.SUBMITTED -> ApplicationStatus.SUBMITTED
    LoanApplicationStatus.ARCHIVED -> ApplicationStatus.ARCHIVED
}
