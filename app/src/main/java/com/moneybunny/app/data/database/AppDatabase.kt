package com.moneybunny.app.data.database

import android.content.Context
import androidx.room.*
import com.moneybunny.app.data.dao.*
import com.moneybunny.app.data.entity.*

@Database(
    entities = [Ledger::class, Record::class, Budget::class, CustomCategory::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun ledgerDao(): LedgerDao
    abstract fun recordDao(): RecordDao
    abstract fun budgetDao(): BudgetDao
    abstract fun customCategoryDao(): CustomCategoryDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "moneybunny.db"
                ).build().also { INSTANCE = it }
            }
    }
}
