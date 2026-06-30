package com.example.cardmanager.domain.model

data class CashbackRule(
    val id: Int = 0,
    val cardId: Int,
    val categoryName: String,
    val keywords: List<String>,
    val cashbackPercent: Double,
    val maxCashbackAmount: Long = 0,
    val minSpendAmount: Long = 0,
    val mccCodes: List<String> = emptyList()
)
