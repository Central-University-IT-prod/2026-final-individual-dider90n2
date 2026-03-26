package com.mvnh.feature.loans.presentation.mvi

import androidx.compose.runtime.Stable
import androidx.lifecycle.viewModelScope
import com.mvnh.core.ui.mvi.PatternViewModel
import com.mvnh.feature.loans.domain.repository.LoanOptionsProvider
import com.mvnh.feature.loans.presentation.model.toUiModel
import com.mvnh.feature.loans.presentation.mvi.LoansContract.Effect
import com.mvnh.feature.loans.presentation.mvi.LoansContract.Intent
import com.mvnh.feature.loans.presentation.mvi.LoansContract.State
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
@HiltViewModel
internal class LoansViewModel @Inject constructor(
    private val loanOptionsProvider: LoanOptionsProvider,
) : PatternViewModel<State, Intent, Effect>(
    initialState = State()
) {
    override suspend fun onIntent(intent: Intent) {
        when (intent) {
            is Intent.LoadLoanOptions -> loadLoanOptions()
        }
    }

    init {
        loadLoanOptions()
    }

    private fun loadLoanOptions() {
        viewModelScope.launch {
            runCatching {
                loanOptionsProvider.getLoanOptions()
            }.onSuccess { loanOptions ->
                val loanUiModels = loanOptions
                    .map { it.toUiModel() }
                    .toImmutableList()
                reduce { copy(loanOptions = loanUiModels) }
            }
        }
    }
}