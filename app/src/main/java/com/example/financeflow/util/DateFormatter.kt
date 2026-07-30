package com.example.financeflow.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val locale = Locale("pt", "BR")
    private val displayFormat = SimpleDateFormat("dd/MM/yyyy", locale)

    fun format(timestamp: Long): String {
        return displayFormat.format(Date(timestamp))
    }
}