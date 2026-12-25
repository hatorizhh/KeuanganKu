package com.keuanganku.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction as RoomTransaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KeuanganDao {
    @Query("SELECT * FROM accounts ORDER BY id ASC")
    fun observeAccounts(): Flow<List<Account>>

    @Query("SELECT * FROM accounts ORDER BY id ASC")
    suspend fun getAccountsOnce(): List<Account>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: Account): Long

    @Update
    suspend fun updateAccount(account: Account)

    @Delete
    suspend fun deleteAccount(account: Account)

    @Query("SELECT * FROM categories ORDER BY type ASC, id ASC")
    fun observeCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories ORDER BY type ASC, id ASC")
    suspend fun getCategoriesOnce(): List<Category>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category): Long

    @Delete
    suspend fun deleteCategory(category: Category)

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC, id DESC")
    fun observeTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC, id DESC")
    suspend fun getTransactionsOnce(): List<Transaction>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    @Query("SELECT * FROM budgets ORDER BY month_key DESC, id ASC")
    fun observeBudgets(): Flow<List<Budget>>

    @Query("SELECT * FROM budgets ORDER BY month_key DESC, id ASC")
    suspend fun getBudgetsOnce(): List<Budget>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: Budget): Long

    @Query("SELECT * FROM budgets WHERE category_id = :categoryId AND month_key = :monthKey LIMIT 1")
    suspend fun findBudget(categoryId: Long, monthKey: String): Budget?

    @Delete
    suspend fun deleteBudget(budget: Budget)

    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<Settings?>

    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): Settings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: Settings)

    @RoomTransaction
    suspend fun insertIncomeWithSavings(
        incomeTx: Transaction,
        savingsTransferTx: Transaction?
    ) {
        insertTransaction(incomeTx)
        if (savingsTransferTx != null) {
            insertTransaction(savingsTransferTx)
        }
    }

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM budgets")
    suspend fun clearBudgets()

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    @Query("DELETE FROM accounts")
    suspend fun clearAccounts()

    @Query("DELETE FROM settings")
    suspend fun clearSettings()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(items: List<Account>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(items: List<Category>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(items: List<Transaction>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgets(items: List<Budget>)

    @RoomTransaction
    suspend fun restoreSnapshot(
        accounts: List<Account>,
        categories: List<Category>,
        transactions: List<Transaction>,
        budgets: List<Budget>,
        settings: Settings?
    ) {
        clearTransactions()
        clearBudgets()
        clearCategories()
        clearAccounts()
        clearSettings()
        insertAccounts(accounts)
        insertCategories(categories)
        insertTransactions(transactions)
        insertBudgets(budgets)
        if (settings != null) upsertSettings(settings)
    }
}
