package com.example.financeflow.presentation.statement

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.financeflow.FinanceFlowApplication
import com.example.financeflow.R
import com.example.financeflow.databinding.FragmentStatementBinding
import com.example.financeflow.domain.model.Transaction
import com.example.financeflow.util.CurrencyFormatter
import kotlinx.coroutines.launch

class StatementFragment : Fragment() {

    private var _binding: FragmentStatementBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StatementViewModel by viewModels {
        val container = (requireActivity().application as FinanceFlowApplication).appContainer
        StatementViewModel.Factory(
            container.getTransactionsUseCase,
            container.getBalanceUseCase,
            container.deleteTransactionUseCase
        )
    }

    private val adapter by lazy {
        TransactionAdapter(
            onClick = { transaction ->
                val action = StatementFragmentDirections.actionStatementFragmentToTransactionFormFragment(transaction.id)
                findNavController().navigate(action)
            },
            onLongClick = { transaction ->
                showDeleteConfirmation(transaction)
            }
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        observeUiState()
    }

    private fun setupRecyclerView() {
        binding.rvTransactions.adapter = adapter
        binding.rvTransactions.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun setupListeners() {
        binding.viewEmptyState.btnAddFirst.setOnClickListener {
            findNavController().navigate(R.id.action_statementFragment_to_transactionFormFragment)
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submitList(state.transactions)
                    
                    binding.tvTotalBalance.text = CurrencyFormatter.format(state.totalBalance)
                    binding.tvTotalIncome.text = CurrencyFormatter.format(state.totalIncome)
                    binding.tvTotalExpense.text = CurrencyFormatter.format(state.totalExpense)

                    binding.viewEmptyState.root.visibility = if (state.transactions.isEmpty() && !state.isLoading) View.VISIBLE else View.GONE
                    binding.rvTransactions.visibility = if (state.transactions.isNotEmpty()) View.VISIBLE else View.GONE

                    state.errorMessage?.let {
                        Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                        viewModel.clearError()
                    }
                }
            }
        }
    }

    private fun showDeleteConfirmation(transaction: Transaction) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete)
            .setMessage(R.string.delete_confirmation)
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.deleteTransaction(transaction)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}