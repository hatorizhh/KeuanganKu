package com.keuanganku.ui

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keuanganku.data.Account
import com.keuanganku.data.AccountType
import com.keuanganku.data.Category
import com.keuanganku.data.CategoryType
import com.keuanganku.domain.FinanceLogic
import java.time.LocalDate

@Composable
fun WalletsSettingsScreen(
    state: AppUiState,
    onAddAccount: (name: String, type: AccountType, initialBalance: Long) -> Unit,
    onDeleteAccount: (Account) -> Unit,
    onAddCategory: (name: String, type: CategoryType) -> Unit,
    onDeleteCategory: (Category) -> Unit,
    onUpdateSettings: (nextIncomeDate: Long, defaultSavingsPct: Int, warnThresholdPct: Int) -> Unit
) {
    val context = LocalContext.current
    var showAddWallet by remember { mutableStateOf(false) }
    var showAddCategory by remember { mutableStateOf(false) }

    var defaultSavingsText by remember(state.settings.defaultSavingsPct) {
        mutableStateOf(state.settings.defaultSavingsPct.toString())
    }
    var warnThresholdText by remember(state.settings.warnThresholdPct) {
        mutableStateOf(state.settings.warnThresholdPct.toString())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Dompet & Pengaturan", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
        }

        // Wallets management
        item {
            FlatCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daftar Dompet", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = { showAddWallet = true }) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah")
                        }
                    }
                    state.accountsWithBalance.forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(accountIcon(item.account.type), contentDescription = null, tint = AppColors.PrimaryBlue)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(item.account.name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = "${item.account.type.label} • Awal: ${FinanceLogic.formatRupiah(item.account.initialBalance)}",
                                        style = TabularNumberStyle,
                                        fontSize = 12.sp,
                                        color = AppColors.TextSecondary
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = FinanceLogic.formatRupiah(item.balance),
                                    style = TabularNumberStyle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (state.accountsWithBalance.size > 1) {
                                    IconButton(onClick = { onDeleteAccount(item.account) }, modifier = Modifier.size(30.dp)) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus", tint = AppColors.TextSecondary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                        if (idx < state.accountsWithBalance.lastIndex) {
                            HorizontalDivider(color = AppColors.Border, thickness = 1.dp)
                        }
                    }
                }
            }
        }

        // Settings: Next Income Date, Default Savings %, Warning Threshold %
        item {
            FlatCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pengaturan Keuangan", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)

                    val currentDate = LocalDate.ofEpochDay(state.settings.nextIncomeDate)
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    val picked = LocalDate.of(year, month + 1, dayOfMonth).toEpochDay()
                                    onUpdateSettings(picked, state.settings.defaultSavingsPct, state.settings.warnThresholdPct)
                                },
                                currentDate.year,
                                currentDate.monthValue - 1,
                                currentDate.dayOfMonth
                            ).show()
                        },
                        shape = CardShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tanggal Pemasukan Berikutnya: ${FinanceLogic.formatEpochDay(state.settings.nextIncomeDate)}")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = defaultSavingsText,
                            onValueChange = { defaultSavingsText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Tabungan Default (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = warnThresholdText,
                            onValueChange = { warnThresholdText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Ambang Peringatan (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = {
                            val sav = defaultSavingsText.toIntOrNull() ?: 20
                            val warn = warnThresholdText.toIntOrNull() ?: 80
                            onUpdateSettings(state.settings.nextIncomeDate, sav, warn)
                            Toast.makeText(context, "Pengaturan disimpan", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryBlue),
                        shape = CardShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Pengaturan", color = Color.White)
                    }
                }
            }
        }

        // Categories management
        item {
            FlatCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kategori Kustom", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = { showAddCategory = true }) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah")
                        }
                    }
                    state.categories.forEachIndexed { idx, cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(cat.name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(cat.type.label, fontSize = 11.sp, color = AppColors.TextSecondary)
                            }
                            IconButton(onClick = { onDeleteCategory(cat) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus", tint = AppColors.TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (idx < state.categories.lastIndex) {
                            HorizontalDivider(color = AppColors.Border, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }

    if (showAddWallet) {
        var name by remember { mutableStateOf("") }
        var balanceText by remember { mutableStateOf("0") }
        var selectedType by remember { mutableStateOf(AccountType.BANK) }
        AlertDialog(
            onDismissRequest = { showAddWallet = false },
            title = { Text("Tambah Dompet") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Dompet") }, singleLine = true)
                    OutlinedTextField(
                        value = balanceText,
                        onValueChange = { balanceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Saldo Awal (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AccountType.entries.forEach { t ->
                            FilterChip(
                                selected = selectedType == t,
                                onClick = { selectedType = t },
                                label = { Text(t.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AppColors.PrimaryBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        onAddAccount(name, selectedType, balanceText.toLongOrNull() ?: 0L)
                        showAddWallet = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddWallet = false }) { Text("Batal") } }
        )
    }

    if (showAddCategory) {
        var name by remember { mutableStateOf("") }
        var selectedType by remember { mutableStateOf(CategoryType.EXPENSE) }
        AlertDialog(
            onDismissRequest = { showAddCategory = false },
            title = { Text("Tambah Kategori") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Kategori") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryType.entries.forEach { t ->
                            FilterChip(
                                selected = selectedType == t,
                                onClick = { selectedType = t },
                                label = { Text(t.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AppColors.PrimaryBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        onAddCategory(name, selectedType)
                        showAddCategory = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddCategory = false }) { Text("Batal") } }
        )
    }
}
