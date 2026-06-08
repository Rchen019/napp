package com.moneybunny.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_categories")
data class CustomCategory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,        // "expense" | "income"
    val label: String,
    val emoji: String = "🏷️",
    val colorHex: String = "#C9AAFF"
)
