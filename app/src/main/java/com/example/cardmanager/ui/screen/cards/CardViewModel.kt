package com.example.cardmanager.ui.screen.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardmanager.domain.model.CashbackRule
import com.example.cardmanager.domain.model.CreditCard
import com.example.cardmanager.domain.repository.CreditCardRepository
import com.example.cardmanager.util.BillingInfo
import com.example.cardmanager.util.DateCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardsUiState(
    val cards: List<CreditCard> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class CardViewModel @Inject constructor(
    private val repo: CreditCardRepository
) : ViewModel() {

    val uiState: StateFlow<CardsUiState> = repo.getAllCards()
        .map  { cards -> CardsUiState(cards = cards, isLoading = false) }
        .catch { e   -> emit(CardsUiState(isLoading = false, error = e.message)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CardsUiState())

    private val _editingCardId = MutableStateFlow<Int?>(null)

    val editingCardRules: StateFlow<List<CashbackRule>> = _editingCardId
        .flatMapLatest { id ->
            if (id != null && id != 0) repo.getRulesForCard(id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setEditingCard(cardId: Int?) { _editingCardId.value = cardId }

    fun addSpending(cardId: Int, amount: Long) = viewModelScope.launch { repo.addSpending(cardId, amount) }
    fun markAsPaid(cardId: Int)                = viewModelScope.launch { repo.resetUsedAmount(cardId) }
    fun deleteCard(cardId: Int)                = viewModelScope.launch { repo.deleteCard(cardId) }

    fun saveCard(card: CreditCard) = viewModelScope.launch {
        if (card.id == 0) repo.insertCard(card) else repo.updateCard(card)
    }

    fun addRule(rule: CashbackRule) = viewModelScope.launch { repo.insertRule(rule) }
    fun deleteRule(rule: CashbackRule) = viewModelScope.launch { repo.deleteRule(rule) }

    fun billingInfo(card: CreditCard): BillingInfo =
        DateCalculator.calculate(card.statementDay, card.gracePeriodDays)
}
