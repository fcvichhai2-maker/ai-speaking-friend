package com.aispeakingfriend.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.aispeakingfriend.app.data.ApiClient
import com.aispeakingfriend.app.data.AppVersionInfo
import com.aispeakingfriend.app.data.BookPhraseItem
import com.aispeakingfriend.app.data.BookPhrasesPageResult
import com.aispeakingfriend.app.data.BusinessQuickTemplate
import com.aispeakingfriend.app.data.BusinessTranslationResult
import com.aispeakingfriend.app.data.CefrGrammarResult
import com.aispeakingfriend.app.data.DailyLessonResult
import com.aispeakingfriend.app.data.DailyWordItem
import com.aispeakingfriend.app.data.DialogueLine
import com.aispeakingfriend.app.data.DocSentenceCheckResult
import com.aispeakingfriend.app.data.LearnerProfile
import com.aispeakingfriend.app.data.LessonBookDetail
import com.aispeakingfriend.app.data.LessonBookSummary
import com.aispeakingfriend.app.data.ListeningQuizResult
import com.aispeakingfriend.app.data.PlacementEvaluation
import com.aispeakingfriend.app.data.PlacementQuestion
import com.aispeakingfriend.app.data.ReviewQueueResult
import com.aispeakingfriend.app.data.RoleplayMission
import com.aispeakingfriend.app.data.SavedWordItem
import com.aispeakingfriend.app.data.SpeakingTestResult
import com.aispeakingfriend.app.data.UploadedDocDetail
import com.aispeakingfriend.app.data.UploadedDocSummary
import com.aispeakingfriend.app.data.Vocab100LessonSummary
import com.aispeakingfriend.app.data.Vocab100Word
import com.aispeakingfriend.app.ui.CefrGrammarTabContent
import com.aispeakingfriend.app.updater.AppUpdater
import com.aispeakingfriend.app.voice.VoiceController
import kotlinx.coroutines.launch

// Professional Dark Palette
private val BgDark = Color(0xFF0A0D14)
private val CardDark = Color(0xFF141923)
private val CardElevated = Color(0xFF1B2230)
private val BorderSubtle = Color(0xFF283246)
private val TextPrimary = Color(0xFFF3F6FC)
private val TextMuted = Color(0xFF94A3B8)

private val AccentBlue = Color(0xFF3B82F6)
private val AccentCyan = Color(0xFF06B6D4)
private val AccentEmerald = Color(0xFF10B981)
private val AccentPurple = Color(0xFF8B5CF6)
private val AccentAmber = Color(0xFFF59E0B)
private val AccentGold = Color(0xFFFACC15)
private val AccentRed = Color(0xFFEF4444)

private val UserBubbleBg = Color(0xFF1D4ED8)
private val AiBubbleBg = Color(0xFF161D2B)
private val MissionCardBg = Color(0xFF1E1736)
private val QuizCardBg = Color(0xFF0F262E)
private val TestCardBg = Color(0xFF102A22)

private val ProDarkColorScheme = darkColorScheme(
    primary = AccentBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = AccentCyan,
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = AccentPurple,
    onTertiary = Color.White,
    tertiaryContainer = MissionCardBg,
    onTertiaryContainer = Color(0xFFEDE9FE),
    background = BgDark,
    onBackground = TextPrimary,
    surface = CardDark,
    onSurface = TextPrimary,
    surfaceVariant = CardElevated,
    onSurfaceVariant = TextMuted,
    outline = BorderSubtle,
    error = AccentRed,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFECACA),
)

data class ChatMessage(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
    val correctedSentence: String = "",
    val explanation: String = "",
    val repeatPrompt: String = "",
    val speakLanguage: String = "en-US",
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#0A0D14")),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#0A0D14")),
        )
        setContent {
            MaterialTheme(colorScheme = ProDarkColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgDark,
                ) {
                    SpeakingFriendApp()
                }
            }
        }
    }
}

@Composable
private fun SpeakingFriendApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val apiClient = remember { ApiClient(BuildConfig.BACKEND_BASE_URL) }
    val userId = "default-android-user"

    var selectedTab by remember { mutableStateOf(3) } // 3 = Books, 0 = Chat, 1 = Daily & Quiz, 2 = Missions & Saved
    var learningDirection by remember { mutableStateOf("km_to_en") }
    var slowSpeech by remember { mutableStateOf(false) }
    var khmerMicMode by remember { mutableStateOf(false) }
    var profile by remember { mutableStateOf(LearnerProfile()) }
    var messages by remember {
        mutableStateOf(
            listOf(
                ChatMessage(
                    id = 1L,
                    fromUser = false,
                    text = "សួស្តី! ខ្ញុំជាមិត្តភក្តិហាត់និយាយរបស់អ្នក។ Hi! Tap the mic and say hello to start practicing!",
                    speakLanguage = "en-US",
                )
            )
        )
    }
    var draftText by remember { mutableStateOf("") }
    var partialSpeech by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var isSending by remember { mutableStateOf(false) }
    var errorBanner by remember { mutableStateOf<String?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var availableUpdate by remember { mutableStateOf<AppVersionInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var updateDownloadProgress by remember { mutableStateOf(0) }
    var downloadedUpdateFile by remember { mutableStateOf<java.io.File?>(null) }
    val clipboardManager = LocalClipboardManager.current

    fun reportError(code: String, detail: String?) {
        val msg = detail?.takeIf { it.isNotBlank() } ?: "មានបញ្ហាមិនរំពឹងទុក"
        errorBanner = if (msg.contains("ERR-")) msg else "[$code] $msg"
    }
    var pendingRepeatTarget by remember { mutableStateOf<String?>(null) }

    // Daily words, speaking test & listening quiz state
    var dailyLesson by remember { mutableStateOf<DailyLessonResult?>(null) }
    var isLoadingDaily by remember { mutableStateOf(false) }
    var activeTestWord by remember { mutableStateOf<DailyWordItem?>(null) }
    var testDraftText by remember { mutableStateOf("") }
    var lastTestResult by remember { mutableStateOf<SpeakingTestResult?>(null) }
    var passedWordIds by remember { mutableStateOf(setOf<String>()) }
    var showListeningQuiz by remember { mutableStateOf(false) }
    var listeningQuiz by remember { mutableStateOf<ListeningQuizResult?>(null) }
    var quizIndex by remember { mutableStateOf(0) }
    var quizScore by remember { mutableStateOf(0) }
    var quizSelectedOption by remember { mutableStateOf<String?>(null) }

    // Roleplay missions & saved words state
    var missions by remember { mutableStateOf<List<RoleplayMission>>(emptyList()) }
    var activeMission by remember { mutableStateOf<RoleplayMission?>(null) }
    var savedWords by remember { mutableStateOf<List<SavedWordItem>>(emptyList()) }
    var isLoadingHub by remember { mutableStateOf(false) }

    // Lesson Books state
    var books by remember { mutableStateOf<List<LessonBookSummary>>(emptyList()) }
    var selectedBook by remember { mutableStateOf<LessonBookDetail?>(null) }
    var bookPhrasesPage by remember { mutableStateOf<BookPhrasesPageResult?>(null) }
    var activeBookPhraseTarget by remember { mutableStateOf<BookPhraseItem?>(null) }
    var bookLevelFilter by remember { mutableStateOf("ALL") }
    var bookSearchQuery by remember { mutableStateOf("") }
    var isLoadingBooks by remember { mutableStateOf(false) }
    var activeBookLineIndex by remember { mutableStateOf<Int?>(null) }
    var activeBookLineTarget by remember { mutableStateOf<DialogueLine?>(null) }
    var lastBookLineFeedback by remember { mutableStateOf<String?>(null) }

    // 100-Word Native Shadowing & Daily SRS Review state
    var practiceSubMode by remember { mutableStateOf(0) } // 0 = 100 Words, 1 = Daily Review, 2 = Daily & Test, 3 = Quiz
    var vocab100Lessons by remember { mutableStateOf<List<Vocab100LessonSummary>>(emptyList()) }
    var activeVocab100Id by remember { mutableStateOf("v100_daily_core") }
    var vocab100Words by remember { mutableStateOf<List<Vocab100Word>>(emptyList()) }
    var isLoadingVocab100 by remember { mutableStateOf(false) }
    var activeShadowWord by remember { mutableStateOf<Vocab100Word?>(null) }
    var lastShadowFeedback by remember { mutableStateOf<String?>(null) }
    var reviewQueue by remember { mutableStateOf<ReviewQueueResult?>(null) }
    var isLoadingReview by remember { mutableStateOf(false) }

    // Business Translator (KH <-> EN <-> ZH) state
    var bizInputText by remember { mutableStateOf("") }
    var bizPlatform by remember { mutableStateOf("wechat") }
    var bizTone by remember { mutableStateOf("wechat_chat") }
    var bizTemplates by remember { mutableStateOf<List<BusinessQuickTemplate>>(emptyList()) }
    var bizResult by remember { mutableStateOf<BusinessTranslationResult?>(null) }
    var isLoadingBiz by remember { mutableStateOf(false) }

    // Uploaded Lesson Files (Word / Note) state
    var uploadedDocs by remember { mutableStateOf<List<UploadedDocSummary>>(emptyList()) }
    var activeUploadedDoc by remember { mutableStateOf<UploadedDocDetail?>(null) }
    var isUploadingDoc by remember { mutableStateOf(false) }
    var activeDocSentenceIndex by remember { mutableStateOf<Int?>(null) }
    var docCheckResults by remember { mutableStateOf<Map<Int, DocSentenceCheckResult>>(emptyMap()) }

    // Busuu CEFR Grammar & Placement Test state
    var cefrGrammarResult by remember { mutableStateOf<CefrGrammarResult?>(null) }
    var isLoadingGrammar by remember { mutableStateOf(false) }
    var placementQuestions by remember { mutableStateOf<List<PlacementQuestion>>(emptyList()) }
    var placementEval by remember { mutableStateOf<PlacementEvaluation?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isUploadingDoc = true
                errorBanner = null
                runCatching {
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: throw IllegalStateException("Cannot read selected file.")
                    val b64 = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                    val displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "lesson.docx"
                    val title = displayName.substringBeforeLast('.').ifBlank { "My Lesson" }
                    apiClient.uploadDoc(userId, title, displayName, contentBase64 = b64).getOrThrow()
                }.onSuccess { (doc, list) ->
                    uploadedDocs = list
                    activeUploadedDoc = doc
                    docCheckResults = emptyMap()
                    statusBanner = "✅ អាប់ឡូត \"${doc.title}\" រួចរាល់ (${doc.sentences.size} ប្រយោគ)!"
                }.onFailure { err ->
                    errorBanner = err.message ?: "Unable to upload file."
                }
                isUploadingDoc = false
            }
        }
    }

    val speechRate = if (slowSpeech) 0.75f else 1.0f
    val activeRecognitionLang = when {
        selectedTab == 4 -> "km-KH"
        selectedTab == 1 || selectedTab == 3 -> "en-US"
        khmerMicMode -> "km-KH"
        learningDirection == "en_to_km" -> "km-KH"
        else -> "en-US"
    }

    LaunchedEffect(Unit) {
        apiClient.fetchProfile(userId).onSuccess { profile = it }
        apiClient.fetchSavedWords(userId).onSuccess { savedWords = it }
        apiClient.fetchUploadedDocs(userId).onSuccess { uploadedDocs = it }
        apiClient.fetchAppVersion().onSuccess { info ->
            if (info.latestVersionCode > BuildConfig.VERSION_CODE) {
                availableUpdate = info
                showUpdateDialog = true
            }
        }
    }

    fun loadDailyTopic(topicId: String = "") {
        scope.launch {
            isLoadingDaily = true
            errorBanner = null
            apiClient.fetchDailyWords(topicId)
                .onSuccess { dailyLesson = it }
                .onFailure { err -> errorBanner = err.message ?: "Unable to load daily words." }
            isLoadingDaily = false
        }
    }

    fun loadListeningQuiz(topicId: String = "") {
        scope.launch {
            isLoadingDaily = true
            errorBanner = null
            apiClient.fetchListeningQuiz(topicId)
                .onSuccess {
                    listeningQuiz = it
                    quizIndex = 0
                    quizScore = 0
                    quizSelectedOption = null
                }
                .onFailure { err -> errorBanner = err.message ?: "Unable to load listening quiz." }
            isLoadingDaily = false
        }
    }

    fun loadMissionsAndSaved() {
        scope.launch {
            isLoadingHub = true
            errorBanner = null
            apiClient.fetchMissions().onSuccess { missions = it }
            apiClient.fetchSavedWords(userId).onSuccess { savedWords = it }
            isLoadingHub = false
        }
    }

    fun saveWordToBook(english: String, khmer: String, pronunciationHint: String = "") {
        scope.launch {
            apiClient.saveWord(userId, english, khmer, pronunciationHint)
                .onSuccess {
                    savedWords = it
                    statusBanner = "⭐ បានរក្សាទុក៖ $english"
                }
                .onFailure { err -> errorBanner = err.message ?: "Unable to save word." }
        }
    }

    fun loadBooks(level: String = bookLevelFilter, query: String = bookSearchQuery) {
        scope.launch {
            isLoadingBooks = true
            errorBanner = null
            apiClient.fetchBooks(userId, level, query)
                .onSuccess { books = it }
                .onFailure { err -> errorBanner = err.message ?: "Unable to load lesson books." }
            isLoadingBooks = false
        }
    }

    fun loadBookPhrases(bookId: String, page: Int = 1, query: String = "", random: Boolean = false) {
        scope.launch {
            apiClient.fetchBookPhrases(bookId, page, 20, query, random)
                .onSuccess { bookPhrasesPage = it }
                .onFailure { err -> errorBanner = err.message ?: "Unable to load practice phrases." }
        }
    }

    fun openBook(bookId: String) {
        scope.launch {
            isLoadingBooks = true
            errorBanner = null
            lastBookLineFeedback = null
            bookPhrasesPage = null
            apiClient.fetchBookDetail(bookId, userId)
                .onSuccess {
                    selectedBook = it
                    loadBookPhrases(bookId, 1, "", false)
                }
                .onFailure { err -> errorBanner = err.message ?: "Unable to open lesson book." }
            isLoadingBooks = false
        }
    }

    fun loadVocab100(lessonId: String = activeVocab100Id) {
        scope.launch {
            isLoadingVocab100 = true
            errorBanner = null
            activeVocab100Id = lessonId
            apiClient.fetchVocab100Lessons(userId).onSuccess { vocab100Lessons = it }
            apiClient.fetchVocab100Words(lessonId, userId)
                .onSuccess { vocab100Words = it }
                .onFailure { err -> errorBanner = err.message ?: "Unable to load 100-word lesson." }
            isLoadingVocab100 = false
        }
    }

    fun loadReviewQueue() {
        scope.launch {
            isLoadingReview = true
            errorBanner = null
            apiClient.fetchReviewQueue(userId)
                .onSuccess { reviewQueue = it }
                .onFailure { err -> errorBanner = err.message ?: "Unable to load review queue." }
            isLoadingReview = false
        }
    }

    fun runBusinessTranslate() {
        val clean = bizInputText.trim()
        if (clean.isEmpty() || isLoadingBiz) return
        scope.launch {
            isLoadingBiz = true
            errorBanner = null
            apiClient.translateBusinessMessage(clean, bizTone, bizPlatform)
                .onSuccess {
                    bizResult = it
                    statusBanner = "✅ បកប្រែ និងសម្រួលពាក្យរួចរាល់! ចុច 📋 Copy ដើម្បីផ្ញើក្នុង WeChat/Telegram"
                }
                .onFailure { err -> errorBanner = err.message ?: "Unable to translate business message." }
            isLoadingBiz = false
        }
    }

    LaunchedEffect(selectedTab) {
        statusBanner = null
        if (selectedTab == 3 && books.isEmpty()) {
            loadBooks()
        } else if (selectedTab == 4 && bizTemplates.isEmpty()) {
            scope.launch { apiClient.fetchBusinessTemplates().onSuccess { bizTemplates = it } }
        } else if (selectedTab == 1) {
            if (vocab100Words.isEmpty()) loadVocab100()
            if (dailyLesson == null) loadDailyTopic()
        } else if (selectedTab == 2) {
            loadMissionsAndSaved()
        } else if (selectedTab == 5 && cefrGrammarResult == null) {
            scope.launch {
                isLoadingGrammar = true
                apiClient.fetchCefrGrammar(profile.cefrLevel).onSuccess { cefrGrammarResult = it }
                isLoadingGrammar = false
            }
        }
    }

    lateinit var handleSpokenOrTyped: (String) -> Unit

    val voiceController = remember {
        VoiceController(
            context = context,
            onListeningChanged = { isListening = it },
            onSpeakingChanged = { isSpeaking = it },
            onPartialText = { partialSpeech = it },
            onFinalText = { spoken ->
                partialSpeech = ""
                handleSpokenOrTyped(spoken)
            },
            onVoiceError = { errorBanner = it },
        )
    }

    fun submitSpeakingTest(word: DailyWordItem, attempt: String) {
        val clean = attempt.trim()
        if (clean.isEmpty() || isSending) return
        errorBanner = null
        isSending = true
        scope.launch {
            apiClient.evaluateSpeakingTest(userId, word.english, clean)
                .onSuccess { res ->
                    profile = res.profile
                    lastTestResult = res
                    if (res.passed) {
                        passedWordIds = passedWordIds + word.id
                    }
                    voiceController.speak(word.english, "en-US", speechRate)
                }
                .onFailure { err ->
                    errorBanner = err.message ?: "Unable to evaluate speaking test."
                }
            isSending = false
        }
    }

    handleSpokenOrTyped = { rawText ->
        val clean = rawText.trim()
        if (selectedTab == 3 && activeUploadedDoc != null && activeDocSentenceIndex != null) {
            val docId = activeUploadedDoc!!.id
            val sIdx = activeDocSentenceIndex!!
            activeDocSentenceIndex = null
            scope.launch {
                apiClient.checkDocSentence(userId, docId, sIdx, clean)
                    .onSuccess { res ->
                        profile = res.profile
                        activeUploadedDoc = res.doc
                        docCheckResults = docCheckResults + (sIdx to res)
                        statusBanner = "📊 ប្រយោគ #${sIdx + 1}៖ បាន ${res.score}%!"
                    }
                    .onFailure { err -> errorBanner = err.message ?: "Unable to check sentence." }
            }
        } else if (selectedTab == 4 && clean.isNotEmpty()) {
            bizInputText = clean
            runBusinessTranslate()
        } else if (selectedTab == 3 && activeBookPhraseTarget != null) {
            val targetP = activeBookPhraseTarget!!
            activeBookPhraseTarget = null
            scope.launch {
                apiClient.evaluateSpeakingTest(userId, targetP.english, clean)
                    .onSuccess { res ->
                        profile = res.profile
                        lastBookLineFeedback = "អ្នកនិយាយ៖ \"$clean\"\n${res.feedbackKm}"
                        apiClient.submitVocabReview(
                            userId = userId,
                            wordId = targetP.id,
                            english = targetP.english,
                            khmer = targetP.khmer,
                            pronunciationHint = targetP.pronunciationHint,
                            score = res.score,
                        ).onSuccess { updated -> profile = updated }
                    }
                    .onFailure { err -> errorBanner = err.message ?: "Unable to evaluate phrase." }
            }
        } else if (selectedTab == 3 && activeBookLineTarget != null && selectedBook != null) {
            val targetLine = activeBookLineTarget!!
            val lineIdx = activeBookLineIndex ?: 0
            val bookId = selectedBook!!.id
            activeBookLineIndex = null
            activeBookLineTarget = null
            scope.launch {
                apiClient.evaluateSpeakingTest(userId, targetLine.english, clean)
                    .onSuccess { res ->
                        profile = res.profile
                        lastBookLineFeedback = "អ្នកនិយាយ៖ \"$clean\"\n${res.feedbackKm}"
                        if (res.passed) {
                            apiClient.recordLessonProgress(userId, bookId, lineIdx, res.score, false)
                                .onSuccess { updated ->
                                    profile = updated
                                    selectedBook = selectedBook?.copy(
                                        practicedLines = selectedBook!!.practicedLines + lineIdx
                                    )
                                }
                        }
                    }
                    .onFailure { err -> errorBanner = err.message ?: "Unable to evaluate line." }
            }
        } else if (selectedTab == 1 && practiceSubMode == 0 && activeShadowWord != null) {
            val targetWord = activeShadowWord!!
            activeShadowWord = null
            scope.launch {
                apiClient.evaluateSpeakingTest(userId, targetWord.english, clean)
                    .onSuccess { res ->
                        profile = res.profile
                        lastShadowFeedback = "អ្នកនិយាយ៖ \"$clean\"\n${res.feedbackKm}"
                        apiClient.submitVocabReview(
                            userId = userId,
                            wordId = targetWord.id,
                            english = targetWord.english,
                            khmer = targetWord.khmer,
                            ipa = targetWord.ipa,
                            pronunciationHint = targetWord.pronunciationHint,
                            exampleEn = targetWord.exampleEn,
                            score = res.score,
                        ).onSuccess { updated ->
                            profile = updated
                            loadVocab100(activeVocab100Id)
                        }
                    }
                    .onFailure { err -> errorBanner = err.message ?: "Unable to evaluate word." }
            }
        } else if (selectedTab == 1 && activeTestWord != null) {
            testDraftText = clean
            submitSpeakingTest(activeTestWord!!, clean)
        } else if (clean.isNotEmpty() && !isSending) {
            errorBanner = null
            statusBanner = null
            val userMsgId = System.currentTimeMillis()
            messages = messages + ChatMessage(id = userMsgId, fromUser = true, text = clean)
            isSending = true

            scope.launch {
                val repeatTarget = pendingRepeatTarget
                if (repeatTarget != null) {
                    apiClient.evaluateRepeat(userId, repeatTarget, clean)
                        .onSuccess { res ->
                            profile = res.profile
                            pendingRepeatTarget = if (res.improved) null else repeatTarget
                            messages = messages + ChatMessage(
                                id = System.currentTimeMillis() + 1,
                                fromUser = false,
                                text = res.feedback,
                                speakLanguage = activeRecognitionLang,
                            )
                            voiceController.speak(res.feedback, activeRecognitionLang, speechRate)
                        }
                        .onFailure { err ->
                            errorBanner = err.message ?: "Unable to connect to the tutor server."
                        }
                } else {
                    apiClient.sendChatTurn(userId, clean, learningDirection, activeMission?.id)
                        .onSuccess { res ->
                            profile = res.profile
                            val t = res.tutor
                            if (t.hasCorrection && t.correctedSentence.isNotBlank()) {
                                pendingRepeatTarget = t.correctedSentence
                            }
                            messages = messages + ChatMessage(
                                id = System.currentTimeMillis() + 1,
                                fromUser = false,
                                text = buildString {
                                    append(t.reply)
                                    if (t.followUpQuestion.isNotBlank()) {
                                        append("\n")
                                        append(t.followUpQuestion)
                                    }
                                },
                                correctedSentence = t.correctedSentence,
                                explanation = t.explanation,
                                repeatPrompt = t.repeatPrompt,
                                speakLanguage = t.speakLanguage,
                            )
                            val speechOut = if (t.correctedSentence.isNotBlank()) {
                                "${t.reply}. ${t.correctedSentence}"
                            } else {
                                t.reply
                            }
                            voiceController.speak(speechOut, t.speakLanguage, speechRate)
                        }
                        .onFailure { err ->
                            errorBanner = err.message ?: "Unable to connect to the tutor server."
                        }
                }
                isSending = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { voiceController.release() }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceController.startListening(activeRecognitionLang)
        } else {
            errorBanner = "Microphone permission denied. You can still type below."
        }
    }

    fun triggerMic() {
        if (isListening) {
            voiceController.stopListening()
        } else if (isSpeaking) {
            voiceController.stopSpeaking()
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                voiceController.startListening(activeRecognitionLang)
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .systemBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // Header Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark),
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "AI Speaking Friend",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "🎓 ${profile.cefrLevel} • 🔥 ${profile.streakDays}d • ⚡ ${profile.xp} XP",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentAmber,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            scope.launch {
                                statusBanner = "🔄 កំពុងពិនិត្យ Version ថ្មី..."
                                apiClient.fetchAppVersion()
                                    .onSuccess { info ->
                                        if (info.latestVersionCode > BuildConfig.VERSION_CODE) {
                                            availableUpdate = info
                                            showUpdateDialog = true
                                            statusBanner = null
                                        } else {
                                            statusBanner = "✅ បងកំពុងប្រើ Version ថ្មីបំផុត (v${BuildConfig.VERSION_NAME}) ហើយ!"
                                        }
                                    }
                                    .onFailure {
                                        reportError("ERR-8001", "មិនអាចឆែកអាប់ដេតបានទេ")
                                    }
                            }
                        },
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = "Check updates",
                            tint = AccentEmerald,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    FilterChip(
                        selected = slowSpeech,
                        onClick = { slowSpeech = !slowSpeech },
                        label = { Text(if (slowSpeech) "🐢 0.75x" else "1.0x", fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CardElevated,
                            labelColor = TextPrimary,
                            selectedContainerColor = AccentAmber,
                            selectedLabelColor = Color.Black,
                        ),
                        border = BorderStroke(1.dp, if (slowSpeech) AccentAmber else BorderSubtle),
                    )
                    AssistChip(
                        onClick = {
                            learningDirection = if (learningDirection == "km_to_en") "en_to_km" else "km_to_en"
                            pendingRepeatTarget = null
                        },
                        label = {
                            Text(
                                if (learningDirection == "km_to_en") "KM→EN" else "EN→KM",
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(containerColor = AccentCyan),
                        border = null,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Distinct Colored Scrollable 6-Tab Pill Bar (incl. Busuu CEFR Grammar)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val tabItems = listOf(
                Triple(3, "📚 សៀវភៅ", AccentCyan),
                Triple(5, "📘 វេយ្យាករណ៍", AccentGold),
                Triple(0, "💬 សន្ទនា", AccentBlue),
                Triple(1, "📖 តេស្ត", AccentEmerald),
                Triple(2, "🎯 ពាក្យ", AccentPurple),
                Triple(4, "💼 បកប្រែ", AccentAmber),
            )
            items(tabItems, key = { it.first }) { (index, label, color) ->
                val isSelected = selectedTab == index
                Button(
                    onClick = { selectedTab = index },
                    modifier = Modifier.height(38.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) color else CardDark,
                        contentColor = if (isSelected && (color == AccentAmber || color == AccentCyan || color == AccentGold)) Color.Black else if (isSelected) Color.White else TextMuted,
                    ),
                    border = BorderStroke(1.dp, if (isSelected) color else BorderSubtle),
                ) {
                    Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }

        if (showUpdateDialog && availableUpdate != null) {
            val upd = availableUpdate!!
            AlertDialog(
                onDismissRequest = { if (!upd.forceUpdate && !isDownloadingUpdate) showUpdateDialog = false },
                containerColor = CardDark,
                title = {
                    Text(
                        "🚀 មាន Version ថ្មី (v${upd.latestVersionName})!",
                        color = AccentEmerald,
                        fontWeight = FontWeight.Bold,
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Version បច្ចុប្បន្ន៖ v${BuildConfig.VERSION_NAME} → ថ្មី៖ v${upd.latestVersionName}",
                            color = AccentAmber,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            upd.releaseNotesKm,
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (isDownloadingUpdate) {
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { updateDownloadProgress / 100f },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = AccentEmerald,
                                trackColor = CardElevated,
                            )
                            Text(
                                "⬇️ កំពុងដោនឡូតក្នុង App... $updateDownloadProgress%",
                                color = AccentCyan,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        } else if (downloadedUpdateFile != null) {
                            Text(
                                "✅ ដោនឡូតចប់ 100%! ចុច 'ដំឡើងឥឡូវនេះ' ដើម្បីអាប់ដេត!",
                                color = AccentEmerald,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !isDownloadingUpdate,
                        onClick = {
                            val readyFile = downloadedUpdateFile
                            if (readyFile != null && readyFile.exists()) {
                                val started = AppUpdater.installApk(context, readyFile)
                                if (!started) {
                                    statusBanner = "សូមបើក 'Allow from this source' ១ ដង រួចចុច 'ដំឡើងឥឡូវនេះ' ម្ដងទៀត!"
                                } else {
                                    showUpdateDialog = false
                                }
                            } else {
                                val target = upd.downloadUrl.ifBlank { upd.releasePageUrl }
                                isDownloadingUpdate = true
                                updateDownloadProgress = 0
                                scope.launch {
                                    AppUpdater.downloadApk(context, target) { pct ->
                                        updateDownloadProgress = pct
                                    }.onSuccess { apkFile ->
                                        isDownloadingUpdate = false
                                        downloadedUpdateFile = apkFile
                                        val started = AppUpdater.installApk(context, apkFile)
                                        if (!started) {
                                            statusBanner = "សូមបើក 'Allow from this source' ១ ដង រួចចុច 'ដំឡើងឥឡូវនេះ'!"
                                        } else {
                                            showUpdateDialog = false
                                        }
                                    }.onFailure { err ->
                                        isDownloadingUpdate = false
                                        reportError("ERR-8002", err.message ?: "ដោនឡូតអាប់ដេតមិនបានសម្រេច")
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = Color.Black),
                    ) {
                        Text(
                            when {
                                isDownloadingUpdate -> "កំពុងដោនឡូត $updateDownloadProgress%"
                                downloadedUpdateFile != null -> "⚡ ដំឡើងឥឡូវនេះ"
                                else -> "⬇️ អាប់ដេតឥឡូវនេះ"
                            },
                            fontWeight = FontWeight.Bold,
                        )
                    }
                },
                dismissButton = {
                    if (!upd.forceUpdate && !isDownloadingUpdate) {
                        TextButton(onClick = { showUpdateDialog = false }) {
                            Text("ពេលក្រោយ", color = TextMuted)
                        }
                    }
                },
            )
        }

        if (availableUpdate != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2F24)),
                border = BorderStroke(1.dp, AccentEmerald),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "🚀 មាន Version ថ្មី v${availableUpdate!!.latestVersionName}!",
                        color = Color(0xFFA7F3D0),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Button(
                        onClick = { showUpdateDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = Color.Black),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    ) {
                        Text("អាប់ដេត", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (errorBanner != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3F1116)),
                border = BorderStroke(1.dp, AccentRed),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val formattedErr = if (errorBanner.orEmpty().contains("ERR-")) errorBanner.orEmpty() else "[ERR-1001] ${errorBanner.orEmpty()}"
                    Text(
                        text = formattedErr,
                        color = Color(0xFFFECACA),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(formattedErr))
                            statusBanner = "📋 បាន Copy កូដបញ្ហាហើយ! ផ្ញើមកខ្ញុំដើម្បីជួសជុលភ្លាម!"
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text("📋 Copy", color = AccentAmber, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (statusBanner != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2F24)),
                border = BorderStroke(1.dp, AccentEmerald),
            ) {
                Text(
                    text = statusBanner.orEmpty(),
                    color = Color(0xFFA7F3D0),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(8.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (selectedTab) {
            5 -> {
                CefrGrammarTabContent(
                    profile = profile,
                    grammarResult = cefrGrammarResult,
                    isLoading = isLoadingGrammar,
                    placementQuestions = placementQuestions,
                    placementEval = placementEval,
                    onSelectLevel = { lvl ->
                        scope.launch {
                            isLoadingGrammar = true
                            apiClient.fetchCefrGrammar(lvl).onSuccess { cefrGrammarResult = it }
                            isLoadingGrammar = false
                        }
                    },
                    onStartPlacementTest = {
                        scope.launch {
                            apiClient.fetchPlacementTest().onSuccess { placementQuestions = it }
                        }
                    },
                    onSubmitPlacementTest = { answers ->
                        scope.launch {
                            apiClient.submitPlacementTest(userId, answers)
                                .onSuccess { res ->
                                    placementEval = res.evaluation
                                    profile = res.profile
                                    statusBanner = "🎓 កម្រិត CEFR របស់បង៖ ${res.evaluation.cefrLevel}!"
                                    apiClient.fetchCefrGrammar(res.evaluation.cefrLevel)
                                        .onSuccess { cefrGrammarResult = it }
                                }
                                .onFailure { err -> errorBanner = err.message ?: "Unable to submit placement test." }
                        }
                    },
                    onCompleteGrammar = { lessonId ->
                        scope.launch {
                            apiClient.completeGrammarLesson(userId, lessonId)
                                .onSuccess { profile = it }
                        }
                    },
                    onSpeak = { txt -> voiceController.speak(txt, "en-US", speechRate) },
                    modifier = Modifier.weight(1f),
                )
            }
            4 -> {
                BusinessTranslatorTab(
                    inputText = bizInputText,
                    platform = bizPlatform,
                    tone = bizTone,
                    templates = bizTemplates,
                    result = bizResult,
                    isLoading = isLoadingBiz,
                    onInputChange = { bizInputText = it },
                    onPlatformChange = { bizPlatform = it },
                    onToneChange = { bizTone = it },
                    onTranslate = { runBusinessTranslate() },
                    onSpeakInput = { triggerMic() },
                    onSpeakText = { txt, lang -> voiceController.speak(txt, lang, speechRate) },
                    onCopied = { msg -> statusBanner = msg },
                    modifier = Modifier.weight(1f),
                )
            }
            3 -> {
                if (activeUploadedDoc != null) {
                    UploadedDocReaderView(
                        doc = activeUploadedDoc!!,
                        lastCheckBySentence = docCheckResults,
                        activeCheckSentenceIndex = activeDocSentenceIndex,
                        onBack = {
                            activeUploadedDoc = null
                            activeDocSentenceIndex = null
                            scope.launch { apiClient.fetchUploadedDocs(userId).onSuccess { uploadedDocs = it } }
                        },
                        onSpeak = { txt -> voiceController.speak(txt, "en-US", speechRate) },
                        onCheckSentence = { idx, txt ->
                            activeDocSentenceIndex = idx
                            statusBanner = "🎤 កំពុងស្ដាប់ប្រយោគ #${idx + 1}៖ \"$txt\""
                            triggerMic()
                        },
                        modifier = Modifier.weight(1f),
                    )
                } else {
                BooksTabContent(
                    profile = profile,
                    books = books,
                    selectedBook = selectedBook,
                    bookPhrasesPage = bookPhrasesPage,
                    selectedLevel = bookLevelFilter,
                    searchQuery = bookSearchQuery,
                    isLoading = isLoadingBooks,
                    activePracticeLineIndex = activeBookLineIndex,
                    lastLineFeedback = lastBookLineFeedback,
                    onLevelChange = { lvl ->
                        bookLevelFilter = lvl
                        loadBooks(lvl, bookSearchQuery)
                    },
                    onSearchChange = { q ->
                        bookSearchQuery = q
                        loadBooks(bookLevelFilter, q)
                    },
                    onOpenBook = { id -> openBook(id) },
                    onCloseBook = {
                        selectedBook = null
                        bookPhrasesPage = null
                        activeBookLineIndex = null
                        activeBookLineTarget = null
                        activeBookPhraseTarget = null
                        loadBooks()
                    },
                    onLoadBookPhrases = { id, page, q, random -> loadBookPhrases(id, page, q, random) },
                    onSpeakText = { txt -> voiceController.speak(txt, "en-US", speechRate) },
                    onPracticeLine = { idx, line ->
                        activeBookPhraseTarget = null
                        activeBookLineIndex = idx
                        activeBookLineTarget = line
                        lastBookLineFeedback = "🎤 កំពុងស្ដាប់... សូមនិយាយថា៖ \"${line.english}\""
                        triggerMic()
                    },
                    onPracticePhrase = { p ->
                        activeBookLineIndex = null
                        activeBookLineTarget = null
                        activeBookPhraseTarget = p
                        lastBookLineFeedback = "🎤 កំពុងស្ដាប់... និយាយថា៖ \"${p.english}\""
                        triggerMic()
                    },
                    onSaveWord = { en, km, pron -> saveWordToBook(en, km, pron) },
                    onCompleteBook = { id ->
                        scope.launch {
                            apiClient.recordLessonProgress(userId, id, null, 100, true)
                                .onSuccess { updated ->
                                    profile = updated
                                    selectedBook = selectedBook?.copy(completed = true)
                                    statusBanner = "🎉 អបអរសាទរ! បងបានបញ្ចប់មេរៀននេះ (+50 XP)!"
                                }
                                .onFailure { err -> errorBanner = err.message ?: "Unable to complete book." }
                        }
                    },
                    onStartMission = { m ->
                        activeMission = m
                        pendingRepeatTarget = null
                        messages = messages + ChatMessage(
                            id = System.currentTimeMillis(),
                            fromUser = false,
                            text = "🎯 ${m.titleKm}\n${m.starterEn}\n${m.starterKm}",
                            speakLanguage = "en-US",
                        )
                        voiceController.speak(m.starterEn, "en-US", speechRate)
                        selectedTab = 0
                    },
                    uploadedDocs = uploadedDocs,
                    isUploadingDoc = isUploadingDoc,
                    onPickUploadFile = {
                        filePickerLauncher.launch(
                            arrayOf(
                                "text/plain",
                                "text/markdown",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                "*/*",
                            )
                        )
                    },
                    onPasteNote = { title, rawText ->
                        scope.launch {
                            isUploadingDoc = true
                            apiClient.uploadDoc(userId, title, "$title.txt", rawText = rawText)
                                .onSuccess { (doc, list) ->
                                    uploadedDocs = list
                                    activeUploadedDoc = doc
                                    docCheckResults = emptyMap()
                                    statusBanner = "✅ រក្សាទុក \"${doc.title}\" រួចរាល់!"
                                }
                                .onFailure { err -> errorBanner = err.message ?: "Unable to save note." }
                            isUploadingDoc = false
                        }
                    },
                    onOpenUploadedDoc = { id ->
                        scope.launch {
                            apiClient.fetchUploadedDocDetail(id, userId)
                                .onSuccess {
                                    activeUploadedDoc = it
                                    docCheckResults = emptyMap()
                                }
                                .onFailure { err -> errorBanner = err.message ?: "Unable to open file." }
                        }
                    },
                    onDeleteUploadedDoc = { id ->
                        scope.launch {
                            apiClient.deleteUploadedDoc(id, userId).onSuccess { uploadedDocs = it }
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                }
            }
            0 -> {
                // Active Roleplay Mission Banner
                val mission = activeMission
                if (mission != null) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MissionCardBg),
                        border = BorderStroke(1.dp, AccentPurple),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "🎯 បេសកកម្ម៖ ${mission.titleKm}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD8B4FE),
                                )
                                Text(
                                    "គោលដៅ៖ ${mission.goalKm}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                )
                            }
                            IconButton(onClick = { activeMission = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Exit mission", tint = AccentRed)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Conversation transcript
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(messages, key = { it.id }) { msg ->
                        MessageBubble(
                            message = msg,
                            onRepeat = { sentence, lang -> voiceController.speak(sentence, lang, speechRate) },
                            onSave = { en, km -> saveWordToBook(en, km) },
                        )
                    }
                    if (partialSpeech.isNotBlank()) {
                        item {
                            Text(
                                "🎙️ Listening: $partialSpeech",
                                style = MaterialTheme.typography.bodySmall,
                                color = AccentCyan,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Color-Coded Quick Helper Chips + Khmer/English Mic Switch
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item {
                        FilterChip(
                            selected = khmerMicMode,
                            onClick = { khmerMicMode = !khmerMicMode },
                            label = {
                                Text(
                                    if (khmerMicMode) "🎤 ខ្មែរ (KH)" else "🎤 អង់គ្លេស (EN)",
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CardElevated,
                                labelColor = AccentCyan,
                                selectedContainerColor = AccentPurple,
                                selectedLabelColor = Color.White,
                            ),
                            border = BorderStroke(1.dp, if (khmerMicMode) AccentPurple else AccentCyan),
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { handleSpokenOrTyped("សូមពន្យល់ប្រយោគមុនជាភាសាខ្មែរឱ្យច្បាស់បន្តិច") },
                            label = { Text("ពន្យល់ជាខ្មែរ", color = AccentAmber) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = CardDark),
                            border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.6f)),
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { handleSpokenOrTyped("សូមឱ្យឧទាហរណ៍ប្រើប្រាស់ ១ ប្រយោគ") },
                            label = { Text("ឱ្យឧទាហរណ៍ ១", color = AccentEmerald) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = CardDark),
                            border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.6f)),
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { handleSpokenOrTyped("សូមបង្រៀនពាក្យអង់គ្លេសថ្មី ១ ពាក្យប្រចាំថ្ងៃ") },
                            label = { Text("បង្រៀនពាក្យថ្មី", color = AccentBlue) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = CardDark),
                            border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.6f)),
                        )
                    }
                    item {
                        AssistChip(
                            onClick = {
                                val lastAi = messages.lastOrNull { !it.fromUser }
                                if (lastAi != null) {
                                    voiceController.speak(lastAi.text, lastAi.speakLanguage, speechRate)
                                }
                            },
                            label = { Text("🔊 ស្ដាប់ម្ដងទៀត", color = AccentCyan) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = CardDark),
                            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.6f)),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Input Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        placeholder = {
                            Text(
                                if (khmerMicMode) "និយាយ ឬវាយជាខ្មែរ..." else "វាយជាខ្មែរ ឬអង់គ្លេស...",
                                color = TextMuted,
                            )
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CardDark,
                            unfocusedContainerColor = CardDark,
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                        ),
                    )
                    FilledIconButton(
                        onClick = {
                            val toSend = draftText
                            draftText = ""
                            handleSpokenOrTyped(toSend)
                        },
                        enabled = draftText.isNotBlank() && !isSending,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = AccentEmerald,
                            contentColor = Color.White,
                            disabledContainerColor = CardElevated,
                            disabledContentColor = TextMuted,
                        ),
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send message")
                    }
                    FloatingActionButton(
                        onClick = { triggerMic() },
                        shape = CircleShape,
                        containerColor = if (isListening) AccentRed else AccentBlue,
                        contentColor = Color.White,
                    ) {
                        Icon(
                            imageVector = if (isListening || isSpeaking) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (isListening) "Stop listening" else "Speak",
                        )
                    }
                }
            }

            1 -> {
                // 100-Word Native Shadowing, Daily SRS Review, Daily Words & Listening Quiz Tab
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val modes = listOf(
                        Triple(0, "🔥 ១០០ ពាក្យ", AccentAmber),
                        Triple(1, "🧠 រំលឹកប្រចាំថ្ងៃ", AccentPurple),
                        Triple(2, "📖 ប្រយោគ/តេស្ត", AccentEmerald),
                        Triple(3, "🎧 Quiz ស្ដាប់", AccentCyan),
                    )
                    items(modes) { (modeIdx, label, color) ->
                        val active = practiceSubMode == modeIdx
                        FilterChip(
                            selected = active,
                            onClick = {
                                practiceSubMode = modeIdx
                                showListeningQuiz = modeIdx == 3
                                when (modeIdx) {
                                    0 -> if (vocab100Words.isEmpty()) loadVocab100()
                                    1 -> loadReviewQueue()
                                    2 -> if (dailyLesson == null) loadDailyTopic()
                                    3 -> loadListeningQuiz(dailyLesson?.topicId.orEmpty())
                                }
                            },
                            label = { Text(label, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CardDark,
                                labelColor = TextMuted,
                                selectedContainerColor = color,
                                selectedLabelColor = if (color == AccentAmber || color == AccentCyan) Color.Black else Color.White,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (practiceSubMode == 0) {
                    Vocab100Section(
                        lessons = vocab100Lessons,
                        activeLessonId = activeVocab100Id,
                        words = vocab100Words,
                        isLoading = isLoadingVocab100,
                        lastFeedback = lastShadowFeedback,
                        onSelectLesson = { id -> loadVocab100(id) },
                        onSpeak = { txt -> voiceController.speak(txt, "en-US", speechRate) },
                        onShadowWord = { w ->
                            activeShadowWord = w
                            lastShadowFeedback = "🎤 កំពុងស្ដាប់... និយាយពាក្យ៖ \"${w.english}\""
                            triggerMic()
                        },
                        onMemorizeWord = { w ->
                            scope.launch {
                                apiClient.submitVocabReview(
                                    userId = userId,
                                    wordId = w.id,
                                    english = w.english,
                                    khmer = w.khmer,
                                    ipa = w.ipa,
                                    pronunciationHint = w.pronunciationHint,
                                    exampleEn = w.exampleEn,
                                    rating = "good",
                                ).onSuccess { updated ->
                                    profile = updated
                                    statusBanner = "✅ បានរក្សាទុក \"${w.english}\" ចូលកាលវិភាគរំលឹក (+10 XP)"
                                    loadVocab100(activeVocab100Id)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                } else if (practiceSubMode == 1) {
                    DailyReviewSection(
                        queueResult = reviewQueue,
                        isLoading = isLoadingReview,
                        onSpeak = { txt -> voiceController.speak(txt, "en-US", speechRate) },
                        onRateWord = { item, rating ->
                            scope.launch {
                                apiClient.submitVocabReview(
                                    userId = userId,
                                    wordId = item.wordId,
                                    english = item.english,
                                    khmer = item.khmer,
                                    ipa = item.ipa,
                                    pronunciationHint = item.pronunciationHint,
                                    exampleEn = item.exampleEn,
                                    rating = rating,
                                ).onSuccess { updated ->
                                    profile = updated
                                    statusBanner = if (rating == "again") "🔁 នឹងរំលឹក \"${item.english}\" ម្ដងទៀត!" else "✅ ល្អណាស់! (+10 XP)"
                                    loadReviewQueue()
                                }
                            }
                        },
                        onGoToVocab100 = {
                            practiceSubMode = 0
                            loadVocab100()
                        },
                        modifier = Modifier.weight(1f),
                    )
                } else if (showListeningQuiz) {
                    val quiz = listeningQuiz
                    if (isLoadingDaily && quiz == null) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AccentCyan)
                        }
                    } else if (quiz != null && quiz.questions.isNotEmpty()) {
                        val isFinished = quizIndex >= quiz.questions.size
                        if (isFinished) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = QuizCardBg),
                                border = BorderStroke(1.dp, AccentCyan),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        "🎉 បញ្ចប់តេស្តស្ដាប់!",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        "ពិន្ទុរបស់បង៖ $quizScore / ${quiz.questions.size}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentGold,
                                    )
                                    Button(
                                        onClick = { loadListeningQuiz(quiz.topicId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color.Black),
                                    ) {
                                        Text("តេស្តម្ដងទៀត", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            val q = quiz.questions[quizIndex]
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = QuizCardBg),
                                border = BorderStroke(1.dp, AccentCyan),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        "សំណួរទី ${quizIndex + 1} / ${quiz.questions.size} • ពិន្ទុ៖ $quizScore",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentGold,
                                    )
                                    Button(
                                        onClick = { voiceController.speak(q.audioEn, "en-US", speechRate) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White),
                                    ) {
                                        Icon(Icons.Default.Headphones, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("ចុចស្ដាប់ប្រយោគអង់គ្លេស 🔊", fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        "តើប្រយោគដែលបងទើបស្ដាប់ប្រែជាខ្មែរថាម៉េច?",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary,
                                    )
                                    q.optionsKm.forEach { opt ->
                                        val isPicked = quizSelectedOption == opt
                                        val isCorrect = opt == q.correctKm
                                        val btnBg = when {
                                            quizSelectedOption == null -> CardDark
                                            isCorrect -> Color(0xFF065F46)
                                            isPicked -> Color(0xFF7F1D1D)
                                            else -> CardDark
                                        }
                                        val borderCol = when {
                                            quizSelectedOption == null -> BorderSubtle
                                            isCorrect -> AccentEmerald
                                            isPicked -> AccentRed
                                            else -> BorderSubtle
                                        }
                                        Button(
                                            onClick = {
                                                if (quizSelectedOption == null) {
                                                    quizSelectedOption = opt
                                                    if (isCorrect) quizScore += 1
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = btnBg,
                                                contentColor = TextPrimary,
                                            ),
                                            border = BorderStroke(1.dp, borderCol),
                                        ) {
                                            val prefix = when {
                                                quizSelectedOption == null -> ""
                                                isCorrect -> "✅ "
                                                isPicked -> "❌ "
                                                else -> ""
                                            }
                                            Text("$prefix$opt")
                                        }
                                    }
                                    if (quizSelectedOption != null) {
                                        HorizontalDivider(color = BorderSubtle)
                                        Text(
                                            "ប្រយោគពិត៖ ${q.audioEn}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentCyan,
                                        )
                                        Text("អានថា៖ ${q.pronunciationHint}", style = MaterialTheme.typography.bodySmall, color = AccentAmber)
                                        Button(
                                            onClick = {
                                                quizIndex += 1
                                                quizSelectedOption = null
                                            },
                                            modifier = Modifier.align(Alignment.End),
                                            colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = Color.White),
                                        ) {
                                            Text(if (quizIndex + 1 < quiz.questions.size) "សំណួរបន្ទាប់ →" else "មើលពិន្ទុសរុប")
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val lesson = dailyLesson
                    if (isLoadingDaily && lesson == null) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AccentEmerald)
                        }
                    } else if (lesson != null) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(lesson.topics, key = { it.id }) { topic ->
                                val sel = topic.id == lesson.topicId
                                FilterChip(
                                    selected = sel,
                                    onClick = {
                                        activeTestWord = null
                                        lastTestResult = null
                                        loadDailyTopic(topic.id)
                                    },
                                    label = { Text(topic.titleKm, fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = CardDark,
                                        labelColor = TextMuted,
                                        selectedContainerColor = AccentBlue,
                                        selectedLabelColor = Color.White,
                                    ),
                                    border = BorderStroke(1.dp, if (sel) AccentBlue else BorderSubtle),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val testWord = activeTestWord
                        if (testWord != null) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = TestCardBg),
                                border = BorderStroke(1.dp, AccentEmerald),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "🎤 តេស្តនិយាយ (Speaking Test)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentEmerald,
                                    )
                                    Text(testWord.testPromptKm, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text(
                                        "ជំនួយអាន៖ ${testWord.pronunciationHint}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AccentAmber,
                                    )
                                    if (partialSpeech.isNotBlank()) {
                                        Text(
                                            "🎙️ Listening: $partialSpeech",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AccentCyan,
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        OutlinedTextField(
                                            value = testDraftText,
                                            onValueChange = { testDraftText = it },
                                            placeholder = { Text("និយាយ ឬវាយជាអង់គ្លេស...", color = TextMuted) },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = CardDark,
                                                unfocusedContainerColor = CardDark,
                                                focusedBorderColor = AccentEmerald,
                                                unfocusedBorderColor = BorderSubtle,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary,
                                            ),
                                        )
                                        FilledIconButton(
                                            onClick = { submitSpeakingTest(testWord, testDraftText) },
                                            enabled = testDraftText.isNotBlank() && !isSending,
                                            colors = IconButtonDefaults.filledIconButtonColors(
                                                containerColor = AccentEmerald,
                                                contentColor = Color.White,
                                            ),
                                        ) {
                                            Icon(Icons.Default.Send, contentDescription = "Check answer")
                                        }
                                        FilledIconButton(
                                            onClick = { triggerMic() },
                                            colors = IconButtonDefaults.filledIconButtonColors(
                                                containerColor = if (isListening) AccentRed else AccentBlue,
                                                contentColor = Color.White,
                                            ),
                                        ) {
                                            Icon(
                                                imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                                                contentDescription = "Speak test answer",
                                            )
                                        }
                                    }
                                    val res = lastTestResult
                                    if (res != null) {
                                        Text(
                                            text = "${res.feedbackKm} (${res.score}%)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (res.passed) AccentGold else AccentRed,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(lesson.words, key = { it.id }) { word ->
                                val isPassed = passedWordIds.contains(word.id)
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = CardDark),
                                    border = BorderStroke(1.dp, if (isPassed) AccentEmerald else BorderSubtle),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = if (isPassed) "✅ ${word.english}" else word.english,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPassed) AccentEmerald else TextPrimary,
                                                modifier = Modifier.weight(1f),
                                            )
                                            IconButton(onClick = { voiceController.speak(word.english, "en-US", speechRate) }) {
                                                Icon(Icons.Default.VolumeUp, contentDescription = "Listen", tint = AccentCyan)
                                            }
                                            IconButton(onClick = {
                                                saveWordToBook(word.english, word.khmer, word.pronunciationHint)
                                            }) {
                                                Icon(Icons.Default.BookmarkAdd, contentDescription = "Save word", tint = AccentGold)
                                            }
                                        }
                                        Text(word.khmer, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                        Text(
                                            "អានថា៖ ${word.pronunciationHint}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AccentAmber,
                                        )
                                        Text(
                                            "Ex: ${word.exampleEn} (${word.exampleKm})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Button(
                                            onClick = {
                                                activeTestWord = word
                                                testDraftText = ""
                                                lastTestResult = null
                                                voiceController.speak(word.english, "en-US", speechRate)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = AccentEmerald,
                                                contentColor = Color.White,
                                            ),
                                        ) {
                                            Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("តេស្តនិយាយ", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // Tab 2: Roleplay Missions & Saved Wordbook
                if (isLoadingHub && missions.isEmpty() && savedWords.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AccentPurple)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            Text(
                                "🎯 បេសកកម្មសន្ទនា (Roleplay Missions)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD8B4FE),
                            )
                        }
                        items(missions, key = { it.id }) { m ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MissionCardBg),
                                border = BorderStroke(1.dp, AccentPurple.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        "${m.titleKm} (${m.titleEn})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                    )
                                    Text("គោលដៅ៖ ${m.goalKm}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    if (m.hintPhrases.isNotEmpty()) {
                                        Text(
                                            "ឃ្លាជំនួយ៖ ${m.hintPhrases.joinToString(" • ")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AccentCyan,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            activeMission = m
                                            pendingRepeatTarget = null
                                            messages = messages + ChatMessage(
                                                id = System.currentTimeMillis(),
                                                fromUser = false,
                                                text = "🎯 ${m.titleKm}\n${m.starterEn}\n${m.starterKm}",
                                                speakLanguage = "en-US",
                                            )
                                            voiceController.speak(m.starterEn, "en-US", speechRate)
                                            selectedTab = 0
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AccentPurple,
                                            contentColor = Color.White,
                                        ),
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("ចាប់ផ្ដើមសន្ទនា", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "⭐ សៀវភៅពាក្យចាំរបស់ខ្ញុំ (${savedWords.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = AccentGold,
                            )
                        }
                        if (savedWords.isEmpty()) {
                            item {
                                Text(
                                    "មិនទាន់មានពាក្យរក្សាទុកទេ។ ចុចរូប Bookmark ពណ៌មាស នៅលើពាក្យប្រចាំថ្ងៃ ឬការកែកំហុស ដើម្បីរក្សាទុករំលឹក!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                )
                            }
                        } else {
                            items(savedWords, key = { it.id }) { sw ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = CardDark),
                                    border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                sw.english,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                            )
                                            if (sw.khmer.isNotBlank()) {
                                                Text(sw.khmer, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                            }
                                            if (sw.pronunciationHint.isNotBlank()) {
                                                Text(
                                                    "អានថា៖ ${sw.pronunciationHint}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = AccentAmber,
                                                )
                                            }
                                        }
                                        IconButton(onClick = { voiceController.speak(sw.english, "en-US", speechRate) }) {
                                            Icon(Icons.Default.VolumeUp, contentDescription = "Listen", tint = AccentCyan)
                                        }
                                        IconButton(onClick = {
                                            scope.launch {
                                                apiClient.deleteSavedWord(userId, sw.id)
                                                    .onSuccess { savedWords = it }
                                            }
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove", tint = AccentRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    onRepeat: (String, String) -> Unit,
    onSave: (String, String) -> Unit,
) {
    val alignment = if (message.fromUser) Alignment.End else Alignment.Start
    val container = if (message.fromUser) UserBubbleBg else AiBubbleBg
    val borderColor = if (message.fromUser) AccentBlue else BorderSubtle

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = container),
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(message.text, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)

                if (message.correctedSentence.isNotBlank()) {
                    HorizontalDivider(color = BorderSubtle)
                    Text(
                        "✅ Correct: ${message.correctedSentence}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = AccentEmerald,
                    )
                    if (message.explanation.isNotBlank()) {
                        Text(message.explanation, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                    if (message.repeatPrompt.isNotBlank()) {
                        Text(message.repeatPrompt, style = MaterialTheme.typography.bodySmall, color = AccentAmber)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(
                            onClick = { onRepeat(message.correctedSentence, message.speakLanguage) },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = "Repeat", modifier = Modifier.size(16.dp), tint = AccentCyan)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Listen", color = AccentCyan, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(
                            onClick = { onSave(message.correctedSentence, message.explanation) },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = "Save", modifier = Modifier.size(16.dp), tint = AccentGold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("រក្សាទុក", color = AccentGold, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
