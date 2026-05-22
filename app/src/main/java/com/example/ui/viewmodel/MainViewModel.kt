package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.api.GeminiClient
import com.example.data.api.GeneratedWordResult
import com.example.data.model.Deck
import com.example.data.model.Word
import com.example.data.model.StudyLog
import com.example.data.repository.VocabularyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed interface LookupUiState {
    object Idle : LookupUiState
    object Loading : LookupUiState
    data class Success(val result: GeneratedWordResult) : LookupUiState
    data class Error(val message: String) : LookupUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    val repository = VocabularyRepository(
        database.deckDao(),
        database.wordDao(),
        database.studyLogDao()
    )

    // --- User Profile State (SharedPreferences) ---
    private val prefs = application.getSharedPreferences("minlish_profile_prefs", Context.MODE_PRIVATE)
    
    private val _userName = MutableStateFlow("Quốc Viên")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userGoal = MutableStateFlow("IELTS 7.5")
    val userGoal: StateFlow<String> = _userGoal.asStateFlow()

    private val _userLevel = MutableStateFlow("B2 - Upper Intermediate")
    val userLevel: StateFlow<String> = _userLevel.asStateFlow()

    private val _userEmail = MutableStateFlow("phanquocvien.123@gmail.com")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _isOnboardingCompleted = MutableStateFlow(false)
    val isOnboardingCompleted: StateFlow<Boolean> = _isOnboardingCompleted.asStateFlow()

    // --- Decks & Words States ---
    val allDecks: StateFlow<List<Deck>> = repository.allDecks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalWordsCount: StateFlow<Int> = repository.totalWordsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalReviewsCount: StateFlow<Int> = repository.totalReviewsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // --- Active Study State ---
    private val _activeDeck = MutableStateFlow<Deck?>(null)
    val activeDeck: StateFlow<Deck?> = _activeDeck.asStateFlow()

    private val _activeReviewList = MutableStateFlow<List<Word>>(emptyList())
    val activeReviewList: StateFlow<List<Word>> = _activeReviewList.asStateFlow()

    private val _currentReviewIndex = MutableStateFlow(0)
    val currentReviewIndex: StateFlow<Int> = _currentReviewIndex.asStateFlow()

    // --- Interactive Gemini Lookup UI State ---
    private val _lookupState = MutableStateFlow<LookupUiState>(LookupUiState.Idle)
    val lookupState: StateFlow<LookupUiState> = _lookupState.asStateFlow()

    // --- Analytics States ---
    private val _streakCount = MutableStateFlow(0)
    val streakCount: StateFlow<Int> = _streakCount.asStateFlow()

    private val _accuracyPercent = MutableStateFlow(100)
    val accuracyPercent: StateFlow<Int> = _accuracyPercent.asStateFlow()

    init {
        loadUserProfile()
        viewModelScope.launch {
            // Seed base values if database is empty
            repository.seedDatabase()
            calculateAnalytics()
        }
    }

    private fun loadUserProfile() {
        _userName.value = prefs.getString("user_name", "Quốc Viên") ?: "Quốc Viên"
        _userGoal.value = prefs.getString("user_goal", "IELTS 7.5") ?: "IELTS 7.5"
        _userLevel.value = prefs.getString("user_level", "B2 - Upper Intermediate") ?: "B2 - Upper Intermediate"
        _userEmail.value = prefs.getString("user_email", "phanquocvien.123@gmail.com") ?: "phanquocvien.123@gmail.com"
        _isOnboardingCompleted.value = prefs.getBoolean("onboarding_completed", false)
    }

    fun saveUserProfile(name: String, email: String, goal: String, level: String) {
        viewModelScope.launch {
            prefs.edit().apply {
                putString("user_name", name)
                putString("user_email", email)
                putString("user_goal", goal)
                putString("user_level", level)
                putBoolean("onboarding_completed", true)
                apply()
            }
            _userName.value = name
            _userEmail.value = email
            _userGoal.value = goal
            _userLevel.value = level
            _isOnboardingCompleted.value = true
        }
    }

    fun logout() {
        prefs.edit().putBoolean("onboarding_completed", false).apply()
        _isOnboardingCompleted.value = false
    }

    // --- Deck Operations ---
    fun addDeck(name: String, description: String, tags: String) {
        viewModelScope.launch {
            repository.createDeck(name, description, tags)
        }
    }

    fun removeDeck(deck: Deck) {
        viewModelScope.launch {
            repository.deleteDeck(deck)
        }
    }

    // --- Word Management ---
    fun addWordToDeck(
        deckId: Long,
        wordText: String,
        pronunciation: String,
        meaning: String,
        translationEnglish: String,
        example: String,
        exampleMeaning: String,
        collocation: String,
        relatedWords: String,
        note: String
    ) {
        viewModelScope.launch {
            val newWord = Word(
                deckId = deckId,
                word = wordText,
                pronunciation = pronunciation,
                meaning = meaning,
                translationEnglish = translationEnglish,
                example = example,
                exampleMeaning = exampleMeaning,
                collocation = collocation,
                relatedWords = relatedWords,
                note = note
            )
            repository.insertWord(newWord)
            calculateAnalytics()
        }
    }

    fun deleteWord(word: Word) {
        viewModelScope.launch {
            repository.deleteWord(word)
            calculateAnalytics()
        }
    }

    // --- AI-Powered Vocabulary Generation ---
    fun startGeminiLookup(wordText: String) {
        if (wordText.isBlank()) return
        _lookupState.value = LookupUiState.Loading

        viewModelScope.launch {
            val result = GeminiClient.lookupWord(wordText)
            if (result != null) {
                _lookupState.value = LookupUiState.Success(result)
            } else {
                _lookupState.value = LookupUiState.Error("Không tìm thấy thông tin từ vựng hoặc có lỗi Internet.")
            }
        }
    }

    fun resetLookupState() {
        _lookupState.value = LookupUiState.Idle
    }

    // --- Study Engine Flow ---
    fun startStudySession(deck: Deck, srsOnly: Boolean = true) {
        viewModelScope.launch {
            _activeDeck.value = deck
            val words = if (srsOnly) {
                repository.getDueWordsInDeck(deck.id)
            } else {
                repository.getWordsByDeck(deck.id).first()
            }
            
            // If user did general learning but there are no cards due, we can fall back to general learning
            _activeReviewList.value = if (words.isEmpty() && srsOnly) {
                // Return all words so they can slide review if they want
                repository.getWordsByDeck(deck.id).first().shuffled()
            } else {
                words.shuffled()
            }
            _currentReviewIndex.value = 0
        }
    }

    fun recordReviewAndNext(rating: String) {
        val list = _activeReviewList.value
        val index = _currentReviewIndex.value
        if (index >= list.size) return

        val currentWord = list[index]
        viewModelScope.launch {
            repository.recordReview(currentWord, rating)
            _currentReviewIndex.value = index + 1
            calculateAnalytics()
        }
    }

    fun jumpTimeMachineDays(days: Int) {
        viewModelScope.launch {
            repository.simulateTimeJumpDays(days)
            calculateAnalytics()
        }
    }

    // --- Advanced Live Statistics Calculation ---
    fun calculateAnalytics() {
        viewModelScope.launch {
            val logs = repository.getAllReviewLogs()
            if (logs.isEmpty()) {
                _streakCount.value = 0
                _accuracyPercent.value = 100
                return@launch
            }

            // 1. Calculate accuracy (SUCCESS count / TOTAL count)
            val successfulCount = logs.count { it.isSuccess }
            _accuracyPercent.value = ((successfulCount.toFloat() / logs.size.toFloat()) * 100).toInt()

            // 2. Calculate daily streak
            _streakCount.value = countStreaks(logs)
        }
    }

    private fun countStreaks(logs: List<StudyLog>): Int {
        if (logs.isEmpty()) return 0

        // Parse timestamps to unique calendar dates (yyyy-MM-dd)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateStrings = logs.map { sdf.format(Date(it.timestamp)) }.toSet()

        val calendar = Calendar.getInstance()
        var streak = 0

        // Check back from today
        val todayStr = sdf.format(calendar.time)
        val yesterdayCalendar = calendar.clone() as Calendar
        yesterdayCalendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStr = sdf.format(yesterdayCalendar.time)

        // Streak continues if study was done today or yesterday at least
        val hasLogToday = dateStrings.contains(todayStr)
        val hasLogYesterday = dateStrings.contains(yesterdayStr)

        if (!hasLogToday && !hasLogYesterday) {
            return 0
        }

        // Keep rolling backward from today or yesterday depending on where starting
        var checkCalendar = if (hasLogToday) calendar else yesterdayCalendar
        while (true) {
            val checkStr = sdf.format(checkCalendar.time)
            if (dateStrings.contains(checkStr)) {
                streak++
                checkCalendar.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }
}
