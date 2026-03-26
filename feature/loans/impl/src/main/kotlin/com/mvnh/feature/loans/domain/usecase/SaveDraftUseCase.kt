package com.mvnh.feature.loans.domain.usecase

import com.mvnh.core.storage.local.entity.ApplicationStatus
import com.mvnh.core.storage.local.entity.LoanApplicationEntity
import com.mvnh.core.storage.repository.LoanApplicationDraftRepository
import javax.inject.Inject

/**
 * Upserts a fully-constructed [LoanApplicationEntity] as a DRAFT.
 * The entity is built by the caller (ViewModel) which has access to internal contract types.
 */
class SaveDraftUseCase @Inject constructor(
    private val repository: LoanApplicationDraftRepository
) {
    suspend operator fun invoke(entity: LoanApplicationEntity) {
        require(entity.status == ApplicationStatus.DRAFT)
        repository.saveDraft(entity)
    }
}
