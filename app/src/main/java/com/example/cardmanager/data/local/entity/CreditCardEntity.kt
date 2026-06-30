package com.example.cardmanager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "credit_cards")
data class CreditCardEntity(
    @PrimaryKey(autoGenerate = true)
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
    val createdAt: Long = System.currentTimeMillis(),
    val logoUri: String = ""
)
