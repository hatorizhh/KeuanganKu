package com.keuanganku.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.keuanganku.data.Account
import com.keuanganku.data.AccountType
import com.keuanganku.data.AppDatabase
import com.keuanganku.data.BackupManager
import com.keuanganku.data.BackupSnapshot
import com.keuanganku.data.Budget
import com.keuanganku.data.Category
import com.keuanganku.data.CategoryType
import com.keuanganku.data.Settings
import com.keuanganku.data.Transaction
import com.keuanganku.data.TransactionType
import com.keuanganku.domain.AccountWithBalance
import com.keuanganku.domain.FinanceLogic
import com.keuanganku.domain.WarningState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HistoryFilter(
    val accountId: Long? = null,
    val type: TransactionType? = null,
    val categoryId: Long? = null,
    val monthKey: String? = null // null = semua bulan
)

data class AppUiState(
    val accountsWithBalance: List<AccountWithBalance> = emptyList(),
    val categories: List<Category> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val budgets: List<Budget> = emptyList(),
    val settings: Settings = Settings(1, LocalDate.now().plusDays(15).toEpochDay(), 20, 80),
    val currentMonthKey: String = FinanceLogic.currentMonthKey(),
    val totalActiveBalance: Long = 0L,
    val monthlyIncome: Long = 0L,
    val monthlyExpense: Long = 0L,
    val monthlyBudgetTotal: Long = 0L,
    val warningState: WarningState = WarningState(com.keuanganku.domain.WarningLevel.NONE, 0, 15, "")
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).dao()

    private val _selectedReportMonth = MutableStateFlow(FinanceLogic.currentMonthKey())
    val selectedReportMonth: StateFlow<String> = _selectedReportMonth

    private val _historyFilter = MutableStateFlow(HistoryFilter(monthKey = FinanceLogic.currentMonthKey()))
    val historyFilter: StateFlow<HistoryFilter> = _historyFilter

    init {
        viewModelScope.launch {
            AppDatabase.seedDefaults(dao)
        }
    }

    val uiState: StateFlow<AppUiState> = combine(
        dao.observeAccounts(),
        dao.observeCategories(),
        dao.observeTransactions(),
        dao.observeBudgets(),
        dao.observeSettings()
    ) { accounts, categories, transactions, budgets, settingsOrNull ->
        val settings = settingsOrNull ?: Settings(1, LocalDate.now().plusDays(15).toEpochDay(), 20, 80)
        val monthKey = FinanceLogic.currentMonthKey()

        val accountsWithBalance = accounts.map { acc ->
            AccountWithBalance(
                account = acc,
                balance = FinanceLogic.computeAccountBalance(acc.initialBalance, transactions, acc.id)
            )
        }
        val totalBalance = accountsWithBalance.sumOf { it.balance }

        val monthTx = transactions.filter { FinanceLogic.monthKeyFromTimestamp(it.timestamp) == monthKey }
        val monthlyIncome = monthTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val monthlyExpense = monthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val monthlyBudgetTotal = budgets.filter { it.monthKey == monthKey }.sumOf { it.monthlyLimit }

        val warning = FinanceLogic.evaluateEarlyWarning(
            spent = monthlyExpense,
            budgetTotal = monthlyBudgetTotal,
            incomeTotal = monthlyIncome,
            nextIncomeDateEpochDay = settings.nextIncomeDate,
            todayEpochDay = LocalDate.now().toEpochDay(),
            warnThresholdPct = settings.warnThresholdPct
        )

        AppUiState(
            accountsWithBalance = accountsWithBalance,
            categories = categories,
            transactions = transactions,
            budgets = budgets,
            settings = settings,
            currentMonthKey = monthKey,
            totalActiveBalance = totalBalance,
            monthlyIncome = monthlyIncome,
            monthlyExpense = monthlyExpense,
            monthlyBudgetTotal = monthlyBudgetTotal,
            warningState = warning
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppUiState())

    fun setReportMonth(monthKey: String) {
        _selectedReportMonth.value = monthKey
    }

    fun updateHistoryFilter(transform: (HistoryFilter) -> HistoryFilter) {
        _historyFilter.value = transform(_historyFilter.value)
    }

    fun recordIncome(
        amount: Long,
        toAccountId: Long,
        categoryId: Long?,
        note: String,
        savingsPct: Int,
        savingsAccountId: Long?
    ) {
        if (amount <= 0L) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val incomeTx = Transaction(
                type = TransactionType.INCOME,
                amount = amount,
                toAccountId = toAccountId,
                categoryId = categoryId,
                note = note.trim(),
                timestamp = now
            )
            val savingsAmount = FinanceLogic.computeSavingsAmount(amount, savingsPct)
            val transferTx = if (savingsAmount > 0L && savingsAccountId != null && savingsAccountId != toAccountId) {
                Transaction(
                    type = TransactionType.TRANSFER,
                    amount = savingsAmount,
                    fromAccountId = toAccountId,
                    toAccountId = savingsAccountId,
                    note = "Tabungan otomatis ($savingsPct%)",
                    timestamp = now + 1
                )
            } else null
            dao.insertIncomeWithSavings(incomeTx, transferTx)
        }
    }

    fun recordExpense(amount: Long, fromAccountId: Long, categoryId: Long?, note: String) {
        if (amount <= 0L) return
        viewModelScope.launch {
            dao.insertTransaction(
                Transaction(
                    type = TransactionType.EXPENSE,
                    amount = amount,
                    fromAccountId = fromAccountId,
                    categoryId = categoryId,
                    note = note.trim(),
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun recordTransfer(amount: Long, fromAccountId: Long, toAccountId: Long, note: String) {
        if (amount <= 0L || fromAccountId == toAccountId) return
        viewModelScope.launch {
            dao.insertTransaction(
                Transaction(
                    type = TransactionType.TRANSFER,
                    amount = amount,
                    fromAccountId = fromAccountId,
                    toAccountId = toAccountId,
                    note = note.trim().ifEmpty { "Transfer antar dompet" },
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteTransaction(tx: Transaction) {
        viewModelScope.launch { dao.deleteTransaction(tx) }
    }

    fun addAccount(name: String, type: AccountType, initialBalance: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            dao.insertAccount(Account(name = name.trim(), type = type, initialBalance = initialBalance))
        }
    }

    fun updateAccount(account: Account) {
        viewModelScope.launch { dao.updateAccount(account) }
    }

    fun deleteAccount(account: Account) {
        viewModelScope.launch { dao.deleteAccount(account) }
    }

    fun addCategory(name: String, type: CategoryType) {
        if (name.isBlank()) return
        viewModelScope.launch {
            dao.insertCategory(Category(name = name.trim(), type = type))
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch { dao.deleteCategory(category) }
    }

    fun saveBudget(categoryId: Long, monthlyLimit: Long, monthKey: String) {
        viewModelScope.launch {
            val existing = dao.findBudget(categoryId, monthKey)
            if (monthlyLimit <= 0L) {
                if (existing != null) dao.deleteBudget(existing)
            } else {
                dao.insertBudget(
                    Budget(
                        id = existing?.id ?: 0L,
                        categoryId = categoryId,
                        monthlyLimit = monthlyLimit,
                        monthKey = monthKey
                    )
                )
            }
        }
    }

    fun updateSettings(nextIncomeDate: Long, defaultSavingsPct: Int, warnThresholdPct: Int) {
        viewModelScope.launch {
            dao.upsertSettings(
                Settings(
                    id = 1,
                    nextIncomeDate = nextIncomeDate,
                    defaultSavingsPct = defaultSavingsPct.coerceIn(0, 80),
                    warnThresholdPct = warnThresholdPct.coerceIn(50, 95)
                )
            )
        }
    }

    fun buildCsvContent(): String {
        val state = uiState.value
        return BackupManager.exportTransactionsCsv(
            transactions = state.transactions,
            accounts = state.accountsWithBalance.map { it.account },
            categories = state.categories
        )
    }

    fun buildJsonBackupContent(): String {
        val state = uiState.value
        return BackupManager.exportBackupJson(
            BackupSnapshot(
                accounts = state.accountsWithBalance.map { it.account },
                categories = state.categories,
                transactions = state.transactions,
                budgets = state.budgets,
                settings = state.settings
            )
        )
    }

    fun restoreFromJson(jsonText: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val snapshot = BackupManager.parseBackupJson(jsonText)
                dao.restoreSnapshot(
                    accounts = snapshot.accounts,
                    categories = snapshot.categories,
                    transactions = snapshot.transactions,
                    budgets = snapshot.budgets,
                    settings = snapshot.settings
                )
                onResult(true, "Data berhasil dipulihkan (${snapshot.transactions.size} transaksi).")
            } catch (e: Exception) {
                onResult(false, "Gagal memulihkan JSON: ${e.message ?: "format tidak valid"}")
            }
        }
    }
}
