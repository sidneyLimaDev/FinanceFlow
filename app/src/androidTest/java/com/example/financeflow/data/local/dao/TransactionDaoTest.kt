package com.example.financeflow.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.financeflow.data.local.FinanceFlowDatabase
import com.example.financeflow.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionDaoTest {

    private lateinit var db: FinanceFlowDatabase
    private lateinit var dao: TransactionDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, FinanceFlowDatabase::class.java).build()
        dao = db.transactionDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndObserveTransactions() = runBlocking {
        val tx = TransactionEntity(
            description = "Test Income",
            amountInCents = 1000,
            date = 123456789L,
            type = "INCOME",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        dao.insert(tx)
        
        val all = dao.observeAll().first()
        assertEquals(1, all.size)
        assertEquals("Test Income", all[0].description)
    }

    @Test
    fun calculateBalance() = runBlocking {
        dao.insert(TransactionEntity(description = "I", amountInCents = 1000, date = 1L, type = "INCOME", createdAt = 0L, updatedAt = 0L))
        dao.insert(TransactionEntity(description = "E", amountInCents = 250, date = 2L, type = "EXPENSE", createdAt = 0L, updatedAt = 0L))
        
        val balance = dao.observeBalanceInCents().first()
        assertEquals(750L, balance)
    }
}