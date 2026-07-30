package com.example.financeflow.data.mapper

import com.example.financeflow.data.local.entity.TransactionEntity
import com.example.financeflow.domain.model.Transaction
import com.example.financeflow.domain.model.TransactionType

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        description = description,
        amountInCents = amountInCents,
        date = date,
        type = TransactionType.valueOf(type),
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = id,
        description = description,
        amountInCents = amountInCents,
        date = date,
        type = type.name,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}