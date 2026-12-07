package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.color.ColorAddCatalog
import com.example.color.ColorBlindnessSimulator
import com.example.color.ColorConfusionDetector
import com.example.data.UserPreferences
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.ShadeIntensity
import com.example.ui.components.ColorAddGraphicSymbol
import com.example.ui.components.ColorSwatchBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.LocalAdaptiveColors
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
    onBack: () -> Unit
) {
    val activePairs = ColorConfusionDetector.getReferencePairsForProfile(preferences.visionProfile)
    val adaptiveColors = LocalAdaptiveColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScreenTopBar(
            titleTh = "แจ้งเตือนสีเสี่ยงสับสน",
            subtitleEn = "Color Confusion Alert Profile",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Enable/Disable Switch Card
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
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
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "เปิดใช้งานการแจ้งเตือนสีเสี่ยงสับสน",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "แจ้งเตือนทั้งข้อความและเสียงเมื่อพบคู่สีที่อาจแยกได้ยากในภาพเดียวกัน",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = preferences.confusionAlertEnabled,
                        onCheckedChange = onSetConfusionAlertEnabled,
                        modifier = Modifier.testTag("color_alert_master_switch")
                    )
                }
            }

            // Profile Selection (also adapts entire app color palette!)
            Text(
                text = "เลือกรูปแบบการมองเห็นสีของคุณ (ปรับสีแอปให้อัตโนมัติ)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = adaptiveColors.paletteSummaryTh,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }

            ColorVisionProfile.entries.forEach { profile ->
                val isSelected = preferences.visionProfile == profile
                Card(
                    onClick = { onSetVisionProfile(profile) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vision_profile_${profile.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSetVisionProfile(profile) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.titleTh,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = profile.descriptionTh,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (preferences.visionProfile == ColorVisionProfile.NONE) {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "เลือกธีมสีแอป (สำหรับสายตาปกติ)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val themeChoices = listOf(
                                ColorVisionProfile.NONE to "มาตรฐาน",
                                ColorVisionProfile.PROTAN to "ธีม Protan",
                                ColorVisionProfile.DEUTAN to "ธีม Deutan",
                                ColorVisionProfile.TRITAN to "ธีม Tritan",
                                ColorVisionProfile.ACHROMATOPSIA to "ธีมขาว-ดำ"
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
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Severity Slider for camera color compensation
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("ระดับความรุนแรง / ความเข้มปรับสีกล้อง", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "${(preferences.severityLevel * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "เลื่อนปรับให้เหมาะกับระดับอาการของคุณ (น้อย = ปรับเบา ๆ, มาก = ปรับแยกสีเข้มข้น)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = preferences.severityLevel,
                        onValueChange = onSetSeverityLevel,
                        valueRange = 0.1f..1.0f,
                        modifier = Modifier.testTag("alert_severity_slider")
                    )
                }
            }

            // Reference Confusion Pairs for the selected profile
            Text(
                text = "ตัวอย่างคู่สีที่เฝ้าระวังสำหรับโปรไฟล์นี้",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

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
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ColorSwatchBadge(
                                rgbInt = firstRgb,
                                hexCode = "",
                                sizeDp = 34
                            )
                            ColorAddGraphicSymbol(
                                colorKey = m1.colorKey,
                                contentDescription = "สัญลักษณ์ ColorADD ${first.labelTh}",
                                size = 30.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${first.labelTh} (${first.labelEn}) ↔ ${second.labelTh} (${second.labelEn})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "ColorADD: [${m1.formulaExpression}] และ [${m2.formulaExpression}]",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ColorAddGraphicSymbol(
                                colorKey = m2.colorKey,
                                contentDescription = "สัญลักษณ์ ColorADD ${second.labelTh}",
                                size = 30.dp
                            )
                            ColorSwatchBadge(
                                rgbInt = secondRgb,
                                hexCode = "",
                                sizeDp = 34
                            )
                        }

                        if (preferences.visionProfile != ColorVisionProfile.NONE) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    ColorSwatchBadge(rgbInt = simFirstRgb, hexCode = "", sizeDp = 28)
                                    Text(
                                        text = "มุมมองจำลอง (${preferences.visionProfile.titleEn} $pct%)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    ColorSwatchBadge(rgbInt = simSecondRgb, hexCode = "", sizeDp = 28)
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    val sampleAlert = "ตัวอย่างเสียงแจ้งเตือนสำหรับโปรไฟล์ ${preferences.visionProfile.titleEn}: " +
                        "ตรวจพบคู่สีที่อาจแยกแยะได้ยาก กรุณาตรวจสอบรหัส ColorADD ของแต่ละสีเพิ่มเติม ทั้งนี้เป็นการประเมินเบื้องต้นเท่านั้น"
                    onSpeakText(sampleAlert)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("test_alert_voice_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("ฟังตัวอย่างเสียงแจ้งเตือน")
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = adaptiveColors.warningContainer,
                border = BorderStroke(1.dp, adaptiveColors.warning.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = adaptiveColors.warning
                    )
                    Text(
                        text = "คำชี้แจงสำคัญ: การแจ้งเตือนคู่สีเสี่ยงสับสนเป็นการประเมินเบื้องต้นตามโปรไฟล์ที่เลือกเท่านั้น ผู้มีภาวะตาบอดสีแต่ละคนมีความสามารถในการแยกแยะสีและความเข้มแตกต่างกัน",
                        style = MaterialTheme.typography.bodyMedium,
                        color = adaptiveColors.onWarningContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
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
