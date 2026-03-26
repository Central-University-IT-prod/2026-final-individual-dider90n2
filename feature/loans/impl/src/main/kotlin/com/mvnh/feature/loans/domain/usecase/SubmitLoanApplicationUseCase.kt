package com.mvnh.feature.loans.domain.usecase

import com.mvnh.core.storage.local.entity.LoanApplicationEntity
import com.mvnh.core.storage.repository.LoanApplicationDraftRepository
import javax.inject.Inject

/**
 * Transitions a DRAFT → SUBMITTED.
 * The draft must already exist in the database (ensured by [SaveDraftUseCase]).
 */
class SubmitLoanApplicationUseCase @Inject constructor(
    private val repository: LoanApplicationDraftRepository
) {
    suspend operator fun invoke(draftId: String): Result<LoanApplicationEntity> = runCatching {
        repository.submit(draftId) ?: error("Draft $draftId not found")
    }
}
