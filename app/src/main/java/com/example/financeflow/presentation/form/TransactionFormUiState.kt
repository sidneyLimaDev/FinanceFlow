package com.example.financeflow.presentation.form

import com.example.financeflow.domain.model.TransactionType

data class TransactionFormUiState(
    val id: Long? = null,
    val description: String = "",
    val amount: String = "",
    val selectedDate: Long = System.currentTimeMillis(),
    val type: TransactionType = TransactionType.INCOME,
    val descriptionError: String? = null,
    val amountError: String? = null,
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val savedSuccessfully: Boolean = false
)