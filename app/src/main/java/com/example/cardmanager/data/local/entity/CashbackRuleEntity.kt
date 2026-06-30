package com.example.cardmanager.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cashback_rules",
    foreignKeys = [ForeignKey(
        entity = CreditCardEntity::class,
        parentColumns = ["id"],
        childColumns = ["cardId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("cardId")]
)
data class CashbackRuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cardId: Int,
    val categoryName: String,
    val keywords: String,           // JSON array: ["shopee","lazada","MCC 5262"]
    val cashbackPercent: Double,
    val maxCashbackAmount: Long = 0,
    val minSpendAmount: Long = 0,
    val mccCodes: String = ""       // comma-separated: "5262,5263"
)
