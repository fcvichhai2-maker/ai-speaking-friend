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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.aispeakingfriend.app.data.ApiClient
import com.aispeakingfriend.app.data.LearnerProfile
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

    var learningDirection by remember { mutableStateOf("km_to_en") }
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
    var pendingRepeatTarget by remember { mutableStateOf<String?>(null) }

    val activeRecognitionLang = if (learningDirection == "en_to_km") "km-KH" else "en-US"

    lateinit var sendTurn: (String) -> Unit

    val voiceController = remember {
        VoiceController(
            context = context,
            onListeningChanged = { isListening = it },
            onSpeakingChanged = { isSpeaking = it },
            onPartialText = { partialSpeech = it },
            onFinalText = { spoken ->
                partialSpeech = ""
                sendTurn(spoken)
            },
            onVoiceError = { errorBanner = it },
        )
    }

    sendTurn = { rawText ->
        val clean = rawText.trim()
        if (clean.isNotEmpty() && !isSending) {
            errorBanner = null
            val userMsgId = System.currentTimeMillis()
            messages = messages + ChatMessage(id = userMsgId, fromUser = true, text = clean)
            isSending = true

            scope.launch {
                val repeatTarget = pendingRepeatTarget
                if (repeatTarget != null) {
                    apiClient.evaluateRepeat("default-android-user", repeatTarget, clean)
                        .onSuccess { res ->
                            profile = res.profile
                            pendingRepeatTarget = if (res.improved) null else repeatTarget
                            messages = messages + ChatMessage(
                                id = System.currentTimeMillis() + 1,
                                fromUser = false,
                                text = res.feedback,
                                speakLanguage = activeRecognitionLang,
                            )
                            voiceController.speak(res.feedback, activeRecognitionLang)
                        }
                        .onFailure { err ->
                            errorBanner = err.message ?: "Unable to connect to the tutor server."
                        }
                } else {
                    apiClient.sendChatTurn("default-android-user", clean, learningDirection)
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
                            voiceController.speak(speechOut, t.speakLanguage)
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

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("AI Speaking Friend", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "${profile.level} • ${profile.totalTurns} turns",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AssistChip(
                onClick = {
                    learningDirection = if (learningDirection == "km_to_en") "en_to_km" else "km_to_en"
                    pendingRepeatTarget = null
                },
                label = { Text(if (learningDirection == "km_to_en") "KM → EN" else "EN → KM") },
            )
        }

        if (errorBanner != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(
                    text = errorBanner.orEmpty(),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Conversation transcript
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                MessageBubble(
                    message = msg,
                    onRepeat = { sentence, lang -> voiceController.speak(sentence, lang) },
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

        Spacer(modifier = Modifier.height(10.dp))

        // Text fallback + Mic button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draftText,
                onValueChange = { draftText = it },
                placeholder = { Text("Type if you can't speak...") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            IconButton(
                onClick = {
                    val toSend = draftText
                    draftText = ""
                    sendTurn(toSend)
                },
                enabled = draftText.isNotBlank() && !isSending,
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send message")
            }
            FloatingActionButton(
                onClick = {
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
                },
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
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    onRepeat: (String, String) -> Unit,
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
                    TextButton(
                        onClick = { onRepeat(message.correctedSentence, message.speakLanguage) },
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Icon(Icons.Default.Replay, contentDescription = "Repeat", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Listen & Repeat")
                    }
                }
            }
        }
    }
}
