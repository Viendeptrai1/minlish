package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.database.DeckDao
import com.example.data.database.WordDao
import com.example.data.database.StudyLogDao
import com.example.data.model.Deck
import com.example.data.model.Word
import com.example.data.model.StudyLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

class VocabularyRepository(
    private val deckDao: DeckDao,
    private val wordDao: WordDao,
    private val studyLogDao: StudyLogDao
) {
    val allDecks: Flow<List<Deck>> = deckDao.getAllDecks()
    val totalWordsCount: Flow<Int> = wordDao.getTotalWordsCountFlow()
    val totalReviewsCount: Flow<Int> = studyLogDao.getTotalReviewsCountFlow()
    val successfulReviewsCount: Flow<Int> = studyLogDao.getSuccessfulReviewsCountFlow()

    fun getWordsByDeck(deckId: Long): Flow<List<Word>> = wordDao.getWordsByDeck(deckId)

    suspend fun getDeckById(id: Long): Deck? = deckDao.getDeckById(id)

    suspend fun createDeck(name: String, description: String, tags: String): Long {
        val deck = Deck(name = name, description = description, tags = tags)
        return deckDao.insertDeck(deck)
    }

    suspend fun deleteDeck(deck: Deck) {
        deckDao.deleteDeck(deck)
    }

    suspend fun insertWord(word: Word): Long {
        return wordDao.insertWord(word)
    }

    suspend fun updateWord(word: Word) {
        wordDao.updateWord(word)
    }

    suspend fun deleteWord(word: Word) {
        wordDao.deleteWord(word)
    }

    suspend fun getDueCount(deckId: Long): Int {
        return wordDao.getDueCount(deckId, System.currentTimeMillis())
    }

    suspend fun getAllDueCount(): Int {
        return wordDao.getAllDueCount(System.currentTimeMillis())
    }

    suspend fun getTotalCount(deckId: Long): Int {
        return wordDao.getTotalCount(deckId)
    }

    suspend fun getDueWordsInDeck(deckId: Long): List<Word> {
        return wordDao.getDueWordsInDeck(deckId, System.currentTimeMillis())
    }

    suspend fun getAllDueWords(): List<Word> {
        return wordDao.getAllDueWords(System.currentTimeMillis())
    }

    suspend fun getAllReviewLogs(): List<StudyLog> {
        return studyLogDao.getLogsSince(0)
    }

    /**
     * Updates an existing vocabulary entry's learning state using the SM-2 algorithm.
     */
    suspend fun recordReview(word: Word, rating: String): Word {
        // Rating options: AGAIN, HARD, GOOD, EASY
        var reps = word.repetitions
        var ease = word.easeFactor
        var interval = word.interval

        when (rating) {
            "AGAIN" -> {
                reps = 0
                interval = 1 // Review tomorrow
                ease = maxOf(1.3f, ease - 0.2f)
            }
            "HARD" -> {
                reps = maxOf(1, reps)
                interval = 2 // Review in 2 days
                ease = maxOf(1.3f, ease - 0.15f)
            }
            "GOOD" -> {
                reps += 1
                interval = when (reps) {
                    1 -> 1
                    2 -> 4
                    else -> (interval * ease).roundToInt().coerceIn(1, 365)
                }
            }
            "EASY" -> {
                reps += 1
                interval = when (reps) {
                    1 -> 2
                    2 -> 6
                    else -> (interval * ease * 1.25f).roundToInt().coerceIn(1, 365)
                }
                ease = minOf(3.0f, ease + 0.15f)
            }
        }

        val nextReview = System.currentTimeMillis() + interval * 24L * 60L * 60L * 1000L
        val state = if (reps == 0) "NEW" else if (reps >= 3) "GRADUATED" else "LEARNING"

        val updatedWord = word.copy(
            interval = interval,
            easeFactor = ease,
            repetitions = reps,
            nextReviewTime = nextReview,
            state = state
        )

        wordDao.updateWord(updatedWord)

        // Log the event
        val log = StudyLog(
            wordId = word.id,
            deckId = word.deckId,
            rating = rating,
            intervalSet = interval,
            isSuccess = rating != "AGAIN"
        )
        studyLogDao.insertLog(log)

        return updatedWord
    }

    /**
     * Force reviews due time reduction for simulator purposes.
     * Jump in future helps users test Spaced Repetition immediately!
     */
    suspend fun simulateTimeJumpDays(days: Int) {
        val allDecksList = allDecks.first()
        val offset = days * 24L * 60L * 60L * 1000L
        for (deck in allDecksList) {
            val words = wordDao.getWordsByDeckRaw(deck.id)
            for (word in words) {
                val updated = word.copy(
                    nextReviewTime = word.nextReviewTime - offset
                )
                wordDao.updateWord(updated)
            }
        }
        Log.d("VocabularyRepository", "Time Jump of $days days simulated successfully.")
    }

    /**
     * Seeds initial default English decks of elite high-quality vocabulary cards.
     */
    suspend fun seedDatabase() {
        if (deckDao.getDecksCount() > 0) return

        Log.d("VocabularyRepository", "Seeding default flashcards database...")

        // 1. IELTS Essential
        val ieltsId = deckDao.insertDeck(Deck(
            name = "IELTS Essential",
            description = "Bộ từ vựng IELTS học thuật đột phá level 6.5 - 8.0.",
            tags = "IELTS, Academic, Level B2-C1",
            isDefault = true
        ))
        
        val ieltsWords = listOf(
            Word(
                deckId = ieltsId,
                word = "Abundant",
                pronunciation = "/əˈbʌndənt/",
                meaning = "dồi dào, phong phú, dư thừa",
                translationEnglish = "Existing or available in large quantities; overflowing.",
                example = "There is an abundant supply of fresh water and vegetation in the valley.",
                exampleMeaning = "Có nguồn cung cấp nước ngọt và thảm thực vật dồi dào trong thung lũng.",
                collocation = "abundant supply, abundant evidence, abundant natural resources",
                relatedWords = "plentiful, copious, ample, bountiful",
                note = "Mẹo hay: Từ gốc là 'abound' (tràn đầy). Đuôi '-ant' biến nó thành tính từ chỉ sự ngập tràn, dồi dào."
            ),
            Word(
                deckId = ieltsId,
                word = "Mitigate",
                pronunciation = "/ˈmɪtɪɡeɪt/",
                meaning = "giảm thiểu, giảm bớt, làm dịu",
                translationEnglish = "To make something bad, serious, or painful less severe or harmful.",
                example = "Drainage channels were built to mitigate the devastating risk of flood damage.",
                exampleMeaning = "Các kênh thoát nước được xây dựng để giảm thiểu nguy cơ tàn phá của bão lũ.",
                collocation = "mitigate risks, mitigate environmental impact, mitigate hardship",
                relatedWords = "alleviate, ease, lessen, palliate",
                note = "Mẹo hay: Liên tưởng đến 'mini-gate' (cổng nhỏ) -> thu nhỏ lại mức ảnh hưởng của bão lũ/thiệt hại."
            ),
            Word(
                deckId = ieltsId,
                word = "Pragmatic",
                pronunciation = "/præɡˈmætɪk/",
                meaning = "thực tế, thực tiễn, thực dụng",
                translationEnglish = "Dealing with problems in a sensible, realistic way rather than following original theory.",
                example = "We need to adopt a pragmatic approach to solve this urgent energy shortage challenge.",
                exampleMeaning = "Chúng ta cần áp dụng một phương pháp thực tế để giải quyết thách thức thiếu hụt năng lượng khẩn cấp này." ,
                collocation = "pragmatic approach, pragmatic solution, pragmatic attitude",
                relatedWords = "practical, realistic, functional, businesslike",
                note = "Mẹo từ: 'Pragmatic' liên quan mật thiết tới 'practice' (thực tế, thực hành)."
            ),
            Word(
                deckId = ieltsId,
                word = "Plausible",
                pronunciation = "/ˈplɔːzəbəl/",
                meaning = "hợp lý, đáng tin cậy, khả thi",
                translationEnglish = "Seeming reasonable, probable, or worthy of belief.",
                example = "The detective found her alibi completely plausible after verifying the timestamps.",
                exampleMeaning = "Thám tử nhận thấy chứng cứ ngoại phạm của cô ấy hoàn toàn đáng tin sau khi xác minh mốc thời gian.",
                collocation = "plausible explanation, plausible excuse, plausible scenario",
                relatedWords = "credible, reasonable, believable, persuasive",
                note = "Độ tin cậy: 'Plausible' là hợp lý, đáng tin (>< implausible)."
            ),
            Word(
                deckId = ieltsId,
                word = "Aesthetic",
                pronunciation = "/esˈθetɪk/",
                meaning = "thẩm mỹ, có óc thẩm mỹ",
                translationEnglish = "Concerned with beauty, art, or the appreciation of physical beauty.",
                example = "The sculpture was designed for purely aesthetic reasons rather than functional ones.",
                exampleMeaning = "Bức tượng điêu khắc được thiết kế thuần túy vì lý do thẩm mỹ thay vì tính năng sử dụng.",
                collocation = "aesthetic appeal, aesthetic pleasure, aesthetic criteria",
                relatedWords = "artistic, gorgeous, beautiful, stylized",
                note = "Văn hóa: Chữ 'aesthetic' thường được giới trẻ dùng làm tính từ tả phong cách thiết kế đẹp, nghệ thuật."
            )
        )

        // 2. Daily Communication
        val dailyId = deckDao.insertDeck(Deck(
            name = "Interactive Slang & Speaking",
            description = "Tiếng Anh giao tiếp hàng ngày tự nhiên, gần gũi, ấm cúng.",
            tags = "Speaking, Casual, Daily",
            isDefault = true
        ))

        val dailyWords = listOf(
            Word(
                deckId = dailyId,
                word = "Cozy",
                pronunciation = "/ˈkoʊzi/",
                meaning = "ấm cúng, thoải mái, dễ chịu",
                translationEnglish = "Warm, comfortable, and pleasant, especially in a small enclosed space.",
                example = "We thoroughly enjoyed a cozy weekend in a mountain cabin with a fireplace.",
                exampleMeaning = "Chúng tôi hoàn toàn thích thú với một ngày cuối tuần ấm cúng trong căn nhà nhỏ trên núi có lò sưởi.",
                collocation = "cozy room, cozy fire, cozy corner, feel cozy",
                relatedWords = "comfortable, snug, warm, homey",
                note = "Cảm xúc: Gợi không khí ấm áp, thường ấm áp và dễ chịu trong trời đông."
            ),
            Word(
                deckId = dailyId,
                word = "Vibrant",
                pronunciation = "/ˈvaɪbrənt/",
                meaning = "sôi nổi, đầy sức sống, rực rỡ",
                translationEnglish = "Full of energy, enthusiasm, and life; bright or clean-colored.",
                example = "Ho Chi Minh City has an extremely vibrant and active food street scene at night.",
                exampleMeaning = "Thành phố Hồ CHí Minh có một bối cảnh phố ẩm thực đêm cực kỳ sôi động và rực rỡ sức sống.",
                collocation = "vibrant colors, vibrant atmosphere, vibrant community",
                relatedWords = "energetic, lively, animated, sparkling",
                note = "Phạt âm: Chú ý chữ 'v' rung rõ, để mang lại cảm giác năng lượng dồi dào."
            ),
            Word(
                deckId = dailyId,
                word = "Exquisite",
                pronunciation = "/ɪkˈskwɪzɪt/",
                meaning = "tinh xảo, tuyệt mỹ, sâu sắc",
                translationEnglish = "Extremely beautiful and delicately made or crafted.",
                example = "She wore an exquisite gold necklace handcrafted by a local Vietnamese artisan.",
                exampleMeaning = "Cô ấy đeo một chiếc vòng cổ vàng tinh xảo được chế tác thủ công bởi một nghệ nhân Việt Nam tại địa phương.",
                collocation = "exquisite design, exquisite meal, exquisite taste of wine",
                relatedWords = "delicate, exceptional, refined, superb",
                note = "Khen ngợi: Cực kỳ tinh xảo và sang trọng, dùng để khen kiến trúc, trang sức, đồ dùng cực đẹp."
            ),
            Word(
                deckId = dailyId,
                word = "Spontaneous",
                pronunciation = "/spɒnˈteɪniəs/",
                meaning = "tự nhiên, tự phát, không chuẩn bị trước",
                translationEnglish = "Performed or occurring as a result of a sudden inner impulse, without planning.",
                example = "When they received the brilliant news, they joined in a spontaneous celebration.",
                exampleMeaning = "Khi nhận được tin tức xuất sắc đó, họ bèn tham gia ngay vào một buổi ăn mừng tự phát đầy phấn khởi.",
                collocation = "spontaneous reaction, spontaneous applause, spontaneous decision",
                relatedWords = "unplanned, impulsive, natural, extempore",
                note = "Học nói: 'Spontaneous' chỉ hành động bộc phát đầy thú vị, làm ngay không đắn đo."
            )
        )

        // 3. Business Vocabulary
        val businessId = deckDao.insertDeck(Deck(
            name = "Business Synergy",
            description = "Thuật ngữ tiếng Anh chuyên nghiệp cho công việc, đàm phán và văn phòng.",
            tags = "Business, Workplace, Office",
            isDefault = true
        ))

        val businessWords = listOf(
            Word(
                deckId = businessId,
                word = "Collaborate",
                pronunciation = "/kəˈlæbəreɪt/",
                meaning = "hợp tác, phối hợp làm việc",
                translationEnglish = "Work jointly on an activity or project to produce or create something.",
                example = "Global developers collaborate online across time zones using cloud platforms.",
                exampleMeaning = "Các lập trình viên toàn cầu cùng hợp tác trực tuyến xuyên múi giờ bằng các nền tảng đám mây.",
                collocation = "collaborate on a project, collaborate with team, closely collaborate",
                relatedWords = "cooperate, join forces, team up, pool resources",
                note = "Văn phòng: Giao tiếp làm việc nhóm hay cần từ 'Collaborative environment'."
            ),
            Word(
                deckId = businessId,
                word = "Leverage",
                pronunciation = "/ˈlevərɪdʒ/",
                meaning = "tận dụng, khai thác triệt để sức mạnh",
                translationEnglish = "Use something to maximum advantage to achieve a grander result.",
                example = "The startup decided to leverage AI technology to deliver rapid responses.",
                exampleMeaning = "Công ty khởi nghiệp quyết định tận dụng công nghệ AI để cung cấp các phản hồi siêu tốc.",
                collocation = "leverage technology, leverage assets, leverage relationships",
                relatedWords = "utilize, exploit, capitalize on, draw on",
                note = "Chiến lược: Ý nói tận dụng một đòn bẩy sẵn có để nâng cao hiệu suất làm việc gấp nhiều lần."
            ),
            Word(
                deckId = businessId,
                word = "Feasible",
                pronunciation = "/ˈfiːzəbəl/",
                meaning = "khả thi, có thể thực hiện được",
                translationEnglish = "Possible to do easily or conveniently; realistic to achieve.",
                example = "Is it budget-feasible to deploy this dynamic feature inside the next sprint?",
                exampleMeaning = "Liệu có khả thi về mặt ngân sách để triển khai tính năng động này trong chu kỳ nước rút tiếp theo không?",
                collocation = "feasible plan, feasible alternative, economically feasible",
                relatedWords = "practicable, workable, viable, achievable",
                note = "Quản lý: 'Feasibility study' là báo cáo nghiên cứu tính khả thi của dự án trước khi xuống tiền đầu tư."
            )
        )

        for (word in ieltsWords) { wordDao.insertWord(word) }
        for (word in dailyWords) { wordDao.insertWord(word) }
        for (word in businessWords) { wordDao.insertWord(word) }

        Log.d("VocabularyRepository", "Seeding default data successfully completed.")
    }
}
