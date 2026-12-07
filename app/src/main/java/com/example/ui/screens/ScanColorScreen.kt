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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.color.ColorAddCatalog
import com.example.color.ColorBlindnessSimulator
import com.example.color.DaltonizationEngine
import com.example.color.PixelColorAnalyzer
import com.example.haptic.AndroidHapticFeedbackPlayer
import com.example.haptic.ScanHapticPattern
import com.example.model.CameraVisionMode
import com.example.model.ColorVisionProfile
import com.example.model.LightingCondition
import com.example.model.PixelSampleResult
import com.example.ui.components.ColorAddGraphicSymbol
import com.example.ui.components.ColorSwatchBadge
import com.example.ui.components.InteractivePhotoCrosshairBox
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.drawAdaptiveContrastCrosshair
import com.example.ui.theme.LocalAdaptiveColors
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.ScanUiState
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private const val TAG = "ScanColorScreen"

@Composable
fun ScanColorScreen(
    scanState: ScanUiState,
    visionProfile: ColorVisionProfile,
    cameraVisionMode: CameraVisionMode,
    severityLevel: Float,
    hapticEnabled: Boolean = true,
    onPlayHaptic: ((ScanHapticPattern) -> Unit)? = null,
    onSetCameraVisionMode: (CameraVisionMode) -> Unit,
    onSetSeverityLevel: (Float) -> Unit,
    onSetVisionProfile: (ColorVisionProfile) -> Unit,
    onBitmapCaptured: (Bitmap, Float, Float) -> Unit,
    onImagePicked: (android.net.Uri) -> Unit,
    onTapSamplePoint: (Float, Float) -> Unit,
    onAnalyzeClicked: () -> Unit,
    onResetToCamera: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScreenTopBar(
            titleTh = "ตรวจจับสี",
            subtitleEn = "Scan Color & Normal-Vision Aid",
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            when (scanState) {
                is ScanUiState.LiveCamera -> {
                    LiveCameraSection(
                        hasCameraPermission = hasCameraPermission,
                        permissionDeniedOnce = permissionDeniedOnce,
                        visionProfile = visionProfile,
                        cameraVisionMode = cameraVisionMode,
                        severityLevel = severityLevel,
                        onSetCameraVisionMode = onSetCameraVisionMode,
                        onSetSeverityLevel = onSetSeverityLevel,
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
                        onSetCameraVisionMode = onSetCameraVisionMode,
                        onSetSeverityLevel = onSetSeverityLevel,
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
                        onSetCameraVisionMode = {},
                        onSetSeverityLevel = {},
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
                            onSetCameraVisionMode = onSetCameraVisionMode,
                            onSetSeverityLevel = onSetSeverityLevel,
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
                            onRetryCamera = onResetToCamera,
                            onOpenGallery = openGallery
                        )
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
    onSetCameraVisionMode: (CameraVisionMode) -> Unit,
    onSetSeverityLevel: (Float) -> Unit,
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
    val latestIsFrozen by rememberUpdatedState(isFrozen)
    val latestUseFront by rememberUpdatedState(useFrontCamera)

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
            CameraVisionMode.ORIGINAL -> null
            CameraVisionMode.DALTONIZE ->
                DaltonizationEngine.buildComposeColorFilter(visionProfile, severityLevel)
            CameraVisionMode.SIMULATE ->
                ColorBlindnessSimulator.buildComposeColorFilter(visionProfile, severityLevel)
        }
    }

    LaunchedEffect(cameraVisionMode) {
        if (cameraVisionMode == CameraVisionMode.ORIGINAL) {
            liveFilteredFrame = null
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Vision mode (Original / Daltonize Aid / Simulate CVD) & severity slider
        VisionFilterControlCard(
            visionProfile = visionProfile,
            cameraVisionMode = cameraVisionMode,
            severityLevel = severityLevel,
            onSelectMode = { mode ->
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onSetCameraVisionMode(mode)
            },
            onChangeSeverity = onSetSeverityLevel,
            onSelectProfile = { profile ->
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onSetVisionProfile(profile)
            }
        )

        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1320)),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 240.dp)
        ) {
            val previewView = remember {
                PreviewView(context).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
            }

            fun updateFrozenPoint(offset: Offset, isDiscreteTap: Boolean) {
                val bmp = frozenRawBitmap ?: return
                if (viewfinderSize.width > 0 && viewfinderSize.height > 0) {
                    val nx = (offset.x / viewfinderSize.width.toFloat()).coerceIn(0.01f, 0.99f)
                    val ny = (offset.y / viewfinderSize.height.toFloat()).coerceIn(0.01f, 0.99f)
                    val previousFamily = frozenSample?.estimatedFamily
                    val nextSample = PixelColorAnalyzer.analyzeCenterPatchQuick(bmp, nx, ny)
                    frozenNormX = nx
                    frozenNormY = ny
                    frozenSample = nextSample
                    if (isDiscreteTap || (previousFamily != null && nextSample.estimatedFamily != previousFamily)) {
                        onPlayHaptic(ScanHapticPattern.TARGET_TICK)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { viewfinderSize = it }
                    .pointerInput(isFrozen, frozenRawBitmap, boundCamera, hasCameraPermission) {
                        if (!hasCameraPermission) return@pointerInput
                        detectTapGestures { offset ->
                            if (isFrozen && frozenRawBitmap != null) {
                                updateFrozenPoint(offset, isDiscreteTap = true)
                            } else if (!isFrozen && viewfinderSize.width > 0 && viewfinderSize.height > 0) {
                                onPlayHaptic(ScanHapticPattern.TARGET_TICK)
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
                                onDragStart = { startOffset -> updateFrozenPoint(startOffset, isDiscreteTap = true) },
                                onDrag = { change, _ ->
                                    change.consume()
                                    updateFrozenPoint(change.position, isDiscreteTap = false)
                                }
                            )
                        }
                    }
            ) {
                if (hasCameraPermission && cameraErrorMessage == null) {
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
                                        val sample = PixelColorAnalyzer.analyzeCenterPatchQuick(oriented, 0.5f, 0.5f)
                                        val mode = latestMode
                                        val transformed = if (mode != CameraVisionMode.ORIGINAL) {
                                            val previewInput = scaleDownForAnalysis(oriented, 640)
                                            when (mode) {
                                                CameraVisionMode.DALTONIZE -> DaltonizationEngine.applyToBitmap(
                                                    source = previewInput,
                                                    profile = latestProfile,
                                                    severity = latestSeverity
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
                        Image(
                            bitmap = frozenFrame.asImageBitmap(),
                            contentDescription = "ภาพที่ล็อกหน้าจอไว้สำหรับวัดสี",
                            contentScale = ContentScale.Crop,
                            colorFilter = activeFilterForFrozen,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (showLiveFilteredOverlay && filteredFrame != null) {
                        Image(
                            bitmap = filteredFrame.asImageBitmap(),
                            contentDescription = if (cameraVisionMode == CameraVisionMode.SIMULATE) {
                                "ภาพจำลองการมองเห็นของภาวะตาบอดสี"
                            } else {
                                "ภาพกล้องที่ปรับสีให้ใกล้เคียงการมองเห็นคนปกติ"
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
                            val pct = (severityLevel * 100f).roundToInt()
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
                                Text(
                                    text = when {
                                        isFrozen -> "ล็อกภาพอยู่ • แตะหรือลากเพื่อเลื่อนเป้า"
                                        !isLiveAnalysisActive -> "กด \"ถ่ายภาพ\" เพื่อเลือกจุดวัดสีบนภาพ"
                                        cameraVisionMode == CameraVisionMode.ORIGINAL ->
                                            "เล็งเป้าหรือแตะเพื่อโฟกัส • กดถ่ายภาพเพื่อเลือกจุดอิสระ"
                                        cameraVisionMode == CameraVisionMode.DALTONIZE ->
                                            "โหมดช่วยแยกสี (${visionProfile.titleEn} • $pct%)"
                                        else ->
                                            "จำลองมุมมองตาบอดสี (${visionProfile.titleEn} • $pct%)"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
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
                                        onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                                        isFlashlightOn = false
                                        useFrontCamera = !useFrontCamera
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("switch_camera_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cameraswitch,
                                        contentDescription = "สลับกล้องหน้าหรือกล้องหลัง",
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
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = activeSample.estimatedNameTh,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        ColorAddGraphicSymbol(
                                            colorKey = activeMapping.colorKey,
                                            contentDescription = "สัญลักษณ์ ColorADD ${activeMapping.baseColorTh}",
                                            size = 24.dp,
                                            modifier = Modifier.testTag("live_coloradd_symbol")
                                        )
                                    }
                                    Text(
                                        text = "${activeSample.estimatedNameEn} • ${activeSample.hexCode} • ColorADD: ${activeMapping.formulaExpression}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = MonoFontFamily,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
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
                            text = cameraErrorMessage
                                ?: "ต้องการสิทธิ์การใช้กล้องเพื่อถ่ายภาพตรวจจับสี",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "หากไม่ต้องการเปิดกล้อง สามารถเลือกรูปภาพจาก Gallery เพื่อวิเคราะห์สีและเลื่อนเป้า Crosshair ได้ทันที",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        if (cameraErrorMessage == null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onRequestCameraPermission,
                                modifier = Modifier
                                    .heightIn(min = 50.dp)
                                    .testTag("grant_camera_permission_button")
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("อนุญาตใช้งานกล้อง")
                            }
                            if (permissionDeniedOnce) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = onOpenAppSettings,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.Settings, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("เปิดหน้าตั้งค่าสิทธิ์")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Camera Stabilization & Lighting Bar: Flashlight + Freeze Frame
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("camera_flashlight_button")
            ) {
                Icon(
                    imageVector = if (isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        !hasFlashUnit -> "ไม่มีไฟฉาย"
                        isFlashlightOn -> "ไฟฉาย: เปิด"
                        else -> "เปิดไฟฉาย"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = {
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
                            frozenRawBitmap = raw
                            frozenNormX = 0.5f
                            frozenNormY = 0.5f
                            frozenSample = PixelColorAnalyzer.analyzeCenterPatchQuick(raw, 0.5f, 0.5f)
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
                                                val sample = PixelColorAnalyzer.analyzeCenterPatchQuick(scaled, 0.5f, 0.5f)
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
                                                    onPlayHaptic(ScanHapticPattern.ERROR_ALERT)
                                                }
                                            } finally {
                                                image.close()
                                            }
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            mainExecutor.execute {
                                                isTakingPhoto = false
                                                onPlayHaptic(ScanHapticPattern.ERROR_ALERT)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                },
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
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("camera_freeze_button")
            ) {
                Icon(
                    imageVector = if (isFrozen) Icons.Rounded.PlayArrow else Icons.Rounded.PauseCircle,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isFrozen) "ปลดล็อกภาพ" else "ล็อกหน้าจอ",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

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
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .testTag("pick_gallery_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "เลือกจาก Gallery",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Button(
                onClick = {
                    onPlayHaptic(ScanHapticPattern.SHUTTER_PRESS)
                    val frozen = frozenRawBitmap
                    if (isFrozen && frozen != null) {
                        isFlashlightOn = false
                        onCaptureBitmap(frozen, frozenNormX, frozenNormY)
                        return@Button
                    }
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
                                                onPlayHaptic(ScanHapticPattern.ERROR_ALERT)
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
                                            onPlayHaptic(ScanHapticPattern.ERROR_ALERT)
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
                },
                enabled = (isFrozen && frozenRawBitmap != null) ||
                    (hasCameraPermission && cameraErrorMessage == null && (imageCapture != null || latestRawFrame != null) && !isTakingPhoto),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .testTag("capture_photo_button")
            ) {
                if (isTakingPhoto) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(
                        imageVector = if (isFrozen) Icons.Rounded.AutoAwesome else Icons.Rounded.CameraAlt,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isFrozen) "ใช้ภาพที่ล็อก" else "ถ่ายภาพ",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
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
    onSetCameraVisionMode: (CameraVisionMode) -> Unit,
    onSetSeverityLevel: (Float) -> Unit,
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
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        VisionFilterControlCard(
            visionProfile = visionProfile,
            cameraVisionMode = cameraVisionMode,
            severityLevel = severityLevel,
            onSelectMode = { mode ->
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onSetCameraVisionMode(mode)
            },
            onChangeSeverity = onSetSeverityLevel,
            onSelectProfile = { profile ->
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onSetVisionProfile(profile)
            }
        )

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isTargetLocked) Icons.Rounded.Lock else Icons.Rounded.TouchApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = when {
                        isTargetLocked ->
                            "ล็อกจุดอยู่ — กดปลดล็อกจุดด้านล่างเพื่อเลื่อนตำแหน่ง"
                        cameraVisionMode == CameraVisionMode.ORIGINAL ->
                            "แตะหรือลากเป้า Crosshair บนภาพเพื่อเลือกจุดตรวจสี"
                        cameraVisionMode == CameraVisionMode.DALTONIZE ->
                            "แตะหรือลากบนภาพเพื่อวัดสีจริง (เปิดช่วยแยกสีอยู่)"
                        else ->
                            "จำลองตาบอดสีบนภาพ — ค่าสีวัดจากพิกเซลจริง"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Interactive Image with Exact Aspect Ratio, Tap + Drag Crosshair & Magnifier Loupe
        Card(
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                InteractivePhotoCrosshairBox(
                    bitmap = bitmap,
                    normX = normX,
                    normY = normY,
                    sampledRgbInt = pixelSample.rgbInt,
                    enabled = !isAnalyzing,
                    isLocked = isTargetLocked,
                    colorFilter = activeColorFilter,
                    contentDescription = "ภาพสำหรับแตะหรือลากเลือกตำแหน่งเป้าตรวจสี",
                    maxHeight = 420.dp,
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
                                    text = "กำลังวิเคราะห์สีและสัญลักษณ์ ColorADD...",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "ตรวจจับสีจากพิกเซลในบริเวณที่เลือกพร้อมตรวจสอบคู่สีเสี่ยงสับสน",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Pixel Readout Card + Reset Center + Target Lock Toggle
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
                            Text(
                                text = pixelSample.estimatedNameTh,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            ColorAddGraphicSymbol(
                                colorKey = previewMapping.colorKey,
                                contentDescription = "สัญลักษณ์ ColorADD ${previewMapping.baseColorTh}",
                                size = 28.dp,
                                modifier = Modifier.testTag("preview_coloradd_symbol")
                            )
                        }
                        Text(
                            text = "${pixelSample.estimatedNameEn} • ${pixelSample.hexCode} • จุด (${(normX * 100).roundToInt()}%, ${(normY * 100).roundToInt()}%)",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onPlayHaptic(ScanHapticPattern.TARGET_TICK)
                            onTapPoint(0.5f, 0.5f)
                        },
                        enabled = !isAnalyzing && !isTargetLocked,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("preview_reset_center_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CenterFocusStrong,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "กึ่งกลางภาพ",
                            style = MaterialTheme.typography.labelLarge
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
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("preview_lock_target_button")
                    ) {
                        Icon(
                            imageVector = if (isTargetLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isTargetLocked) "ปลดล็อกจุด" else "ล็อกจุด",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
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
                        text = pixelSample.lightingCondition.warningTh.orEmpty(),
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

        // Analysis Info Notice
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "วิเคราะห์ค่าสีจริงจากพิกเซลที่เลือก พร้อมแสดงสัญลักษณ์ ColorADD® และแจ้งเตือนคู่สีเสี่ยงสับสนทันที",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Button(
            onClick = {
                onPlayHaptic(ScanHapticPattern.TOGGLE_ACTION)
                onAnalyzeClicked()
            },
            enabled = !isAnalyzing,
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            contentPadding = PaddingValues(vertical = 16.dp),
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
            Text(
                text = if (errorMessageTh != null) "ลองวิเคราะห์สีอีกครั้ง" else "วิเคราะห์สีและแสดง ColorADD",
                style = MaterialTheme.typography.titleMedium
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
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("retake_camera_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("ถ่ายภาพใหม่")
            }
            OutlinedButton(
                onClick = onOpenGallery,
                enabled = !isAnalyzing,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("pick_another_gallery_button")
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("เลือกรูปอื่น")
            }
        }
    }
}

@Composable
fun VisionFilterControlCard(
    visionProfile: ColorVisionProfile,
    cameraVisionMode: CameraVisionMode,
    severityLevel: Float,
    onSelectMode: (CameraVisionMode) -> Unit,
    onChangeSeverity: (Float) -> Unit,
    onSelectProfile: (ColorVisionProfile) -> Unit
) {
    val pct = (severityLevel * 100f).roundToInt()
    val isFilterActive = cameraVisionMode != CameraVisionMode.ORIGINAL
    var showProfilePicker by remember { mutableStateOf(false) }

    val effectiveExpanded = isFilterActive &&
        (showProfilePicker || (cameraVisionMode == CameraVisionMode.SIMULATE && visionProfile == ColorVisionProfile.NONE))

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isFilterActive) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isFilterActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Single-line compact mode strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CameraVisionMode.entries.forEach { mode ->
                    val modeIcon = when (mode) {
                        CameraVisionMode.ORIGINAL -> Icons.Rounded.Image
                        CameraVisionMode.DALTONIZE -> Icons.Rounded.AutoFixHigh
                        CameraVisionMode.SIMULATE -> Icons.Rounded.RemoveRedEye
                    }
                    val shortLabel = when (mode) {
                        CameraVisionMode.ORIGINAL -> "สีจริง"
                        CameraVisionMode.DALTONIZE -> "ช่วยแยกสี"
                        CameraVisionMode.SIMULATE -> "จำลองตาบอดสี"
                    }
                    FilterChip(
                        selected = cameraVisionMode == mode,
                        onClick = { onSelectMode(mode) },
                        leadingIcon = {
                            Icon(
                                imageVector = modeIcon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .testTag("vision_mode_${mode.id}")
                    )
                }
            }

            if (isFilterActive) {
                // Compact single-line Profile Toggle + Inline Intensity Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { showProfilePicker = !showProfilePicker },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.heightIn(min = 36.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (visionProfile == ColorVisionProfile.ACHROMATOPSIA) {
                                    "ขาว-ดำ"
                                } else {
                                    visionProfile.titleEn
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = if (effectiveExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "เลือกชนิดตาบอดสี",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )

                    Slider(
                        value = severityLevel,
                        onValueChange = onChangeSeverity,
                        valueRange = 0.1f..1.0f,
                        modifier = Modifier
                            .weight(1f)
                            .height(30.dp)
                            .testTag("severity_compensation_slider")
                    )

                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                AnimatedVisibility(visible = effectiveExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val quickProfiles = listOf(
                                ColorVisionProfile.PROTAN to "Protan",
                                ColorVisionProfile.DEUTAN to "Deutan",
                                ColorVisionProfile.TRITAN to "Tritan",
                                ColorVisionProfile.ACHROMATOPSIA to "ขาว-ดำ",
                                ColorVisionProfile.NONE to "ทั่วไป"
                            )
                            quickProfiles.forEach { (prof, label) ->
                                FilterChip(
                                    selected = visionProfile == prof,
                                    onClick = {
                                        onSelectProfile(prof)
                                        showProfilePicker = false
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (prof == ColorVisionProfile.ACHROMATOPSIA) {
                                                Icons.Rounded.Contrast
                                            } else {
                                                Icons.Rounded.Visibility
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondary
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .testTag("scan_profile_chip_${prof.id}")
                                )
                            }
                        }

                        if (cameraVisionMode == CameraVisionMode.SIMULATE && visionProfile == ColorVisionProfile.NONE) {
                            Text(
                                text = "เลือก Protan, Deutan, Tritan หรือ ขาว-ดำ เพื่อดูการจำลอง",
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
private fun ScanErrorOnlySection(
    messageTh: String,
    onRetryCamera: () -> Unit,
    onOpenGallery: () -> Unit
) {
    Column(
        modifier = Modifier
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
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onOpenGallery, modifier = Modifier.heightIn(min = 50.dp)) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("เลือกรูปจาก Gallery")
            }
            Button(onClick = onRetryCamera, modifier = Modifier.heightIn(min = 50.dp)) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("เปิดกล้องใหม่")
            }
        }
    }
}
