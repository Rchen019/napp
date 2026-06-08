package com.moneybunny.app.data.dao

import androidx.room.*
import com.moneybunny.app.data.entity.Budget
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets WHERE ledgerId = :ledgerId AND yearMonth = :yearMonth")
    fun get(ledgerId: Long, yearMonth: String): Flow<Budget?>

    @Query("SELECT * FROM budgets WHERE ledgerId = :ledgerId AND yearMonth = :yearMonth")
    suspend fun getOnce(ledgerId: Long, yearMonth: String): Budget?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: Budget)

    @Delete
    suspend fun delete(budget: Budget)
}
