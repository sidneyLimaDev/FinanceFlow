package com.example.financeflow.domain.usecase

import com.example.financeflow.domain.model.Transaction
import com.example.financeflow.domain.repository.TransactionRepository

class DeleteTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: Transaction) {
        repository.delete(transaction)
    }
}