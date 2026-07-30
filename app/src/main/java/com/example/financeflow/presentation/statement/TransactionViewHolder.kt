package com.example.financeflow.presentation.statement

import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.financeflow.R
import com.example.financeflow.databinding.ItemTransactionBinding
import com.example.financeflow.domain.model.Transaction
import com.example.financeflow.domain.model.TransactionType
import com.example.financeflow.util.CurrencyFormatter
import com.example.financeflow.util.DateFormatter

class TransactionViewHolder(
    private val binding: ItemTransactionBinding,
    private val onClick: (Transaction) -> Unit,
    private val onLongClick: (Transaction) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(transaction: Transaction) {
        val context = binding.root.context
        binding.tvDescription.text = transaction.description
        
        val dateFormatted = DateFormatter.format(transaction.date)
        val typeLabel = if (transaction.type == TransactionType.INCOME) {
            context.getString(R.string.income)
        } else {
            context.getString(R.string.expense)
        }
        binding.tvDateType.text = context.getString(R.string.date_type_format, dateFormatted, typeLabel)
        
        val amountFormatted = CurrencyFormatter.format(transaction.amountInCents)

        if (transaction.type == TransactionType.INCOME) {
            binding.tvAmount.text = context.getString(R.string.income_format, amountFormatted)
            binding.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.secondary))
            binding.ivTypeIcon.setImageResource(R.drawable.ic_arrow_up)
            binding.ivTypeIcon.setTint(R.color.secondary)
            binding.cvIconContainer.setCardBackgroundColor(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.income_container)).withAlpha(77))
        } else {
            binding.tvAmount.text = context.getString(R.string.expense_format, amountFormatted)
            binding.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.error))
            binding.ivTypeIcon.setImageResource(R.drawable.ic_arrow_down)
            binding.ivTypeIcon.setTint(R.color.error)
            binding.cvIconContainer.setCardBackgroundColor(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.expense_container)).withAlpha(77))
        }

        binding.root.setOnClickListener { onClick(transaction) }
        binding.root.setOnLongClickListener {
            onLongClick(transaction)
            true
        }
    }

    private fun android.widget.ImageView.setTint(colorRes: Int) {
        imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, colorRes))
    }
}