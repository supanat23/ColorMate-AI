package com.example.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.model.AppLanguage
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "ThaiVoiceAssistant"

open class ThaiVoiceAssistant(context: Context) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isThaiAvailable = MutableStateFlow(true)
    val isThaiAvailable: StateFlow<Boolean> = _isThaiAvailable.asStateFlow()

    private val _isEnglishAvailable = MutableStateFlow(true)
    val isEnglishAvailable: StateFlow<Boolean> = _isEnglishAvailable.asStateFlow()

    private val _statusNote = MutableStateFlow<String?>(null)
    val statusNote: StateFlow<String?> = _statusNote.asStateFlow()

    private val thaiLocale = Locale.forLanguageTag("th-TH")
    private val englishLocale = Locale.US

    private data class QueuedFollowUp(
        val afterUtteranceId: String,
        val englishText: String,
        val rate: Float
    )

    private var pendingStart: Triple<String, String?, Pair<Float, AppLanguage>>? = null
    private var followUpEnglish: QueuedFollowUp? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val thSupport = tts?.isLanguageAvailable(thaiLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                val enSupport = tts?.isLanguageAvailable(englishLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED

                val thOk = thSupport >= TextToSpeech.LANG_AVAILABLE
                val enOk = enSupport >= TextToSpeech.LANG_AVAILABLE
                _isThaiAvailable.value = thOk
                _isEnglishAvailable.value = enOk

                if (thOk) {
                    tts?.language = thaiLocale
                } else if (enOk) {
                    tts?.language = englishLocale
                } else {
                    tts?.language = Locale.getDefault()
                }

                _statusNote.value = when {
                    !thOk && !enOk ->
                        "อุปกรณ์ยังไม่มีชุดเสียงไทยและอังกฤษ ระบบจะใช้เสียงเริ่มต้นแทน"
                    !thOk ->
                        "อุปกรณ์ยังไม่มีชุดเสียงภาษาไทย ใช้เสียงเริ่มต้นสำหรับไทย"
                    !enOk ->
                        "Device lacks English TTS voice data; using default voice for English."
                    else -> null
                }

                isInitialized = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        val pending = followUpEnglish
                        if (pending != null && utteranceId == pending.afterUtteranceId) {
                            followUpEnglish = null
                            speakSingleLocale(
                                text = pending.englishText,
                                locale = if (_isEnglishAvailable.value) englishLocale else Locale.getDefault(),
                                speechRate = pending.rate,
                                utteranceId = "colormate_en_${System.currentTimeMillis()}"
                            )
                        } else {
                            _isSpeaking.value = false
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        followUpEnglish = null
                        _isSpeaking.value = false
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        followUpEnglish = null
                        _isSpeaking.value = false
                    }
                })

                pendingStart?.let { (thText, enText, rateAndLang) ->
                    pendingStart = null
                    val (rate, lang) = rateAndLang
                    if (enText != null) {
                        speakBilingual(thText, enText, rate, lang)
                    } else {
                        speak(thText, rate, lang)
                    }
                }
            } else {
                isInitialized = false
                _isThaiAvailable.value = false
                _isEnglishAvailable.value = false
                _statusNote.value = "ไม่สามารถเริ่มต้นระบบอ่านออกเสียงบนอุปกรณ์นี้ได้"
                Log.e(TAG, "TextToSpeech init failed with status=$status")
            }
        }
    }

    open fun speak(
        text: String,
        speechRate: Float = 1.0f,
        language: AppLanguage = AppLanguage.THAI
    ) {
        if (text.isBlank()) return
        if (!isInitialized) {
            pendingStart = Triple(text, null, speechRate to language)
            return
        }
        followUpEnglish = null
        val targetLocale = when (language) {
            AppLanguage.ENGLISH -> if (_isEnglishAvailable.value) englishLocale else Locale.getDefault()
            AppLanguage.THAI -> if (_isThaiAvailable.value) thaiLocale else Locale.getDefault()
        }
        speakSingleLocale(
            text = text,
            locale = targetLocale,
            speechRate = speechRate,
            utteranceId = "colormate_${System.currentTimeMillis()}"
        )
    }

    open fun speakBilingual(
        thaiText: String,
        englishText: String,
        speechRate: Float = 1.0f,
        language: AppLanguage = AppLanguage.THAI
    ) {
        val cleanTh = thaiText.trim()
        val cleanEn = englishText.trim()
        if (cleanTh.isBlank() && cleanEn.isBlank()) return

        if (!isInitialized) {
            pendingStart = Triple(cleanTh, cleanEn, speechRate to language)
            return
        }

        val safeRate = speechRate.coerceIn(0.6f, 1.6f)
        followUpEnglish = null
        when (language) {
            AppLanguage.THAI -> {
                val target = cleanTh.ifBlank { cleanEn }
                val loc = if (_isThaiAvailable.value) thaiLocale else Locale.getDefault()
                speakSingleLocale(target, loc, safeRate, "colormate_th_${System.currentTimeMillis()}")
            }
            AppLanguage.ENGLISH -> {
                val target = cleanEn.ifBlank { cleanTh }
                val loc = if (_isEnglishAvailable.value) englishLocale else Locale.getDefault()
                speakSingleLocale(target, loc, safeRate, "colormate_en_${System.currentTimeMillis()}")
            }
        }
    }

    private fun speakSingleLocale(
        text: String,
        locale: Locale,
        speechRate: Float,
        utteranceId: String
    ) {
        val safeRate = speechRate.coerceIn(0.6f, 1.6f)
        tts?.language = locale
        tts?.setSpeechRate(safeRate)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    open fun stop() {
        pendingStart = null
        followUpEnglish = null
        tts?.stop()
        _isSpeaking.value = false
    }

    open fun shutdown() {
        pendingStart = null
        followUpEnglish = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
        _isSpeaking.value = false
    }
}
