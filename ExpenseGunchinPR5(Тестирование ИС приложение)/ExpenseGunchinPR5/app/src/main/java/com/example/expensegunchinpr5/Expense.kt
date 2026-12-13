package com.example.expensegunchinpr5

data class Expense(
    val id: Long = 0,
    val category: String,
    val amount: Double,
    val date: String,
    val comment: String?
)