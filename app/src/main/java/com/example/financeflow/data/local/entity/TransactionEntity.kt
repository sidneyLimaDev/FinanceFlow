package com.example.financeflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val description: String,
    val amountInCents: Long,
    val date: Long,
    val type: String, // INCOME or EXPENSE
    val createdAt: Long,
    val updatedAt: Long
)