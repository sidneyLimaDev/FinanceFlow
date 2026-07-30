package com.example.financeflow.domain.repository

import com.example.financeflow.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    suspend fun insert(transaction: Transaction): Long
    suspend fun update(transaction: Transaction)
    suspend fun delete(transaction: Transaction)
    fun observeAll(): Flow<List<Transaction>>
    suspend fun findById(id: Long): Transaction?
    fun observeBalanceInCents(): Flow<Long>
    fun observeTotalIncomeInCents(): Flow<Long>
    fun observeTotalExpenseInCents(): Flow<Long>
}