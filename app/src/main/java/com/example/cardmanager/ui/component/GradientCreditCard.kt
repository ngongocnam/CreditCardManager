package com.example.cardmanager.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.cardmanager.domain.model.CreditCard
import com.example.cardmanager.domain.model.formatVND
import com.example.cardmanager.ui.theme.UsageDanger
import com.example.cardmanager.ui.theme.UsageSafe
import com.example.cardmanager.ui.theme.UsageWarning
import com.example.cardmanager.util.BillingInfo
import com.example.cardmanager.util.BillingUrgency
import com.example.cardmanager.util.DateCalculator

@Composable
fun GradientCreditCard(
    card: CreditCard,
    billingInfo: BillingInfo,
    onAddSpend: () -> Unit,
    onMarkPaid: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onViewDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val startColor = parseHexColor(card.gradientStart)
    val endColor   = parseHexColor(card.gradientEnd)
    val urgency    = DateCalculator.urgency(billingInfo.daysUntilStatement)

    Card(
        modifier  = modifier.fillMaxWidth().clickable(onClick = onViewDetail),
        shape     = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(startColor, endColor)))
                .padding(18.dp)
        ) {
            Column {
                // ── Bank name + logo + actions ────────────────────────────
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(card.bankName, style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("${card.cardNetwork}  ••••${card.lastFourDigits}",
                            style = MaterialTheme.typography.bodySmall, color = Color.White.copy(.7f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (card.logoUri.isNotBlank()) {
                            AsyncImage(
                                model = card.logoUri,
                                contentDescription = "Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(36.dp).clip(CircleShape)
                                    .background(Color.White.copy(.2f))
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, "Sửa thẻ", tint = Color.White.copy(.85f))
                        }
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, "Xóa thẻ", tint = Color.White.copy(.6f))
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // ── Usage labels ──────────────────────────────────────────
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("Đã dùng: ${card.currentUsedAmount.formatVND()}",
                        style = MaterialTheme.typography.bodySmall, color = Color.White.copy(.85f))
                    Text("Còn: ${card.availableLimit.formatVND()}",
                        style = MaterialTheme.typography.bodySmall, color = Color.White.copy(.85f))
                }
                Spacer(Modifier.height(4.dp))

                // ── Progress bar ──────────────────────────────────────────
                val barColor = when {
                    card.usagePercent > 0.90f -> UsageDanger
                    card.usagePercent > 0.70f -> UsageWarning
                    else                      -> UsageSafe
                }
                LinearProgressIndicator(
                    progress   = { card.usagePercent },
                    modifier   = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                    color      = barColor,
                    trackColor = Color.White.copy(.25f)
                )
                Spacer(Modifier.height(14.dp))

                // ── Billing chips + action buttons ────────────────────────
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BillingChip("Sao kê",     billingInfo.daysUntilStatement, Icons.Default.Receipt, urgency)
                        BillingChip("Hạn TT",     billingInfo.daysUntilDue, Icons.Default.Payment,
                            when {
                                billingInfo.daysUntilDue <= 1 -> BillingUrgency.CRITICAL
                                billingInfo.daysUntilDue <= 3 -> BillingUrgency.HIGH
                                billingInfo.daysUntilDue <= 7 -> BillingUrgency.MEDIUM
                                else                          -> BillingUrgency.LOW
                            })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SmallFloatingActionButton(
                            onClick = onAddSpend,
                            containerColor = Color.White.copy(.18f), contentColor = Color.White
                        ) { Icon(Icons.Default.Add, "Thêm chi tiêu", Modifier.size(20.dp)) }
                        SmallFloatingActionButton(
                            onClick = onMarkPaid,
                            containerColor = Color.White.copy(.18f), contentColor = Color.White
                        ) { Icon(Icons.Default.CheckCircle, "Đã thanh toán", Modifier.size(20.dp)) }
                    }
                }

                if (card.freeCondition.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Miễn phí: ${card.freeCondition}",
                        style = MaterialTheme.typography.labelSmall, color = Color.White.copy(.55f))
                }
            }
        }
    }
}

@Composable
private fun BillingChip(label: String, days: Int, icon: ImageVector, urgency: BillingUrgency) {
    val urgencyColor = when (urgency) {
        BillingUrgency.CRITICAL -> Color(0xFFFF5252)
        BillingUrgency.HIGH     -> Color(0xFFFFAB40)
        BillingUrgency.MEDIUM   -> Color(0xFFFFEE58)
        BillingUrgency.LOW      -> Color.White.copy(.75f)
    }
    Surface(shape = RoundedCornerShape(8.dp), color = Color.White.copy(.15f)) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(11.dp), tint = urgencyColor)
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(.65f))
                Text("$days ngày", style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold, color = urgencyColor)
            }
        }
    }
}

fun parseHexColor(hex: String): Color =
    try { Color(android.graphics.Color.parseColor(hex)) }
    catch (e: Exception) { Color(0xFF1565C0) }
