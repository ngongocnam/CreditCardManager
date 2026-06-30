package com.example.cardmanager.data.local.dao

import androidx.room.*
import com.example.cardmanager.data.local.entity.CashbackRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CashbackRuleDao {

    @Query("SELECT * FROM cashback_rules WHERE cardId = :cardId")
    fun getRulesForCard(cardId: Int): Flow<List<CashbackRuleEntity>>

    @Query("SELECT * FROM cashback_rules")
    suspend fun getAllRules(): List<CashbackRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: CashbackRuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<CashbackRuleEntity>)

    @Update
    suspend fun updateRule(rule: CashbackRuleEntity)

    @Delete
    suspend fun deleteRule(rule: CashbackRuleEntity)

    @Query("DELETE FROM cashback_rules WHERE cardId = :cardId")
    suspend fun deleteRulesForCard(cardId: Int)
}
