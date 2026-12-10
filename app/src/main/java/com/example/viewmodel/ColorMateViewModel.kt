package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.ColorAnalysisService
import com.example.ai.GeminiColorAnalyzer
import com.example.color.ColorAddAssetRepository
import com.example.color.ColorCalibrationEngine
import com.example.color.ColorComparator
import com.example.color.FruitRipenessAnalyzer
import com.example.color.OfficialSymbolAssetStatus
import com.example.color.PixelColorAnalyzer
import com.example.color.RgbChannelGains
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.data.history.ColorMateDatabase
import com.example.data.history.ScanHistoryEntity
import com.example.data.history.ScanHistoryRepository
import com.example.haptic.AndroidHapticFeedbackPlayer
import com.example.haptic.HapticFeedbackPlayer
import com.example.haptic.ScanHapticPattern
import com.example.model.AppLanguage
import com.example.model.CameraVisionMode
import com.example.model.ColorAddMapping
import com.example.model.ColorAnalysisResult
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.FruitType
import com.example.model.PixelSampleResult
import com.example.model.WhiteBalanceMode
import com.example.model.WhiteCalibrationProfile
import com.example.update.GitHubReleaseChecker
import com.example.update.GitHubReleaseInfo
import com.example.update.ReleaseCheckOutcome
import com.example.update.ReleaseLookupService
import com.example.voice.ThaiVoiceAssistant
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "ColorMateViewModel"

sealed interface ScanUiState {
    data object LiveCamera : ScanUiState
    data class PreviewCaptured(
        val bitmap: Bitmap,
        val normX: Float,
        val normY: Float,
        val pixelSample: PixelSampleResult
    ) : ScanUiState
    data class Analyzing(
        val bitmap: Bitmap,
        val normX: Float,
        val normY: Float,
        val pixelSample: PixelSampleResult
    ) : ScanUiState
    data class Error(
        val messageTh: String,
        val bitmap: Bitmap? = null,
        val normX: Float = 0.5f,
        val normY: Float = 0.5f,
        val pixelSample: PixelSampleResult? = null
    ) : ScanUiState
}

sealed interface ResultUiState {
    data object Empty : ResultUiState
    data class Ready(
        val bitmap: Bitmap,
        val normX: Float,
        val normY: Float,
        val result: ColorAnalysisResult
    ) : ResultUiState
}

sealed interface UpdateCheckUiState {
    data object Idle : UpdateCheckUiState
    data object Checking : UpdateCheckUiState
    data class UpToDate(val release: GitHubReleaseInfo) : UpdateCheckUiState
    data class UpdateAvailable(
        val release: GitHubReleaseInfo,
        val showPromptDialog: Boolean = true
    ) : UpdateCheckUiState
    data class Error(val messageTh: String) : UpdateCheckUiState
}

enum class VolumeCameraAction {
    CAPTURE,
    TOGGLE_FREEZE
}

data class DualCompareState(
    val isCompareMode: Boolean = false,
    val activePointIsB: Boolean = false,
    val pointBNormX: Float = 0.72f,
    val pointBNormY: Float = 0.50f,
    val sampleB: PixelSampleResult? = null
)

class ColorMateViewModel(
    private val appContext: Context,
    private val colorAnalysisService: ColorAnalysisService,
    private val preferencesRepository: UserPreferencesRepository,
    private val voiceAssistant: ThaiVoiceAssistant,
    private val assetRepository: ColorAddAssetRepository,
    private val hapticPlayer: HapticFeedbackPlayer = AndroidHapticFeedbackPlayer(appContext),
    private val releaseLookupService: ReleaseLookupService = GitHubReleaseChecker(),
    private val scanHistoryRepository: ScanHistoryRepository = ScanHistoryRepository(
        dao = ColorMateDatabase.getInstance(appContext).scanHistoryDao(),
        thumbnailDir = File(appContext.filesDir, "scan_thumbs")
    ),
    private val isNetworkAvailable: (() -> Boolean)? = null
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserPreferences(appLanguage = AppLanguage.systemDefault())
        )

    val scanHistory: StateFlow<List<ScanHistoryEntity>> = scanHistoryRepository.historyFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val _scanState = MutableStateFlow<ScanUiState>(ScanUiState.LiveCamera)
    val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

    private val _resultState = MutableStateFlow<ResultUiState>(ResultUiState.Empty)
    val resultState: StateFlow<ResultUiState> = _resultState.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateCheckUiState>(UpdateCheckUiState.Idle)
    val updateState: StateFlow<UpdateCheckUiState> = _updateState.asStateFlow()

    private val _selectedFruit = MutableStateFlow<FruitType?>(null)
    val selectedFruit: StateFlow<FruitType?> = _selectedFruit.asStateFlow()

    private val _highlightTargetColor = MutableStateFlow(ColorFamily.RED)
    val highlightTargetColor: StateFlow<ColorFamily> = _highlightTargetColor.asStateFlow()

    private val _dualCompareState = MutableStateFlow(DualCompareState())
    val dualCompareState: StateFlow<DualCompareState> = _dualCompareState.asStateFlow()

    private val _whiteBalanceMode = MutableStateFlow(WhiteBalanceMode.AUTO_GRAY_WORLD)
    val whiteBalanceMode: StateFlow<WhiteBalanceMode> = _whiteBalanceMode.asStateFlow()

    private val _whiteCardProfile = MutableStateFlow<WhiteCalibrationProfile?>(null)
    val whiteCardProfile: StateFlow<WhiteCalibrationProfile?> = _whiteCardProfile.asStateFlow()

    private val _isPickingWhiteCard = MutableStateFlow(false)
    val isPickingWhiteCard: StateFlow<Boolean> = _isPickingWhiteCard.asStateFlow()

    private val _ambientLux = MutableStateFlow<Float?>(null)
    val ambientLux: StateFlow<Float?> = _ambientLux.asStateFlow()

    private var cachedAutoWbGains: RgbChannelGains? = null
    private var analyzeJob: Job? = null
    private var imageSessionToken: Long = 0L

    private val _volumeCameraEvents = MutableSharedFlow<VolumeCameraAction>(extraBufferCapacity = 4)
    val volumeCameraEvents: SharedFlow<VolumeCameraAction> = _volumeCameraEvents.asSharedFlow()

    private var lastSavedHistoryId: Long? = null

    val isSpeaking: StateFlow<Boolean> = voiceAssistant.isSpeaking
    val isThaiTtsAvailable: StateFlow<Boolean> = voiceAssistant.isThaiAvailable
    val ttsStatusNote: StateFlow<String?> = voiceAssistant.statusNote

    val installedOfficialSymbolsCount: Int
        get() = assetRepository.installedOfficialCount()

    fun getOfficialSymbolStatus(mapping: ColorAddMapping): OfficialSymbolAssetStatus =
        assetRepository.loadSymbolAsset(mapping)

    fun onBitmapCaptured(
        bitmap: Bitmap,
        initialNormX: Float = 0.5f,
        initialNormY: Float = 0.5f
    ) {
        val clampedX = initialNormX.coerceIn(0.02f, 0.98f)
        val clampedY = initialNormY.coerceIn(0.02f, 0.98f)
        analyzeJob?.cancel()
        analyzeJob = null
        imageSessionToken += 1L
        val captureToken = imageSessionToken
        // Reset fruit selection & compare state when starting a new image so color analysis stays default
        _selectedFruit.value = null
        _dualCompareState.value = DualCompareState()
        _isPickingWhiteCard.value = false
        viewModelScope.launch {
            val prepared = withContext(Dispatchers.Default) {
                scaleBitmapMax(bitmap, 1600)
            }
            val autoGains = withContext(Dispatchers.Default) {
                ColorCalibrationEngine.estimateAutoWhiteBalanceGains(prepared)
            }
            cachedAutoWbGains = autoGains
            val effectiveGains = currentEffectiveGains(prepared)
            val sample = withContext(Dispatchers.Default) {
                PixelColorAnalyzer.analyzeBitmapRegion(
                    bitmap = prepared,
                    normalizedX = clampedX,
                    normalizedY = clampedY,
                    gains = effectiveGains,
                    ambientLux = _ambientLux.value
                )
            }
            if (captureToken != imageSessionToken) return@launch
            _scanState.value = ScanUiState.PreviewCaptured(
                bitmap = prepared,
                normX = clampedX,
                normY = clampedY,
                pixelSample = sample
            )
        }
    }

    fun onImagePicked(uri: Uri) {
        viewModelScope.launch {
            try {
                val decoded = withContext(Dispatchers.IO) {
                    decodeBitmapFromUri(uri)
                }
                if (decoded == null) {
                    _scanState.value = ScanUiState.Error(
                        messageTh = "ไม่สามารถอ่านไฟล์รูปภาพที่เลือกได้ กรุณาลองเลือกรูปภาพอื่น"
                    )
                    return@launch
                }
                onBitmapCaptured(decoded)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load selected gallery image", e)
                _scanState.value = ScanUiState.Error(
                    messageTh = "เกิดข้อผิดพลาดในการเปิดรูปภาพ: ${e.localizedMessage ?: "ไม่ทราบสาเหตุ"}"
                )
            }
        }
    }

    fun onTapSamplePoint(normX: Float, normY: Float) {
        val current = _scanState.value
        val preview = when (current) {
            is ScanUiState.PreviewCaptured -> current
            is ScanUiState.Error -> {
                if (current.bitmap != null && current.pixelSample != null) {
                    ScanUiState.PreviewCaptured(
                        bitmap = current.bitmap,
                        normX = current.normX,
                        normY = current.normY,
                        pixelSample = current.pixelSample
                    )
                } else {
                    return
                }
            }
            else -> return
        }
        val clampedX = normX.coerceIn(0.01f, 0.99f)
        val clampedY = normY.coerceIn(0.01f, 0.99f)

        if (_isPickingWhiteCard.value) {
            calibrateWhiteCardFromPoint(clampedX, clampedY)
            return
        }

        val gains = currentEffectiveGains(preview.bitmap)
        val updatedSample = PixelColorAnalyzer.analyzeCenterPatchQuick(
            bitmap = preview.bitmap,
            normalizedX = clampedX,
            normalizedY = clampedY,
            distinctColors = preview.pixelSample.imageDistinctColors,
            gains = gains,
            ambientLux = _ambientLux.value
        )

        val compare = _dualCompareState.value
        if (compare.isCompareMode && compare.activePointIsB) {
            _dualCompareState.value = compare.copy(
                pointBNormX = clampedX,
                pointBNormY = clampedY,
                sampleB = updatedSample
            )
        } else {
            _scanState.value = preview.copy(
                normX = clampedX,
                normY = clampedY,
                pixelSample = updatedSample
            )
        }
    }

    fun toggleCompareMode() {
        val preview = _scanState.value as? ScanUiState.PreviewCaptured ?: return
        val currentCompare = _dualCompareState.value
        if (currentCompare.isCompareMode) {
            _dualCompareState.value = DualCompareState()
            return
        }
        val bx = if (preview.normX < 0.5f) 0.75f else 0.25f
        val by = preview.normY
        val gains = currentEffectiveGains(preview.bitmap)
        val sampleB = PixelColorAnalyzer.analyzeCenterPatchQuick(
            bitmap = preview.bitmap,
            normalizedX = bx,
            normalizedY = by,
            distinctColors = preview.pixelSample.imageDistinctColors,
            gains = gains,
            ambientLux = _ambientLux.value
        )
        _dualCompareState.value = DualCompareState(
            isCompareMode = true,
            activePointIsB = true,
            pointBNormX = bx,
            pointBNormY = by,
            sampleB = sampleB
        )
    }

    fun updateAmbientLux(lux: Float?) {
        _ambientLux.value = lux
    }

    fun toggleAutoWhiteBalance() {
        val nextMode = when (_whiteBalanceMode.value) {
            WhiteBalanceMode.OFF -> if (_whiteCardProfile.value != null) WhiteBalanceMode.WHITE_CARD else WhiteBalanceMode.AUTO_GRAY_WORLD
            WhiteBalanceMode.AUTO_GRAY_WORLD -> WhiteBalanceMode.OFF
            WhiteBalanceMode.WHITE_CARD -> WhiteBalanceMode.AUTO_GRAY_WORLD
        }
        _whiteBalanceMode.value = nextMode
        _isPickingWhiteCard.value = false
        recalculateActiveSamples()
    }

    fun toggleWhiteCardPickMode() {
        _isPickingWhiteCard.value = !_isPickingWhiteCard.value
    }

    fun calibrateWhiteCardFromPoint(normX: Float, normY: Float): Boolean {
        val preview = _scanState.value as? ScanUiState.PreviewCaptured ?: return false
        val (rawR, rawG, rawB) = PixelColorAnalyzer.sampleRawMedianRgb(preview.bitmap, normX, normY)
        return calibrateWhiteCardFromRgb(rawR, rawG, rawB)
    }

    fun calibrateWhiteCardFromRgb(rawR: Int, rawG: Int, rawB: Int): Boolean {
        val profile = ColorCalibrationEngine.buildWhiteCardProfile(rawR, rawG, rawB) ?: run {
            _isPickingWhiteCard.value = false
            return false
        }
        _whiteCardProfile.value = profile
        _whiteBalanceMode.value = WhiteBalanceMode.WHITE_CARD
        _isPickingWhiteCard.value = false
        recalculateActiveSamples()
        return true
    }

    fun clearWhiteCardCalibration() {
        _whiteCardProfile.value = null
        _isPickingWhiteCard.value = false
        if (_whiteBalanceMode.value == WhiteBalanceMode.WHITE_CARD) {
            _whiteBalanceMode.value = WhiteBalanceMode.AUTO_GRAY_WORLD
        }
        recalculateActiveSamples()
    }

    private fun currentEffectiveGains(bitmap: Bitmap? = null): RgbChannelGains {
        return ColorCalibrationEngine.resolveEffectiveGains(
            mode = _whiteBalanceMode.value,
            whiteCard = _whiteCardProfile.value,
            bitmap = bitmap,
            cachedAutoGains = cachedAutoWbGains
        )
    }

    private fun recalculateActiveSamples() {
        val preview = _scanState.value as? ScanUiState.PreviewCaptured ?: return
        val sessionToken = imageSessionToken
        val mode = _whiteBalanceMode.value
        val card = _whiteCardProfile.value
        val cachedAuto = cachedAutoWbGains
        val lux = _ambientLux.value
        val compare = _dualCompareState.value
        viewModelScope.launch {
            val (updatedSample, updatedB) = withContext(Dispatchers.Default) {
                val gains = ColorCalibrationEngine.resolveEffectiveGains(
                    mode = mode,
                    whiteCard = card,
                    bitmap = preview.bitmap,
                    cachedAutoGains = cachedAuto
                )
                val mainSample = PixelColorAnalyzer.analyzeBitmapRegion(
                    bitmap = preview.bitmap,
                    normalizedX = preview.normX,
                    normalizedY = preview.normY,
                    gains = gains,
                    ambientLux = lux
                )
                val bSample = if (compare.isCompareMode) {
                    PixelColorAnalyzer.analyzeCenterPatchQuick(
                        bitmap = preview.bitmap,
                        normalizedX = compare.pointBNormX,
                        normalizedY = compare.pointBNormY,
                        distinctColors = mainSample.imageDistinctColors,
                        gains = gains,
                        ambientLux = lux
                    )
                } else {
                    null
                }
                mainSample to bSample
            }
            if (sessionToken != imageSessionToken) return@launch
            val currentPreview = _scanState.value as? ScanUiState.PreviewCaptured ?: return@launch
            if (currentPreview.bitmap !== preview.bitmap) return@launch
            _scanState.value = currentPreview.copy(pixelSample = updatedSample)
            if (updatedB != null && _dualCompareState.value.isCompareMode) {
                _dualCompareState.value = _dualCompareState.value.copy(sampleB = updatedB)
            }
        }
    }

    fun setCompareActivePoint(isPointB: Boolean) {
        val currentCompare = _dualCompareState.value
        if (!currentCompare.isCompareMode) return
        _dualCompareState.value = currentCompare.copy(activePointIsB = isPointB)
    }

    fun speakDualComparison() {
        val preview = _scanState.value as? ScanUiState.PreviewCaptured ?: return
        val sampleB = _dualCompareState.value.sampleB ?: return
        val prefs = preferences.value
        val comparison = ColorComparator.compare(preview.pixelSample, sampleB, prefs.visionProfile)
        val thText = buildString {
            append(comparison.summaryTh)
            comparison.riskWarningTh?.let {
                append(" ")
                append(it)
            }
        }
        val enText = buildString {
            append(comparison.summaryEn)
            comparison.riskWarningEn?.let {
                append(" ")
                append(it)
            }
        }
        voiceAssistant.speakBilingual(
            thaiText = thText,
            englishText = enText,
            speechRate = prefs.speechRate,
            language = prefs.appLanguage
        )
    }

    fun setHighlightTargetColor(family: ColorFamily) {
        _highlightTargetColor.value = family
    }

    fun dispatchVolumeCameraAction(action: VolumeCameraAction): Boolean {
        if (_scanState.value !is ScanUiState.LiveCamera) return false
        return _volumeCameraEvents.tryEmit(action)
    }

    fun updateResultSamplePoint(normX: Float, normY: Float) {
        val ready = _resultState.value as? ResultUiState.Ready ?: return
        val clampedX = normX.coerceIn(0.01f, 0.99f)
        val clampedY = normY.coerceIn(0.01f, 0.99f)
        val currentPrefs = preferences.value
        val cachedDistinct = (_scanState.value as? ScanUiState.PreviewCaptured)?.pixelSample?.imageDistinctColors
            ?: PixelColorAnalyzer.extractDistinctImageColors(ready.bitmap)
        val gains = currentEffectiveGains(ready.bitmap)
        val updatedSample = PixelColorAnalyzer.analyzeCenterPatchQuick(
            bitmap = ready.bitmap,
            normalizedX = clampedX,
            normalizedY = clampedY,
            distinctColors = cachedDistinct,
            gains = gains,
            ambientLux = _ambientLux.value
        )
        val updatedResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = updatedSample,
            visionProfile = currentPrefs.visionProfile,
            confusionAlertEnabled = currentPrefs.confusionAlertEnabled,
            selectedFruit = _selectedFruit.value
        )
        _resultState.value = ready.copy(
            normX = clampedX,
            normY = clampedY,
            result = updatedResult
        )
        val currentScan = _scanState.value
        if (currentScan is ScanUiState.PreviewCaptured && currentScan.bitmap === ready.bitmap) {
            _scanState.value = currentScan.copy(
                normX = clampedX,
                normY = clampedY,
                pixelSample = updatedSample
            )
        }
    }

    fun selectFruit(fruit: FruitType?) {
        _selectedFruit.value = fruit
        val ready = _resultState.value as? ResultUiState.Ready ?: return
        val activeResult = ready.result
        // Evaluate ripeness only when user explicitly selects a fruit
        val updatedRipeness = fruit?.let { selected ->
            FruitRipenessAnalyzer.evaluateByColor(
                fruitType = selected,
                family = activeResult.colorFamily,
                shade = activeResult.shadeIntensity,
                detectedColorTh = activeResult.colorNameTh,
                detectedColorEn = activeResult.colorNameEn,
                isManualSelection = true
            )
        }
        // Keep original objectName so clearing fruit selection reverts cleanly
        val updatedResult = activeResult.copy(
            fruitRipeness = updatedRipeness
        )
        _resultState.value = ready.copy(result = updatedResult)
        val savedId = lastSavedHistoryId
        if (savedId != null) {
            val visionProf = preferences.value.visionProfile
            val existingEntry = scanHistory.value.firstOrNull { it.id == savedId }
            viewModelScope.launch {
                runCatching {
                    val entity = ScanHistoryEntity.fromResult(
                        result = updatedResult,
                        visionProfile = visionProf,
                        timestampMillis = existingEntry?.timestampMillis ?: System.currentTimeMillis(),
                        thumbnailPath = existingEntry?.thumbnailPath,
                        isFavorite = existingEntry?.isFavorite ?: false
                    ).copy(id = savedId)
                    scanHistoryRepository.insertEntity(entity)
                }.onFailure { err ->
                    Log.w(TAG, "Failed updating saved history entry with fruit selection", err)
                }
            }
        }
        if (updatedRipeness != null && preferences.value.voiceEnabled) {
            speakFruitRipeness(updatedRipeness)
        }
    }

    fun analyzeCurrentSelection(onSuccessNavigateToResult: () -> Unit) {
        val current = _scanState.value
        val (bitmap, normX, normY, pixelSample) = when (current) {
            is ScanUiState.PreviewCaptured -> Quad(current.bitmap, current.normX, current.normY, current.pixelSample)
            is ScanUiState.Error -> {
                if (current.bitmap != null && current.pixelSample != null) {
                    Quad(current.bitmap, current.normX, current.normY, current.pixelSample)
                } else {
                    return
                }
            }
            else -> return
        }

        val currentPrefs = preferences.value
        val activeFruit = _selectedFruit.value
        if (!isNetworkConnected()) {
            val localResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
                pixelSample = pixelSample,
                visionProfile = currentPrefs.visionProfile,
                confusionAlertEnabled = currentPrefs.confusionAlertEnabled,
                selectedFruit = activeFruit
            )
            emitAnalysisReady(bitmap, normX, normY, pixelSample, localResult, currentPrefs, onSuccessNavigateToResult)
            return
        }

        analyzeJob?.cancel()
        val activeSession = imageSessionToken
        _scanState.value = ScanUiState.Analyzing(bitmap, normX, normY, pixelSample)

        analyzeJob = viewModelScope.launch {
            val rawResult = try {
                colorAnalysisService.analyzeColor(
                    bitmap = bitmap,
                    normalizedX = normX,
                    normalizedY = normY,
                    pixelSample = pixelSample,
                    visionProfile = currentPrefs.visionProfile,
                    confusionAlertEnabled = currentPrefs.confusionAlertEnabled
                )
            } catch (e: CancellationException) {
                if (e is TimeoutCancellationException) {
                    Log.w(TAG, "Online color analysis timed out, falling back to local pixel analyzer", e)
                    withContext(Dispatchers.Default) {
                        PixelColorAnalyzer.buildLocalColorAnalysisResult(
                            pixelSample = pixelSample,
                            visionProfile = currentPrefs.visionProfile,
                            confusionAlertEnabled = currentPrefs.confusionAlertEnabled,
                            selectedFruit = activeFruit
                        )
                    }
                } else {
                    throw e
                }
            } catch (e: Exception) {
                Log.w(TAG, "Online AI unavailable, falling back to local pixel analyzer", e)
                withContext(Dispatchers.Default) {
                    PixelColorAnalyzer.buildLocalColorAnalysisResult(
                        pixelSample = pixelSample,
                        visionProfile = currentPrefs.visionProfile,
                        confusionAlertEnabled = currentPrefs.confusionAlertEnabled,
                        selectedFruit = activeFruit
                    )
                }
            }

            if (activeSession != imageSessionToken) return@launch

            // Evaluate ripeness only when user explicitly selected a fruit
            val finalResult = if (activeFruit != null) {
                rawResult.copy(
                    fruitRipeness = FruitRipenessAnalyzer.evaluate(
                        fruitType = activeFruit,
                        pixelSample = pixelSample,
                        isManualSelection = true
                    )
                )
            } else {
                rawResult.copy(
                    fruitRipeness = null
                )
            }

            emitAnalysisReady(bitmap, normX, normY, pixelSample, finalResult, currentPrefs, onSuccessNavigateToResult)
        }
    }

    private fun emitAnalysisReady(
        bitmap: Bitmap,
        normX: Float,
        normY: Float,
        pixelSample: PixelSampleResult,
        result: ColorAnalysisResult,
        currentPrefs: UserPreferences,
        onSuccessNavigateToResult: () -> Unit
    ) {
        _resultState.value = ResultUiState.Ready(
            bitmap = bitmap,
            normX = normX,
            normY = normY,
            result = result
        )
        _scanState.value = ScanUiState.PreviewCaptured(bitmap, normX, normY, pixelSample)
        viewModelScope.launch {
            runCatching {
                lastSavedHistoryId = scanHistoryRepository.saveScanResult(
                    result = result,
                    visionProfile = currentPrefs.visionProfile,
                    sourceBitmap = bitmap,
                    normX = normX,
                    normY = normY
                )
            }.onFailure { err ->
                Log.w(TAG, "Failed saving scan result to Room history", err)
            }
        }
        if (currentPrefs.voiceEnabled && currentPrefs.autoSpeakResult) {
            speakAnalysisResult(result, currentPrefs.speechRate)
        }
        onSuccessNavigateToResult()
    }

    fun resetToLiveCamera() {
        analyzeJob?.cancel()
        analyzeJob = null
        imageSessionToken += 1L
        voiceAssistant.stop()
        _isPickingWhiteCard.value = false
        _dualCompareState.value = DualCompareState()
        _scanState.value = ScanUiState.LiveCamera
    }

    fun speakAnalysisResult(
        result: ColorAnalysisResult? = (_resultState.value as? ResultUiState.Ready)?.result,
        speechRate: Float = preferences.value.speechRate,
        language: AppLanguage = preferences.value.appLanguage
    ) {
        if (result == null) return
        val sbTh = StringBuilder().apply {
            append("ตรวจพบ${result.objectNameTh} มี${result.colorNameTh} ")
            append("${result.shadeDescriptionTh} ")
            result.fruitRipeness?.let { ripeness ->
                append("ความสุกผลไม้: ${ripeness.fruitNameTh} ตรวจจับ${ripeness.detectedColorTh} สถานะ ${ripeness.stage.labelTh} ${ripeness.adviceTh} ")
            }
            append("สัญลักษณ์ ColorADD ใช้สูตร ${result.colorAddMapping.formulaExpression} ")
            append("${result.colorAddMapping.descriptionTh} ")
            if (result.isLowConfidence) {
                append("คำเตือน ความมั่นใจต่ำ ผลลัพธ์อาจคลาดเคลื่อน แนะนำให้ถ่ายภาพใหม่ในที่แสงสว่างเพียงพอ ")
            }
            result.confusionWarning?.let { warning ->
                append(warning.warningMessageTh)
            }
        }

        val sbEn = StringBuilder().apply {
            append("Detected ${result.objectNameEn}, color ${result.colorNameEn}, ${result.shadeDescriptionEn}. ")
            result.fruitRipeness?.let { ripeness ->
                append("Fruit ripeness: ${ripeness.fruitNameEn}, detected ${ripeness.detectedColorEn}, status ${ripeness.stage.labelEn}. ${ripeness.adviceEn} ")
            }
            append("ColorADD symbol formula ${result.colorAddMapping.formulaExpression}, ${result.colorAddMapping.descriptionEn}. ")
            if (result.isLowConfidence) {
                append("Warning: low confidence, please retake in brighter lighting. ")
            }
            result.confusionWarning?.let { warning ->
                if (warning.warningMessageEn.isNotBlank()) append(warning.warningMessageEn)
            }
        }

        voiceAssistant.speakBilingual(
            thaiText = sbTh.toString(),
            englishText = sbEn.toString(),
            speechRate = speechRate,
            language = language
        )
    }

    fun speakFruitRipeness(
        ripeness: com.example.model.FruitRipenessAssessment? = (_resultState.value as? ResultUiState.Ready)?.result?.fruitRipeness
    ) {
        if (ripeness == null) return
        val prefs = preferences.value
        val th = "${ripeness.fruitNameTh} ตรวจจับ${ripeness.detectedColorTh} สถานะ ${ripeness.stage.labelTh} ${ripeness.adviceTh}"
        val en = "${ripeness.fruitNameEn}, detected ${ripeness.detectedColorEn}, ${ripeness.stage.labelEn}. ${ripeness.adviceEn}"
        voiceAssistant.speakBilingual(th, en, prefs.speechRate, prefs.appLanguage)
    }

    fun speakConfusionWarningOnly() {
        val ready = _resultState.value as? ResultUiState.Ready ?: return
        val warning = ready.result.confusionWarning ?: return
        val prefs = preferences.value
        voiceAssistant.speakBilingual(
            thaiText = warning.warningMessageTh,
            englishText = warning.warningMessageEn.ifBlank { warning.warningMessageTh },
            speechRate = prefs.speechRate,
            language = prefs.appLanguage
        )
    }

    fun speakText(text: String) {
        voiceAssistant.speak(text, preferences.value.speechRate, preferences.value.appLanguage)
    }

    fun speakBilingualText(thaiText: String, englishText: String) {
        val prefs = preferences.value
        voiceAssistant.speakBilingual(thaiText, englishText, prefs.speechRate, prefs.appLanguage)
    }

    fun speakHistoryEntry(entry: ScanHistoryEntity) {
        val reconstructed = entry.toColorAnalysisResult()
        speakAnalysisResult(
            result = reconstructed,
            speechRate = preferences.value.speechRate,
            language = preferences.value.appLanguage
        )
    }

    fun toggleHistoryFavorite(id: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            scanHistoryRepository.setFavorite(id, isFavorite)
        }
    }

    fun deleteHistoryEntry(id: Long) {
        if (lastSavedHistoryId == id) lastSavedHistoryId = null
        viewModelScope.launch {
            scanHistoryRepository.deleteEntry(id)
        }
    }

    fun clearScanHistory() {
        lastSavedHistoryId = null
        viewModelScope.launch {
            scanHistoryRepository.clearHistory()
        }
    }

    fun stopSpeaking() {
        voiceAssistant.stop()
    }

    fun completeLanguageSetup(language: AppLanguage) {
        viewModelScope.launch { preferencesRepository.completeLanguageSetup(language) }
    }

    fun completeOnboarding(
        profile: ColorVisionProfile,
        themeOverride: ColorVisionProfile?
    ) {
        viewModelScope.launch { preferencesRepository.completeOnboarding(profile, themeOverride) }
    }

    fun setVisionProfile(profile: ColorVisionProfile) {
        viewModelScope.launch { preferencesRepository.setVisionProfile(profile) }
    }

    fun setThemeProfileOverride(themeProfile: ColorVisionProfile?) {
        viewModelScope.launch { preferencesRepository.setThemeProfileOverride(themeProfile) }
    }

    fun setCameraVisionMode(mode: CameraVisionMode) {
        viewModelScope.launch { preferencesRepository.setCameraVisionMode(mode) }
    }

    fun setNormalVisionFilterEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNormalVisionFilterEnabled(enabled) }
    }

    fun setSeverityLevel(severity: Float) {
        viewModelScope.launch { preferencesRepository.setSeverityLevel(severity) }
    }

    fun setVoiceEnabled(enabled: Boolean) {
        if (!enabled) voiceAssistant.stop()
        viewModelScope.launch { preferencesRepository.setVoiceEnabled(enabled) }
    }

    fun setAutoSpeakResult(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutoSpeakResult(enabled) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticEnabled(enabled) }
    }

    fun playHaptic(pattern: ScanHapticPattern) {
        hapticPlayer.play(pattern, preferences.value.hapticEnabled)
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { preferencesRepository.setSpeechRate(rate) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { preferencesRepository.setFontScale(scale) }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesRepository.setAppLanguage(language) }
    }

    fun setConfusionAlertEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setConfusionAlertEnabled(enabled) }
    }

    fun toggleLessonCompleted(lessonId: String) {
        viewModelScope.launch { preferencesRepository.toggleLessonCompleted(lessonId) }
    }

    fun recordMatchingScore(score: Int) {
        viewModelScope.launch { preferencesRepository.recordMatchingScore(score) }
    }

    fun recordQuizResult(score: Int) {
        viewModelScope.launch { preferencesRepository.recordQuizResult(score) }
    }

    fun setGithubRepo(repoInput: String) {
        val normalized = GitHubReleaseChecker.normalizeRepoSlug(repoInput) ?: repoInput.trim()
        viewModelScope.launch { preferencesRepository.setGithubRepo(normalized) }
        if (_updateState.value is UpdateCheckUiState.Error) {
            _updateState.value = UpdateCheckUiState.Idle
        }
    }

    fun checkLatestAppUpdate(repoOverride: String? = null) {
        val targetRepo = (repoOverride ?: preferences.value.githubRepo).trim()
        val normalized = GitHubReleaseChecker.normalizeRepoSlug(targetRepo)
        if (normalized == null) {
            _updateState.value = UpdateCheckUiState.Error(
                "กรุณาระบุชื่อ GitHub Repository เช่น username/colormate-ai หรือวางลิงก์ GitHub ของคุณ"
            )
            return
        }
        if (normalized != preferences.value.githubRepo) {
            viewModelScope.launch { preferencesRepository.setGithubRepo(normalized) }
        }
        _updateState.value = UpdateCheckUiState.Checking
        viewModelScope.launch {
            val outcome = releaseLookupService.checkLatestRelease(
                repoInput = normalized,
                currentVersionName = BuildConfig.VERSION_NAME,
                currentCommitSha = BuildConfig.BUILD_COMMIT_SHA
            )
            _updateState.value = when (outcome) {
                is ReleaseCheckOutcome.UpdateAvailable ->
                    UpdateCheckUiState.UpdateAvailable(release = outcome.release, showPromptDialog = true)
                is ReleaseCheckOutcome.UpToDate ->
                    UpdateCheckUiState.UpToDate(release = outcome.release)
                is ReleaseCheckOutcome.Error ->
                    UpdateCheckUiState.Error(messageTh = outcome.messageTh)
            }
        }
    }

    fun dismissUpdatePromptDialog() {
        val current = _updateState.value as? UpdateCheckUiState.UpdateAvailable ?: return
        _updateState.value = current.copy(showPromptDialog = false)
    }

    override fun onCleared() {
        super.onCleared()
        voiceAssistant.shutdown()
    }

    private fun decodeBitmapFromUri(uri: Uri): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(appContext.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = false
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }
    }

    private fun scaleBitmapMax(source: Bitmap, maxDim: Int): Bitmap {
        val largest = max(source.width, source.height)
        if (largest <= maxDim) return source
        val scale = maxDim.toFloat() / largest.toFloat()
        val w = (source.width * scale).roundToInt().coerceAtLeast(1)
        val h = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, w, h, true)
    }

    private fun isNetworkConnected(): Boolean {
        isNetworkAvailable?.let { return it() }
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun mapAiErrorMessage(e: Exception): String {
        val msg = e.message.orEmpty()
        val lower = msg.lowercase()
        return when {
            "403" in lower || "app check" in lower ->
                "ระบบยืนยันตัวตน AI (App Check) ปฏิเสธคำขอ: $msg"
            "quota" in lower || "429" in lower ->
                "ขณะนี้มีผู้ใช้งาน AI จำนวนมาก กรุณารอสักครู่แล้วลองใหม่อีกครั้ง"
            "network" in lower || "unable to resolve host" in lower || "socket" in lower ->
                "การเชื่อมต่ออินเทอร์เน็ตขัดข้อง ไม่สามารถส่งภาพไปวิเคราะห์ได้ กรุณาลองใหม่"
            else ->
                "AI ไม่สามารถวิเคราะห์ภาพได้ในขณะนี้: ${msg.ifBlank { "กรุณาลองถ่ายภาพใหม่ในที่แสงสว่างชัดเจน" }}"
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ColorMateViewModel(
                appContext = application.applicationContext,
                colorAnalysisService = GeminiColorAnalyzer(),
                preferencesRepository = UserPreferencesRepository(application.applicationContext),
                voiceAssistant = ThaiVoiceAssistant(application.applicationContext),
                assetRepository = ColorAddAssetRepository(application.applicationContext)
            ) as T
        }
    }
}
