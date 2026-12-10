package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.unit.sp
import com.example.color.ColorBlindnessSimulator
import com.example.color.ColorHighlighterEngine
import com.example.color.DaltonizationEngine
import com.example.color.OfficialSymbolAssetStatus
import com.example.model.AppLanguage
import com.example.model.CameraVisionMode
import com.example.model.ColorAddMapping
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.FruitType
import com.example.ui.components.ColorAddGraphicSymbol
import com.example.ui.components.ColorAddSymbolSection
import com.example.ui.components.ColorSwatchBadge
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.FitSingleLineText
import com.example.ui.components.FruitRipenessCard
import com.example.ui.components.InteractivePhotoCrosshairBox
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.ColorMateAtmosphericBackdrop
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.ui.theme.LocalMidnightUiPalette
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
    highlightTargetColor: ColorFamily = ColorFamily.RED,
    appLanguage: AppLanguage = AppLanguage.THAI,
    selectedFruit: FruitType? = null,
    onSelectFruit: (FruitType?) -> Unit = {},
    onSelectHighlightColor: (ColorFamily) -> Unit = {},
    onSetCameraVisionMode: (CameraVisionMode) -> Unit,
    onSetSeverityLevel: (Float) -> Unit,
    voiceEnabled: Boolean,
    speechRate: Float,
    isSpeaking: Boolean,
    ttsStatusNote: String?,
    resolveAssetStatus: (ColorAddMapping) -> OfficialSymbolAssetStatus,
    onSpeakResult: () -> Unit,
    onSpeakRipeness: () -> Unit = {},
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
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val midnight = LocalMidnightUiPalette.current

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
                titleTh = appLanguage.pickPrimary("ผลการวิเคราะห์สี", "Color Analysis"),
                subtitleEn = appLanguage.pickSecondaryOrNull("ผลวิเคราะห์สีและสัญลักษณ์ ColorADD", "Color Recognition & ColorADD"),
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
                            text = appLanguage.pickPrimary(
                                "ยังไม่มีข้อมูลผลการวิเคราะห์สี",
                                "No color analysis result yet"
                            ),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onScanAgain, modifier = Modifier.heightIn(min = 50.dp)) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(appLanguage.pickPrimary("ไปหน้าสแกนสี", "Go to Scan Color"))
                        }
                    }
                }

                is ResultUiState.Ready -> {
                    val result = resultState.result
                    val bitmap = resultState.bitmap
                    val displayBitmap = remember(bitmap, cameraVisionMode, highlightTargetColor, severityLevel) {
                        if (cameraVisionMode == CameraVisionMode.HIGHLIGHT) {
                            ColorHighlighterEngine.highlightBitmap(
                                source = bitmap,
                                targetFamily = highlightTargetColor,
                                strength = severityLevel
                            )
                        } else {
                            bitmap
                        }
                    }
                    val activeColorFilter = remember(cameraVisionMode, visionProfile, severityLevel) {
                        when (cameraVisionMode) {
                            CameraVisionMode.ORIGINAL,
                            CameraVisionMode.HIGHLIGHT -> null
                            CameraVisionMode.DALTONIZE ->
                                DaltonizationEngine.buildComposeColorFilter(visionProfile, severityLevel)
                            CameraVisionMode.SIMULATE ->
                                ColorBlindnessSimulator.buildComposeColorFilter(visionProfile, severityLevel)
                        }
                    }

                    val photoCrosshairBox: @Composable (androidx.compose.ui.unit.Dp) -> Unit = { maxPhotoHeight ->
                        InteractivePhotoCrosshairBox(
                            bitmap = displayBitmap,
                            normX = resultState.normX,
                            normY = resultState.normY,
                            sampledRgbInt = result.rgbInt,
                            enabled = onResamplePoint != null,
                            isLocked = false,
                            colorFilter = activeColorFilter,
                            contentDescription = "Sampled object: ${result.objectNameEn}",
                            maxHeight = maxPhotoHeight,
                            modifier = Modifier.testTag("result_crosshair_canvas"),
                            onSelectPoint = { nx, ny -> onResamplePoint?.invoke(nx, ny) }
                        )
                    }

                    val heroReadoutHeader: @Composable () -> Unit = {
                        // Hero Color Readout Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ColorSwatchBadge(
                                rgbInt = result.rgbInt,
                                hexCode = result.hexCode,
                                sizeDp = 64
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FitSingleLineText(
                                        text = appLanguage.pickPrimary(result.colorNameTh, result.colorNameEn),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        minFontSize = 15.sp,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    ColorAddGraphicSymbol(
                                        colorKey = result.colorAddMapping.colorKey,
                                        contentDescription = "ColorADD ${result.colorNameEn}",
                                        size = 36.dp,
                                        modifier = Modifier.testTag("result_coloradd_symbol_inline")
                                    )
                                }
                                FitSingleLineText(
                                    text = when (appLanguage) {
                                        AppLanguage.THAI -> "${result.shadeDescriptionTh} • ${result.hexCode}"
                                        AppLanguage.ENGLISH -> "${result.shadeDescriptionEn} • ${result.hexCode}"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    minFontSize = 10.sp
                                )
                            }
                        }

                        // Compact Voice Action Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    if (isSpeaking) onStopSpeaking() else onSpeakResult()
                                },
                                shape = MaterialTheme.shapes.large,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = midnight.ctaGradientEnd,
                                    contentColor = midnight.ctaContentColor
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("result_speak_button")
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.Replay,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                FitSingleLineText(
                                    text = if (isSpeaking) {
                                        appLanguage.pickPrimary("หยุดเสียง", "Stop")
                                    } else {
                                        appLanguage.pickPrimary("ฟังเสียงผลลัพธ์ (${appLanguage.shortBadge})", "Speak (${appLanguage.shortBadge})")
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    minFontSize = 10.sp,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }

                            OutlinedButton(
                                onClick = onToggleVoiceEnabled,
                                shape = MaterialTheme.shapes.large,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (voiceEnabled) midnight.voiceOnBg else MaterialTheme.colorScheme.surface,
                                    contentColor = Color.White
                                ),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (voiceEnabled) midnight.voiceOnBorder else MaterialTheme.colorScheme.outline
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("result_mute_toggle")
                            ) {
                                Icon(
                                    imageVector = if (voiceEnabled) {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeOff
                                    },
                                    contentDescription = appLanguage.pickPrimary(
                                        if (voiceEnabled) "ปิดเสียง" else "เปิดเสียง",
                                        if (voiceEnabled) "Mute" else "Unmute"
                                    ),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                FitSingleLineText(
                                    text = if (voiceEnabled) {
                                        appLanguage.pickPrimary("เปิดเสียง", "ON")
                                    } else {
                                        appLanguage.pickPrimary("ปิดเสียง", "OFF")
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    minFontSize = 10.sp
                                )
                            }
                        }
                    }

                    val filterModeControls: @Composable () -> Unit = {
                        // Compact Filter Mode Chips
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CameraVisionMode.entries.forEach { mode ->
                                val modeIcon = when (mode) {
                                    CameraVisionMode.ORIGINAL -> Icons.Rounded.Image
                                    CameraVisionMode.DALTONIZE -> Icons.Rounded.AutoFixHigh
                                    CameraVisionMode.HIGHLIGHT -> Icons.Rounded.FilterCenterFocus
                                    CameraVisionMode.SIMULATE -> Icons.Rounded.RemoveRedEye
                                }
                                val label = when (mode) {
                                    CameraVisionMode.ORIGINAL -> appLanguage.pickPrimary(mode.labelTh, "Original")
                                    CameraVisionMode.DALTONIZE -> appLanguage.pickPrimary(mode.labelTh, "Color Aid")
                                    CameraVisionMode.HIGHLIGHT -> appLanguage.pickPrimary(mode.labelTh, "Find Color")
                                    CameraVisionMode.SIMULATE -> appLanguage.pickPrimary(mode.labelTh, "Simulate")
                                }
                                FilterChip(
                                    selected = cameraVisionMode == mode,
                                    onClick = { onSetCameraVisionMode(mode) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = modeIcon,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    label = {
                                        val pct = (severityLevel * 100f).roundToInt()
                                        FitSingleLineText(
                                            text = if (mode == CameraVisionMode.ORIGINAL) label else "$label ($pct%)",
                                            style = MaterialTheme.typography.labelMedium,
                                            minFontSize = 9.5.sp
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = midnight.navActivePill,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White
                                    ),
                                    modifier = Modifier.heightIn(min = 36.dp)
                                )
                            }
                        }
                        if (cameraVisionMode == CameraVisionMode.HIGHLIGHT) {
                            HighlightColorSelectorRow(
                                selectedColor = highlightTargetColor,
                                appLanguage = appLanguage,
                                onSelectColor = onSelectHighlightColor
                            )
                        }
                        if (cameraVisionMode != CameraVisionMode.ORIGINAL) {
                            SeverityIntensityControlRow(
                                severityLevel = severityLevel,
                                appLanguage = appLanguage,
                                onChangeSeverity = onSetSeverityLevel
                            )
                        }
                    }

                    val secondaryAnalysisCards: @Composable () -> Unit = {

                        // Secondary details follow below

                        // Show fruit ripeness card only after the user explicitly selects a fruit
                        if (selectedFruit != null && result.fruitRipeness != null) {
                            FruitRipenessCard(
                                assessment = result.fruitRipeness,
                                selectedFruit = selectedFruit,
                                appLanguage = appLanguage,
                                onSelectFruit = onSelectFruit,
                                onSpeakRipeness = onSpeakRipeness
                            )
                        }

                        // Low-Confidence or Lighting Warning (only if needed)
                        if (result.isLowConfidence || result.lightingWarningTh != null) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = adaptiveColors.warningContainer,
                                border = BorderStroke(1.5.dp, adaptiveColors.warning)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = adaptiveColors.warning
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = appLanguage.pickPrimary(
                                                "ผลลัพธ์อาจคลาดเคลื่อน — แนะนำให้ถ่ายภาพใหม่",
                                                "Low Confidence — Consider retaking in brighter light"
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = adaptiveColors.onWarningContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = appLanguage.pick(
                                                result.lightingWarningTh ?: "สภาพแสงหรือเงาทำให้ความมั่นใจต่ำ",
                                                result.lightingWarningEn ?: "Lighting or shadow reduced confidence."
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = adaptiveColors.onWarningContainer
                                        )
                                    }
                                }
                            }
                        }

                        // Accordion 1: Color Details (HEX, RGB, Object, Confidence)
                        ExpandableSectionCard(
                            title = appLanguage.pickPrimary("รายละเอียดค่าสีและวัตถุ", "Color Codes & Object Details"),
                            subtitle = appLanguage.pick(
                                "${result.objectNameTh} • ${result.confidenceLabelTh}",
                                "${result.objectNameEn} • ${result.confidenceLabelEn}"
                            ),
                            summaryBadge = result.hexCode,
                            icon = Icons.Rounded.Palette,
                            initiallyExpanded = false,
                            headerTestTag = "result_details_header"
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    FitSingleLineText(
                                        text = "HEX: ${result.hexCode}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = MonoFontFamily,
                                        minFontSize = 11.sp
                                    )
                                    FitSingleLineText(
                                        text = result.rgbText,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = MonoFontFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        minFontSize = 9.5.sp
                                    )
                                    if (result.labText.isNotBlank()) {
                                        FitSingleLineText(
                                            text = result.labText,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = MonoFontFamily,
                                            color = MaterialTheme.colorScheme.primary,
                                            minFontSize = 9.sp,
                                            modifier = Modifier.testTag("result_lab_text")
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(result.hexCode))
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                appLanguage.pickPrimary(
                                                    "คัดลอกรหัสสี ${result.hexCode} แล้ว",
                                                    "Copied ${result.hexCode}"
                                                )
                                            )
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("copy_hex_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = appLanguage.pickPrimary("คัดลอกรหัส HEX", "Copy HEX"),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    FitSingleLineText(
                                        text = appLanguage.pickPrimary("คัดลอก HEX", "Copy HEX"),
                                        style = MaterialTheme.typography.labelLarge,
                                        minFontSize = 10.sp
                                    )
                                }
                            }

                            val calibrationNote = appLanguage.pick(
                                result.calibrationSummaryTh.orEmpty(),
                                result.calibrationSummaryEn.orEmpty()
                            )
                            if (calibrationNote.isNotBlank()) {
                                Text(
                                    text = calibrationNote,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("result_calibration_summary")
                                )
                            }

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
                                            text = appLanguage.pick(
                                                "วัตถุ: ${result.objectNameTh} (${result.objectNameEn})",
                                                "Object: ${result.objectNameEn}"
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        if (result.analysisNoteTh.isNotBlank() || result.analysisNoteEn.isNotBlank()) {
                                            Text(
                                                text = appLanguage.pick(result.analysisNoteTh, result.analysisNoteEn),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FitSingleLineText(
                                    text = appLanguage.pick(
                                        "ความมั่นใจ: ${result.confidenceLabelTh}",
                                        "Confidence: ${result.confidenceLabelEn}"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (result.isLowConfidence) adaptiveColors.warning else MaterialTheme.colorScheme.primary,
                                    minFontSize = 10.5.sp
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

                            if (!ttsStatusNote.isNullOrBlank()) {
                                Text(
                                    text = "${appLanguage.pickPrimary("ความเร็วเสียง", "Speech rate")}: ${String.format("%.1fx", speechRate)} • $ttsStatusNote",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Accordion 2: Official ColorADD Symbol Breakdown
                        ExpandableSectionCard(
                            title = appLanguage.pickPrimary("อธิบายสัญลักษณ์ ColorADD®", "ColorADD® Symbol Breakdown"),
                            subtitle = appLanguage.pickPrimary(
                                result.colorAddMapping.descriptionTh,
                                result.colorAddMapping.descriptionEn
                            ),
                            summaryBadge = result.colorAddMapping.formulaExpression,
                            icon = Icons.Rounded.VerifiedUser,
                            initiallyExpanded = false,
                            headerTestTag = "result_coloradd_header"
                        ) {
                            ColorAddSymbolSection(
                                mapping = result.colorAddMapping,
                                assetStatus = resolveAssetStatus(result.colorAddMapping),
                                compact = false,
                                appLanguage = appLanguage
                            )
                        }

                        // Accordion 3: Color Confusion Alert (collapsed or expandable with warning accent)
                        result.confusionWarning?.let { warning ->
                            ExpandableSectionCard(
                                title = appLanguage.pickPrimary("แจ้งเตือนคู่สีเสี่ยงสับสน", "Color Confusion Alert"),
                                subtitle = appLanguage.pick(
                                    "แตะเพื่อดูคู่สีที่อาจสับสนและฟังคำเตือน",
                                    "Tap to inspect confusing pairs & listen"
                                ),
                                summaryBadge = warning.profile.titleEn,
                                icon = Icons.Rounded.WarningAmber,
                                containerColor = adaptiveColors.warningContainer,
                                borderColor = adaptiveColors.warning,
                                initiallyExpanded = false,
                                headerTestTag = "result_confusion_header"
                            ) {
                                Text(
                                    text = appLanguage.pick(warning.warningMessageTh, warning.warningMessageEn),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = adaptiveColors.onWarningContainer
                                )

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
                                                    sizeDp = 38
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        FitSingleLineText(
                                                            text = appLanguage.pick(chip.nameTh, chip.nameEn),
                                                            style = MaterialTheme.typography.titleMedium,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            minFontSize = 11.sp,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        ColorAddGraphicSymbol(
                                                            colorKey = chip.colorAddMapping.colorKey,
                                                            contentDescription = "ColorADD ${chip.nameEn}",
                                                            size = 28.dp
                                                        )
                                                    }
                                                    FitSingleLineText(
                                                        text = "ColorADD: ${chip.colorAddMapping.formulaExpression} • ${chip.hexCode}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        minFontSize = 9.5.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = appLanguage.pick(warning.disclaimerTh, warning.disclaimerEn),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = adaptiveColors.onWarningContainer
                                )

                                Button(
                                    onClick = onSpeakConfusionWarning,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = adaptiveColors.warning,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("speak_confusion_alert_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    FitSingleLineText(
                                        text = appLanguage.pickPrimary("ฟังเสียงแจ้งเตือนสีเสี่ยงสับสน", "Speak Confusion Alert"),
                                        style = MaterialTheme.typography.labelLarge,
                                        minFontSize = 10.5.sp,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                            }
                        }

                        // Accordion 4: Accuracy disclaimer
                        ExpandableSectionCard(
                            title = appLanguage.pickPrimary("คำชี้แจงความแม่นยำ", "Accuracy Disclaimer"),
                            subtitle = appLanguage.pickPrimary(
                                "สภาพแสงและกล้องมีผลต่อค่าสี",
                                "Lighting & camera optics may affect colors"
                            ),
                            icon = Icons.Rounded.Info,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            initiallyExpanded = false,
                            headerTestTag = "result_disclaimer_header"
                        ) {
                            Text(
                                text = appLanguage.pick(result.disclaimerTh, result.disclaimerEn),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Bottom Navigation Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onBackHome,
                                shape = MaterialTheme.shapes.large,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = Color.White
                                ),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .testTag("result_home_button")
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                FitSingleLineText(
                                    text = appLanguage.pickPrimary("หน้าหลัก", "Home"),
                                    style = MaterialTheme.typography.labelLarge,
                                    minFontSize = 11.sp,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            Button(
                                onClick = onScanAgain,
                                shape = MaterialTheme.shapes.large,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = midnight.ctaGradientEnd,
                                    contentColor = midnight.ctaContentColor
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .testTag("result_rescan_button")
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                FitSingleLineText(
                                    text = appLanguage.pickPrimary("ถ่ายภาพใหม่", "Scan Again"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    minFontSize = 11.sp,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = adaptiveWindow.contentMaxWidth)
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(0.95f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Card(
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column {
                                        photoCrosshairBox(440.dp)
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            filterModeControls()
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1.05f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Card(
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        heroReadoutHeader()
                                    }
                                }
                                secondaryAnalysisCards()
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Card(
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column {
                                    photoCrosshairBox(if (adaptiveWindow.isMediumOrExpanded) 320.dp else 230.dp)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        heroReadoutHeader()
                                        filterModeControls()
                                    }
                                }
                            }
                            secondaryAnalysisCards()
                        }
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
