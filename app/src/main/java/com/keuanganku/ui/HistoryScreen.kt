package com.keuanganku.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keuanganku.data.Transaction
import com.keuanganku.data.TransactionType
import com.keuanganku.domain.FinanceLogic

@Composable
fun HistoryScreen(
    state: AppUiState,
    filter: HistoryFilter,
    onUpdateFilter: ((HistoryFilter) -> HistoryFilter) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit
) {
    val accountMap = state.accountsWithBalance.associate { it.account.id to it.account }
    val categoryMap = state.categories.associateBy { it.id }

    val availableMonths = (listOf(state.currentMonthKey) +
        state.transactions.map { FinanceLogic.monthKeyFromTimestamp(it.timestamp) })
        .distinct()
        .sortedDescending()

    val filtered = state.transactions.filter { tx ->
        val matchMonth = filter.monthKey == null || FinanceLogic.monthKeyFromTimestamp(tx.timestamp) == filter.monthKey
        val matchType = filter.type == null || tx.type == filter.type
        val matchAccount = filter.accountId == null || tx.fromAccountId == filter.accountId || tx.toAccountId == filter.accountId
        val matchCat = filter.categoryId == null || tx.categoryId == filter.categoryId
        matchMonth && matchType && matchAccount && matchCat
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text("Riwayat Transaksi", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
            Spacer(Modifier.height(10.dp))

            // Month filter
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter.monthKey == null,
                    onClick = { onUpdateFilter { it.copy(monthKey = null) } },
                    label = { Text("Semua Bulan", fontSize = 12.sp) },
                    colors = chipColors()
                )
                availableMonths.forEach { mk ->
                    FilterChip(
                        selected = filter.monthKey == mk,
                        onClick = { onUpdateFilter { it.copy(monthKey = mk) } },
                        label = { Text(mk, fontSize = 12.sp) },
                        colors = chipColors()
                    )
                }
            }

            // Type filter
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter.type == null,
                    onClick = { onUpdateFilter { it.copy(type = null) } },
                    label = { Text("Semua Tipe", fontSize = 12.sp) },
                    colors = chipColors()
                )
                TransactionType.entries.forEach { t ->
                    FilterChip(
                        selected = filter.type == t,
                        onClick = { onUpdateFilter { it.copy(type = if (it.type == t) null else t) } },
                        label = { Text(t.label, fontSize = 12.sp) },
                        colors = chipColors()
                    )
                }
            }

            // Account filter
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter.accountId == null,
                    onClick = { onUpdateFilter { it.copy(accountId = null) } },
                    label = { Text("Semua Dompet", fontSize = 12.sp) },
                    colors = chipColors()
                )
                state.accountsWithBalance.forEach { item ->
                    FilterChip(
                        selected = filter.accountId == item.account.id,
                        onClick = {
                            onUpdateFilter {
                                it.copy(accountId = if (it.accountId == item.account.id) null else item.account.id)
                            }
                        },
                        label = { Text(item.account.name, fontSize = 12.sp) },
                        colors = chipColors()
                    )
                }
            }

            // Category filter
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter.categoryId == null,
                    onClick = { onUpdateFilter { it.copy(categoryId = null) } },
                    label = { Text("Semua Kategori", fontSize = 12.sp) },
                    colors = chipColors()
                )
                state.categories.forEach { cat ->
                    FilterChip(
                        selected = filter.categoryId == cat.id,
                        onClick = {
                            onUpdateFilter {
                                it.copy(categoryId = if (it.categoryId == cat.id) null else cat.id)
                            }
                        },
                        label = { Text(cat.name, fontSize = 12.sp) },
                        colors = chipColors()
                    )
                }
            }
        }

        HorizontalDivider(color = AppColors.Border, thickness = 1.dp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                FlatCard {
                    if (filtered.isEmpty()) {
                        Text(
                            text = "Tidak ada transaksi yang sesuai filter.",
                            fontSize = 13.sp,
                            color = AppColors.TextSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        filtered.forEachIndexed { idx, tx ->
                            TransactionRow(
                                tx = tx,
                                accountMap = accountMap,
                                categoryMap = categoryMap,
                                onDelete = { onDeleteTransaction(tx) }
                            )
                            if (idx < filtered.lastIndex) {
                                HorizontalDivider(color = AppColors.Border, thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = AppColors.PrimaryBlue,
    selectedLabelColor = Color.White,
    containerColor = AppColors.SurfaceField,
    labelColor = AppColors.TextPrimary
)
