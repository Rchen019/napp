package com.moneybunny.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "records",
    foreignKeys = [ForeignKey(
        entity = Ledger::class,
        parentColumns = ["id"],
        childColumns = ["ledgerId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("ledgerId"), Index("date")]
)
data class Record(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ledgerId: Long,
    val type: String,          // "expense" | "income"
    val categoryId: String,
    val categoryLabel: String,
    val amount: Double,
    val note: String = "",
    val date: String,          // yyyy-MM-dd
    val createdAt: Long = System.currentTimeMillis()
)
