package com.example.cardmanager.ui.component

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.cardmanager.domain.model.CashbackRule
import com.example.cardmanager.domain.model.CreditCard
import com.example.cardmanager.domain.model.formatVND
import com.example.cardmanager.util.BillingInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailSheet(
    card: CreditCard,
    billingInfo: BillingInfo,
    rules: List<CashbackRule>,
    onDismiss: () -> Unit
) {
    val ctx     = LocalContext.current
    val start   = parseHexColor(card.gradientStart)
    val end     = parseHexColor(card.gradientEnd)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartialExpansion = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            // ── Gradient header ───────────────────────────────────────────
            Box(
                modifier = Modifier.fillMaxWidth().height(130.dp)
                    .background(Brush.linearGradient(listOf(start, end)))
                    .padding(20.dp)
            ) {
                Row(Modifier.fillMaxSize(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Column {
                        Text(card.bankName, style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("${card.cardNetwork}  ••••${card.lastFourDigits}",
                            style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(.75f))
                    }
                    if (card.logoUri.isNotBlank()) {
                        AsyncImage(
                            model = card.logoUri,
                            contentDescription = "Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(56.dp).clip(CircleShape)
                                .background(Color.White.copy(.15f))
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {

                SectionHeader("Hạn mức & sử dụng")
                InfoRow("Hạn mức tín dụng", card.creditLimit.formatVND(), ctx)
                InfoRow("Đã sử dụng", card.currentUsedAmount.formatVND(), ctx)
                InfoRow("Còn khả dụng", card.availableLimit.formatVND(), ctx)
                InfoRow("Sử dụng", "${(card.usagePercent * 100).toInt()}%", ctx)

                Spacer(Modifier.height(8.dp))
                SectionHeader("Ngày sao kê & thanh toán")
                InfoRow("Ngày sao kê", "Ngày ${card.statementDay} hàng tháng", ctx)
                InfoRow("Số ngày ân hạn", "${card.gracePeriodDays} ngày", ctx)
                InfoRow("Ngày sao kê tới", "${billingInfo.statementDate}  (còn ${billingInfo.daysUntilStatement} ngày)", ctx)
                InfoRow("Hạn thanh toán", "${billingInfo.dueDate}  (còn ${billingInfo.daysUntilDue} ngày)", ctx)

                Spacer(Modifier.height(8.dp))
                SectionHeader("Phí & điều kiện")
                InfoRow("Phí thường niên", if (card.annualFee > 0) card.annualFee.formatVND() else "Miễn phí", ctx)
                if (card.freeCondition.isNotBlank())
                    InfoRow("Điều kiện miễn phí", card.freeCondition, ctx)

                if (rules.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    SectionHeader("Quy tắc hoàn tiền (${rules.size})")
                    rules.forEach { rule -> RuleDetailRow(rule) }
                }

                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { copyCardSummary(ctx, card, billingInfo, rules) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ContentCopy, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Copy tóm tắt thẻ")
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun InfoRow(label: String, value: String, ctx: Context) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            IconButton(onClick = { copyText(ctx, value) }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.ContentCopy, "Copy",
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(.5f))
            }
        }
    }
}

@Composable
private fun RuleDetailRow(rule: CashbackRule) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text(rule.categoryName, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold)
                Text("${rule.cashbackPercent}%", style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            }
            val extras = buildList {
                if (rule.maxCashbackAmount > 0) add("Tối đa ${rule.maxCashbackAmount.formatVND()}/tháng")
                if (rule.minSpendAmount > 0) add("Tối thiểu ${rule.minSpendAmount.formatVND()}")
            }
            if (extras.isNotEmpty())
                Text(extras.joinToString("  ·  "), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (rule.mccCodes.isNotEmpty())
                Text("MCC: ${rule.mccCodes.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (rule.keywords.isNotEmpty())
                Text("Keywords: ${rule.keywords.take(6).joinToString(", ")}${if (rule.keywords.size > 6) "…" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun copyText(ctx: Context, text: String) {
    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("card_info", text))
}

private fun copyCardSummary(ctx: Context, card: CreditCard, info: BillingInfo, rules: List<CashbackRule>) {
    val sb = StringBuilder()
    sb.appendLine("=== ${card.bankName} (${card.cardNetwork} ••••${card.lastFourDigits}) ===")
    sb.appendLine("Hạn mức: ${card.creditLimit.formatVND()}")
    sb.appendLine("Đã dùng: ${card.currentUsedAmount.formatVND()} (${(card.usagePercent * 100).toInt()}%)")
    sb.appendLine("Sao kê: ngày ${card.statementDay} | Ân hạn: ${card.gracePeriodDays} ngày")
    sb.appendLine("Sao kê tới: ${info.statementDate} (còn ${info.daysUntilStatement} ngày)")
    sb.appendLine("Hạn TT: ${info.dueDate} (còn ${info.daysUntilDue} ngày)")
    if (card.annualFee > 0) sb.appendLine("Phí TN: ${card.annualFee.formatVND()}")
    if (rules.isNotEmpty()) {
        sb.appendLine("--- Hoàn tiền ---")
        rules.forEach { r ->
            sb.append("• ${r.categoryName}: ${r.cashbackPercent}%")
            if (r.maxCashbackAmount > 0) sb.append(" (tối đa ${r.maxCashbackAmount.formatVND()})")
            if (r.mccCodes.isNotEmpty()) sb.append(" [MCC: ${r.mccCodes.joinToString()}]")
            sb.appendLine()
        }
    }
    copyText(ctx, sb.toString().trimEnd())
}
