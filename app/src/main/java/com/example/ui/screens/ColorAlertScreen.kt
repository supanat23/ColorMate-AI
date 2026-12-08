package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.color.ColorAddCatalog
import com.example.color.ColorBlindnessSimulator
import com.example.color.ColorConfusionDetector
import com.example.data.UserPreferences
import com.example.model.AppLanguage
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.ShadeIntensity
import com.example.ui.components.ColorAddGraphicSymbol
import com.example.ui.components.ColorSwatchBadge
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.FitSingleLineText
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.ColorMateAtmosphericBackdrop
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.ui.theme.LocalMidnightUiPalette
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorAlertScreen(
    preferences: UserPreferences,
    onSetConfusionAlertEnabled: (Boolean) -> Unit,
    onSetVisionProfile: (ColorVisionProfile) -> Unit,
    onSetThemeOverride: (ColorVisionProfile?) -> Unit = {},
    onSetSeverityLevel: (Float) -> Unit,
    onSpeakText: (String) -> Unit,
    onSpeakBilingual: ((String, String) -> Unit)? = null,
    onBack: () -> Unit
) {
    val activePairs = ColorConfusionDetector.getReferencePairsForProfile(preferences.visionProfile)
    val adaptiveColors = LocalAdaptiveColors.current
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val midnight = LocalMidnightUiPalette.current
    val lang = preferences.appLanguage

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
            titleTh = lang.pickPrimary("แจ้งเตือนสีเสี่ยงสับสน", "Confusion Alert Profile"),
            subtitleEn = lang.pickSecondaryOrNull("โปรไฟล์ตาบอดสีและคู่สีเสี่ยงสับสน", "Color Confusion Alert Profile"),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = adaptiveWindow.contentMaxWidth)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (adaptiveWindow.isMediumOrExpanded) 24.dp else 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Enable/Disable Master Switch Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = midnight.cobaltIconBg,
                            border = BorderStroke(1.dp, midnight.cobaltTileBorder),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = lang.pickPrimary(
                                    "เปิดใช้งานการแจ้งเตือนสีเสี่ยงสับสน",
                                    "Enable Confusion Pair Alerts"
                                ),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = lang.pick(
                                    "แจ้งเตือนทั้งข้อความและเสียงเมื่อพบคู่สีที่แยกได้ยาก",
                                    "Text and voice alerts when confusing hues co-occur"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = preferences.confusionAlertEnabled,
                        onCheckedChange = onSetConfusionAlertEnabled,
                        modifier = Modifier.testTag("color_alert_master_switch")
                    )
                }
            }

            val profilesSection: @Composable () -> Unit = {
                // Accordion 1: Vision Profile & Intensity Slider
            ExpandableSectionCard(
                title = lang.pickPrimary("โปรไฟล์การมองเห็นสี", "Color Vision Profile"),
                subtitle = lang.pickPrimary(preferences.visionProfile.titleTh, preferences.visionProfile.titleEn),
                summaryBadge = "${(preferences.severityLevel * 100f).roundToInt()}%",
                icon = Icons.Rounded.Visibility,
                initiallyExpanded = false,
                headerTestTag = "alert_profiles_header"
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = adaptiveColors.paletteSummaryTh,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                ColorVisionProfile.entries.forEach { profile ->
                    val isSelected = preferences.visionProfile == profile
                    Card(
                        onClick = { onSetVisionProfile(profile) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                midnight.cobaltTileStart
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) midnight.cobaltTileBorder else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vision_profile_${profile.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSetVisionProfile(profile) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                FitSingleLineText(
                                    text = lang.pickPrimary(profile.titleTh, profile.titleEn),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    minFontSize = 11.5.sp
                                )
                                Text(
                                    text = lang.pick(profile.descriptionTh, profile.descriptionEn),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (preferences.visionProfile == ColorVisionProfile.NONE) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = midnight.slateTileStart),
                        border = BorderStroke(1.dp, midnight.cobaltTileBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = lang.pickPrimary("เลือกธีมสีแอป (สำหรับสายตาปกติ)", "App Theme (Normal Vision)"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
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
                                        onClick = { onSetThemeOverride(themeProf) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (themeProf == ColorVisionProfile.ACHROMATOPSIA) {
                                                    Icons.Rounded.Contrast
                                                } else {
                                                    Icons.Rounded.Palette
                                                },
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            FitSingleLineText(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                minFontSize = 10.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = midnight.navActivePill,
                                            selectedLabelColor = Color.White,
                                            selectedLeadingIconColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        FitSingleLineText(
                            text = lang.pickPrimary("ความเข้มการช่วยปรับสี", "Filter Intensity"),
                            style = MaterialTheme.typography.titleSmall,
                            minFontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "${(preferences.severityLevel * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = preferences.severityLevel,
                    onValueChange = onSetSeverityLevel,
                    valueRange = 0.1f..1.0f,
                    modifier = Modifier.testTag("alert_severity_slider")
                )
            }
            }

            val watchedPairsSection: @Composable () -> Unit = {
                // Accordion 2: Reference Confusion Pairs & Voice Sample
            ExpandableSectionCard(
                title = lang.pickPrimary("คู่สีที่เฝ้าระวังและตัวอย่างเสียง", "Watched Color Pairs & Voice Sample"),
                subtitle = lang.pick(
                    "พบ ${activePairs.size} คู่สีที่มักสับสนสำหรับโปรไฟล์นี้",
                    "${activePairs.size} commonly confused pairs for this profile"
                ),
                summaryBadge = "${activePairs.size}",
                icon = Icons.Rounded.WarningAmber,
                initiallyExpanded = false,
                headerTestTag = "alert_pairs_header"
            ) {
                activePairs.forEach { (first, second) ->
                    val m1 = ColorAddCatalog.resolve(first, ShadeIntensity.STANDARD)
                    val m2 = ColorAddCatalog.resolve(second, ShadeIntensity.STANDARD)
                    val firstRgb = sampleColorInt(first)
                    val secondRgb = sampleColorInt(second)
                    val simFirstRgb = ColorBlindnessSimulator.transformRgbInt(
                        firstRgb,
                        preferences.visionProfile,
                        preferences.severityLevel
                    )
                    val simSecondRgb = ColorBlindnessSimulator.transformRgbInt(
                        secondRgb,
                        preferences.visionProfile,
                        preferences.severityLevel
                    )
                    val pct = (preferences.severityLevel * 100f).roundToInt()

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ColorSwatchBadge(rgbInt = firstRgb, hexCode = "", sizeDp = 30)
                                ColorAddGraphicSymbol(
                                    colorKey = m1.colorKey,
                                    contentDescription = "ColorADD ${first.labelEn}",
                                    size = 28.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    FitSingleLineText(
                                        text = lang.pick(
                                            "${first.labelTh} ↔ ${second.labelTh}",
                                            "${first.labelEn} ↔ ${second.labelEn}"
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        minFontSize = 10.5.sp
                                    )
                                    FitSingleLineText(
                                        text = "ColorADD: [${m1.formulaExpression}] & [${m2.formulaExpression}]",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        minFontSize = 9.5.sp
                                    )
                                }
                                ColorAddGraphicSymbol(
                                    colorKey = m2.colorKey,
                                    contentDescription = "ColorADD ${second.labelEn}",
                                    size = 28.dp
                                )
                                ColorSwatchBadge(rgbInt = secondRgb, hexCode = "", sizeDp = 30)
                            }

                            if (preferences.visionProfile != ColorVisionProfile.NONE) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ColorSwatchBadge(rgbInt = simFirstRgb, hexCode = "", sizeDp = 24)
                                        FitSingleLineText(
                                            text = lang.pickPrimary(
                                                "จำลอง (${preferences.visionProfile.titleEn} $pct%)",
                                                "Simulated (${preferences.visionProfile.titleEn} $pct%)"
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            minFontSize = 9.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        ColorSwatchBadge(rgbInt = simSecondRgb, hexCode = "", sizeDp = 24)
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        val sampleTh = "ตัวอย่างเสียงแจ้งเตือนสำหรับโปรไฟล์ ${preferences.visionProfile.titleEn}: " +
                            "ตรวจพบคู่สีที่อาจแยกแยะได้ยาก กรุณาตรวจสอบรหัส ColorADD เพิ่มเติม"
                        val sampleEn = "Sample alert for ${preferences.visionProfile.titleEn}: " +
                            "Potentially confusing colors detected. Please check ColorADD symbols."
                        if (onSpeakBilingual != null) {
                            onSpeakBilingual(sampleTh, sampleEn)
                        } else {
                            onSpeakText(if (lang == AppLanguage.ENGLISH) sampleEn else sampleTh)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("test_alert_voice_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    FitSingleLineText(
                        text = lang.pickPrimary("ฟังตัวอย่างเสียงแจ้งเตือน", "Test Alert Voice"),
                        style = MaterialTheme.typography.labelLarge,
                        minFontSize = 11.sp
                    )
                }
            }
            }

            val disclaimerSection: @Composable () -> Unit = {
                // Accordion 3: Disclaimer
            ExpandableSectionCard(
                title = lang.pickPrimary("คำชี้แจงสำคัญ", "Important Note"),
                subtitle = lang.pickPrimary("เงื่อนไขการประเมินคู่สีเสี่ยง", "About confusion risk estimation"),
                icon = Icons.Rounded.Info,
                containerColor = adaptiveColors.warningContainer,
                borderColor = adaptiveColors.warning.copy(alpha = 0.5f),
                initiallyExpanded = false,
                headerTestTag = "alert_disclaimer_header"
            ) {
                    Text(
                        text = lang.pick(
                            "การแจ้งเตือนคู่สีเสี่ยงสับสนเป็นการประเมินเบื้องต้นตามโปรไฟล์ที่เลือกเท่านั้น ผู้มีภาวะตาบอดสีแต่ละคนมีความสามารถในการแยกแยะสีและความเข้มแตกต่างกัน",
                            "Confusion alerts are an estimation based on your selected profile. Individual color perception varies."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = adaptiveColors.onWarningContainer
                    )
                }
            }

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
                        profilesSection()
                        disclaimerSection()
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        watchedPairsSection()
                    }
                }
            } else {
                profilesSection()
                watchedPairsSection()
                disclaimerSection()
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
        }
    }
}

private fun sampleColorInt(family: ColorFamily): Int = when (family) {
    ColorFamily.RED -> android.graphics.Color.rgb(217, 45, 32)
    ColorFamily.ORANGE -> android.graphics.Color.rgb(249, 115, 22)
    ColorFamily.YELLOW -> android.graphics.Color.rgb(234, 179, 8)
    ColorFamily.GREEN -> android.graphics.Color.rgb(22, 163, 74)
    ColorFamily.BLUE -> android.graphics.Color.rgb(37, 99, 235)
    ColorFamily.PURPLE -> android.graphics.Color.rgb(124, 58, 237)
    ColorFamily.PINK -> android.graphics.Color.rgb(236, 72, 153)
    ColorFamily.BROWN -> android.graphics.Color.rgb(133, 77, 14)
    ColorFamily.BLACK -> android.graphics.Color.rgb(17, 24, 39)
    ColorFamily.WHITE -> android.graphics.Color.rgb(248, 250, 252)
    ColorFamily.GREY -> android.graphics.Color.rgb(107, 114, 128)
}
