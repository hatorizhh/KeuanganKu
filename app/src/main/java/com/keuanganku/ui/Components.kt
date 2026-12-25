package com.keuanganku.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keuanganku.data.Account
import com.keuanganku.data.AccountType
import com.keuanganku.data.Category
import com.keuanganku.data.Transaction
import com.keuanganku.data.TransactionType
import com.keuanganku.domain.FinanceLogic
import com.keuanganku.domain.WarningLevel
import com.keuanganku.domain.WarningState

@Composable
fun FlatCard(
    modifier: Modifier = Modifier,
    containerColor: Color = AppColors.Background,
    border: BorderStroke = HairlineBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        color = containerColor,
        border = border,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(content = content)
    }
}

fun accountIcon(type: AccountType): ImageVector = when (type) {
    AccountType.CASH -> Icons.Outlined.Payments
    AccountType.BANK -> Icons.Outlined.AccountBalance
    AccountType.EWALLET -> Icons.Outlined.AccountBalanceWallet
    AccountType.SAVINGS -> Icons.Outlined.Savings
}

fun categoryIcon(name: String, txType: TransactionType): ImageVector {
    if (txType == TransactionType.TRANSFER) return Icons.Outlined.SwapHoriz
    return when (name.lowercase()) {
        "makan & minum" -> Icons.Outlined.Fastfood
        "transportasi" -> Icons.Outlined.DirectionsCar
        "belanja" -> Icons.Outlined.ShoppingBag
        "hiburan" -> Icons.Outlined.Movie
        "tagihan" -> Icons.AutoMirrored.Outlined.ReceiptLong
        "gaji", "bonus", "uang saku" -> Icons.AutoMirrored.Outlined.TrendingUp
        else -> Icons.Outlined.Payments
    }
}

@Composable
fun EarlyWarningBanner(warning: WarningState, modifier: Modifier = Modifier) {
    if (warning.level == WarningLevel.NONE) return
    val isCritical = warning.level == WarningLevel.CRITICAL
    val accent = if (isCritical) AppColors.CriticalRed else AppColors.WarningAmber
    val bg = accent.copy(alpha = 0.08f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = if (isCritical) "Peringatan Kritis" else "Peringatan Dini",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accent
                )
                Text(
                    text = warning.message,
                    fontSize = 12.sp,
                    color = AppColors.TextPrimary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun TransactionRow(
    tx: Transaction,
    accountMap: Map<Long, Account>,
    categoryMap: Map<Long, Category>,
    onDelete: (() -> Unit)? = null
) {
    val categoryName = tx.categoryId?.let { categoryMap[it]?.name } ?: when (tx.type) {
        TransactionType.TRANSFER -> "Transfer"
        TransactionType.INCOME -> "Pemasukan"
        TransactionType.EXPENSE -> "Pengeluaran"
    }
    val walletDetail = when (tx.type) {
        TransactionType.INCOME -> accountMap[tx.toAccountId]?.name ?: "-"
        TransactionType.EXPENSE -> accountMap[tx.fromAccountId]?.name ?: "-"
        TransactionType.TRANSFER -> "${accountMap[tx.fromAccountId]?.name ?: "-"} → ${accountMap[tx.toAccountId]?.name ?: "-"}"
    }
    val subtitle = buildString {
        append(FinanceLogic.formatShortDate(tx.timestamp))
        append(" • ")
        append(walletDetail)
        if (tx.note.isNotBlank()) {
            append(" • ")
            append(tx.note)
        }
    }

    val amountColor = when (tx.type) {
        TransactionType.INCOME -> AppColors.IncomeGreen
        TransactionType.EXPENSE -> AppColors.ExpenseRed
        TransactionType.TRANSFER -> AppColors.TextSecondary
    }
    val amountText = when (tx.type) {
        TransactionType.INCOME -> FinanceLogic.formatRupiah(tx.amount, showSign = true, isPositive = true)
        TransactionType.EXPENSE -> FinanceLogic.formatRupiah(tx.amount, showSign = true, isPositive = false)
        TransactionType.TRANSFER -> FinanceLogic.formatRupiah(tx.amount)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(AppColors.SurfaceField),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(categoryName, tx.type),
                    contentDescription = null,
                    tint = AppColors.PrimaryBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = categoryName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = amountText,
                style = TabularNumberStyle,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = amountColor
            )
            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Hapus",
                        tint = AppColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
