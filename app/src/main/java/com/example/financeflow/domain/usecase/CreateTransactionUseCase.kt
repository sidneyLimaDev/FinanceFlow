package com.example.financeflow.domain.usecase

import com.example.financeflow.domain.model.Transaction
import com.example.financeflow.domain.repository.TransactionRepository

class CreateTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: Transaction): Long {
        return repository.insert(transaction)
    }
}