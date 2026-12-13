package com.example.expensegunchinpr5

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ExpenseAdapter(
    private val items: MutableList<Expense>,
    private val listener: OnItemClick
) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    interface OnItemClick {
        fun onClick(e: Expense)
        fun onLongClick(e: Expense)
    }

    class ExpenseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvComment: TextView = view.findViewById(R.id.tvComment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val e = items[position]
        holder.tvCategory.text = e.category
        holder.tvAmount.text = holder.itemView.context
            .getString(R.string.amount_format, e.amount)
        holder.tvDate.text = e.date
        holder.tvComment.text = e.comment ?: ""
        holder.tvComment.visibility = if (e.comment.isNullOrEmpty()) View.GONE else View.VISIBLE

        holder.itemView.setOnClickListener { listener.onClick(e) }
        holder.itemView.setOnLongClickListener {
            listener.onLongClick(e)
            true
        }
    }

    override fun getItemCount(): Int = items.size
}