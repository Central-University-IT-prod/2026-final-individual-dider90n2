package com.mvnh.feature.loans.domain.repository

import com.mvnh.feature.loans.domain.model.LoanOption
import kotlinx.collections.immutable.PersistentList

interface LoanOptionsProvider {
    suspend fun getLoanOptions(): PersistentList<LoanOption>
    suspend fun getLoanOptionById(id: String): LoanOption?
    suspend fun getLoanOptionByType(type: String): LoanOption?
}