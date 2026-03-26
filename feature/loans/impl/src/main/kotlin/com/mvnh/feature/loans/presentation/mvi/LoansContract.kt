package com.mvnh.feature.loans.presentation.mvi
        
import androidx.compose.runtime.Immutable
import com.mvnh.core.ui.mvi.UiState
import com.mvnh.feature.loans.presentation.model.LoanUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

internal object LoansContract {
        
    @Immutable
    data class State(
        val loanOptions: ImmutableList<LoanUiModel> = persistentListOf()
    ) : UiState
            
    sealed interface Intent {
        data object LoadLoanOptions : Intent
    }
            
    sealed interface Effect {
        // Define your effects here
    }
}