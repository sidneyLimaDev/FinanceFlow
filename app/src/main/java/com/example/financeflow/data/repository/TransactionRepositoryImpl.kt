package com.example.financeflow.data.repository

import com.example.financeflow.data.local.dao.TransactionDao
import com.example.financeflow.data.mapper.toDomain
import com.example.financeflow.data.mapper.toEntity
import com.example.financeflow.domain.model.Transaction
import com.example.financeflow.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepositoryImpl(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override suspend fun insert(transaction: Transaction): Long {
        return transactionDao.insert(transaction.toEntity())
    }

    override suspend fun update(transaction: Transaction) {
        transactionDao.update(transaction.toEntity())
    }

    override suspend fun delete(transaction: Transaction) {
        transactionDao.delete(transaction.toEntity())
    }

    override fun observeAll(): Flow<List<Transaction>> {
        return transactionDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun findById(id: Long): Transaction? {
        return transactionDao.findById(id)?.toDomain()
    }

    override fun observeBalanceInCents(): Flow<Long> {
        return transactionDao.observeBalanceInCents()
    }

    override fun observeTotalIncomeInCents(): Flow<Long> {
        return transactionDao.observeTotalIncomeInCents()
    }

    override fun observeTotalExpenseInCents(): Flow<Long> {
        return transactionDao.observeTotalExpenseInCents()
    }
}