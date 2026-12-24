package com.aispeakingfriend.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.aispeakingfriend.app.data.ApiClient
import com.aispeakingfriend.app.data.DailyLessonResult
import com.aispeakingfriend.app.data.DailyWordItem
import com.aispeakingfriend.app.data.LearnerProfile
import com.aispeakingfriend.app.data.ListeningQuizResult
import com.aispeakingfriend.app.data.RoleplayMission
import com.aispeakingfriend.app.data.SavedWordItem
import com.aispeakingfriend.app.data.SpeakingTestResult
import com.aispeakingfriend.app.voice.VoiceController
import kotlinx.coroutines.launch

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
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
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

    var selectedTab by remember { mutableStateOf(0) } // 0 = Chat, 1 = Daily & Quiz, 2 = Missions & Saved
    var learningDirection by remember { mutableStateOf("km_to_en") }
    var slowSpeech by remember { mutableStateOf(false) }
    var khmerMicMode by remember { mutableStateOf(false) } // Toggle 🇰🇭 Khmer vs 🇺🇸 English Mic in Chat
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

    val speechRate = if (slowSpeech) 0.75f else 1.0f
    val activeRecognitionLang = when {
        selectedTab == 1 -> "en-US"
        khmerMicMode -> "km-KH"
        learningDirection == "en_to_km" -> "km-KH"
        else -> "en-US"
    }

    // Load initial profile & saved words count for the streak/progress header
    LaunchedEffect(Unit) {
        apiClient.fetchProfile(userId).onSuccess { profile = it }
        apiClient.fetchSavedWords(userId).onSuccess { savedWords = it }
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
                    statusBanner = "បានរក្សាទុកពាក្យ៖ $english"
                }
                .onFailure { err -> errorBanner = err.message ?: "Unable to save word." }
        }
    }

    LaunchedEffect(selectedTab) {
        statusBanner = null
        if (selectedTab == 1 && dailyLesson == null) {
            loadDailyTopic()
        } else if (selectedTab == 2) {
            loadMissionsAndSaved()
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
        if (selectedTab == 1 && activeTestWord != null) {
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

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        // Header + Daily Streak & Progress Dashboard
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("AI Speaking Friend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "🔥 ${profile.streakDays}d • ${profile.level} • ${profile.totalTurns} turns • ⭐ ${savedWords.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = slowSpeech,
                    onClick = { slowSpeech = !slowSpeech },
                    label = { Text(if (slowSpeech) "🐢 0.75x" else "1.0x") },
                )
                AssistChip(
                    onClick = {
                        learningDirection = if (learningDirection == "km_to_en") "en_to_km" else "km_to_en"
                        pendingRepeatTarget = null
                    },
                    label = { Text(if (learningDirection == "km_to_en") "KM→EN" else "EN→KM") },
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 3-Tab Navigation
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("សន្ទនា") },
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("ពាក្យ & តេស្ត") },
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("បេសកកម្ម & ចាំ") },
            )
        }

        if (errorBanner != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(
                    text = errorBanner.orEmpty(),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        if (statusBanner != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Text(
                    text = statusBanner.orEmpty(),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(8.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (selectedTab) {
            0 -> {
                // Active Roleplay Mission Banner
                val mission = activeMission
                if (mission != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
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
                                )
                                Text(
                                    "គោលដៅ៖ ${mission.goalKm}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            IconButton(onClick = { activeMission = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Exit mission")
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
                                "Listening: $partialSpeech",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Quick Helper Chips + Khmer/English Mic Switch
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item {
                        FilterChip(
                            selected = khmerMicMode,
                            onClick = { khmerMicMode = !khmerMicMode },
                            label = { Text(if (khmerMicMode) "🎤 ខ្មែរ (KH)" else "🎤 អង់គ្លេស (EN)") },
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { handleSpokenOrTyped("សូមពន្យល់ប្រយោគមុនជាភាសាខ្មែរឱ្យច្បាស់បន្តិច") },
                            label = { Text("ពន្យល់ជាខ្មែរ") },
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { handleSpokenOrTyped("សូមឱ្យឧទាហរណ៍ប្រើប្រាស់ ១ ប្រយោគ") },
                            label = { Text("ឱ្យឧទាហរណ៍ ១") },
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { handleSpokenOrTyped("សូមបង្រៀនពាក្យអង់គ្លេសថ្មី ១ ពាក្យប្រចាំថ្ងៃ") },
                            label = { Text("បង្រៀនពាក្យថ្មី") },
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
                            label = { Text("🔊 ស្ដាប់ម្ដងទៀត") },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Text fallback + Mic button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        placeholder = { Text(if (khmerMicMode) "និយាយ ឬវាយជាខ្មែរ..." else "វាយជាខ្មែរ ឬអង់គ្លេស...") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    IconButton(
                        onClick = {
                            val toSend = draftText
                            draftText = ""
                            handleSpokenOrTyped(toSend)
                        },
                        enabled = draftText.isNotBlank() && !isSending,
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send message")
                    }
                    FloatingActionButton(
                        onClick = { triggerMic() },
                        shape = CircleShape,
                        containerColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    ) {
                        Icon(
                            imageVector = if (isListening || isSpeaking) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (isListening) "Stop listening" else "Speak",
                        )
                    }
                }
            }

            1 -> {
                // Daily Words, Speaking Test & Listening Quiz Tab
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = !showListeningQuiz,
                        onClick = { showListeningQuiz = false },
                        label = { Text("📖 ពាក្យ & តេស្តនិយាយ") },
                    )
                    FilterChip(
                        selected = showListeningQuiz,
                        onClick = {
                            showListeningQuiz = true
                            loadListeningQuiz(dailyLesson?.topicId.orEmpty())
                        },
                        label = { Text("🎧 តេស្តស្ដាប់") },
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (showListeningQuiz) {
                    val quiz = listeningQuiz
                    if (isLoadingDaily && quiz == null) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (quiz != null && quiz.questions.isNotEmpty()) {
                        val isFinished = quizIndex >= quiz.questions.size
                        if (isFinished) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        "🎉 បញ្ចប់តេស្តស្ដាប់!",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        "ពិន្ទុរបស់បង៖ $quizScore / ${quiz.questions.size}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    FilledTonalButton(onClick = { loadListeningQuiz(quiz.topicId) }) {
                                        Text("តេស្តម្ដងទៀត")
                                    }
                                }
                            }
                        } else {
                            val q = quiz.questions[quizIndex]
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
                                    )
                                    Button(
                                        onClick = { voiceController.speak(q.audioEn, "en-US", speechRate) },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Icon(Icons.Default.Headphones, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("ចុចស្ដាប់ប្រយោគអង់គ្លេស 🔊")
                                    }
                                    Text(
                                        "តើប្រយោគដែលបងទើបស្ដាប់ប្រែជាខ្មែរថាម៉េច?",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    q.optionsKm.forEach { opt ->
                                        val isPicked = quizSelectedOption == opt
                                        val isCorrect = opt == q.correctKm
                                        OutlinedButton(
                                            onClick = {
                                                if (quizSelectedOption == null) {
                                                    quizSelectedOption = opt
                                                    if (isCorrect) quizScore += 1
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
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
                                        HorizontalDivider()
                                        Text(
                                            "ប្រយោគពិត៖ ${q.audioEn}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text("អានថា៖ ${q.pronunciationHint}", style = MaterialTheme.typography.bodySmall)
                                        FilledTonalButton(
                                            onClick = {
                                                quizIndex += 1
                                                quizSelectedOption = null
                                            },
                                            modifier = Modifier.align(Alignment.End),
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
                            CircularProgressIndicator()
                        }
                    } else if (lesson != null) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(lesson.topics, key = { it.id }) { topic ->
                                FilterChip(
                                    selected = topic.id == lesson.topicId,
                                    onClick = {
                                        activeTestWord = null
                                        lastTestResult = null
                                        loadDailyTopic(topic.id)
                                    },
                                    label = { Text(topic.titleKm) },
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val testWord = activeTestWord
                        if (testWord != null) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "🎤 តេស្តនិយាយ (Speaking Test)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(testWord.testPromptKm, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        "ជំនួយអាន៖ ${testWord.pronunciationHint}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    if (partialSpeech.isNotBlank()) {
                                        Text(
                                            "Listening: $partialSpeech",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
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
                                            placeholder = { Text("និយាយ ឬវាយជាអង់គ្លេស...") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                        )
                                        IconButton(
                                            onClick = { submitSpeakingTest(testWord, testDraftText) },
                                            enabled = testDraftText.isNotBlank() && !isSending,
                                        ) {
                                            Icon(Icons.Default.Send, contentDescription = "Check answer")
                                        }
                                        FilledIconButton(onClick = { triggerMic() }) {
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
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (res.passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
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
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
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
                                                modifier = Modifier.weight(1f),
                                            )
                                            IconButton(onClick = { voiceController.speak(word.english, "en-US", speechRate) }) {
                                                Icon(Icons.Default.VolumeUp, contentDescription = "Listen")
                                            }
                                            IconButton(onClick = {
                                                saveWordToBook(word.english, word.khmer, word.pronunciationHint)
                                            }) {
                                                Icon(Icons.Default.BookmarkAdd, contentDescription = "Save word")
                                            }
                                        }
                                        Text(word.khmer, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            "អានថា៖ ${word.pronunciationHint}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            "Ex: ${word.exampleEn} (${word.exampleKm})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        FilledTonalButton(
                                            onClick = {
                                                activeTestWord = word
                                                testDraftText = ""
                                                lastTestResult = null
                                                voiceController.speak(word.english, "en-US", speechRate)
                                            }
                                        ) {
                                            Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("តេស្តនិយាយ")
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
                        CircularProgressIndicator()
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
                            )
                        }
                        items(missions, key = { it.id }) { m ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        "${m.titleKm} (${m.titleEn})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text("គោលដៅ៖ ${m.goalKm}", style = MaterialTheme.typography.bodySmall)
                                    if (m.hintPhrases.isNotEmpty()) {
                                        Text(
                                            "ឃ្លាជំនួយ៖ ${m.hintPhrases.joinToString(" • ")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    FilledTonalButton(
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
                                        }
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("ចាប់ផ្ដើមសន្ទនា")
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
                            )
                        }
                        if (savedWords.isEmpty()) {
                            item {
                                Text(
                                    "មិនទាន់មានពាក្យរក្សាទុកទេ។ ចុចរូប Bookmark នៅលើពាក្យប្រចាំថ្ងៃ ឬការកែកំហុស ដើម្បីរក្សាទុករំលឹក!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            items(savedWords, key = { it.id }) { sw ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(sw.english, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            if (sw.khmer.isNotBlank()) {
                                                Text(sw.khmer, style = MaterialTheme.typography.bodySmall)
                                            }
                                            if (sw.pronunciationHint.isNotBlank()) {
                                                Text(
                                                    "អានថា៖ ${sw.pronunciationHint}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                        }
                                        IconButton(onClick = { voiceController.speak(sw.english, "en-US", speechRate) }) {
                                            Icon(Icons.Default.VolumeUp, contentDescription = "Listen")
                                        }
                                        IconButton(onClick = {
                                            scope.launch {
                                                apiClient.deleteSavedWord(userId, sw.id)
                                                    .onSuccess { savedWords = it }
                                            }
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove")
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
    val container = if (message.fromUser) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = container),
            modifier = Modifier.widthIn(max = 310.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(message.text, style = MaterialTheme.typography.bodyMedium)

                if (message.correctedSentence.isNotBlank()) {
                    HorizontalDivider()
                    Text(
                        "Correct: ${message.correctedSentence}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (message.explanation.isNotBlank()) {
                        Text(message.explanation, style = MaterialTheme.typography.bodySmall)
                    }
                    if (message.repeatPrompt.isNotBlank()) {
                        Text(message.repeatPrompt, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(
                            onClick = { onRepeat(message.correctedSentence, message.speakLanguage) },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = "Repeat", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Listen")
                        }
                        TextButton(
                            onClick = { onSave(message.correctedSentence, message.explanation) },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = "Save", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("រក្សាទុក")
                        }
                    }
                }
            }
        }
    }
}
