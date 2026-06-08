package com.moneybunny.app.data.dao

import androidx.room.*
import com.moneybunny.app.data.entity.Record
import kotlinx.coroutines.flow.Flow

data class CategorySummary(val categoryLabel: String, val total: Double)
data class MonthSummary(val yearMonth: String, val total: Double)

@Dao
interface RecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: Record): Long

    @Delete
    suspend fun delete(record: Record)

    @Query("DELETE FROM records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM records WHERE ledgerId = :ledgerId ORDER BY date DESC, createdAt DESC")
    fun getByLedger(ledgerId: Long): Flow<List<Record>>

    @Query("SELECT * FROM records WHERE ledgerId = :ledgerId AND date = :date ORDER BY createdAt DESC")
    fun getByLedgerAndDate(ledgerId: Long, date: String): Flow<List<Record>>

    @Query("SELECT * FROM records WHERE ledgerId = :ledgerId AND date LIKE :yearMonth || '%' ORDER BY date DESC, createdAt DESC")
    fun getByLedgerAndMonth(ledgerId: Long, yearMonth: String): Flow<List<Record>>

    @Query("SELECT * FROM records WHERE ledgerId = :ledgerId AND date LIKE :year || '%' ORDER BY date DESC, createdAt DESC")
    fun getByLedgerAndYear(ledgerId: Long, year: String): Flow<List<Record>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM records WHERE ledgerId = :ledgerId AND type = :type AND date LIKE :yearMonth || '%'")
    fun sumByTypeAndMonth(ledgerId: Long, type: String, yearMonth: String): Flow<Double>

    @Query("SELECT categoryLabel, SUM(amount) AS total FROM records WHERE ledgerId = :ledgerId AND type = :type AND date LIKE :yearMonth || '%' GROUP BY categoryLabel ORDER BY total DESC")
    fun categoryBreakdown(ledgerId: Long, type: String, yearMonth: String): Flow<List<CategorySummary>>

    @Query("SELECT categoryLabel, SUM(amount) AS total FROM records WHERE ledgerId = :ledgerId AND type = :type AND date LIKE :year || '%' GROUP BY categoryLabel ORDER BY total DESC")
    fun categoryBreakdownYear(ledgerId: Long, type: String, year: String): Flow<List<CategorySummary>>

    @Query("SELECT categoryLabel, SUM(amount) AS total FROM records WHERE ledgerId = :ledgerId AND type = :type AND date = :date GROUP BY categoryLabel ORDER BY total DESC")
    fun categoryBreakdownDay(ledgerId: Long, type: String, date: String): Flow<List<CategorySummary>>

    @Query("SELECT SUBSTR(date,1,7) AS yearMonth, SUM(amount) AS total FROM records WHERE ledgerId = :ledgerId AND type = :type AND date >= :fromDate GROUP BY yearMonth ORDER BY yearMonth ASC")
    fun monthlyTrend(ledgerId: Long, type: String, fromDate: String): Flow<List<MonthSummary>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM records WHERE ledgerId = :ledgerId AND type = 'expense' AND date LIKE :yearMonth || '%'")
    suspend fun totalExpenseForMonth(ledgerId: Long, yearMonth: String): Double
}
