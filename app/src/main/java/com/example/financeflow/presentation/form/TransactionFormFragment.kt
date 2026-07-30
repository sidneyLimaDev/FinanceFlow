package com.example.financeflow.presentation.form

import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.financeflow.FinanceFlowApplication
import com.example.financeflow.R
import com.example.financeflow.databinding.BottomSheetDeleteConfirmationBinding
import com.example.financeflow.databinding.BottomSheetSuccessBinding
import com.example.financeflow.databinding.FragmentTransactionFormBinding
import com.example.financeflow.domain.model.TransactionType
import com.example.financeflow.util.DateFormatter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class TransactionFormFragment : Fragment() {

    private var _binding: FragmentTransactionFormBinding? = null
    private val binding get() = _binding!!

    private val args: TransactionFormFragmentArgs by navArgs()

    private val viewModel: TransactionFormViewModel by viewModels {
        val container = (requireActivity().application as FinanceFlowApplication).appContainer
        TransactionFormViewModel.Factory(
            container.createTransactionUseCase,
            container.updateTransactionUseCase,
            container.deleteTransactionUseCase,
            container.getTransactionByIdUseCase
        )
    }

    private var isUpdatingAmount = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTransactionFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeUiState()
        viewModel.loadTransaction(args.transactionId)
    }

    private fun setupListeners() {
        binding.etDescription.doAfterTextChanged {
            viewModel.onDescriptionChanged(it.toString())
        }

        setupAmountWatcher()

        binding.cvDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnIncome.setOnClickListener {
            viewModel.onTypeChanged(TransactionType.INCOME)
        }

        binding.btnExpense.setOnClickListener {
            viewModel.onTypeChanged(TransactionType.EXPENSE)
        }

        binding.btnSave.setOnClickListener {
            viewModel.save()
        }

        binding.btnDelete.setOnClickListener {
            showDeleteBottomSheet()
        }

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupAmountWatcher() {
        binding.etAmount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (isUpdatingAmount) return

                isUpdatingAmount = true
                val cleanString = s.toString().replace("[R$\\s.,]".toRegex(), "")
                val parsed = cleanString.toDoubleOrNull() ?: 0.0
                val locale = Locale("pt", "BR")
                val formatted = NumberFormat.getCurrencyInstance(locale).apply {
                    minimumFractionDigits = 2
                    maximumFractionDigits = 2
                }.format(parsed / 100.0).replace("R$", "").trim()

                binding.etAmount.setText(formatted)
                binding.etAmount.setSelection(formatted.length)
                viewModel.onAmountChanged(formatted)
                isUpdatingAmount = false
            }
        })
    }

    private fun showDatePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.date)
            .setSelection(viewModel.uiState.value.selectedDate)
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            viewModel.onDateChanged(selection)
        }

        datePicker.show(parentFragmentManager, "date_picker")
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (state.descriptionError != null) {
                        binding.tvDescriptionError.visibility = View.VISIBLE
                        binding.tvDescriptionError.text = state.descriptionError
                    } else {
                        binding.tvDescriptionError.visibility = View.GONE
                    }
                    
                    if (state.amountError != null) {
                        binding.tvAmountError.visibility = View.VISIBLE
                        binding.tvAmountError.text = state.amountError
                    } else {
                        binding.tvAmountError.visibility = View.GONE
                    }
                    
                    if (binding.etDescription.text.toString() != state.description) {
                        binding.etDescription.setText(state.description)
                    }

                    val currentDisplayAmount = binding.etAmount.text.toString()
                    if (currentDisplayAmount != state.amount && !binding.etAmount.isFocused) {
                        isUpdatingAmount = true
                        binding.etAmount.setText(state.amount)
                        isUpdatingAmount = false
                    }

                    binding.tvDate.text = DateFormatter.format(state.selectedDate)
                    
                    updateTypeSelection(state.type)

                    binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    binding.btnSave.isEnabled = !state.isLoading

                    if (state.isEditMode) {
                        binding.tvToolbarTitle.text = getString(R.string.edit_transaction)
                        binding.tvToolbarSubtitle.text = getString(R.string.edit_transaction_subtitle)
                        binding.btnSave.text = getString(R.string.save_changes)
                        binding.btnDelete.visibility = View.VISIBLE
                    } else {
                        binding.tvToolbarTitle.text = getString(R.string.new_transaction)
                        binding.tvToolbarSubtitle.text = getString(R.string.new_transaction_subtitle)
                        binding.btnSave.text = getString(R.string.save)
                        binding.btnDelete.visibility = View.GONE
                    }

                    if (state.savedSuccessfully) {
                        viewModel.resetSavedFlag()
                        showSuccessBottomSheet(state.isEditMode)
                    }
                }
            }
        }
    }

    private fun updateTypeSelection(type: TransactionType) {
        val context = requireContext()
        val incomeColor = ContextCompat.getColor(context, R.color.secondary)
        val expenseColor = ContextCompat.getColor(context, R.color.error)
        val outlineColor = ContextCompat.getColor(context, R.color.outlineVariant)
        val onSurfaceVariantColor = ContextCompat.getColor(context, R.color.onSurfaceVariant)
        val whiteColor = ContextCompat.getColor(context, R.color.white)

        if (type == TransactionType.INCOME) {
            binding.btnIncome.setStrokeColor(ColorStateList.valueOf(incomeColor))
            binding.btnIncome.setCardBackgroundColor(ColorStateList.valueOf(whiteColor))
            binding.tvIncomeLabel.setTextColor(incomeColor)
            binding.ivIncomeCircle.imageTintList = ColorStateList.valueOf(incomeColor)
            binding.ivIncomeCircle.setImageResource(R.drawable.ic_check_circle)

            binding.btnExpense.setStrokeColor(ColorStateList.valueOf(outlineColor))
            binding.btnExpense.setCardBackgroundColor(ColorStateList.valueOf(whiteColor))
            binding.tvExpenseLabel.setTextColor(onSurfaceVariantColor)
            binding.ivExpenseCircle.imageTintList = ColorStateList.valueOf(onSurfaceVariantColor)
            binding.ivExpenseCircle.setImageResource(R.drawable.ic_remove_circle)
        } else {
            binding.btnExpense.setStrokeColor(ColorStateList.valueOf(expenseColor))
            binding.btnExpense.setCardBackgroundColor(ColorStateList.valueOf(whiteColor))
            binding.tvExpenseLabel.setTextColor(expenseColor)
            binding.ivExpenseCircle.imageTintList = ColorStateList.valueOf(expenseColor)
            binding.ivExpenseCircle.setImageResource(R.drawable.ic_check_circle)

            binding.btnIncome.setStrokeColor(ColorStateList.valueOf(outlineColor))
            binding.btnIncome.setCardBackgroundColor(ColorStateList.valueOf(whiteColor))
            binding.tvIncomeLabel.setTextColor(onSurfaceVariantColor)
            binding.ivIncomeCircle.imageTintList = ColorStateList.valueOf(onSurfaceVariantColor)
            binding.ivIncomeCircle.setImageResource(R.drawable.ic_add_circle)
        }
    }

    private fun showSuccessBottomSheet(isEditMode: Boolean) {
        val dialog = BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme)
        val bottomSheetBinding = BottomSheetSuccessBinding.inflate(layoutInflater)
        dialog.setContentView(bottomSheetBinding.root)

        if (isEditMode) {
            bottomSheetBinding.tvSuccessMessage.text = getString(R.string.success_edit_message)
        } else {
            bottomSheetBinding.tvSuccessMessage.text = getString(R.string.success_message)
        }

        bottomSheetBinding.btnSuccessOk.setOnClickListener {
            dialog.dismiss()
            if (isEditMode) {
                findNavController().popBackStack()
            } else {
                clearForm()
            }
        }

        dialog.setOnDismissListener {
            if (isEditMode) {
                findNavController().popBackStack()
            } else {
                clearForm()
            }
        }

        dialog.show()
    }

    private fun showDeleteBottomSheet() {
        val dialog = BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme)
        val bottomSheetBinding = BottomSheetDeleteConfirmationBinding.inflate(layoutInflater)
        dialog.setContentView(bottomSheetBinding.root)

        val description = binding.etDescription.text.toString()
        bottomSheetBinding.tvDeleteMessage.text = getString(R.string.delete_message_format, description)

        bottomSheetBinding.btnConfirmDelete.setOnClickListener {
            viewModel.deleteCurrent()
            dialog.dismiss()
            findNavController().popBackStack()
        }

        bottomSheetBinding.btnCancelDelete.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun clearForm() {
        viewModel.reset()
        binding.etAmount.setText("")
        binding.etDescription.setText("")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}