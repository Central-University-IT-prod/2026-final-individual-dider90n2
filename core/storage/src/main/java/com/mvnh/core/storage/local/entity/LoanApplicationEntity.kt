package com.mvnh.core.storage.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class ApplicationStatus {
    DRAFT,
    SUBMITTED,
    ARCHIVED
}

@Entity(tableName = "loan_application_drafts")
data class LoanApplicationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastModifiedAt: Long = System.currentTimeMillis(),

    val status: ApplicationStatus = ApplicationStatus.DRAFT,

    val previousVersionId: String? = null,

    val loanOptionId: String = "",
    val loanType: String = "",

    val amount: String = "",
    val termInMonths: Int? = null,
    val propertyAddress: String = "",
    val selectedCarBrand: String = "",

    val firstName: String = "",
    val lastName: String = "",
    val middleName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val snils: String = "",

    val passportSeriesNumber: String = "",
    val passportIssuedBy: String = "",
    val passportIssueDate: String = "",
    val passportDepartmentCode: String = "",
    val registrationAddress: String = "",

    val employerName: String = "",
    val employerInn: String = "",
    val personalInn: String = "",
    val monthlyIncome: String = "",
    val selectedCurrency: String = "RUB",

    val isImported: Boolean = false
)