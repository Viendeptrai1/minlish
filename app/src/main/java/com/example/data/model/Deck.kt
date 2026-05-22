package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "decks")
data class Deck(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val tags: String, // Comma-separated tags, e.g., "IELTS, Academic"
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
