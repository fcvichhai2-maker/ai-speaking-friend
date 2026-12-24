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
    val totalTurns: Int = 0,
    val correctionsCount: Int = 0,
    val repeatSuccessCount: Int = 0,
    val grammarScore: Int = 0,
    val vocabularyScore: Int = 0,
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
        return LearnerProfile(
            level = obj.optString("level", "Absolute Beginner"),
            totalTurns = obj.optInt("totalTurns", 0),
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
    ): Result<ChatTurnResult> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject()
                .put("userId", userId)
                .put("userText", userText)
                .put("learningDirection", learningDirection)
                .toString()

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
}
