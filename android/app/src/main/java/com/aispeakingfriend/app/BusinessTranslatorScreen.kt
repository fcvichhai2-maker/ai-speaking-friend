package com.aispeakingfriend.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aispeakingfriend.app.data.BusinessQuickTemplate
import com.aispeakingfriend.app.data.BusinessTranslationResult

private val BizCardDark = Color(0xFF141923)
private val BizBorder = Color(0xFF283246)
private val BizTextPrimary = Color(0xFFF3F6FC)
private val BizTextMuted = Color(0xFF94A3B8)
private val BizBlue = Color(0xFF3B82F6)
private val BizEmerald = Color(0xFF10B981)
private val BizAmber = Color(0xFFF59E0B)
private val BizCyan = Color(0xFF06B6D4)

@Composable
fun BusinessTranslatorTab(
    inputText: String,
    platform: String,
    tone: String,
    templates: List<BusinessQuickTemplate>,
    result: BusinessTranslationResult?,
    isLoading: Boolean,
    onInputChange: (String) -> Unit,
    onPlatformChange: (String) -> Unit,
    onToneChange: (String) -> Unit,
    onTranslate: () -> Unit,
    onSpeakInput: () -> Unit,
    onSpeakText: (String, String) -> Unit,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current

    fun copyToClipboard(text: String, label: String) {
        if (text.isBlank()) return
        clipboard.setText(AnnotatedString(text))
        onCopied("📋 បាន Copy $label! អាច Paste ក្នុង WeChat / Telegram បានភ្លាម!")
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF112328)),
                border = BorderStroke(1.dp, BizEmerald.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "💼 បកប្រែអាជីព & ចរចាពាណិជ្ជកម្ម (KH ↔ EN ↔ 中文)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BizTextPrimary,
                    )
                    Text(
                        "វាយ ឬ Paste ខ្មែរ/អង់គ្លេស/ចិន — AI នឹងសម្រួលពាក្យខ្មែរ និងបកប្រែជា English + ចិន បែបមនុស្សពិតចរចាគ្នាក្នុង WeChat / Telegram!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = platform == "wechat",
                            onClick = { onPlatformChange("wechat") },
                            label = { Text("💚 WeChat", fontWeight = FontWeight.Bold) },
                        )
                        FilterChip(
                            selected = platform == "telegram",
                            onClick = { onPlatformChange("telegram") },
                            label = { Text("✈️ Telegram", fontWeight = FontWeight.Bold) },
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val tones = listOf(
                            "wechat_chat" to "💬 ចរចាធម្មជាតិ",
                            "negotiation" to "🔥 ចរចាតម្លៃ / តថ្លៃ",
                            "formal" to "🤝 ផ្លូវការ VIP",
                        )
                        items(tones) { (code, label) ->
                            FilterChip(
                                selected = tone == code,
                                onClick = { onToneChange(code) },
                                label = { Text(label) },
                            )
                        }
                    }
                    if (templates.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(templates, key = { it.id }) { tpl ->
                                AssistChip(
                                    onClick = { onInputChange(tpl.sampleKm) },
                                    label = { Text(tpl.labelKm, style = MaterialTheme.typography.labelSmall) },
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = onInputChange,
                        placeholder = {
                            Text(
                                "វាយ ឬ Paste ខ្មែរ / English / 中文 នៅទីនេះ...",
                                color = BizTextMuted,
                            )
                        },
                        minLines = 2,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onTranslate,
                            enabled = inputText.isNotBlank() && !isLoading,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = BizEmerald, contentColor = Color.Black),
                        ) {
                            Text(
                                if (isLoading) "⏳ កំពុងបកប្រែ..." else "✨ សម្រួល & បកប្រែ (EN+ចិន)",
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        OutlinedButton(
                            onClick = onSpeakInput,
                            border = BorderStroke(1.dp, BizBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Speak Khmer", tint = BizCyan)
                        }
                    }
                }
            }
        }

        if (isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BizEmerald)
                }
            }
        }

        if (result != null) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF231D10)),
                    border = BorderStroke(1.dp, BizAmber),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("🇰🇭 សម្រួលពាក្យខ្មែរ (Polished Khmer)", fontWeight = FontWeight.Bold, color = BizAmber)
                            IconButton(onClick = { copyToClipboard(result.polishedKhmer, "ភាសាខ្មែរ") }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = BizAmber, modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(result.polishedKhmer, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = BizTextPrimary)
                        if (result.khmerAdvice.isNotBlank()) {
                            Text("💡 ណែនាំ៖ ${result.khmerAdvice}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFCD34D))
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = BizCardDark),
                    border = BorderStroke(1.dp, BizBlue),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("🇬🇧 Business English", fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
                            Row {
                                IconButton(onClick = { onSpeakText(result.businessEnglish, "en-US") }) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Speak EN", tint = BizCyan, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { copyToClipboard(result.businessEnglish, "Business English") }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy EN", tint = BizBlue, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Text(result.businessEnglish, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = BizTextPrimary)
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = BizCardDark),
                    border = BorderStroke(1.dp, BizEmerald),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("🇨🇳 商务中文 (WeChat/TG)", fontWeight = FontWeight.Bold, color = Color(0xFF6EE7B7))
                            Row {
                                IconButton(onClick = { onSpeakText(result.businessChinese, "zh-CN") }) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Speak ZH", tint = BizCyan, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { copyToClipboard(result.businessChinese, "商务中文") }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy ZH", tint = BizEmerald, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Text(result.businessChinese, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color(0xFFD1FAE5))
                        if (result.chinesePinyin.isNotBlank()) {
                            Text("🗣️ Pinyin: ${result.chinesePinyin}", style = MaterialTheme.typography.bodySmall, color = BizAmber)
                        }
                    }
                }
            }

            if (result.quickReplies.isNotEmpty()) {
                item {
                    Text("💡 ពាក្យតបណែនាំរហ័ស", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BizTextPrimary)
                }
                items(result.quickReplies) { qr ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = BizCardDark),
                        border = BorderStroke(1.dp, BizBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(qr.labelKm, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD), style = MaterialTheme.typography.labelLarge)
                            Text("🇬🇧 ${qr.english}", style = MaterialTheme.typography.bodySmall, color = BizTextPrimary)
                            Text("🇨🇳 ${qr.chinese}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6EE7B7))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { copyToClipboard(qr.english, "EN Reply") },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                ) { Text("📋 Copy EN", style = MaterialTheme.typography.labelSmall, color = BizTextPrimary) }
                                OutlinedButton(
                                    onClick = { copyToClipboard(qr.chinese, "ZH Reply") },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                ) { Text("📋 Copy 中文", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6EE7B7)) }
                            }
                        }
                    }
                }
            }
        }
    }
}
