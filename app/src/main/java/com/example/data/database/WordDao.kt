package com.example.data.database

import androidx.room.*
import com.example.data.model.Word
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words WHERE deckId = :deckId ORDER BY createdAt DESC")
    fun getWordsByDeck(deckId: Long): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE deckId = :deckId ORDER BY createdAt DESC")
    suspend fun getWordsByDeckRaw(deckId: Long): List<Word>

    @Query("SELECT * FROM words WHERE id = :id")
    suspend fun getWordById(id: Long): Word?

    @Query("SELECT * FROM words WHERE word = :word LIMIT 1")
    suspend fun getWordByText(word: String): Word?

    @Query("SELECT * FROM words WHERE deckId = :deckId AND nextReviewTime <= :currentTime ORDER BY nextReviewTime ASC")
    suspend fun getDueWordsInDeck(deckId: Long, currentTime: Long): List<Word>

    @Query("SELECT * FROM words WHERE nextReviewTime <= :currentTime ORDER BY nextReviewTime ASC")
    suspend fun getAllDueWords(currentTime: Long): List<Word>

    @Query("SELECT COUNT(*) FROM words WHERE deckId = :deckId AND nextReviewTime <= :currentTime")
    suspend fun getDueCount(deckId: Long, currentTime: Long): Int

    @Query("SELECT COUNT(*) FROM words WHERE nextReviewTime <= :currentTime")
    suspend fun getAllDueCount(currentTime: Long): Int

    @Query("SELECT COUNT(*) FROM words WHERE deckId = :deckId")
    suspend fun getTotalCount(deckId: Long): Int

    @Query("SELECT COUNT(*) FROM words")
    fun getTotalWordsCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: Word): Long

    @Update
    suspend fun updateWord(word: Word)

    @Delete
    suspend fun deleteWord(word: Word)
}
