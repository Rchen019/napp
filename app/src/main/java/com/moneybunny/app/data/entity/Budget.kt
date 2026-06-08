package com.moneybunny.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "budgets",
    primaryKeys = ["ledgerId", "yearMonth"],
    foreignKeys = [ForeignKey(
        entity = Ledger::class,
        parentColumns = ["id"],
        childColumns = ["ledgerId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("ledgerId")]
)
data class Budget(
    val ledgerId: Long,
    val yearMonth: String,   // yyyy-MM
    val amount: Double,
    val alertPercent: Int = 80   // notify when spend reaches this % of budget
)
