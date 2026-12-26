package com.keuanganku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keuanganku.domain.FinanceLogic

@Composable
fun HomeScreen(
    state: AppUiState,
    onSeeAllHistory: () -> Unit,
    onOpenWallets: () -> Unit,
    onOpenReports: () -> Unit
) {
    val accountMap = state.accountsWithBalance.associate { it.account.id to it.account }
    val categoryMap = state.categories.associateBy { it.id }
    val recentTx = state.transactions.take(5)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Flat Wangsheng crimson header
        item {
            val headerMood = when (state.warningState.level) {
                com.keuanganku.domain.WarningLevel.CRITICAL -> HuTaoMood.PANIC
                com.keuanganku.domain.WarningLevel.WARNING -> HuTaoMood.ALERT
                com.keuanganku.domain.WarningLevel.NONE -> HuTaoMood.SMUG
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.Primary)
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total Saldo Aktif",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = FinanceLogic.formatRupiah(state.totalActiveBalance),
                                style = TabularNumberStyle,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        HuTaoStatusBadge(
                            mood = headerMood,
                            size = 36.dp,
                            containerColor = AppColors.PlumDark.copy(alpha = 0.35f),
                            borderColor = AppColors.GoldAccent.copy(alpha = 0.7f)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CardShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Pemasukan Bulan Ini", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                            Text(
                                text = FinanceLogic.formatRupiah(state.monthlyIncome),
                                style = TabularNumberStyle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Pengeluaran Bulan Ini", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                            Text(
                                text = FinanceLogic.formatRupiah(state.monthlyExpense),
                                style = TabularNumberStyle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Early warning banner
        item {
            if (state.warningState.level != com.keuanganku.domain.WarningLevel.NONE) {
                EarlyWarningBanner(
                    warning = state.warningState,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            } else {
                Spacer(Modifier.height(12.dp))
            }
        }

        // Multi-Wallet Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dompet", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                Text(
                    text = "Kelola",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.Primary,
                    modifier = Modifier.clickable(onClick = onOpenWallets)
                )
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.accountsWithBalance, key = { it.account.id }) { item ->
                    Surface(
                        shape = CardShape,
                        color = AppColors.SurfaceField,
                        border = HairlineBorder,
                        modifier = Modifier.width(148.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = accountIcon(item.account.type),
                                    contentDescription = null,
                                    tint = AppColors.Primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = item.account.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AppColors.TextPrimary
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = FinanceLogic.formatRupiah(item.balance),
                                style = TabularNumberStyle,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Monthly Budget Progress summary
        item {
            Spacer(Modifier.height(8.dp))
            FlatCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Anggaran Pengeluaran", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Atur di Laporan",
                            fontSize = 12.sp,
                            color = AppColors.Primary,
                            modifier = Modifier.clickable(onClick = onOpenReports)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    if (state.monthlyBudgetTotal > 0L) {
                        val ratio = (state.monthlyExpense.toFloat() / state.monthlyBudgetTotal.toFloat()).coerceIn(0f, 1f)
                        val barColor = when {
                            ratio >= 0.95f -> AppColors.CriticalRed
                            ratio >= 0.80f -> AppColors.WarningAmber
                            else -> AppColors.Primary
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = barColor,
                            trackColor = AppColors.SurfaceField
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Terpakai: ${FinanceLogic.formatRupiah(state.monthlyExpense)}",
                                style = TabularNumberStyle,
                                fontSize = 12.sp,
                                color = AppColors.TextSecondary
                            )
                            Text(
                                text = "Batas: ${FinanceLogic.formatRupiah(state.monthlyBudgetTotal)}",
                                style = TabularNumberStyle,
                                fontSize = 12.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                    } else {
                        Text(
                            text = "Belum ada batas anggaran bulan ini. Ketuk 'Atur di Laporan' untuk menetapkan budget per kategori.",
                            fontSize = 12.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                }
            }
        }

        // Recent Transactions
        item {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Transaksi Terakhir", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "Lihat semua",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.Primary,
                    modifier = Modifier.clickable(onClick = onSeeAllHistory)
                )
            }
            Spacer(Modifier.height(6.dp))
            FlatCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                if (recentTx.isEmpty()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HuTaoStatusBadge(mood = HuTaoMood.MEAL, size = 32.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Belum ada transaksi. Tekan + di bawah untuk mulai mencatat.",
                            fontSize = 13.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                } else {
                    recentTx.forEachIndexed { idx, tx ->
                        TransactionRow(tx = tx, accountMap = accountMap, categoryMap = categoryMap)
                        if (idx < recentTx.lastIndex) {
                            HorizontalDivider(color = AppColors.Border, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}
