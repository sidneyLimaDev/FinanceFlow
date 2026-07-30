package com.example.financeflow.domain.model

data class Transaction(
    val id: Long = 0,
    val description: String,
    val amountInCents: Long,
    val date: Long,
    val type: TransactionType,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)