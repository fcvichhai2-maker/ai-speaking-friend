package com.aispeakingfriend.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aispeakingfriend.app.data.*

private val DocCardDark = Color(0xFF141923)
private val DocBorder = Color(0xFF283246)
private val DocTextPrimary = Color(0xFFF3F6FC)
private val DocTextMuted = Color(0xFF94A3B8)
private val DocBlue = Color(0xFF3B82F6)
private val DocCyan = Color(0xFF06B6D4)
private val DocEmerald = Color(0xFF10B981)
private val DocRed = Color(0xFFEF4444)

@Composable
fun UploadedDocsCard(
    docs: List<UploadedDocSummary>,
    isUploading: Boolean,
    onPickFile: () -> Unit,
    onPasteNote: (String, String) -> Unit,
    onOpenDoc: (String) -> Unit,
    onDeleteDoc: (String) -> Unit,
) {
    var showPasteBox by remember { mutableStateOf(false) }
    var pasteTitle by remember { mutableStateOf("") }
    var pasteText by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E222B)),
        border = BorderStroke(1.dp, DocCyan.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "📂 អាប់ឡូតឯកសារមេរៀនផ្ទាល់ខ្លួន (Word / Note)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DocTextPrimary,
            )
            Text(
                "អាប់ឡូត .txt, .md, ឬ .docx ដើម្បីអាន ស្ដាប់ជនជាតិដើម ត្រាប់និយាយតាម និងពិនិត្យដាក់ពិន្ទុកំហុសពាក្យ!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPickFile,
                    enabled = !isUploading,
                    colors = ButtonDefaults.buttonColors(containerColor = DocBlue),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(if (isUploading) "⏳ កំពុងអាប់ឡូត..." else "📂 ជ្រើសរើស File", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { showPasteBox = !showPasteBox },
                    border = BorderStroke(1.dp, DocBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text("📝 Paste អត្ថបទ", style = MaterialTheme.typography.labelMedium, color = DocTextPrimary)
                }
            }

            if (showPasteBox) {
                OutlinedTextField(
                    value = pasteTitle,
                    onValueChange = { pasteTitle = it },
                    placeholder = { Text("ចំណងជើងមេរៀន...", color = DocTextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                )
                OutlinedTextField(
                    value = pasteText,
                    onValueChange = { pasteText = it },
                    placeholder = { Text("Paste អត្ថបទអង់គ្លេសនៅទីនេះ...", color = DocTextMuted) },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                )
                Button(
                    onClick = {
                        if (pasteText.isNotBlank()) {
                            onPasteNote(pasteTitle.ifBlank { "My Lesson Note" }, pasteText)
                            pasteTitle = ""
                            pasteText = ""
                            showPasteBox = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DocEmerald, contentColor = Color.Black),
                ) {
                    Text("✅ រក្សាទុក & ចាប់ផ្ដើមហាត់", fontWeight = FontWeight.Bold)
                }
            }

            docs.forEach { d ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = DocCardDark),
                    border = BorderStroke(1.dp, DocBorder),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenDoc(d.id) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("📄 ${d.title}", fontWeight = FontWeight.Bold, color = DocTextPrimary, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${d.practicedCount}/${d.sentenceCount} ប្រយោគ • ពិន្ទុមធ្យម ${d.averageScore}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = DocCyan,
                            )
                        }
                        IconButton(onClick = { onDeleteDoc(d.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DocRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UploadedDocReaderView(
    doc: UploadedDocDetail,
    lastCheckBySentence: Map<Int, DocSentenceCheckResult>,
    activeCheckSentenceIndex: Int?,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onCheckSentence: (Int, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val practiced = doc.sentences.count { it.practiced }
    val avg = if (practiced > 0) doc.sentences.filter { it.practiced }.sumOf { it.bestScore } / practiced else 0

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DocCardDark),
                border = BorderStroke(1.dp, DocCyan),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(onClick = onBack, border = BorderStroke(1.dp, DocBorder)) {
                            Text("← ត្រឡប់ក្រោយ", color = DocTextPrimary, style = MaterialTheme.typography.labelMedium)
                        }
                        Text("🏆 ពិន្ទុមធ្យម $avg%", color = DocEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    }
                    Text("📄 ${doc.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DocTextPrimary)
                    Text("បានហាត់ $practiced / ${doc.sentences.size} ប្រយោគ", style = MaterialTheme.typography.labelSmall, color = DocTextMuted)
                }
            }
        }

        items(doc.sentences, key = { it.index }) { s ->
            val check = lastCheckBySentence[s.index]
            val isListeningThis = activeCheckSentenceIndex == s.index
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = DocCardDark),
                border = BorderStroke(1.dp, if (s.bestScore >= 75) DocEmerald else DocBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("ប្រយោគ #${s.index + 1}", style = MaterialTheme.typography.labelSmall, color = DocTextMuted, fontWeight = FontWeight.Bold)
                        Text(
                            if (s.practiced) "ពិន្ទុខ្ពស់បំផុត៖ ${s.bestScore}%" else "មិនទាន់ហាត់",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (s.bestScore >= 75) DocEmerald else DocCyan,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(s.text, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = DocTextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onSpeak(s.text) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, DocBorder),
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp), tint = DocCyan)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ស្ដាប់", style = MaterialTheme.typography.labelSmall, color = DocTextPrimary)
                        }
                        Button(
                            onClick = { onCheckSentence(s.index, s.text) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DocBlue),
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isListeningThis) "កំពុងស្ដាប់..." else "ត្រាប់និយាយ & ពិនិត្យ", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    if (check != null) {
                        Text(
                            "📊 ពិន្ទុ៖ ${check.score}% (${check.matchedCount}/${check.totalWords} ពាក្យត្រូវ) — ${check.feedbackKm}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (check.passed) Color(0xFF6EE7B7) else Color(0xFFFCA5A5),
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            items(check.wordComparison) { wc ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (wc.matched) Color(0xFF0E3A2B) else Color(0xFF451218),
                                    border = BorderStroke(1.dp, if (wc.matched) DocEmerald else DocRed),
                                ) {
                                    Text(
                                        "${if (wc.matched) "✓" else "✕"} ${wc.word}",
                                        color = if (wc.matched) Color(0xFF6EE7B7) else Color(0xFFFCA5A5),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
