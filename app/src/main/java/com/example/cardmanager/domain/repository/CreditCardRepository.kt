package com.example.cardmanager.domain.repository

import com.example.cardmanager.domain.model.CardRecommendation
import com.example.cardmanager.domain.model.CashbackRule
import com.example.cardmanager.domain.model.CreditCard
import kotlinx.coroutines.flow.Flow

interface CreditCardRepository {
    fun getAllCards(): Flow<List<CreditCard>>
    suspend fun getCardById(id: Int): CreditCard?
    suspend fun insertCard(card: CreditCard): Long
    suspend fun updateCard(card: CreditCard)
    suspend fun addSpending(cardId: Int, amount: Long)
    suspend fun resetUsedAmount(cardId: Int)
    suspend fun deleteCard(cardId: Int)

    fun getRulesForCard(cardId: Int): Flow<List<CashbackRule>>
    suspend fun insertRule(rule: CashbackRule)
    suspend fun updateRule(rule: CashbackRule)
    suspend fun deleteRule(rule: CashbackRule)

    suspend fun getRecommendations(query: String): List<CardRecommendation>
}
