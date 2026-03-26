package com.mvnh.feature.loans.domain.usecase

import com.mvnh.core.storage.local.entity.LoanApplicationEntity
import com.mvnh.core.storage.repository.LoanApplicationDraftRepository
import javax.inject.Inject

class EditSubmittedApplicationUseCase @Inject constructor(
    private val repository: LoanApplicationDraftRepository
) {
    suspend operator fun invoke(submittedId: String): Result<LoanApplicationEntity> = runCatching {
        repository.startEdit(submittedId) ?: error("Submitted application $submittedId not found")
    }
}
