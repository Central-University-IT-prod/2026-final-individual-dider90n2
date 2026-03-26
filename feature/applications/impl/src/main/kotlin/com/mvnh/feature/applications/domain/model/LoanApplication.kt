package com.mvnh.feature.applications.domain.model

data class LoanApplication(
    val id: String,
    val createdAt: Long,
    val lastModifiedAt: Long,
    val status: LoanApplicationStatus,
    val previousVersionId: String?,

    val loanOptionId: String,
    val loanType: String,

    val amount: String,
    val termInMonths: Int?,
    val propertyAddress: String,
    val selectedCarBrand: String,

    val firstName: String,
    val lastName: String,
    val middleName: String,
    val phoneNumber: String,
    val email: String,
    val snils: String,

    val passportSeriesNumber: String,
    val passportIssuedBy: String,
    val passportIssueDate: String,
    val passportDepartmentCode: String,
    val registrationAddress: String,

    val employerName: String,
    val employerInn: String,
    val personalInn: String,
    val monthlyIncome: String,
    val selectedCurrency: String,

    val isImported: Boolean
)

enum class LoanApplicationStatus {
    DRAFT,
    SUBMITTED,
    ARCHIVED
}
