package com.example.cardmanager.ui.screen.recommender

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.cardmanager.domain.model.CardRecommendation
import com.example.cardmanager.domain.model.formatVND
import com.example.cardmanager.ui.component.parseHexColor

private val quickChips = listOf(
    "Shopee", "Agoda", "Grab", "Ăn uống", "Bảo hiểm",
    "MCC 5262", "Lazada", "TikTok", "Điện máy", "Du lịch"
)

@Composable
fun RecommenderScreen(vm: RecommenderViewModel = hiltViewModel()) {
    val query by vm.query.collectAsState()
    val recs  by vm.recommendations.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(shadowElevation = 3.dp) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)) {
                Text("Gợi ý thẻ thông minh",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = vm::onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Shopee, Agoda, Bảo hiểm, MCC 5262…") },
                    leadingIcon  = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { vm.onQueryChange("") }) {
                                Icon(Icons.Default.Clear, "Xóa")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickChips) { chip ->
                        SuggestionChip(
                            onClick = { vm.onQueryChange(chip) },
                            label   = { Text(chip, style = MaterialTheme.typography.bodySmall) }
                        )
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (query.length >= 2 && recs.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(top = 40.dp), Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally,
                               verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.CreditCard, null,
                                modifier = Modifier.size(52.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.35f))
                            Text("Không tìm thấy gợi ý",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Thử \"Shopee\", \"Grab\", \"MCC 5812\"…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.6f))
                        }
                    }
                }
            }
            itemsIndexed(recs, key = { _, r -> "${r.card.id}_${r.rule.id}" }) { idx, rec ->
                RecommendationCard(rec = rec, rank = idx + 1)
            }
        }
    }
}

@Composable
private fun RecommendationCard(rec: CardRecommendation, rank: Int) {
    val start = parseHexColor(rec.card.gradientStart)
    val end   = parseHexColor(rec.card.gradientEnd)

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
         elevation = CardDefaults.cardElevation(6.dp)) {
        Box(modifier = Modifier.fillMaxWidth()
            .background(Brush.linearGradient(listOf(start, end))).padding(16.dp)) {
            Column {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Top) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (rank <= 3) {
                            Surface(shape = RoundedCornerShape(5.dp),
                                color = when (rank) {
                                    1 -> Color(0xFFFFD700); 2 -> Color(0xFFC0C0C0)
                                    else -> Color(0xFFCD7F32)
                                }) {
                                Text("#$rank", Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold, color = Color.Black)
                            }
                        }
                        Column {
                            Text(rec.card.bankName, style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold, color = Color.White)
                            Text("${rec.card.cardNetwork} · ${rec.rule.categoryName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(0.75f))
                        }
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(0.18f)) {
                        Text("${rec.rule.cashbackPercent}%",
                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }

                if (rec.rule.maxCashbackAmount > 0 || rec.rule.minSpendAmount > 0) {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = Color.White.copy(0.2f))
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (rec.rule.maxCashbackAmount > 0)
                            InfoPill("Tối đa ${rec.rule.maxCashbackAmount.formatVND()}/tháng")
                        if (rec.rule.minSpendAmount > 0)
                            InfoPill("Tối thiểu ${rec.rule.minSpendAmount.formatVND()}")
                    }
                }
                if (rec.matchedKeyword.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Khớp: \"${rec.matchedKeyword}\"",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(0.55f))
                }
            }
        }
    }
}

@Composable
private fun InfoPill(text: String) {
    Surface(shape = RoundedCornerShape(8.dp), color = Color.White.copy(0.15f)) {
        Text(text, Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall, color = Color.White)
    }
}
