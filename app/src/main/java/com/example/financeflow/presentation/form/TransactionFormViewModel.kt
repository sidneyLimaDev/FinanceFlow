package com.example.financeflow.presentation.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.financeflow.domain.model.Transaction
import com.example.financeflow.domain.model.TransactionType
import com.example.financeflow.domain.usecase.CreateTransactionUseCase
import com.example.financeflow.domain.usecase.DeleteTransactionUseCase
import com.example.financeflow.domain.usecase.GetTransactionByIdUseCase
import com.example.financeflow.domain.usecase.UpdateTransactionUseCase
import com.example.financeflow.util.CurrencyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TransactionFormViewModel(
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val getTransactionByIdUseCase: GetTransactionByIdUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionFormUiState())
    val uiState: StateFlow<TransactionFormUiState> = _uiState.asStateFlow()

    fun loadTransaction(id: Long) {
        if (id == -1L) return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isEditMode = true, id = id) }
            val transaction = getTransactionByIdUseCase(id)
            transaction?.let { tx ->
                _uiState.update {
                    it.copy(
                        description = tx.description,
                        amount = (tx.amountInCents / 100.0).toString(),
                        selectedDate = tx.date,
                        type = tx.type,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(description = description, descriptionError = null) }
    }

    fun onAmountChanged(amount: String) {
        _uiState.update { it.copy(amount = amount, amountError = null) }
    }

    fun onDateChanged(date: Long) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun onTypeChanged(type: TransactionType) {
        _uiState.update { it.copy(type = type) }
    }

    fun reset() {
        _uiState.value = TransactionFormUiState()
    }

    fun resetSavedFlag() {
        _uiState.update { it.copy(savedSuccessfully = false) }
    }

    fun save() {
        val currentState = _uiState.value
        val amountInCents = CurrencyFormatter.parseToCents(currentState.amount)
        
        var hasError = false
        if (currentState.description.isBlank()) {
            _uiState.update { it.copy(descriptionError = "Informe uma descrição") }
            hasError = true
        }
        if (amountInCents <= 0) {
            _uiState.update { it.copy(amountError = "Informe um valor maior que zero") }
            hasError = true
        }

        if (hasError) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val transaction = Transaction(
                id = currentState.id ?: 0,
                description = currentState.description.trim(),
                amountInCents = amountInCents,
                date = currentState.selectedDate,
                type = currentState.type
            )

            if (currentState.isEditMode) {
                updateTransactionUseCase(transaction)
            } else {
                createTransactionUseCase(transaction)
            }
            _uiState.update { it.copy(isLoading = false, savedSuccessfully = true) }
        }
    }

    fun deleteCurrent() {
        val currentState = _uiState.value
        if (currentState.isEditMode && currentState.id != null) {
            viewModelScope.launch {
                val transaction = getTransactionByIdUseCase(currentState.id)
                transaction?.let {
                    deleteTransactionUseCase(it)
                }
            }
        }
    }

    class Factory(
        private val createTransactionUseCase: CreateTransactionUseCase,
        private val updateTransactionUseCase: UpdateTransactionUseCase,
        private val deleteTransactionUseCase: DeleteTransactionUseCase,
        private val getTransactionByIdUseCase: GetTransactionByIdUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TransactionFormViewModel(
                createTransactionUseCase,
                updateTransactionUseCase,
                deleteTransactionUseCase,
                getTransactionByIdUseCase
            ) as T
        }
    }
}