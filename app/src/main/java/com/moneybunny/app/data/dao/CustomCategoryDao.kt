package com.moneybunny.app.data.dao

import androidx.room.*
import com.moneybunny.app.data.entity.CustomCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomCategoryDao {

    @Query("SELECT * FROM custom_categories WHERE type = :type")
    fun getByType(type: String): Flow<List<CustomCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cat: CustomCategory): Long

    @Delete
    suspend fun delete(cat: CustomCategory)
}
