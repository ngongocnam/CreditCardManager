package com.example.cardmanager.ui.screen.cards

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.cardmanager.domain.model.CreditCard
import com.example.cardmanager.ui.component.CardDetailSheet
import com.example.cardmanager.ui.component.GradientCreditCard

@Composable
fun CardListScreen(vm: CardViewModel = hiltViewModel()) {
    val state     by vm.uiState.collectAsState()
    val editRules by vm.editingCardRules.collectAsState()

    var showAdd      by remember { mutableStateOf(false) }
    var editTarget   by remember { mutableStateOf<CreditCard?>(null) }
    var detailTarget by remember { mutableStateOf<CreditCard?>(null) }
    var spendTarget  by remember { mutableStateOf<CreditCard?>(null) }
    var payTarget    by remember { mutableStateOf<CreditCard?>(null) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAdd = true },
                icon    = { Icon(Icons.Default.Add, null) },
                text    = { Text("Thêm thẻ") }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }

            state.cards.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Chưa có thẻ nào", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium)
                    Text("Nhấn + để thêm thẻ đầu tiên",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(state.cards, key = { it.id }) { card ->
                    GradientCreditCard(
                        card         = card,
                        billingInfo  = vm.billingInfo(card),
                        onAddSpend   = { spendTarget = card },
                        onMarkPaid   = { payTarget   = card },
                        onEdit       = { editTarget  = card; vm.setEditingCard(card.id) },
                        onDelete     = { vm.deleteCard(card.id) },
                        onViewDetail = { detailTarget = card; vm.setEditingCard(card.id) }
                    )
                }
            }
        }
    }

    // ── Card detail bottom sheet ───────────────────────────────────────────
    detailTarget?.let { card ->
        CardDetailSheet(
            card        = card,
            billingInfo = vm.billingInfo(card),
            rules       = editRules,
            onDismiss   = { detailTarget = null; vm.setEditingCard(null) }
        )
    }

    // ── Add / Edit dialog ──────────────────────────────────────────────────
    if (showAdd || editTarget != null) {
        AddEditCardDialog(
            initial      = editTarget,
            rules        = if (editTarget != null) editRules else emptyList(),
            onSave       = { card -> vm.saveCard(card); showAdd = false; editTarget = null; vm.setEditingCard(null) },
            onAddRule    = { rule -> vm.addRule(rule) },
            onDeleteRule = { rule -> vm.deleteRule(rule) },
            onDismiss    = { showAdd = false; editTarget = null; vm.setEditingCard(null) }
        )
    }

    // ── Quick spend dialog ─────────────────────────────────────────────────
    spendTarget?.let { card ->
        SpendDialog(
            cardName  = card.bankName,
            onConfirm = { amount -> vm.addSpending(card.id, amount); spendTarget = null },
            onDismiss = { spendTarget = null }
        )
    }

    // ── Mark paid confirmation ─────────────────────────────────────────────
    payTarget?.let { card ->
        AlertDialog(
            onDismissRequest = { payTarget = null },
            title = { Text("Xác nhận đã thanh toán") },
            text  = { Text("Reset số tiền đã dùng của thẻ ${card.bankName} về 0?") },
            confirmButton = {
                TextButton(onClick = { vm.markAsPaid(card.id); payTarget = null }) {
                    Text("Đã thanh toán")
                }
            },
            dismissButton = { TextButton(onClick = { payTarget = null }) { Text("Huỷ") } }
        )
    }
}

@Composable
private fun SpendDialog(cardName: String, onConfirm: (Long) -> Unit, onDismiss: () -> Unit) {
    var input by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nhập chi tiêu — $cardName") },
        text  = {
            OutlinedTextField(
                value = input, onValueChange = { input = it.filter(Char::isDigit) },
                label = { Text("Số tiền (VND)") }, suffix = { Text("đ") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(input.toLongOrNull() ?: 0L) },
                enabled = input.isNotEmpty()) { Text("Xác nhận") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Huỷ") } }
    )
}
