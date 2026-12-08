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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LearningContentCatalog
import com.example.data.UserPreferences
import com.example.model.AppLanguage
import com.example.model.ColorVisionProfile
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.FitSingleLineText
import com.example.ui.components.LanguageSegmentedRow
import com.example.ui.theme.ColorMateAtmosphericBackdrop
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.ui.theme.LocalMidnightUiPalette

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
    val midnight = LocalMidnightUiPalette.current
    val lang = preferences.appLanguage

    val heroScanCard: @Composable () -> Unit = {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                AdaptiveProfileHeroBanner(
                    visionProfile = preferences.visionProfile,
                    effectiveThemeProfile = preferences.effectiveThemeProfile,
                    appLanguage = lang,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (adaptiveWindow.isTwoColumnLandscapeOrTablet) 114.dp else 88.dp)
                )
            }

            // Luminous Light Ice-Blue Scan CTA Card matching reference UI
            Surface(
                onClick = onOpenScan,
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = midnight.cobaltTileBorder.copy(alpha = 0.85f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = midnight.navActivePill.copy(alpha = 0.55f),
                        spotColor = midnight.navActivePill.copy(alpha = 0.55f)
                    )
                    .heightIn(min = 78.dp)
                    .semantics { role = Role.Button }
                    .testTag("home_scan_cta")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(midnight.ctaGradientStart, midnight.ctaGradientEnd)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(58.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // 3 golden spark rays at top-left edge of camera circle
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val spark = midnight.ctaSparkColor
                                val strokePx = 2.4.dp.toPx()
                                drawLine(
                                    color = spark,
                                    start = Offset(size.width * 0.14f, size.height * 0.04f),
                                    end = Offset(size.width * 0.19f, size.height * 0.17f),
                                    strokeWidth = strokePx,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = spark,
                                    start = Offset(size.width * 0.02f, size.height * 0.22f),
                                    end = Offset(size.width * 0.14f, size.height * 0.27f),
                                    strokeWidth = strokePx,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = spark,
                                    start = Offset(size.width * 0.03f, size.height * 0.44f),
                                    end = Offset(size.width * 0.13f, size.height * 0.42f),
                                    strokeWidth = strokePx,
                                    cap = StrokeCap.Round
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = midnight.ctaCircleColor,
                                shadowElevation = 4.dp,
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            FitSingleLineText(
                                text = lang.pickPrimary("ถ่ายภาพ / ตรวจจับสี", "Scan Color & Ripeness"),
                                style = MaterialTheme.typography.titleMedium,
                                color = midnight.ctaContentColor,
                                fontWeight = FontWeight.ExtraBold,
                                minFontSize = 11.5.sp
                            )
                            FitSingleLineText(
                                text = lang.pick(
                                    "สแกนสี • ประเมินความสุกผลไม้",
                                    "Scan Color • Fruit Ripeness Check"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = midnight.ctaSubtextColor,
                                fontWeight = FontWeight.Medium,
                                minFontSize = 9.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = midnight.ctaContentColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(24.dp)
                        )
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
                    subtitleSub = "Color & Fruit",
                    icon = Icons.Rounded.Palette,
                    gradientStart = midnight.cobaltTileStart,
                    gradientEnd = midnight.cobaltTileEnd,
                    borderColor = midnight.cobaltTileBorder,
                    iconBadgeColor = midnight.cobaltIconBg,
                    onClick = onOpenScan,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("menu_scan_color")
                )
                HomeMenuTile(
                    titleMain = lang.pickPrimary("เรียนรู้สี", "Color Learning"),
                    subtitleSub = "ColorADD® Guide ($completedCount/$totalLessons)",
                    icon = Icons.Rounded.School,
                    gradientStart = midnight.copperTileStart,
                    gradientEnd = midnight.copperTileEnd,
                    borderColor = midnight.copperTileBorder,
                    iconBadgeColor = midnight.copperIconBg,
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
                    subtitleSub = if (preferences.confusionAlertEnabled) {
                        "Confusion Pairs"
                    } else {
                        lang.pick("ปิดแจ้งเตือนชั่วคราว", "Alerts Paused")
                    },
                    icon = Icons.Rounded.NotificationsActive,
                    gradientStart = midnight.cobaltTileStart,
                    gradientEnd = midnight.cobaltTileEnd,
                    borderColor = midnight.cobaltTileBorder,
                    iconBadgeColor = midnight.cobaltIconBg,
                    onClick = onOpenColorAlert,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("menu_color_alert")
                )
                HomeMenuTile(
                    titleMain = lang.pickPrimary("ตั้งค่าแอป", "Settings"),
                    subtitleSub = "Voice & Display",
                    icon = Icons.Rounded.Settings,
                    gradientStart = midnight.slateTileStart,
                    gradientEnd = midnight.slateTileEnd,
                    borderColor = midnight.slateTileBorder,
                    iconBadgeColor = midnight.slateIconBg,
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
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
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
                    shape = CircleShape,
                    color = midnight.cobaltIconBg.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    FitSingleLineText(
                        text = lang.pickPrimary("ประวัติการตรวจจับสี", "Scan History"),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        minFontSize = 11.5.sp
                    )
                    FitSingleLineText(
                        text = if (historyCount > 0) {
                            lang.pick(
                                "ดูประวัติการสแกนที่ผ่านมา ($historyCount รายการ)",
                                "View $historyCount saved color scans"
                            )
                        } else {
                            lang.pick(
                                "ดูประวัติการสแกนที่ผ่านมา",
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
                        color = midnight.navActivePill.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                    ) {
                        FitSingleLineText(
                            text = "$historyCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            minFontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    val visionProfileAccordion: @Composable () -> Unit = {
        ExpandableSectionCard(
            title = lang.pickPrimary("โปรไฟล์การมองเห็น", "Vision Profile"),
            subtitle = lang.pickPrimary("ปรับโปรไฟล์และธีมการแสดงผล", "Tap to choose CVD profile & theme"),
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
                            selectedContainerColor = midnight.navActivePill,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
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
            title = lang.pickPrimary("ความเป็นส่วนตัวและความปลอดภัย", "Privacy & Safety"),
            subtitle = lang.pickPrimary("ข้อมูลถูกเก็บในเครื่องของคุณ", "Stored privately on your device"),
            icon = Icons.Rounded.Shield,
            containerColor = MaterialTheme.colorScheme.surface,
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
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        ColorMateAtmosphericBackdrop()

        Column(
            modifier = Modifier
                .widthIn(max = adaptiveWindow.contentMaxWidth)
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = if (adaptiveWindow.isMediumOrExpanded) 24.dp else 16.dp,
                    vertical = 10.dp
                ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Header + Warm Copper Glow Voice Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    FitSingleLineText(
                        text = "ColorMate AI",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        minFontSize = 16.sp
                    )
                    FitSingleLineText(
                        text = lang.pickPrimary(
                            "ผู้ช่วยเรียนรู้สี ColorADD & ความสุกผลไม้",
                            "ColorADD, Fruit Ripeness & Voice Aid"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        minFontSize = 9.5.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (preferences.voiceEnabled) {
                        midnight.voiceOnBg
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (preferences.voiceEnabled) {
                            midnight.voiceOnBorder
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                    ),
                    shadowElevation = if (preferences.voiceEnabled) 6.dp else 0.dp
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
                                Color.White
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        heroScanCard()
                        historyEntryCard()
                        privacyAccordion()
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
    icon: ImageVector,
    gradientStart: Color,
    gradientEnd: Color,
    borderColor: Color,
    iconBadgeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.heightIn(min = 74.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(gradientStart, gradientEnd)
                    )
                )
                .padding(horizontal = 10.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = iconBadgeColor,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = titleMain,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    FitSingleLineText(
                        text = titleMain,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        minFontSize = 8.sp
                    )
                    FitSingleLineText(
                        text = subtitleSub,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        minFontSize = 7.5.sp
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(16.dp)
                )
            }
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
    val midnight = LocalMidnightUiPalette.current

    val baseColor by animateColorAsState(
        targetValue = adaptive.primaryContainer,
        animationSpec = tween(350),
        label = "hero_base"
    )
    val deepWaveColor by animateColorAsState(
        targetValue = midnight.cobaltTileEnd,
        animationSpec = tween(350),
        label = "hero_deep"
    )
    val midWaveColor by animateColorAsState(
        targetValue = if (effectiveThemeProfile == ColorVisionProfile.ACHROMATOPSIA) {
            Color(0xFF9CA3AF)
        } else {
            Color(0xFFEAF2FF)
        },
        animationSpec = tween(350),
        label = "hero_light_wave"
    )
    val blueBandColor by animateColorAsState(
        targetValue = midnight.ctaCircleColor,
        animationSpec = tween(350),
        label = "hero_blue"
    )
    val goldBandColor by animateColorAsState(
        targetValue = adaptive.tertiary,
        animationSpec = tween(350),
        label = "hero_gold"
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

            // Layered sweeping waves matching the reference artwork
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(baseColor, deepWaveColor)
                )
            )

            val crispCreamWave = Path().apply {
                moveTo(0f, h * 0.24f)
                cubicTo(w * 0.22f, h * 0.04f, w * 0.45f, h * 0.68f, w * 0.74f, h * 0.26f)
                cubicTo(w * 0.86f, h * 0.08f, w * 0.94f, 0f, w, 0f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = crispCreamWave, color = midWaveColor)

            val darkSweepWave = Path().apply {
                moveTo(0f, h * 0.46f)
                cubicTo(w * 0.20f, h * 0.26f, w * 0.44f, h * 0.82f, w * 0.72f, h * 0.44f)
                cubicTo(w * 0.86f, h * 0.26f, w * 0.94f, h * 0.14f, w, h * 0.16f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = darkSweepWave, color = Color(0xFF0A1429))

            val cobaltBandWave = Path().apply {
                moveTo(0f, h * 0.64f)
                cubicTo(w * 0.24f, h * 0.46f, w * 0.48f, h * 0.92f, w * 0.76f, h * 0.56f)
                cubicTo(w * 0.88f, h * 0.40f, w * 0.95f, h * 0.30f, w, h * 0.34f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = cobaltBandWave, color = blueBandColor)

            val goldAccentWave = Path().apply {
                moveTo(0f, h * 0.84f)
                cubicTo(w * 0.28f, h * 0.66f, w * 0.56f, h * 1.02f, w * 0.84f, h * 0.70f)
                cubicTo(w * 0.92f, h * 0.60f, w * 0.97f, h * 0.54f, w, h * 0.56f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = goldAccentWave, color = goldBandColor)
        }

        // Left floating dark profile pill
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFF091224).copy(alpha = 0.90f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 10.dp, end = 92.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                FitSingleLineText(
                    text = if (visionProfile == ColorVisionProfile.NONE && effectiveThemeProfile != ColorVisionProfile.NONE) {
                        appLanguage.pickPrimary(
                            "ธีมสายตา: ${effectiveThemeProfile.titleEn}",
                            "Theme: ${effectiveThemeProfile.titleEn}"
                        )
                    } else {
                        appLanguage.pickPrimary(
                            "โปรไฟล์สายตา: ${visionProfile.titleEn}",
                            "Profile: ${visionProfile.titleEn}"
                        )
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    minFontSize = 8.5.sp
                )
            }
        }

        // Right floating 3-dot palette preview pill
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFF091224).copy(alpha = 0.90f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(Color.White, midnight.ctaCircleColor, midnight.ctaSparkColor).forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(swatch)
                    )
                }
            }
        }
    }
}
