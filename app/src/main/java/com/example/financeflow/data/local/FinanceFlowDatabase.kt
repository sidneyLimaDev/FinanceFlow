package com.example.financeflow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.financeflow.data.local.dao.TransactionDao
import com.example.financeflow.data.local.entity.TransactionEntity

@Database(
    entities = [TransactionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FinanceFlowDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: FinanceFlowDatabase? = null

        fun getDatabase(context: Context): FinanceFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FinanceFlowDatabase::class.java,
                    "finance_flow.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}