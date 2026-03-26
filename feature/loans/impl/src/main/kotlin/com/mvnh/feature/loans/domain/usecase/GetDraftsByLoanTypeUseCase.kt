package com.mvnh.feature.loans.domain.usecase

import com.mvnh.core.storage.local.entity.LoanApplicationEntity
import com.mvnh.core.storage.repository.LoanApplicationDraftRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GetDraftsByLoanTypeUseCase @Inject constructor(
    private val repository: LoanApplicationDraftRepository
) {

    suspend operator fun invoke(loanType: String): Result<List<LoanApplicationEntity>> =
        runCatching {
            repository.getDraftsByLoanType(loanType).first()
        }
}