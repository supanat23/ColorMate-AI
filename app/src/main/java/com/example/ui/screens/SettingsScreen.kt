package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserPreferences
import com.example.model.AppLanguage
import com.example.ui.components.AppUpdateSection
import com.example.ui.components.ColorAddLicenseGuideDialog
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.FitSingleLineText
import com.example.ui.components.LanguageSegmentedRow
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.ColorMateAtmosphericBackdrop
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.ui.theme.LocalMidnightUiPalette
import com.example.viewmodel.UpdateCheckUiState
import kotlin.math.abs

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    installedOfficialSymbolsCount: Int,
    ttsStatusNote: String?,
    onSetVoiceEnabled: (Boolean) -> Unit,
    onSetAutoSpeakResult: (Boolean) -> Unit,
    onSetSpeechRate: (Float) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSelectAppLanguage: (AppLanguage) -> Unit = {},
    onSetConfusionAlertEnabled: (Boolean) -> Unit,
    onSetHapticEnabled: (Boolean) -> Unit = {},
    updateState: UpdateCheckUiState = UpdateCheckUiState.Idle,
    onCheckLatestUpdate: (String) -> Unit = {},
    onSaveGithubRepo: (String) -> Unit = {},
    onDismissUpdateDialog: () -> Unit = {},
    onOpenColorAlertSettings: () -> Unit,
    onOpenIshiharaScreening: (() -> Unit)? = null,
    onReopenVisionSetup: () -> Unit = {},
    onTestThaiVoice: () -> Unit,
    onBack: () -> Unit
) {
    var showColorAddDialog by remember { mutableStateOf(false) }
    var updateSectionExpanded by remember { mutableStateOf(false) }
    val effectiveUpdateExpanded = updateSectionExpanded || updateState !is UpdateCheckUiState.Idle
    val lang = preferences.appLanguage
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val midnight = LocalMidnightUiPalette.current

    val fontOptions = listOf(
        0.85f to "เล็ก" to "XS",
        1.0f to "ปกติ" to "M",
        1.2f to "ใหญ่" to "L",
        1.4f to "ใหญ่มาก" to "XL"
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
            titleTh = lang.pickPrimary("ตั้งค่าแอปพลิเคชัน", "App Settings"),
            subtitleEn = lang.pickSecondaryOrNull("ภาษา เสียง ตัวอักษร และการแจ้งเตือน", "Language, Voice & Accessibility"),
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
            val languageVoiceSection: @Composable () -> Unit = {
                // 1. Language & Voice Assistant
            ExpandableSectionCard(
                title = lang.pickPrimary("ภาษาและเสียงอ่าน", "Language & Voice"),
                subtitle = lang.pick(
                    "เลือกภาษาไทย / อังกฤษ และความเร็วเสียง",
                    "Thai / English text & voice readout"
                ),
                summaryBadge = lang.shortBadge,
                icon = Icons.Rounded.Translate,
                initiallyExpanded = false,
                headerTestTag = "settings_section_language_voice"
            ) {
                Text(
                    text = lang.pick("ภาษาการแสดงผลและเสียงพูด", "Display & Voice Language"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                LanguageSegmentedRow(
                    selectedLanguage = lang,
                    onSelectLanguage = onSelectAppLanguage,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            lang.pickPrimary("เปิดใช้งานเสียงอ่าน", "Voice Readout"),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            lang.pick("อ่านชื่อสีและความสุกผลไม้ด้วยเสียง", "Speak color names and fruit ripeness"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = preferences.voiceEnabled,
                        onCheckedChange = onSetVoiceEnabled,
                        modifier = Modifier.testTag("settings_voice_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            lang.pickPrimary("อ่านผลลัพธ์อัตโนมัติ", "Auto-Speak Result"),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            lang.pick("พูดผลทันทีเมื่อวิเคราะห์ภาพเสร็จ", "Read aloud right after analysis"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = preferences.autoSpeakResult,
                        onCheckedChange = onSetAutoSpeakResult,
                        enabled = preferences.voiceEnabled,
                        modifier = Modifier.testTag("settings_autospeak_switch")
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            lang.pickPrimary("ความเร็วในการพูด", "Speech Rate"),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = String.format("%.1fx", preferences.speechRate),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = preferences.speechRate,
                        onValueChange = onSetSpeechRate,
                        valueRange = 0.6f..1.6f,
                        steps = 9,
                        enabled = preferences.voiceEnabled,
                        modifier = Modifier.testTag("settings_speech_rate_slider")
                    )
                }

                if (!ttsStatusNote.isNullOrBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = ttsStatusNote,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = onTestThaiVoice,
                    enabled = preferences.voiceEnabled,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = midnight.navActivePill,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_test_voice_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    FitSingleLineText(
                        text = lang.pickPrimary(
                            "ทดสอบเสียง (${lang.shortBadge})",
                            "Test Voice (${lang.shortBadge})"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        minFontSize = 11.sp
                    )
                }
            }
            }

            val visionDisplaySection: @Composable () -> Unit = {
                // 2. Vision Profile & Typography
            ExpandableSectionCard(
                title = lang.pickPrimary("โปรไฟล์สีและขนาดอักษร", "Vision Profile & Font Size"),
                subtitle = lang.pickPrimary(preferences.visionProfile.titleTh, preferences.visionProfile.titleEn),
                summaryBadge = preferences.visionProfile.shortBadge(lang),
                icon = Icons.Rounded.Visibility,
                initiallyExpanded = false,
                headerTestTag = "settings_section_display"
            ) {
                OutlinedButton(
                    onClick = onOpenColorAlertSettings,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_open_color_alert")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    FitSingleLineText(
                        text = lang.pickPrimary("เปลี่ยนโปรไฟล์การมองเห็นสี", "Change Vision Profile"),
                        style = MaterialTheme.typography.labelLarge,
                        minFontSize = 10.5.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                OutlinedButton(
                    onClick = onReopenVisionSetup,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_reopen_onboarding")
                ) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    FitSingleLineText(
                        text = lang.pickPrimary("เปิดหน้าเลือกโปรไฟล์และธีมสีเริ่มต้น", "Reopen Profile & Theme Setup"),
                        style = MaterialTheme.typography.labelLarge,
                        minFontSize = 10.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                if (onOpenIshiharaScreening != null) {
                    OutlinedButton(
                        onClick = onOpenIshiharaScreening,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_open_ishihara_screening")
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        FitSingleLineText(
                            text = lang.pickPrimary(
                                "ทำแบบทดสอบคัดกรองตาบอดสี (Ishihara)",
                                "Take Color Vision Screening (Ishihara)"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            minFontSize = 10.sp,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                Text(
                    text = lang.pickPrimary("ขนาดตัวอักษร", "Text Size"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    fontOptions.forEach { (pair, enLabel) ->
                        val (scale, thLabel) = pair
                        val displayLabel = lang.pickPrimary(thLabel, enLabel)
                        val isSelected = abs(preferences.fontScale - scale) < 0.05f
                        Surface(
                            selected = isSelected,
                            onClick = { onSetFontScale(scale) },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) {
                                midnight.navActivePill
                            } else {
                                Color(0xFF0C162B)
                            },
                            contentColor = if (isSelected) {
                                Color.White
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) midnight.cobaltTileBorder else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .semantics {
                                    role = Role.Tab
                                    selected = isSelected
                                }
                                .testTag("font_scale_${thLabel}")
                        ) {
                            FitSingleLineText(
                                text = displayLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                minFontSize = 9.5.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                Text(
                    text = lang.pick(
                        "ตัวอย่าง: ColorSense AI ช่วยให้อ่านสีได้ชัดเจน",
                        "Preview: ColorSense AI makes color reading effortless"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            }

            val alertsHapticsSection: @Composable () -> Unit = {
                // 3. Alerts & Haptics
            ExpandableSectionCard(
                title = lang.pickPrimary("การแจ้งเตือนและการสั่น", "Alerts & Haptic Feedback"),
                subtitle = lang.pick(
                    "เตือนคู่สีสับสน และการสั่นยืนยันการสแกน",
                    "Confusion alerts & tactile vibration"
                ),
                summaryBadge = if (preferences.hapticEnabled) "ON" else "OFF",
                icon = Icons.Rounded.NotificationsActive,
                initiallyExpanded = false,
                headerTestTag = "settings_section_alerts"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        FitSingleLineText(
                            text = lang.pickPrimary("แจ้งเตือนคู่สีเสี่ยงสับสน", "Confusion Pair Alerts"),
                            style = MaterialTheme.typography.titleSmall,
                            minFontSize = 11.5.sp
                        )
                        Text(
                            lang.pick("แสดงคำเตือนเมื่อพบคู่สีเสี่ยงในภาพ", "Warn when confusing hues appear together"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = preferences.confusionAlertEnabled,
                        onCheckedChange = onSetConfusionAlertEnabled,
                        modifier = Modifier.testTag("settings_alert_switch")
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        FitSingleLineText(
                            text = lang.pickPrimary("การสั่นตอบสนอง (Haptic)", "Haptic Feedback"),
                            style = MaterialTheme.typography.titleSmall,
                            minFontSize = 11.sp
                        )
                        Text(
                            lang.pick("สั่นเฉพาะตอนกดปุ่มและกดถ่ายภาพ", "Vibrate only on button & shutter presses"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = preferences.hapticEnabled,
                        onCheckedChange = onSetHapticEnabled,
                        modifier = Modifier.testTag("settings_haptic_switch")
                    )
                }
            }
            }

            val updateColorAddSection: @Composable () -> Unit = {
                // 4. App Update & ColorADD Pack
            ExpandableSectionCard(
                title = lang.pickPrimary("อัปเดตแอป & สัญลักษณ์ ColorADD®", "App Update & ColorADD®"),
                subtitle = lang.pick(
                    "เช็กเวอร์ชัน GitHub Releases และชุดไฟล์สัญลักษณ์",
                    "Check GitHub Releases & licensed symbol pack"
                ),
                icon = Icons.Rounded.VerifiedUser,
                expanded = effectiveUpdateExpanded,
                onToggleExpand = { updateSectionExpanded = it },
                headerTestTag = "settings_section_update"
            ) {
                AppUpdateSection(
                    savedGithubRepo = preferences.githubRepo,
                    updateState = updateState,
                    onCheckLatestUpdate = onCheckLatestUpdate,
                    onSaveGithubRepo = onSaveGithubRepo,
                    onDismissUpdateDialog = onDismissUpdateDialog
                )

                Text(
                    text = if (installedOfficialSymbolsCount > 0) {
                        lang.pickPrimary(
                            "ติดตั้งไฟล์สัญลักษณ์ที่ได้รับอนุญาตแล้ว $installedOfficialSymbolsCount ไฟล์",
                            "Installed $installedOfficialSymbolsCount licensed ColorADD symbols"
                        )
                    } else {
                        lang.pickPrimary(
                            "ชุดสัญลักษณ์ ColorADD®: ใช้โหมดสูตรมาตรฐาน",
                            "ColorADD® Symbols: Standard geometric formula mode"
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { showColorAddDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    FitSingleLineText(
                        text = lang.pickPrimary("วิธีเพิ่มไฟล์สัญลักษณ์ที่ได้รับอนุญาต", "How to Add Licensed Symbols"),
                        style = MaterialTheme.typography.labelLarge,
                        minFontSize = 10.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
            }

            val privacyAboutSection: @Composable () -> Unit = {
                // 5. Privacy & About
            ExpandableSectionCard(
                title = lang.pickPrimary("ความเป็นส่วนตัวและเกี่ยวกับแอป", "Privacy & About ColorSense AI"),
                subtitle = lang.pick("นโยบายข้อมูลภาพถ่ายและข้อมูลแอป", "Photo privacy & app info"),
                icon = Icons.Rounded.Security,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                initiallyExpanded = false,
                headerTestTag = "settings_section_privacy"
            ) {
                Text(
                    text = lang.pick(
                        "• ไม่เก็บภาพถ่ายของผู้ใช้ถาวรโดยไม่ได้รับอนุญาต\n• ภาพจะถูกส่งวิเคราะห์ออนไลน์ผ่าน Firebase AI Logic (Gemini Vision) เฉพาะเมื่อผู้ใช้กดวิเคราะห์\n• ไม่จัดเก็บ API Key ไว้ในซอร์สโค้ดฝั่งแอป",
                        "• Photos are never permanently stored without consent.\n• Images are analyzed online via Firebase AI Logic only when you tap Analyze.\n• No hardcoded API keys in app source code."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        lang.pickPrimary("เกี่ยวกับ ColorSense AI", "About ColorSense AI"),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Text(
                    text = lang.pick(
                        "ColorSense AI — \"Every Color Has a Meaning\"\nผู้ช่วยสำหรับผู้มีภาวะตาบอดสี รองรับการตรวจจับสี เช็กความสุกผลไม้ สัญลักษณ์ ColorADD® และเสียงอ่านไทย/อังกฤษ",
                        "ColorSense AI — \"Every Color Has a Meaning\"\nColor vision accessibility assistant with pixel & AI color recognition, fruit ripeness check, ColorADD® symbols, and Thai/English voice."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        languageVoiceSection()
                        alertsHapticsSection()
                        privacyAboutSection()
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        visionDisplaySection()
                        updateColorAddSection()
                    }
                }
            } else {
                languageVoiceSection()
                visionDisplaySection()
                alertsHapticsSection()
                updateColorAddSection()
                privacyAboutSection()
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
        }
    }

    if (showColorAddDialog) {
        ColorAddLicenseGuideDialog(
            appLanguage = lang,
            onDismiss = { showColorAddDialog = false }
        )
    }
}
