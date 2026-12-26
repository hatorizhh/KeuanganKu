package com.keuanganku.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keuanganku.data.AccountType
import com.keuanganku.data.CategoryType
import com.keuanganku.data.TransactionType
import com.keuanganku.domain.FinanceLogic
import java.time.LocalDate

@Composable
fun AddTransactionScreen(
    state: AppUiState,
    onSaveIncome: (amount: Long, toAccountId: Long, categoryId: Long?, note: String, savingsPct: Int, savingsAccountId: Long?) -> Unit,
    onSaveExpense: (amount: Long, fromAccountId: Long, categoryId: Long?, note: String) -> Unit,
    onSaveTransfer: (amount: Long, fromAccountId: Long, toAccountId: Long, note: String) -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    val accounts = state.accountsWithBalance.map { it.account }
    val savingsAccount = accounts.firstOrNull { it.type == AccountType.SAVINGS }

    var fromAccountId by remember { mutableStateOf<Long?>(null) }
    var toAccountId by remember { mutableStateOf<Long?>(null) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }

    var autoSavingsEnabled by remember { mutableStateOf(true) }
    var savingsPct by remember { mutableIntStateOf(state.settings.defaultSavingsPct) }

    LaunchedEffect(accounts, selectedType) {
        if (fromAccountId == null && accounts.isNotEmpty()) {
            fromAccountId = accounts.first().id
        }
        if (toAccountId == null && accounts.isNotEmpty()) {
            toAccountId = if (selectedType == TransactionType.TRANSFER && accounts.size > 1) accounts[1].id else accounts.first().id
        }
    }

    val activeCategories = when (selectedType) {
        TransactionType.INCOME -> state.categories.filter { it.type == CategoryType.INCOME }
        TransactionType.EXPENSE -> state.categories.filter { it.type == CategoryType.EXPENSE }
        TransactionType.TRANSFER -> emptyList()
    }

    LaunchedEffect(selectedType, activeCategories) {
        if (selectedCategoryId == null || activeCategories.none { it.id == selectedCategoryId }) {
            selectedCategoryId = activeCategories.firstOrNull()?.id
        }
    }

    val amountVal = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Catat Transaksi", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
        Spacer(Modifier.height(12.dp))

        // Segmented Control (Pemasukan | Pengeluaran | Transfer)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ChipShape)
                .background(AppColors.SurfaceField)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TransactionType.entries.forEach { type ->
                val selected = selectedType == type
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(ChipShape)
                        .background(if (selected) AppColors.Primary else Color.Transparent)
                        .clickable { selectedType = type }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = type.label,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) Color.White else AppColors.TextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Large Nominal Input (DESIGN.md: kotak nominal besar #F2F4F7)
        Surface(
            shape = CardShape,
            color = AppColors.SurfaceField,
            border = HairlineBorder,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Nominal (Rp)", fontSize = 12.sp, color = AppColors.TextSecondary)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input -> amountText = input.filter { it.isDigit() } },
                    placeholder = { Text("0", style = TabularNumberStyle, fontSize = 24.sp) },
                    textStyle = TabularNumberStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (amountVal > 0L) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = FinanceLogic.formatRupiah(amountVal),
                        style = TabularNumberStyle,
                        fontSize = 13.sp,
                        color = AppColors.Primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Wallet Selectors
        if (selectedType == TransactionType.EXPENSE || selectedType == TransactionType.TRANSFER) {
            Text("Dari Dompet", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                accounts.forEach { acc ->
                    FilterChip(
                        selected = fromAccountId == acc.id,
                        onClick = { fromAccountId = acc.id },
                        label = { Text(acc.name, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppColors.Primary,
                            selectedLabelColor = Color.White,
                            containerColor = AppColors.SurfaceField
                        )
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (selectedType == TransactionType.INCOME || selectedType == TransactionType.TRANSFER) {
            Text(
                text = if (selectedType == TransactionType.INCOME) "Masuk ke Dompet" else "Ke Dompet",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                accounts.forEach { acc ->
                    FilterChip(
                        selected = toAccountId == acc.id,
                        onClick = { toAccountId = acc.id },
                        label = { Text(acc.name, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppColors.Primary,
                            selectedLabelColor = Color.White,
                            containerColor = AppColors.SurfaceField
                        )
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        // Category Chips (Income / Expense only)
        if (selectedType != TransactionType.TRANSFER) {
            Text("Kategori", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activeCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { selectedCategoryId = cat.id },
                        label = { Text(cat.name, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AppColors.Primary,
                            selectedLabelColor = Color.White,
                            containerColor = AppColors.SurfaceField
                        )
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        // Auto-Savings Deduction for Income (opt-out / editable + Local Recommendation + Copy Prompt)
        if (selectedType == TransactionType.INCOME && savingsAccount != null && toAccountId != savingsAccount.id) {
            FlatCard(containerColor = AppColors.SurfaceField) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HuTaoStatusBadge(
                            mood = if (autoSavingsEnabled) HuTaoMood.WINK else HuTaoMood.HEART,
                            size = 28.dp,
                            contentDescription = if (autoSavingsEnabled) "Potong tabungan aktif" else "Opt-out tabungan dikonfirmasi"
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Potong ke Tabungan ($savingsPct%)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            val cut = if (autoSavingsEnabled) FinanceLogic.computeSavingsAmount(amountVal, savingsPct) else 0L
                            Text(
                                text = "Otomatis sisihkan ${FinanceLogic.formatRupiah(cut)} ke ${savingsAccount.name}",
                                style = TabularNumberStyle,
                                fontSize = 12.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                        Switch(checked = autoSavingsEnabled, onCheckedChange = { autoSavingsEnabled = it })
                    }

                    if (autoSavingsEnabled) {
                        Slider(
                            value = savingsPct.toFloat(),
                            onValueChange = { savingsPct = it.toInt() },
                            valueRange = 0f..50f,
                            colors = SliderDefaults.colors(
                                thumbColor = AppColors.Primary,
                                activeTrackColor = AppColors.Primary
                            )
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    savingsPct = FinanceLogic.recommendSavingsPct(
                                        monthlyBudgetTotal = state.monthlyBudgetTotal,
                                        monthlyIncomeTotal = state.monthlyIncome + amountVal,
                                        currentSpent = state.monthlyExpense
                                    )
                                    Toast.makeText(context, "Rekomendasi lokal: $savingsPct%", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Rekomendasi Lokal", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val days = (state.settings.nextIncomeDate - LocalDate.now().toEpochDay()).coerceAtLeast(0L)
                                    val prompt = FinanceLogic.buildAiPrompt(
                                        incomeAmount = amountVal,
                                        monthlyBudgetTotal = state.monthlyBudgetTotal,
                                        monthlyIncomeTotal = state.monthlyIncome,
                                        currentSpent = state.monthlyExpense,
                                        daysToNextIncome = days
                                    )
                                    clipboard.setText(AnnotatedString(prompt))
                                    Toast.makeText(context, "Prompt disalin ke clipboard", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Copy Prompt", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Note
        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = { Text("Catatan (opsional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = {
                if (amountVal <= 0L) {
                    Toast.makeText(context, "Masukkan nominal lebih dari 0", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                when (selectedType) {
                    TransactionType.INCOME -> {
                        val target = toAccountId ?: return@Button
                        val pct = if (autoSavingsEnabled) savingsPct else 0
                        onSaveIncome(amountVal, target, selectedCategoryId, noteText, pct, savingsAccount?.id)
                    }
                    TransactionType.EXPENSE -> {
                        val source = fromAccountId ?: return@Button
                        onSaveExpense(amountVal, source, selectedCategoryId, noteText)
                    }
                    TransactionType.TRANSFER -> {
                        val source = fromAccountId ?: return@Button
                        val target = toAccountId ?: return@Button
                        if (source == target) {
                            Toast.makeText(context, "Dompet asal dan tujuan harus berbeda", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        onSaveTransfer(amountVal, source, target, noteText)
                    }
                }
                amountText = ""
                noteText = ""
                Toast.makeText(context, "Transaksi tersimpan", Toast.LENGTH_SHORT).show()
                onSaved()
            },
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
            shape = CardShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Simpan Transaksi", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }
    }
}
