package com.example.financeflow.presentation.statement

import com.example.financeflow.domain.model.Transaction

data class StatementUiState(
    val transactions: List<Transaction> = emptyList(),
    val totalBalance: Long = 0,
    val totalIncome: Long = 0,
    val totalExpense: Long = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)