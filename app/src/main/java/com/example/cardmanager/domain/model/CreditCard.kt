package com.example.cardmanager.domain.model

data class CreditCard(
    val id: Int = 0,
    val bankName: String,
    val cardNetwork: String,
    val lastFourDigits: String = "****",
    val annualFee: Long = 0,
    val freeCondition: String = "",
    val creditLimit: Long,
    val statementDay: Int,
    val gracePeriodDays: Int = 45,
    val currentUsedAmount: Long = 0,
    val gradientStart: String = "#1565C0",
    val gradientEnd: String = "#0D47A1",
    val isActive: Boolean = true,
    val logoUri: String = ""
) {
    val availableLimit: Long get() = (creditLimit - currentUsedAmount).coerceAtLeast(0)
    val usagePercent: Float  get() = if (creditLimit > 0) currentUsedAmount.toFloat() / creditLimit.toFloat() else 0f
}
