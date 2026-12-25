package com.aispeakingfriend.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class TutorResponse(
    val reply: String,
    val speakLanguage: String,
    val hasCorrection: Boolean,
    val originalSentence: String,
    val correctedSentence: String,
    val explanation: String,
    val repeatPrompt: String,
    val followUpQuestion: String,
)

data class LearnerProfile(
    val level: String = "Absolute Beginner",
    val cefrLevel: String = "A1",
    val totalTurns: Int = 0,
    val streakDays: Int = 0,
    val xp: Int = 0,
    val todayTurns: Int = 0,
    val dailyGoalTurns: Int = 10,
    val completedBooksCount: Int = 0,
    val completedGrammarIds: Set<String> = emptySet(),
    val topMistakes: List<Pair<String, Int>> = emptyList(),
    val correctionsCount: Int = 0,
    val repeatSuccessCount: Int = 0,
    val grammarScore: Int = 0,
    val vocabularyScore: Int = 0,
)

data class CefrGrammarExample(
    val en: String,
    val km: String,
)

data class CefrGrammarLesson(
    val id: String,
    val cefrLevel: String,
    val titleEn: String,
    val titleKm: String,
    val formula: String,
    val explanationKm: String,
    val examples: List<CefrGrammarExample>,
    val quizQuestionEn: String,
    val quizHintKm: String,
    val quizOptions: List<String>,
    val correctOption: String,
    val speakingChallengeEn: String,
)

data class CefrGrammarResult(
    val levels: List<String>,
    val currentLevel: String,
    val lessons: List<CefrGrammarLesson>,
)

data class PlacementQuestion(
    val id: String,
    val level: String,
    val promptEn: String,
    val hintKm: String,
    val options: List<String>,
)

data class PlacementEvaluation(
    val score: Int,
    val total: Int,
    val cefrLevel: String,
    val cefrTitleKm: String,
    val feedbackKm: String,
)

data class PlacementSubmitResult(
    val evaluation: PlacementEvaluation,
    val profile: LearnerProfile,
)

data class LessonBookSummary(
    val id: String,
    val bookNumber: Int,
    val level: String,
    val category: String,
    val categoryKm: String,
    val icon: String,
    val titleEn: String,
    val titleKm: String,
    val subtitleKm: String,
    val estimatedMinutes: Int,
    val linkedMissionId: String,
    val dialogueCount: Int,
    val vocabCount: Int,
    val phraseBankCount: Int = 0,
    val completed: Boolean,
    val practicedCount: Int,
)

data class BookPhraseItem(
    val id: String,
    val index: Int,
    val english: String,
    val khmer: String,
    val pronunciationHint: String,
)

data class BookPhrasesPageResult(
    val bookId: String,
    val totalInBook: Int,
    val totalMatched: Int,
    val page: Int,
    val totalPages: Int,
    val phrases: List<BookPhraseItem>,
)

data class DialogueLine(
    val speaker: String,
    val speakerName: String,
    val english: String,
    val khmer: String,
    val pronunciationHint: String,
)

data class VocabItem(
    val english: String,
    val khmer: String,
    val pronunciationHint: String,
)

data class GrammarTip(
    val titleEn: String,
    val titleKm: String,
    val explanationKm: String,
    val examples: List<String>,
)

data class LessonBookDetail(
    val id: String,
    val bookNumber: Int,
    val level: String,
    val categoryKm: String,
    val icon: String,
    val titleEn: String,
    val titleKm: String,
    val subtitleKm: String,
    val dialogue: List<DialogueLine>,
    val keyVocabulary: List<VocabItem>,
    val grammarTip: GrammarTip,
    val practicedLines: Set<Int>,
    val completed: Boolean,
    val phraseBankCount: Int = 0,
    val linkedMission: RoleplayMission?,
)

data class ChatTurnResult(
    val tutor: TutorResponse,
    val profile: LearnerProfile,
)

data class RepeatResult(
    val improved: Boolean,
    val similarity: Double,
    val feedback: String,
    val profile: LearnerProfile,
)

data class DailyTopicSummary(
    val id: String,
    val titleEn: String,
    val titleKm: String,
)

data class DailyWordItem(
    val id: String,
    val english: String,
    val khmer: String,
    val pronunciationHint: String,
    val exampleEn: String,
    val exampleKm: String,
    val testPromptKm: String,
)

data class DailyLessonResult(
    val topics: List<DailyTopicSummary>,
    val topicId: String,
    val titleEn: String,
    val titleKm: String,
    val words: List<DailyWordItem>,
)

data class SpeakingTestResult(
    val passed: Boolean,
    val score: Int,
    val feedbackKm: String,
    val feedbackEn: String,
    val profile: LearnerProfile,
)

data class RoleplayMission(
    val id: String,
    val titleEn: String,
    val titleKm: String,
    val goalKm: String,
    val starterEn: String,
    val starterKm: String,
    val hintPhrases: List<String>,
)

data class SavedWordItem(
    val id: String,
    val english: String,
    val khmer: String,
    val pronunciationHint: String,
)

data class ListeningQuestion(
    val id: String,
    val audioEn: String,
    val correctKm: String,
    val pronunciationHint: String,
    val optionsKm: List<String>,
)

data class ListeningQuizResult(
    val topicId: String,
    val titleKm: String,
    val questions: List<ListeningQuestion>,
)

data class Vocab100LessonSummary(
    val id: String,
    val lessonNumber: Int,
    val level: String,
    val icon: String,
    val titleEn: String,
    val titleKm: String,
    val subtitleKm: String,
    val totalWords: Int,
    val learnedCount: Int,
    val masteredCount: Int,
    val dueCount: Int,
)

data class Vocab100Word(
    val id: String,
    val index: Int,
    val english: String,
    val khmer: String,
    val ipa: String,
    val pronunciationHint: String,
    val exampleEn: String,
    val exampleKm: String,
    val box: Int,
    val mastered: Boolean,
    val reviewCount: Int,
)

data class ReviewQueueItem(
    val wordId: String,
    val english: String,
    val khmer: String,
    val ipa: String,
    val pronunciationHint: String,
    val exampleEn: String,
    val box: Int,
    val mastered: Boolean,
)

data class ReviewQueueResult(
    val queue: List<ReviewQueueItem>,
    val isStarterBatch: Boolean,
    val totalTracked: Int,
    val masteredCount: Int,
)

data class BusinessQuickTemplate(
    val id: String,
    val labelKm: String,
    val sampleKm: String,
)

data class BusinessQuickReply(
    val labelKm: String,
    val english: String,
    val chinese: String,
)

data class BusinessTranslationResult(
    val detectedLanguage: String,
    val polishedKhmer: String,
    val khmerAdvice: String,
    val businessEnglish: String,
    val businessChinese: String,
    val chinesePinyin: String,
    val quickReplies: List<BusinessQuickReply>,
)

data class UploadedDocSummary(
    val id: String,
    val title: String,
    val fileName: String,
    val sentenceCount: Int,
    val practicedCount: Int,
    val averageScore: Int,
)

data class UploadedDocSentence(
    val index: Int,
    val text: String,
    val bestScore: Int,
    val practiced: Boolean,
    val lastSpoken: String,
    val missingWords: List<String>,
)

data class UploadedDocDetail(
    val id: String,
    val title: String,
    val fileName: String,
    val sentences: List<UploadedDocSentence>,
)

data class WordCheckItem(
    val word: String,
    val matched: Boolean,
)

data class DocSentenceCheckResult(
    val passed: Boolean,
    val score: Int,
    val matchedCount: Int,
    val totalWords: Int,
    val wordComparison: List<WordCheckItem>,
    val feedbackKm: String,
    val doc: UploadedDocDetail,
    val profile: LearnerProfile,
)

data class AppVersionInfo(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val downloadUrl: String,
    val releasePageUrl: String,
    val releaseNotesKm: String,
    val forceUpdate: Boolean,
)

class ApiClient(private val baseUrl: String) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun parseProfile(obj: JSONObject?): LearnerProfile {
        if (obj == null) return LearnerProfile()
        val scores = obj.optJSONObject("scores")
        val completedArr = obj.optJSONArray("completedLessonIds")
        val grammarArr = obj.optJSONArray("completedGrammarIds")
        val grammarIds = buildSet {
            if (grammarArr != null) {
                for (i in 0 until grammarArr.length()) {
                    val v = grammarArr.optString(i)
                    if (v.isNotBlank()) add(v)
                }
            }
        }
        val mistakesObj = obj.optJSONObject("repeatedMistakes")
        val mistakes = buildList {
            if (mistakesObj != null) {
                val keys = mistakesObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    add(k to mistakesObj.optInt(k, 0))
                }
            }
        }.sortedByDescending { it.second }.take(5)
        return LearnerProfile(
            level = obj.optString("level", "Absolute Beginner"),
            cefrLevel = obj.optString("cefrLevel", "A1").ifBlank { "A1" },
            totalTurns = obj.optInt("totalTurns", 0),
            streakDays = obj.optInt("streakDays", 0),
            xp = obj.optInt("xp", 0),
            todayTurns = obj.optInt("todayTurns", 0),
            dailyGoalTurns = obj.optInt("dailyGoalTurns", 10),
            completedBooksCount = completedArr?.length() ?: 0,
            completedGrammarIds = grammarIds,
            topMistakes = mistakes,
            correctionsCount = obj.optInt("correctionsCount", 0),
            repeatSuccessCount = obj.optInt("repeatSuccessCount", 0),
            grammarScore = scores?.optInt("grammar", 0) ?: 0,
            vocabularyScore = scores?.optInt("vocabulary", 0) ?: 0,
        )
    }

    suspend fun sendChatTurn(
        userId: String,
        userText: String,
        learningDirection: String,
        missionId: String? = null,
    ): Result<ChatTurnResult> = withContext(Dispatchers.IO) {
        runCatching {
            val payloadObj = JSONObject()
                .put("userId", userId)
                .put("userText", userText)
                .put("learningDirection", learningDirection)
            if (!missionId.isNullOrBlank()) {
                payloadObj.put("missionId", missionId)
            }
            val payload = payloadObj.toString()

            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/chat-turn")
                .post(payload.toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = runCatching { JSONObject(raw).optString("error") }.getOrNull()
                    throw IOException(if (!msg.isNullOrBlank()) msg else "Server error (${response.code})")
                }
                val root = JSONObject(raw)
                val t = root.getJSONObject("tutor")
                ChatTurnResult(
                    tutor = TutorResponse(
                        reply = t.optString("reply"),
                        speakLanguage = t.optString("speakLanguage", "en-US"),
                        hasCorrection = t.optBoolean("hasCorrection", false),
                        originalSentence = t.optString("originalSentence"),
                        correctedSentence = t.optString("correctedSentence"),
                        explanation = t.optString("explanation"),
                        repeatPrompt = t.optString("repeatPrompt"),
                        followUpQuestion = t.optString("followUpQuestion"),
                    ),
                    profile = parseProfile(root.optJSONObject("profile")),
                )
            }
        }
    }

    suspend fun evaluateRepeat(
        userId: String,
        targetSentence: String,
        spokenAttempt: String,
    ): Result<RepeatResult> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("userId", userId)
                .put("targetSentence", targetSentence)
                .put("spokenAttempt", spokenAttempt)
                .toString()

            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/evaluate-repeat")
                .post(payload.toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("Server error (${response.code})")
                }
                val root = JSONObject(raw)
                val ev = root.getJSONObject("evaluation")
                RepeatResult(
                    improved = ev.optBoolean("improved", false),
                    similarity = ev.optDouble("similarity", 0.0),
                    feedback = ev.optString("feedback"),
                    profile = parseProfile(root.optJSONObject("profile")),
                )
            }
        }
    }

    suspend fun fetchDailyWords(topicId: String = ""): Result<DailyLessonResult> = withContext(Dispatchers.IO) {
        runCatching {
            val query = if (topicId.isNotBlank()) "?topic=$topicId" else ""
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/daily-words$query")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("Server error (${response.code})")
                }
                val root = JSONObject(raw)
                val topicsArr = root.getJSONArray("topics")
                val topics = buildList {
                    for (i in 0 until topicsArr.length()) {
                        val t = topicsArr.getJSONObject(i)
                        add(
                            DailyTopicSummary(
                                id = t.optString("id"),
                                titleEn = t.optString("titleEn"),
                                titleKm = t.optString("titleKm"),
                            )
                        )
                    }
                }
                val current = root.getJSONObject("currentTopic")
                val wordsArr = current.getJSONArray("words")
                val words = buildList {
                    for (i in 0 until wordsArr.length()) {
                        val w = wordsArr.getJSONObject(i)
                        add(
                            DailyWordItem(
                                id = w.optString("id"),
                                english = w.optString("english"),
                                khmer = w.optString("khmer"),
                                pronunciationHint = w.optString("pronunciationHint"),
                                exampleEn = w.optString("exampleEn"),
                                exampleKm = w.optString("exampleKm"),
                                testPromptKm = w.optString("testPromptKm"),
                            )
                        )
                    }
                }
                DailyLessonResult(
                    topics = topics,
                    topicId = current.optString("id"),
                    titleEn = current.optString("titleEn"),
                    titleKm = current.optString("titleKm"),
                    words = words,
                )
            }
        }
    }

    suspend fun evaluateSpeakingTest(
        userId: String,
        targetSentence: String,
        spokenAttempt: String,
    ): Result<SpeakingTestResult> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("userId", userId)
                .put("targetSentence", targetSentence)
                .put("spokenAttempt", spokenAttempt)
                .toString()

            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/speaking-test")
                .post(payload.toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("Server error (${response.code})")
                }
                val root = JSONObject(raw)
                val res = root.getJSONObject("result")
                SpeakingTestResult(
                    passed = res.optBoolean("passed", false),
                    score = res.optInt("score", 0),
                    feedbackKm = res.optString("feedbackKm"),
                    feedbackEn = res.optString("feedbackEn"),
                    profile = parseProfile(root.optJSONObject("profile")),
                )
            }
        }
    }

    suspend fun fetchMissions(): Result<List<RoleplayMission>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/missions")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                val arr = JSONObject(raw).getJSONArray("missions")
                buildList {
                    for (i in 0 until arr.length()) {
                        val m = arr.getJSONObject(i)
                        val hintsArr = m.optJSONArray("hintPhrases")
                        val hints = buildList {
                            if (hintsArr != null) {
                                for (j in 0 until hintsArr.length()) add(hintsArr.optString(j))
                            }
                        }
                        add(
                            RoleplayMission(
                                id = m.optString("id"),
                                titleEn = m.optString("titleEn"),
                                titleKm = m.optString("titleKm"),
                                goalKm = m.optString("goalKm"),
                                starterEn = m.optString("starterEn"),
                                starterKm = m.optString("starterKm"),
                                hintPhrases = hints,
                            )
                        )
                    }
                }
            }
        }
    }

    private fun parseSavedWords(raw: String): List<SavedWordItem> {
        val arr = JSONObject(raw).optJSONArray("words") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val w = arr.getJSONObject(i)
                add(
                    SavedWordItem(
                        id = w.optString("id"),
                        english = w.optString("english"),
                        khmer = w.optString("khmer"),
                        pronunciationHint = w.optString("pronunciationHint"),
                    )
                )
            }
        }
    }

    suspend fun fetchSavedWords(userId: String): Result<List<SavedWordItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/saved-words?userId=$userId")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                parseSavedWords(raw)
            }
        }
    }

    suspend fun saveWord(
        userId: String,
        english: String,
        khmer: String,
        pronunciationHint: String = "",
    ): Result<List<SavedWordItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("userId", userId)
                .put("english", english)
                .put("khmer", khmer)
                .put("pronunciationHint", pronunciationHint)
                .toString()
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/saved-words")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                parseSavedWords(raw)
            }
        }
    }

    suspend fun deleteSavedWord(userId: String, wordId: String): Result<List<SavedWordItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/saved-words?userId=$userId&id=$wordId")
                .delete()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                parseSavedWords(raw)
            }
        }
    }

    suspend fun fetchListeningQuiz(topicId: String = ""): Result<ListeningQuizResult> = withContext(Dispatchers.IO) {
        runCatching {
            val query = if (topicId.isNotBlank()) "?topic=$topicId" else ""
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/listening-quiz$query")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                val root = JSONObject(raw)
                val qArr = root.getJSONArray("questions")
                val questions = buildList {
                    for (i in 0 until qArr.length()) {
                        val q = qArr.getJSONObject(i)
                        val optArr = q.getJSONArray("optionsKm")
                        val options = buildList {
                            for (j in 0 until optArr.length()) add(optArr.optString(j))
                        }
                        add(
                            ListeningQuestion(
                                id = q.optString("id"),
                                audioEn = q.optString("audioEn"),
                                correctKm = q.optString("correctKm"),
                                pronunciationHint = q.optString("pronunciationHint"),
                                optionsKm = options,
                            )
                        )
                    }
                }
                ListeningQuizResult(
                    topicId = root.optString("topicId"),
                    titleKm = root.optString("titleKm"),
                    questions = questions,
                )
            }
        }
    }

    suspend fun fetchProfile(userId: String): Result<LearnerProfile> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/memory?userId=$userId")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                parseProfile(JSONObject(raw).optJSONObject("profile"))
            }
        }
    }

    suspend fun fetchBooks(
        userId: String,
        level: String = "ALL",
        query: String = "",
    ): Result<List<LessonBookSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            val params = buildString {
                append("?userId=").append(java.net.URLEncoder.encode(userId, "UTF-8"))
                if (level.isNotBlank() && level != "ALL") {
                    append("&level=").append(java.net.URLEncoder.encode(level, "UTF-8"))
                }
                if (query.isNotBlank()) {
                    append("&q=").append(java.net.URLEncoder.encode(query, "UTF-8"))
                }
            }
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/books$params")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                val arr = JSONObject(raw).getJSONArray("books")
                buildList {
                    for (i in 0 until arr.length()) {
                        val b = arr.getJSONObject(i)
                        add(
                            LessonBookSummary(
                                id = b.optString("id"),
                                bookNumber = b.optInt("bookNumber", i + 1),
                                level = b.optString("level", "A1"),
                                category = b.optString("category"),
                                categoryKm = b.optString("categoryKm"),
                                icon = b.optString("icon", "📘"),
                                titleEn = b.optString("titleEn"),
                                titleKm = b.optString("titleKm"),
                                subtitleKm = b.optString("subtitleKm"),
                                estimatedMinutes = b.optInt("estimatedMinutes", 5),
                                linkedMissionId = b.optString("linkedMissionId"),
                                dialogueCount = b.optInt("dialogueCount", 0),
                                vocabCount = b.optInt("vocabCount", 0),
                                phraseBankCount = b.optInt("phraseBankCount", 0),
                                completed = b.optBoolean("completed", false),
                                practicedCount = b.optInt("practicedCount", 0),
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun fetchBookDetail(bookId: String, userId: String): Result<LessonBookDetail> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/books/$bookId?userId=${java.net.URLEncoder.encode(userId, "UTF-8")}")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                val root = JSONObject(raw)
                val b = root.getJSONObject("book")
                val prog = root.optJSONObject("progress")
                val practicedArr = prog?.optJSONArray("practicedLines")
                val practicedSet = buildSet {
                    if (practicedArr != null) {
                        for (i in 0 until practicedArr.length()) add(practicedArr.optInt(i))
                    }
                }
                val dArr = b.getJSONArray("dialogue")
                val dialogue = buildList {
                    for (i in 0 until dArr.length()) {
                        val d = dArr.getJSONObject(i)
                        add(
                            DialogueLine(
                                speaker = d.optString("speaker", "A"),
                                speakerName = d.optString("speakerName"),
                                english = d.optString("english"),
                                khmer = d.optString("khmer"),
                                pronunciationHint = d.optString("pronunciationHint"),
                            )
                        )
                    }
                }
                val vArr = b.getJSONArray("keyVocabulary")
                val vocab = buildList {
                    for (i in 0 until vArr.length()) {
                        val v = vArr.getJSONObject(i)
                        add(
                            VocabItem(
                                english = v.optString("english"),
                                khmer = v.optString("khmer"),
                                pronunciationHint = v.optString("pronunciationHint"),
                            )
                        )
                    }
                }
                val gObj = b.getJSONObject("grammarTip")
                val exArr = gObj.optJSONArray("examples")
                val examples = buildList {
                    if (exArr != null) {
                        for (i in 0 until exArr.length()) add(exArr.optString(i))
                    }
                }
                val mObj = root.optJSONObject("linkedMission")
                val linkedMission = if (mObj != null) {
                    val hintsArr = mObj.optJSONArray("hintPhrases")
                    val hints = buildList {
                        if (hintsArr != null) {
                            for (j in 0 until hintsArr.length()) add(hintsArr.optString(j))
                        }
                    }
                    RoleplayMission(
                        id = mObj.optString("id"),
                        titleEn = mObj.optString("titleEn"),
                        titleKm = mObj.optString("titleKm"),
                        goalKm = mObj.optString("goalKm"),
                        starterEn = mObj.optString("starterEn"),
                        starterKm = mObj.optString("starterKm"),
                        hintPhrases = hints,
                    )
                } else null

                LessonBookDetail(
                    id = b.optString("id"),
                    bookNumber = b.optInt("bookNumber", 1),
                    level = b.optString("level", "A1"),
                    categoryKm = b.optString("categoryKm"),
                    icon = b.optString("icon", "📘"),
                    titleEn = b.optString("titleEn"),
                    titleKm = b.optString("titleKm"),
                    subtitleKm = b.optString("subtitleKm"),
                    dialogue = dialogue,
                    keyVocabulary = vocab,
                    grammarTip = GrammarTip(
                        titleEn = gObj.optString("titleEn"),
                        titleKm = gObj.optString("titleKm"),
                        explanationKm = gObj.optString("explanationKm"),
                        examples = examples,
                    ),
                    practicedLines = practicedSet,
                    completed = prog?.optBoolean("completed", false) ?: false,
                    phraseBankCount = b.optInt("phraseBankCount", 0),
                    linkedMission = linkedMission,
                )
            }
        }
    }

    suspend fun fetchBookPhrases(
        bookId: String,
        page: Int = 1,
        limit: Int = 20,
        query: String = "",
        random: Boolean = false,
    ): Result<BookPhrasesPageResult> = withContext(Dispatchers.IO) {
        runCatching {
            val params = buildString {
                append("?page=").append(page).append("&limit=").append(limit)
                if (query.isNotBlank()) append("&q=").append(java.net.URLEncoder.encode(query, "UTF-8"))
                if (random) append("&random=true")
            }
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/books/$bookId/phrases$params")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                val root = JSONObject(raw)
                val arr = root.getJSONArray("phrases")
                val list = buildList {
                    for (i in 0 until arr.length()) {
                        val p = arr.getJSONObject(i)
                        add(
                            BookPhraseItem(
                                id = p.optString("id"),
                                index = p.optInt("index", i + 1),
                                english = p.optString("english"),
                                khmer = p.optString("khmer"),
                                pronunciationHint = p.optString("pronunciationHint"),
                            )
                        )
                    }
                }
                BookPhrasesPageResult(
                    bookId = root.optString("bookId", bookId),
                    totalInBook = root.optInt("totalInBook", list.size),
                    totalMatched = root.optInt("totalMatched", list.size),
                    page = root.optInt("page", 1),
                    totalPages = root.optInt("totalPages", 1),
                    phrases = list,
                )
            }
        }
    }

    suspend fun recordLessonProgress(
        userId: String,
        bookId: String,
        lineIndex: Int? = null,
        score: Int = 0,
        completed: Boolean = false,
    ): Result<LearnerProfile> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("userId", userId)
                .put("bookId", bookId)
                .put("score", score)
                .put("completed", completed)
            if (lineIndex != null) payload.put("lineIndex", lineIndex)

            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/lesson-progress")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                parseProfile(JSONObject(raw).optJSONObject("profile"))
            }
        }
    }

    suspend fun fetchVocab100Lessons(userId: String): Result<List<Vocab100LessonSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/vocab-lessons?userId=${java.net.URLEncoder.encode(userId, "UTF-8")}")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                val arr = JSONObject(raw).getJSONArray("lessons")
                buildList {
                    for (i in 0 until arr.length()) {
                        val l = arr.getJSONObject(i)
                        add(
                            Vocab100LessonSummary(
                                id = l.optString("id"),
                                lessonNumber = l.optInt("lessonNumber", i + 1),
                                level = l.optString("level", "A1"),
                                icon = l.optString("icon", "🔥"),
                                titleEn = l.optString("titleEn"),
                                titleKm = l.optString("titleKm"),
                                subtitleKm = l.optString("subtitleKm"),
                                totalWords = l.optInt("totalWords", 100),
                                learnedCount = l.optInt("learnedCount", 0),
                                masteredCount = l.optInt("masteredCount", 0),
                                dueCount = l.optInt("dueCount", 0),
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun fetchVocab100Words(lessonId: String, userId: String): Result<List<Vocab100Word>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/vocab-lessons/$lessonId?userId=${java.net.URLEncoder.encode(userId, "UTF-8")}")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                val arr = JSONObject(raw).getJSONArray("words")
                buildList {
                    for (i in 0 until arr.length()) {
                        val w = arr.getJSONObject(i)
                        add(
                            Vocab100Word(
                                id = w.optString("id"),
                                index = w.optInt("index", i + 1),
                                english = w.optString("english"),
                                khmer = w.optString("khmer"),
                                ipa = w.optString("ipa"),
                                pronunciationHint = w.optString("pronunciationHint"),
                                exampleEn = w.optString("exampleEn"),
                                exampleKm = w.optString("exampleKm"),
                                box = w.optInt("box", 0),
                                mastered = w.optBoolean("mastered", false),
                                reviewCount = w.optInt("reviewCount", 0),
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun fetchReviewQueue(userId: String): Result<ReviewQueueResult> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/review-queue?userId=${java.net.URLEncoder.encode(userId, "UTF-8")}")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                val root = JSONObject(raw)
                val arr = root.optJSONArray("queue")
                val list = buildList {
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val item = arr.getJSONObject(i)
                            add(
                                ReviewQueueItem(
                                    wordId = item.optString("wordId"),
                                    english = item.optString("english"),
                                    khmer = item.optString("khmer"),
                                    ipa = item.optString("ipa"),
                                    pronunciationHint = item.optString("pronunciationHint"),
                                    exampleEn = item.optString("exampleEn"),
                                    box = item.optInt("box", 0),
                                    mastered = item.optBoolean("mastered", false),
                                )
                            )
                        }
                    }
                }
                ReviewQueueResult(
                    queue = list,
                    isStarterBatch = root.optBoolean("isStarterBatch", false),
                    totalTracked = root.optInt("totalTracked", 0),
                    masteredCount = root.optInt("masteredCount", 0),
                )
            }
        }
    }

    suspend fun submitVocabReview(
        userId: String,
        wordId: String,
        english: String,
        khmer: String,
        ipa: String = "",
        pronunciationHint: String = "",
        exampleEn: String = "",
        rating: String = "good",
        score: Int? = null,
    ): Result<LearnerProfile> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("userId", userId)
                .put("wordId", wordId)
                .put("english", english)
                .put("khmer", khmer)
                .put("ipa", ipa)
                .put("pronunciationHint", pronunciationHint)
                .put("exampleEn", exampleEn)
                .put("rating", rating)
            if (score != null) payload.put("score", score)

            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/vocab-review")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                parseProfile(JSONObject(raw).optJSONObject("profile"))
            }
        }
    }

    suspend fun fetchBusinessTemplates(): Result<List<BusinessQuickTemplate>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/business-templates")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                val arr = JSONObject(raw).getJSONArray("templates")
                buildList {
                    for (i in 0 until arr.length()) {
                        val t = arr.getJSONObject(i)
                        add(
                            BusinessQuickTemplate(
                                id = t.optString("id"),
                                labelKm = t.optString("labelKm"),
                                sampleKm = t.optString("sampleKm"),
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun translateBusinessMessage(
        text: String,
        tone: String = "wechat_chat",
        platform: String = "wechat",
    ): Result<BusinessTranslationResult> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("text", text)
                .put("tone", tone)
                .put("platform", platform)
                .toString()
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/business-translate")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = runCatching { JSONObject(raw).optString("error") }.getOrNull()
                    throw IOException(if (!msg.isNullOrBlank()) msg else "Server error (${response.code})")
                }
                val t = JSONObject(raw).getJSONObject("translation")
                val qrArr = t.optJSONArray("quickReplies")
                val replies = buildList {
                    if (qrArr != null) {
                        for (i in 0 until qrArr.length()) {
                            val q = qrArr.getJSONObject(i)
                            add(
                                BusinessQuickReply(
                                    labelKm = q.optString("labelKm"),
                                    english = q.optString("english"),
                                    chinese = q.optString("chinese"),
                                )
                            )
                        }
                    }
                }
                BusinessTranslationResult(
                    detectedLanguage = t.optString("detectedLanguage", "mixed"),
                    polishedKhmer = t.optString("polishedKhmer"),
                    khmerAdvice = t.optString("khmerAdvice"),
                    businessEnglish = t.optString("businessEnglish"),
                    businessChinese = t.optString("businessChinese"),
                    chinesePinyin = t.optString("chinesePinyin"),
                    quickReplies = replies,
                )
            }
        }
    }

    private fun parseDocDetail(d: JSONObject): UploadedDocDetail {
        val arr = d.optJSONArray("sentences")
        val sentences = buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val s = arr.getJSONObject(i)
                    val missArr = s.optJSONArray("missingWords")
                    val miss = buildList {
                        if (missArr != null) {
                            for (j in 0 until missArr.length()) add(missArr.optString(j))
                        }
                    }
                    add(
                        UploadedDocSentence(
                            index = s.optInt("index", i),
                            text = s.optString("text"),
                            bestScore = s.optInt("bestScore", 0),
                            practiced = s.optBoolean("practiced", false),
                            lastSpoken = s.optString("lastSpoken"),
                            missingWords = miss,
                        )
                    )
                }
            }
        }
        return UploadedDocDetail(
            id = d.optString("id"),
            title = d.optString("title"),
            fileName = d.optString("fileName"),
            sentences = sentences,
        )
    }

    private fun parseDocList(arr: org.json.JSONArray?): List<UploadedDocSummary> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val d = arr.getJSONObject(i)
                add(
                    UploadedDocSummary(
                        id = d.optString("id"),
                        title = d.optString("title"),
                        fileName = d.optString("fileName"),
                        sentenceCount = d.optInt("sentenceCount", 0),
                        practicedCount = d.optInt("practicedCount", 0),
                        averageScore = d.optInt("averageScore", 0),
                    )
                )
            }
        }
    }

    suspend fun fetchUploadedDocs(userId: String): Result<List<UploadedDocSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/docs?userId=${java.net.URLEncoder.encode(userId, "UTF-8")}")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                parseDocList(JSONObject(raw).optJSONArray("docs"))
            }
        }
    }

    suspend fun uploadDoc(
        userId: String,
        title: String,
        fileName: String,
        contentBase64: String = "",
        rawText: String = "",
    ): Result<Pair<UploadedDocDetail, List<UploadedDocSummary>>> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("userId", userId)
                .put("title", title)
                .put("fileName", fileName)
                .put("contentBase64", contentBase64)
                .put("rawText", rawText)
                .toString()
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/docs/upload")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = runCatching { JSONObject(raw).optString("error") }.getOrNull()
                    throw IOException(if (!msg.isNullOrBlank()) msg else "Upload failed (${response.code})")
                }
                val root = JSONObject(raw)
                parseDocDetail(root.getJSONObject("doc")) to parseDocList(root.optJSONArray("docs"))
            }
        }
    }

    suspend fun fetchUploadedDocDetail(docId: String, userId: String): Result<UploadedDocDetail> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/docs/$docId?userId=${java.net.URLEncoder.encode(userId, "UTF-8")}")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                parseDocDetail(JSONObject(raw).getJSONObject("doc"))
            }
        }
    }

    suspend fun deleteUploadedDoc(docId: String, userId: String): Result<List<UploadedDocSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/docs/$docId?userId=${java.net.URLEncoder.encode(userId, "UTF-8")}")
                .delete()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                parseDocList(JSONObject(raw).optJSONArray("docs"))
            }
        }
    }

    suspend fun checkDocSentence(
        userId: String,
        docId: String,
        sentenceIndex: Int,
        spokenAttempt: String,
    ): Result<DocSentenceCheckResult> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("userId", userId)
                .put("sentenceIndex", sentenceIndex)
                .put("spokenAttempt", spokenAttempt)
                .toString()
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/docs/$docId/check")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("Server error (${response.code})")
                val root = JSONObject(raw)
                val ev = root.getJSONObject("evaluation")
                val compArr = ev.optJSONArray("wordComparison")
                val comparison = buildList {
                    if (compArr != null) {
                        for (i in 0 until compArr.length()) {
                            val w = compArr.getJSONObject(i)
                            add(
                                WordCheckItem(
                                    word = w.optString("word"),
                                    matched = w.optString("status") == "matched",
                                )
                            )
                        }
                    }
                }
                DocSentenceCheckResult(
                    passed = ev.optBoolean("passed", false),
                    score = ev.optInt("score", 0),
                    matchedCount = ev.optInt("matchedCount", 0),
                    totalWords = ev.optInt("totalWords", 0),
                    wordComparison = comparison,
                    feedbackKm = ev.optString("feedbackKm"),
                    doc = parseDocDetail(root.getJSONObject("doc")),
                    profile = parseProfile(root.optJSONObject("profile")),
                )
            }
        }
    }

    suspend fun fetchAppVersion(): Result<AppVersionInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/app-version")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("[ERR-8001] Server error (${response.code})")
                val root = JSONObject(raw)
                AppVersionInfo(
                    latestVersionCode = root.optInt("latestVersionCode", 1),
                    latestVersionName = root.optString("latestVersionName", "1.0.0"),
                    downloadUrl = root.optString("downloadUrl"),
                    releasePageUrl = root.optString("releasePageUrl"),
                    releaseNotesKm = root.optString("releaseNotesKm"),
                    forceUpdate = root.optBoolean("forceUpdate", false),
                )
            }
        }
    }

    suspend fun fetchCefrGrammar(level: String = "A1"): Result<CefrGrammarResult> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/grammar?level=${level.uppercase()}")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("[ERR-9001] Server error (${response.code})")
                val root = JSONObject(raw)
                val levelsArr = root.optJSONArray("levels")
                val levels = buildList {
                    if (levelsArr != null) {
                        for (i in 0 until levelsArr.length()) add(levelsArr.optString(i))
                    }
                }.ifEmpty { listOf("A1", "A2", "B1", "B2") }
                val lessonsArr = root.getJSONArray("lessons")
                val lessons = buildList {
                    for (i in 0 until lessonsArr.length()) {
                        val l = lessonsArr.getJSONObject(i)
                        val exArr = l.optJSONArray("examples")
                        val examples = buildList {
                            if (exArr != null) {
                                for (j in 0 until exArr.length()) {
                                    val ex = exArr.getJSONObject(j)
                                    add(CefrGrammarExample(ex.optString("en"), ex.optString("km")))
                                }
                            }
                        }
                        val optArr = l.optJSONArray("quizOptions")
                        val options = buildList {
                            if (optArr != null) {
                                for (j in 0 until optArr.length()) add(optArr.optString(j))
                            }
                        }
                        add(
                            CefrGrammarLesson(
                                id = l.optString("id"),
                                cefrLevel = l.optString("cefrLevel", "A1"),
                                titleEn = l.optString("titleEn"),
                                titleKm = l.optString("titleKm"),
                                formula = l.optString("formula"),
                                explanationKm = l.optString("explanationKm"),
                                examples = examples,
                                quizQuestionEn = l.optString("quizQuestionEn"),
                                quizHintKm = l.optString("quizHintKm"),
                                quizOptions = options,
                                correctOption = l.optString("correctOption"),
                                speakingChallengeEn = l.optString("speakingChallengeEn"),
                            )
                        )
                    }
                }
                CefrGrammarResult(
                    levels = levels,
                    currentLevel = root.optString("currentLevel", level.uppercase()),
                    lessons = lessons,
                )
            }
        }
    }

    suspend fun completeGrammarLesson(userId: String, lessonId: String): Result<LearnerProfile> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("userId", userId)
                .put("lessonId", lessonId)
                .toString()
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/grammar-complete")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("[ERR-9002] Server error (${response.code})")
                parseProfile(JSONObject(raw).optJSONObject("profile"))
            }
        }
    }

    suspend fun fetchPlacementTest(): Result<List<PlacementQuestion>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/placement-test")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("[ERR-9003] Server error (${response.code})")
                val arr = JSONObject(raw).getJSONArray("questions")
                buildList {
                    for (i in 0 until arr.length()) {
                        val q = arr.getJSONObject(i)
                        val optArr = q.getJSONArray("options")
                        val options = buildList {
                            for (j in 0 until optArr.length()) add(optArr.optString(j))
                        }
                        add(
                            PlacementQuestion(
                                id = q.optString("id"),
                                level = q.optString("level"),
                                promptEn = q.optString("promptEn"),
                                hintKm = q.optString("hintKm"),
                                options = options,
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun submitPlacementTest(userId: String, answers: List<Int>): Result<PlacementSubmitResult> = withContext(Dispatchers.IO) {
        runCatching {
            val ansArr = org.json.JSONArray()
            answers.forEach { ansArr.put(it) }
            val payload = JSONObject()
                .put("userId", userId)
                .put("answers", ansArr)
                .toString()
            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/api/placement-test")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IOException("[ERR-9004] Server error (${response.code})")
                val root = JSONObject(raw)
                val ev = root.getJSONObject("evaluation")
                PlacementSubmitResult(
                    evaluation = PlacementEvaluation(
                        score = ev.optInt("score", 0),
                        total = ev.optInt("total", 5),
                        cefrLevel = ev.optString("cefrLevel", "A1"),
                        cefrTitleKm = ev.optString("cefrTitleKm"),
                        feedbackKm = ev.optString("feedbackKm"),
                    ),
                    profile = parseProfile(root.optJSONObject("profile")),
                )
            }
        }
    }
}
