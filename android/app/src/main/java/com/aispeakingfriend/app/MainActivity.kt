package com.aispeakingfriend.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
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

    var selectedTab by remember { mutableStateOf(0) } // 0 = Chat, 1 = Daily & Quiz, 2 = Missions & Saved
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
                    statusBanner = "⭐ បានរក្សាទុក៖ $english"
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
                        "🔥 ${profile.streakDays}d • ${profile.level} • ⭐ ${savedWords.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentAmber,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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

        // Distinct Colored 3-Tab Pill Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val tabItems = listOf(
                Triple(0, "💬 សន្ទនា", AccentBlue),
                Triple(1, "📖 ពាក្យ & តេស្ត", AccentEmerald),
                Triple(2, "🎯 បេសកកម្ម", AccentPurple),
            )
            tabItems.forEach { (index, label, color) ->
                val isSelected = selectedTab == index
                Button(
                    onClick = { selectedTab = index },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) color else CardDark,
                        contentColor = if (isSelected) Color.White else TextMuted,
                    ),
                    border = BorderStroke(1.dp, if (isSelected) color else BorderSubtle),
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }

        if (errorBanner != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3F1116)),
                border = BorderStroke(1.dp, AccentRed),
            ) {
                Text(
                    text = errorBanner.orEmpty(),
                    color = Color(0xFFFECACA),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(10.dp),
                )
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
                // Daily Words, Speaking Test & Listening Quiz Tab
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { showListeningQuiz = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!showListeningQuiz) AccentEmerald else CardDark,
                            contentColor = if (!showListeningQuiz) Color.White else TextMuted,
                        ),
                        border = BorderStroke(1.dp, if (!showListeningQuiz) AccentEmerald else BorderSubtle),
                    ) {
                        Text("📖 ពាក្យ & តេស្តនិយាយ", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            showListeningQuiz = true
                            loadListeningQuiz(dailyLesson?.topicId.orEmpty())
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showListeningQuiz) AccentCyan else CardDark,
                            contentColor = if (showListeningQuiz) Color.Black else TextMuted,
                        ),
                        border = BorderStroke(1.dp, if (showListeningQuiz) AccentCyan else BorderSubtle),
                    ) {
                        Text("🎧 តេស្តស្ដាប់", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (showListeningQuiz) {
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
