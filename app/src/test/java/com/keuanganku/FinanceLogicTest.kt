package com.keuanganku

import com.keuanganku.data.Account
import com.keuanganku.data.AccountType
import com.keuanganku.data.BackupManager
import com.keuanganku.data.BackupSnapshot
import com.keuanganku.data.Budget
import com.keuanganku.data.Category
import com.keuanganku.data.CategoryType
import com.keuanganku.data.Settings
import com.keuanganku.data.Transaction
import com.keuanganku.data.TransactionType
import com.keuanganku.domain.FinanceLogic
import com.keuanganku.domain.WarningLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceLogicTest {

    @Test
    fun walletBalancesStayConsistentAcrossIncomeExpenseAndTransfer() {
        val bankId = 1L
        val cashId = 2L
        val savingsId = 3L
        val txs = listOf(
            Transaction(id = 1, type = TransactionType.INCOME, amount = 5_000_000, toAccountId = bankId, categoryId = 1),
            Transaction(id = 2, type = TransactionType.TRANSFER, amount = 1_000_000, fromAccountId = bankId, toAccountId = savingsId),
            Transaction(id = 3, type = TransactionType.EXPENSE, amount = 250_000, fromAccountId = bankId, categoryId = 5),
            Transaction(id = 4, type = TransactionType.TRANSFER, amount = 500_000, fromAccountId = bankId, toAccountId = cashId)
        )

        assertEquals(3_250_000L, FinanceLogic.computeAccountBalance(0L, txs, bankId))
        assertEquals(600_000L, FinanceLogic.computeAccountBalance(100_000L, txs, cashId))
        assertEquals(1_000_000L, FinanceLogic.computeAccountBalance(0L, txs, savingsId))
    }

    @Test
    fun autoSavingsDeductionComputesExactPercentage() {
        assertEquals(1_000_000L, FinanceLogic.computeSavingsAmount(5_000_000L, 20))
        assertEquals(0L, FinanceLogic.computeSavingsAmount(5_000_000L, 0))
        assertEquals(0L, FinanceLogic.computeSavingsAmount(0L, 20))
    }

    @Test
    fun earlyWarningEscalatesWhenDaysRemainingIsLong() {
        // 82% spent of (2M budget + 3M income = 5M cap) = 4.1M
        // Short horizon (3 days) -> WARNING
        val shortHorizon = FinanceLogic.evaluateEarlyWarning(
            spent = 4_100_000L,
            budgetTotal = 2_000_000L,
            incomeTotal = 3_000_000L,
            nextIncomeDateEpochDay = 103L,
            todayEpochDay = 100L,
            warnThresholdPct = 80
        )
        assertEquals(WarningLevel.WARNING, shortHorizon.level)

        // Long horizon (15 days) at same 82% -> escalated to CRITICAL
        val longHorizon = FinanceLogic.evaluateEarlyWarning(
            spent = 4_100_000L,
            budgetTotal = 2_000_000L,
            incomeTotal = 3_000_000L,
            nextIncomeDateEpochDay = 115L,
            todayEpochDay = 100L,
            warnThresholdPct = 80
        )
        assertEquals(WarningLevel.CRITICAL, longHorizon.level)
    }

    @Test
    fun localRecommendationStaysWithinBounds() {
        val pct = FinanceLogic.recommendSavingsPct(
            monthlyBudgetTotal = 3_000_000L,
            monthlyIncomeTotal = 6_000_000L,
            currentSpent = 1_500_000L
        )
        assertTrue(pct in 5..40)
    }

    @Test
    fun csvAndJsonBackupRoundTripPreservesData() {
        val accounts = listOf(Account(1, "Bank", AccountType.BANK, 100_000L))
        val categories = listOf(Category(1, "Gaji", CategoryType.INCOME))
        val txs = listOf(
            Transaction(10, TransactionType.INCOME, 2_000_000L, toAccountId = 1, categoryId = 1, note = "Gaji, bulan ini", timestamp = 1700000000000L)
        )
        val budgets = listOf(Budget(1, 1, 1_500_000L, "2026-12"))
        val settings = Settings(1, 20450L, 20, 80)

        val csv = BackupManager.exportTransactionsCsv(txs, accounts, categories)
        assertTrue(csv.contains("\"Gaji, bulan ini\""))

        val json = BackupManager.exportBackupJson(BackupSnapshot(accounts, categories, txs, budgets, settings))
        val restored = BackupManager.parseBackupJson(json)
        assertEquals(accounts, restored.accounts)
        assertEquals(categories, restored.categories)
        assertEquals(txs, restored.transactions)
        assertEquals(budgets, restored.budgets)
        assertEquals(settings, restored.settings)
    }
}
