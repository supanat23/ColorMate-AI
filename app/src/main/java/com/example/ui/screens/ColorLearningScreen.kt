package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.color.OfficialSymbolAssetStatus
import com.example.data.LearningContentCatalog
import com.example.data.UserPreferences
import com.example.model.ColorAddMapping
import com.example.ui.components.ColorAddGraphicSymbol
import com.example.ui.components.ColorAddSymbolSection
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.LocalAdaptiveColors

@Composable
fun ColorLearningScreen(
    preferences: UserPreferences,
    resolveAssetStatus: (ColorAddMapping) -> OfficialSymbolAssetStatus,
    onToggleLessonCompleted: (String) -> Unit,
    onRecordMatchingScore: (Int) -> Unit,
    onRecordQuizResult: (Int) -> Unit,
    onSpeakText: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "บทเรียน" to Icons.Rounded.MenuBook,
        "เกมจับคู่" to Icons.Rounded.Extension,
        "แบบทดสอบ" to Icons.Rounded.Quiz
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScreenTopBar(
            titleTh = "เรียนรู้สีและ ColorADD",
            subtitleEn = "Step-by-Step Color Learning",
            onBack = onBack
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.widthIn(max = 640.dp)
        ) {
            tabs.forEachIndexed { index, (label, icon) ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(label, style = MaterialTheme.typography.labelLarge)
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("learning_tab_$index")
                )
            }
        }

        Box(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            when (selectedTab) {
                0 -> LessonsTab(
                    preferences = preferences,
                    resolveAssetStatus = resolveAssetStatus,
                    onToggleLessonCompleted = onToggleLessonCompleted,
                    onStartQuiz = { selectedTab = 2 },
                    onSpeakText = onSpeakText
                )
                1 -> MatchingGameTab(
                    bestScore = preferences.bestMatchingScore,
                    onRecordScore = onRecordMatchingScore,
                    onSpeakText = onSpeakText
                )
                2 -> QuizTab(
                    bestScore = preferences.bestQuizScore,
                    attempts = preferences.quizAttempts,
                    voiceEnabled = preferences.voiceEnabled,
                    resolveAssetStatus = resolveAssetStatus,
                    onRecordQuizResult = onRecordQuizResult,
                    onSpeakText = onSpeakText
                )
            }
        }
    }
}

@Composable
private fun LessonsTab(
    preferences: UserPreferences,
    resolveAssetStatus: (ColorAddMapping) -> OfficialSymbolAssetStatus,
    onToggleLessonCompleted: (String) -> Unit,
    onStartQuiz: () -> Unit,
    onSpeakText: (String) -> Unit
) {
    val lessons = LearningContentCatalog.lessons
    val completed = preferences.completedLessons
    val progress = if (lessons.isEmpty()) 0f else completed.size.toFloat() / lessons.size.toFloat()
    var expandedLessonId by remember { mutableStateOf(lessons.first().id) }
    val adaptiveColors = LocalAdaptiveColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Progress Card
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ความก้าวหน้าการเรียนรู้",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "${completed.size} / ${lessons.size} บท",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                )
                OutlinedButton(
                    onClick = onStartQuiz,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp)
                        .testTag("lessons_start_quiz_shortcut")
                ) {
                    Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("เริ่มทำแบบทดสอบสัญลักษณ์ ColorADD")
                }
            }
        }

        lessons.forEach { lesson ->
            val isDone = lesson.id in completed
            val isExpanded = expandedLessonId == lesson.id

            Card(
                onClick = {
                    expandedLessonId = if (isExpanded) "" else lesson.id
                },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = if (isDone) 1.5.dp else 1.dp,
                    color = if (isDone) adaptiveColors.success else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.testTag("lesson_card_${lesson.id}")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isDone) adaptiveColors.successContainer else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (isDone) "${lesson.levelLabelTh} • เรียนจบแล้ว" else lesson.levelLabelTh,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isDone) adaptiveColors.onSuccessContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "เรียนจบแล้ว",
                                tint = adaptiveColors.success
                            )
                        }
                    }

                    Text(
                        text = lesson.titleTh,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = lesson.summaryTh,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (isExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            lesson.examples.forEach { ex ->
                                val parsedColor = Color(android.graphics.Color.parseColor(ex.previewHex))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(parsedColor)
                                                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = "${ex.colorNameTh} (${ex.colorNameEn})",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                ColorAddGraphicSymbol(
                                                    colorKey = ex.mapping.colorKey,
                                                    contentDescription = "สัญลักษณ์ ColorADD ${ex.colorNameTh}",
                                                    size = 30.dp
                                                )
                                            }
                                            Text(
                                                text = "ColorADD: ${ex.mapping.formulaExpression}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = ex.mapping.descriptionTh,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            ColorAddSymbolSection(
                                mapping = lesson.examples.first().mapping,
                                assetStatus = resolveAssetStatus(lesson.examples.first().mapping),
                                compact = true
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onSpeakText("${lesson.titleTh} ${lesson.summaryTh}") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ฟังบทเรียน")
                                }
                                Button(
                                    onClick = { onToggleLessonCompleted(lesson.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isDone) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                                        contentColor = if (isDone) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("toggle_lesson_${lesson.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Rounded.Undo else Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isDone) "ยกเลิกจบ" else "เรียนจบแล้ว")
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
private fun MatchingGameTab(
    bestScore: Int,
    onRecordScore: (Int) -> Unit,
    onSpeakText: (String) -> Unit
) {
    val allPairs = remember { LearningContentCatalog.matchingPairs }
    var shuffledFormulas by remember { mutableStateOf(allPairs.shuffled()) }
    var selectedColorId by remember { mutableStateOf<String?>(null) }
    var selectedFormulaId by remember { mutableStateOf<String?>(null) }
    val matchedIds = remember { mutableStateListOf<String>() }
    var mistakes by remember { mutableIntStateOf(0) }
    var feedbackTh by remember { mutableStateOf("เลือกสีด้านบน 1 รายการ แล้วจับคู่กับสูตร ColorADD ด้านล่าง") }
    val adaptiveColors = LocalAdaptiveColors.current

    fun tryMatch(colorId: String?, formulaId: String?) {
        if (colorId == null || formulaId == null) return
        if (colorId == formulaId) {
            if (colorId !in matchedIds) {
                matchedIds.add(colorId)
            }
            val item = allPairs.first { it.id == colorId }
            feedbackTh = "ถูกต้อง! ${item.colorNameTh} ใช้สูตร ${item.formulaLabelTh}"
            onSpeakText(feedbackTh)
            selectedColorId = null
            selectedFormulaId = null
            if (matchedIds.size == allPairs.size) {
                val finalScore = (allPairs.size * 10 - mistakes * 2).coerceAtLeast(10)
                onRecordScore(finalScore)
                feedbackTh = "เก่งมาก! จับคู่ครบทุกสีแล้ว ได้ $finalScore คะแนน"
            }
        } else {
            mistakes++
            feedbackTh = "ยังไม่ตรง ลองดูคำใบ้ของสีและแม่สีผสมอีกครั้งนะ"
            selectedColorId = null
            selectedFormulaId = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.tertiaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "จับคู่แล้ว: ${matchedIds.size}/${allPairs.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "คะแนนสูงสุด: $bestScore",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Text(
                    text = feedbackTh,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        Text(
            text = "1. เลือกชื่อสี",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            allPairs.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        val isMatched = item.id in matchedIds
                        val isSelected = selectedColorId == item.id
                        val swatchColor = Color(android.graphics.Color.parseColor(item.previewHex))
                        Card(
                            onClick = {
                                if (!isMatched) {
                                    selectedColorId = item.id
                                    tryMatch(item.id, selectedFormulaId)
                                }
                            },
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    isMatched -> adaptiveColors.successContainer
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = when {
                                    isMatched -> adaptiveColors.success
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 60.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                )
                                Column {
                                    Text(
                                        text = item.colorNameTh,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = item.colorNameEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "2. เลือกสูตรสัญลักษณ์ ColorADD",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            shuffledFormulas.forEach { item ->
                val isMatched = item.id in matchedIds
                val isSelected = selectedFormulaId == item.id
                Card(
                    onClick = {
                        if (!isMatched) {
                            selectedFormulaId = item.id
                            tryMatch(selectedColorId, item.id)
                        }
                    },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isMatched -> adaptiveColors.successContainer
                            isSelected -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = when {
                            isMatched -> adaptiveColors.success
                            isSelected -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.outline
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ColorAddGraphicSymbol(
                            colorKey = item.colorKey,
                            contentDescription = "สัญลักษณ์ ColorADD ${item.colorNameTh}",
                            size = 38.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.formulaLabelTh,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.hintTh,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isMatched) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "จับคู่สำเร็จ",
                                tint = adaptiveColors.success
                            )
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                matchedIds.clear()
                selectedColorId = null
                selectedFormulaId = null
                mistakes = 0
                shuffledFormulas = allPairs.shuffled()
                feedbackTh = "เริ่มรอบใหม่แล้ว เลือกสีและสูตร ColorADD ที่คู่กัน"
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("matching_reset_button")
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("เล่นใหม่อีกครั้ง")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizTab(
    bestScore: Int,
    attempts: Int,
    voiceEnabled: Boolean,
    resolveAssetStatus: (ColorAddMapping) -> OfficialSymbolAssetStatus,
    onRecordQuizResult: (Int) -> Unit,
    onSpeakText: (String) -> Unit
) {
    val questions = remember { LearningContentCatalog.quizQuestions }
    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateListOf<Int?>().apply { repeat(questions.size) { add(null) } } }
    var isFinished by remember { mutableStateOf(false) }
    val adaptiveColors = LocalAdaptiveColors.current

    val runningScore = questions.indices.count { i ->
        selectedAnswers[i] != null && selectedAnswers[i] == questions[i].correctIndex
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!isFinished) {
            val question = questions[currentIndex]
            val selectedOption = selectedAnswers[currentIndex]
            val hasAnswered = selectedOption != null
            val isAnswerCorrect = selectedOption == question.correctIndex

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ข้อที่ ${currentIndex + 1} / ${questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "คะแนนตอนนี้: $runningScore • สูงสุด $bestScore/${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )

            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // ColorADD Symbol Prompt Card (shows official asset if installed + standard formula components)
                    question.colorAddMapping?.let { mapping ->
                        val assetStatus = resolveAssetStatus(mapping)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_coloradd_symbol_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "สัญลักษณ์ ColorADD® ประจำคำถาม",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    if (assetStatus is OfficialSymbolAssetStatus.Installed) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Image(
                                                bitmap = assetStatus.bitmap.asImageBitmap(),
                                                contentDescription = "สัญลักษณ์ ColorADD สำหรับคำถาม",
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .padding(8.dp),
                                                contentScale = ContentScale.Fit
                                            )
                                        }
                                    } else {
                                        ColorAddGraphicSymbol(
                                            colorKey = mapping.colorKey,
                                            contentDescription = "สัญลักษณ์ ColorADD สำหรับคำถาม",
                                            size = 72.dp,
                                            modifier = Modifier.testTag("quiz_coloradd_symbol_graphic")
                                        )
                                    }

                                    Text(
                                        text = "สูตรสัญลักษณ์: ${mapping.formulaExpression}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    mapping.formulaComponentsTh.forEach { comp ->
                                        AssistChip(
                                            onClick = {},
                                            label = {
                                                Text(comp, style = MaterialTheme.typography.labelLarge)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = question.questionTh,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    question.options.forEachIndexed { optIdx, optionText ->
                        val isChosen = selectedOption == optIdx
                        val isCorrectOption = optIdx == question.correctIndex
                        val cardContainer = when {
                            !hasAnswered -> MaterialTheme.colorScheme.surfaceVariant
                            isCorrectOption -> adaptiveColors.successContainer
                            isChosen -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        }
                        val cardBorderColor = when {
                            !hasAnswered -> MaterialTheme.colorScheme.outline
                            isCorrectOption -> adaptiveColors.success
                            isChosen -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        }
                        val cardContentColor = when {
                            !hasAnswered -> MaterialTheme.colorScheme.onSurface
                            isCorrectOption -> adaptiveColors.onSuccessContainer
                            isChosen -> MaterialTheme.colorScheme.onErrorContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Card(
                            onClick = {
                                if (!hasAnswered) {
                                    selectedAnswers[currentIndex] = optIdx
                                    if (voiceEnabled) {
                                        val prefix = if (optIdx == question.correctIndex) {
                                            "ถูกต้อง! "
                                        } else {
                                            "ยังไม่ถูกต้อง คำตอบที่ถูกคือ ${question.options[question.correctIndex]} "
                                        }
                                        onSpeakText(prefix + question.explanationTh)
                                    }
                                }
                            },
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = cardContainer),
                            border = BorderStroke(
                                width = if (hasAnswered && (isCorrectOption || isChosen)) 2.dp else 1.dp,
                                color = cardBorderColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("quiz_option_$optIdx")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isChosen,
                                        enabled = !hasAnswered,
                                        onClick = {
                                            if (!hasAnswered) {
                                                selectedAnswers[currentIndex] = optIdx
                                                if (voiceEnabled) {
                                                    val prefix = if (optIdx == question.correctIndex) {
                                                        "ถูกต้อง! "
                                                    } else {
                                                        "ยังไม่ถูกต้อง คำตอบที่ถูกคือ ${question.options[question.correctIndex]} "
                                                    }
                                                    onSpeakText(prefix + question.explanationTh)
                                                }
                                            }
                                        }
                                    )
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = cardContentColor,
                                        fontWeight = if (hasAnswered && isCorrectOption) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                                if (hasAnswered) {
                                    if (isCorrectOption) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "คำตอบที่ถูกต้อง",
                                            tint = adaptiveColors.success
                                        )
                                    } else if (isChosen) {
                                        Icon(
                                            imageVector = Icons.Rounded.Cancel,
                                            contentDescription = "คำตอบไม่ถูกต้อง",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Immediate Correctness Feedback Card
                    AnimatedVisibility(visible = hasAnswered) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (isAnswerCorrect) {
                                adaptiveColors.successContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = if (isAnswerCorrect) {
                                    adaptiveColors.success
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_immediate_feedback")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isAnswerCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                        contentDescription = null,
                                        tint = if (isAnswerCorrect) adaptiveColors.success else MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = if (isAnswerCorrect) {
                                            "ถูกต้อง! จับคู่สัญลักษณ์กับชื่อสีได้แม่นยำ"
                                        } else {
                                            "ยังไม่ถูกต้อง • เฉลย: ${question.options[question.correctIndex]}"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isAnswerCorrect) {
                                            adaptiveColors.onSuccessContainer
                                        } else {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        }
                                    )
                                }

                                if (question.previewHex != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color(android.graphics.Color.parseColor(question.previewHex)))
                                                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                        )
                                        question.colorAddMapping?.let { mapping ->
                                            ColorAddGraphicSymbol(
                                                colorKey = mapping.colorKey,
                                                contentDescription = "สัญลักษณ์ ColorADD ${mapping.baseColorTh}",
                                                size = 28.dp
                                            )
                                        }
                                        Text(
                                            text = "สีจริงของคำตอบ: ${question.options[question.correctIndex]}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isAnswerCorrect) {
                                                adaptiveColors.onSuccessContainer
                                            } else {
                                                MaterialTheme.colorScheme.onErrorContainer
                                            }
                                        )
                                    }
                                }

                                Text(
                                    text = question.explanationTh,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isAnswerCorrect) {
                                        adaptiveColors.onSuccessContainer
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    }
                                )

                                OutlinedButton(
                                    onClick = { onSpeakText(question.explanationTh) },
                                    modifier = Modifier.heightIn(min = 42.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ฟังคำอธิบาย")
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ข้อก่อนหน้า")
                }

                Button(
                    onClick = {
                        if (currentIndex < questions.lastIndex) {
                            currentIndex++
                        } else {
                            val score = questions.indices.count { i ->
                                selectedAnswers[i] == questions[i].correctIndex
                            }
                            onRecordQuizResult(score)
                            isFinished = true
                            onSpeakText("ทำแบบทดสอบเสร็จสิ้น คุณได้ $score จาก ${questions.size} คะแนน")
                        }
                    },
                    enabled = hasAnswered,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("quiz_next_submit_button")
                ) {
                    Text(if (currentIndex < questions.lastIndex) "ข้อถัดไป" else "ดูสรุปผลคะแนน")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (currentIndex < questions.lastIndex) {
                            Icons.AutoMirrored.Rounded.ArrowForward
                        } else {
                            Icons.Rounded.CheckCircle
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            val score = questions.indices.count { i -> selectedAnswers[i] == questions[i].correctIndex }
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "ผลคะแนนแบบทดสอบ",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "$score / ${questions.size} คะแนน",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "ทำแบบทดสอบแล้วทั้งหมด ${attempts} ครั้ง • คะแนนสูงสุด: $bestScore/${questions.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Text(
                text = "เฉลยและคำอธิบาย",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            questions.forEachIndexed { idx, q ->
                val userChoice = selectedAnswers[idx]
                val isCorrect = userChoice == q.correctIndex
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (isCorrect) adaptiveColors.success else MaterialTheme.colorScheme.error
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "ข้อ ${idx + 1}: ${q.questionTh}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isCorrect) "คำตอบของคุณ: ${q.options[q.correctIndex]} (ถูกต้อง)"
                            else "คำตอบของคุณ: ${userChoice?.let { q.options[it] } ?: "-"} • เฉลย: ${q.options[q.correctIndex]}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isCorrect) adaptiveColors.success else MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = q.explanationTh,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Button(
                onClick = {
                    for (i in selectedAnswers.indices) selectedAnswers[i] = null
                    currentIndex = 0
                    isFinished = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("quiz_retake_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("ทำแบบทดสอบอีกครั้ง")
            }
        }
    }
}
