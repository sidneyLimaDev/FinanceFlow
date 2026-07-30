package com.example.financeflow.domain.usecase

import com.example.financeflow.domain.model.Transaction
import com.example.financeflow.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

class GetTransactionsUseCase(private val repository: TransactionRepository) {
    operator fun invoke(): Flow<List<Transaction>> {
        return repository.observeAll()
    }
}