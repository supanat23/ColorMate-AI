package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserPreferences
import com.example.ui.components.AppUpdateSection
import com.example.ui.components.ColorAddLicenseGuideDialog
import com.example.ui.components.ScreenTopBar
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
    onSetConfusionAlertEnabled: (Boolean) -> Unit,
    onSetHapticEnabled: (Boolean) -> Unit = {},
    updateState: UpdateCheckUiState = UpdateCheckUiState.Idle,
    onCheckLatestUpdate: (String) -> Unit = {},
    onSaveGithubRepo: (String) -> Unit = {},
    onDismissUpdateDialog: () -> Unit = {},
    onOpenColorAlertSettings: () -> Unit,
    onReopenVisionSetup: () -> Unit = {},
    onTestThaiVoice: () -> Unit,
    onBack: () -> Unit
) {
    var showColorAddDialog by remember { mutableStateOf(false) }

    val fontOptions = listOf(
        0.85f to "เล็ก",
        1.0f to "ปกติ",
        1.2f to "ใหญ่",
        1.4f to "ใหญ่มาก"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScreenTopBar(
            titleTh = "ตั้งค่าแอปพลิเคชัน",
            subtitleEn = "Voice, Typography & Accessibility",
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
            // Vision Profile Shortcut
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "โปรไฟล์การมองเห็นสี",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "ใช้งานอยู่: ${preferences.visionProfile.titleTh}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(
                        onClick = onOpenColorAlertSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_open_color_alert")
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("เปลี่ยนโปรไฟล์การมองเห็นสี")
                    }
                    OutlinedButton(
                        onClick = onReopenVisionSetup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_reopen_onboarding")
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("เปิดหน้าเลือกโปรไฟล์และธีมสีเริ่มต้น")
                    }
                }
            }

            // App Update Checker (GitHub Releases)
            AppUpdateSection(
                savedGithubRepo = preferences.githubRepo,
                updateState = updateState,
                onCheckLatestUpdate = onCheckLatestUpdate,
                onSaveGithubRepo = onSaveGithubRepo,
                onDismissUpdateDialog = onDismissUpdateDialog
            )

            // Voice Assistant Settings
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "ระบบเสียงอ่านภาษาไทย (Voice Assistant)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("เปิดใช้งานเสียงอ่าน", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "ใช้เสียงภาษาไทยอ่านชื่อสีและคำอธิบาย",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
                            Text("อ่านผลลัพธ์อัตโนมัติ", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "พูดผลทันทีเมื่อวิเคราะห์ภาพเสร็จ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
                            Text("ความเร็วในการพูด", style = MaterialTheme.typography.bodyLarge)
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
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = onTestThaiVoice,
                        enabled = preferences.voiceEnabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_test_voice_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ทดสอบเสียงภาษาไทย")
                    }
                }
            }

            // Font Size Settings
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("ขนาดตัวอักษร", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        fontOptions.forEach { (scale, label) ->
                            val isSelected = abs(preferences.fontScale - scale) < 0.05f
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSetFontScale(scale) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.FormatSize,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("font_scale_${label}")
                            )
                        }
                    }
                    Text(
                        text = "ตัวอย่างข้อความ: ColorMate AI ช่วยให้อ่านสีได้ง่ายและชัดเจน",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Confusion Alert Toggle
            Card(
                shape = MaterialTheme.shapes.large,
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("แจ้งเตือนคู่สีเสี่ยงสับสน", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "แสดงคำเตือนเมื่อพบคู่สีเสี่ยงในภาพ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = preferences.confusionAlertEnabled,
                        onCheckedChange = onSetConfusionAlertEnabled,
                        modifier = Modifier.testTag("settings_alert_switch")
                    )
                }
            }

            // Haptic Feedback Toggle
            Card(
                shape = MaterialTheme.shapes.large,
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Vibration, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("การสั่นตอบสนอง (Haptic Feedback)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "สั่นยืนยันการถ่ายภาพ การตรวจจับสี และการเลื่อนเป้า",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = preferences.hapticEnabled,
                        onCheckedChange = onSetHapticEnabled,
                        modifier = Modifier.testTag("settings_haptic_switch")
                    )
                }
            }

            // ColorADD Licensed Pack Status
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("ชุดไฟล์สัญลักษณ์ ColorADD®", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = if (installedOfficialSymbolsCount > 0) {
                            "ติดตั้งไฟล์สัญลักษณ์ที่ได้รับอนุญาตแล้ว $installedOfficialSymbolsCount ไฟล์"
                        } else {
                            "สถานะ: ยังไม่มีชุดไฟล์สัญลักษณ์อย่างเป็นทางการ (ใช้โหมดแสดงสูตรมาตรฐานและคำอธิบายแทน)"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { showColorAddDialog = true },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("วิธีเพิ่มไฟล์สัญลักษณ์ที่ได้รับอนุญาต")
                    }
                }
            }

            // Privacy & About
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("ความเป็นส่วนตัวและความปลอดภัย", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "• ไม่เก็บภาพถ่ายของผู้ใช้ถาวรโดยไม่ได้รับอนุญาต\n• ภาพจะถูกส่งวิเคราะห์ออนไลน์ผ่าน Firebase AI Logic (Gemini Vision) เฉพาะเมื่อผู้ใช้กดวิเคราะห์\n• ไม่จัดเก็บ API Key ไว้ในซอร์สโค้ดฝั่งแอป",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("เกี่ยวกับ ColorMate AI", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "ColorMate AI — \"Every Color Has a Meaning\"\nแอปพลิเคชันช่วยเหลือผู้มีภาวะตาบอดสีสำหรับทุกช่วงวัย รองรับการตรวจจับสีจากพิกเซลและ AI พร้อมระบบสัญลักษณ์ ColorADD® และเสียงอ่านภาษาไทย",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showColorAddDialog) {
        ColorAddLicenseGuideDialog(onDismiss = { showColorAddDialog = false })
    }
}
