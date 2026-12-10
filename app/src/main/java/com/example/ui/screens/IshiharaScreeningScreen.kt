package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.color.IshiharaAnswerOption
import com.example.color.IshiharaPlateSpec
import com.example.color.IshiharaRemoteRepository
import com.example.color.IshiharaScreeningEngine
import com.example.color.IshiharaScreeningResult
import com.example.model.AppLanguage
import com.example.model.ColorVisionProfile
import com.example.ui.components.FitSingleLineText
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.ColorMateAtmosphericBackdrop
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.ui.theme.LocalMidnightUiPalette
import com.example.ui.theme.adaptiveSemanticColorsFor

private enum class ScreeningStage {
    INTRO_CHOICE,
    TESTING,
    RESULT
}

@Composable
fun IshiharaScreeningScreen(
    appLanguage: AppLanguage = AppLanguage.THAI,
    startDirectly: Boolean = false,
    isStandalone: Boolean = false,
    optionsShuffler: (List<IshiharaAnswerOption>) -> List<IshiharaAnswerOption> = { it.shuffled() },
    fetchRemotePlateUrls: (suspend () -> Result<Map<String, String>>)? = null,
    onApplyDetectedProfile: (ColorVisionProfile) -> Unit,
    onSkipOrAdjustManually: (ColorVisionProfile?) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val plates = remember { IshiharaScreeningEngine.plates }
    var stage by remember(startDirectly) {
        mutableStateOf(if (startDirectly) ScreeningStage.TESTING else ScreeningStage.INTRO_CHOICE)
    }
    var plateIndex by remember { mutableIntStateOf(0) }
    val responses = remember { mutableStateMapOf<String, String>() }
    var screeningResult by remember { mutableStateOf<IshiharaScreeningResult?>(null) }

    // Randomize answer choice positions whenever entering/restarting a test run
    var shuffledOptionsByPlateId by remember {
        mutableStateOf(IshiharaScreeningEngine.buildRandomizedOptionsMap(plates, optionsShuffler))
    }

    // Fetch real canonical Wikimedia Commons CDN URLs at runtime
    var remoteUrlsByPlateId by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isFetchingCatalog by remember { mutableStateOf(true) }
    var catalogFetchNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(catalogFetchNonce) {
        isFetchingCatalog = true
        val loader = fetchRemotePlateUrls ?: { IshiharaRemoteRepository.fetchPlateImageUrls(plates) }
        val result = loader()
        result.onSuccess { resolved ->
            remoteUrlsByPlateId = resolved
        }
        isFetchingCatalog = false
    }

    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val midnight = LocalMidnightUiPalette.current

    fun resetAndStartTest() {
        responses.clear()
        plateIndex = 0
        screeningResult = null
        shuffledOptionsByPlateId = IshiharaScreeningEngine.buildRandomizedOptionsMap(plates, optionsShuffler)
        stage = ScreeningStage.TESTING
    }

    BackHandler(enabled = stage == ScreeningStage.TESTING && plateIndex > 0) {
        plateIndex -= 1
    }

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
            if (isStandalone && onBack != null) {
                ScreenTopBar(
                    titleTh = appLanguage.pickPrimary(
                        "แบบทดสอบคัดกรองตาบอดสี",
                        "Color Vision Screening"
                    ),
                    subtitleEn = appLanguage.pickPrimary(
                        "ภาพแผ่นทดสอบ Ishihara มาตรฐาน (Wikimedia Commons)",
                        "Standard Online Ishihara Plates (Wikimedia Commons)"
                    ),
                    onBack = onBack
                )
            }

            when (stage) {
                ScreeningStage.INTRO_CHOICE -> {
                    val introHeaderBlock: @Composable () -> Unit = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = midnight.cobaltTileStart,
                                border = BorderStroke(1.dp, midnight.cobaltTileBorder)
                            ) {
                                FitSingleLineText(
                                    text = appLanguage.pickPrimary(
                                        "ขั้นตอนคัดกรองสายตา (ทางเลือกเสริม)",
                                        "Optional Vision Screening"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    minFontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = midnight.cobaltIconBg,
                                    border = BorderStroke(1.dp, midnight.cobaltTileBorder),
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Visibility,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = appLanguage.pickPrimary(
                                            "ต้องการทำแบบทดสอบตาบอดสีเบื้องต้นไหม?",
                                            "Take a quick color vision screening test?"
                                        ),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = appLanguage.pick(
                                            "ดึงภาพแผ่นทดสอบ Ishihara จริงจากอินเทอร์เน็ต (5 ภาพ) พร้อมสุ่มตำแหน่งคำตอบ เพื่อช่วยประเมินแนวโน้ม Protan / Deutan อัตโนมัติ",
                                            "Loads real online Ishihara test plates (5 plates) with randomized choices to screen Protan / Deutan tendencies automatically."
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    val introPreviewAndNotesCard: @Composable () -> Unit = {
                        val previewPlate = plates.first()
                        val previewUrl = remoteUrlsByPlateId[previewPlate.id] ?: previewPlate.fallbackImageUrl
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IshiharaOnlinePlateView(
                                    plate = previewPlate,
                                    imageUrl = previewUrl,
                                    isCatalogFetching = isFetchingCatalog,
                                    appLanguage = appLanguage,
                                    onRetryNetwork = { catalogFetchNonce += 1 },
                                    modifier = Modifier
                                        .size(164.dp)
                                        .testTag("screening_intro_preview_plate")
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = appLanguage.pickPrimary(
                                            "แผ่นภาพจริงจาก Wikimedia Commons • ต้องใช้อินเทอร์เน็ต",
                                            "Real Ishihara plates from Wikimedia Commons • Requires internet"
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = appLanguage.pick(
                                            "หมายเหตุ: แผ่นภาพ Ishihara เน้นคัดกรองแกนแดง–เขียวและภาวะแยกสีจำกัดเบื้องต้น ไม่ใช่การวินิจฉัยทางการแพทย์",
                                            "Note: Standard Ishihara plates screen Red–Green tendencies for app assistance only, not a medical diagnosis."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    val introActionsBlock: @Composable () -> Unit = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { resetAndStartTest() },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = midnight.ctaGradientEnd,
                                    contentColor = midnight.ctaContentColor
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("screening_start_test_button")
                            ) {
                                FitSingleLineText(
                                    text = appLanguage.pickPrimary(
                                        "ทำบททดสอบคัดกรอง (5 ภาพมาตรฐาน)",
                                        "Take Screening Test (5 Plates)"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    minFontSize = 12.sp,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }

                            OutlinedButton(
                                onClick = { onSkipOrAdjustManually(null) },
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("screening_skip_to_setup_button")
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                FitSingleLineText(
                                    text = appLanguage.pickPrimary(
                                        "ข้าม — เลือกโปรไฟล์สายตาเอง",
                                        "Skip — Choose Profile Manually"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    minFontSize = 11.sp,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                        }
                    }

                    if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 1040.dp)
                                .fillMaxSize()
                                .padding(horizontal = 28.dp, vertical = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(28.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
                            ) {
                                introHeaderBlock()
                                introActionsBlock()
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.Center
                            ) {
                                introPreviewAndNotesCard()
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
                            ) {
                                introHeaderBlock()
                                introPreviewAndNotesCard()
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            introActionsBlock()
                        }
                    }
                }

                ScreeningStage.TESTING -> {
                    val plate = plates[plateIndex]
                    val plateImageUrl = remoteUrlsByPlateId[plate.id] ?: plate.fallbackImageUrl
                    val currentOptions = shuffledOptionsByPlateId[plate.id] ?: plate.options
                    val progress = (plateIndex + 1).toFloat() / plates.size.toFloat()

                    val plateHeaderSection: @Composable () -> Unit = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FitSingleLineText(
                                    text = IshiharaScreeningEngine.formatPlateQuestionTitle(plate, appLanguage),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    minFontSize = 11.5.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                if (!isStandalone) {
                                    OutlinedButton(
                                        onClick = { onSkipOrAdjustManually(null) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 36.dp)
                                            .testTag("screening_test_skip_button")
                                    ) {
                                        FitSingleLineText(
                                            text = appLanguage.pickPrimary("ข้าม", "Skip"),
                                            style = MaterialTheme.typography.labelMedium,
                                            minFontSize = 10.sp
                                        )
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                color = midnight.ctaGradientEnd,
                                trackColor = midnight.cobaltIconBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }

                    val plateVisualSection: @Composable () -> Unit = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IshiharaOnlinePlateView(
                                plate = plate,
                                imageUrl = plateImageUrl,
                                isCatalogFetching = isFetchingCatalog,
                                appLanguage = appLanguage,
                                onRetryNetwork = { catalogFetchNonce += 1 },
                                modifier = Modifier
                                    .widthIn(max = 288.dp)
                                    .fillMaxWidth(0.78f)
                                    .aspectRatio(1f)
                                    .testTag("ishihara_plate_canvas")
                            )
                            Text(
                                text = appLanguage.pick(
                                    "แหล่งภาพ: Wikimedia Commons (${plate.wikimediaFileTitle.removePrefix("File:")}) • ปิดโหมดแสงสีฟ้าชั่วคราว",
                                    "Source: Wikimedia Commons (${plate.wikimediaFileTitle.removePrefix("File:")}) • Turn off Night Light"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    val plateOptionsSection: @Composable () -> Unit = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            currentOptions.chunked(2).forEach { rowOptions ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowOptions.forEach { option ->
                                        val isPreviousChoice = responses[plate.id] == option.id
                                        Button(
                                            onClick = {
                                                responses[plate.id] = option.id
                                                if (plateIndex < plates.lastIndex) {
                                                    plateIndex += 1
                                                } else {
                                                    screeningResult = IshiharaScreeningEngine.evaluateResponses(responses.toMap())
                                                    stage = ScreeningStage.RESULT
                                                }
                                            },
                                            shape = RoundedCornerShape(18.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isPreviousChoice) {
                                                    midnight.navActivePill
                                                } else {
                                                    midnight.cobaltTileStart
                                                },
                                                contentColor = Color.White
                                            ),
                                            border = BorderStroke(
                                                width = if (isPreviousChoice) 2.dp else 1.dp,
                                                color = if (isPreviousChoice) midnight.ctaGradientEnd else midnight.cobaltTileBorder
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 58.dp)
                                                .testTag("screening_option_${option.id}")
                                        ) {
                                            FitSingleLineText(
                                                text = appLanguage.pickPrimary(option.labelTh, option.labelEn),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                minFontSize = 10.5.sp
                                            )
                                        }
                                    }
                                }
                            }

                            if (plateIndex > 0) {
                                OutlinedButton(
                                    onClick = { plateIndex -= 1 },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("screening_prev_plate_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    FitSingleLineText(
                                        text = appLanguage.pickPrimary("ย้อนกลับแผ่นภาพก่อนหน้า", "Previous Plate"),
                                        style = MaterialTheme.typography.labelLarge,
                                        minFontSize = 10.5.sp
                                    )
                                }
                            }
                        }
                    }

                    if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 1040.dp)
                                .fillMaxSize()
                                .padding(horizontal = 28.dp, vertical = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(0.95f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                plateVisualSection()
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1.05f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
                            ) {
                                plateHeaderSection()
                                plateOptionsSection()
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            plateHeaderSection()
                            Spacer(modifier = Modifier.weight(1f, fill = false))
                            plateVisualSection()
                            Spacer(modifier = Modifier.weight(1f, fill = false))
                            plateOptionsSection()
                        }
                    }
                }

                ScreeningStage.RESULT -> {
                    val res = screeningResult ?: IshiharaScreeningEngine.evaluateResponses(responses.toMap())
                    val profile = res.recommendedProfile
                    val profileColors = adaptiveSemanticColorsFor(profile, darkTheme = true)

                    val resultHeroCard: @Composable () -> Unit = {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = midnight.cobaltTileStart),
                            border = BorderStroke(1.5.dp, midnight.ctaGradientEnd),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("screening_result_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = profileColors.primary,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = Color.White
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        FitSingleLineText(
                                            text = appLanguage.pickPrimary(
                                                "ผลการคัดกรองสายตาเบื้องต้น",
                                                "Screening Assessment Result"
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = midnight.ctaGradientEnd,
                                            fontWeight = FontWeight.Bold,
                                            minFontSize = 10.sp
                                        )
                                        Text(
                                            text = appLanguage.pickPrimary(profile.titleTh, profile.titleEn),
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = midnight.slateTileStart,
                                    border = BorderStroke(1.dp, midnight.cobaltTileBorder)
                                ) {
                                    FitSingleLineText(
                                        text = appLanguage.pickPrimary(res.confidenceTh, res.confidenceEn),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFE2E8F0),
                                        minFontSize = 9.5.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }

                                Text(
                                    text = appLanguage.pickPrimary(res.summaryTh, res.summaryEn),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }
                    }

                    val diffValueLabel = when (res.differentialAnswerId) {
                        "42" -> appLanguage.pickPrimary("เห็นปกติ (42)", "Normal (42)")
                        "2" -> appLanguage.pickPrimary("แนวโน้ม Protan (เห็น 2)", "Protan clue (2)")
                        "4" -> appLanguage.pickPrimary("แนวโน้ม Deutan (เห็น 4)", "Deutan clue (4)")
                        else -> appLanguage.pickPrimary("มองไม่เห็นทั้งคู่", "Neither visible")
                    }

                    val breakdownCard: @Composable () -> Unit = {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FitSingleLineText(
                                    text = appLanguage.pickPrimary("รายละเอียดผลการคัดกรองรายหมวด", "Plate Breakdown"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    minFontSize = 11.5.sp
                                )
                                ScreeningMetricRow(
                                    label = appLanguage.pickPrimary("แผ่นภาพควบคุม (เลข 12)", "Control Plate (12)"),
                                    value = if (res.controlPassed) {
                                        appLanguage.pickPrimary("ผ่าน (1/1)", "Passed (1/1)")
                                    } else {
                                        appLanguage.pickPrimary("ไม่ผ่าน (0/1)", "Missed (0/1)")
                                    }
                                )
                                ScreeningMetricRow(
                                    label = appLanguage.pickPrimary("แผ่นภาพแกนแดง–เขียว (Red–Green)", "Red–Green Plates"),
                                    value = "${res.redGreenCorrectCount} / ${res.redGreenTotalCount}"
                                )
                                ScreeningMetricRow(
                                    label = appLanguage.pickPrimary("แผ่นจำแนก Protan / Deutan (เลข 42)", "Classification Plate (42)"),
                                    value = diffValueLabel
                                )
                            }
                        }
                    }

                    val resultActionsBlock: @Composable () -> Unit = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onApplyDetectedProfile(profile) },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = midnight.ctaGradientEnd,
                                    contentColor = midnight.ctaContentColor
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("screening_apply_profile_button")
                            ) {
                                FitSingleLineText(
                                    text = if (isStandalone) {
                                        appLanguage.pickPrimary("บันทึกโปรไฟล์นี้", "Save This Profile")
                                    } else {
                                        appLanguage.pickPrimary("ใช้โปรไฟล์นี้และเข้าสู่แอป", "Apply Profile & Continue")
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    minFontSize = 12.sp,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onSkipOrAdjustManually(profile) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("screening_review_manual_button")
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    FitSingleLineText(
                                        text = appLanguage.pickPrimary("ปรับเองก่อน", "Adjust Manually"),
                                        style = MaterialTheme.typography.labelLarge,
                                        minFontSize = 10.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = { resetAndStartTest() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("screening_retake_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    FitSingleLineText(
                                        text = appLanguage.pickPrimary("ทดสอบอีกครั้ง", "Retake"),
                                        style = MaterialTheme.typography.labelLarge,
                                        minFontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }

                    if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 1040.dp)
                                .fillMaxSize()
                                .padding(horizontal = 28.dp, vertical = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
                            ) {
                                resultHeroCard()
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
                            ) {
                                breakdownCard()
                                resultActionsBlock()
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                resultHeroCard()
                                breakdownCard()
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            resultActionsBlock()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IshiharaOnlinePlateView(
    plate: IshiharaPlateSpec,
    imageUrl: String,
    isCatalogFetching: Boolean,
    appLanguage: AppLanguage,
    onRetryNetwork: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var imageReloadKey by remember(plate.id, imageUrl) { mutableIntStateOf(0) }
    val cd = appLanguage.pickPrimary(
        "แผ่นภาพทดสอบตาบอดสีแบบ Ishihara แผ่นที่ ${plate.plateNumber} จาก Wikimedia Commons",
        "Online Ishihara color vision screening plate ${plate.plateNumber} from Wikimedia Commons"
    )

    Surface(
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
        shadowElevation = 8.dp,
        modifier = modifier.semantics { contentDescription = cd }
    ) {
        if (isCatalogFetching && imageUrl.isBlank()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }
        } else {
            val request = remember(imageUrl, imageReloadKey) {
                ImageRequest.Builder(context)
                    .data(imageUrl)
                    .addHeader("User-Agent", IshiharaRemoteRepository.USER_AGENT)
                    .setParameter("retry_nonce", imageReloadKey)
                    .crossfade(true)
                    .build()
            }
            SubcomposeAsyncImage(
                model = request,
                contentDescription = cd,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
                    .clip(CircleShape),
                loading = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = appLanguage.pickPrimary("กำลังโหลดภาพ...", "Loading plate..."),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF475569)
                            )
                        }
                    }
                },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF1F5F9))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = appLanguage.pickPrimary(
                                    "โหลดภาพจากอินเทอร์เน็ตไม่สำเร็จ",
                                    "Could not load online plate"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF334155),
                                textAlign = TextAlign.Center
                            )
                            OutlinedButton(
                                onClick = {
                                    imageReloadKey += 1
                                    onRetryNetwork()
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .heightIn(min = 36.dp)
                                    .testTag("screening_retry_image_button")
                            ) {
                                Text(
                                    text = appLanguage.pickPrimary("ลองใหม่", "Retry"),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun ScreeningMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
