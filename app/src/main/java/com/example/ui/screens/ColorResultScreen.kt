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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.color.ColorBlindnessSimulator
import com.example.color.DaltonizationEngine
import com.example.color.OfficialSymbolAssetStatus
import com.example.model.CameraVisionMode
import com.example.model.ColorAddMapping
import com.example.model.ColorVisionProfile
import com.example.ui.components.ColorAddGraphicSymbol
import com.example.ui.components.ColorAddSymbolSection
import com.example.ui.components.ColorSwatchBadge
import com.example.ui.components.InteractivePhotoCrosshairBox
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.ResultUiState
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorResultScreen(
    resultState: ResultUiState,
    visionProfile: ColorVisionProfile,
    cameraVisionMode: CameraVisionMode,
    severityLevel: Float,
    onSetCameraVisionMode: (CameraVisionMode) -> Unit,
    onSetSeverityLevel: (Float) -> Unit,
    voiceEnabled: Boolean,
    speechRate: Float,
    isSpeaking: Boolean,
    ttsStatusNote: String?,
    resolveAssetStatus: (ColorAddMapping) -> OfficialSymbolAssetStatus,
    onSpeakResult: () -> Unit,
    onStopSpeaking: () -> Unit,
    onToggleVoiceEnabled: () -> Unit,
    onSpeakConfusionWarning: () -> Unit,
    onScanAgain: () -> Unit,
    onBackHome: () -> Unit,
    onResamplePoint: ((Float, Float) -> Unit)? = null
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val adaptiveColors = LocalAdaptiveColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScreenTopBar(
                titleTh = "ผลการวิเคราะห์สี",
                subtitleEn = "Color Recognition & ColorADD",
                onBack = onScanAgain
            )

            when (resultState) {
                is ResultUiState.Empty -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "ยังไม่มีข้อมูลผลการวิเคราะห์สี",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onScanAgain, modifier = Modifier.heightIn(min = 50.dp)) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ไปหน้าสแกนสี")
                        }
                    }
                }

                is ResultUiState.Ready -> {
                    val result = resultState.result
                    val bitmap = resultState.bitmap
                    val activeColorFilter = remember(cameraVisionMode, visionProfile, severityLevel) {
                        when (cameraVisionMode) {
                            CameraVisionMode.ORIGINAL -> null
                            CameraVisionMode.DALTONIZE ->
                                DaltonizationEngine.buildComposeColorFilter(visionProfile, severityLevel)
                            CameraVisionMode.SIMULATE ->
                                ColorBlindnessSimulator.buildComposeColorFilter(visionProfile, severityLevel)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Captured Photo Thumbnail with Interactive Crosshair + Original/Daltonize/Simulate toggle
                        Card(
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column {
                                InteractivePhotoCrosshairBox(
                                    bitmap = bitmap,
                                    normX = resultState.normX,
                                    normY = resultState.normY,
                                    sampledRgbInt = result.rgbInt,
                                    enabled = onResamplePoint != null,
                                    isLocked = false,
                                    colorFilter = activeColorFilter,
                                    contentDescription = "ภาพวัตถุที่ตรวจจับสี: ${result.objectNameTh}",
                                    maxHeight = 260.dp,
                                    modifier = Modifier.testTag("result_crosshair_canvas"),
                                    onSelectPoint = { nx, ny -> onResamplePoint?.invoke(nx, ny) }
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (onResamplePoint != null) {
                                        Text(
                                            text = "แตะหรือลากเป้าบนภาพด้านบนเพื่อตรวจสีจุดอื่นในภาพนี้ได้ทันที",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        CameraVisionMode.entries.forEach { mode ->
                                            val modeIcon = when (mode) {
                                                CameraVisionMode.ORIGINAL -> Icons.Rounded.Image
                                                CameraVisionMode.DALTONIZE -> Icons.Rounded.AutoFixHigh
                                                CameraVisionMode.SIMULATE -> Icons.Rounded.RemoveRedEye
                                            }
                                            FilterChip(
                                                selected = cameraVisionMode == mode,
                                                onClick = { onSetCameraVisionMode(mode) },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = modeIcon,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                },
                                                label = {
                                                    val pct = (severityLevel * 100f).roundToInt()
                                                    Text(
                                                        if (mode == CameraVisionMode.ORIGINAL) mode.labelTh else "${mode.labelTh} ($pct%)"
                                                    )
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                                ),
                                                modifier = Modifier.heightIn(min = 38.dp)
                                            )
                                        }
                                    }
                                    if (cameraVisionMode != CameraVisionMode.ORIGINAL) {
                                        Slider(
                                            value = severityLevel,
                                            onValueChange = onSetSeverityLevel,
                                            valueRange = 0.1f..1.0f
                                        )
                                    }
                                }
                            }
                        }

                        // Low-Confidence or Lighting Warning
                        if (result.isLowConfidence || result.lightingWarningTh != null) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = adaptiveColors.warningContainer,
                                border = BorderStroke(1.5.dp, adaptiveColors.warning)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = adaptiveColors.warning
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "ผลลัพธ์อาจคลาดเคลื่อน — แนะนำให้ถ่ายภาพใหม่",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = adaptiveColors.onWarningContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = result.lightingWarningTh
                                                ?: "สภาพแสงหรือเงาทำให้ความมั่นใจในการตรวจจับต่ำ ลองขยับไปในที่แสงสว่างสม่ำเสมอ",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = adaptiveColors.onWarningContainer
                                        )
                                    }
                                }
                            }
                        }

                        // Voice Assistant Bar
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = if (voiceEnabled) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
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
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = {
                                            if (isSpeaking) onStopSpeaking() else onSpeakResult()
                                        },
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 50.dp)
                                            .testTag("result_speak_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.Replay,
                                            contentDescription = null
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isSpeaking) "หยุดเสียง" else "ฟังเสียงผลลัพธ์ / ฟังซ้ำ",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = onToggleVoiceEnabled,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier
                                            .heightIn(min = 50.dp)
                                            .testTag("result_mute_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (voiceEnabled) {
                                                Icons.AutoMirrored.Rounded.VolumeUp
                                            } else {
                                                Icons.AutoMirrored.Rounded.VolumeOff
                                            },
                                            contentDescription = if (voiceEnabled) "ปิดเสียง" else "เปิดเสียง",
                                            tint = if (voiceEnabled) {
                                                MaterialTheme.colorScheme.onTertiaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (voiceEnabled) "เปิดเสียง" else "ปิดเสียง")
                                    }
                                }
                                Text(
                                    text = "ความเร็วเสียง: ${String.format("%.1fx", speechRate)}" +
                                        (ttsStatusNote?.let { " • $it" } ?: ""),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Primary Color Details Card
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    ColorSwatchBadge(
                                        rgbInt = result.rgbInt,
                                        hexCode = result.hexCode,
                                        sizeDp = 72
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = result.colorNameTh,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            ColorAddGraphicSymbol(
                                                colorKey = result.colorAddMapping.colorKey,
                                                contentDescription = "สัญลักษณ์ ColorADD สำหรับ ${result.colorNameTh}",
                                                size = 38.dp,
                                                modifier = Modifier.testTag("result_coloradd_symbol_inline")
                                            )
                                        }
                                        Text(
                                            text = "${result.colorNameEn} • ${result.shadeDescriptionTh}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // HEX + RGB Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "รหัสสี HEX: ${result.hexCode}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontFamily = MonoFontFamily,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = result.rgbText,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = MonoFontFamily,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(result.hexCode))
                                            scope.launch {
                                                snackbarHostState.showSnackbar("คัดลอกรหัสสี ${result.hexCode} แล้ว")
                                            }
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("copy_hex_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = "คัดลอกรหัส HEX",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("คัดลอก HEX")
                                    }
                                }

                                // Object identification separated from color
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Category,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                        Column {
                                            Text(
                                                text = "วัตถุที่ตรวจพบ (แยกจากการวัดสี): ${result.objectNameTh} (${result.objectNameEn})",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                            if (result.analysisNoteTh.isNotBlank()) {
                                                Text(
                                                    text = result.analysisNoteTh,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }
                                        }
                                    }
                                }

                                // Confidence Bar
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "ระดับความมั่นใจ: ${result.confidenceLabelTh}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (result.isLowConfidence) adaptiveColors.warning else MaterialTheme.colorScheme.primary
                                    )
                                    LinearProgressIndicator(
                                        progress = { result.confidence },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = if (result.isLowConfidence) adaptiveColors.warning else adaptiveColors.success
                                    )
                                }
                            }
                        }

                        // Official ColorADD Symbol Section
                        ColorAddSymbolSection(
                            mapping = result.colorAddMapping,
                            assetStatus = resolveAssetStatus(result.colorAddMapping)
                        )

                        // Color Confusion Alert Card (Feature 3)
                        result.confusionWarning?.let { warning ->
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = adaptiveColors.warningContainer),
                                border = BorderStroke(1.5.dp, adaptiveColors.warning)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WarningAmber,
                                            contentDescription = null,
                                            tint = adaptiveColors.warning,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Text(
                                            text = "แจ้งเตือนคู่สีเสี่ยงสับสน",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = adaptiveColors.onWarningContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        text = warning.warningMessageTh,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = adaptiveColors.onWarningContainer
                                    )

                                    // Display each conflicting color separately with its own ColorADD info
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        warning.conflictingColors.forEach { chip ->
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    ColorSwatchBadge(
                                                        rgbInt = chip.rgbInt,
                                                        hexCode = chip.hexCode,
                                                        sizeDp = 42
                                                    )
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Text(
                                                                text = "${chip.nameTh} (${chip.nameEn})",
                                                                style = MaterialTheme.typography.titleMedium,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                modifier = Modifier.weight(1f, fill = false)
                                                            )
                                                            ColorAddGraphicSymbol(
                                                                colorKey = chip.colorAddMapping.colorKey,
                                                                contentDescription = "สัญลักษณ์ ColorADD ${chip.nameTh}",
                                                                size = 28.dp
                                                            )
                                                        }
                                                        Text(
                                                            text = "ColorADD: ${chip.colorAddMapping.formulaExpression} • ${chip.hexCode}",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Text(
                                        text = warning.disclaimerTh,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = adaptiveColors.onWarningContainer
                                    )

                                    Button(
                                        onClick = onSpeakConfusionWarning,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = adaptiveColors.warning,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("speak_confusion_alert_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("ฟังเสียงแจ้งเตือนสีเสี่ยงสับสน")
                                    }
                                }
                            }
                        }

                        // Accuracy disclaimer
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = result.disclaimerTh,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Bottom Navigation Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onBackHome,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .testTag("result_home_button")
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("หน้าหลัก")
                            }
                            Button(
                                onClick = onScanAgain,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .testTag("result_rescan_button")
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ถ่ายภาพใหม่")
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
