package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LearningContentCatalog
import com.example.data.UserPreferences
import com.example.model.AppLanguage
import com.example.model.ColorVisionProfile
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.FitSingleLineText
import com.example.ui.components.LanguageSegmentedRow
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.LocalAdaptiveWindowLayout

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    preferences: UserPreferences,
    historyCount: Int = 0,
    onSelectVisionProfile: (ColorVisionProfile) -> Unit,
    onSelectThemeOverride: (ColorVisionProfile?) -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onToggleVoice: () -> Unit,
    onOpenScan: () -> Unit,
    onOpenHistory: () -> Unit = {},
    onOpenLearning: () -> Unit,
    onOpenColorAlert: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val totalLessons = LearningContentCatalog.lessons.size
    val completedCount = preferences.completedLessons.size
    val adaptiveColors = LocalAdaptiveColors.current
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val lang = preferences.appLanguage

    val heroScanCard: @Composable () -> Unit = {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AdaptiveProfileHeroBanner(
                    visionProfile = preferences.visionProfile,
                    effectiveThemeProfile = preferences.effectiveThemeProfile,
                    appLanguage = lang,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (adaptiveWindow.isTwoColumnLandscapeOrTablet) 128.dp else 102.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = onOpenScan,
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .testTag("home_scan_cta")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start
                        ) {
                            FitSingleLineText(
                                text = lang.pickPrimary("ถ่ายภาพ / ตรวจจับสี", "Scan Color & Ripeness"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 12.sp
                            )
                            FitSingleLineText(
                                text = lang.pick(
                                    "กล้อง • ColorADD • ความสุกผลไม้",
                                    "Camera • ColorADD • Fruit Ripeness"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                                minFontSize = 9.5.sp
                            )
                        }
                    }
                }
            }
        }
    }

    val mainMenuGrid: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeMenuTile(
                    titleMain = lang.pickPrimary("ตรวจจับสี", "Scan Color"),
                    subtitleSub = lang.pickSecondaryOrNull("ตรวจจับสี", "Scan Color") ?: "Color & Fruit",
                    descriptionText = lang.pickPrimary(
                        "กล้อง & วัดความสุกผลไม้",
                        "Camera, filter & fruit check"
                    ),
                    icon = Icons.Rounded.Palette,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onOpenScan,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("menu_scan_color")
                )
                HomeMenuTile(
                    titleMain = lang.pickPrimary("เรียนรู้สี", "Color Learning"),
                    subtitleSub = lang.pickSecondaryOrNull("เรียนรู้สี", "Color Learning") ?: "ColorADD Guide",
                    descriptionText = lang.pickPrimary(
                        "เรียนแล้ว $completedCount/$totalLessons บท",
                        "$completedCount/$totalLessons lessons done"
                    ),
                    icon = Icons.Rounded.School,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = onOpenLearning,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("menu_color_learning")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeMenuTile(
                    titleMain = lang.pickPrimary("แจ้งเตือนสีสับสน", "Color Alert"),
                    subtitleSub = lang.pickSecondaryOrNull("แจ้งเตือนสีสับสน", "Color Alert") ?: "Confusion Pairs",
                    descriptionText = lang.pickPrimary(
                        if (preferences.confusionAlertEnabled) "เปิดแจ้งเตือนสีเสี่ยงสับสน" else "ปิดแจ้งเตือนชั่วคราว",
                        if (preferences.confusionAlertEnabled) "Confusion alert active" else "Alerts paused"
                    ),
                    icon = Icons.Rounded.NotificationsActive,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onOpenColorAlert,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("menu_color_alert")
                )
                HomeMenuTile(
                    titleMain = lang.pickPrimary("ตั้งค่าแอป", "Settings"),
                    subtitleSub = lang.pickSecondaryOrNull("ตั้งค่าแอป", "Settings") ?: "Voice & Display",
                    descriptionText = lang.pickPrimary(
                        "ภาษา เสียง ขนาดตัวอักษร",
                        "Language, voice & display"
                    ),
                    icon = Icons.Rounded.Settings,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("menu_settings")
                )
            }
        }
    }

    val historyEntryCard: @Composable () -> Unit = {
        Card(
            onClick = onOpenHistory,
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("menu_scan_history")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    FitSingleLineText(
                        text = lang.pickPrimary("ประวัติการตรวจจับสี", "Scan History"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        minFontSize = 11.5.sp
                    )
                    FitSingleLineText(
                        text = if (historyCount > 0) {
                            lang.pick(
                                "ดูผลตรวจสีที่บันทึกไว้ ($historyCount รายการ)",
                                "View $historyCount saved color scans"
                            )
                        } else {
                            lang.pick(
                                "บันทึกผลการสแกนสีไว้ดูย้อนหลัง",
                                "Saved color detection results on device"
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        minFontSize = 9.5.sp
                    )
                }
                if (historyCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        FitSingleLineText(
                            text = "$historyCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                            minFontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    val visionProfileAccordion: @Composable () -> Unit = {
        ExpandableSectionCard(
            title = lang.pickPrimary("โปรไฟล์การมองเห็นสีและธีม", "Vision Profile & App Theme"),
            subtitle = lang.pickPrimary("แตะเพื่อเลือกชนิดตาบอดสีและธีมสี", "Tap to choose CVD profile & theme"),
            summaryBadge = preferences.effectiveThemeProfile.titleEn,
            icon = Icons.Rounded.Visibility,
            headerTestTag = "home_vision_profile_header"
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val quickOptions = listOf(
                    ColorVisionProfile.NONE to lang.pickPrimary("ทั่วไป", "General"),
                    ColorVisionProfile.PROTAN to "Protan",
                    ColorVisionProfile.DEUTAN to "Deutan",
                    ColorVisionProfile.TRITAN to "Tritan",
                    ColorVisionProfile.ACHROMATOPSIA to lang.pickPrimary("ขาว-ดำ", "Mono")
                )
                quickOptions.forEach { (profile, shortLabel) ->
                    val selected = preferences.visionProfile == profile
                    val chipIcon = when (profile) {
                        ColorVisionProfile.NONE -> Icons.Rounded.CheckCircle
                        ColorVisionProfile.ACHROMATOPSIA -> Icons.Rounded.Contrast
                        else -> Icons.Rounded.Visibility
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectVisionProfile(profile) },
                        leadingIcon = {
                            Icon(
                                imageVector = chipIcon,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        label = {
                            FitSingleLineText(
                                text = shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                minFontSize = 9.5.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .testTag("home_profile_chip_${profile.id}")
                    )
                }
            }

            if (preferences.visionProfile == ColorVisionProfile.NONE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lang.pickPrimary("ธีม:", "Theme:"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    val themeChoices = listOf(
                        ColorVisionProfile.NONE to lang.pickPrimary("มาตรฐาน", "Standard"),
                        ColorVisionProfile.PROTAN to "Protan",
                        ColorVisionProfile.DEUTAN to "Deutan",
                        ColorVisionProfile.TRITAN to "Tritan",
                        ColorVisionProfile.ACHROMATOPSIA to lang.pickPrimary("ขาว-ดำ", "Mono")
                    )
                    val activeTheme = preferences.effectiveThemeProfile
                    themeChoices.forEach { (themeProf, label) ->
                        FilterChip(
                            selected = activeTheme == themeProf,
                            onClick = { onSelectThemeOverride(themeProf) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (themeProf == ColorVisionProfile.ACHROMATOPSIA) {
                                        Icons.Rounded.Contrast
                                    } else {
                                        Icons.Rounded.Palette
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                                selectedLabelColor = MaterialTheme.colorScheme.onTertiary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onTertiary
                            ),
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("home_theme_chip_${themeProf.id}")
                        )
                    }
                }
            }

            Text(
                text = adaptiveColors.paletteSummaryTh,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    val privacyAccordion: @Composable () -> Unit = {
        ExpandableSectionCard(
            title = lang.pickPrimary("ความเป็นส่วนตัวและความปลอดภัย", "Privacy & On-Device Safety"),
            subtitle = lang.pickPrimary("ข้อมูลการทำงานของกล้องและ AI", "How photos and color telemetry work"),
            icon = Icons.Rounded.Shield,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            headerTestTag = "home_privacy_header"
        ) {
            Text(
                text = lang.pick(
                    "• ไม่เก็บภาพถาวรโดยไม่ได้รับอนุญาต • ส่งวิเคราะห์ AI เฉพาะเมื่อกดปุ่มวิเคราะห์เท่านั้น • ประมวลผลสีและความสุกพื้นฐานได้แม้ไม่มีอินเทอร์เน็ต",
                    "• No permanent photo storage without consent • Online AI runs only when you tap Analyze • Core color, ColorADD & ripeness work offline"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = adaptiveWindow.contentMaxWidth)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = if (adaptiveWindow.isMediumOrExpanded) 24.dp else 16.dp,
                    vertical = 12.dp
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header + Language Switcher + Voice Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    FitSingleLineText(
                        text = "ColorMate AI",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold,
                        minFontSize = 16.sp
                    )
                    FitSingleLineText(
                        text = lang.pickPrimary(
                            "ผู้ช่วยระบุสี ColorADD & ความสุกผลไม้",
                            "ColorADD, Fruit Ripeness & Voice Aid"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        minFontSize = 9.5.sp
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = CircleShape,
                    color = if (preferences.voiceEnabled) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    IconButton(
                        onClick = onToggleVoice,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_voice_toggle")
                    ) {
                        Icon(
                            imageVector = if (preferences.voiceEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = if (preferences.voiceEnabled) "ปิดเสียงพูดอัตโนมัติ" else "เปิดเสียงพูดอัตโนมัติ",
                            tint = if (preferences.voiceEnabled) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            LanguageSegmentedRow(
                selectedLanguage = lang,
                onSelectLanguage = onSelectLanguage,
                modifier = Modifier.fillMaxWidth()
            )

            if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        heroScanCard()
                        historyEntryCard()
                        privacyAccordion()
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        mainMenuGrid()
                        visionProfileAccordion()
                    }
                }
            } else {
                heroScanCard()
                mainMenuGrid()
                historyEntryCard()
                visionProfileAccordion()
                privacyAccordion()
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun HomeMenuTile(
    titleMain: String,
    subtitleSub: String,
    descriptionText: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = titleMain,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    FitSingleLineText(
                        text = titleMain,
                        style = MaterialTheme.typography.titleSmall,
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        minFontSize = 10.5.sp
                    )
                    FitSingleLineText(
                        text = subtitleSub,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.85f),
                        minFontSize = 9.sp
                    )
                }
            }
            Text(
                text = descriptionText,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.9f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdaptiveProfileHeroBanner(
    visionProfile: ColorVisionProfile,
    effectiveThemeProfile: ColorVisionProfile,
    appLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveColors.current
    val baseColor by animateColorAsState(
        targetValue = adaptive.primaryContainer,
        animationSpec = tween(350),
        label = "hero_base"
    )
    val deepWaveColor by animateColorAsState(
        targetValue = adaptive.primary,
        animationSpec = tween(350),
        label = "hero_deep"
    )
    val midWaveColor by animateColorAsState(
        targetValue = adaptive.secondary,
        animationSpec = tween(350),
        label = "hero_mid"
    )
    val accentWaveColor by animateColorAsState(
        targetValue = adaptive.tertiary,
        animationSpec = tween(350),
        label = "hero_accent"
    )
    val softWaveColor by animateColorAsState(
        targetValue = adaptive.tertiaryContainer,
        animationSpec = tween(350),
        label = "hero_soft"
    )

    Box(
        modifier = modifier
            .semantics {
                contentDescription = "แบนเนอร์ชุดสีปรับตามโปรไฟล์ ${visionProfile.titleTh}"
            }
            .testTag("home_adaptive_hero_banner")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(baseColor, softWaveColor)
                )
            )

            val deepPath = Path().apply {
                moveTo(0f, h * 0.28f)
                cubicTo(w * 0.22f, h * 0.05f, w * 0.45f, h * 0.85f, w * 0.72f, h * 0.35f)
                cubicTo(w * 0.84f, h * 0.14f, w * 0.93f, h * 0.0f, w, h * 0.0f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = deepPath, color = deepWaveColor)

            val midShadowPath = Path().apply {
                moveTo(0f, h * 0.62f)
                cubicTo(w * 0.18f, h * 0.34f, w * 0.36f, h * 0.92f, w * 0.64f, h * 0.56f)
                cubicTo(w * 0.82f, h * 0.32f, w * 0.92f, h * 0.14f, w, h * 0.20f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = midShadowPath, color = Color.Black.copy(alpha = 0.10f))

            val midPath = Path().apply {
                moveTo(0f, h * 0.66f)
                cubicTo(w * 0.19f, h * 0.38f, w * 0.37f, h * 0.96f, w * 0.65f, h * 0.60f)
                cubicTo(w * 0.83f, h * 0.36f, w * 0.93f, h * 0.18f, w, h * 0.24f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = midPath, color = midWaveColor)

            val accentPath = Path().apply {
                moveTo(0f, h * 0.88f)
                cubicTo(w * 0.28f, h * 0.66f, w * 0.55f, h * 1.05f, w * 0.84f, h * 0.72f)
                cubicTo(w * 0.92f, h * 0.62f, w * 0.97f, h * 0.56f, w, h * 0.58f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = accentPath, color = accentWaveColor.copy(alpha = 0.92f))
        }

        // Top-left adaptive mode pill
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 10.dp, top = 10.dp, end = 88.dp)
        ) {
            FitSingleLineText(
                text = if (visionProfile == ColorVisionProfile.NONE && effectiveThemeProfile != ColorVisionProfile.NONE) {
                    appLanguage.pickPrimary(
                        "ธีมทดลอง • ${effectiveThemeProfile.titleEn}",
                        "Preview Theme • ${effectiveThemeProfile.titleEn}"
                    )
                } else {
                    appLanguage.pickPrimary(
                        "ชุดสี: ${visionProfile.titleEn}",
                        "Palette: ${visionProfile.titleEn}"
                    )
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                minFontSize = 9.5.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        // Top-right 3-color palette preview dots
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(adaptive.primary, adaptive.secondary, adaptive.tertiary).forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    )
                }
            }
        }
    }
}
