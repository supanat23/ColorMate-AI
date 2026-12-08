package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.FruitRipenessAssessment
import com.example.model.FruitType
import com.example.model.RipenessStage
import com.example.ui.theme.LocalAdaptiveColors

/**
 * Clean header-first accordion card: displays only a crisp topic header & summary badge by default,
 * revealing detailed sub-controls when tapped so screens stay airy and uncluttered.
 */
@Composable
fun ExpandableSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    summaryBadge: String? = null,
    icon: ImageVector? = null,
    expanded: Boolean? = null,
    initiallyExpanded: Boolean = false,
    onToggleExpand: ((Boolean) -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    headerTestTag: String? = null,
    trailingHeaderContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var internalExpanded by remember { mutableStateOf(initiallyExpanded) }
    val isExpanded = expanded ?: internalExpanded

    val toggleAction: () -> Unit = {
        val next = !isExpanded
        if (expanded == null) {
            internalExpanded = next
        }
        onToggleExpand?.invoke(next)
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = toggleAction,
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .let { if (headerTestTag != null) it.testTag(headerTestTag) else it }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (icon != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        FitSingleLineText(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            minFontSize = 11.5.sp
                        )
                        if (!subtitle.isNullOrBlank()) {
                            FitSingleLineText(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                minFontSize = 9.5.sp
                            )
                        }
                    }

                    if (!summaryBadge.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            FitSingleLineText(
                                text = summaryBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                minFontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (trailingHeaderContent != null) {
                        trailingHeaderContent()
                    }

                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "ย่อหัวข้อ" else "ขยายหัวข้อ",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    content()
                }
            }
        }
    }
}

@Composable
fun LanguageSegmentedRow(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLanguage.entries.forEach { lang ->
            val isSelected = selectedLanguage == lang
            val label = if (compact) {
                lang.shortBadge
            } else {
                when (lang) {
                    AppLanguage.THAI -> "ไทย (TH)"
                    AppLanguage.ENGLISH -> "English (EN)"
                }
            }
            Surface(
                selected = isSelected,
                onClick = { onSelectLanguage(lang) },
                shape = if (compact) RoundedCornerShape(50) else RoundedCornerShape(12.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                },
                contentColor = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .let { if (compact) it else it.weight(1f) }
                    .heightIn(min = if (compact) 36.dp else 46.dp)
                    .semantics {
                        role = Role.Tab
                        selected = isSelected
                    }
                    .testTag("lang_option_${lang.id}")
            ) {
                FitSingleLineText(
                    text = label,
                    style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    minFontSize = 9.sp,
                    modifier = Modifier.padding(
                        horizontal = if (compact) 8.dp else 6.dp,
                        vertical = if (compact) 7.dp else 10.dp
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FruitRipenessCard(
    assessment: FruitRipenessAssessment?,
    selectedFruit: FruitType?,
    appLanguage: AppLanguage,
    onSelectFruit: (FruitType?) -> Unit,
    onSpeakRipeness: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val adaptiveColors = LocalAdaptiveColors.current
    var expanded by remember(assessment != null) { mutableStateOf(false) }

    val stageVisual = when (assessment?.stage) {
        RipenessStage.UNRIPE -> Triple(
            Icons.Rounded.Schedule,
            adaptiveColors.warningContainer,
            adaptiveColors.onWarningContainer
        )
        RipenessStage.TURNING -> Triple(
            Icons.Rounded.Autorenew,
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
        RipenessStage.RIPE -> Triple(
            Icons.Rounded.CheckCircle,
            adaptiveColors.successContainer,
            adaptiveColors.onSuccessContainer
        )
        RipenessStage.OVERRIPE -> Triple(
            Icons.Rounded.WarningAmber,
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )
        null -> Triple(
            Icons.Rounded.Eco,
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.onSurface
        )
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (assessment != null) stageVisual.second else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (assessment != null) 1.5.dp else 1.dp,
            color = if (assessment != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("fruit_ripeness_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { expanded = !expanded },
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("fruit_ripeness_header")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = stageVisual.first,
                        contentDescription = null,
                        tint = if (assessment != null) stageVisual.third else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        if (assessment != null) {
                            FitSingleLineText(
                                text = when (appLanguage) {
                                    AppLanguage.THAI -> assessment.statusSummaryTh
                                    AppLanguage.ENGLISH -> assessment.statusSummaryEn
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = stageVisual.third,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 11.sp
                            )
                        } else {
                            FitSingleLineText(
                                text = appLanguage.pick(
                                    "ตรวจความสุกผลไม้ตามสี",
                                    "Check Fruit Ripeness by Color"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 11.5.sp
                            )
                            FitSingleLineText(
                                text = appLanguage.pick(
                                    "แตะเพื่อเลือกผลไม้ (เช่น กล้วย มะม่วง มะละกอ)",
                                    "Tap to pick a fruit (Banana, Mango, Tomato...)"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                minFontSize = 9.5.sp
                            )
                        }
                    }

                    if (assessment != null && onSpeakRipeness != null) {
                        IconButton(
                            onClick = onSpeakRipeness,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("fruit_ripeness_speak_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = appLanguage.pick("ฟังผลความสุก", "Speak ripeness"),
                                tint = stageVisual.third
                            )
                        }
                    }

                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "ย่อ" else "ขยาย",
                        tint = if (assessment != null) stageVisual.third else MaterialTheme.colorScheme.primary
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (assessment != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (appLanguage != AppLanguage.ENGLISH) {
                                Text(
                                    text = assessment.adviceTh,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (appLanguage != AppLanguage.THAI) {
                                Text(
                                    text = assessment.adviceEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (assessment.stageChart.isNotEmpty()) {
                            Text(
                                text = appLanguage.pick(
                                    "ตารางสีบอกความสุก (${assessment.fruitNameTh})",
                                    "Color-to-Ripeness Guide (${assessment.fruitNameEn})"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                assessment.stageChart.forEach { guide ->
                                    val isCurrent = guide.stage == assessment.stage
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isCurrent) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        },
                                        border = if (isCurrent) {
                                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                        } else {
                                            null
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val swatchColor = Color(android.graphics.Color.parseColor(guide.previewHex))
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(swatchColor)
                                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                            )
                                            FitSingleLineText(
                                                text = appLanguage.pick(guide.colorLabelTh, guide.colorLabelEn),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                minFontSize = 9.5.sp,
                                                modifier = Modifier.weight(0.9f)
                                            )
                                            FitSingleLineText(
                                                text = appLanguage.pick(guide.stage.labelTh, guide.stage.labelEn),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.End,
                                                minFontSize = 9.5.sp,
                                                modifier = Modifier.weight(1.1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = appLanguage.pick("เลือกชนิดผลไม้เพื่อเทียบสี:", "Choose fruit to check ripeness:"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (selectedFruit != null) {
                            FilterChip(
                                selected = false,
                                onClick = { onSelectFruit(null) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(15.dp))
                                },
                                label = {
                                    FitSingleLineText(
                                        text = appLanguage.pick("ปิดโหมดผลไม้", "Clear"),
                                        style = MaterialTheme.typography.labelMedium,
                                        minFontSize = 9.5.sp
                                    )
                                },
                                modifier = Modifier.testTag("fruit_chip_clear")
                            )
                        }
                        FruitType.entries.forEach { fruit ->
                            val isSelected = selectedFruit == fruit || assessment?.fruitType == fruit
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    onSelectFruit(if (selectedFruit == fruit) null else fruit)
                                },
                                label = {
                                    FitSingleLineText(
                                        text = appLanguage.pick(fruit.nameTh, fruit.nameEn),
                                        style = MaterialTheme.typography.labelMedium,
                                        minFontSize = 9.5.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("fruit_chip_${fruit.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FruitSelectorStrip(
    selectedFruit: FruitType?,
    appLanguage: AppLanguage,
    onSelectFruit: (FruitType?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilterChip(
            selected = selectedFruit == null,
            onClick = { onSelectFruit(null) },
            label = {
                FitSingleLineText(
                    text = appLanguage.pick("อัตโนมัติ (AI)", "Auto"),
                    style = MaterialTheme.typography.labelMedium,
                    minFontSize = 9.5.sp
                )
            },
            modifier = Modifier.testTag("scan_fruit_chip_auto")
        )
        FruitType.entries.forEach { fruit ->
            FilterChip(
                selected = selectedFruit == fruit,
                onClick = { onSelectFruit(if (selectedFruit == fruit) null else fruit) },
                label = {
                    FitSingleLineText(
                        text = appLanguage.pick(fruit.nameTh, fruit.nameEn),
                        style = MaterialTheme.typography.labelMedium,
                        minFontSize = 9.5.sp
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("scan_fruit_chip_${fruit.id}")
            )
        }
    }
}
