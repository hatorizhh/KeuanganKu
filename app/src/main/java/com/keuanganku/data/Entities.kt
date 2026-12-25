package com.keuanganku.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AccountType(val label: String) {
    CASH("Tunai"),
    BANK("Bank"),
    EWALLET("E-Wallet"),
    SAVINGS("Tabungan")
}

enum class CategoryType(val label: String) {
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran")
}

enum class TransactionType(val label: String) {
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran"),
    TRANSFER("Transfer")
}

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: AccountType,
    @ColumnInfo(name = "initial_balance") val initialBalance: Long = 0L
)

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: CategoryType
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    val amount: Long,
    @ColumnInfo(name = "from_account_id") val fromAccountId: Long? = null,
    @ColumnInfo(name = "to_account_id") val toAccountId: Long? = null,
    @ColumnInfo(name = "category_id") val categoryId: Long? = null,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "category_id") val categoryId: Long,
    @ColumnInfo(name = "monthly_limit") val monthlyLimit: Long,
    @ColumnInfo(name = "month_key") val monthKey: String
)

@Entity(tableName = "settings")
data class Settings(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "next_income_date") val nextIncomeDate: Long,
    @ColumnInfo(name = "default_savings_pct") val defaultSavingsPct: Int = 20,
    @ColumnInfo(name = "warn_threshold_pct") val warnThresholdPct: Int = 80
)
