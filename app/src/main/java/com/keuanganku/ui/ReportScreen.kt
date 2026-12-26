package com.keuanganku.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keuanganku.data.Category
import com.keuanganku.data.CategoryType
import com.keuanganku.data.TransactionType
import com.keuanganku.domain.FinanceLogic

private val ChartPalette = listOf(
    Color(0xFF9E2A2B), // Wangsheng crimson
    Color(0xFF3A232B), // Dark plum
    Color(0xFFC89B3C), // Soft gold
    Color(0xFF12B76A), // Semantic green
    Color(0xFFD98A1C), // Warm amber
    Color(0xFF6B5359), // Muted plum-slate
    Color(0xFFD92D20), // Coral red
    Color(0xFF8C5E3C)  // Warm bronze
)

@Composable
fun ReportScreen(
    state: AppUiState,
    selectedMonth: String,
    onSelectMonth: (String) -> Unit,
    onSaveBudget: (categoryId: Long, monthlyLimit: Long, monthKey: String) -> Unit,
    onExportCsv: () -> Unit,
    onBackupJson: () -> Unit,
    onRestoreJson: () -> Unit
) {
    var reportType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var editingBudgetCategory by remember { mutableStateOf<Category?>(null) }

    val availableMonths = (listOf(state.currentMonthKey) +
        state.transactions.map { FinanceLogic.monthKeyFromTimestamp(it.timestamp) })
        .distinct()
        .sortedDescending()

    val monthTx = state.transactions.filter {
        FinanceLogic.monthKeyFromTimestamp(it.timestamp) == selectedMonth && it.type == reportType
    }
    val categoryMap = state.categories.associateBy { it.id }

    val breakdown = monthTx
        .groupBy { it.categoryId }
        .map { (catId, txs) ->
            val name = catId?.let { categoryMap[it]?.name } ?: "Lainnya"
            name to txs.sumOf { it.amount }
        }
        .sortedByDescending { it.second }

    val totalAmount = breakdown.sumOf { it.second }
    val expenseCategories = state.categories.filter { it.type == CategoryType.EXPENSE }
    val monthBudgets = state.budgets.filter { it.monthKey == selectedMonth }.associateBy { it.categoryId }

    val spentByCategory = state.transactions
        .filter { FinanceLogic.monthKeyFromTimestamp(it.timestamp) == selectedMonth && it.type == TransactionType.EXPENSE }
        .groupBy { it.categoryId }
        .mapValues { (_, list) -> list.sumOf { it.amount } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Laporan & Anggaran", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableMonths.forEach { mk ->
                    FilterChip(
                        selected = selectedMonth == mk,
                        onClick = { onSelectMonth(mk) },
                        label = { Text(mk, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppColors.Primary,
                            selectedLabelColor = Color.White,
                            containerColor = AppColors.SurfaceField
                        )
                    )
                }
            }
        }

        // Pie Chart Card
        item {
            FlatCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ChipShape)
                            .background(AppColors.SurfaceField)
                            .padding(4.dp)
                    ) {
                        listOf(TransactionType.EXPENSE, TransactionType.INCOME).forEach { type ->
                            val selected = reportType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(ChipShape)
                                    .background(if (selected) AppColors.Primary else Color.Transparent)
                                    .clickable { reportType = type }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type.label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else AppColors.TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    if (totalAmount <= 0L) {
                        Text(
                            text = "Belum ada data ${reportType.label.lowercase()} pada $selectedMonth.",
                            fontSize = 13.sp,
                            color = AppColors.TextSecondary
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Canvas(modifier = Modifier.size(120.dp)) {
                                var startAngle = -90f
                                breakdown.forEachIndexed { index, (_, value) ->
                                    val sweep = (value.toFloat() / totalAmount.toFloat()) * 360f
                                    drawArc(
                                        color = ChartPalette[index % ChartPalette.size],
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = true
                                    )
                                    startAngle += sweep
                                }
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Total: ${FinanceLogic.formatRupiah(totalAmount)}",
                                    style = TabularNumberStyle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                breakdown.forEachIndexed { index, (name, value) ->
                                    val pct = ((value.toDouble() / totalAmount.toDouble()) * 100).toInt()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(ChartPalette[index % ChartPalette.size])
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text("$name ($pct%)", fontSize = 12.sp, color = AppColors.TextPrimary)
                                        }
                                        Text(
                                            text = FinanceLogic.formatRupiah(value),
                                            style = TabularNumberStyle,
                                            fontSize = 12.sp,
                                            color = AppColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Monthly Budget per Category
        item {
            FlatCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Anggaran per Kategori ($selectedMonth)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("Ketuk kategori untuk mengatur batas bulanan.", fontSize = 12.sp, color = AppColors.TextSecondary)
                    Spacer(Modifier.height(10.dp))

                    expenseCategories.forEachIndexed { idx, cat ->
                        val limit = monthBudgets[cat.id]?.monthlyLimit ?: 0L
                        val spent = spentByCategory[cat.id] ?: 0L
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { editingBudgetCategory = cat }
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(cat.name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    text = if (limit > 0L) "${FinanceLogic.formatRupiah(spent)} / ${FinanceLogic.formatRupiah(limit)}" else "Belum diatur",
                                    style = TabularNumberStyle,
                                    fontSize = 12.sp,
                                    color = if (limit > 0L) AppColors.TextPrimary else AppColors.Primary
                                )
                            }
                            if (limit > 0L) {
                                Spacer(Modifier.height(6.dp))
                                val ratio = (spent.toFloat() / limit.toFloat()).coerceIn(0f, 1f)
                                val barColor = when {
                                    ratio >= 0.95f -> AppColors.CriticalRed
                                    ratio >= 0.80f -> AppColors.WarningAmber
                                    else -> AppColors.Primary
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = barColor,
                                    trackColor = AppColors.SurfaceField
                                )
                            }
                        }
                        if (idx < expenseCategories.lastIndex) {
                            HorizontalDivider(color = AppColors.Border, thickness = 1.dp)
                        }
                    }
                }
            }
        }

        // Export & Backup SAF
        item {
            FlatCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HuTaoStatusBadge(mood = HuTaoMood.NOTE, size = 28.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Ekspor & Backup Lokal", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = onExportCsv,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                        shape = CardShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ekspor CSV Transaksi", color = Color.White)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onBackupJson,
                            shape = CardShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Backup JSON", fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = onRestoreJson,
                            shape = CardShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Restore JSON", fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    editingBudgetCategory?.let { cat ->
        val existingLimit = monthBudgets[cat.id]?.monthlyLimit ?: 0L
        var limitText by remember(cat.id) { mutableStateOf(if (existingLimit > 0L) existingLimit.toString() else "") }
        AlertDialog(
            onDismissRequest = { editingBudgetCategory = null },
            title = { Text("Budget: ${cat.name}") },
            text = {
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Batas Bulanan (Rp, 0 untuk hapus)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = limitText.toLongOrNull() ?: 0L
                    onSaveBudget(cat.id, value, selectedMonth)
                    editingBudgetCategory = null
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingBudgetCategory = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
