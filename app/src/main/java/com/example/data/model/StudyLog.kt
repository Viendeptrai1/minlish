package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_logs")
data class StudyLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wordId: Long,
    val deckId: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val rating: String, // AGAIN, HARD, GOOD, EASY
    val intervalSet: Int, // The interval that was set
    val isSuccess: Boolean // True if user did not choose AGAIN
)
