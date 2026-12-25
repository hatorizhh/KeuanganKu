package com.keuanganku.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class Converters {
    @TypeConverter fun toAccountType(value: String): AccountType = AccountType.valueOf(value)
    @TypeConverter fun fromAccountType(value: AccountType): String = value.name
    @TypeConverter fun toCategoryType(value: String): CategoryType = CategoryType.valueOf(value)
    @TypeConverter fun fromCategoryType(value: CategoryType): String = value.name
    @TypeConverter fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
    @TypeConverter fun fromTransactionType(value: TransactionType): String = value.name
}

@Database(
    entities = [Account::class, Category::class, Transaction::class, Budget::class, Settings::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): KeuanganDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(context, AppDatabase::class.java, "keuanganku.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedDefaults(getInstance(context).dao())
                        }
                    }
                })
                .build()
        }

        suspend fun seedDefaults(dao: KeuanganDao) {
            if (dao.getAccountsOnce().isEmpty()) {
                dao.insertAccounts(
                    listOf(
                        Account(name = "Tunai", type = AccountType.CASH, initialBalance = 0L),
                        Account(name = "Bank", type = AccountType.BANK, initialBalance = 0L),
                        Account(name = "E-Wallet", type = AccountType.EWALLET, initialBalance = 0L),
                        Account(name = "Tabungan", type = AccountType.SAVINGS, initialBalance = 0L)
                    )
                )
            }
            if (dao.getCategoriesOnce().isEmpty()) {
                dao.insertCategories(
                    listOf(
                        Category(name = "Gaji", type = CategoryType.INCOME),
                        Category(name = "Uang Saku", type = CategoryType.INCOME),
                        Category(name = "Bonus", type = CategoryType.INCOME),
                        Category(name = "Lainnya", type = CategoryType.INCOME),
                        Category(name = "Makan & Minum", type = CategoryType.EXPENSE),
                        Category(name = "Transportasi", type = CategoryType.EXPENSE),
                        Category(name = "Belanja", type = CategoryType.EXPENSE),
                        Category(name = "Hiburan", type = CategoryType.EXPENSE),
                        Category(name = "Tagihan", type = CategoryType.EXPENSE),
                        Category(name = "Lainnya", type = CategoryType.EXPENSE)
                    )
                )
            }
            if (dao.getSettingsOnce() == null) {
                dao.upsertSettings(
                    Settings(
                        id = 1,
                        nextIncomeDate = LocalDate.now().plusDays(15).toEpochDay(),
                        defaultSavingsPct = 20,
                        warnThresholdPct = 80
                    )
                )
            }
        }
    }
}
