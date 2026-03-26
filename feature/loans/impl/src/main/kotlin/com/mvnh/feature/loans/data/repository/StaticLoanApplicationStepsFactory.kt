package com.mvnh.feature.loans.data.repository

import com.mvnh.feature.loans.domain.model.LoanApplicationStep
import com.mvnh.feature.loans.api.model.LoanType
import com.mvnh.feature.loans.domain.repository.LoanApplicationStepsFactory
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.mutate
import kotlinx.collections.immutable.persistentListOf
import javax.inject.Inject

class StaticLoanApplicationStepsFactory @Inject constructor(
    //
) : LoanApplicationStepsFactory {

    private val baseFlow = persistentListOf(
        LoanApplicationStep.PRODUCT_INFO,
        LoanApplicationStep.LOAN_PARAMS, // or limit for card
        LoanApplicationStep.PERSONAL_DATA,
        LoanApplicationStep.PASSPORT,
        LoanApplicationStep.EMPLOYMENT
    )

    override suspend fun getStepsByType(type: LoanType): ImmutableList<LoanApplicationStep> =
        baseFlow.mutate { list ->
            // previously, there was a conditional step for ASSET_INFO based on the loan type.
            // however, this step was merged with LOAN_PARAMS, so now we simply add the SUMMARY step for all loan types.
            list.add(LoanApplicationStep.SUMMARY)
        }
}