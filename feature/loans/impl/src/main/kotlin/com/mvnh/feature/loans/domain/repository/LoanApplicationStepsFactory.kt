package com.mvnh.feature.loans.domain.repository

import com.mvnh.feature.loans.domain.model.LoanApplicationStep
import com.mvnh.feature.loans.api.model.LoanType
import kotlinx.collections.immutable.ImmutableList

fun interface LoanApplicationStepsFactory {
    suspend fun getStepsByType(type: LoanType): ImmutableList<LoanApplicationStep>
}