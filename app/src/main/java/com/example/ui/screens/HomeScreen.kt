package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Contrast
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
import androidx.compose.ui.unit.dp
import com.example.data.LearningContentCatalog
import com.example.data.UserPreferences
import com.example.model.ColorVisionProfile
import com.example.ui.theme.LocalAdaptiveColors

import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.text.style.TextOverflow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    preferences: UserPreferences,
    onSelectVisionProfile: (ColorVisionProfile) -> Unit,
    onSelectThemeOverride: (ColorVisionProfile?) -> Unit = {},
    onToggleVoice: () -> Unit,
    onOpenScan: () -> Unit,
    onOpenLearning: () -> Unit,
    onOpenColorAlert: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val totalLessons = LearningContentCatalog.lessons.size
    val completedCount = preferences.completedLessons.size
    val adaptiveColors = LocalAdaptiveColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ColorMate AI",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "ผู้ช่วยระบุสีและสัญลักษณ์ ColorADD",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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

            // Compact Quick Vision Profile Selector (fits cleanly on single screen)
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "โปรไฟล์การมองเห็นสี",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = preferences.effectiveThemeProfile.titleEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val quickOptions = listOf(
                            ColorVisionProfile.NONE to "ทั่วไป",
                            ColorVisionProfile.PROTAN to "Protan (แดง)",
                            ColorVisionProfile.DEUTAN to "Deutan (เขียว)",
                            ColorVisionProfile.TRITAN to "Tritan (น้ำเงิน)",
                            ColorVisionProfile.ACHROMATOPSIA to "ทุกสี (ขาว-ดำ)"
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
                                    Text(
                                        text = shortLabel,
                                        style = MaterialTheme.typography.labelMedium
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
                                text = "ธีม:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            val themeChoices = listOf(
                                ColorVisionProfile.NONE to "มาตรฐาน",
                                ColorVisionProfile.PROTAN to "Protan",
                                ColorVisionProfile.DEUTAN to "Deutan",
                                ColorVisionProfile.TRITAN to "Tritan",
                                ColorVisionProfile.ACHROMATOPSIA to "ขาว-ดำ"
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
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Streamlined Adaptive Hero Card + Primary Camera CTA
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column {
                    AdaptiveProfileHeroBanner(
                        visionProfile = preferences.visionProfile,
                        effectiveThemeProfile = preferences.effectiveThemeProfile,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    )

                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenScan,
                            shape = MaterialTheme.shapes.large,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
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
                            Column(horizontalAlignment = Alignment.Start) {
                                Text(
                                    text = "ถ่ายภาพ / ตรวจจับสี",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "กล้อง • แกลเลอรี • ตัวกรองปรับสี & ColorADD",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }
                }
            }

            // 4 Main Menu Grid (compact 2x2 fitting comfortably on a single screen)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeMenuTile(
                        titleTh = "ตรวจจับสี",
                        subtitleEn = "Scan Color",
                        descriptionTh = "กล้อง & ปรับสีช่วยมองเห็น",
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
                        titleTh = "เรียนรู้สี",
                        subtitleEn = "Color Learning",
                        descriptionTh = "เรียนแล้ว $completedCount/$totalLessons บท",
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
                        titleTh = "แจ้งเตือนสีสับสน",
                        subtitleEn = "Color Alert",
                        descriptionTh = if (preferences.confusionAlertEnabled) "เปิดแจ้งเตือนสีเสี่ยงสับสน" else "ปิดแจ้งเตือนชั่วคราว",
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
                        titleTh = "ตั้งค่าแอป",
                        subtitleEn = "Settings",
                        descriptionTh = "เสียง ตัวอักษร & โปรไฟล์",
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

            // Compact Privacy & Accuracy Note
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "ประเมินสีจากพิกเซลและ AI ตามสภาพแสง • ภาพไม่ถูกบันทึกถาวร",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeMenuTile(
    titleTh: String,
    subtitleEn: String,
    descriptionTh: String,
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
        modifier = modifier.heightIn(min = 96.dp)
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
                            contentDescription = titleTh,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleTh,
                        style = MaterialTheme.typography.titleSmall,
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitleEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = descriptionTh,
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

            // Full-bleed gradient base
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(baseColor, softWaveColor)
                )
            )

            // Layer 1: Deep wave ribbon (top-left sweeping down to right)
            val deepPath = Path().apply {
                moveTo(0f, h * 0.28f)
                cubicTo(w * 0.22f, h * 0.05f, w * 0.45f, h * 0.85f, w * 0.72f, h * 0.35f)
                cubicTo(w * 0.84f, h * 0.14f, w * 0.93f, h * 0.0f, w, h * 0.0f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = deepPath, color = deepWaveColor)

            // Layer 2: Mid perceivable wave ribbon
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

            // Layer 3: Accent contrast ribbon (third distinct perceivable hue for the CVD profile)
            val accentPath = Path().apply {
                moveTo(w * 0.24f, h)
                cubicTo(w * 0.40f, h * 0.52f, w * 0.62f, h * 0.94f, w * 0.80f, h * 0.58f)
                cubicTo(w * 0.90f, h * 0.38f, w * 0.96f, h * 0.44f, w, h * 0.52f)
                lineTo(w, h)
                close()
            }
            drawPath(path = accentPath, color = accentWaveColor)

            // Layer 4: Foreground soft highlight wave
            val frontPath = Path().apply {
                moveTo(0f, h * 0.88f)
                cubicTo(w * 0.22f, h * 0.72f, w * 0.46f, h * 1.04f, w * 0.72f, h * 0.80f)
                cubicTo(w * 0.86f, h * 0.68f, w * 0.94f, h * 0.78f, w, h * 0.84f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = frontPath, color = softWaveColor.copy(alpha = 0.92f))
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
        ) {
            val bannerLabel = if (visionProfile == ColorVisionProfile.NONE && effectiveThemeProfile != ColorVisionProfile.NONE) {
                "สายตาปกติ • ธีม ${effectiveThemeProfile.titleEn}"
            } else {
                "โปรไฟล์: ${visionProfile.titleTh}"
            }
            Text(
                text = bannerLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        // Swatch preview pill showing the 3 perceivable colors active in this profile
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(deepWaveColor, midWaveColor, accentWaveColor).forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    )
                }
            }
        }
    }
}
