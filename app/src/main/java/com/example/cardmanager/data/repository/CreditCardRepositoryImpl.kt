package com.example.cardmanager.data.repository

import com.example.cardmanager.data.local.MockDataProvider
import com.example.cardmanager.data.local.dao.CashbackRuleDao
import com.example.cardmanager.data.local.dao.CreditCardDao
import com.example.cardmanager.data.local.entity.CashbackRuleEntity
import com.example.cardmanager.data.local.entity.CreditCardEntity
import com.example.cardmanager.di.ApplicationScope
import com.example.cardmanager.domain.model.CardRecommendation
import com.example.cardmanager.domain.model.CashbackRule
import com.example.cardmanager.domain.model.CreditCard
import com.example.cardmanager.domain.repository.CreditCardRepository
import com.example.cardmanager.util.KeywordMatcher
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CreditCardRepositoryImpl @Inject constructor(
    private val cardDao: CreditCardDao,
    private val ruleDao: CashbackRuleDao,
    @ApplicationScope private val appScope: CoroutineScope
) : CreditCardRepository {

    private val gson = Gson()

    init {
        appScope.launch {
            if (cardDao.getActiveCardCount() == 0) {
                MockDataProvider.seed(cardDao, ruleDao)
            }
        }
    }

    override fun getAllCards(): Flow<List<CreditCard>> =
        cardDao.getAllCards().map { it.map(CreditCardEntity::toDomain) }

    override suspend fun getCardById(id: Int): CreditCard? =
        cardDao.getCardById(id)?.toDomain()

    override suspend fun insertCard(card: CreditCard): Long =
        cardDao.insertCard(card.toEntity())

    override suspend fun updateCard(card: CreditCard) =
        cardDao.updateCard(card.toEntity())

    override suspend fun addSpending(cardId: Int, amount: Long) {
        val card = cardDao.getCardById(cardId) ?: return
        val newAmount = (card.currentUsedAmount + amount).coerceAtMost(card.creditLimit)
        cardDao.updateUsedAmount(cardId, newAmount)
    }

    override suspend fun resetUsedAmount(cardId: Int) =
        cardDao.resetUsedAmount(cardId)

    override suspend fun deleteCard(cardId: Int) =
        cardDao.softDeleteCard(cardId)

    override fun getRulesForCard(cardId: Int): Flow<List<CashbackRule>> =
        ruleDao.getRulesForCard(cardId).map { it.map { e -> e.toDomain(gson) } }

    override suspend fun insertRule(rule: CashbackRule) =
        ruleDao.insertRule(rule.toEntity(gson))

    override suspend fun updateRule(rule: CashbackRule) =
        ruleDao.updateRule(rule.toEntity(gson))

    override suspend fun deleteRule(rule: CashbackRule) =
        ruleDao.deleteRule(rule.toEntity(gson))

    override suspend fun getRecommendations(query: String): List<CardRecommendation> {
        val allRules = ruleDao.getAllRules()
        val cardCache = mutableMapOf<Int, CreditCard?>()
        val results = mutableListOf<CardRecommendation>()

        for (entity in allRules) {
            val card = cardCache.getOrPut(entity.cardId) {
                cardDao.getCardById(entity.cardId)?.toDomain()
            } ?: continue
            if (!card.isActive) continue

            val rule = entity.toDomain(gson)
            val match = KeywordMatcher.match(query, rule.keywords, rule.mccCodes) ?: continue

            results += CardRecommendation(
                card = card, rule = rule,
                matchedKeyword = match.first,
                score = rule.cashbackPercent * match.second
            )
        }
        return results.sortedByDescending { it.score }
    }
}

// ── Mappers ───────────────────────────────────────────────────────────────────

private fun CreditCardEntity.toDomain() = CreditCard(
    id = id, bankName = bankName, cardNetwork = cardNetwork,
    lastFourDigits = lastFourDigits, annualFee = annualFee,
    freeCondition = freeCondition, creditLimit = creditLimit,
    statementDay = statementDay, gracePeriodDays = gracePeriodDays,
    currentUsedAmount = currentUsedAmount, gradientStart = gradientStart,
    gradientEnd = gradientEnd, isActive = isActive, logoUri = logoUri
)

private fun CreditCard.toEntity() = CreditCardEntity(
    id = id, bankName = bankName, cardNetwork = cardNetwork,
    lastFourDigits = lastFourDigits, annualFee = annualFee,
    freeCondition = freeCondition, creditLimit = creditLimit,
    statementDay = statementDay, gracePeriodDays = gracePeriodDays,
    currentUsedAmount = currentUsedAmount, gradientStart = gradientStart,
    gradientEnd = gradientEnd, isActive = isActive, logoUri = logoUri
)

private fun CashbackRuleEntity.toDomain(gson: Gson): CashbackRule {
    val type = object : TypeToken<List<String>>() {}.type
    val kwList: List<String> = try { gson.fromJson(keywords, type) } catch (e: Exception) { keywords.split(",") }
    return CashbackRule(
        id = id, cardId = cardId, categoryName = categoryName,
        keywords = kwList, cashbackPercent = cashbackPercent,
        maxCashbackAmount = maxCashbackAmount, minSpendAmount = minSpendAmount,
        mccCodes = if (mccCodes.isBlank()) emptyList() else mccCodes.split(",").map { it.trim() }
    )
}

private fun CashbackRule.toEntity(gson: Gson) = CashbackRuleEntity(
    id = id, cardId = cardId, categoryName = categoryName,
    keywords = gson.toJson(keywords), cashbackPercent = cashbackPercent,
    maxCashbackAmount = maxCashbackAmount, minSpendAmount = minSpendAmount,
    mccCodes = mccCodes.joinToString(",")
)
