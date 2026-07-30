package com.example.financeflow.di

import android.content.Context
import com.example.financeflow.data.local.FinanceFlowDatabase
import com.example.financeflow.data.repository.TransactionRepositoryImpl
import com.example.financeflow.domain.repository.TransactionRepository
import com.example.financeflow.domain.usecase.*

class AppContainer(private val context: Context) {

    private val transactionDao by lazy {
        FinanceFlowDatabase.getDatabase(context).transactionDao()
    }

    private val transactionRepository: TransactionRepository by lazy {
        TransactionRepositoryImpl(transactionDao)
    }

    val createTransactionUseCase by lazy { CreateTransactionUseCase(transactionRepository) }
    val deleteTransactionUseCase by lazy { DeleteTransactionUseCase(transactionRepository) }
    val getBalanceUseCase by lazy { GetBalanceUseCase(transactionRepository) }
    val getTransactionByIdUseCase by lazy { GetTransactionByIdUseCase(transactionRepository) }
    val getTransactionsUseCase by lazy { GetTransactionsUseCase(transactionRepository) }
    val updateTransactionUseCase by lazy { UpdateTransactionUseCase(transactionRepository) }
}