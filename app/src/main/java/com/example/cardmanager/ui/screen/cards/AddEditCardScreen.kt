package com.example.cardmanager.ui.screen.cards

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.cardmanager.domain.model.CashbackRule
import com.example.cardmanager.domain.model.CreditCard
import com.example.cardmanager.domain.model.formatVND
import com.example.cardmanager.ui.component.parseHexColor
import com.example.cardmanager.ui.theme.GradientPresets
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCardDialog(
    initial: CreditCard?,
    rules: List<CashbackRule>,
    onSave: (CreditCard) -> Unit,
    onAddRule: (CashbackRule) -> Unit,
    onDeleteRule: (CashbackRule) -> Unit,
    onDismiss: () -> Unit
) {
    val ctx   = LocalContext.current
    val isEdit = initial != null

    var bankName      by remember { mutableStateOf(initial?.bankName ?: "") }
    var network       by remember { mutableStateOf(initial?.cardNetwork ?: "Visa") }
    var last4         by remember { mutableStateOf(initial?.lastFourDigits?.trimStart('*') ?: "") }
    var annualFee     by remember { mutableStateOf(initial?.annualFee?.takeIf { it > 0 }?.toString() ?: "") }
    var freeCondition by remember { mutableStateOf(initial?.freeCondition ?: "") }
    var creditLimit   by remember { mutableStateOf(initial?.creditLimit?.toString() ?: "") }
    var statDay       by remember { mutableStateOf(initial?.statementDay?.toString() ?: "25") }
    var graceDays     by remember { mutableStateOf(initial?.gracePeriodDays?.toString() ?: "45") }
    var gradientIdx   by remember { mutableStateOf(0) }
    var netExpanded   by remember { mutableStateOf(false) }
    var showAddRule   by remember { mutableStateOf(false) }
    var logoUri       by remember { mutableStateOf(initial?.logoUri ?: "") }

    val networks = listOf("Visa", "Mastercard", "JCB", "AE")
    val cardId   = initial?.id ?: 0

    val logoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { logoUri = copyLogoToInternal(ctx, it, cardId.coerceAtLeast(1)) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.92f),
            shape = MaterialTheme.shapes.large
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // ── Header ────────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isEdit) "Sửa thẻ" else "Thêm thẻ mới",
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onDismiss) { Text("Huỷ") }
                }
                HorizontalDivider()

                // ── Body ──────────────────────────────────────────────────
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionLabel("Thông tin thẻ")

                    // Logo picker
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                        Box(
                            Modifier.size(64.dp).clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                .clickable { logoLauncher.launch("image/*") },
                            Alignment.Center
                        ) {
                            if (logoUri.isNotBlank()) {
                                AsyncImage(model = logoUri, contentDescription = "Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape))
                            } else {
                                Icon(Icons.Default.Photo, "Chọn logo",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Column {
                            Text("Logo ngân hàng", style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium)
                            TextButton(onClick = { logoLauncher.launch("image/*") },
                                contentPadding = PaddingValues(0.dp)) {
                                Text("Chọn ảnh từ thư viện", style = MaterialTheme.typography.labelMedium)
                            }
                            if (logoUri.isNotBlank()) {
                                TextButton(onClick = { logoUri = "" },
                                    contentPadding = PaddingValues(0.dp)) {
                                    Text("Xóa logo", style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = bankName, onValueChange = { bankName = it },
                        label = { Text("Tên ngân hàng / thẻ *") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )

                    ExposedDropdownMenuBox(expanded = netExpanded, onExpandedChange = { netExpanded = it }) {
                        OutlinedTextField(
                            value = network, onValueChange = {}, readOnly = true,
                            label = { Text("Mạng thẻ") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(netExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = netExpanded, onDismissRequest = { netExpanded = false }) {
                            networks.forEach { n ->
                                DropdownMenuItem(text = { Text(n) }, onClick = { network = n; netExpanded = false })
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = last4,
                            onValueChange = { if (it.length <= 4) last4 = it.filter(Char::isDigit) },
                            label = { Text("4 số cuối") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f), singleLine = true
                        )
                        OutlinedTextField(
                            value = annualFee, onValueChange = { annualFee = it.filter(Char::isDigit) },
                            label = { Text("Phí TN") }, suffix = { Text("đ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f), singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = creditLimit, onValueChange = { creditLimit = it.filter(Char::isDigit) },
                        label = { Text("Hạn mức tín dụng *") }, suffix = { Text("đ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )

                    OutlinedTextField(
                        value = freeCondition, onValueChange = { freeCondition = it },
                        label = { Text("Điều kiện miễn phí thường niên") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )

                    // Billing dates
                    SectionLabel("Ngày sao kê & thanh toán")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = statDay,
                            onValueChange = { v ->
                                val n = v.filter(Char::isDigit).toIntOrNull()
                                if (v.isEmpty() || n == null || n in 1..31) statDay = v.filter(Char::isDigit)
                            },
                            label = { Text("Ngày sao kê *") }, placeholder = { Text("1–28") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f), singleLine = true
                        )
                        OutlinedTextField(
                            value = graceDays, onValueChange = { graceDays = it.filter(Char::isDigit) },
                            label = { Text("Ngày ân hạn *") }, placeholder = { Text("vd: 45") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f), singleLine = true
                        )
                    }
                    Text(
                        "Hạn TT = ngày sao kê + số ngày ân hạn",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Gradient
                    SectionLabel("Màu thẻ")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GradientPresets.take(5).forEachIndexed { idx, preset ->
                            val s = parseHexColor(preset.first)
                            val e = parseHexColor(preset.second)
                            Box(
                                Modifier.size(32.dp).clip(CircleShape)
                                    .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(s, e)))
                                    .border(
                                        if (gradientIdx == idx) 3.dp else 0.dp,
                                        Color.Black.copy(.4f), CircleShape
                                    )
                                    .clickable { gradientIdx = idx }
                            )
                        }
                    }

                    // Cashback rules
                    SectionLabel("Quy tắc hoàn tiền")

                    if (!isEdit) {
                        Text("Lưu thẻ trước, sau đó mở lại để thêm quy tắc hoàn tiền.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        if (rules.isEmpty()) {
                            Text("Chưa có quy tắc nào.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            rules.forEach { rule -> RuleRow(rule = rule, onDelete = { onDeleteRule(rule) }) }
                        }
                        OutlinedButton(onClick = { showAddRule = true }, Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Thêm quy tắc hoàn tiền")
                        }
                    }
                }

                HorizontalDivider()

                // ── Footer ────────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            val preset = GradientPresets[gradientIdx]
                            onSave(CreditCard(
                                id              = initial?.id ?: 0,
                                bankName        = bankName.trim(),
                                cardNetwork     = network,
                                lastFourDigits  = last4.padStart(4, '*').takeLast(4),
                                annualFee       = annualFee.toLongOrNull() ?: 0L,
                                freeCondition   = freeCondition.trim(),
                                creditLimit     = creditLimit.toLongOrNull() ?: 0L,
                                statementDay    = statDay.toIntOrNull()?.coerceIn(1, 28) ?: 25,
                                gracePeriodDays = graceDays.toIntOrNull() ?: 45,
                                gradientStart   = preset.first,
                                gradientEnd     = preset.second,
                                logoUri         = logoUri
                            ))
                        },
                        enabled = bankName.isNotBlank() && creditLimit.isNotBlank() && statDay.isNotBlank()
                    ) { Text(if (isEdit) "Lưu thẻ" else "Thêm thẻ") }
                }
            }
        }
    }

    if (showAddRule) {
        AddRuleDialog(
            cardId    = cardId,
            onSave    = { rule -> onAddRule(rule); showAddRule = false },
            onDismiss = { showAddRule = false }
        )
    }
}

@Composable
private fun RuleRow(rule: CashbackRule, onDelete: () -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text("${rule.categoryName}  •  ${rule.cashbackPercent}%",
                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            val detail = buildList {
                if (rule.maxCashbackAmount > 0) add("Max ${rule.maxCashbackAmount.formatVND()}")
                if (rule.minSpendAmount > 0) add("Min ${rule.minSpendAmount.formatVND()}")
                if (rule.mccCodes.isNotEmpty()) add("MCC: ${rule.mccCodes.joinToString()}")
            }.joinToString("  |  ")
            if (detail.isNotBlank())
                Text(detail, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, "Xóa", tint = MaterialTheme.colorScheme.error)
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp))
}

// ── MCC preset groups ─────────────────────────────────────────────────────────
private val MCC_PRESETS = listOf(
    "F&B"         to "5812, 5813, 5814, 5811",
    "Siêu thị"    to "5411, 5422, 5441, 5451, 5912",
    "Online"      to "5961, 5999, 7372, 7374",
    "Du lịch"     to "4722, 4112, 4511, 7011, 4131",
    "Xăng dầu"    to "5541, 5542",
    "Giải trí"    to "7832, 7841, 7922, 5735, 7993",
    "Bảo hiểm"    to "6300, 6311, 6321, 6399",
    "Điện máy"    to "5732, 5734, 5065, 5045",
    "Giáo dục"    to "8211, 8220, 8249, 8299",
    "Y tế"        to "8011, 8021, 8049, 8099, 5912"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddRuleDialog(
    cardId: Int,
    onSave: (CashbackRule) -> Unit,
    onDismiss: () -> Unit
) {
    var category  by remember { mutableStateOf("") }
    var keywords  by remember { mutableStateOf("") }
    var mccCodes  by remember { mutableStateOf("") }
    var percent   by remember { mutableStateOf("") }
    var maxAmount by remember { mutableStateOf("") }
    var minSpend  by remember { mutableStateOf("") }

    fun appendMcc(codes: String) {
        val current = mccCodes.split(",").map(String::trim).filter(String::isNotBlank).toMutableSet()
        codes.split(",").map(String::trim).filter(String::isNotBlank).forEach { current.add(it) }
        mccCodes = current.joinToString(", ")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm quy tắc hoàn tiền") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = category, onValueChange = { category = it },
                    label = { Text("Tên danh mục *") },
                    placeholder = { Text("VD: Shopee, Ăn uống") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = percent, onValueChange = { percent = it },
                        label = { Text("% hoàn *") }, suffix = { Text("%") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = maxAmount, onValueChange = { maxAmount = it.filter(Char::isDigit) },
                        label = { Text("Tối đa/tháng") }, suffix = { Text("đ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
                OutlinedTextField(
                    value = minSpend, onValueChange = { minSpend = it.filter(Char::isDigit) },
                    label = { Text("Chi tiêu tối thiểu (tuỳ chọn)") }, suffix = { Text("đ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = keywords, onValueChange = { keywords = it },
                    label = { Text("Từ khoá (cách nhau dấu phẩy)") },
                    placeholder = { Text("shopee, lazada, tiki") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 3
                )

                // MCC section
                Text("Mã MCC", style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = mccCodes, onValueChange = { mccCodes = it },
                    label = { Text("Mã MCC (cách nhau dấu phẩy)") },
                    placeholder = { Text("5812, 5813, 5814") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4
                )
                Text("Chọn nhóm MCC nhanh:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MCC_PRESETS.forEach { (name, codes) ->
                        FilterChip(
                            selected = false,
                            onClick = { appendMcc(codes) },
                            label = { Text(name, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val kwList  = keywords.split(",").map(String::trim).filter(String::isNotBlank)
                    val mccList = mccCodes.split(",").map(String::trim).filter(String::isNotBlank)
                    onSave(CashbackRule(
                        cardId            = cardId,
                        categoryName      = category.trim(),
                        keywords          = kwList,
                        cashbackPercent   = percent.toDoubleOrNull() ?: 0.0,
                        maxCashbackAmount = maxAmount.toLongOrNull() ?: 0L,
                        minSpendAmount    = minSpend.toLongOrNull() ?: 0L,
                        mccCodes          = mccList
                    ))
                },
                enabled = category.isNotBlank() && percent.isNotBlank()
            ) { Text("Thêm") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Huỷ") } }
    )
}

private fun copyLogoToInternal(ctx: Context, uri: Uri, cardId: Int): String {
    return try {
        val dir = File(ctx.filesDir, "logos").also { it.mkdirs() }
        val dest = File(dir, "logo_$cardId.jpg")
        ctx.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        }
        dest.absolutePath
    } catch (e: Exception) { "" }
}
