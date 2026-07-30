package com.example.financeflow.domain.usecase

import com.example.financeflow.domain.model.Transaction
import com.example.financeflow.domain.repository.TransactionRepository

class GetTransactionByIdUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(id: Long): Transaction? {
        return repository.findById(id)
    }
}