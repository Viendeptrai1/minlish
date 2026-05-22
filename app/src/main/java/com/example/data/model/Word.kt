package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "words",
    foreignKeys = [
        ForeignKey(
            entity = Deck::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Word(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deckId: Long,
    val word: String,
    val pronunciation: String,
    val meaning: String, // Vietnamese meaning
    val translationEnglish: String = "", // English description
    val example: String, // Example sentence in English
    val exampleMeaning: String = "", // Vietnamese translation of example
    val collocation: String = "", // Word collocations
    val relatedWords: String = "", // Synonyms or related words
    val note: String = "", // Personal user note
    val createdAt: Long = System.currentTimeMillis(),

    // Spaced Repetition (SRS) parameters - SM-2
    val interval: Int = 0, // days
    val easeFactor: Float = 2.5f,
    val repetitions: Int = 0,
    val nextReviewTime: Long = System.currentTimeMillis(), // Due timestamp
    val state: String = "NEW" // NEW, LEARNING, GRADUATED
) {
    val isDue: Boolean
        get() = System.currentTimeMillis() >= nextReviewTime
}
