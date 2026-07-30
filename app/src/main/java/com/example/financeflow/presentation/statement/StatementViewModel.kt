package com.example.financeflow.presentation.statement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.financeflow.domain.model.Transaction
import com.example.financeflow.domain.usecase.DeleteTransactionUseCase
import com.example.financeflow.domain.usecase.GetBalanceUseCase
import com.example.financeflow.domain.usecase.GetTransactionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StatementViewModel(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val getBalanceUseCase: GetBalanceUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatementUiState())
    val uiState: StateFlow<StatementUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            combine(
                getTransactionsUseCase(),
                getBalanceUseCase.observeBalance(),
                getBalanceUseCase.observeTotalIncome(),
                getBalanceUseCase.observeTotalExpense()
            ) { transactions, balance, income, expense ->
                StatementUiState(
                    transactions = transactions,
                    totalBalance = balance,
                    totalIncome = income,
                    totalExpense = expense,
                    isLoading = false
                )
            }.collectLatest { newState ->
                _uiState.value = newState
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            try {
                deleteTransactionUseCase(transaction)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Não foi possível excluir o lançamento") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    class Factory(
        private val getTransactionsUseCase: GetTransactionsUseCase,
        private val getBalanceUseCase: GetBalanceUseCase,
        private val deleteTransactionUseCase: DeleteTransactionUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatementViewModel(
                getTransactionsUseCase,
                getBalanceUseCase,
                deleteTransactionUseCase
            ) as T
        }
    }
}