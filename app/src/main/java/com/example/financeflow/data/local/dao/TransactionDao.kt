package com.example.financeflow.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.financeflow.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): TransactionEntity?

    @Query(
        """
        SELECT COALESCE(
            SUM(
                CASE
                    WHEN type = 'INCOME' THEN amountInCents
                    ELSE -amountInCents
                END
            ),
            0
        )
        FROM transactions
        """
    )
    fun observeBalanceInCents(): Flow<Long>

    @Query("SELECT COALESCE(SUM(amountInCents), 0) FROM transactions WHERE type = 'INCOME'")
    fun observeTotalIncomeInCents(): Flow<Long>

    @Query("SELECT COALESCE(SUM(amountInCents), 0) FROM transactions WHERE type = 'EXPENSE'")
    fun observeTotalExpenseInCents(): Flow<Long>
}