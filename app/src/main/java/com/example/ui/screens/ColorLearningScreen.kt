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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.unit.sp
import com.example.color.OfficialSymbolAssetStatus
import com.example.data.LearningContentCatalog
import com.example.data.QuizQuestion
import com.example.data.UserPreferences
import com.example.model.AppLanguage
import com.example.model.ColorAddMapping
import com.example.ui.components.ColorAddGraphicSymbol
import com.example.ui.components.ColorAddSymbolSection
import com.example.ui.components.FitSingleLineText
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.ColorMateAtmosphericBackdrop
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.ui.theme.LocalMidnightUiPalette

@Composable
fun ColorLearningScreen(
    preferences: UserPreferences,
    resolveAssetStatus: (ColorAddMapping) -> OfficialSymbolAssetStatus,
    onToggleLessonCompleted: (String) -> Unit,
    onRecordMatchingScore: (Int) -> Unit,
    onRecordQuizResult: (Int) -> Unit,
    onSpeakText: (String) -> Unit,
    onSpeakBilingual: ((String, String) -> Unit)? = null,
    quizQuestionShuffler: (List<QuizQuestion>) -> List<QuizQuestion> = { it.shuffled() },
    onBack: () -> Unit
) {
    val lang = preferences.appLanguage
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val midnight = LocalMidnightUiPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        lang.pickPrimary("บทเรียน", "Lessons") to Icons.Rounded.MenuBook,
        lang.pickPrimary("เกมจับคู่", "Matching") to Icons.Rounded.Extension,
        lang.pickPrimary("แบบทดสอบ", "Quiz") to Icons.Rounded.Quiz
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ColorMateAtmosphericBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScreenTopBar(
                titleTh = lang.pickPrimary("เรียนรู้สีและ ColorADD", "Color & ColorADD Learning"),
                subtitleEn = lang.pickSecondaryOrNull("บทเรียน เกมจับคู่ และแบบทดสอบ", "Step-by-Step Color Learning"),
                onBack = onBack
            )

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = midnight.navDockColor,
                contentColor = Color.White,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            height = 3.dp,
                            color = midnight.ctaGradientEnd
                        )
                    }
                },
                modifier = Modifier.widthIn(max = adaptiveWindow.contentMaxWidth)
            ) {
                tabs.forEachIndexed { index, (label, icon) ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        selectedContentColor = Color.White,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                FitSingleLineText(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    minFontSize = 9.5.sp,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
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
                .widthIn(max = adaptiveWindow.contentMaxWidth)
                .fillMaxSize()
        ) {
            when (selectedTab) {
                0 -> LessonsTab(
                    preferences = preferences,
                    resolveAssetStatus = resolveAssetStatus,
                    onToggleLessonCompleted = onToggleLessonCompleted,
                    onStartQuiz = { selectedTab = 2 },
                    onSpeakText = onSpeakText,
                    onSpeakBilingual = onSpeakBilingual
                )
                1 -> MatchingGameTab(
                    appLanguage = lang,
                    bestScore = preferences.bestMatchingScore,
                    onRecordScore = onRecordMatchingScore,
                    onSpeakText = onSpeakText,
                    onSpeakBilingual = onSpeakBilingual
                )
                2 -> QuizTab(
                    appLanguage = lang,
                    bestScore = preferences.bestQuizScore,
                    attempts = preferences.quizAttempts,
                    voiceEnabled = preferences.voiceEnabled,
                    resolveAssetStatus = resolveAssetStatus,
                    questionShuffler = quizQuestionShuffler,
                    onRecordQuizResult = onRecordQuizResult,
                    onSpeakText = onSpeakText,
                    onSpeakBilingual = onSpeakBilingual
                )
            }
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
    onSpeakText: (String) -> Unit,
    onSpeakBilingual: ((String, String) -> Unit)? = null
) {
    val lessons = LearningContentCatalog.lessons
    val completed = preferences.completedLessons
    val progress = if (lessons.isEmpty()) 0f else completed.size.toFloat() / lessons.size.toFloat()
    var expandedLessonId by remember { mutableStateOf("") }
    val adaptiveColors = LocalAdaptiveColors.current
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val midnight = LocalMidnightUiPalette.current
    val lang = preferences.appLanguage

    val progressCardContent: @Composable () -> Unit = {
        // Progress Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = midnight.cobaltTileStart),
            border = BorderStroke(1.dp, midnight.cobaltTileBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FitSingleLineText(
                        text = lang.pickPrimary("ความก้าวหน้าการเรียนรู้", "Learning Progress"),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        minFontSize = 11.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FitSingleLineText(
                        text = lang.pickPrimary(
                            "${completed.size} / ${lessons.size} บท",
                            "${completed.size} / ${lessons.size}"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = midnight.ctaGradientEnd,
                        minFontSize = 11.5.sp
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = midnight.ctaGradientEnd,
                    trackColor = midnight.cobaltIconBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                )
                OutlinedButton(
                    onClick = onStartQuiz,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp)
                        .testTag("lessons_start_quiz_shortcut")
                ) {
                    Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    FitSingleLineText(
                        text = lang.pickPrimary("เริ่มทำแบบทดสอบสัญลักษณ์ ColorADD", "Start ColorADD Quiz"),
                        style = MaterialTheme.typography.labelLarge,
                        minFontSize = 10.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }
    }

    val lessonsListContent: @Composable () -> Unit = {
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val levelText = lesson.levelLabel(lang)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isDone) adaptiveColors.successContainer else MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            FitSingleLineText(
                                text = if (isDone) "$levelText • ${lang.pickPrimary("เรียนจบแล้ว", "Done")}" else levelText,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isDone) adaptiveColors.onSuccessContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                minFontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Done",
                                tint = adaptiveColors.success
                            )
                        }
                    }

                    Text(
                        text = lesson.titleTh,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = if (isExpanded) {
                            lesson.summaryTh
                        } else {
                            lang.pickPrimary("แตะเพื่อดูเนื้อหาและตัวอย่างสี", "Tap to expand lesson details")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isExpanded) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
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
                                                FitSingleLineText(
                                                    text = lang.pick(ex.colorNameTh, ex.colorNameEn),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    minFontSize = 11.sp,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                ColorAddGraphicSymbol(
                                                    colorKey = ex.mapping.colorKey,
                                                    contentDescription = "ColorADD ${ex.colorNameEn}",
                                                    size = 30.dp
                                                )
                                            }
                                            FitSingleLineText(
                                                text = "ColorADD: ${ex.mapping.formulaExpression}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold,
                                                minFontSize = 10.5.sp
                                            )
                                            Text(
                                                text = lang.pick(ex.mapping.descriptionTh, ex.mapping.descriptionEn),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            ColorAddSymbolSection(
                                mapping = lesson.examples.first().mapping,
                                assetStatus = resolveAssetStatus(lesson.examples.first().mapping),
                                compact = true,
                                appLanguage = lang
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val first = lesson.examples.first()
                                        val thText = "${lesson.titleTh} ${lesson.summaryTh}"
                                        val enText = "Color ${first.colorNameEn}, ColorADD formula ${first.mapping.formulaExpression}. ${first.mapping.descriptionEn}"
                                        if (onSpeakBilingual != null) {
                                            onSpeakBilingual(thText, enText)
                                        } else {
                                            onSpeakText(thText)
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    FitSingleLineText(
                                        text = lang.pickPrimary("ฟังบทเรียน", "Listen"),
                                        style = MaterialTheme.typography.labelLarge,
                                        minFontSize = 10.sp,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                                Button(
                                    onClick = { onToggleLessonCompleted(lesson.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isDone) MaterialTheme.colorScheme.surfaceVariant else midnight.navActivePill,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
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
                                    FitSingleLineText(
                                        text = if (isDone) {
                                            lang.pickPrimary("ยกเลิกจบ", "Undo")
                                        } else {
                                            lang.pickPrimary("เรียนจบแล้ว", "Complete")
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        minFontSize = 10.sp,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                progressCardContent()
            }
            Column(
                modifier = Modifier
                    .weight(0.62f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                lessonsListContent()
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            progressCardContent()
            lessonsListContent()
        }
    }
}

@Composable
private fun MatchingGameTab(
    appLanguage: AppLanguage,
    bestScore: Int,
    onRecordScore: (Int) -> Unit,
    onSpeakText: (String) -> Unit,
    onSpeakBilingual: ((String, String) -> Unit)? = null
) {
    val allPairs = remember { LearningContentCatalog.matchingPairs }
    var shuffledFormulas by remember { mutableStateOf(allPairs.shuffled()) }
    var selectedColorId by remember { mutableStateOf<String?>(null) }
    var selectedFormulaId by remember { mutableStateOf<String?>(null) }
    val matchedIds = remember { mutableStateListOf<String>() }
    var mistakes by remember { mutableIntStateOf(0) }
    var feedbackTh by remember {
        mutableStateOf(
            appLanguage.pickPrimary(
                "เลือกสีด้านบน 1 รายการ แล้วจับคู่กับสูตร ColorADD ด้านล่าง",
                "Pick a color above, then match its ColorADD formula below"
            )
        )
    }
    val adaptiveColors = LocalAdaptiveColors.current
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val midnight = LocalMidnightUiPalette.current

    fun tryMatch(colorId: String?, formulaId: String?) {
        if (colorId == null || formulaId == null) return
        if (colorId == formulaId) {
            if (colorId !in matchedIds) {
                matchedIds.add(colorId)
            }
            val item = allPairs.first { it.id == colorId }
            val thMsg = "ถูกต้อง! ${item.colorNameTh} ใช้สูตร ${item.formulaLabelTh}"
            val enMsg = "Correct! ${item.colorNameEn} uses ${item.formulaLabelTh}."
            feedbackTh = appLanguage.pickPrimary(thMsg, enMsg)
            if (onSpeakBilingual != null) {
                onSpeakBilingual(thMsg, enMsg)
            } else {
                onSpeakText(feedbackTh)
            }
            selectedColorId = null
            selectedFormulaId = null
            if (matchedIds.size == allPairs.size) {
                val finalScore = (allPairs.size * 10 - mistakes * 2).coerceAtLeast(10)
                onRecordScore(finalScore)
                feedbackTh = appLanguage.pickPrimary(
                    "เก่งมาก! จับคู่ครบทุกสีแล้ว ได้ $finalScore คะแนน",
                    "Great job! All pairs matched — Score: $finalScore"
                )
            }
        } else {
            mistakes++
            feedbackTh = appLanguage.pickPrimary(
                "ยังไม่ตรง ลองดูคำใบ้ของสีและแม่สีผสมอีกครั้งนะ",
                "Not a match — check the primary color formula hint"
            )
            selectedColorId = null
            selectedFormulaId = null
        }
    }

    val statusBannerSection: @Composable () -> Unit = {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = midnight.slateTileStart,
            border = BorderStroke(1.dp, midnight.cobaltTileBorder)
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
                    FitSingleLineText(
                        text = appLanguage.pickPrimary(
                            "จับคู่แล้ว: ${matchedIds.size}/${allPairs.size}",
                            "Matched: ${matchedIds.size}/${allPairs.size}"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        minFontSize = 11.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FitSingleLineText(
                        text = appLanguage.pickPrimary(
                            "คะแนนสูงสุด: $bestScore",
                            "Best Score: $bestScore"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = midnight.ctaGradientEnd,
                        minFontSize = 10.5.sp
                    )
                }
                Text(
                    text = feedbackTh,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    val colorChoicesSection: @Composable () -> Unit = {
        Text(
            text = appLanguage.pickPrimary("1. เลือกชื่อสี", "1. Choose Color Name"),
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
                                    isSelected -> midnight.cobaltTileStart
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = when {
                                    isMatched -> adaptiveColors.success
                                    isSelected -> midnight.cobaltTileBorder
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
                                Column(modifier = Modifier.weight(1f)) {
                                    FitSingleLineText(
                                        text = item.colorNameTh,
                                        style = MaterialTheme.typography.titleMedium,
                                        minFontSize = 11.sp
                                    )
                                    FitSingleLineText(
                                        text = item.colorNameEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        minFontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val formulaChoicesSection: @Composable () -> Unit = {
        Text(
            text = appLanguage.pickPrimary("2. เลือกสูตรสัญลักษณ์ ColorADD", "2. Choose ColorADD Formula"),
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
                            isSelected -> midnight.copperTileStart
                            else -> MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = when {
                            isMatched -> adaptiveColors.success
                            isSelected -> midnight.copperTileBorder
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
                            FitSingleLineText(
                                text = item.formulaLabelTh,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 11.5.sp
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
    }

    val matchingResetButton: @Composable () -> Unit = {
        OutlinedButton(
            onClick = {
                matchedIds.clear()
                selectedColorId = null
                selectedFormulaId = null
                mistakes = 0
                shuffledFormulas = allPairs.shuffled()
                feedbackTh = appLanguage.pickPrimary(
                    "เริ่มรอบใหม่แล้ว เลือกสีและสูตร ColorADD ที่คู่กัน",
                    "New round started! Match each color with its ColorADD formula"
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("matching_reset_button")
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            FitSingleLineText(
                text = appLanguage.pickPrimary("เล่นใหม่อีกครั้ง", "Play Again"),
                style = MaterialTheme.typography.labelLarge,
                minFontSize = 11.sp
            )
        }
    }

    if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                statusBannerSection()
                colorChoicesSection()
                matchingResetButton()
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                formulaChoicesSection()
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            statusBannerSection()
            colorChoicesSection()
            formulaChoicesSection()
            matchingResetButton()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizTab(
    appLanguage: AppLanguage,
    bestScore: Int,
    attempts: Int,
    voiceEnabled: Boolean,
    resolveAssetStatus: (ColorAddMapping) -> OfficialSymbolAssetStatus,
    questionShuffler: (List<QuizQuestion>) -> List<QuizQuestion> = { it.shuffled() },
    onRecordQuizResult: (Int) -> Unit,
    onSpeakText: (String) -> Unit,
    onSpeakBilingual: ((String, String) -> Unit)? = null
) {
    var quizSessionId by remember { mutableIntStateOf(0) }
    val questions = remember(quizSessionId) {
        questionShuffler(LearningContentCatalog.quizQuestions).distinctBy { it.id }
    }
    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember(quizSessionId) {
        mutableStateListOf<Int?>().apply { repeat(questions.size) { add(null) } }
    }
    var isFinished by remember { mutableStateOf(false) }
    val adaptiveColors = LocalAdaptiveColors.current
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val midnight = LocalMidnightUiPalette.current

    val runningScore = questions.indices.count { i ->
        selectedAnswers[i] != null && selectedAnswers[i] == questions[i].correctIndex
    }

    if (!isFinished) {
        val question = questions[currentIndex]
        val selectedOption = selectedAnswers[currentIndex]
        val hasAnswered = selectedOption != null
        val isAnswerCorrect = selectedOption == question.correctIndex

        val progressAndPromptSection: @Composable () -> Unit = {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FitSingleLineText(
                    text = "ข้อที่ ${currentIndex + 1} / ${questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    minFontSize = 12.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    FitSingleLineText(
                        text = "คะแนนตอนนี้: $runningScore • สูงสุด $bestScore/${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        minFontSize = 9.5.sp,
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
                                    FitSingleLineText(
                                        text = "สัญลักษณ์ ColorADD® ประจำคำถาม",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        minFontSize = 10.5.sp,
                                        modifier = Modifier.weight(1f)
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
                }
            }
        }

        val optionsAndActionsSection: @Composable () -> Unit = {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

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
                                        val enVoice = if (optIdx == question.correctIndex) {
                                            "Correct! ${question.colorAddMapping?.descriptionEn ?: ""}"
                                        } else {
                                            "Incorrect. The answer is ${question.options[question.correctIndex]}."
                                        }
                                        if (onSpeakBilingual != null && appLanguage != AppLanguage.THAI) {
                                            onSpeakBilingual(prefix + question.explanationTh, enVoice)
                                        } else {
                                            onSpeakText(prefix + question.explanationTh)
                                        }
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
                                                    val enVoice = if (optIdx == question.correctIndex) {
                                                        "Correct! ${question.colorAddMapping?.descriptionEn ?: ""}"
                                                    } else {
                                                        "Incorrect. The answer is ${question.options[question.correctIndex]}."
                                                    }
                                                    if (onSpeakBilingual != null && appLanguage != AppLanguage.THAI) {
                                                        onSpeakBilingual(prefix + question.explanationTh, enVoice)
                                                    } else {
                                                        onSpeakText(prefix + question.explanationTh)
                                                    }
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
                                    FitSingleLineText(
                                        text = "ฟังคำอธิบาย",
                                        style = MaterialTheme.typography.labelLarge,
                                        minFontSize = 10.5.sp
                                    )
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
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    FitSingleLineText(
                        text = "ข้อก่อนหน้า",
                        style = MaterialTheme.typography.labelLarge,
                        minFontSize = 10.5.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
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
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = midnight.ctaGradientEnd,
                        contentColor = midnight.ctaContentColor
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("quiz_next_submit_button")
                ) {
                    FitSingleLineText(
                        text = if (currentIndex < questions.lastIndex) "ข้อถัดไป" else "ดูสรุปผลคะแนน",
                        style = MaterialTheme.typography.labelLarge,
                        minFontSize = 10.5.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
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
        }

        if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    progressAndPromptSection()
                }
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    optionsAndActionsSection()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                progressAndPromptSection()
                optionsAndActionsSection()
            }
        }
    } else {
        val score = questions.indices.count { i -> selectedAnswers[i] == questions[i].correctIndex }
        val summaryScoreCard: @Composable () -> Unit = {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = midnight.cobaltTileStart),
                border = BorderStroke(1.dp, midnight.cobaltTileBorder)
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
                        color = Color.White
                    )
                    Text(
                        text = "$score / ${questions.size} คะแนน",
                        style = MaterialTheme.typography.displaySmall,
                        color = midnight.ctaGradientEnd,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "ทำแบบทดสอบแล้วทั้งหมด ${attempts} ครั้ง • คะแนนสูงสุด: $bestScore/${questions.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }

        val retakeButton: @Composable () -> Unit = {
            Button(
                onClick = {
                    currentIndex = 0
                    isFinished = false
                    quizSessionId += 1
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = midnight.ctaGradientEnd,
                    contentColor = midnight.ctaContentColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("quiz_retake_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                FitSingleLineText(
                    text = "ทำแบบทดสอบอีกครั้ง",
                    style = MaterialTheme.typography.labelLarge,
                    minFontSize = 11.sp
                )
            }
        }

        val answerReviewList: @Composable () -> Unit = {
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
        }

        if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.4f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    summaryScoreCard()
                    retakeButton()
                }
                Column(
                    modifier = Modifier
                        .weight(0.6f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    answerReviewList()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                summaryScoreCard()
                answerReviewList()
                retakeButton()
            }
        }
    }
}
