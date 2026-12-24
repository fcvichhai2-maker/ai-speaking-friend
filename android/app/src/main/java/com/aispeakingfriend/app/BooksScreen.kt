package com.aispeakingfriend.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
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

private val BookCardDark = Color(0xFF141923)
private val BookCardElevated = Color(0xFF1B2230)
private val BookBorderSubtle = Color(0xFF283246)
private val BookTextPrimary = Color(0xFFF3F6FC)
private val BookTextMuted = Color(0xFF94A3B8)
private val BookAccentBlue = Color(0xFF3B82F6)
private val BookAccentCyan = Color(0xFF06B6D4)
private val BookAccentEmerald = Color(0xFF10B981)
private val BookAccentPurple = Color(0xFF8B5CF6)
private val BookAccentAmber = Color(0xFFF59E0B)

@Composable
fun BooksTabContent(
    profile: LearnerProfile,
    books: List<LessonBookSummary>,
    selectedBook: LessonBookDetail?,
    bookPhrasesPage: BookPhrasesPageResult?,
    selectedLevel: String,
    searchQuery: String,
    isLoading: Boolean,
    activePracticeLineIndex: Int?,
    lastLineFeedback: String?,
    onLevelChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenBook: (String) -> Unit,
    onCloseBook: () -> Unit,
    onLoadBookPhrases: (String, Int, String, Boolean) -> Unit,
    onSpeakText: (String) -> Unit,
    onPracticeLine: (Int, DialogueLine) -> Unit,
    onPracticePhrase: (BookPhraseItem) -> Unit,
    onSaveWord: (String, String, String) -> Unit,
    onCompleteBook: (String) -> Unit,
    onStartMission: (RoleplayMission) -> Unit,
    uploadedDocs: List<UploadedDocSummary> = emptyList(),
    isUploadingDoc: Boolean = false,
    onPickUploadFile: () -> Unit = {},
    onPasteNote: (String, String) -> Unit = { _, _ -> },
    onOpenUploadedDoc: (String) -> Unit = {},
    onDeleteUploadedDoc: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showFlashcards by remember { mutableStateOf(false) }
    var phraseSearch by remember(selectedBook?.id) { mutableStateOf("") }

    if (showFlashcards && selectedBook != null) {
        FlashcardsDialog(
            title = "🃏 ${selectedBook.titleKm}",
            items = selectedBook.keyVocabulary,
            onSpeak = onSpeakText,
            onDismiss = { showFlashcards = false },
        )
    }

    if (selectedBook != null) {
        // BOOK READER VIEW
        LazyColumn(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BookCardDark),
                    border = BorderStroke(1.dp, BookBorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = onCloseBook,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                border = BorderStroke(1.dp, BookBorderSubtle),
                            ) {
                                Text("← បញ្ជីសៀវភៅ", color = BookTextPrimary, style = MaterialTheme.typography.labelMedium)
                            }
                            Text(
                                "${selectedBook.level} • ${selectedBook.categoryKm}",
                                color = BookAccentCyan,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            "${selectedBook.icon} ${selectedBook.titleEn}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BookTextPrimary,
                        )
                        Text(
                            selectedBook.titleKm,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { showFlashcards = true },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = BookAccentAmber, contentColor = Color.Black),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            ) {
                                Text("🃏 Flashcards", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            if (selectedBook.linkedMission != null) {
                                Button(
                                    onClick = { onStartMission(selectedBook.linkedMission) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = BookAccentPurple, contentColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                ) {
                                    Text("🎭 Roleplay AI", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Button(
                            onClick = { onCompleteBook(selectedBook.id) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedBook.completed) BookCardElevated else BookAccentEmerald,
                                contentColor = if (selectedBook.completed) BookAccentEmerald else Color.Black,
                            ),
                        ) {
                            Text(
                                if (selectedBook.completed) "✓ បានបញ្ចប់មេរៀននេះហើយ" else "✅ បញ្ចប់មេរៀន (+50 XP)",
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            if (lastLineFeedback != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2F24)),
                        border = BorderStroke(1.dp, BookAccentEmerald),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            lastLineFeedback,
                            color = Color(0xFFA7F3D0),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }

            item {
                Text(
                    "💬 អត្ថបទសន្ទនា (ចុច 🎤 ដើម្បីហាត់និយាយតាម)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BookTextPrimary,
                )
            }

            itemsIndexed(selectedBook.dialogue) { idx, line ->
                val isPracticed = selectedBook.practicedLines.contains(idx)
                val isActive = activePracticeLineIndex == idx
                val borderColor = when {
                    isActive -> BookAccentAmber
                    isPracticed -> BookAccentEmerald
                    line.speaker == "A" -> BookAccentCyan
                    else -> BookAccentPurple
                }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (line.speaker == "A") BookCardDark else Color(0xFF1A1D31),
                    ),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "${line.speakerName} (${line.speaker})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (line.speaker == "A") BookAccentCyan else Color(0xFFC4B5FD),
                            )
                            if (isPracticed) {
                                Text("✅ បានហាត់", style = MaterialTheme.typography.labelSmall, color = BookAccentEmerald)
                            }
                        }
                        Text(line.english, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = BookTextPrimary)
                        Text(line.khmer, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
                        Text("🗣️ ${line.pronunciationHint}", style = MaterialTheme.typography.bodySmall, color = BookAccentAmber)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onSpeakText(line.english) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                border = BorderStroke(1.dp, BookBorderSubtle),
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp), tint = BookAccentCyan)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ស្ដាប់", style = MaterialTheme.typography.labelSmall, color = BookTextPrimary)
                            }
                            Button(
                                onClick = { onPracticeLine(idx, line) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BookAccentBlue),
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isActive) "កំពុងស្ដាប់..." else "ហាត់និយាយ", style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(
                                onClick = { onSaveWord(line.english, line.khmer, line.pronunciationHint) },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = "Save", tint = BookAccentAmber)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "📖 ពាក្យគន្លឹះ (Key Vocabulary)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BookTextPrimary,
                )
            }

            items(selectedBook.keyVocabulary) { v ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BookCardDark),
                    border = BorderStroke(1.dp, BookBorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(v.english, fontWeight = FontWeight.Bold, color = BookTextPrimary)
                            Text(v.khmer, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                            Text("🗣️ ${v.pronunciationHint}", style = MaterialTheme.typography.labelSmall, color = BookAccentAmber)
                        }
                        Row {
                            IconButton(onClick = { onSpeakText(v.english) }) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Listen", tint = BookAccentCyan)
                            }
                            IconButton(onClick = { onSaveWord(v.english, v.khmer, v.pronunciationHint) }) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = "Save", tint = BookAccentAmber)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF231D10)),
                    border = BorderStroke(1.dp, BookAccentAmber),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("💡 គន្លឹះវេយ្យាករណ៍ (Grammar Tip)", fontWeight = FontWeight.Bold, color = BookAccentAmber)
                        Text(selectedBook.grammarTip.titleKm, fontWeight = FontWeight.Bold, color = BookTextPrimary)
                        Text(selectedBook.grammarTip.explanationKm, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
                        selectedBook.grammarTip.examples.forEach { ex ->
                            Text("• $ex", style = MaterialTheme.typography.bodySmall, color = Color(0xFF93C5FD))
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "🔥 ឃ្លាអនុវត្តរាប់ពាន់ (${selectedBook.phraseBankCount} ឃ្លា)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BookAccentAmber,
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phraseSearch,
                        onValueChange = { q ->
                            phraseSearch = q
                            onLoadBookPhrases(selectedBook.id, 1, q, false)
                        },
                        placeholder = { Text("🔍 ស្វែងរកក្នុង ${selectedBook.phraseBankCount} ឃ្លា...", color = BookTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { onLoadBookPhrases(selectedBook.id, 1, phraseSearch, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = BookAccentBlue),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text("🎲 ប្ដូរ 20 ឃ្លាថ្មី", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val p = (bookPhrasesPage?.page ?: 1) - 1
                                if (p >= 1) onLoadBookPhrases(selectedBook.id, p, phraseSearch, false)
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        ) { Text("◀", color = BookTextPrimary) }
                        Text(
                            "${bookPhrasesPage?.page ?: 1}/${bookPhrasesPage?.totalPages ?: 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BookTextMuted,
                        )
                        OutlinedButton(
                            onClick = {
                                val p = (bookPhrasesPage?.page ?: 1) + 1
                                if (p <= (bookPhrasesPage?.totalPages ?: 1)) {
                                    onLoadBookPhrases(selectedBook.id, p, phraseSearch, false)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        ) { Text("▶", color = BookTextPrimary) }
                    }
                }
            }

            items(bookPhrasesPage?.phrases.orEmpty(), key = { it.id }) { p ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BookCardDark),
                    border = BorderStroke(1.dp, BookBorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("#${p.index}. ${p.english}", fontWeight = FontWeight.Bold, color = BookTextPrimary)
                        Text(p.khmer, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                        Text("🗣️ ${p.pronunciationHint}", style = MaterialTheme.typography.labelSmall, color = BookAccentAmber)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onSpeakText(p.english) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                border = BorderStroke(1.dp, BookBorderSubtle),
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp), tint = BookAccentCyan)
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("ស្ដាប់", style = MaterialTheme.typography.labelSmall, color = BookTextPrimary)
                            }
                            Button(
                                onClick = { onPracticePhrase(p) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BookAccentBlue),
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("ត្រាប់និយាយ", style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(
                                onClick = { onSaveWord(p.english, p.khmer, p.pronunciationHint) },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = "Save", tint = BookAccentAmber)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
        return
    }

    // BOOKS LIST VIEW
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161F33)),
                border = BorderStroke(1.dp, BookAccentBlue.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("🎯 គោលដៅប្រចាំថ្ងៃ", fontWeight = FontWeight.Bold, color = BookTextPrimary)
                        Text(
                            "⚡ ${profile.xp} XP • 📚 ${profile.completedBooksCount}/12",
                            style = MaterialTheme.typography.labelMedium,
                            color = BookAccentAmber,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    val progress = if (profile.dailyGoalTurns > 0) {
                        (profile.todayTurns.toFloat() / profile.dailyGoalTurns.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = BookAccentEmerald,
                        trackColor = BookCardElevated,
                    )
                    Text(
                        "ថ្ងៃនេះបានហាត់៖ ${profile.todayTurns} / ${profile.dailyGoalTurns} វគ្គ",
                        style = MaterialTheme.typography.labelSmall,
                        color = BookTextMuted,
                    )
                }
            }
        }

        item {
            UploadedDocsCard(
                docs = uploadedDocs,
                isUploading = isUploadingDoc,
                onPickFile = onPickUploadFile,
                onPasteNote = onPasteNote,
                onOpenDoc = onOpenUploadedDoc,
                onDeleteDoc = onDeleteUploadedDoc,
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("🔍 ស្វែងរកសៀវភៅ (Coffee, Hotel, Interview...)", color = BookTextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            )
        }

        item {
            val levels = listOf("ALL" to "ទាំងអស់", "A1" to "A1 ដំបូង", "A2" to "A2 មូលដ្ឋាន", "B1" to "B1 មធ្យម", "B2" to "B2 ខ្ពស់")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(levels) { (code, label) ->
                    FilterChip(
                        selected = selectedLevel == code,
                        onClick = { onLevelChange(code) },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                    )
                }
            }
        }

        if (isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BookAccentBlue)
                }
            }
        } else {
            items(books, key = { it.id }) { book ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BookCardDark),
                    border = BorderStroke(1.dp, if (book.completed) BookAccentEmerald else BookBorderSubtle),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenBook(book.id) },
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${book.icon} ${book.bookNumber}. ${book.titleEn}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = BookTextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                if (book.completed) "${book.level} ✓" else book.level,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (book.completed) BookAccentEmerald else BookAccentCyan,
                            )
                        }
                        Text(book.titleKm, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
                        Text(book.subtitleKm, style = MaterialTheme.typography.bodySmall, color = BookTextMuted)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "🔥 ${book.phraseBankCount} ឃ្លាអនុវត្ត • 💬 ${book.dialogueCount} សន្ទនា",
                                style = MaterialTheme.typography.labelSmall,
                                color = BookAccentCyan,
                            )
                            Text(
                                "⏱ ${book.estimatedMinutes} នាទី",
                                style = MaterialTheme.typography.labelSmall,
                                color = BookAccentAmber,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FlashcardsDialog(
    title: String,
    items: List<VocabItem>,
    onSpeak: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    if (items.isEmpty()) return
    var index by remember { mutableStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    val current = items[index]

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BookCardDark,
        title = { Text(title, color = BookTextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BookCardElevated),
                    border = BorderStroke(1.dp, BookAccentBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clickable { flipped = !flipped },
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            if (!flipped) current.english else current.khmer,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BookTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            if (!flipped) "🗣️ ${current.pronunciationHint}" else current.english,
                            style = MaterialTheme.typography.bodySmall,
                            color = BookAccentAmber,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "ចុចលើកាតដើម្បីត្រឡប់",
                            style = MaterialTheme.typography.labelSmall,
                            color = BookTextMuted,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(onClick = {
                        index = (index - 1 + items.size) % items.size
                        flipped = false
                    }) { Text("◀") }
                    Button(onClick = { onSpeak(current.english) }) { Text("🔊 ស្ដាប់") }
                    Text("${index + 1}/${items.size}", color = BookTextMuted, style = MaterialTheme.typography.labelMedium)
                    OutlinedButton(onClick = {
                        index = (index + 1) % items.size
                        flipped = false
                    }) { Text("▶") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("បិទ", color = BookAccentCyan) }
        },
    )
}
