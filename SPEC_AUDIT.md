# MinLish App — Đối chiếu Spec & Hiện trạng Codebase

> Tài liệu tổng hợp: kiến trúc dữ liệu, số lượng từ vựng, checklist yêu cầu theo spec, mức hoàn thành từng module.  
> Cập nhật: 2026-05-21

---

## 1. Tóm tắt nhanh

| Hạng mục | Kết luận |
|----------|----------|
| Database local (Room/SQLite) | **Có** — `minlish_database`, entities: Deck, Word, StudyLog |
| Database cloud / backend | **Không** |
| Từ vựng mặc định (seed) | **12 từ** / 3 bộ — **quá ít** cho app học từ |
| Mức hoàn thành spec ước lượng | **~45–50%** |
| Định dạng file này | Markdown (`.md`) — dễ đọc người + AI |

---

## 2. Kiến trúc dữ liệu

### 2.1 Local database (đã có)

- **Công nghệ:** Android Room + SQLite
- **File DB:** `minlish_database`
- **Định nghĩa:** `app/src/main/java/com/example/data/database/AppDatabase.kt`

| Entity | Mục đích |
|--------|----------|
| `Deck` | Bộ từ vựng (tên, mô tả, tags) |
| `Word` | Từ + tham số SM-2 (interval, easeFactor, repetitions, nextReviewTime, state) |
| `StudyLog` | Lịch sử ôn tập (rating, isSuccess, timestamp) |

**DAO:** `DeckDao`, `WordDao`, `StudyLogDao`  
**Repository:** `VocabularyRepository`  
**ViewModel:** `MainViewModel` khởi tạo DB qua `AppDatabase.getDatabase()`

### 2.2 Chưa có

- Firebase Firestore / Supabase / PostgreSQL / API backend
- Đồng bộ đa thiết bị
- JWT, bcrypt, đăng ký/đăng nhập thật

### 2.3 Lưu trữ khác

- **Hồ sơ người dùng:** `SharedPreferences` (`minlish_profile_prefs`) — tên, email, goal, level, onboarding flag
- **AI tra từ:** `GeminiClient` (Retrofit/OkHttp) — không lưu server, chỉ gọi API khi tra từ

### 2.4 Dependencies liên quan (`app/build.gradle.kts`)

- `androidx.room.runtime`, `androidx.room.ktx`, KSP compiler — **dùng**
- `firebase.bom` — khai báo nhưng `firebase.ai` **comment**, source **không dùng Firebase**

---

## 3. Từ vựng — Số lượng & nguồn

### 3.1 Seed mặc định (`VocabularyRepository.seedDatabase()`)

Chỉ chạy khi DB trống (`deckDao.getDecksCount() == 0`).

| Bộ | Tags (tóm tắt) | Số từ |
|----|----------------|-------|
| IELTS Essential | IELTS, Academic, B2–C1 | 5 |
| Interactive Slang & Speaking | Speaking, Casual, Daily | 4 |
| Business Synergy | Business, Workplace | 3 |
| **Tổng** | | **12** |

**Ví dụ từ IELTS:** Abundant, Mitigate, Pragmatic, Plausible, Aesthetic  
**Ví dụ Daily:** Cozy, Vibrant, Exquisite, Spontaneous  
**Ví dụ Business:** Collaborate, Leverage, Feasible  

Mỗi từ seed có đủ: pronunciation, meaning, translationEnglish, example, exampleMeaning, collocation, relatedWords, note.

### 3.2 Bổ sung từ vựng (người dùng / dev)

- Thêm thủ công: `WordAddEditScreen` → `MainViewModel.addWordToDeck()`
- Tra AI: `GeminiClient.lookupWord()` → lưu vào deck
- **Không có:** import CSV/Excel, export, sửa từ (chỉ thêm + xóa)

### 3.3 Khuyến nghị

- Mở rộng seed lên **50–100 từ/bộ** hoặc
- Thêm **import CSV** để không hardcode hàng trăm từ trong Kotlin

---

## 4. Đối chiếu Spec — Checklist chi tiết

### 4.1 Mục tiêu & phạm vi (§1)

| Yêu cầu | Trạng thái | Ghi chú |
|---------|------------|---------|
| Flashcard | ✅ | `Flashcard.kt`, flip 3D `rotationY` |
| Spaced Repetition | ✅ | SM-2 trong `recordReview()` |
| Context-based learning | ✅ | example, collocation, relatedWords, note trên mặt sau thẻ |
| Tạo / học bộ từ | ✅ | FAB deck, học qua `LearningScreen` |
| Nhắc học thông minh | ⚠️ | SRS tính `nextReviewTime`; không push notification thật |
| Theo dõi tiến độ | ⚠️ | Dashboard có stats; retention chart minh họa |

---

### 4.2 Module 1 — User Management

| ID | Yêu cầu | Trạng thái | File / ghi chú |
|----|---------|------------|----------------|
| 3.1.1 | Đăng ký email + password | ❌ | Onboarding chỉ nhập email, không password, không server |
| 3.1.1 | Google login | ❌ | Không có Google Sign-In |
| 3.1.2 | Hồ sơ: Tên | ✅ | `OnboardingScreen`, `SettingsScreen`, prefs |
| 3.1.2 | Mục tiêu học (IELTS, giao tiếp…) | ✅ | Chips: IELTS 7.5+, TOEIC, Giao tiếp, Công sở, Du lịch |
| 3.1.2 | Level A1–C2 | ✅ | A1–C1 trong onboarding (thiếu C2 trong list) |
| — | Logout / reset onboarding | ⚠️ | `logout()` chỉ reset flag onboarding, không xóa session auth |

**Mức module:** ~40%

---

### 4.3 Module 2 — Vocabulary Management

| ID | Yêu cầu | Trạng thái | File / ghi chú |
|----|---------|------------|----------------|
| 3.2.1 | Tạo bộ: tên, mô tả, tags | ✅ | `DashboardScreen` dialog → `addDeck()` |
| 3.2.1 | Xóa bộ | ✅ | `DeckDetailsScreen` |
| 3.2.2 | Word | ✅ | `Word.word` |
| 3.2.2 | Pronunciation | ✅ | `Word.pronunciation` |
| 3.2.2 | Meaning | ✅ | `Word.meaning` (VN) |
| 3.2.2 | Description (English) | ✅ | `Word.translationEnglish` |
| 3.2.2 | Example | ✅ | `Word.example` + `exampleMeaning` |
| 3.2.2 | Collocation | ✅ | `Word.collocation` |
| 3.2.2 | Related words | ✅ | `Word.relatedWords` |
| 3.2.2 | Note | ✅ | `Word.note` |
| 3.2.2 | Sửa từ (edit) | ❌ | Có `updateWord()` trong repo nhưng **không có UI edit** |
| 3.2.2 | Xóa từ | ✅ | `DeckDetailsScreen` |
| 3.2.2 | AI generate từ | ✅+ | Thêm ngoài spec: `GeminiClient` |
| 3.2.3 | Import CSV / Excel | ❌ | |
| 3.2.3 | Export bộ từ | ❌ | |

**Mức module:** ~60%

---

### 4.4 Module 3 — Learning Module

| ID | Yêu cầu | Trạng thái | File / ghi chú |
|----|---------|------------|----------------|
| 3.3.1 | Front: word | ✅ | `Flashcard` mặt trước |
| 3.3.1 | Back: meaning + example | ✅ | Mặt sau + collocation, note |
| 3.3.1 | Flip animation | ✅ | `animateFloatAsState` rotationY 500ms |
| 3.3.2 | Again / Hard / Good / Easy | ✅ | `LearningScreen` 4 nút |
| 3.3.2 | Next review time | ✅ | `nextReviewTime` ms epoch |
| 3.3.2 | Ease factor | ✅ | `easeFactor`, cập nhật theo rating |
| 3.3.2 | Thuật toán SM-2 | ✅ | `VocabularyRepository.recordReview()` |
| 3.3.3 | Số từ mới mỗi ngày (cấu hình) | ❌ | Chỉ **hiển thị** `newWordsCount` trên Dashboard |
| 3.3.3 | Số từ cần ôn (cấu hình) | ❌ | Chỉ **hiển thị** `reviewWordsCount` |
| — | Time machine test SRS | ✅+ | `simulateTimeJumpDays()` — công cụ dev/demo |

**Mức module:** ~80%

---

### 4.5 Module 4 — Practice Module

| Yêu cầu spec | Trạng thái | Ghi chú |
|--------------|------------|---------|
| Practice Module riêng (quiz, listening, v.v.) | ❌ | Chỉ có flashcard SRS trong `LearningScreen` |

**Mức module:** ~20% (gộp vào Learning)

---

### 4.6 Module 5 — Analytics & Progress

| ID | Yêu cầu | Trạng thái | File / ghi chú |
|----|---------|------------|----------------|
| 3.4.1 | Số từ đã học | ✅ | `totalWordsCount` |
| 3.4.1 | Streak | ✅ | `countStreaks()` từ `StudyLog` |
| 3.4.1 | Accuracy % | ✅ | success / total logs |
| 3.4.2 | Daily activity chart | ✅ | `ActivityWeeklyChart` — **dữ liệu thật** từ logs |
| 3.4.2 | Retention rate | ❌ | `RetentionCurveChart` = **đồ thị Ebbinghaus minh họa**, không tính từ DB |
| 3.4.3 | Level estimation tự động | ❌ | User tự chọn CEFR lúc onboarding |
| 3.4.3 | Beginner / Intermediate / Advanced | ❌ | Không map từ performance |

**Mức module:** ~50%

---

### 4.7 Module 6 — Notification System

| ID | Yêu cầu | Trạng thái | File / ghi chú |
|----|---------|------------|----------------|
| 3.5 | Nhắc học mỗi ngày | ❌ | UI Switch trong `SettingsScreen`, **không lưu prefs**, không schedule |
| 3.5 | Nhắc từ đến hạn ôn | ❌ | |
| 3.5 | Push notification | ❌ | Không `POST_NOTIFICATIONS`, WorkManager, AlarmManager |
| 3.5 | Email notification | ❌ | |
| — | Mô phỏng nhắc | ⚠️ | Nút "Mô phỏng" → `Toast` giả |

**Mức module:** ~10%

---

### 4.8 Yêu cầu phi chức năng (§4)

| ID | Yêu cầu | Trạng thái | Ghi chú |
|----|---------|------------|---------|
| 4.1 | Load < 2s | ⚠️ | App local, chưa benchmark formal |
| 4.1 | 1k user concurrent | ❌ | Không có server; không áp dụng cho app offline |
| 4.2 | JWT authentication | ❌ | |
| 4.2 | Encrypt password (bcrypt) | ❌ | |
| 4.3 | UI/UX đơn giản, hiệu quả | ✅ | Jetpack Compose Material 3 |

---

## 5. Bảng tổng hợp module

```
User Management        ████░░░░░░  ~40%
Vocabulary Management  ██████░░░░  ~60%
Learning Engine (SRS)  ████████░░  ~80%
Practice Module        ██░░░░░░░░  ~20%
Analytics & Progress   █████░░░░░  ~50%
Notification System    █░░░░░░░░░  ~10%
────────────────────────────────────────
TỔNG SPEC (ước lượng)  █████░░░░░  ~45–50%
```

---

## 6. File map — Tham chiếu nhanh

| Chức năng | Đường dẫn chính |
|-----------|-----------------|
| DB | `app/src/main/java/com/example/data/database/AppDatabase.kt` |
| Models | `data/model/Deck.kt`, `Word.kt`, `StudyLog.kt` |
| SRS logic | `data/repository/VocabularyRepository.kt` |
| Seed data | `VocabularyRepository.seedDatabase()` (dòng ~161–348) |
| ViewModel | `ui/viewmodel/MainViewModel.kt` |
| Onboarding / profile | `ui/screens/OnboardingScreen.kt` |
| Dashboard | `ui/screens/DashboardScreen.kt` |
| Học flashcard | `ui/screens/LearningScreen.kt` |
| Flashcard UI | `ui/components/Flashcard.kt` |
| Thêm từ | `ui/screens/WordAddEditScreen.kt` |
| Chi tiết bộ | `ui/screens/DeckDetailsScreen.kt` |
| Cài đặt / nhắc giả | `ui/screens/SettingsScreen.kt` |
| Biểu đồ | `ui/components/CustomCharts.kt` |
| Gemini API | `data/api/GeminiClient.kt` |
| Navigation | `MainActivity.kt` |

---

## 7. Điểm mạnh hiện tại

1. **SRS SM-2** hoạt động thật, có `StudyLog` cho analytics cơ bản  
2. **Flashcard** giàu ngữ cảnh (collocation, ví dụ, mẹo nhớ)  
3. **Gemini** hỗ trợ tra/generate từ nhanh  
4. **Room** ổn cho offline-first, không phụ thuộc mạng khi học  

---

## 8. Roadmap đề xuất (ưu tiên)

| Ưu tiên | Hạng mục | Effort ước lượng |
|---------|----------|------------------|
| P0 | Mở rộng seed hoặc import CSV | Trung bình |
| P1 | UI sửa từ + export deck (JSON/CSV) | Trung bình |
| P1 | Cài đặt daily goal (từ mới / ôn mỗi ngày) | Nhỏ |
| P2 | Notification thật (WorkManager + AlarmManager) | Trung bình |
| P2 | Retention rate từ `StudyLog` thật | Nhỏ–trung bình |
| P3 | Auth (email/Google) + backend + JWT | Lớn |
| P3 | Practice module (quiz, điền từ, v.v.) | Lớn |

---

## 9. Ghi chú định dạng file

| Định dạng | Khi nào dùng |
|-----------|--------------|
| **Markdown (`.md`)** | Spec, audit, README — **khuyến nghị** (file này) |
| `.txt` | Plain text, không bảng/format |
| `.json` | Config, API schema, tooling tự động — khó đọc tay cho audit dài |

**Agent/Cursor đọc tốt nhất:** Markdown có cấu trúc heading + bảng + checklist.

---

## 10. Spec gốc (tóm tắt mục lục)

1. Giới thiệu — Flashcard, SRS, context-based; đối tượng: HS/SV, IELTS/TOEIC, người đi làm  
2. Modules: User, Vocabulary, Learning, Practice, Analytics, Notification  
3. Chức năng: đăng nhập, hồ sơ, bộ từ, import/export, flashcard, SM-2, daily plan, dashboard, biểu đồ, level estimation, notification  
4. Phi chức năng: performance, security (JWT/bcrypt), usability  

---

*Tạo từ phiên review codebase MinLish — Android Kotlin + Jetpack Compose.*
