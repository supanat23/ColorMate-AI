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
import com.example.ai.ColorAnalysisService
import com.example.ai.GeminiColorAnalyzer
import com.example.color.ColorAddAssetRepository
import com.example.color.OfficialSymbolAssetStatus
import com.example.color.PixelColorAnalyzer
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.model.CameraVisionMode
import com.example.model.ColorAddMapping
import com.example.model.ColorAnalysisResult
import com.example.model.ColorVisionProfile
import com.example.model.PixelSampleResult
import com.example.voice.ThaiVoiceAssistant
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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

class ColorMateViewModel(
    private val appContext: Context,
    private val colorAnalysisService: ColorAnalysisService,
    private val preferencesRepository: UserPreferencesRepository,
    private val voiceAssistant: ThaiVoiceAssistant,
    private val assetRepository: ColorAddAssetRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UserPreferences()
        )

    private val _scanState = MutableStateFlow<ScanUiState>(ScanUiState.LiveCamera)
    val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

    private val _resultState = MutableStateFlow<ResultUiState>(ResultUiState.Empty)
    val resultState: StateFlow<ResultUiState> = _resultState.asStateFlow()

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
        viewModelScope.launch {
            val prepared = withContext(Dispatchers.Default) {
                scaleBitmapMax(bitmap, 1600)
            }
            val sample = withContext(Dispatchers.Default) {
                PixelColorAnalyzer.analyzeBitmapRegion(prepared, clampedX, clampedY)
            }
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
        // Reuse already-extracted scene palette so tapping or dragging the crosshair is instantaneous
        val updatedSample = PixelColorAnalyzer.analyzeCenterPatchQuick(
            bitmap = preview.bitmap,
            normalizedX = clampedX,
            normalizedY = clampedY,
            distinctColors = preview.pixelSample.imageDistinctColors
        )
        _scanState.value = preview.copy(
            normX = clampedX,
            normY = clampedY,
            pixelSample = updatedSample
        )
    }

    fun updateResultSamplePoint(normX: Float, normY: Float) {
        val ready = _resultState.value as? ResultUiState.Ready ?: return
        val clampedX = normX.coerceIn(0.01f, 0.99f)
        val clampedY = normY.coerceIn(0.01f, 0.99f)
        val currentPrefs = preferences.value
        val cachedDistinct = (_scanState.value as? ScanUiState.PreviewCaptured)?.pixelSample?.imageDistinctColors
            ?: PixelColorAnalyzer.extractDistinctImageColors(ready.bitmap)
        val updatedSample = PixelColorAnalyzer.analyzeCenterPatchQuick(
            bitmap = ready.bitmap,
            normalizedX = clampedX,
            normalizedY = clampedY,
            distinctColors = cachedDistinct
        )
        val updatedResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = updatedSample,
            visionProfile = currentPrefs.visionProfile,
            confusionAlertEnabled = currentPrefs.confusionAlertEnabled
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
        if (!isNetworkConnected()) {
            val localResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
                pixelSample = pixelSample,
                visionProfile = currentPrefs.visionProfile,
                confusionAlertEnabled = currentPrefs.confusionAlertEnabled
            )
            emitAnalysisReady(bitmap, normX, normY, pixelSample, localResult, currentPrefs, onSuccessNavigateToResult)
            return
        }

        _scanState.value = ScanUiState.Analyzing(bitmap, normX, normY, pixelSample)

        viewModelScope.launch {
            val result = try {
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
                            confusionAlertEnabled = currentPrefs.confusionAlertEnabled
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
                        confusionAlertEnabled = currentPrefs.confusionAlertEnabled
                    )
                }
            }

            emitAnalysisReady(bitmap, normX, normY, pixelSample, result, currentPrefs, onSuccessNavigateToResult)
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
        if (currentPrefs.voiceEnabled && currentPrefs.autoSpeakResult) {
            speakAnalysisResult(result, currentPrefs.speechRate)
        }
        onSuccessNavigateToResult()
    }

    fun resetToLiveCamera() {
        voiceAssistant.stop()
        _scanState.value = ScanUiState.LiveCamera
    }

    fun speakAnalysisResult(
        result: ColorAnalysisResult? = (_resultState.value as? ResultUiState.Ready)?.result,
        speechRate: Float = preferences.value.speechRate
    ) {
        if (result == null) return
        val sb = StringBuilder()
        sb.append("ตรวจพบ${result.objectNameTh} มี${result.colorNameTh} ")
        sb.append("${result.shadeDescriptionTh} ")
        sb.append("สัญลักษณ์ ColorADD ใช้สูตร ${result.colorAddMapping.formulaExpression} ")
        sb.append("${result.colorAddMapping.descriptionTh} ")
        if (result.isLowConfidence) {
            sb.append("คำเตือน ความมั่นใจต่ำ ผลลัพธ์อาจคลาดเคลื่อน แนะนำให้ถ่ายภาพใหม่ในที่แสงสว่างเพียงพอ ")
        }
        result.confusionWarning?.let { warning ->
            sb.append(warning.warningMessageTh)
        }
        voiceAssistant.speak(sb.toString(), speechRate)
    }

    fun speakConfusionWarningOnly() {
        val ready = _resultState.value as? ResultUiState.Ready ?: return
        val warning = ready.result.confusionWarning ?: return
        voiceAssistant.speak(warning.warningMessageTh, preferences.value.speechRate)
    }

    fun speakText(text: String) {
        voiceAssistant.speak(text, preferences.value.speechRate)
    }

    fun stopSpeaking() {
        voiceAssistant.stop()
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

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { preferencesRepository.setSpeechRate(rate) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { preferencesRepository.setFontScale(scale) }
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
