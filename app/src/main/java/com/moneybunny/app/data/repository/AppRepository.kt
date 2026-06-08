package com.moneybunny.app.data.repository

import com.moneybunny.app.data.dao.*
import com.moneybunny.app.data.entity.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class AppRepository(
    private val ledgerDao: LedgerDao,
    private val recordDao: RecordDao,
    private val budgetDao: BudgetDao,
    private val categoryDao: CustomCategoryDao
) {

    // ── Ledgers ───────────────────────────────────────────────────────────
    val allLedgers: Flow<List<Ledger>> = ledgerDao.getAll()
    suspend fun insertLedger(l: Ledger) = ledgerDao.insert(l)
    suspend fun updateLedger(l: Ledger) = ledgerDao.update(l)
    suspend fun deleteLedger(l: Ledger) = ledgerDao.delete(l)

    // ── Records ───────────────────────────────────────────────────────────
    fun recordsByLedger(ledgerId: Long) = recordDao.getByLedger(ledgerId)
    fun recordsByDate(ledgerId: Long, date: String) = recordDao.getByLedgerAndDate(ledgerId, date)
    fun recordsByMonth(ledgerId: Long, ym: String) = recordDao.getByLedgerAndMonth(ledgerId, ym)
    fun recordsByYear(ledgerId: Long, year: String) = recordDao.getByLedgerAndYear(ledgerId, year)

    suspend fun insertRecord(r: Record): Long {
        val id = recordDao.insert(r)
        return id
    }
    suspend fun deleteRecord(r: Record) = recordDao.delete(r)
    suspend fun deleteRecordById(id: Long) = recordDao.deleteById(id)

    // ── Stats ─────────────────────────────────────────────────────────────
    fun monthlyExpense(ledgerId: Long, ym: String) = recordDao.sumByTypeAndMonth(ledgerId, "expense", ym)
    fun monthlyIncome(ledgerId: Long, ym: String)  = recordDao.sumByTypeAndMonth(ledgerId, "income",  ym)

    fun categoryBreakdown(ledgerId: Long, type: String, ym: String) =
        recordDao.categoryBreakdown(ledgerId, type, ym)
    fun categoryBreakdownYear(ledgerId: Long, type: String, year: String) =
        recordDao.categoryBreakdownYear(ledgerId, type, year)
    fun categoryBreakdownDay(ledgerId: Long, type: String, date: String) =
        recordDao.categoryBreakdownDay(ledgerId, type, date)

    /** Returns last [months] months of expense or income totals for the trend line chart */
    fun monthlyTrend(ledgerId: Long, type: String, months: Int = 6): Flow<List<MonthSummary>> {
        val from = LocalDate.now().minusMonths(months.toLong())
            .withDayOfMonth(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
        return recordDao.monthlyTrend(ledgerId, type, from)
    }

    // ── Budgets ───────────────────────────────────────────────────────────
    fun budget(ledgerId: Long, ym: String) = budgetDao.get(ledgerId, ym)
    suspend fun upsertBudget(b: Budget) = budgetDao.upsert(b)
    suspend fun deleteBudget(b: Budget) = budgetDao.delete(b)

    /** Returns (spent, budget) for use in the notification worker */
    suspend fun budgetStatus(ledgerId: Long, ym: String): Pair<Double, Budget?> {
        val spent  = recordDao.totalExpenseForMonth(ledgerId, ym)
        val budget = budgetDao.getOnce(ledgerId, ym)
        return Pair(spent, budget)
    }

    // ── Custom categories ─────────────────────────────────────────────────
    fun customExpenseCategories() = categoryDao.getByType("expense")
    fun customIncomeCategories()  = categoryDao.getByType("income")
    suspend fun insertCategory(c: CustomCategory) = categoryDao.insert(c)
    suspend fun deleteCategory(c: CustomCategory) = categoryDao.delete(c)
}
