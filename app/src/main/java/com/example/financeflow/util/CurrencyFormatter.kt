package com.example.financeflow.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val locale = Locale("pt", "BR")
    private val formatter = NumberFormat.getCurrencyInstance(locale)

    fun format(amountInCents: Long): String {
        return formatter.format(amountInCents / 100.0)
    }

    fun parseToCents(amount: String): Long {
        val cleanString = amount.replace("[R$\\s.,]".toRegex(), "")
        return if (cleanString.isEmpty()) 0L else cleanString.toLong()
    }
}