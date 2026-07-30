package com.example.financeflow.domain.usecase

import com.example.financeflow.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

class GetBalanceUseCase(private val repository: TransactionRepository) {
    fun observeBalance(): Flow<Long> = repository.observeBalanceInCents()
    fun observeTotalIncome(): Flow<Long> = repository.observeTotalIncomeInCents()
    fun observeTotalExpense(): Flow<Long> = repository.observeTotalExpenseInCents()
}