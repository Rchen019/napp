package com.moneybunny.app.data.dao

import androidx.room.*
import com.moneybunny.app.data.entity.Ledger
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {

    @Query("SELECT * FROM ledgers ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Ledger>>

    @Query("SELECT * FROM ledgers WHERE id = :id")
    suspend fun getById(id: Long): Ledger?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ledger: Ledger): Long

    @Update
    suspend fun update(ledger: Ledger)

    @Delete
    suspend fun delete(ledger: Ledger)
}
