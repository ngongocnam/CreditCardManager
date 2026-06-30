package com.example.cardmanager.domain.model

data class CardRecommendation(
    val card: CreditCard,
    val rule: CashbackRule,
    val matchedKeyword: String,
    val score: Double
)

fun Long.formatVND(): String = when {
    this >= 1_000_000L -> "${this / 1_000_000}tr"
    this >= 1_000L     -> "${this / 1_000}k"
    else               -> "${this}đ"
}
