package com.example.financeflow

import com.example.financeflow.domain.model.Transaction
import com.example.financeflow.domain.model.TransactionType
import com.example.financeflow.util.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class FinanceFlowUnitTest {

    @Test
    fun `calculate balance correctly`() {
        val income = 100000L // R$ 1000,00
        val expense = 25000L // R$ 250,00
        val balance = income - expense
        assertEquals(75000L, balance)
    }

    @Test
    fun `parse currency string to cents`() {
        assertEquals(100000L, CurrencyFormatter.parseToCents("1000,00"))
        assertEquals(4990L, CurrencyFormatter.parseToCents("49,90"))
        assertEquals(123456L, CurrencyFormatter.parseToCents("1.234,56"))
    }

    @Test
    fun `validate transaction creation`() {
        val tx = Transaction(
            description = "Test",
            amountInCents = 1000,
            date = 123456789L,
            type = TransactionType.INCOME
        )
        assertEquals("Test", tx.description)
        assertEquals(1000L, tx.amountInCents)
        assertEquals(TransactionType.INCOME, tx.type)
    }
}