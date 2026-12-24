package com.aispeakingfriend.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aispeakingfriend.app.data.*

private val VCardDark = Color(0xFF141923)
private val VCardElevated = Color(0xFF1B2230)
private val VBorderSubtle = Color(0xFF283246)
private val VTextPrimary = Color(0xFFF3F6FC)
private val VTextMuted = Color(0xFF94A3B8)
private val VAccentBlue = Color(0xFF3B82F6)
private val VAccentCyan = Color(0xFF06B6D4)
private val VAccentEmerald = Color(0xFF10B981)
private val VAccentAmber = Color(0xFFF59E0B)
private val VAccentRed = Color(0xFFEF4444)

@Composable
fun Vocab100Section(
    lessons: List<Vocab100LessonSummary>,
    activeLessonId: String,
    words: List<Vocab100Word>,
    isLoading: Boolean,
    lastFeedback: String?,
    onSelectLesson: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onShadowWord: (Vocab100Word) -> Unit,
    onMemorizeWord: (Vocab100Word) -> Unit,
    modifier: Modifier = Modifier,
) {
    var chunkIndex by remember(activeLessonId) { mutableStateOf(0) }
    var searchQuery by remember(activeLessonId) { mutableStateOf("") }
    var showFlashcards by remember { mutableStateOf(false) }

    val displayedWords = remember(words, chunkIndex, searchQuery) {
        if (searchQuery.isNotBlank()) {
            val q = searchQuery.trim().lowercase()
            words.filter {
                it.english.lowercase().contains(q) ||
                    it.khmer.lowercase().contains(q) ||
                    it.pronunciationHint.lowercase().contains(q)
            }
        } else {
            words.drop(chunkIndex * 20).take(20)
        }
    }

    if (showFlashcards && displayedWords.isNotEmpty()) {
        FlashcardsDialog(
            title = "🃏 ទន្ទេញពាក្យ (${displayedWords.size} ពាក្យ)",
            items = displayedWords.map { VocabItem(it.english, it.khmer, "${it.ipa} • ${it.pronunciationHint}") },
            onSpeak = onSpeak,
            onDismiss = { showFlashcards = false },
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(lessons, key = { it.id }) { l ->
                    FilterChip(
                        selected = l.id == activeLessonId,
                        onClick = { onSelectLesson(l.id) },
                        label = { Text("${l.icon} មេរៀន ${l.lessonNumber} (${l.learnedCount}/100)", fontWeight = FontWeight.SemiBold) },
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("🔍 ស្វែងរកក្នុង ១០០ ពាក្យ...", color = VTextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LazyRow(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((0..4).toList()) { c ->
                        FilterChip(
                            selected = c == chunkIndex && searchQuery.isBlank(),
                            onClick = {
                                searchQuery = ""
                                chunkIndex = c
                            },
                            label = { Text("${c * 20 + 1}-${c * 20 + 20}") },
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Button(
                    onClick = { showFlashcards = true },
                    colors = ButtonDefaults.buttonColors(containerColor = VAccentAmber, contentColor = Color.Black),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text("🃏 កាត", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (lastFeedback != null) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2F24)),
                    border = BorderStroke(1.dp, VAccentEmerald),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(lastFeedback, color = Color(0xFFA7F3D0), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                }
            }
        }

        if (isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VAccentBlue)
                }
            }
        } else {
            items(displayedWords, key = { it.id }) { w ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = VCardDark),
                    border = BorderStroke(1.dp, if (w.mastered) VAccentEmerald else VBorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "#${w.index}. ${w.english}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = VTextPrimary,
                            )
                            Text(
                                if (w.mastered) "🏆 ចាំច្បាស់" else if (w.box > 0) "Box ${w.box}/5" else "ថ្មី",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (w.mastered) VAccentEmerald else VAccentCyan,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text("${w.ipa} • 🗣️ ${w.pronunciationHint}", style = MaterialTheme.typography.labelMedium, color = VAccentAmber)
                        Text(w.khmer, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
                        Text("💬 ${w.exampleEn} — ${w.exampleKm}", style = MaterialTheme.typography.bodySmall, color = VTextMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onSpeak(w.english) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                border = BorderStroke(1.dp, VBorderSubtle),
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp), tint = VAccentCyan)
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("ស្ដាប់", style = MaterialTheme.typography.labelSmall, color = VTextPrimary)
                            }
                            Button(
                                onClick = { onShadowWord(w) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VAccentBlue),
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("ត្រាប់និយាយ", style = MaterialTheme.typography.labelSmall)
                            }
                            Button(
                                onClick = { onMemorizeWord(w) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = VAccentEmerald, contentColor = Color.Black),
                            ) {
                                Text("✓ ចាំហើយ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyReviewSection(
    queueResult: ReviewQueueResult?,
    isLoading: Boolean,
    onSpeak: (String) -> Unit,
    onRateWord: (ReviewQueueItem, String) -> Unit,
    onGoToVocab100: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val queue = queueResult?.queue.orEmpty()
    var flipped by remember(queue.firstOrNull()?.wordId) { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = VAccentBlue)
            }
            return
        }

        if (queue.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = VCardDark),
                border = BorderStroke(1.dp, VAccentEmerald),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("🏆 រំលឹកមេរៀនថ្ងៃនេះអស់ហើយ!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = VTextPrimary)
                    Text(
                        "ពាក្យបានរៀនសរុប៖ ${queueResult?.totalTracked ?: 0} • ចាំច្បាស់៖ ${queueResult?.masteredCount ?: 0}",
                        style = MaterialTheme.typography.bodySmall,
                        color = VTextMuted,
                    )
                    Button(onClick = onGoToVocab100, colors = ButtonDefaults.buttonColors(containerColor = VAccentBlue)) {
                        Text("🔥 ទៅរៀន ១០០ ពាក្យបន្ថែម", fontWeight = FontWeight.Bold)
                    }
                }
            }
            return
        }

        val item = queue.first()
        Text(
            "🧠 រំលឹកប្រចាំថ្ងៃ • នៅសល់ ${queue.size} ពាក្យ (🏆 ${queueResult?.masteredCount ?: 0} ចាំច្បាស់)",
            style = MaterialTheme.typography.labelLarge,
            color = VAccentCyan,
            fontWeight = FontWeight.Bold,
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = VCardElevated),
            border = BorderStroke(1.dp, VAccentBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clickable { flipped = !flipped },
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    if (!flipped) item.english else item.khmer,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = VTextPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    if (!flipped) "${item.ipa} • 🗣️ ${item.pronunciationHint}" else item.english,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VAccentAmber,
                    textAlign = TextAlign.Center,
                )
                if (flipped && item.exampleEn.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("💬 ${item.exampleEn}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF93C5FD), textAlign = TextAlign.Center)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (!flipped) "ចុចលើកាតដើម្បីមើលបកប្រែខ្មែរ" else "ជ្រើសរើសកម្រិតការចងចាំខាងក្រោម",
                    style = MaterialTheme.typography.labelSmall,
                    color = VTextMuted,
                )
            }
        }

        Button(
            onClick = { onSpeak(item.english) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = VCardDark, contentColor = VTextPrimary),
            border = BorderStroke(1.dp, VBorderSubtle),
        ) {
            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = VAccentCyan)
            Spacer(modifier = Modifier.width(6.dp))
            Text("🔊 ស្ដាប់សំឡេងជនជាតិដើម", fontWeight = FontWeight.SemiBold)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onRateWord(item, "again") },
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, VAccentRed),
            ) {
                Text("😅 ភ្លេច", color = Color(0xFFFCA5A5), fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onRateWord(item, "good") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = VAccentBlue),
            ) {
                Text("👍 ចាំបាន", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onRateWord(item, "easy") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = VAccentEmerald, contentColor = Color.Black),
            ) {
                Text("🔥 ច្បាស់", fontWeight = FontWeight.Bold)
            }
        }
    }
}
