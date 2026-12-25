package com.keuanganku.domain

import com.keuanganku.data.Account
import com.keuanganku.data.Transaction
import com.keuanganku.data.TransactionType
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class WarningLevel { NONE, WARNING, CRITICAL }

data class WarningState(
    val level: WarningLevel,
    val ratioPct: Int,
    val daysRemaining: Long,
    val message: String
)

data class AccountWithBalance(
    val account: Account,
    val balance: Long
)

object FinanceLogic {
    private val idLocale = Locale("id", "ID")
    private val rupiahFormat: NumberFormat
        get() = NumberFormat.getNumberInstance(idLocale).apply {
            maximumFractionDigits = 0
        }

    fun formatRupiah(amount: Long, showSign: Boolean = false, isPositive: Boolean = true): String {
        val formatted = rupiahFormat.format(kotlin.math.abs(amount))
        val prefix = when {
            amount < 0 -> "-Rp "
            showSign && isPositive -> "+Rp "
            showSign && !isPositive -> "-Rp "
            else -> "Rp "
        }
        return "$prefix$formatted"
    }

    fun currentMonthKey(zoneId: ZoneId = ZoneId.systemDefault()): String =
        YearMonth.now(zoneId).toString()

    fun monthKeyFromTimestamp(timestamp: Long, zoneId: ZoneId = ZoneId.systemDefault()): String =
        YearMonth.from(Instant.ofEpochMilli(timestamp).atZone(zoneId)).toString()

    fun formatShortDate(timestamp: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val dt = Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
        return dt.format(DateTimeFormatter.ofPattern("dd MMM yyyy", idLocale))
    }

    fun formatEpochDay(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern("dd MMM yyyy", idLocale))

    fun computeAccountBalance(
        initialBalance: Long,
        transactions: List<Transaction>,
        accountId: Long
    ): Long {
        var balance = initialBalance
        for (tx in transactions) {
            when (tx.type) {
                TransactionType.INCOME -> if (tx.toAccountId == accountId) balance += tx.amount
                TransactionType.EXPENSE -> if (tx.fromAccountId == accountId) balance -= tx.amount
                TransactionType.TRANSFER -> {
                    if (tx.fromAccountId == accountId) balance -= tx.amount
                    if (tx.toAccountId == accountId) balance += tx.amount
                }
            }
        }
        return balance
    }

    fun computeSavingsAmount(incomeAmount: Long, savingsPct: Int): Long {
        if (incomeAmount <= 0L || savingsPct <= 0) return 0L
        return (incomeAmount * savingsPct.coerceIn(0, 100)) / 100L
    }

    fun evaluateEarlyWarning(
        spent: Long,
        budgetTotal: Long,
        incomeTotal: Long,
        nextIncomeDateEpochDay: Long,
        todayEpochDay: Long,
        warnThresholdPct: Int
    ): WarningState {
        val cap = budgetTotal + incomeTotal
        if (cap <= 0L || spent <= 0L) {
            return WarningState(WarningLevel.NONE, 0, (nextIncomeDateEpochDay - todayEpochDay).coerceAtLeast(0L), "")
        }

        val ratioPct = ((spent.toDouble() / cap.toDouble()) * 100.0).toInt()
        val daysRemaining = (nextIncomeDateEpochDay - todayEpochDay).coerceAtLeast(0L)
        val longHorizon = daysRemaining >= 10L

        val level = when {
            ratioPct >= 95 -> WarningLevel.CRITICAL
            longHorizon && ratioPct >= warnThresholdPct -> WarningLevel.CRITICAL
            ratioPct >= warnThresholdPct -> WarningLevel.WARNING
            longHorizon && ratioPct >= (warnThresholdPct - 15).coerceAtLeast(50) -> WarningLevel.WARNING
            else -> WarningLevel.NONE
        }

        val msg = when (level) {
            WarningLevel.CRITICAL ->
                "Pengeluaran mencapai $ratioPct% dari batas budget + pemasukan, sementara pemasukan berikutnya masih $daysRemaining hari lagi."
            WarningLevel.WARNING ->
                "Pengeluaran sudah $ratioPct% dari batas budget + pemasukan ($daysRemaining hari menuju pemasukan berikutnya)."
            WarningLevel.NONE -> ""
        }

        return WarningState(level, ratioPct, daysRemaining, msg)
    }

    fun recommendSavingsPct(
        monthlyBudgetTotal: Long,
        monthlyIncomeTotal: Long,
        currentSpent: Long
    ): Int {
        if (monthlyIncomeTotal <= 0L) return 15
        val referenceOutflow = maxOf(monthlyBudgetTotal, currentSpent)
        if (referenceOutflow <= 0L) return 20
        val surplus = (monthlyIncomeTotal - referenceOutflow).coerceAtLeast(0L)
        val rawPct = ((surplus.toDouble() / monthlyIncomeTotal.toDouble()) * 60.0).toInt()
        return rawPct.coerceIn(5, 40)
    }

    fun buildAiPrompt(
        incomeAmount: Long,
        monthlyBudgetTotal: Long,
        monthlyIncomeTotal: Long,
        currentSpent: Long,
        daysToNextIncome: Long
    ): String = """
        Saya baru menerima pemasukan ${formatRupiah(incomeAmount)}.
        Total pemasukan bulan ini: ${formatRupiah(monthlyIncomeTotal)}.
        Total anggaran pengeluaran bulan ini: ${formatRupiah(monthlyBudgetTotal)}.
        Pengeluaran berjalan bulan ini: ${formatRupiah(currentSpent)}.
        Sisa hari menuju pemasukan berikutnya: $daysToNextIncome hari.
        Berapa persen tabungan otomatis yang paling aman untuk dipotong sekarang? Berikan angka persen dan alasan singkat.
    """.trimIndent()
}
