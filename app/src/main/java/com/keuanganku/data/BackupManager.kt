package com.keuanganku.data

import com.keuanganku.domain.FinanceLogic
import org.json.JSONArray
import org.json.JSONObject

data class BackupSnapshot(
    val accounts: List<Account>,
    val categories: List<Category>,
    val transactions: List<Transaction>,
    val budgets: List<Budget>,
    val settings: Settings?
)

object BackupManager {
    fun exportTransactionsCsv(
        transactions: List<Transaction>,
        accounts: List<Account>,
        categories: List<Category>
    ): String {
        val accountMap = accounts.associateBy { it.id }
        val categoryMap = categories.associateBy { it.id }
        val sb = StringBuilder()
        sb.appendLine("id,type,amount,from_account,to_account,category,note,timestamp,date")
        for (tx in transactions) {
            val fromName = tx.fromAccountId?.let { accountMap[it]?.name }.orEmpty()
            val toName = tx.toAccountId?.let { accountMap[it]?.name }.orEmpty()
            val catName = tx.categoryId?.let { categoryMap[it]?.name }.orEmpty()
            val dateStr = FinanceLogic.formatShortDate(tx.timestamp)
            sb.appendLine(
                listOf(
                    tx.id.toString(),
                    tx.type.name,
                    tx.amount.toString(),
                    csvEscape(fromName),
                    csvEscape(toName),
                    csvEscape(catName),
                    csvEscape(tx.note),
                    tx.timestamp.toString(),
                    csvEscape(dateStr)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    private fun csvEscape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n')
        return if (needsQuotes) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    fun exportBackupJson(snapshot: BackupSnapshot): String {
        val root = JSONObject()
        root.put("version", 1)

        root.put("accounts", JSONArray().apply {
            snapshot.accounts.forEach { acc ->
                put(JSONObject().apply {
                    put("id", acc.id)
                    put("name", acc.name)
                    put("type", acc.type.name)
                    put("initial_balance", acc.initialBalance)
                })
            }
        })

        root.put("categories", JSONArray().apply {
            snapshot.categories.forEach { cat ->
                put(JSONObject().apply {
                    put("id", cat.id)
                    put("name", cat.name)
                    put("type", cat.type.name)
                })
            }
        })

        root.put("transactions", JSONArray().apply {
            snapshot.transactions.forEach { tx ->
                put(JSONObject().apply {
                    put("id", tx.id)
                    put("type", tx.type.name)
                    put("amount", tx.amount)
                    put("from_account_id", tx.fromAccountId ?: JSONObject.NULL)
                    put("to_account_id", tx.toAccountId ?: JSONObject.NULL)
                    put("category_id", tx.categoryId ?: JSONObject.NULL)
                    put("note", tx.note)
                    put("timestamp", tx.timestamp)
                })
            }
        })

        root.put("budgets", JSONArray().apply {
            snapshot.budgets.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("category_id", b.categoryId)
                    put("monthly_limit", b.monthlyLimit)
                    put("month_key", b.monthKey)
                })
            }
        })

        snapshot.settings?.let { s ->
            root.put("settings", JSONObject().apply {
                put("id", s.id)
                put("next_income_date", s.nextIncomeDate)
                put("default_savings_pct", s.defaultSavingsPct)
                put("warn_threshold_pct", s.warnThresholdPct)
            })
        }

        return root.toString(2)
    }

    fun parseBackupJson(jsonText: String): BackupSnapshot {
        val root = JSONObject(jsonText)
        val accountsArr = root.getJSONArray("accounts")
        val accounts = (0 until accountsArr.length()).map { i ->
            val o = accountsArr.getJSONObject(i)
            Account(
                id = o.getLong("id"),
                name = o.getString("name"),
                type = AccountType.valueOf(o.getString("type")),
                initialBalance = o.getLong("initial_balance")
            )
        }

        val categoriesArr = root.getJSONArray("categories")
        val categories = (0 until categoriesArr.length()).map { i ->
            val o = categoriesArr.getJSONObject(i)
            Category(
                id = o.getLong("id"),
                name = o.getString("name"),
                type = CategoryType.valueOf(o.getString("type"))
            )
        }

        val txArr = root.getJSONArray("transactions")
        val transactions = (0 until txArr.length()).map { i ->
            val o = txArr.getJSONObject(i)
            Transaction(
                id = o.getLong("id"),
                type = TransactionType.valueOf(o.getString("type")),
                amount = o.getLong("amount"),
                fromAccountId = if (o.isNull("from_account_id")) null else o.getLong("from_account_id"),
                toAccountId = if (o.isNull("to_account_id")) null else o.getLong("to_account_id"),
                categoryId = if (o.isNull("category_id")) null else o.getLong("category_id"),
                note = o.optString("note", ""),
                timestamp = o.getLong("timestamp")
            )
        }

        val budgetsArr = root.optJSONArray("budgets") ?: JSONArray()
        val budgets = (0 until budgetsArr.length()).map { i ->
            val o = budgetsArr.getJSONObject(i)
            Budget(
                id = o.getLong("id"),
                categoryId = o.getLong("category_id"),
                monthlyLimit = o.getLong("monthly_limit"),
                monthKey = o.getString("month_key")
            )
        }

        val settings = if (root.has("settings") && !root.isNull("settings")) {
            val s = root.getJSONObject("settings")
            Settings(
                id = s.optInt("id", 1),
                nextIncomeDate = s.getLong("next_income_date"),
                defaultSavingsPct = s.optInt("default_savings_pct", 20),
                warnThresholdPct = s.optInt("warn_threshold_pct", 80)
            )
        } else null

        return BackupSnapshot(accounts, categories, transactions, budgets, settings)
    }
}
