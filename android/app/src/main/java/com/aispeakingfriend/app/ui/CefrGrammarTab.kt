package com.aispeakingfriend.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aispeakingfriend.app.data.CefrGrammarResult
import com.aispeakingfriend.app.data.LearnerProfile
import com.aispeakingfriend.app.data.PlacementEvaluation
import com.aispeakingfriend.app.data.PlacementQuestion

private val GCardDark = Color(0xFF141923)
private val GCardElevated = Color(0xFF1B2230)
private val GBorder = Color(0xFF283246)
private val GTextPrimary = Color(0xFFF3F6FC)
private val GTextMuted = Color(0xFF94A3B8)
private val GBlue = Color(0xFF3B82F6)
private val GCyan = Color(0xFF06B6D4)
private val GEmerald = Color(0xFF10B981)
private val GAmber = Color(0xFFF59E0B)
private val GGold = Color(0xFFFACC15)
private val GPurple = Color(0xFF8B5CF6)
private val GRed = Color(0xFFEF4444)

@Composable
fun CefrGrammarTabContent(
    profile: LearnerProfile,
    grammarResult: CefrGrammarResult?,
    isLoading: Boolean,
    placementQuestions: List<PlacementQuestion>,
    placementEval: PlacementEvaluation?,
    onSelectLevel: (String) -> Unit,
    onStartPlacementTest: () -> Unit,
    onSubmitPlacementTest: (List<Int>) -> Unit,
    onCompleteGrammar: (String) -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPlacementQuiz by remember { mutableStateOf(false) }
    var placementIndex by remember { mutableStateOf(0) }
    var placementAnswers by remember { mutableStateOf<List<Int>>(emptyList()) }
    var selectedGrammarAnswers by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    val dailyProgress = if (profile.dailyGoalTurns > 0) {
        (profile.todayTurns.toFloat() / profile.dailyGoalTurns.toFloat()).coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 1. Daily Study Plan Progress Bar (Busuu Style)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = GCardDark),
                border = BorderStroke(1.dp, GCyan.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "📅 គោលដៅរៀនថ្ងៃនេះ (Study Plan)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = GCyan,
                        )
                        Text(
                            "🎓 CEFR ${profile.cefrLevel}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = GGold,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { dailyProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = GEmerald,
                        trackColor = GCardElevated,
                    )
                    Text(
                        "${profile.todayTurns} / ${profile.dailyGoalTurns} លំហាត់ថ្ងៃនេះ • វេយ្យាករណ៍ចប់៖ ${profile.completedGrammarIds.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GTextMuted,
                    )
                }
            }
        }

        // 2. Placement Test Card (A1 -> B2)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1736)),
                border = BorderStroke(1.dp, GPurple),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.School, contentDescription = null, tint = GGold)
                        Text(
                            "តេស្តវាស់កម្រិតអន្តរជាតិ CEFR (5 សំណួរ)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = GTextPrimary,
                        )
                    }

                    if (!showPlacementQuiz) {
                        if (placementEval != null) {
                            Text(
                                "លទ្ធផល៖ ${placementEval.cefrTitleKm} (${placementEval.score}/${placementEval.total})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = GEmerald,
                            )
                            Text(placementEval.feedbackKm, style = MaterialTheme.typography.bodySmall, color = GTextPrimary)
                        } else {
                            Text(
                                "វាស់កម្រិតពិតរបស់បង (A1, A2, B1, B2) ដើម្បីឱ្យ AI និងមេរៀនវេយ្យាករណ៍បង្រៀនត្រូវតាមកម្រិតបង!",
                                style = MaterialTheme.typography.bodySmall,
                                color = GTextMuted,
                            )
                        }
                        Button(
                            onClick = {
                                placementIndex = 0
                                placementAnswers = emptyList()
                                showPlacementQuiz = true
                                onStartPlacementTest()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GPurple, contentColor = Color.White),
                        ) {
                            Text(if (placementEval == null) "🎯 ចាប់ផ្ដើមតេស្តវាស់កម្រិត" else "🔄 តេស្តវាស់កម្រិតម្ដងទៀត", fontWeight = FontWeight.Bold)
                        }
                    } else if (placementQuestions.isNotEmpty() && placementIndex < placementQuestions.size) {
                        val q = placementQuestions[placementIndex]
                        Text(
                            "សំណួរទី ${placementIndex + 1} / ${placementQuestions.size} (${q.level})",
                            style = MaterialTheme.typography.labelMedium,
                            color = GGold,
                        )
                        Text(q.promptEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GTextPrimary)
                        Text(q.hintKm, style = MaterialTheme.typography.bodySmall, color = GCyan)
                        q.options.forEachIndexed { idx, opt ->
                            Button(
                                onClick = {
                                    val updated = placementAnswers + idx
                                    placementAnswers = updated
                                    if (placementIndex + 1 < placementQuestions.size) {
                                        placementIndex += 1
                                    } else {
                                        showPlacementQuiz = false
                                        onSubmitPlacementTest(updated)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GCardDark, contentColor = GTextPrimary),
                                border = BorderStroke(1.dp, GBorder),
                            ) {
                                Text(opt, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        CircularProgressIndicator(color = GPurple, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        // 3. CEFR Level Selector (A1, A2, B1, B2)
        item {
            val levels = grammarResult?.levels ?: listOf("A1", "A2", "B1", "B2")
            val activeLevel = grammarResult?.currentLevel ?: profile.cefrLevel
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(levels, key = { it }) { lvl ->
                    val sel = lvl == activeLevel
                    Button(
                        onClick = { onSelectLevel(lvl) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sel) GAmber else GCardDark,
                            contentColor = if (sel) Color.Black else GTextMuted,
                        ),
                        border = BorderStroke(1.dp, if (sel) GAmber else GBorder),
                    ) {
                        Text("កម្រិត $lvl", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4. CEFR Grammar Lesson Cards
        if (isLoading && grammarResult == null) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GAmber)
                }
            }
        } else if (grammarResult != null) {
            items(grammarResult.lessons, key = { it.id }) { lesson ->
                val isCompleted = profile.completedGrammarIds.contains(lesson.id)
                val picked = selectedGrammarAnswers[lesson.id]

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = GCardDark),
                    border = BorderStroke(1.dp, if (isCompleted) GEmerald else GBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${lesson.cefrLevel} • ${lesson.titleEn}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GGold,
                                )
                                Text(lesson.titleKm, style = MaterialTheme.typography.bodyMedium, color = GTextPrimary)
                            }
                            if (isCompleted) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Done", tint = GEmerald)
                            }
                        }

                        // Formula Box
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = GCardElevated),
                            border = BorderStroke(1.dp, GBlue.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                "📐 រូបមន្ត៖ ${lesson.formula}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = GCyan,
                                modifier = Modifier.padding(10.dp),
                            )
                        }

                        Text(lesson.explanationKm, style = MaterialTheme.typography.bodySmall, color = GTextPrimary)

                        // Examples with Audio
                        lesson.examples.forEach { ex ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("• ${ex.en}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = GTextPrimary)
                                    Text("  ${ex.km}", style = MaterialTheme.typography.bodySmall, color = GTextMuted)
                                }
                                IconButton(onClick = { onSpeak(ex.en) }) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Listen", tint = GCyan)
                                }
                            }
                        }

                        HorizontalDivider(color = GBorder)

                        // Instant Grammar Quiz
                        Text(
                            "✍️ លំហាត់ភ្លាមៗ៖ ${lesson.quizQuestionEn}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = GTextPrimary,
                        )
                        Text(lesson.quizHintKm, style = MaterialTheme.typography.bodySmall, color = GAmber)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            lesson.quizOptions.forEach { opt ->
                                val isPicked = picked == opt
                                val isCorrect = opt == lesson.correctOption
                                val bg = when {
                                    picked == null -> GCardElevated
                                    isCorrect -> Color(0xFF065F46)
                                    isPicked -> Color(0xFF7F1D1D)
                                    else -> GCardElevated
                                }
                                Button(
                                    onClick = {
                                        selectedGrammarAnswers = selectedGrammarAnswers + (lesson.id to opt)
                                        if (isCorrect) {
                                            onCompleteGrammar(lesson.id)
                                            onSpeak(lesson.speakingChallengeEn)
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = GTextPrimary),
                                    border = BorderStroke(1.dp, if (picked != null && isCorrect) GEmerald else GBorder),
                                ) {
                                    Text(opt, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                        if (picked != null) {
                            val right = picked == lesson.correctOption
                            Text(
                                text = if (right) "✅ ត្រឹមត្រូវ! (+15 XP) ឃ្លាហាត់និយាយ៖ \"${lesson.speakingChallengeEn}\""
                                else "❌ សាកម្ដងទៀត! ចម្លើយត្រឹមត្រូវគឺ '${lesson.correctOption}'",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (right) GEmerald else GRed,
                            )
                        }
                    }
                }
            }
        }

        // 5. Smart Mistake Review (Busuu Weak Points)
        if (profile.topMistakes.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2B1717)),
                    border = BorderStroke(1.dp, GRed.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "🧠 ចំណុចគួររំលឹកឡើងវិញ (Smart Review)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFCA5A5),
                        )
                        profile.topMistakes.forEach { (pattern, count) ->
                            Text(
                                "• $pattern (ធ្លាប់ខុស $count ដង)",
                                style = MaterialTheme.typography.bodySmall,
                                color = GTextPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}
