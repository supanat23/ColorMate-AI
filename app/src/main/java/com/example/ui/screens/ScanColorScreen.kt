package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.color.ColorAddCatalog
import com.example.color.ColorBlindnessSimulator
import com.example.color.ColorCalibrationEngine
import com.example.color.ColorComparator
import com.example.color.ColorHighlighterEngine
import com.example.color.DaltonizationEngine
import com.example.color.FruitRipenessAnalyzer
import com.example.color.PixelColorAnalyzer
import com.example.color.rememberAmbientLightReading
import com.example.haptic.AndroidHapticFeedbackPlayer
import com.example.haptic.ScanHapticPattern
import com.example.model.AmbientLightReading
import com.example.model.AmbientLightStatus
import com.example.model.AppLanguage
import com.example.model.CameraVisionMode
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.FruitType
import com.example.model.LightingCondition
import com.example.model.PixelSampleResult
import com.example.model.WhiteBalanceMode
import com.example.model.WhiteCalibrationProfile
import com.example.ui.components.ColorAddGraphicSymbol
import com.example.ui.components.ColorSwatchBadge
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.FitSingleLineText
import com.example.ui.components.FruitSelectorStrip
import com.example.ui.components.InteractivePhotoCrosshairBox
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.drawAdaptiveContrastCrosshair
import com.example.ui.theme.ColorMateAtmosphericBackdrop
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.ui.theme.LocalMidnightUiPalette
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.DualCompareState
import com.example.viewmodel.ScanUiState
import com.example.viewmodel.VolumeCameraAction
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private const val TAG = "ScanColorScreen"

@Composable
fun ScanColorScreen(
    scanState: ScanUiState,
    visionProfile: ColorVisionProfile,
    cameraVisionMode: CameraVisionMode,
    severityLevel: Float,
    highlightTargetColor: ColorFamily = ColorFamily.RED,
    appLanguage: AppLanguage = AppLanguage.THAI,
    selectedFruit: FruitType? = null,
    onSelectFruit: (FruitType?) -> Unit = {},
    dualCompareState: DualCompareState = DualCompareState(),
    onToggleCompareMode: () -> Unit = {},
    onSelectComparePoint: (Boolean) -> Unit = {},
    onSpeakComparison: () -> Unit = {},
    volumeCameraEvents: Flow<VolumeCameraAction> = emptyFlow(),
    hapticEnabled: Boolean = true,
    onPlayHaptic: ((ScanHapticPattern) -> Unit)? = null,
    onSetCameraVisionMode: (CameraVisionMode) -> Unit,
    onSetSeverityLevel: (Float) -> Unit,
    onSelectHighlightColor: (ColorFamily) -> Unit = {},
    onSetVisionProfile: (ColorVisionProfile) -> Unit,
    onBitmapCaptured: (Bitmap, Float, Float) -> Unit,
    onImagePicked: (android.net.Uri) -> Unit,
    onTapSamplePoint: (Float, Float) -> Unit,
    onAnalyzeClicked: () -> Unit,
    onResetToCamera: () -> Unit,
    whiteBalanceMode: WhiteBalanceMode = WhiteBalanceMode.AUTO_GRAY_WORLD,
    whiteCardProfile: WhiteCalibrationProfile? = null,
    isPickingWhiteCard: Boolean = false,
    onToggleAutoWhiteBalance: () -> Unit = {},
    onToggleWhiteCardPickMode: () -> Unit = {},
    onCalibrateWhiteCardRgb: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onClearWhiteCardCalibration: () -> Unit = {},
    onAmbientLuxChanged: (Float?) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val ambientLight = rememberAmbientLightReading(onLuxUpdated = onAmbientLuxChanged)
    val fallbackHapticPlayer = remember(context) { AndroidHapticFeedbackPlayer(context) }
    val triggerHaptic: (ScanHapticPattern) -> Unit = { pattern ->
        if (onPlayHaptic != null) {
            onPlayHaptic(pattern)
        } else {
            fallbackHapticPlayer.play(pattern, hapticEnabled)
        }
    }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedOnce by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCameraPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            permissionDeniedOnce = true
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImagePicked(uri)
        }
    }

    val openGallery = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val openAppSettings: () -> Unit = {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
        Unit
    }

    val adaptiveWindow = LocalAdaptiveWindowLayout.current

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
                titleTh = appLanguage.pickPrimary("ตรวจจับสี", "Scan Color"),
                subtitleEn = appLanguage.pickSecondaryOrNull("ตรวจจับสีและช่วยแยกสี", "Scan Color & Normal-Vision Aid"),
                onBack = onBack
            )

            Box(
                modifier = Modifier
                    .widthIn(max = adaptiveWindow.contentMaxWidth)
                    .fillMaxSize()
                    .padding(horizontal = if (adaptiveWindow.isMediumOrExpanded) 24.dp else 16.dp)
            ) {
            when (scanState) {
                is ScanUiState.LiveCamera -> {
                    LiveCameraSection(
                        hasCameraPermission = hasCameraPermission,
                        permissionDeniedOnce = permissionDeniedOnce,
                        visionProfile = visionProfile,
                        cameraVisionMode = cameraVisionMode,
                        severityLevel = severityLevel,
                        highlightTargetColor = highlightTargetColor,
                        appLanguage = appLanguage,
                        selectedFruit = selectedFruit,
                        ambientLight = ambientLight,
                        whiteBalanceMode = whiteBalanceMode,
                        whiteCardProfile = whiteCardProfile,
                        onToggleAutoWhiteBalance = onToggleAutoWhiteBalance,
                        onCalibrateWhiteCardRgb = onCalibrateWhiteCardRgb,
                        onClearWhiteCardCalibration = onClearWhiteCardCalibration,
                        volumeCameraEvents = volumeCameraEvents,
                        onSetCameraVisionMode = onSetCameraVisionMode,
                        onSetSeverityLevel = onSetSeverityLevel,
                        onSelectHighlightColor = onSelectHighlightColor,
                        onSetVisionProfile = onSetVisionProfile,
                        onPlayHaptic = triggerHaptic,
                        onRequestCameraPermission = {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onOpenAppSettings = openAppSettings,
                        onCaptureBitmap = onBitmapCaptured,
                        onOpenGallery = openGallery
                    )
                }

                is ScanUiState.PreviewCaptured -> {
                    PreviewTargetSection(
                        bitmap = scanState.bitmap,
                        normX = scanState.normX,
                        normY = scanState.normY,
                        pixelSample = scanState.pixelSample,
                        visionProfile = visionProfile,
                        cameraVisionMode = cameraVisionMode,
                        severityLevel = severityLevel,
                        highlightTargetColor = highlightTargetColor,
                        appLanguage = appLanguage,
                        selectedFruit = selectedFruit,
                        dualCompareState = dualCompareState,
                        ambientLight = ambientLight,
                        whiteBalanceMode = whiteBalanceMode,
                        whiteCardProfile = whiteCardProfile,
                        isPickingWhiteCard = isPickingWhiteCard,
                        onToggleAutoWhiteBalance = onToggleAutoWhiteBalance,
                        onToggleWhiteCardPickMode = onToggleWhiteCardPickMode,
                        onClearWhiteCardCalibration = onClearWhiteCardCalibration,
                        onSelectFruit = onSelectFruit,
                        onToggleCompareMode = onToggleCompareMode,
                        onSelectComparePoint = onSelectComparePoint,
                        onSpeakComparison = onSpeakComparison,
                        onSetCameraVisionMode = onSetCameraVisionMode,
                        onSetSeverityLevel = onSetSeverityLevel,
                        onSelectHighlightColor = onSelectHighlightColor,
                        onSetVisionProfile = onSetVisionProfile,
                        onPlayHaptic = triggerHaptic,
                        isAnalyzing = false,
                        errorMessageTh = null,
                        onTapPoint = onTapSamplePoint,
                        onAnalyzeClicked = onAnalyzeClicked,
                        onRetakeClicked = onResetToCamera,
                        onOpenGallery = openGallery
                    )
                }

                is ScanUiState.Analyzing -> {
                    PreviewTargetSection(
                        bitmap = scanState.bitmap,
                        normX = scanState.normX,
                        normY = scanState.normY,
                        pixelSample = scanState.pixelSample,
                        visionProfile = visionProfile,
                        cameraVisionMode = cameraVisionMode,
                        severityLevel = severityLevel,
                        highlightTargetColor = highlightTargetColor,
                        appLanguage = appLanguage,
                        selectedFruit = selectedFruit,
                        dualCompareState = dualCompareState,
                        ambientLight = ambientLight,
                        whiteBalanceMode = whiteBalanceMode,
                        whiteCardProfile = whiteCardProfile,
                        isPickingWhiteCard = false,
                        onToggleAutoWhiteBalance = {},
                        onToggleWhiteCardPickMode = {},
                        onClearWhiteCardCalibration = {},
                        onSelectFruit = {},
                        onToggleCompareMode = {},
                        onSelectComparePoint = {},
                        onSpeakComparison = {},
                        onSetCameraVisionMode = {},
                        onSetSeverityLevel = {},
                        onSelectHighlightColor = {},
                        onSetVisionProfile = {},
                        onPlayHaptic = {},
                        isAnalyzing = true,
                        errorMessageTh = null,
                        onTapPoint = { _, _ -> },
                        onAnalyzeClicked = {},
                        onRetakeClicked = {},
                        onOpenGallery = {}
                    )
                }

                is ScanUiState.Error -> {
                    if (scanState.bitmap != null && scanState.pixelSample != null) {
                        PreviewTargetSection(
                            bitmap = scanState.bitmap,
                            normX = scanState.normX,
                            normY = scanState.normY,
                            pixelSample = scanState.pixelSample,
                            visionProfile = visionProfile,
                            cameraVisionMode = cameraVisionMode,
                            severityLevel = severityLevel,
                            highlightTargetColor = highlightTargetColor,
                            appLanguage = appLanguage,
                            selectedFruit = selectedFruit,
                            dualCompareState = dualCompareState,
                            ambientLight = ambientLight,
                            whiteBalanceMode = whiteBalanceMode,
                            whiteCardProfile = whiteCardProfile,
                            isPickingWhiteCard = isPickingWhiteCard,
                            onToggleAutoWhiteBalance = onToggleAutoWhiteBalance,
                            onToggleWhiteCardPickMode = onToggleWhiteCardPickMode,
                            onClearWhiteCardCalibration = onClearWhiteCardCalibration,
                            onSelectFruit = onSelectFruit,
                            onToggleCompareMode = onToggleCompareMode,
                            onSelectComparePoint = onSelectComparePoint,
                            onSpeakComparison = onSpeakComparison,
                            onSetCameraVisionMode = onSetCameraVisionMode,
                            onSetSeverityLevel = onSetSeverityLevel,
                            onSelectHighlightColor = onSelectHighlightColor,
                            onSetVisionProfile = onSetVisionProfile,
                            onPlayHaptic = triggerHaptic,
                            isAnalyzing = false,
                            errorMessageTh = scanState.messageTh,
                            onTapPoint = onTapSamplePoint,
                            onAnalyzeClicked = onAnalyzeClicked,
                            onRetakeClicked = onResetToCamera,
                            onOpenGallery = openGallery
                        )
                    } else {
                        ScanErrorOnlySection(
                            messageTh = scanState.messageTh,
                            appLanguage = appLanguage,
                            onRetryCamera = onResetToCamera,
                            onOpenGallery = openGallery
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun LiveCameraSection(
    hasCameraPermission: Boolean,
    permissionDeniedOnce: Boolean,
    visionProfile: ColorVisionProfile,
    cameraVisionMode: CameraVisionMode,
    severityLevel: Float,
    highlightTargetColor: ColorFamily,
    appLanguage: AppLanguage,
    selectedFruit: FruitType?,
    ambientLight: AmbientLightReading,
    whiteBalanceMode: WhiteBalanceMode,
    whiteCardProfile: WhiteCalibrationProfile?,
    onToggleAutoWhiteBalance: () -> Unit,
    onCalibrateWhiteCardRgb: (Int, Int, Int) -> Unit,
    onClearWhiteCardCalibration: () -> Unit,
    volumeCameraEvents: Flow<VolumeCameraAction>,
    onSetCameraVisionMode: (CameraVisionMode) -> Unit,
    onSetSeverityLevel: (Float) -> Unit,
    onSelectHighlightColor: (ColorFamily) -> Unit,
    onSetVisionProfile: (ColorVisionProfile) -> Unit,
    onPlayHaptic: (ScanHapticPattern) -> Unit,
    onRequestCameraPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onCaptureBitmap: (Bitmap, Float, Float) -> Unit,
    onOpenGallery: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var cameraErrorMessage by remember { mutableStateOf<String?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var isFlashlightOn by remember { mutableStateOf(false) }
    var isTakingPhoto by remember { mutableStateOf(false) }
    var useFrontCamera by remember { mutableStateOf(false) }
    var hasBackCamera by remember { mutableStateOf(true) }
    var hasFrontCamera by remember { mutableStateOf(false) }
    var isLiveAnalysisActive by remember { mutableStateOf(true) }
    var focusRingCenter by remember { mutableStateOf<Offset?>(null) }

    var liveFilteredFrame by remember { mutableStateOf<Bitmap?>(null) }
    var latestRawFrame by remember { mutableStateOf<Bitmap?>(null) }
    var liveCenterSample by remember { mutableStateOf<PixelSampleResult?>(null) }

    var isFrozen by remember { mutableStateOf(false) }
    var frozenRawBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var frozenNormX by remember { mutableStateOf(0.5f) }
    var frozenNormY by remember { mutableStateOf(0.5f) }
    var frozenSample by remember { mutableStateOf<PixelSampleResult?>(null) }
    var viewfinderSize by remember { mutableStateOf(IntSize.Zero) }

    val isFilteredMode = cameraVisionMode != CameraVisionMode.ORIGINAL
    val latestMode by rememberUpdatedState(cameraVisionMode)
    val latestProfile by rememberUpdatedState(visionProfile)
    val latestSeverity by rememberUpdatedState(severityLevel)
    val latestHighlightColor by rememberUpdatedState(highlightTargetColor)
    val latestIsFrozen by rememberUpdatedState(isFrozen)
    val latestUseFront by rememberUpdatedState(useFrontCamera)
    val latestWbMode by rememberUpdatedState(whiteBalanceMode)
    val latestWhiteCard by rememberUpdatedState(whiteCardProfile)
    val latestAmbientLux by rememberUpdatedState(ambientLight.lux)

    val captureExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose { captureExecutor.shutdownNow() }
    }

    LaunchedEffect(focusRingCenter) {
        if (focusRingCenter != null) {
            delay(900L)
            focusRingCenter = null
        }
    }

    val activeFilterForFrozen = remember(cameraVisionMode, visionProfile, severityLevel) {
        when (cameraVisionMode) {
            CameraVisionMode.ORIGINAL,
            CameraVisionMode.HIGHLIGHT -> null
            CameraVisionMode.DALTONIZE ->
                DaltonizationEngine.buildComposeColorFilter(visionProfile, severityLevel)
            CameraVisionMode.SIMULATE ->
                ColorBlindnessSimulator.buildComposeColorFilter(visionProfile, severityLevel)
        }
    }

    val frozenHighlightedBitmap = remember(frozenRawBitmap, cameraVisionMode, highlightTargetColor, severityLevel) {
        val raw = frozenRawBitmap
        if (raw != null && cameraVisionMode == CameraVisionMode.HIGHLIGHT) {
            ColorHighlighterEngine.highlightBitmap(
                source = raw,
                targetFamily = highlightTargetColor,
                strength = severityLevel
            )
        } else {
            null
        }
    }

    LaunchedEffect(cameraVisionMode) {
        if (cameraVisionMode == CameraVisionMode.ORIGINAL) {
            liveFilteredFrame = null
        }
    }

    LaunchedEffect(isFrozen, frozenRawBitmap, whiteBalanceMode, whiteCardProfile, ambientLight.lux) {
        val frozenBmp = frozenRawBitmap
        if (isFrozen && frozenBmp != null) {
            val gains = ColorCalibrationEngine.resolveEffectiveGains(
                mode = whiteBalanceMode,
                whiteCard = whiteCardProfile,
                bitmap = frozenBmp
            )
            frozenSample = PixelColorAnalyzer.analyzeCenterPatchQuick(
                bitmap = frozenBmp,
                normalizedX = frozenNormX,
                normalizedY = frozenNormY,
                gains = gains,
                ambientLux = ambientLight.lux
            )
        }
    }

    LaunchedEffect(boundCamera, isFlashlightOn, hasFlashUnit) {
        if (hasFlashUnit) {
            try {
                boundCamera?.cameraControl?.enableTorch(isFlashlightOn)
            } catch (e: Exception) {
                Log.w(TAG, "Torch toggle failed", e)
            }
        }
    }

    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val currentHasCameraPermission by rememberUpdatedState(hasCameraPermission)
    val currentPermissionDeniedOnce by rememberUpdatedState(permissionDeniedOnce)
    val currentVisionProfile by rememberUpdatedState(visionProfile)
    val currentCameraVisionMode by rememberUpdatedState(cameraVisionMode)
    val currentSeverityLevel by rememberUpdatedState(severityLevel)
    val currentAppLanguage by rememberUpdatedState(appLanguage)
    val currentSelectedFruit by rememberUpdatedState(selectedFruit)
    val currentOnPlayHaptic by rememberUpdatedState(onPlayHaptic)
    val currentOnRequestCameraPermission by rememberUpdatedState(onRequestCameraPermission)
    val currentOnOpenAppSettings by rememberUpdatedState(onOpenAppSettings)

    val viewfinderCard = remember {
        movableContentOf<Modifier> { cardModifier ->
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1320)),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = cardModifier
            ) {
                fun updateFrozenPoint(offset: Offset) {
                    val bmp = frozenRawBitmap ?: return
                    if (viewfinderSize.width > 0 && viewfinderSize.height > 0) {
                        val nx = (offset.x / viewfinderSize.width.toFloat()).coerceIn(0.01f, 0.99f)
                        val ny = (offset.y / viewfinderSize.height.toFloat()).coerceIn(0.01f, 0.99f)
                        val gains = ColorCalibrationEngine.resolveEffectiveGains(
                            mode = latestWbMode,
                            whiteCard = latestWhiteCard,
                            bitmap = bmp
                        )
                        val nextSample = PixelColorAnalyzer.analyzeCenterPatchQuick(
                            bitmap = bmp,
                            normalizedX = nx,
                            normalizedY = ny,
                            gains = gains,
                            ambientLux = latestAmbientLux
                        )
                        frozenNormX = nx
                        frozenNormY = ny
                        frozenSample = nextSample
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { viewfinderSize = it }
                        .pointerInput(isFrozen, frozenRawBitmap, boundCamera, currentHasCameraPermission) {
                            if (!currentHasCameraPermission) return@pointerInput
                            detectTapGestures { offset ->
                                if (isFrozen && frozenRawBitmap != null) {
                                    updateFrozenPoint(offset)
                                } else if (!isFrozen && viewfinderSize.width > 0 && viewfinderSize.height > 0) {
                                    focusRingCenter = offset
                                    boundCamera?.let { cam ->
                                        try {
                                            val factory = previewView.meteringPointFactory
                                            val point = factory.createPoint(offset.x, offset.y)
                                            val action = FocusMeteringAction.Builder(
                                                point,
                                                FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                                            )
                                                .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                                .build()
                                            cam.cameraControl.startFocusAndMetering(action)
                                        } catch (e: Exception) {
                                            Log.w(TAG, "Tap-to-focus failed", e)
                                        }
                                    }
                                }
                            }
                        }
                        .pointerInput(isFrozen, frozenRawBitmap) {
                            if (isFrozen && frozenRawBitmap != null) {
                                detectDragGestures(
                                    onDragStart = { startOffset -> updateFrozenPoint(startOffset) },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        updateFrozenPoint(change.position)
                                    }
                                )
                            }
                        }
                ) {
                    if (currentHasCameraPermission && cameraErrorMessage == null) {
                        DisposableEffect(lifecycleOwner, useFrontCamera) {
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                        val mainExecutor = ContextCompat.getMainExecutor(context)
                        val analysisExecutor = Executors.newSingleThreadExecutor()
                        var boundProvider: ProcessCameraProvider? = null

                        cameraProviderFuture.addListener({
                            try {
                                val provider = cameraProviderFuture.get()
                                boundProvider = provider

                                val backAvailable = provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                                val frontAvailable = provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                                hasBackCamera = backAvailable
                                hasFrontCamera = frontAvailable

                                if (!backAvailable && !frontAvailable) {
                                    cameraErrorMessage = "ไม่พบฮาร์ดแวร์กล้องในอุปกรณ์นี้ คุณสามารถเลือกรูปภาพจากแกลเลอรีเพื่อสแกนสีได้"
                                    return@addListener
                                }

                                val effectiveFront = when {
                                    useFrontCamera && frontAvailable -> true
                                    !backAvailable && frontAvailable -> true
                                    else -> false
                                }
                                if (effectiveFront != useFrontCamera) {
                                    useFrontCamera = effectiveFront
                                }

                                val selector = if (effectiveFront) {
                                    CameraSelector.DEFAULT_FRONT_CAMERA
                                } else {
                                    CameraSelector.DEFAULT_BACK_CAMERA
                                }

                                val resolutionSelector = ResolutionSelector.Builder()
                                    .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                                    .build()

                                val preview = Preview.Builder()
                                    .setResolutionSelector(resolutionSelector)
                                    .build()
                                    .also { it.surfaceProvider = previewView.surfaceProvider }

                                val capture = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .setResolutionSelector(resolutionSelector)
                                    .build()
                                imageCapture = capture

                                val analysis = ImageAnalysis.Builder()
                                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .setResolutionSelector(resolutionSelector)
                                    .build()

                                analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                                    try {
                                        if (latestIsFrozen) {
                                            return@setAnalyzer
                                        }
                                        val oriented = imageProxyToOrientedBitmap(
                                            image = imageProxy,
                                            mirrorHorizontally = latestUseFront
                                        )
                                        val liveGains = ColorCalibrationEngine.resolveEffectiveGains(
                                            mode = latestWbMode,
                                            whiteCard = latestWhiteCard,
                                            bitmap = oriented
                                        )
                                        val sample = PixelColorAnalyzer.analyzeCenterPatchQuick(
                                            bitmap = oriented,
                                            normalizedX = 0.5f,
                                            normalizedY = 0.5f,
                                            gains = liveGains,
                                            ambientLux = latestAmbientLux
                                        )
                                        val mode = latestMode
                                        val transformed = if (mode != CameraVisionMode.ORIGINAL) {
                                            val previewInput = scaleDownForAnalysis(oriented, 640)
                                            when (mode) {
                                                CameraVisionMode.DALTONIZE -> DaltonizationEngine.applyToBitmap(
                                                    source = previewInput,
                                                    profile = latestProfile,
                                                    severity = latestSeverity
                                                )
                                                CameraVisionMode.HIGHLIGHT -> ColorHighlighterEngine.highlightBitmap(
                                                    source = previewInput,
                                                    targetFamily = latestHighlightColor,
                                                    strength = latestSeverity
                                                )
                                                CameraVisionMode.SIMULATE -> ColorBlindnessSimulator.transformBitmap(
                                                    source = previewInput,
                                                    profile = latestProfile,
                                                    severity = latestSeverity
                                                )
                                                CameraVisionMode.ORIGINAL -> null
                                            }
                                        } else {
                                            null
                                        }
                                        mainExecutor.execute {
                                            if (!latestIsFrozen) {
                                                latestRawFrame = oriented
                                                liveCenterSample = sample
                                                liveFilteredFrame = transformed
                                            }
                                        }
                                    } catch (e: Exception) {
                                        Log.e(TAG, "Frame analysis/transform failed", e)
                                    } finally {
                                        imageProxy.close()
                                    }
                                }

                                provider.unbindAll()

                                val camera = try {
                                    isLiveAnalysisActive = true
                                    provider.bindToLifecycle(
                                        lifecycleOwner,
                                        selector,
                                        preview,
                                        analysis,
                                        capture
                                    )
                                } catch (threeUseCaseError: Exception) {
                                    Log.w(TAG, "Device restricted to 2 use-cases, falling back to Preview + ImageCapture", threeUseCaseError)
                                    isLiveAnalysisActive = false
                                    provider.unbindAll()
                                    provider.bindToLifecycle(
                                        lifecycleOwner,
                                        selector,
                                        preview,
                                        capture
                                    )
                                }

                                boundCamera = camera
                                cameraErrorMessage = null
                                hasFlashUnit = camera.cameraInfo.hasFlashUnit()
                                if (!hasFlashUnit) {
                                    isFlashlightOn = false
                                } else if (isFlashlightOn) {
                                    camera.cameraControl.enableTorch(true)
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "CameraX binding failed", e)
                                cameraErrorMessage = "ไม่สามารถเปิดกล้องได้ (${e.localizedMessage ?: "ไม่ทราบสาเหตุ"}) คุณสามารถเลือกรูปจากแกลเลอรีแทนได้"
                            }
                        }, mainExecutor)

                        onDispose {
                            try {
                                boundCamera?.cameraControl?.enableTorch(false)
                            } catch (_: Exception) {
                            }
                            boundCamera = null
                            boundProvider?.unbindAll()
                            analysisExecutor.shutdownNow()
                        }
                    }

                    val frozenFrame = frozenRawBitmap
                    val showFrozenOverlay = isFrozen && frozenFrame != null
                    val filteredFrame = liveFilteredFrame
                    val showLiveFilteredOverlay = !showFrozenOverlay && isFilteredMode && filteredFrame != null

                    // Always keep PreviewView mounted & active so CameraX AE/AF stays healthy and mode switches are instant
                    AndroidView(
                        factory = { previewView },
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (showFrozenOverlay || showLiveFilteredOverlay) 0f else 1f)
                    )

                    if (showFrozenOverlay && frozenFrame != null) {
                        val displayFrozen = frozenHighlightedBitmap ?: frozenFrame
                        Image(
                            bitmap = displayFrozen.asImageBitmap(),
                            contentDescription = "ภาพที่ล็อกหน้าจอไว้สำหรับวัดสี",
                            contentScale = ContentScale.Crop,
                            colorFilter = activeFilterForFrozen,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (showLiveFilteredOverlay && filteredFrame != null) {
                        Image(
                            bitmap = filteredFrame.asImageBitmap(),
                            contentDescription = when (currentCameraVisionMode) {
                                CameraVisionMode.SIMULATE -> "ภาพจำลองการมองเห็นของภาวะตาบอดสี"
                                CameraVisionMode.HIGHLIGHT -> "ภาพเน้นเฉพาะสีที่ต้องการค้นหา"
                                else -> "ภาพกล้องที่ปรับสีให้ใกล้เคียงการมองเห็นคนปกติ"
                            },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Dynamic Luminance-Contrast Crosshair (adapts white/black polarity to target area)
                    val activeSample = if (isFrozen) frozenSample else liveCenterSample
                    val activeRgb = activeSample?.rgbInt ?: 0xFF808080.toInt()
                    val targetNormX = if (isFrozen) frozenNormX else 0.5f
                    val targetNormY = if (isFrozen) frozenNormY else 0.5f

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * targetNormX
                        val cy = size.height * targetNormY
                        drawAdaptiveContrastCrosshair(
                            center = Offset(cx, cy),
                            sampledRgbInt = activeRgb,
                            showAimBox = !isFrozen,
                            ringRadius = 22f
                        )
                        if (!isFrozen) {
                            focusRingCenter?.let { focusPos ->
                                drawCircle(
                                    color = Color.Black.copy(alpha = 0.7f),
                                    radius = 34f,
                                    center = focusPos,
                                    style = Stroke(width = 6f)
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 34f,
                                    center = focusPos,
                                    style = Stroke(width = 2.5f)
                                )
                            }
                        }
                    }

                    // Top status pill + Switch Camera button (when both front/back exist)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            val pct = (currentSeverityLevel * 100f).roundToInt()
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFrozen) Icons.Rounded.Lock else Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                FitSingleLineText(
                                    text = when {
                                        isFrozen -> currentAppLanguage.pickPrimary(
                                            "ล็อกภาพอยู่ • แตะหรือลากเพื่อเลื่อนเป้า",
                                            "Frozen • Tap or drag target"
                                        )
                                        !isLiveAnalysisActive -> currentAppLanguage.pickPrimary(
                                            "กด \"ถ่ายภาพ\" เพื่อเลือกจุดวัดสีบนภาพ",
                                            "Tap Capture to pick a color point"
                                        )
                                        currentCameraVisionMode == CameraVisionMode.ORIGINAL -> currentAppLanguage.pickPrimary(
                                            "เล็งเป้าหรือแตะเพื่อโฟกัส • กดถ่ายภาพเพื่อเลือกจุดอิสระ",
                                            "Aim or tap to focus • Capture to inspect"
                                        )
                                        currentCameraVisionMode == CameraVisionMode.DALTONIZE -> currentAppLanguage.pickPrimary(
                                            "โหมดช่วยแยกสี (${currentVisionProfile.titleEn} • $pct%)",
                                            "Daltonize Aid (${currentVisionProfile.titleEn} • $pct%)"
                                        )
                                        currentCameraVisionMode == CameraVisionMode.HIGHLIGHT -> currentAppLanguage.pickPrimary(
                                            "เน้นสี: ${highlightTargetColor.labelTh} ($pct%)",
                                            "Find: ${highlightTargetColor.labelEn} ($pct%)"
                                        )
                                        else -> currentAppLanguage.pickPrimary(
                                            "จำลองมุมมองตาบอดสี (${currentVisionProfile.titleEn} • $pct%)",
                                            "CVD Simulation (${currentVisionProfile.titleEn} • $pct%)"
                                        )
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    minFontSize = 9.5.sp,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                        }

                        if (hasBackCamera && hasFrontCamera && !isFrozen) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                            ) {
                                IconButton(
                                    onClick = {
                                        currentOnPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                                        isFlashlightOn = false
                                        useFrontCamera = !useFrontCamera
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("switch_camera_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cameraswitch,
                                        contentDescription = currentAppLanguage.pickPrimary(
                                            "สลับกล้องหน้าหรือกล้องหลัง",
                                            "Switch camera"
                                        ),
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Live everyday color readout badge inside bottom of viewfinder
                    if (activeSample != null) {
                        val activeMapping = remember(activeSample.estimatedFamily, activeSample.estimatedShade) {
                            ColorAddCatalog.resolve(activeSample.estimatedFamily, activeSample.estimatedShade)
                        }
                        val liveFruitAssessment = remember(currentSelectedFruit, activeSample) {
                            currentSelectedFruit?.let { FruitRipenessAnalyzer.evaluate(it, activeSample, isManualSelection = true) }
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Black.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp)
                                .testTag("live_crosshair_readout")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ColorSwatchBadge(
                                    rgbInt = activeSample.rgbInt,
                                    hexCode = activeSample.hexCode,
                                    sizeDp = 28
                                )
                                Column(modifier = Modifier.weight(1f, fill = false)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FitSingleLineText(
                                            text = currentAppLanguage.pickPrimary(
                                                activeSample.estimatedNameTh,
                                                activeSample.estimatedNameEn
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            minFontSize = 11.sp,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        ColorAddGraphicSymbol(
                                            colorKey = activeMapping.colorKey,
                                            contentDescription = "ColorADD ${activeMapping.baseColorEn}",
                                            size = 24.dp,
                                            modifier = Modifier.testTag("live_coloradd_symbol")
                                        )
                                    }
                                    FitSingleLineText(
                                        text = "${activeSample.estimatedNameEn} • ${activeSample.hexCode} • L*${activeSample.labL.roundToInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = MonoFontFamily,
                                        color = Color.White.copy(alpha = 0.85f),
                                        minFontSize = 9.sp
                                    )
                                    liveFruitAssessment?.let { ripeness ->
                                        FitSingleLineText(
                                            text = currentAppLanguage.pick(ripeness.statusSummaryTh, ripeness.statusSummaryEn),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFFDE047),
                                            fontWeight = FontWeight.SemiBold,
                                            minFontSize = 9.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = cameraErrorMessage ?: currentAppLanguage.pickPrimary(
                                "ต้องการสิทธิ์การใช้กล้องเพื่อถ่ายภาพตรวจจับสี",
                                "Camera permission is needed to scan colors"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = currentAppLanguage.pickPrimary(
                                "หากไม่ต้องการเปิดกล้อง สามารถเลือกรูปภาพจาก Gallery เพื่อวิเคราะห์สีและเลื่อนเป้า Crosshair ได้ทันที",
                                "Or pick a photo from your gallery to inspect colors immediately."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        if (cameraErrorMessage == null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { currentOnRequestCameraPermission() },
                                modifier = Modifier
                                    .heightIn(min = 50.dp)
                                    .testTag("grant_camera_permission_button")
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(currentAppLanguage.pickPrimary("อนุญาตใช้งานกล้อง", "Allow Camera"))
                            }
                            if (currentPermissionDeniedOnce) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { currentOnOpenAppSettings() },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.Settings, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(currentAppLanguage.pickPrimary("เปิดหน้าตั้งค่าสิทธิ์", "Open Settings"))
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }

    val performToggleFreeze: () -> Unit = {
        if (isFrozen) {
            isFrozen = false
            frozenRawBitmap = null
            frozenSample = null
            frozenNormX = 0.5f
            frozenNormY = 0.5f
            onPlayHaptic(ScanHapticPattern.FREEZE_UNLOCKED)
        } else {
            val raw = latestRawFrame
            if (raw != null) {
                val gains = ColorCalibrationEngine.resolveEffectiveGains(
                    mode = latestWbMode,
                    whiteCard = latestWhiteCard,
                    bitmap = raw
                )
                frozenRawBitmap = raw
                frozenNormX = 0.5f
                frozenNormY = 0.5f
                frozenSample = PixelColorAnalyzer.analyzeCenterPatchQuick(
                    bitmap = raw,
                    normalizedX = 0.5f,
                    normalizedY = 0.5f,
                    gains = gains,
                    ambientLux = latestAmbientLux
                )
                isFrozen = true
                onPlayHaptic(ScanHapticPattern.FREEZE_LOCKED)
            } else {
                val capture = imageCapture
                if (capture != null && !isTakingPhoto) {
                    isTakingPhoto = true
                    val mainExecutor = ContextCompat.getMainExecutor(context)
                    capture.takePicture(
                        captureExecutor,
                        object : ImageCapture.OnImageCapturedCallback() {
                            override fun onCaptureSuccess(image: ImageProxy) {
                                try {
                                    val oriented = imageProxyToOrientedBitmap(
                                        image = image,
                                        mirrorHorizontally = useFrontCamera
                                    )
                                    val scaled = scaleDownForAnalysis(oriented, 1280)
                                    val gains = ColorCalibrationEngine.resolveEffectiveGains(
                                        mode = latestWbMode,
                                        whiteCard = latestWhiteCard,
                                        bitmap = scaled
                                    )
                                    val sample = PixelColorAnalyzer.analyzeCenterPatchQuick(
                                        bitmap = scaled,
                                        normalizedX = 0.5f,
                                        normalizedY = 0.5f,
                                        gains = gains,
                                        ambientLux = latestAmbientLux
                                    )
                                    mainExecutor.execute {
                                        frozenRawBitmap = scaled
                                        frozenNormX = 0.5f
                                        frozenNormY = 0.5f
                                        frozenSample = sample
                                        isFrozen = true
                                        isTakingPhoto = false
                                        onPlayHaptic(ScanHapticPattern.FREEZE_LOCKED)
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "Freeze capture failed", e)
                                    mainExecutor.execute {
                                        isTakingPhoto = false
                                    }
                                } finally {
                                    image.close()
                                }
                            }

                            override fun onError(exception: ImageCaptureException) {
                                mainExecutor.execute {
                                    isTakingPhoto = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    val performCameraCapture: () -> Unit = {
        val frozen = frozenRawBitmap
        if (isFrozen && frozen != null) {
            isFlashlightOn = false
            onCaptureBitmap(frozen, frozenNormX, frozenNormY)
        } else {
            val capture = imageCapture
            if (capture != null && !isTakingPhoto) {
                isTakingPhoto = true
                val mainExecutor = ContextCompat.getMainExecutor(context)
                capture.takePicture(
                    captureExecutor,
                    object : ImageCapture.OnImageCapturedCallback() {
                        override fun onCaptureSuccess(image: ImageProxy) {
                            try {
                                val oriented = imageProxyToOrientedBitmap(
                                    image = image,
                                    mirrorHorizontally = useFrontCamera
                                )
                                val prepared = scaleDownForAnalysis(oriented, 1600)
                                mainExecutor.execute {
                                    isFlashlightOn = false
                                    isTakingPhoto = false
                                    onCaptureBitmap(prepared, 0.5f, 0.5f)
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "Failed converting captured image", e)
                                mainExecutor.execute {
                                    isTakingPhoto = false
                                    val fallback = latestRawFrame
                                    if (fallback != null) {
                                        isFlashlightOn = false
                                        onCaptureBitmap(fallback, 0.5f, 0.5f)
                                    } else {
                                        cameraErrorMessage = "ไม่สามารถประมวลผลภาพที่ถ่ายได้ กรุณาลองใหม่"
                                    }
                                }
                            } finally {
                                image.close()
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            Log.e(TAG, "Image capture error", exception)
                            mainExecutor.execute {
                                isTakingPhoto = false
                                val fallback = latestRawFrame
                                if (fallback != null) {
                                    isFlashlightOn = false
                                    onCaptureBitmap(fallback, 0.5f, 0.5f)
                                } else {
                                    cameraErrorMessage = "ถ่ายภาพไม่สำเร็จ: ${exception.localizedMessage ?: "ลองใหม่อีกครั้ง"}"
                                }
                            }
                        }
                    }
                )
            } else if (latestRawFrame != null && !isTakingPhoto) {
                isFlashlightOn = false
                onCaptureBitmap(latestRawFrame!!, 0.5f, 0.5f)
            }
        }
    }

    LaunchedEffect(volumeCameraEvents) {
        volumeCameraEvents.collect { action ->
            when (action) {
                VolumeCameraAction.CAPTURE -> {
                    val canCapture = (isFrozen && frozenRawBitmap != null) ||
                        (hasCameraPermission && cameraErrorMessage == null && (imageCapture != null || latestRawFrame != null) && !isTakingPhoto)
                    if (canCapture) {
                        performCameraCapture()
                    }
                }
                VolumeCameraAction.TOGGLE_FREEZE -> {
                    if (hasCameraPermission && cameraErrorMessage == null && !isTakingPhoto) {
                        performToggleFreeze()
                    }
                }
            }
        }
    }

    val visionFilterSection: @Composable () -> Unit = {
        VisionFilterControlCard(
            visionProfile = visionProfile,
            cameraVisionMode = cameraVisionMode,
            severityLevel = severityLevel,
            highlightTargetColor = highlightTargetColor,
            appLanguage = appLanguage,
            onSelectMode = { mode ->
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onSetCameraVisionMode(mode)
            },
            onChangeSeverity = onSetSeverityLevel,
            onSelectHighlightColor = { color ->
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onSelectHighlightColor(color)
            },
            onSelectProfile = { profile ->
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onSetVisionProfile(profile)
            }
        )
    }

    val flashlightFreezeRow: @Composable () -> Unit = {
        // Optical Calibration & Camera Stabilization Controls
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OpticalCalibrationStrip(
                whiteBalanceMode = whiteBalanceMode,
                whiteCardProfile = whiteCardProfile,
                isPickingWhiteCard = false,
                ambientLight = ambientLight,
                appLanguage = appLanguage,
                canSampleLiveWhite = (if (isFrozen) frozenSample else liveCenterSample) != null,
                onToggleAutoWb = {
                    onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                    onToggleAutoWhiteBalance()
                },
                onWhiteCardClick = {
                    onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                    if (whiteCardProfile != null) {
                        onClearWhiteCardCalibration()
                    } else {
                        val sample = if (isFrozen) frozenSample else liveCenterSample
                        if (sample != null) {
                            onCalibrateWhiteCardRgb(sample.rawR, sample.rawG, sample.rawB)
                        }
                    }
                },
                wbTestTag = "scan_wb_toggle",
                whiteCardTestTag = "scan_white_card_button"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                        isFlashlightOn = !isFlashlightOn
                    },
                    enabled = hasCameraPermission && cameraErrorMessage == null && hasFlashUnit,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isFlashlightOn) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (isFlashlightOn) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isFlashlightOn) 2.dp else 1.2.dp,
                        color = if (isFlashlightOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("camera_flashlight_button")
                ) {
                    Icon(
                        imageVector = if (isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    FitSingleLineText(
                        text = when {
                            !hasFlashUnit -> appLanguage.pickPrimary("ไม่มีไฟฉาย", "No Flash")
                            isFlashlightOn -> appLanguage.pickPrimary("ไฟฉาย: เปิด", "Flash: ON")
                            else -> appLanguage.pickPrimary("เปิดไฟฉาย", "Flashlight")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        minFontSize = 9.5.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                OutlinedButton(
                    onClick = performToggleFreeze,
                    enabled = hasCameraPermission && cameraErrorMessage == null && !isTakingPhoto,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isFrozen) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (isFrozen) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isFrozen) 2.dp else 1.2.dp,
                        color = if (isFrozen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("camera_freeze_button")
                ) {
                    Icon(
                        imageVector = if (isFrozen) Icons.Rounded.PlayArrow else Icons.Rounded.PauseCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    FitSingleLineText(
                        text = if (isFrozen) {
                            appLanguage.pickPrimary("ปลดล็อกภาพ", "Unfreeze")
                        } else {
                            appLanguage.pickPrimary("ล็อกหน้าจอ", "Freeze")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        minFontSize = 9.5.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }

            if (hasCameraPermission && cameraErrorMessage == null) {
                FitSingleLineText(
                    text = appLanguage.pick(
                        "ปุ่มเพิ่มเสียง (+) = ถ่ายภาพ • ปุ่มลดเสียง (-) = ล็อก/ปลดล็อกภาพ",
                        "Vol (+) = Shutter • Vol (-) = Freeze Frame"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    minFontSize = 8.5.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("volume_shutter_hint_badge")
                )
            }
        }
    }

    val midnight = LocalMidnightUiPalette.current
    val galleryCaptureRow: @Composable () -> Unit = {
        // Bottom Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                    onOpenGallery()
                },
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = Color.White
                ),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .testTag("pick_gallery_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(6.dp))
                FitSingleLineText(
                    text = appLanguage.pickPrimary("เลือกจาก Gallery", "Pick Photo"),
                    style = MaterialTheme.typography.titleMedium,
                    minFontSize = 10.5.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }

            Button(
                onClick = {
                    onPlayHaptic(ScanHapticPattern.SHUTTER_PRESS)
                    performCameraCapture()
                },
                enabled = (isFrozen && frozenRawBitmap != null) ||
                    (hasCameraPermission && cameraErrorMessage == null && (imageCapture != null || latestRawFrame != null) && !isTakingPhoto),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = midnight.ctaGradientEnd,
                    contentColor = midnight.ctaContentColor,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .testTag("capture_photo_button")
            ) {
                if (isTakingPhoto) {
                    CircularProgressIndicator(
                        color = midnight.ctaContentColor,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(
                        imageVector = if (isFrozen) Icons.Rounded.AutoAwesome else Icons.Rounded.CameraAlt,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    FitSingleLineText(
                        text = if (isFrozen) {
                            appLanguage.pickPrimary("ใช้ภาพที่ล็อก", "Use Frozen")
                        } else {
                            appLanguage.pickPrimary("ถ่ายภาพ", "Capture")
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        minFontSize = 11.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }
    }

    if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            viewfinderCard(
                Modifier
                    .weight(1.25f)
                    .fillMaxHeight()
            )
            Column(
                modifier = Modifier
                    .weight(0.85f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                visionFilterSection()
                flashlightFreezeRow()
                galleryCaptureRow()
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            visionFilterSection()
            viewfinderCard(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 240.dp)
            )
            flashlightFreezeRow()
            galleryCaptureRow()
        }
    }
}

private fun imageProxyToOrientedBitmap(image: ImageProxy, mirrorHorizontally: Boolean): Bitmap {
    val raw = try {
        image.toBitmap()
    } catch (e: Exception) {
        if (image.format == ImageFormat.JPEG && image.planes.isNotEmpty()) {
            val buffer = image.planes[0].buffer
            val bytes = ByteArray(buffer.remaining())
            buffer.get(bytes)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: throw IllegalStateException("Cannot decode JPEG ImageProxy", e)
        } else {
            throw e
        }
    }

    val rotation = image.imageInfo.rotationDegrees
    if (rotation == 0 && !mirrorHorizontally) {
        return raw
    }
    val matrix = Matrix().apply {
        if (rotation != 0) postRotate(rotation.toFloat())
        if (mirrorHorizontally) postScale(-1f, 1f)
    }
    return Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
}

private fun scaleDownForAnalysis(source: Bitmap, maxDim: Int): Bitmap {
    val largest = max(source.width, source.height)
    if (largest <= maxDim) return source
    val scale = maxDim.toFloat() / largest.toFloat()
    val w = (source.width * scale).roundToInt().coerceAtLeast(1)
    val h = (source.height * scale).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(source, w, h, true)
}

@Composable
private fun PreviewTargetSection(
    bitmap: Bitmap,
    normX: Float,
    normY: Float,
    pixelSample: com.example.model.PixelSampleResult,
    visionProfile: ColorVisionProfile,
    cameraVisionMode: CameraVisionMode,
    severityLevel: Float,
    highlightTargetColor: ColorFamily,
    appLanguage: AppLanguage,
    selectedFruit: FruitType?,
    dualCompareState: DualCompareState,
    ambientLight: AmbientLightReading,
    whiteBalanceMode: WhiteBalanceMode,
    whiteCardProfile: WhiteCalibrationProfile?,
    isPickingWhiteCard: Boolean,
    onToggleAutoWhiteBalance: () -> Unit,
    onToggleWhiteCardPickMode: () -> Unit,
    onClearWhiteCardCalibration: () -> Unit,
    onSelectFruit: (FruitType?) -> Unit,
    onToggleCompareMode: () -> Unit,
    onSelectComparePoint: (Boolean) -> Unit,
    onSpeakComparison: () -> Unit,
    onSetCameraVisionMode: (CameraVisionMode) -> Unit,
    onSetSeverityLevel: (Float) -> Unit,
    onSelectHighlightColor: (ColorFamily) -> Unit,
    onSetVisionProfile: (ColorVisionProfile) -> Unit,
    onPlayHaptic: (ScanHapticPattern) -> Unit,
    isAnalyzing: Boolean,
    errorMessageTh: String?,
    onTapPoint: (Float, Float) -> Unit,
    onAnalyzeClicked: () -> Unit,
    onRetakeClicked: () -> Unit,
    onOpenGallery: () -> Unit
) {
    var isTargetLocked by remember { mutableStateOf(false) }
    val adaptiveColors = LocalAdaptiveColors.current
    val previewDisplayBitmap = remember(bitmap, cameraVisionMode, highlightTargetColor, severityLevel) {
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
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val previewFruitAssessment = remember(selectedFruit, pixelSample) {
        selectedFruit?.let { FruitRipenessAnalyzer.evaluate(it, pixelSample, isManualSelection = true) }
    }

    val visionControlSection: @Composable () -> Unit = {
        VisionFilterControlCard(
            visionProfile = visionProfile,
            cameraVisionMode = cameraVisionMode,
            severityLevel = severityLevel,
            highlightTargetColor = highlightTargetColor,
            appLanguage = appLanguage,
            onSelectMode = { mode ->
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onSetCameraVisionMode(mode)
            },
            onChangeSeverity = onSetSeverityLevel,
            onSelectHighlightColor = { color ->
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onSelectHighlightColor(color)
            },
            onSelectProfile = { profile ->
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onSetVisionProfile(profile)
            }
        )
    }

    val previewImageCard: @Composable (androidx.compose.ui.unit.Dp) -> Unit = { maxPhotoHeight ->
        // Interactive Image with Exact Aspect Ratio, Tap + Drag Crosshair, Dual Compare A/B & Magnifier Loupe
        Card(
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                val sampleB = dualCompareState.sampleB
                InteractivePhotoCrosshairBox(
                    bitmap = previewDisplayBitmap,
                    normX = normX,
                    normY = normY,
                    sampledRgbInt = pixelSample.rgbInt,
                    enabled = !isAnalyzing,
                    isLocked = isTargetLocked && !isPickingWhiteCard,
                    colorFilter = activeColorFilter,
                    contentDescription = appLanguage.pickPrimary(
                        "ภาพสำหรับแตะหรือลากเลือกตำแหน่งเป้าตรวจสี",
                        "Tap or drag crosshair to pick color point"
                    ),
                    maxHeight = maxPhotoHeight,
                    primaryLabel = if (dualCompareState.isCompareMode) "A" else null,
                    secondaryNormX = if (dualCompareState.isCompareMode) dualCompareState.pointBNormX else null,
                    secondaryNormY = if (dualCompareState.isCompareMode) dualCompareState.pointBNormY else null,
                    secondaryRgbInt = if (dualCompareState.isCompareMode) sampleB?.rgbInt else null,
                    secondaryLabel = if (dualCompareState.isCompareMode) "B" else null,
                    activePointIsSecondary = dualCompareState.isCompareMode && dualCompareState.activePointIsB,
                    modifier = Modifier.testTag("preview_crosshair_canvas"),
                    onSelectPoint = onTapPoint
                )

                if (isAnalyzing) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.58f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = appLanguage.pickPrimary(
                                        "กำลังวิเคราะห์สีและสัญลักษณ์ ColorADD...",
                                        "Analyzing color & ColorADD symbol..."
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val previewControlsSection: @Composable () -> Unit = {

        // Live Pixel Readout Card + Reset Center + Target Lock + Dual Compare A/B Toggle
        val previewMapping = remember(pixelSample.estimatedFamily, pixelSample.estimatedShade) {
            ColorAddCatalog.resolve(pixelSample.estimatedFamily, pixelSample.estimatedShade)
        }
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ColorSwatchBadge(
                        rgbInt = pixelSample.rgbInt,
                        hexCode = pixelSample.hexCode,
                        sizeDp = 52
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FitSingleLineText(
                                text = appLanguage.pickPrimary(
                                    pixelSample.estimatedNameTh,
                                    pixelSample.estimatedNameEn
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 11.5.sp,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            ColorAddGraphicSymbol(
                                colorKey = previewMapping.colorKey,
                                contentDescription = "ColorADD ${previewMapping.baseColorEn}",
                                size = 28.dp,
                                modifier = Modifier.testTag("preview_coloradd_symbol")
                            )
                        }
                        FitSingleLineText(
                            text = "${pixelSample.estimatedNameEn} • ${pixelSample.hexCode} • L*${pixelSample.labL.roundToInt()} a*${pixelSample.labA.roundToInt()} b*${pixelSample.labB.roundToInt()}",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            minFontSize = 8.5.sp
                        )
                        if (pixelSample.whiteBalanceApplied) {
                            FitSingleLineText(
                                text = appLanguage.pick(
                                    "ปรับแก้สีจาก ${pixelSample.rawHexCode} → ${pixelSample.hexCode}",
                                    "Calibrated ${pixelSample.rawHexCode} → ${pixelSample.hexCode}"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                                minFontSize = 8.5.sp
                            )
                        }
                        previewFruitAssessment?.let { ripeness ->
                            FitSingleLineText(
                                text = appLanguage.pick(ripeness.statusSummaryTh, ripeness.statusSummaryEn),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 9.5.sp
                            )
                        }
                    }
                }

                if (isPickingWhiteCard) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("preview_white_card_prompt")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Colorize,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = appLanguage.pick(
                                    "โหมดเทียบสีขาว: แตะจุดที่เป็นสีขาว/เทากลางในภาพ (เช่น กระดาษขาว)",
                                    "White Card mode: Tap a white or neutral grey surface in the photo"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                OpticalCalibrationStrip(
                    whiteBalanceMode = whiteBalanceMode,
                    whiteCardProfile = whiteCardProfile,
                    isPickingWhiteCard = isPickingWhiteCard,
                    ambientLight = ambientLight,
                    appLanguage = appLanguage,
                    canSampleLiveWhite = !isAnalyzing,
                    onToggleAutoWb = {
                        onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                        onToggleAutoWhiteBalance()
                    },
                    onWhiteCardClick = {
                        onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                        if (whiteCardProfile != null) {
                            onClearWhiteCardCalibration()
                        } else {
                            onToggleWhiteCardPickMode()
                        }
                    },
                    wbTestTag = "preview_wb_toggle",
                    whiteCardTestTag = "preview_white_card_button"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                            onTapPoint(0.5f, 0.5f)
                        },
                        enabled = !isAnalyzing && !isTargetLocked,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("preview_reset_center_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CenterFocusStrong,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        FitSingleLineText(
                            text = appLanguage.pickPrimary("กึ่งกลาง", "Center"),
                            style = MaterialTheme.typography.labelLarge,
                            minFontSize = 9.5.sp,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val nextLocked = !isTargetLocked
                            isTargetLocked = nextLocked
                            onPlayHaptic(
                                if (nextLocked) {
                                    ScanHapticPattern.FREEZE_LOCKED
                                } else {
                                    ScanHapticPattern.FREEZE_UNLOCKED
                                }
                            )
                        },
                        enabled = !isAnalyzing,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("preview_lock_target_button")
                    ) {
                        Icon(
                            imageVector = if (isTargetLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        FitSingleLineText(
                            text = if (isTargetLocked) {
                                appLanguage.pickPrimary("ปลดล็อกจุด", "Unlock")
                            } else {
                                appLanguage.pickPrimary("ล็อกจุด", "Lock")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            minFontSize = 9.5.sp,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                            onToggleCompareMode()
                        },
                        enabled = !isAnalyzing,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (dualCompareState.isCompareMode) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (dualCompareState.isCompareMode) 1.8.dp else 1.dp,
                            color = if (dualCompareState.isCompareMode) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .heightIn(min = 48.dp)
                            .testTag("preview_compare_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CompareArrows,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        FitSingleLineText(
                            text = appLanguage.pickPrimary("เทียบ A/B", "Compare A/B"),
                            style = MaterialTheme.typography.labelLarge,
                            minFontSize = 9.5.sp,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }
            }
        }

        if (dualCompareState.isCompareMode && dualCompareState.sampleB != null) {
            DualCompareSummaryCard(
                sampleA = pixelSample,
                sampleB = dualCompareState.sampleB,
                activePointIsB = dualCompareState.activePointIsB,
                visionProfile = visionProfile,
                appLanguage = appLanguage,
                onSelectPoint = { isPointB ->
                    onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                    onSelectComparePoint(isPointB)
                },
                onSpeakComparison = {
                    onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                    onSpeakComparison()
                }
            )
        }

        // Optional Fruit Ripeness Analysis
        ExpandableSectionCard(
            title = appLanguage.pickPrimary(
                "วิเคราะห์ความสุกผลไม้ (ไม่บังคับ)",
                "Optional Fruit Ripeness Check"
            ),
            subtitle = previewFruitAssessment?.let {
                appLanguage.pick(it.statusSummaryTh, it.statusSummaryEn)
            } ?: appLanguage.pick(
                "ข้ามได้ • วิเคราะห์สีตามปกติ",
                "Optional • Normal color analysis"
            ),
            summaryBadge = selectedFruit?.let {
                appLanguage.pickPrimary(it.nameTh, it.nameEn)
            } ?: appLanguage.pickPrimary("ไม่บังคับ", "Optional"),
            icon = Icons.Rounded.Eco,
            initiallyExpanded = false,
            headerTestTag = "scan_fruit_ripeness_header"
        ) {
            Text(
                text = appLanguage.pick(
                    "ฟีเจอร์เสริม: เลือกชนิดผลไม้ด้วยตนเองเพื่อประเมินความสุกจากสีบริเวณจุดที่เลือก หากไม่เลือก ระบบจะวิเคราะห์สีตามปกติและไม่แสดงผลความสุกของผลไม้",
                    "Optional feature: Choose a fruit manually to estimate ripeness from the sampled color. If skipped, normal color analysis continues without fruit-ripeness results."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FruitSelectorStrip(
                selectedFruit = selectedFruit,
                appLanguage = appLanguage,
                onSelectFruit = { fruit ->
                    onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                    onSelectFruit(fruit)
                }
            )

            previewFruitAssessment?.let { ripeness ->
                Text(
                    text = appLanguage.pick(ripeness.adviceTh, ripeness.adviceEn),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = appLanguage.pick(
                    "หมายเหตุ: ผลการประเมินเป็นเพียงการคาดคะเนจากสี ไม่ใช่การยืนยันความสุกของผลไม้จริง",
                    "Note: This is only an estimate based on color, not a definitive ripeness test."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (pixelSample.lightingCondition != LightingCondition.NORMAL) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = adaptiveColors.warningContainer,
                border = BorderStroke(1.dp, adaptiveColors.warning.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = adaptiveColors.warning
                    )
                    Text(
                        text = appLanguage.pick(
                            pixelSample.lightingCondition.warningTh.orEmpty(),
                            pixelSample.lightingCondition.warningEn.orEmpty()
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = adaptiveColors.onWarningContainer
                    )
                }
            }
        }

        if (!errorMessageTh.isNullOrBlank()) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = errorMessageTh,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        val midnightPreview = LocalMidnightUiPalette.current
        Button(
            onClick = {
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onAnalyzeClicked()
            },
            enabled = !isAnalyzing,
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(
                containerColor = midnightPreview.ctaGradientEnd,
                contentColor = midnightPreview.ctaContentColor
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .testTag("analyze_color_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(10.dp))
            FitSingleLineText(
                text = if (errorMessageTh != null) {
                    appLanguage.pickPrimary("ลองวิเคราะห์สีอีกครั้ง", "Retry Analysis")
                } else {
                    appLanguage.pickPrimary("วิเคราะห์สีและแสดง ColorADD", "Analyze Color & ColorADD")
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                minFontSize = 11.5.sp,
                modifier = Modifier.weight(1f, fill = false)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRetakeClicked,
                enabled = !isAnalyzing,
                shape = MaterialTheme.shapes.large,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("retake_camera_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                FitSingleLineText(
                    text = appLanguage.pickPrimary("ถ่ายภาพใหม่", "Retake"),
                    style = MaterialTheme.typography.labelLarge,
                    minFontSize = 10.5.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
            OutlinedButton(
                onClick = onOpenGallery,
                enabled = !isAnalyzing,
                shape = MaterialTheme.shapes.large,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("pick_another_gallery_button")
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                FitSingleLineText(
                    text = appLanguage.pickPrimary("เลือกรูปอื่น", "Other Photo"),
                    style = MaterialTheme.typography.labelLarge,
                    minFontSize = 10.5.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
        }
    }

    if (adaptiveWindow.isTwoColumnLandscapeOrTablet) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                previewImageCard(520.dp)
            }
            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                visionControlSection()
                previewControlsSection()
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            visionControlSection()
            previewImageCard(if (adaptiveWindow.isMediumOrExpanded) 480.dp else 420.dp)
            previewControlsSection()
        }
    }
}

@Composable
private fun DualCompareSummaryCard(
    sampleA: PixelSampleResult,
    sampleB: PixelSampleResult,
    activePointIsB: Boolean,
    visionProfile: ColorVisionProfile,
    appLanguage: AppLanguage,
    onSelectPoint: (Boolean) -> Unit,
    onSpeakComparison: () -> Unit
) {
    val adaptiveColors = LocalAdaptiveColors.current
    val comparison = remember(sampleA, sampleB, visionProfile) {
        ColorComparator.compare(sampleA, sampleB, visionProfile)
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("preview_compare_card")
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    selected = !activePointIsB,
                    onClick = { onSelectPoint(false) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (!activePointIsB) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    border = BorderStroke(
                        width = if (!activePointIsB) 2.dp else 1.dp,
                        color = if (!activePointIsB) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .testTag("compare_select_a")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ColorSwatchBadge(
                            rgbInt = sampleA.rgbInt,
                            hexCode = sampleA.hexCode,
                            sizeDp = 30
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            FitSingleLineText(
                                text = "A: ${appLanguage.pickPrimary(sampleA.estimatedNameTh, sampleA.estimatedNameEn)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 9.5.sp
                            )
                            FitSingleLineText(
                                text = sampleA.hexCode,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                minFontSize = 8.5.sp
                            )
                        }
                    }
                }

                Surface(
                    selected = activePointIsB,
                    onClick = { onSelectPoint(true) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (activePointIsB) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    border = BorderStroke(
                        width = if (activePointIsB) 2.dp else 1.dp,
                        color = if (activePointIsB) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .testTag("compare_select_b")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ColorSwatchBadge(
                            rgbInt = sampleB.rgbInt,
                            hexCode = sampleB.hexCode,
                            sizeDp = 30
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            FitSingleLineText(
                                text = "B: ${appLanguage.pickPrimary(sampleB.estimatedNameTh, sampleB.estimatedNameEn)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                minFontSize = 9.5.sp
                            )
                            FitSingleLineText(
                                text = sampleB.hexCode,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                minFontSize = 8.5.sp
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (comparison.isCvdConfusionRisk) {
                    adaptiveColors.warningContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = appLanguage.pick(comparison.summaryTh, comparison.summaryEn),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (comparison.isCvdConfusionRisk) {
                            adaptiveColors.onWarningContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                    val riskText = appLanguage.pick(
                        comparison.riskWarningTh.orEmpty(),
                        comparison.riskWarningEn.orEmpty()
                    )
                    if (riskText.isNotBlank()) {
                        Text(
                            text = riskText,
                            style = MaterialTheme.typography.labelSmall,
                            color = adaptiveColors.onWarningContainer
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onSpeakComparison,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("preview_compare_speak_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                FitSingleLineText(
                    text = appLanguage.pickPrimary("ฟังผลเปรียบเทียบสี A กับ B", "Speak Comparison (A vs B)"),
                    style = MaterialTheme.typography.labelLarge,
                    minFontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun HighlightColorSelectorRow(
    selectedColor: ColorFamily,
    appLanguage: AppLanguage = AppLanguage.THAI,
    onSelectColor: (ColorFamily) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        FitSingleLineText(
            text = appLanguage.pick("เลือกสีที่ต้องการให้สว่างเด่น:", "Highlight target color:"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            minFontSize = 9.5.sp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ColorHighlighterEngine.highlightableColors.forEach { family ->
                val isSelected = selectedColor == family
                val swatchRgb = remember(family) { ColorHighlighterEngine.swatchRgbFor(family) }
                Surface(
                    selected = isSelected,
                    onClick = { onSelectColor(family) },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.8.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                        }
                    ),
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .testTag("highlight_color_${family.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(swatchRgb))
                                .border(1.dp, Color.White, CircleShape)
                        )
                        FitSingleLineText(
                            text = appLanguage.pickPrimary(family.labelTh, family.labelEn),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            minFontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VisionFilterControlCard(
    visionProfile: ColorVisionProfile,
    cameraVisionMode: CameraVisionMode,
    severityLevel: Float,
    highlightTargetColor: ColorFamily = ColorFamily.RED,
    appLanguage: AppLanguage = AppLanguage.THAI,
    onSelectMode: (CameraVisionMode) -> Unit,
    onChangeSeverity: (Float) -> Unit,
    onSelectHighlightColor: (ColorFamily) -> Unit = {},
    onSelectProfile: (ColorVisionProfile) -> Unit
) {
    val pct = (severityLevel * 100f).roundToInt()
    val isFilterActive = cameraVisionMode != CameraVisionMode.ORIGINAL
    val isHighlightMode = cameraVisionMode == CameraVisionMode.HIGHLIGHT
    val midnight = LocalMidnightUiPalette.current
    var showProfilePicker by remember { mutableStateOf(false) }

    val effectiveExpanded = isFilterActive && !isHighlightMode &&
        (showProfilePicker || (cameraVisionMode == CameraVisionMode.SIMULATE && visionProfile == ColorVisionProfile.NONE))

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isFilterActive) {
                midnight.cobaltTileStart
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isFilterActive) midnight.cobaltTileBorder else MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Balanced 2x2 responsive mode selector grid so every label stays single-line even at 320dp
            val modeRows = remember { CameraVisionMode.entries.chunked(2) }
            modeRows.forEach { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowModes.forEach { mode ->
                        val modeIcon = when (mode) {
                            CameraVisionMode.ORIGINAL -> Icons.Rounded.Image
                            CameraVisionMode.DALTONIZE -> Icons.Rounded.AutoFixHigh
                            CameraVisionMode.HIGHLIGHT -> Icons.Rounded.FilterCenterFocus
                            CameraVisionMode.SIMULATE -> Icons.Rounded.RemoveRedEye
                        }
                        val shortLabel = when (mode) {
                            CameraVisionMode.ORIGINAL -> appLanguage.pickPrimary("สีจริง", "Original")
                            CameraVisionMode.DALTONIZE -> appLanguage.pickPrimary("ช่วยแยกสี", "Color Aid")
                            CameraVisionMode.HIGHLIGHT -> appLanguage.pickPrimary("เน้นสีที่หา", "Find Color")
                            CameraVisionMode.SIMULATE -> appLanguage.pickPrimary("จำลองตาบอดสี", "Simulate")
                        }
                        val isSelected = cameraVisionMode == mode
                        Surface(
                            selected = isSelected,
                            onClick = { onSelectMode(mode) },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) {
                                midnight.navActivePill
                            } else {
                                Color(0xFF0A1324)
                            },
                            contentColor = if (isSelected) {
                                Color.White
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) {
                                    Color.White.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .semantics {
                                    role = Role.Tab
                                    selected = isSelected
                                }
                                .testTag("vision_mode_${mode.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = modeIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                FitSingleLineText(
                                    text = shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    minFontSize = 9.sp,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                        }
                    }
                }
            }

            if (isFilterActive) {
                if (isHighlightMode) {
                    HighlightColorSelectorRow(
                        selectedColor = highlightTargetColor,
                        appLanguage = appLanguage,
                        onSelectColor = onSelectHighlightColor
                    )
                } else {
                    // Constant-width Profile Picker bar + Fixed-width % readout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { showProfilePicker = !showProfilePicker },
                            shape = RoundedCornerShape(50),
                            color = midnight.cobaltIconBg,
                            contentColor = Color.White,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 42.dp)
                                .testTag("vision_profile_picker_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (visionProfile == ColorVisionProfile.ACHROMATOPSIA) {
                                            Icons.Rounded.Contrast
                                        } else {
                                            Icons.Rounded.Visibility
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    FitSingleLineText(
                                        text = appLanguage.pickPrimary(visionProfile.titleTh, visionProfile.titleEn),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        minFontSize = 10.sp,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                                Icon(
                                    imageVector = if (effectiveExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = appLanguage.pickPrimary("เลือกชนิดตาบอดสี", "Pick CVD profile"),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = midnight.navActivePill,
                            contentColor = Color.White,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .width(56.dp)
                                .heightIn(min = 42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                FitSingleLineText(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    minFontSize = 10.sp,
                                    modifier = Modifier.testTag("severity_percent_badge")
                                )
                            }
                        }
                    }
                }

                // Full-width Intensity Slider + -10% / +10% quick steppers
                SeverityIntensityControlRow(
                    severityLevel = severityLevel,
                    appLanguage = appLanguage,
                    onChangeSeverity = onChangeSeverity
                )

                AnimatedVisibility(visible = effectiveExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val quickProfiles = listOf(
                            ColorVisionProfile.PROTAN to "Protan",
                            ColorVisionProfile.DEUTAN to "Deutan",
                            ColorVisionProfile.TRITAN to "Tritan",
                            ColorVisionProfile.ACHROMATOPSIA to appLanguage.pickPrimary("ขาว-ดำ", "Mono"),
                            ColorVisionProfile.NONE to appLanguage.pickPrimary("ทั่วไป", "Normal")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            quickProfiles.forEach { (prof, label) ->
                                val isChosen = visionProfile == prof
                                Surface(
                                    selected = isChosen,
                                    onClick = {
                                        onSelectProfile(prof)
                                        showProfilePicker = false
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isChosen) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    contentColor = if (isChosen) {
                                        MaterialTheme.colorScheme.onSecondary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    border = BorderStroke(
                                        width = if (isChosen) 1.5.dp else 1.dp,
                                        color = if (isChosen) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                        }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .semantics {
                                            role = Role.Tab
                                            selected = isChosen
                                        }
                                        .testTag("scan_profile_chip_${prof.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        FitSingleLineText(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            minFontSize = 8.5.sp
                                        )
                                    }
                                }
                            }
                        }

                        if (cameraVisionMode == CameraVisionMode.SIMULATE && visionProfile == ColorVisionProfile.NONE) {
                            Text(
                                text = appLanguage.pickPrimary(
                                    "เลือก Protan, Deutan, Tritan หรือ ขาว-ดำ เพื่อดูการจำลอง",
                                    "Choose Protan, Deutan, Tritan, or Mono to simulate"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeverityIntensityControlRow(
    severityLevel: Float,
    appLanguage: AppLanguage = AppLanguage.THAI,
    onChangeSeverity: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilledTonalIconButton(
            onClick = {
                val stepped = (((severityLevel * 10f).roundToInt() - 1) / 10f).coerceIn(0.1f, 1.0f)
                onChangeSeverity(stepped)
            },
            enabled = severityLevel > 0.11f,
            modifier = Modifier.testTag("severity_decrease_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = appLanguage.pickPrimary("ลดระดับ 10%", "Decrease intensity 10%"),
                modifier = Modifier.size(18.dp)
            )
        }

        Slider(
            value = severityLevel,
            onValueChange = { raw ->
                val snapped = ((raw * 10f).roundToInt() / 10f).coerceIn(0.1f, 1.0f)
                onChangeSeverity(snapped)
            },
            valueRange = 0.1f..1.0f,
            steps = 8,
            modifier = Modifier
                .weight(1f)
                .testTag("severity_compensation_slider")
        )

        FilledTonalIconButton(
            onClick = {
                val stepped = (((severityLevel * 10f).roundToInt() + 1) / 10f).coerceIn(0.1f, 1.0f)
                onChangeSeverity(stepped)
            },
            enabled = severityLevel < 0.99f,
            modifier = Modifier.testTag("severity_increase_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = appLanguage.pickPrimary("เพิ่มระดับ 10%", "Increase intensity 10%"),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ScanErrorOnlySection(
    messageTh: String,
    appLanguage: AppLanguage = AppLanguage.THAI,
    onRetryCamera: () -> Unit,
    onOpenGallery: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = messageTh,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onOpenGallery,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                FitSingleLineText(
                    text = appLanguage.pickPrimary("เลือกรูปจาก Gallery", "Pick Photo"),
                    style = MaterialTheme.typography.labelLarge,
                    minFontSize = 10.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
            Button(
                onClick = onRetryCamera,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                FitSingleLineText(
                    text = appLanguage.pickPrimary("เปิดกล้องใหม่", "Retry Camera"),
                    style = MaterialTheme.typography.labelLarge,
                    minFontSize = 10.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
        }
    }
}

@Composable
private fun OpticalCalibrationStrip(
    whiteBalanceMode: WhiteBalanceMode,
    whiteCardProfile: WhiteCalibrationProfile?,
    isPickingWhiteCard: Boolean,
    ambientLight: AmbientLightReading,
    appLanguage: AppLanguage,
    canSampleLiveWhite: Boolean,
    onToggleAutoWb: () -> Unit,
    onWhiteCardClick: () -> Unit,
    wbTestTag: String,
    whiteCardTestTag: String
) {
    val midnight = LocalMidnightUiPalette.current
    val adaptiveColors = LocalAdaptiveColors.current
    val isWbActive = whiteBalanceMode != WhiteBalanceMode.OFF

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            selected = isWbActive,
            onClick = onToggleAutoWb,
            shape = RoundedCornerShape(12.dp),
            color = if (isWbActive) midnight.cobaltTileStart else MaterialTheme.colorScheme.surface,
            contentColor = if (isWbActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            border = BorderStroke(
                width = if (isWbActive) 1.4.dp else 1.dp,
                color = if (isWbActive) midnight.cobaltTileBorder else MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag(wbTestTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                FitSingleLineText(
                    text = when (whiteBalanceMode) {
                        WhiteBalanceMode.OFF -> appLanguage.pickPrimary("WB: ปิด", "WB: Off")
                        WhiteBalanceMode.AUTO_GRAY_WORLD -> appLanguage.pickPrimary("WB: อัตโนมัติ", "Auto WB")
                        WhiteBalanceMode.WHITE_CARD -> appLanguage.pickPrimary("WB: สีขาว", "WB: White")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isWbActive) FontWeight.Bold else FontWeight.Medium,
                    minFontSize = 8.5.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
        }

        val whiteActive = whiteCardProfile != null || isPickingWhiteCard
        Surface(
            selected = whiteActive,
            onClick = onWhiteCardClick,
            enabled = canSampleLiveWhite || whiteCardProfile != null,
            shape = RoundedCornerShape(12.dp),
            color = if (whiteActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            contentColor = if (whiteActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(
                width = if (whiteActive) 1.4.dp else 1.dp,
                color = if (whiteActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag(whiteCardTestTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (whiteCardProfile != null) Icons.Rounded.Close else Icons.Rounded.Colorize,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                FitSingleLineText(
                    text = when {
                        whiteCardProfile != null -> appLanguage.pickPrimary("ล้างจุดขาว", "Clear White")
                        isPickingWhiteCard -> appLanguage.pickPrimary("ยกเลิก", "Cancel")
                        else -> appLanguage.pickPrimary("เทียบสีขาว", "White Card")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (whiteActive) FontWeight.Bold else FontWeight.Medium,
                    minFontSize = 8.5.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
        }

        if (ambientLight.status != AmbientLightStatus.UNAVAILABLE && ambientLight.lux != null) {
            val isAlertLux = ambientLight.status == AmbientLightStatus.VERY_DARK ||
                ambientLight.status == AmbientLightStatus.VERY_BRIGHT
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isAlertLux) adaptiveColors.warningContainer else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isAlertLux) adaptiveColors.onWarningContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isAlertLux) adaptiveColors.warning else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("scan_lux_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = if (isAlertLux) adaptiveColors.warning else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    FitSingleLineText(
                        text = "${ambientLight.lux.roundToInt()} lx",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        minFontSize = 8.5.sp
                    )
                }
            }
        }
    }
}

