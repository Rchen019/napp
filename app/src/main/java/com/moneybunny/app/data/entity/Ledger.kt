package com.moneybunny.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ledgers")
data class Ledger(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val emoji: String = "📒",
    val colorHex: String = "#FF8FA3",
    val createdAt: Long = System.currentTimeMillis()
)
